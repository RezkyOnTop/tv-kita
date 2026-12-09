package id.rezky.tvkita.data

data class RemoteChannel(
    val name: String,
    val group: String,
    val logo: String,
    val url: String,
    val headers: Map<String, String> = emptyMap()
)
