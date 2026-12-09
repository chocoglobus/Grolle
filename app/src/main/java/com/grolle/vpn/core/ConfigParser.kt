package com.grolle.vpn.core

import android.net.Uri
import java.util.Base64

object ConfigParser {
    fun parseLink(link: String): VpnServer? {
        return when {
            link.startsWith("vless://") -> parseVless(link)
            link.startsWith("vmess://") -> parseVmess(link)
            link.startsWith("ss://") -> parseShadowsocks(link)
            link.startsWith("trojan://") -> parseTrojan(link)
            else -> null
        }
    }

    private fun parseVless(link: String): VpnServer? {
        return try {
            val uri = Uri.parse(link)
            val uuid = uri.userInfo ?: return null
            val address = uri.host ?: return null
            val port = uri.port
            val name = uri.fragment ?: "VLESS Server"
            
            val params = uri.queryParameterNames
            val security = uri.getQueryParameter("security") ?: "none"
            val sni = uri.getQueryParameter("sni") ?: ""
            val pbk = uri.getQueryParameter("pbk") ?: ""
            val sid = uri.getQueryParameter("sid") ?: ""
            val fp = uri.getQueryParameter("fp") ?: "chrome"
            val type = uri.getQueryParameter("type") ?: "tcp"

            VpnServer(
                name = name,
                protocol = "VLESS",
                address = address,
                port = port,
                uuid = uuid,
                sni = sni,
                network = type,
                security = security,
                publicKey = pbk,
                shortId = sid,
                fingerprint = fp,
                flag = getFlag(name)
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun parseVmess(link: String): VpnServer? {
        // VMess использует Base64 для тела ссылки. Это сложнее, оставим на потом.
        return null
    }

    private fun parseShadowsocks(link: String): VpnServer? {
        // ss://BASE64(method:password)@host:port#name
        return null
    }

    private fun parseTrojan(link: String): VpnServer? {
        return try {
            val uri = Uri.parse(link)
            val password = uri.userInfo ?: return null
            val address = uri.host ?: return null
            val port = uri.port
            val name = uri.fragment ?: "Trojan Server"
            val sni = uri.getQueryParameter("sni") ?: ""

            VpnServer(
                name = name,
                protocol = "Trojan",
                address = address,
                port = port,
                uuid = password, // Для Trojan пароль используется вместо UUID
                sni = sni,
                security = "tls",
                flag = getFlag(name)
            )
        } catch (e: Exception) {
            null
        }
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

