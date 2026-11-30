package com.example.network

import com.example.model.Category
import com.example.model.GameVariant
import com.example.model.MultiplayerParticipant
import com.example.model.PlayerAvatar
import com.example.model.REFEREE_AUTO
import org.json.JSONArray
import org.json.JSONObject

sealed class SyncMessage {
    data class Hello(
        val playerId: String = "",
        val playerName: String,
        val avatar: PlayerAvatar,
        val photoBase64: String = "",
        val photoUrl: String = "",
    ) : SyncMessage()

    data class WelcomeAssigned(
        val assignedPlayerId: String,
    ) : SyncMessage()

    data class LobbyRoster(
        val roomName: String,
        val participants: List<MultiplayerParticipant>,
        val selectedRefereeId: String,
    ) : SyncMessage()

    data class RefereeChanged(
        val selectedRefereeId: String,
    ) : SyncMessage()

    data class RoundStart(
        val roundNumber: Int,
        val totalRounds: Int,
        val targetLetter: String,
        val timerSeconds: Int,
        val isNewMatch: Boolean,
        val secondaryTargetLetter: String? = null,
        val gameVariant: GameVariant = GameVariant.CLASSIC,
        val selectedRefereeId: String = REFEREE_AUTO,
        val refereeName: String = "",
        val participants: List<MultiplayerParticipant> = emptyList(),
    ) : SyncMessage()

    data class StopPressed(
        val roundNumber: Int,
        val byPlayerId: String = "",
        val byPlayerName: String = "",
    ) : SyncMessage()

    data class RoundAnswers(
        val roundNumber: Int,
        val playerId: String = "",
        val playerName: String = "",
        val answers: Map<Category, String>,
    ) : SyncMessage()

    data class AllRoundAnswers(
        val roundNumber: Int,
        val submissions: Map<String, Map<Category, String>>,
        val participants: List<MultiplayerParticipant> = emptyList(),
    ) : SyncMessage()

    data class RefereeVerdicts(
        val roundNumber: Int,
        val verdicts: Map<String, Boolean>,
    ) : SyncMessage()

    data class LeaveMatch(
        val playerId: String = "",
    ) : SyncMessage()
}

object SyncProtocol {
    fun encode(message: SyncMessage): String {
        val json = JSONObject()
        when (message) {
            is SyncMessage.Hello -> {
                json.put("type", "hello")
                json.put("playerId", message.playerId)
                json.put("playerName", message.playerName)
                json.put("avatar", message.avatar.name)
                if (message.photoBase64.isNotBlank()) json.put("photoBase64", message.photoBase64)
                if (message.photoUrl.isNotBlank()) json.put("photoUrl", message.photoUrl)
            }
            is SyncMessage.WelcomeAssigned -> {
                json.put("type", "welcome_assigned")
                json.put("assignedPlayerId", message.assignedPlayerId)
            }
            is SyncMessage.LobbyRoster -> {
                json.put("type", "lobby_roster")
                json.put("roomName", message.roomName)
                json.put("selectedRefereeId", message.selectedRefereeId)
                json.put("participants", encodeParticipants(message.participants))
            }
            is SyncMessage.RefereeChanged -> {
                json.put("type", "referee_changed")
                json.put("selectedRefereeId", message.selectedRefereeId)
            }
            is SyncMessage.RoundStart -> {
                json.put("type", "round_start")
                json.put("roundNumber", message.roundNumber)
                json.put("totalRounds", message.totalRounds)
                json.put("targetLetter", message.targetLetter)
                json.put("timerSeconds", message.timerSeconds)
                json.put("isNewMatch", message.isNewMatch)
                message.secondaryTargetLetter?.let { json.put("secondaryTargetLetter", it) }
                json.put("gameVariant", message.gameVariant.id)
                json.put("selectedRefereeId", message.selectedRefereeId)
                json.put("refereeName", message.refereeName)
                json.put("participants", encodeParticipants(message.participants))
            }
            is SyncMessage.StopPressed -> {
                json.put("type", "stop_pressed")
                json.put("roundNumber", message.roundNumber)
                json.put("byPlayerId", message.byPlayerId)
                json.put("byPlayerName", message.byPlayerName)
            }
            is SyncMessage.RoundAnswers -> {
                json.put("type", "round_answers")
                json.put("roundNumber", message.roundNumber)
                json.put("playerId", message.playerId)
                json.put("playerName", message.playerName)
                json.put("answers", encodeAnswersMap(message.answers))
            }
            is SyncMessage.AllRoundAnswers -> {
                json.put("type", "all_round_answers")
                json.put("roundNumber", message.roundNumber)
                val subsObj = JSONObject()
                message.submissions.forEach { (pid, ansMap) ->
                    subsObj.put(pid, encodeAnswersMap(ansMap))
                }
                json.put("submissions", subsObj)
                json.put("participants", encodeParticipants(message.participants))
            }
            is SyncMessage.RefereeVerdicts -> {
                json.put("type", "referee_verdicts")
                json.put("roundNumber", message.roundNumber)
                val vObj = JSONObject()
                message.verdicts.forEach { (key, valid) ->
                    vObj.put(key, valid)
                }
                json.put("verdicts", vObj)
            }
            is SyncMessage.LeaveMatch -> {
                json.put("type", "leave_match")
                json.put("playerId", message.playerId)
            }
        }
        return json.toString()
    }

