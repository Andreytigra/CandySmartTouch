package eureka.software.candysmarttouch

import it.candy.nfclibrary.classes.NFCUtility
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class CycleCommandTest {
    @Test fun allDownloadsRequireMatchingAcknowledgment() {
        val downloads = catalog.cycles.filter { it.profile != null }
        assertEquals(42, downloads.size)
        for (c in downloads) {
            val cmd = StoreCommand(c)
            val ack = cmd.data.copyOf()
            assertEquals(21, ack.size)
            assertEquals(10, ack[5].toInt())
            assertFalse(cmd.correctResponse(ack))
            assertNull(cmd.startFor(null, 0))
            ack[4] = 0
            NFCUtility.appendCRC(ack, 4)
            assertTrue(cmd.correctResponse(ack))
            val start = cmd.startFor(cmd.getResponse(ack), 0)!!
            assertEquals(11, start[5].toInt())
            assertEquals(15, start[6].toInt())
            assertEquals(ack[8], start[7])
            assertEquals(ack[11], start[8])
            assertEquals(ack[10], start[9])
            assertEquals(-1, start[14].toInt())
            assertEquals(0, start[15].toInt())
            ack[6]++
            NFCUtility.appendCRC(ack, 4)
            assertFalse(cmd.correctResponse(ack))
            assertNull(cmd.startFor(cmd.getResponse(ack), 0))
        }
    }

    @Test fun selfCleanUsesDownloadProfileAndDryingPreservesSubcycle() {
        val clean = StoreCommand(catalog.cycles.single { it.care })
        assertArrayEquals(byteArrayOf(1,0,5,5,2,1,1,0,0,0,0,0,0), clean.getResponse(clean.data))
        val dry = StoreCommand(catalog.cycles.single { it.name.endsWith("DRY_AIR_REFRESH") })
        assertArrayEquals(byteArrayOf(28,96,0,0,0,0,0,0,0,0,0,0,0), dry.getResponse(dry.data))
        assertThrows(IllegalArgumentException::class.java) { StoreCommand(rapid) }
    }

    @Test fun delayIsInHalfHours() {
        for (steps in 1..46) {
            assertEquals(steps, CycleCommand(rapid, rapid.defaults, steps).data[14].toInt())
        }
        assertThrows(IllegalArgumentException::class.java) { delayCode(-1) }
        assertThrows(IllegalArgumentException::class.java) { delayCode(47) }
    }
    private val catalog = File("src/main/assets/candy-catalog.json").reader().use { Catalog.read(it, russian) }
    private val rapid = catalog.cycles.single { it.name.endsWith("RAPID_14_MIN") }

    @Test fun matchesLoggedFrames() {
        val frames = listOf(
            Triple(5, 2, "d4010e02800b0502070100000000ff00f4fe"),
            Triple(6, 2, "d4010e02800b0502070200000000ff00f274"),
            Triple(7, 2, "d4010e02800b0502070400000000ff00ff60"),
            Triple(8, 3, "d4010e02800b06030b0400000000ff009dd7"),
            Triple(5, 0, "d4010e02800b0500070100000000ff00d901"),
            Triple(5, 1, "d4010e02800b0501070100000000ff00ac9d")
        )
        for ((position, temp, expected) in frames) {
            val c = catalog.cycles[position - 1]
            val bytes = CycleCommand(c, c.defaults.copy(temperature = temp)).data
            assertEquals(expected, bytes.joinToString("") { "%02x".format(it) })
        }
    }

    @Test fun validatesSelection() {
        assertEquals(16, catalog.cycles.count { it.canStart })
        for (c in catalog.cycles) {
            if (c.canStart) {
                val data = CycleCommand(c, c.defaults).data
                assertEquals(c.selector, data[6].toInt())
                assertEquals(c.dryingType, data[15].toInt())
            } else assertThrows(IllegalArgumentException::class.java) { CycleCommand(c, c.defaults) }
        }
        assertThrows(IllegalArgumentException::class.java) { CycleCommand(rapid, Settings(5, 7, 1)) }
    }

    @Test fun rejectsEchoShortWrongAndDamagedReplies() {
        val cmd = CycleCommand(rapid, rapid.defaults)
        val bytes = cmd.data.copyOf()
        assertFalse(cmd.correctResponse(bytes))
        assertFalse(cmd.correctResponse(bytes.copyOf(5)))
        bytes[4] = 0
        assertFalse(cmd.correctResponse(bytes))
        NFCUtility.appendCRC(bytes, 4)
        assertTrue(cmd.correctResponse(bytes))
        bytes[5] = 10
        NFCUtility.appendCRC(bytes, 4)
        assertFalse(cmd.correctResponse(bytes))
    }

    @Test fun completesOnWriteAndCannotSendTwice() {
        var writes = 0
        val transfer = Transfer()
        assertTrue(transfer.claim())
        assertFalse(transfer.claim())
        assertEquals(TransferResult.WRITTEN, transfer.send { ++writes == 1 })
        assertEquals(TransferResult.CANCELLED, transfer.send { error("second write") })
        assertEquals(1, writes)
        assertFalse(transfer.claim())
    }

    @Test fun cancellationAndWriteFailure() {
        val transfer = Transfer()
        transfer.claim()
        transfer.stop()
        assertEquals(TransferResult.CANCELLED, transfer.send { error("write") })
        val failure = Transfer()
        failure.claim()
        assertEquals(TransferResult.UNCERTAIN, failure.send { false })
        assertFalse(failure.claim())
    }
}
