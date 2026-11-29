package com.example.network

import com.example.model.Category
import com.example.model.PlayerAvatar
import org.json.JSONObject

sealed class SyncMessage {
    data class Hello(
        val playerName: String,
        val avatar: PlayerAvatar,
    ) : SyncMessage()

    data class RoundStart(
        val roundNumber: Int,
        val totalRounds: Int,
        val targetLetter: String,
        val timerSeconds: Int,
        val isNewMatch: Boolean,
    ) : SyncMessage()

    data class StopPressed(
        val roundNumber: Int,
    ) : SyncMessage()

    data class RoundAnswers(
        val roundNumber: Int,
        val answers: Map<Category, String>,
    ) : SyncMessage()

    data object LeaveMatch : SyncMessage()
}

object SyncProtocol {
    fun encode(message: SyncMessage): String {
        val json = JSONObject()
        when (message) {
            is SyncMessage.Hello -> {
                json.put("type", "hello")
                json.put("playerName", message.playerName)
                json.put("avatar", message.avatar.name)
            }
            is SyncMessage.RoundStart -> {
                json.put("type", "round_start")
                json.put("roundNumber", message.roundNumber)
                json.put("totalRounds", message.totalRounds)
                json.put("targetLetter", message.targetLetter)
                json.put("timerSeconds", message.timerSeconds)
                json.put("isNewMatch", message.isNewMatch)
            }
            is SyncMessage.StopPressed -> {
                json.put("type", "stop_pressed")
                json.put("roundNumber", message.roundNumber)
            }
            is SyncMessage.RoundAnswers -> {
                json.put("type", "round_answers")
                json.put("roundNumber", message.roundNumber)
                val answersJson = JSONObject()
                message.answers.forEach { (category, value) ->
                    answersJson.put(category.name, value)
                }
                json.put("answers", answersJson)
            }
            is SyncMessage.LeaveMatch -> {
                json.put("type", "leave_match")
            }
        }
        return json.toString()
    }

    fun decode(line: String): SyncMessage? {
        return runCatching {
            val json = JSONObject(line)
            when (json.optString("type")) {
                "hello" -> {
                    val name = json.optString("playerName", "بازیکن")
                    val avatarName = json.optString("avatar", PlayerAvatar.PEN_MASTER.name)
                    val avatar = runCatching { PlayerAvatar.valueOf(avatarName) }.getOrDefault(PlayerAvatar.PEN_MASTER)
                    SyncMessage.Hello(name, avatar)
                }
                "round_start" -> {
                    SyncMessage.RoundStart(
                        roundNumber = json.getInt("roundNumber"),
                        totalRounds = json.optInt("totalRounds", 3),
                        targetLetter = json.getString("targetLetter"),
                        timerSeconds = json.optInt("timerSeconds", 120),
                        isNewMatch = json.optBoolean("isNewMatch", false),
                    )
                }
                "stop_pressed" -> {
                    SyncMessage.StopPressed(roundNumber = json.getInt("roundNumber"))
                }
                "round_answers" -> {
                    val roundNumber = json.getInt("roundNumber")
                    val answersObj = json.optJSONObject("answers") ?: JSONObject()
                    val map = mutableMapOf<Category, String>()
                    Category.entries.forEach { category ->
                        map[category] = answersObj.optString(category.name, "")
                    }
                    SyncMessage.RoundAnswers(roundNumber = roundNumber, answers = map)
                }
                "leave_match" -> SyncMessage.LeaveMatch
                else -> null
            }
        }.getOrNull()
    }
}
