package eureka.software.candysmarttouch

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class MachineIdentityTest {
    @get:Rule val folder = TemporaryFolder()
    private val master = "0123456789012345".toByteArray() + ByteArray(11)

    @Test fun onlyConfirmedMachineMatchesEvenWithSameSuffix() {
        val original = MachineIdentity.read(master)!!
        assertEquals("2345", original.suffix)
        assertFalse(original.matches(null))
        val file = folder.root.resolve("binding")
        assertTrue(original.bindTo(file))
        assertEquals(32L, file.length())
        val other = MachineIdentity.read(master.copyOf().apply { this[0] = 50 })!!
        assertFalse(other.bindTo(file))
        assertFalse(other.matches(file.readBytes()))
        assertTrue(original.matches(file.readBytes()))
        assertTrue(MachineIdentity.read(master.copyOf().apply { this[20] = 3 })!!.matches(file.readBytes()))
        assertTrue(file.delete())
        assertTrue(other.bindTo(file))
        assertFalse(original.matches(file.readBytes()))
    }

    @Test fun acceptsNumericDigitsButRejectsMalformedData() {
        val numeric = ByteArray(27) { (it % 10).toByte() }
        assertEquals("2345", MachineIdentity.read(numeric)?.suffix)
        assertNull(MachineIdentity.read(ByteArray(27)))
        assertNull(MachineIdentity.read(master.copyOf(16)))
        assertNull(MachineIdentity.read(master.copyOf().apply { this[7] = 65 }))
    }
}