    fun decode(line: String): SyncMessage? {
        return runCatching {
            val json = JSONObject(line)
            when (json.optString("type")) {
                "hello" -> {
                    val playerId = json.optString("playerId", "")
                    val name = json.optString("playerName", "بازیکن")
                    val avatarName = json.optString("avatar", PlayerAvatar.PEN_MASTER.name)
                    val avatar = runCatching { PlayerAvatar.valueOf(avatarName) }.getOrDefault(PlayerAvatar.PEN_MASTER)
                    val photoBase64 = json.optString("photoBase64", "")
                    val photoUrl = json.optString("photoUrl", "")
                    SyncMessage.Hello(
                        playerId = playerId,
                        playerName = name,
                        avatar = avatar,
                        photoBase64 = photoBase64,
                        photoUrl = photoUrl,
                    )
                }
                "welcome_assigned" -> {
                    SyncMessage.WelcomeAssigned(
                        assignedPlayerId = json.getString("assignedPlayerId"),
                    )
                }
                "lobby_roster" -> {
                    SyncMessage.LobbyRoster(
                        roomName = json.optString("roomName", ""),
                        participants = decodeParticipants(json.optJSONArray("participants")),
                        selectedRefereeId = json.optString("selectedRefereeId", REFEREE_AUTO),
                    )
                }
                "referee_changed" -> {
                    SyncMessage.RefereeChanged(
                        selectedRefereeId = json.optString("selectedRefereeId", REFEREE_AUTO),
                    )
                }
                "round_start" -> {
                    val sec = json.optString("secondaryTargetLetter", "").takeIf { it.isNotBlank() }
                    val varId = json.optString("gameVariant", GameVariant.CLASSIC.id)
                    val variant = GameVariant.entries.find { it.id == varId || it.name == varId }
                        ?: GameVariant.CLASSIC
                    SyncMessage.RoundStart(
                        roundNumber = json.getInt("roundNumber"),
                        totalRounds = json.optInt("totalRounds", 3),
                        targetLetter = json.getString("targetLetter"),
                        timerSeconds = json.optInt("timerSeconds", 120),
                        isNewMatch = json.optBoolean("isNewMatch", false),
                        secondaryTargetLetter = sec,
                        gameVariant = variant,
                        selectedRefereeId = json.optString("selectedRefereeId", REFEREE_AUTO),
                        refereeName = json.optString("refereeName", ""),
                        participants = decodeParticipants(json.optJSONArray("participants")),
                    )
                }
                "stop_pressed" -> {
                    SyncMessage.StopPressed(
                        roundNumber = json.getInt("roundNumber"),
                        byPlayerId = json.optString("byPlayerId", ""),
                        byPlayerName = json.optString("byPlayerName", ""),
                    )
                }
                "round_answers" -> {
                    val roundNumber = json.getInt("roundNumber")
                    val playerId = json.optString("playerId", "")
                    val playerName = json.optString("playerName", "")
                    val answersObj = json.optJSONObject("answers") ?: JSONObject()
                    SyncMessage.RoundAnswers(
                        roundNumber = roundNumber,
                        playerId = playerId,
                        playerName = playerName,
                        answers = decodeAnswersMap(answersObj),
                    )
                }
                "all_round_answers" -> {
                    val roundNumber = json.getInt("roundNumber")
                    val subsObj = json.optJSONObject("submissions") ?: JSONObject()
                    val submissions = LinkedHashMap<String, Map<Category, String>>()
                    val keys = subsObj.keys()
                    while (keys.hasNext()) {
                        val pid = keys.next()
                        val ansObj = subsObj.optJSONObject(pid) ?: JSONObject()
                        submissions[pid] = decodeAnswersMap(ansObj)
                    }
                    SyncMessage.AllRoundAnswers(
                        roundNumber = roundNumber,
                        submissions = submissions,
                        participants = decodeParticipants(json.optJSONArray("participants")),
                    )
                }
                "referee_verdicts" -> {
                    val roundNumber = json.getInt("roundNumber")
                    val vObj = json.optJSONObject("verdicts") ?: JSONObject()
                    val map = LinkedHashMap<String, Boolean>()
                    val keys = vObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        map[k] = vObj.getBoolean(k)
                    }
                    SyncMessage.RefereeVerdicts(
                        roundNumber = roundNumber,
                        verdicts = map,
                    )
                }
                "leave_match" -> SyncMessage.LeaveMatch(playerId = json.optString("playerId", ""))
                else -> null
            }
        }.getOrNull()
    }

    private fun encodeAnswersMap(answers: Map<Category, String>): JSONObject {
        val obj = JSONObject()
        answers.forEach { (category, value) ->
            if (value.isNotEmpty()) {
                obj.put(category.name, value)
            }
        }
        return obj
    }

    private fun decodeAnswersMap(answersObj: JSONObject): Map<Category, String> {
        val map = mutableMapOf<Category, String>()
        Category.entries.forEach { category ->
            map[category] = answersObj.optString(category.name, "")
        }
        return map
    }

    private fun encodeParticipants(participants: List<MultiplayerParticipant>): JSONArray {
        val arr = JSONArray()
        participants.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("avatar", p.avatar.name)
            if (p.photoBase64.isNotBlank()) obj.put("photoBase64", p.photoBase64)
            if (p.photoUrl.isNotBlank()) obj.put("photoUrl", p.photoUrl)
            obj.put("isHost", p.isHost)
            obj.put("isReferee", p.isReferee)
            obj.put("totalScore", p.totalScore)
            obj.put("lastRoundScore", p.lastRoundScore)
            obj.put("hasSubmittedRound", p.hasSubmittedRound)
            arr.put(obj)
        }
        return arr
    }

    private fun decodeParticipants(arr: JSONArray?): List<MultiplayerParticipant> {
        if (arr == null) return emptyList()
        val list = ArrayList<MultiplayerParticipant>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val avatarName = obj.optString("avatar", PlayerAvatar.PEN_MASTER.name)
            val avatar = runCatching { PlayerAvatar.valueOf(avatarName) }.getOrDefault(PlayerAvatar.PEN_MASTER)
            list.add(
                MultiplayerParticipant(
                    id = obj.optString("id", "p_$i"),
                    name = obj.optString("name", "بازیکن"),
                    avatar = avatar,
                    photoBase64 = obj.optString("photoBase64", ""),
                    photoUrl = obj.optString("photoUrl", ""),
                    isHost = obj.optBoolean("isHost", false),
                    isReferee = obj.optBoolean("isReferee", false),
                    totalScore = obj.optInt("totalScore", 0),
                    lastRoundScore = obj.optInt("lastRoundScore", 0),
                    hasSubmittedRound = obj.optBoolean("hasSubmittedRound", false),
                )
            )
        }
        return list
    }
}
