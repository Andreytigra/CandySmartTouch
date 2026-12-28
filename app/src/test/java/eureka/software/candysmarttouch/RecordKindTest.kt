package eureka.software.candysmarttouch

import org.junit.Assert.*
import org.junit.Test

class RecordKindTest {
    @Test fun comparesAgainstFirstSnapshot() {
        val comparison = MasterComparison(russian)
        val bytes = ByteArray(27)
        comparison.compare(bytes)
        bytes[3] = 1
        assertTrue(comparison.compare(bytes).contains("— 1 из 27"))
        assertTrue(comparison.compare(ByteArray(27)).contains("— 0 из 27"))
    }

    @Test fun recognizesHeaderWithoutPayload() {
        assertEquals("URI", recordKind(russian, 1, byteArrayOf(0x55), 35))
        assertTrue(recordKind(russian, 4, byteArrayOf(1), 27).contains("Candy Master"))
        assertFalse(recordKind(russian, 4, byteArrayOf(2), 27).contains("Candy Master"))
        assertFalse(recordKind(russian, 4, byteArrayOf(1), 26).contains("Candy Master"))
        assertFalse(recordKind(russian, 1, byteArrayOf(1), 27).contains("Candy Master"))
        assertEquals("candy.com:ctrl", recordKind(russian, 4, "candy.com:ctrl".toByteArray(), 27))
    }
}
