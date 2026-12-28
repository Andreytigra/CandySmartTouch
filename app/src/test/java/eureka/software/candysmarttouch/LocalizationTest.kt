package eureka.software.candysmarttouch

import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test
import org.w3c.dom.Element

private fun resources(folder: String): Map<Int, String> {
    val xml = File("src/main/res/$folder/strings.xml")
    val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml).getElementsByTagName("string")
    return (0 until nodes.length).associate { index ->
        val element = nodes.item(index) as Element
        R.string::class.java.getField(element.getAttribute("name")).getInt(null) to element.textContent
    }
}

private val ruStrings by lazy { resources("values-ru") }
private val enStrings by lazy { resources("values") }
internal val russian = LocalText { id, args -> ruStrings.getValue(id).format(Locale.ROOT, *args) }
private val english = LocalText { id, args -> enStrings.getValue(id).format(Locale.ROOT, *args) }

class LocalizationTest {
    @Test fun matchingTranslationsAndPlaceholders() {
        assertTrue(enStrings.size > 200)
        assertEquals(enStrings.keys, ruStrings.keys)
        val placeholder = Regex("""%\d+\$[0-9]*[sdX]""")
        for ((key, value) in enStrings) {
            assertFalse(Regex("[а-яё]", RegexOption.IGNORE_CASE).containsMatchIn(value))
            assertEquals(value, placeholder.findAll(value).map { it.value }.sorted().toList(),
                placeholder.findAll(ruStrings.getValue(key)).map { it.value }.sorted().toList())
        }
    }

    @Test fun sameProgramsAndCommandsInBothLanguages() {
        fun catalog(text: LocalText) = File("src/main/assets/candy-catalog.json").reader().use {
            Catalog.read(it, text).cycles.associateBy { cycle -> cycle.id }
        }
        val ru = catalog(russian)
        val en = catalog(english)
        assertEquals(58, en.size)
        assertEquals(ru.keys, en.keys)
        for ((id, cycle) in en) {
            val other = ru.getValue(id)
            assertNotEquals(cycle.title, other.title)
            assertEquals(cycle.canStart, other.canStart)
            assertEquals(cycle.defaults, other.defaults)
            assertEquals(cycle.speeds, other.speeds)
            assertEquals(cycle.temperatures, other.temperatures)
            if (cycle.canStart) assertArrayEquals(CycleCommand(cycle, cycle.defaults).data,
                CycleCommand(other, other.defaults).data)
            else assertArrayEquals(StoreCommand(cycle).data, StoreCommand(other).data)
        }
        val cotton = en.values.single { it.title == "Cottons" }
        assertEquals("3 hr 51 min", cotton.duration(cotton.defaults))
        assertTrue(cotton.summary(cotton.defaults).contains("1400 rpm"))
        assertEquals("type 0x03", recordKind(english, 4, byteArrayOf(3), 27))
    }
}
