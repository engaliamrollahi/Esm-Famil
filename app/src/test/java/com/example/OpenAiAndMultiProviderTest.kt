package com.example

import com.example.ai.AiJsonCodec
import com.example.ai.AiJsonCodec.obj
import com.example.ai.AiJsonCodec.optBoolean
import com.example.ai.AiJsonCodec.optDouble
import com.example.ai.AiJsonCodec.optString
import com.example.ai.AiPromptBuilder
import com.example.ai.OpenAiChatRepository
import com.example.ai.OpenAiStructuredSchema
import com.example.model.AiProvider
import com.example.model.AiThinkingPreset
import com.example.model.Category
import com.example.model.GameSettings
import com.example.model.OpenAiModelPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenAiAndMultiProviderTest {

    @Test
    fun `ai provider and openai preset lookups have safe fallbacks`() {
        val defaults = GameSettings()
        assertEquals(AiProvider.GEMINI, defaults.aiProvider)
        assertEquals(OpenAiModelPreset.GPT_4O_MINI, defaults.openAiModelPreset)

        assertEquals(AiProvider.CHATGPT, AiProvider.fromId("chatgpt"))
        assertEquals(AiProvider.CHATGPT, AiProvider.fromId("CHATGPT"))
        assertEquals(AiProvider.GEMINI, AiProvider.fromId("unknown_provider"))
        assertEquals(AiProvider.GEMINI, AiProvider.fromId(null))

        assertEquals(OpenAiModelPreset.GPT_4O, OpenAiModelPreset.fromId("gpt-4o"))
        assertEquals(OpenAiModelPreset.GPT_4_1_MINI, OpenAiModelPreset.fromId("gpt_4_1_mini"))
        assertEquals(OpenAiModelPreset.O4_MINI, OpenAiModelPreset.fromId("o4-mini"))
        assertEquals(OpenAiModelPreset.GPT_4O_MINI, OpenAiModelPreset.fromId("nonexistent"))
    }

    @Test
    fun `isApiKeyConfigured rejects blank and placeholders and sanitizes quotes or Bearer prefix`() {
        assertFalse(OpenAiChatRepository.isApiKeyConfigured(""))
        assertFalse(OpenAiChatRepository.isApiKeyConfigured("   "))
        assertFalse(OpenAiChatRepository.isApiKeyConfigured("OPENAI_API_KEY_DEFAULT_VALUE"))
        assertFalse(OpenAiChatRepository.isApiKeyConfigured("<YOUR_OPENAI_API_KEY>"))
        assertTrue(OpenAiChatRepository.isApiKeyConfigured("sk-test-1234567890"))
        assertEquals("sk-test-quoted", OpenAiChatRepository.sanitizeApiKey("  \"Bearer sk-test-quoted\"  "))
        assertEquals("sk-test-single", OpenAiChatRepository.sanitizeApiKey("'sk-test-single'"))
        assertTrue(OpenAiChatRepository.isApiKeyConfigured("Bearer sk-test-999"))
    }

    @Test
    fun `standard ChatGPT models include temperature and strict schema`() {
        val rawJson = OpenAiChatRepository.buildChatRequestJson(
            modelPreset = OpenAiModelPreset.GPT_4O_MINI,
            thinkingPreset = AiThinkingPreset.BALANCED,
            creativity = 0.85f,
            prompt = "Suggest words for Mim",
            stream = false,
            schema = OpenAiStructuredSchema.WORD_FINDER,
        )
        val obj = AiJsonCodec.parseObject(rawJson)
        assertEquals("gpt-4o-mini", obj.optString("model"))
        assertFalse(obj.optBoolean("stream", true))
        assertTrue(obj.containsKey("temperature"))
        assertEquals(0.85, obj.optDouble("temperature"), 0.01)
        assertTrue(obj.containsKey("max_tokens"))
        assertFalse(obj.containsKey("reasoning_effort"))

        val responseFormat = obj.obj("response_format")!!
        assertEquals("json_schema", responseFormat.optString("type"))
        val jsonSchema = responseFormat.obj("json_schema")!!
        assertTrue(jsonSchema.optBoolean("strict"))
        assertEquals("word_finder_response", jsonSchema.optString("name"))
        val schemaObj = jsonSchema.obj("schema")!!
        assertFalse(schemaObj.optBoolean("additionalProperties", true))
    }

    @Test
    fun `o4-mini reasoning model omits temperature and sets reasoning_effort`() {
        val rawJson = OpenAiChatRepository.buildChatRequestJson(
            modelPreset = OpenAiModelPreset.O4_MINI,
            thinkingPreset = AiThinkingPreset.DEEP,
            creativity = 1.0f,
            prompt = "Judge this round",
            stream = false,
            schema = OpenAiStructuredSchema.ROUND_JUDGE,
        )
        val obj = AiJsonCodec.parseObject(rawJson)
        assertEquals("o4-mini", obj.optString("model"))
        assertFalse(obj.containsKey("temperature"))
        assertEquals("high", obj.optString("reasoning_effort"))
        assertTrue(obj.containsKey("max_completion_tokens"))

        val responseFormat = obj.obj("response_format")!!
        val jsonSchema = responseFormat.obj("json_schema")!!
        assertTrue(jsonSchema.optBoolean("strict"))
        assertEquals("round_judge_response", jsonSchema.optString("name"))
    }

    @Test
    fun `sse delta extraction handles content null and DONE`() {
        assertNull(OpenAiChatRepository.extractSseDelta("[DONE]"))
        assertNull(OpenAiChatRepository.extractSseDelta(""))
        assertNull(
            OpenAiChatRepository.extractSseDelta(
                """{"choices":[{"delta":{"role":"assistant","content":null}}]}"""
            )
        )
        assertEquals(
            "سلام ",
            OpenAiChatRepository.extractSseDelta(
                """{"choices":[{"delta":{"content":"سلام "}}]}"""
            ),
        )
    }

    @Test
    fun `completion extraction and structured parsers tolerate code fences`() {
        val apiBody = """
            {
              "choices": [
                {
                  "message": {
                    "content": "```json\n{\"summary\":\"All good\",\"verdicts\":[{\"categoryId\":\"city\",\"isValid\":true,\"reason\":\"Valid city\"}]}\n```"
                  }
                }
              ]
            }
        """.trimIndent()
        val extracted = OpenAiChatRepository.extractCompletionContent(apiBody)
        val judged = AiPromptBuilder.parseJudgeResponse(extracted, roundNumber = 2, brandEn = "ChatGPT")
        assertTrue(judged.isSuccess)
        val data = judged.getOrThrow()
        assertEquals("All good", data.summary)
        assertTrue(data.verdictsByCategoryId["city"]?.isValid == true)

        val wordsRaw = """{"strategyTip":"Go uncommon","suggestions":[{"categoryId":"boy_name","categoryTitle":"اسم پسر","word":"مهرزاد","note":"نام اصیل"}]}"""
        val wordsRes = AiPromptBuilder.parseWordFinderResponse(
            rawJson = wordsRaw,
            targetLetter = "م",
            scriptModeLabel = "PERSIAN",
            categoryFilter = Category.BOY_NAME,
            brandEn = "ChatGPT",
        )
        assertTrue(wordsRes.isSuccess)
        assertEquals("مهرزاد", wordsRes.getOrThrow().suggestions.first().word)
    }

    @Test
    fun `simple json_object fallback payload builds cleanly and SSE error chunks throw OpenAiHttpException`() {
        val rawFallback = OpenAiChatRepository.buildChatRequestJson(
            modelPreset = OpenAiModelPreset.GPT_4O_MINI,
            thinkingPreset = AiThinkingPreset.FAST,
            creativity = 0.7f,
            prompt = "Suggest word",
            stream = false,
            schema = OpenAiStructuredSchema.WORD_FINDER,
            useSimpleJsonObjectFormat = true,
        )
        val obj = AiJsonCodec.parseObject(rawFallback)
        val rf = obj.obj("response_format")!!
        assertEquals("json_object", rf.optString("type"))

        var caughtCode = ""
        try {
            OpenAiChatRepository.extractSseDelta(
                """{"error":{"message":"Rate limit exceeded","code":"rate_limit_exceeded"}}"""
            )
        } catch (e: com.example.ai.OpenAiHttpException) {
            caughtCode = e.errorCode
        }
        assertEquals("rate_limit_exceeded", caughtCode)
    }
}
