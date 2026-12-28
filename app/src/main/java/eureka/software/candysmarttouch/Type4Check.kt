package eureka.software.candysmarttouch

// NFC Forum Type 4: SELECT and READ BINARY only, for the publicly readable NDEF file.
internal object Type4Check {
    fun run(text: LocalText, exchange: (ByteArray) -> ByteArray, log: (String) -> Unit,
            describe: (ByteArray) -> String): String {
        fun request(label: String, vararg bytes: Int): ByteArray? {
            log(label)
            val reply = exchange(ByteArray(bytes.size) { bytes[it].toByte() })
            if (reply.size < 2) {
                log(text(R.string.short_reply))
                return null
            }
            val status = "%02X%02X".format(reply[reply.size - 2], reply.last())
            val meaning = when (status) {
                "9000" -> text(R.string.status_success)
                "6A82" -> text(R.string.status_missing)
                "6982" -> text(R.string.status_denied)
                "6985" -> text(R.string.status_conditions)
                else -> text(R.string.status_stopped)
            }
            log("SW=$status — $meaning")
            return if (status == "9000") reply.copyOf(reply.size - 2) else null
        }

        request(text(R.string.select_app), 0, 0xA4, 4, 0, 7,
            0xD2, 0x76, 0, 0, 0x85, 1, 1, 0)
            ?: return text(R.string.app_failed)
        request(text(R.string.select_cc), 0, 0xA4, 0, 0x0C, 2, 0xE1, 3)
            ?: return text(R.string.cc_failed)
        val cc = request(text(R.string.read_cc), 0, 0xB0, 0, 0, 15)
            ?: return text(R.string.read_cc_error)
        fun u(i: Int) = cc[i].toInt() and 255
        fun word(i: Int) = u(i) * 256 + u(i + 1)
        if (cc.size != 15 || word(0) < 15) return text(R.string.invalid_cc)
        log(text(R.string.type4_version, u(2) shr 4, u(2) and 15))
        log(text(R.string.cc_length, word(0)))
        if (u(7) != 4 || u(8) != 6) return text(R.string.unsupported_cc)
        fun access(code: Int) = when (code) {
            0 -> text(R.string.access_free)
            255 -> text(R.string.access_blocked)
            else -> text(R.string.access_code, code)
        }
        log(text(R.string.file_size, word(11)))
        log(text(R.string.file_access, access(u(13)), access(u(14))))
        if (u(13) != 0) return text(R.string.read_restricted)
        val maxRead = minOf(word(3), 255)
        val capacity = word(11)
        if (maxRead < 2 || capacity < 2 || word(9) in setOf(0, 0xE102, 0xE103, 0x3F00, 0x3FFF, 0xFFFF))
            return text(R.string.file_invalid)
        request(text(R.string.select_file), 0, 0xA4, 0, 0x0C, 2, u(9), u(10))
            ?: return text(R.string.file_failed)
        fun read(offset: Int, size: Int) = request(text(R.string.read_chunk, offset, size),
            0, 0xB0, offset shr 8, offset and 255, size)?.takeIf { it.size == size }
        val header = read(0, 2) ?: return text(R.string.length_error)
        val length = (header[0].toInt() and 255) * 256 + (header[1].toInt() and 255)
        log(text(R.string.message_length, length))
        if (length == 0) return text(R.string.empty_message)
        if (length > capacity - 2) return text(R.string.too_long)
        if (length > 4096) return text(R.string.diagnostic_limit)
        val message = ByteArray(length)
        var pos = 0
        while (pos < length) {
            val chunk = read(pos + 2, minOf(maxRead, length - pos))
                ?: return text(R.string.chunk_error)
            chunk.copyInto(message, pos)
            pos += chunk.size
        }
        return describe(message)
    }
}
