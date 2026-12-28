package org.example

import java.net.URLEncoder
import java.nio.charset.StandardCharsets


fun main(args: Array<String>) {
    val botToken = args[0]
    var updateId = 0
    val telegram = TelegramBotService(botToken)
    println(telegram.getMe())
    while (true) {
        Thread.sleep(2000)
        val updates = telegram.getUpdates(updateId)
        val chatId = findGroup(updates, chatIdRegex)
        val updateIdParsing = findGroup(updates, updateIdRegex)
        if (updateIdParsing == null) continue
        updateId = updateIdParsing.toInt().plus(1)
        println("updateIdParsing:  $updateIdParsing")
        val textParsing = findGroup(updates, textRegex)
        if (textParsing == null) continue
        println("textParsing:  $textParsing")
        if (chatId == null) continue
        println(telegram.sendMessage(textParsing, chatId.toLong()))
        val data = findGroup(updates, dataRegex)
        if (data == null) continue
        println(telegram.sendMenu(chatId.toLong()))
    }
}

private val updateIdRegex = "\"update_id\":\\s*(\\d+)".toRegex()
private val textRegex = """"text"\s*:\s*"((?:\\.|[^"\\])*)"""".toRegex()
private val chatIdRegex = """"chat"\s*:\s*\{[^}]*"id"\s*:\s*(-?\d+)""".toRegex()
private val dataRegex = """"data"\s*:\s*\{[^}]*"id"\s*:\s*(-?\d+)""".toRegex()

private fun findGroup(updates: String, regex: Regex): String? =
    regex.find(updates)?.groups[1]?.value

class TelegramBotService(private val botToken: String) {
    companion object {
        private const val BASE_URL = "https://api.telegram.org/bot"
    }

    private val apiUrl = "$BASE_URL$botToken"

    fun getUpdates(updateId: Int): String {
        val urlGetUpdates = "$apiUrl/getUpdates?offset=$updateId"
        return Client.getClient(urlGetUpdates)
    }

    fun getMe(): String {
        val urlGetMe = "$apiUrl/getMe"
        return Client.getClient(urlGetMe)
    }

    fun sendMessage(text: String, chatId: Long): String {
        val currentText = URLEncoder.encode(text, StandardCharsets.UTF_8)
        val urlGetMessage = "$apiUrl/sendMessage?chat_id=$chatId&text=$currentText"
        return Client.getClient(urlGetMessage)
    }

    fun sendMenu(chatId: Long): String {
        val urlGetMessage = "$apiUrl/sendMessage"
        val sendMenuButton = """
            {
                "chat_id": $chatId,
                "text": "Основное меню",
                "reply_markup": {
                    "inline_keyboard":[
                        [
                            {"text": "Изучать слова", "callback_data": "${LearnWordsTrainer().learnWords()}"},
                            {"text": "Статистика", "callback_data": "${LearnWordsTrainer().getStatistics()}"}
                        ]
                    ]
                }
            }
        """.trimIndent()
        return Client.getClientPost(urlGetMessage, sendMenuButton)
    }


}

