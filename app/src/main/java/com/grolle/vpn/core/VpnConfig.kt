package com.grolle.vpn.core

data class VpnServer(
    val name: String,
    val protocol: String,
    val address: String,
    val port: Int,
    val flag: String = "🌐",
    val uuid: String = "",
    val sni: String = "",
    val network: String = "tcp",
    val security: String = "none",
    val publicKey: String = "",
    val shortId: String = "",
    val fingerprint: String = "chrome"
)

data class VpnProfile(
    val providerName: String,
    val servers: List<VpnServer>,
    val trafficUsed: String = "0 МБ",
    val trafficTotal: String = "0 ГБ",
    val expiresAt: String = "Неизвестно"
)

