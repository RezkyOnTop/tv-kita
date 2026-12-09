package id.rezky.tvkita.data

object M3uParser {

    private val attrRegex = Regex("([\\w-]+)=\"([^\"]*)\"")

    fun parse(text: String): List<RemoteChannel> {
        val result = mutableListOf<RemoteChannel>()
        var pendingAttrs: Map<String, String>? = null
        var pendingName: String? = null

        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXTINF") -> {
                    val (attrs, name) = splitExtInf(line)
                    pendingAttrs = attrs
                    pendingName = name
                }
                line.startsWith("#") -> Unit
                else -> {
                    val attrs = pendingAttrs
                    val name = pendingName
                    if (attrs != null && name != null && line.startsWith("http")) {
                        result.add(
                            RemoteChannel(
                                name = name,
                                group = attrs["group-title"] ?: "",
                                logo = attrs["tvg-logo"] ?: "",
                                url = line
                            )
                        )
                    }
                    pendingAttrs = null
                    pendingName = null
                }
            }
        }

        return result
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
