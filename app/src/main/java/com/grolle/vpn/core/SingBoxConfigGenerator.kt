package com.grolle.vpn.core

import org.json.JSONArray
import org.json.JSONObject

object SingBoxConfigGenerator {
    fun generateConfig(server: VpnServer): String {
        val config = JSONObject()
        
        // Логи (пока silent, чтобы не спамило)
        config.put("log", JSONObject().put("level", "silent"))

        // Входящие соединения (TUN интерфейс)
        val inbounds = JSONArray()
        val tunInbound = JSONObject()
            .put("type", "tun")
            .put("tag", "tun-in")
            .put("interface_name", "tun0")
            .put("inet4_address", "172.19.0.1/30")
            .put("auto_route", true)
            .put("strict_route", true)
            .put("stack", "system")
        inbounds.put(tunInbound)
        config.put("inbounds", inbounds)

        // Исходящие соединения (твой сервер)
        val outbounds = JSONArray()
        val vlessOutbound = JSONObject()
            .put("type", "vless")
            .put("tag", "proxy")
            .put("server", server.address)
            .put("server_port", server.port)
            // Заглушка: в будущем мы вытащим UUID и SNI из ключа
            .put("uuid", "00000000-0000-0000-0000-000000000000") 
            .put("flow", "xtls-rprx-vision")
            .put("tls", JSONObject().put("enabled", true).put("server_name", "example.com"))
        
        outbounds.put(vlessOutbound)
        config.put("outbounds", outbounds)

        return config.toString(2)
    }
}

