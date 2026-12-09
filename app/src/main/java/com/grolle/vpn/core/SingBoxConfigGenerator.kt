package com.grolle.vpn.core

import org.json.JSONArray
import org.json.JSONObject

object SingBoxConfigGenerator {
    fun generateConfig(server: VpnServer): String {
        val config = JSONObject()
        config.put("log", JSONObject().put("level", "info"))

        // Входящие (TUN)
        val inbounds = JSONArray()
        inbounds.put(JSONObject()
            .put("type", "tun")
            .put("tag", "tun-in")
            .put("interface_name", "tun0")
            .put("inet4_address", "172.19.0.1/30")
            .put("auto_route", true)
            .put("strict_route", true)
            .put("stack", "system")
        )
        config.put("inbounds", inbounds)

        // Исходящие (VLESS + Reality)
        val outbounds = JSONArray()
        val outbound = JSONObject()
            .put("type", "vless")
            .put("tag", "proxy")
            .put("server", server.address)
            .put("server_port", server.port)
            .put("uuid", server.uuid)
            .put("flow", "xtls-rprx-vision") // Стандарт для Reality

        // Настройки TLS/Reality
        val tls = JSONObject()
            .put("enabled", true)
            .put("server_name", server.sni)
            .put("utls", JSONObject().put("enabled", true).put("fingerprint", server.fingerprint))
        
        if (server.security == "reality") {
            tls.put("reality", JSONObject()
                .put("enabled", true)
                .put("public_key", server.publicKey)
                .put("short_id", server.shortId)
            )
        }

        outbound.put("tls", tls)
        outbounds.put(outbound)
        config.put("outbounds", outbounds)

        return config.toString(2)
    }
}

