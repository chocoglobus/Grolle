package com.grolle.vpn.core

import java.net.URI

object ConfigParser {
    fun parseVlessLink(link: String): VpnServer? {
        return try {
            val uri = URI(link)
            val name = uri.fragment ?: "Без названия"
            val address = uri.host
            val port = uri.port
            
            VpnServer(
                name = name,
                protocol = "VLESS",
                address = address,
                port = port
            )
        } catch (e: Exception) {
            null
        }
    }
}

