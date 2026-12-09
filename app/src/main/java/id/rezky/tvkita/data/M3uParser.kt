package id.rezky.tvkita.data

object M3uParser {

    private val attrRegex = Regex("([\\w-]+)=\"([^\"]*)\"")
    private val quotedPairRegex = Regex("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"")

    fun parse(text: String): List<RemoteChannel> {
        val result = mutableListOf<RemoteChannel>()
        var pendingAttrs: Map<String, String>? = null
        var pendingName: String? = null
        var pendingGroup: String? = null
        var pendingHeaders: MutableMap<String, String>? = null

        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim().removePrefix("\uFEFF")
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXTINF") -> {
                    val (attrs, name) = splitExtInf(line)
                    pendingAttrs = attrs
                    pendingName = name
                    pendingGroup = attrs["group-title"]
                    pendingHeaders = headersFromAttrs(attrs).toMutableMap()
                }
                line.startsWith("#EXTGRP:") -> {
                    pendingGroup = line.substringAfter("#EXTGRP:").trim()
                }
                line.startsWith("#EXTVLCOPT:") -> {
                    val body = line.substringAfter("#EXTVLCOPT:")
                    val key = body.substringBefore('=').trim()
                    val value = body.substringAfter('=', "").trim()
                    if (key.isNotEmpty() && value.isNotEmpty()) {
                        pendingHeaders?.put(headerName(key), value)
                    }
                }
                line.startsWith("#EXTHTTP:") -> {
                    val body = line.substringAfter("#EXTHTTP:")
                    quotedPairRegex.findAll(body).forEach { match ->
                        pendingHeaders?.put(
                            headerName(match.groupValues[1]),
                            match.groupValues[2]
                        )
                    }
                }
                line.startsWith("#") -> Unit
                else -> {
                    val attrs = pendingAttrs
                    val name = pendingName
                    if (attrs != null && name != null && line.startsWith("http")) {
                        result.add(
                            RemoteChannel(
                                name = name,
                                group = pendingGroup.orEmpty(),
                                logo = attrs["tvg-logo"] ?: "",
                                url = line,
                                headers = pendingHeaders?.toMap() ?: emptyMap()
                            )
                        )
                    }
                    pendingAttrs = null
                    pendingName = null
                    pendingGroup = null
                    pendingHeaders = null
                }
            }
        }

        return result
    }

    private fun headersFromAttrs(attrs: Map<String, String>): Map<String, String> =
        attrs
            .filterKeys { it.startsWith("http-") }
            .mapKeys { (key, _) -> headerName(key) }
            .filterValues { it.isNotBlank() }

    private fun headerName(raw: String): String = when (raw.lowercase()) {
        "http-user-agent", "user-agent" -> "User-Agent"
        "http-referrer", "http-referer", "referer", "referrer" -> "Referer"
        else -> raw
    }

    private fun splitExtInf(line: String): Pair<Map<String, String>, String> {
        var inQuotes = false
        var lastComma = -1
        for (i in line.indices) {
            when (line[i]) {
                '"' -> inQuotes = !inQuotes
                ',' -> if (!inQuotes) lastComma = i
            }
        }
        if (lastComma < 0) return emptyMap<String, String>() to ""

        val attrsPart = line.substring(0, lastComma)
        val name = line.substring(lastComma + 1).trim()
        val attrs = attrRegex.findAll(attrsPart)
            .associate { it.groupValues[1] to it.groupValues[2] }
        return attrs to name
    }
}
