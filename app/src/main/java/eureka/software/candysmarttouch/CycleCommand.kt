package eureka.software.candysmarttouch

import it.candy.nfclibrary.classes.NFCUtility
import it.candy.nfclibrary.models.CandyNFCCommandMessage_11_START_PROGRAM_CYCLE
import it.candy.nfclibrary.models.CandyNFCCommandMessage_10_STORE_PROGRAM_CYCLE

internal fun delayCode(steps: Int): Int {
    require(steps in 0..46)
    return if (steps == 0) -1 else steps
}

internal class StoreCommand(c: Cycle) : CandyNFCCommandMessage_10_STORE_PROGRAM_CYCLE() {
    init {
        val profile = requireNotNull(c.profile)
        fun field(key: String, radix: Int = 10) =
            profile[key].asString.removePrefix("0x").toInt(radix).also { require(it in 0..255) }
        init()
        setChartPage(field("chartpage"))
        setSubCycle(field("subcycle"))
        setDefTemp(field("defaulttemp"))
        setMaxTemp(field("maxtemp"))
        setDefSoil(field("defaultsoil"))
        setDefSpin(field("defaultspeed"))
        setMaxSpin(field("maxspeed"))
        setOpt1(field("avopt1", 16))
        setOpt2(field("avopt2", 16))
        setOpt3(field("avopt3", 16))
        // All three load fields are zero on this model. The SDK aliases their setters.
        require((1..3).all { field("charge$it") == 0 })
    }

    override fun correctResponse(bytes: ByteArray): Boolean {
        val expected = data.copyOf()
        expected[4] = 0
        NFCUtility.appendCRC(expected, 4)
        return bytes.contentEquals(expected)
    }

    fun startFor(response: ByteArray?, delay: Int): ByteArray? {
        if (response == null || !response.contentEquals(getResponse(data))) return null
        return CandyNFCCommandMessage_11_START_PROGRAM_CYCLE().apply {
            init()
            setSelector(15)
            setTemperature(defaultTemp)
            setSpin(defaultSpin)
            setSoil(defaultSoil)
            setDry(0)
            setDelay(delayCode(delay))
        }.data
    }
}

internal class CycleCommand(c: Cycle, settings: Settings, delay: Int = 0) : CandyNFCCommandMessage_11_START_PROGRAM_CYCLE() {
    init {
        require(c.canStart && c.valid(settings))
        init()
        setSelector(c.selector)
        setTemperature(settings.temperature)
        setSpin(settings.spin)
        setSoil(settings.soil)
        setDry(c.dryingType)
        setDelay(delayCode(delay))
    }

    // Never interpret the outbound frame, a Master Record or an unrelated reply as an ACK.
    override fun correctResponse(bytes: ByteArray): Boolean {
        val request = data
        if (bytes.size != request.size || bytes.take(4) != request.take(4) ||
            bytes[5] != request[5] || !super.correctResponse(bytes)) return false
        val checked = bytes.copyOf()
        NFCUtility.appendCRC(checked, 4)
        return checked.contentEquals(bytes)
    }
}

internal enum class TransferResult { CANCELLED, UNCERTAIN, WRITTEN }

// One write per confirmation. Completion means the NFC write finished, not that the motor started.
internal class Transfer {
    private enum class State { READY, CHECKING, WRITING, STOPPED }
    private val state = java.util.concurrent.atomic.AtomicReference(State.READY)
    fun claim() = state.compareAndSet(State.READY, State.CHECKING)
    fun stopBeforeWrite(): Boolean = state.getAndSet(State.STOPPED) in listOf(State.READY, State.CHECKING)
    fun stop() { state.set(State.STOPPED) }
    fun send(write: () -> Boolean): TransferResult {
        if (!state.compareAndSet(State.CHECKING, State.WRITING)) return TransferResult.CANCELLED
        try {
            return if (write()) TransferResult.WRITTEN else TransferResult.UNCERTAIN
        } finally {
            stop()
        }
    }
}
