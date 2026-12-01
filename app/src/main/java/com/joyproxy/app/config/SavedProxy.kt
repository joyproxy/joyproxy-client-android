package com.joyproxy.app.config

import kotlinx.serialization.Serializable

@Serializable
data class SavedProxy(
    val id: String,
    val protocol: ProxyProtocol,
    val host: String,
    val port: Int,
    val username: String = "",
    val password: String = "",
    val name: String = "",
) {
    fun technicalLabel(): String {
        val auth = if (username.isNotBlank()) " · $username" else ""
        return "${protocol.name} $host:$port$auth"
    }

    fun displayLabel(): String = name.trim().takeIf { it.isNotEmpty() } ?: technicalLabel()

    fun displaySubtitle(): String? = name.trim().takeIf { it.isNotEmpty() }?.let { technicalLabel() }

    companion object {
        private const val MAX_HISTORY = 20

        fun fromSettings(settings: ProxySettings): SavedProxy? {
            if (!settings.isValid()) return null
            val host = settings.host.trim()
            val username = settings.username.trim()
            return SavedProxy(
                id = fingerprint(settings.protocol, host, settings.port, username),
                protocol = settings.protocol,
                host = host,
                port = settings.port,
                username = username,
                password = settings.password,
            )
        }

        fun fingerprint(
            protocol: ProxyProtocol,
            host: String,
            port: Int,
            username: String,
        ): String = "${protocol.name}|${host.lowercase()}|$port|$username"

        fun mergeHistory(existing: List<SavedProxy>, entry: SavedProxy): List<SavedProxy> {
            val previous = existing.find { it.id == entry.id }
            val merged =
                if (entry.name.isBlank() && previous != null) {
                    entry.copy(name = previous.name)
                } else {
                    entry
                }
            val updated = listOf(merged) + existing.filterNot { it.id == entry.id }
            return updated.take(MAX_HISTORY)
        }
    }
}
