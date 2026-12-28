package eureka.software.candysmarttouch

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    private val cycles = File("src/main/assets/candy-catalog.json").reader().use { Catalog.read(it, russian) }.cycles

    @Test fun catalogIsCompleteAndValid() {
        assertEquals(58, cycles.map { it.id }.distinct().size)
        assertEquals(17, cycles.count { !it.extra })
        assertEquals(21, cycles.count { it.extra && it.dry })
        assertEquals(20, cycles.count { it.extra && !it.dry })
        assertEquals(1, cycles.count { it.care })
        cycles.forEach {
            assertTrue(it.valid(it.defaults))
            assertFalse(it.valid(it.defaults.copy(spin = 99)))
            assertTrue(it.summary(it.defaults).isNotBlank())
            assertEquals(it.extra, it.duration(it.defaults) == null)
        }
    }

    @Test fun rapidAndCottonMatchOriginalApp() {
        val rapid = cycles.filter { it.name.matches(Regex(".*2D_RAPID_\\d+_MIN")) }
        assertEquals(listOf(1,2,4).map { Settings(2,7,it) }, rapid.map { it.defaults })
        assertFalse(rapid.first().valid(Settings(3,7,1)))
        assertTrue(rapid.first().valid(Settings(0,7,1)))
        val cotton = cycles.single { it.name.endsWith("_COTTONS") }
        assertEquals(Settings(3,11,4), cotton.defaults)
        assertEquals("3 ч 51 мин", cotton.duration(cotton.defaults))
        assertEquals("1 ч 56 мин", cotton.duration(cotton.defaults.copy(soil=1)))
        assertEquals("1400 об/мин", spinLabel(cotton.defaults.spin, russian))
    }
}
