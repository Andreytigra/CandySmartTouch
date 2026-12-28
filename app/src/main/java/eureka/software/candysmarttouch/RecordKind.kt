package eureka.software.candysmarttouch

// Only report recognized type fields. No URI, device identifiers or payload bytes.
internal fun recordKind(text: LocalText, tnf: Int, type: ByteArray, size: Int): String = when {
    tnf == 1 && type.contentEquals(byteArrayOf(0x55)) -> "URI"
    tnf == 1 && type.contentEquals(byteArrayOf(0x54)) -> text(R.string.record_text)
    tnf == 4 && type.contentEquals("candy.com:ctrl".toByteArray()) -> "candy.com:ctrl"
    isMaster(tnf, type, size) ->
        text(R.string.record_master)
    type.size == 1 -> text(R.string.record_type, type[0])
    else -> text(R.string.record_unknown, type.size)
}

internal fun isMaster(tnf: Int, type: ByteArray, size: Int) =
    tnf == 4 && type.contentEquals(byteArrayOf(1)) && size == 27

// Keep one reference in memory only, scoped to the current diagnostics screen.
internal class MasterComparison(private val text: LocalText) {
    private var reference: ByteArray? = null

    fun compare(data: ByteArray): String {
        require(data.size == 27)
        val first = reference
        if (first == null) {
            reference = data.copyOf()
            return text(R.string.first_read)
        }
        val changed = data.indices.count { data[it] != first[it] }
        return text(R.string.compare_read, changed)
    }
}
