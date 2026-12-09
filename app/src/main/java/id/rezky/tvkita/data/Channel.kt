package id.rezky.tvkita.data

import kotlinx.serialization.Serializable

@Serializable
data class Channel(
    val id: String,
    val name: String,
    val group: String,
    val logo: String = "",
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val backups: List<String> = emptyList(),
    val backupHeaders: Map<String, Map<String, String>> = emptyMap(),
    val aliases: List<String> = emptyList()
)
