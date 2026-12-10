package com.grolle.vpn.core

import android.net.Uri
import android.util.Base64
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object ConfigParser {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // Главная функция парсинга
    fun parseInput(input: String): List<VpnServer> {
        val trimmed = input.trim()
        
        // Если это ссылка на подписку
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return fetchSubscription(trimmed)
        }

        // Если это base64
        val decoded = try {
            String(Base64.decode(trimmed, Base64.DEFAULT))
        } catch (e: Exception) {
            trimmed
        }

        // Разбиваем по строкам и парсим
        val servers = mutableListOf<VpnServer>()
        decoded.lines().forEach { line ->
            val cleanLine = line.trim()
            if (cleanLine.isNotEmpty()) {
                val server = parseLink(cleanLine)
                if (server != null) servers.add(server)
            }
        }
        return servers
    }

    private fun fetchSubscription(url: String): List<VpnServer> {
        try {
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return emptyList()
            return parseInput(body)
        } catch (e: Exception) {
            return emptyList()
        }
    }

    private fun parseLink(link: String): VpnServer? {
        if (link.startsWith("vless://")) return parseVless(link)
        if (link.startsWith("trojan://")) return parseTrojan(link)
        return null
    }

    private fun parseVless(link: String): VpnServer? {
        return try {
            val uri = Uri.parse(link)
            val uuid = uri.userInfo ?: return null
            val address = uri.host ?: return null
            val port = if (uri.port != -1) uri.port else 443
            val name = uri.fragment ?: "VLESS Server"
            
            val security = uri.getQueryParameter("security") ?: "none"
            val sni = uri.getQueryParameter("sni") ?: ""
            val pbk = uri.getQueryParameter("pbk") ?: ""
            val sid = uri.getQueryParameter("sid") ?: ""
            val fp = uri.getQueryParameter("fp") ?: "chrome"
            val type = uri.getQueryParameter("type") ?: "tcp"

            VpnServer(
                name = name, protocol = "VLESS", address = address, port = port,
                uuid = uuid, sni = sni, network = type, security = security,
                publicKey = pbk, shortId = sid, fingerprint = fp, flag = getFlag(name)
            )
        } catch (e: Exception) { null }
    }

    private fun parseTrojan(link: String): VpnServer? {
        return try {
            val uri = Uri.parse(link)
            val password = uri.userInfo ?: return null
            val address = uri.host ?: return null
            val port = if (uri.port != -1) uri.port else 443
            val name = uri.fragment ?: "Trojan Server"
            val sni = uri.getQueryParameter("sni") ?: ""

            VpnServer(
                name = name, protocol = "Trojan", address = address, port = port,
                uuid = password, sni = sni, security = "tls", flag = getFlag(name)
            )
        } catch (e: Exception) { null }
    }

    private fun getFlag(name: String): String {
        return when {
            name.contains("Германия", true) || name.contains("Germany", true) -> "🇩🇪"
            name.contains("Нидерланды", true) || name.contains("Netherlands", true) || name.contains("Amsterdam", true) -> "🇳🇱"
            name.contains("США", true) || name.contains("USA", true) || name.contains("America", true) -> "🇺🇸"
            name.contains("Франция", true) || name.contains("France", true) -> "🇫🇷"
            name.contains("Италия", true) || name.contains("Italy", true) -> "🇮🇹"
            name.contains("Дубай", true) || name.contains("Dubai", true) -> "🇦🇪"
            name.contains("Индия", true) || name.contains("India", true) -> "🇮🇳"
            name.contains("Финляндия", true) || name.contains("Finland", true) -> "🇫🇮"
            name.contains("Турция", true) || name.contains("Turkey", true) -> "🇹🇷"
            name.contains("Япония", true) || name.contains("Japan", true) -> "🇯🇵"
            else -> "🌐"
        }
    }
}

