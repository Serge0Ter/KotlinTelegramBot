package org.example

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

private const val BASE_URL = "https://api.telegram.org/bot"

fun main(args: Array<String>) {
    val botToken = args[0]
    var updateId = 0
    println(getMe(botToken))
    val updateIdRegex = "\"update_id\":\\s*(\\d+)".toRegex()
    val textRegex = """"text"\s*:\s*"((?:\\.|[^"\\])*)"""".toRegex()
    val chatIdRegex = """"chat"\s*:\s*\{[^}]*"id"\s*:\s*(-?\d+)""".toRegex()
    while (true) {
        Thread.sleep(2000)
        val updates = getUpdates(botToken, updateId)
        val chatId = findGroup(updates, chatIdRegex)
        val updateIdParsing = findGroup(updates, updateIdRegex)
        if (updateIdParsing == null) continue
        updateId = updateIdParsing.toInt().plus(1)
        println("updateIdParsing:  $updateIdParsing")
        val textParsing = findGroup(updates, textRegex)
        if (textParsing == null) continue
        println("textParsing:  $textParsing")
        if (chatId == null) continue
        println(sendMessage(botToken, textParsing, chatId.toLong()))
    }
}

fun findGroup(updates: String, regex: Regex): String? =
    regex.find(updates)?.groups[1]?.value

fun getUpdates(botToken: String, updateId: Int): String {
    val urlGetUpdates = "$BASE_URL$botToken/getUpdates?offset=$updateId"
    return Client.getClient(urlGetUpdates)
}

fun getMe(botToken: String): String {
    val urlGetMe = "$BASE_URL$botToken/getMe"
    return Client.getClient(urlGetMe)
}

fun sendMessage(botToken: String, text: String, chatId: Long): String {
    val currentText = URLEncoder.encode(text, StandardCharsets.UTF_8)
    val urlGetMessage = "$BASE_URL$botToken/sendMessage?chat_id=$chatId&text=$currentText"
    return Client.getClient(urlGetMessage)
}