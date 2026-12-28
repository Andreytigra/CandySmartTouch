package eureka.software.candysmarttouch

import org.junit.Assert.*
import org.junit.Test

class Type4CheckTest {
    @Test fun stopsWhenReadAccessIsRestricted() {
        val log = mutableListOf<String>()
        val commands = mutableListOf<String>()
        val ok = byteArrayOf(0x90.toByte(), 0)
        Type4Check.run(russian, { cmd ->
            commands.add(cmd.joinToString("") { "%02X".format(it) })
            if (commands.size < 3) ok else
                byteArrayOf(0,15,32,0,59,0,52,4,6,-31,4,2,0,-1,-1) + ok
        }, log::add) { error("Unexpected read") }
        assertEquals(listOf("00A4040007D276000085010100","00A4000C02E103","00B000000F"), commands)
        assertTrue(log.any { "512 байт" in it })
        assertTrue(log.last().contains("запрещено"))
    }

    @Test fun stopsOnFailureOrTruncatedResponse() {
        for (reply in listOf(byteArrayOf(0x69,-126), byteArrayOf(0x6A,-126), byteArrayOf(0))) {
            var calls = 0
            Type4Check.run(russian, { calls++; reply }, {}) { error("Unexpected read") }
            assertEquals(1, calls)
        }
    }

    @Test fun readsOnlyDeclaredBytesFromPublicFile() {
        for (length in listOf(0, 4, 127)) {
            val replies = listOf(byteArrayOf(), byteArrayOf(),
                byteArrayOf(0,15,32,0,3,0,52,4,6,-31,4,0,-128,0,-1),
                byteArrayOf(), byteArrayOf(0,length.toByte()), byteArrayOf(1,2,3), byteArrayOf(4))
            val commands = mutableListOf<String>()
            val result = Type4Check.run(russian, { cmd ->
                commands.add(cmd.joinToString("") { "%02X".format(it) })
                replies[commands.lastIndex] + byteArrayOf(-112,0)
            }, {}) {
                assertArrayEquals(byteArrayOf(1,2,3,4), it)
                "parsed"
            }
            assertEquals("00A4000C02E104", commands[3])
            assertEquals("00B0000002", commands[4])
            if (length == 4) {
                assertEquals(listOf("00B0000203","00B0000501"), commands.drop(5))
                assertEquals("parsed", result)
            } else assertEquals(5, commands.size)
        }
    }
}
