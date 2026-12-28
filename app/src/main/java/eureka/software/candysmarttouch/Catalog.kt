package eureka.software.candysmarttouch

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.Reader

private val titles = mapOf(
    "EASY_IRON" to R.string.cycle_easy_iron,
    "PERFECT_MIX" to R.string.cycle_perfect_mix,
    "ANTIALLERGY" to R.string.cycle_antiallergy,
    "PERFECT_RAPID_59" to R.string.cycle_perfect_rapid_59,
    "RAPID_14_MIN" to R.string.cycle_rapid_14_min,
    "RAPID_30_MIN" to R.string.cycle_rapid_30_min,
    "RAPID_44_MIN" to R.string.cycle_rapid_44_min,
    "COTTONS" to R.string.cycle_cottons,
    "DELICATES" to R.string.cycle_delicates,
    "RINSE" to R.string.cycle_rinse,
    "DRAIN_SPIN" to R.string.cycle_drain_spin,
    "WOOL_AND_SILK" to R.string.cycle_wool_and_silk,
    "DRY_WOOL" to R.string.cycle_dry_wool,
    "DRY_LOW_HEAT" to R.string.cycle_dry_low_heat,
    "DRY_HIGH_HEAT" to R.string.cycle_dry_high_heat,
    "RAPID_WASH_AND_DRY_59_MIN" to R.string.cycle_rapid_wash_and_dry_59_min,
    "NFC_CARE_AUTO_CLEAN" to R.string.cycle_nfc_care_auto_clean,
    "AIR_REFRESH" to R.string.cycle_air_refresh,
    "ANTI_MITES" to R.string.cycle_anti_mites,
    "BABY" to R.string.cycle_baby,
    "BACKPACKS" to R.string.cycle_backpacks,
    "BATHROBE" to R.string.cycle_bathrobe,
    "CUDDLY_TOYS" to R.string.cycle_cuddly_toys,
    "CURTAINS" to R.string.cycle_curtains,
    "DEHUMIDIFIER" to R.string.cycle_dehumidifier,
    "DELICATES_ANTIALLERGY" to R.string.cycle_delicates_antiallergy,
    "DELICATE_TABLECLOTHS" to R.string.cycle_delicate_tablecloths,
    "DENIM_JEANS" to R.string.cycle_denim_jeans,
    "EASY_IRON_COTTON" to R.string.cycle_easy_iron_cotton,
    "EASY_IRON_SYNTHETICS" to R.string.cycle_easy_iron_synthetics,
    "PLAYSUITS" to R.string.cycle_playsuits,
    "RAPID_60_MIN_DELICATES" to R.string.cycle_rapid_60_min_delicates,
    "REGENERATES_WATERPROOF" to R.string.cycle_regenerates_waterproof,
    "SHIRTS" to R.string.cycle_shirts,
    "SWIMSUITS_AND_BIKINIS" to R.string.cycle_swimsuits_and_bikinis,
    "TABLECLOTHS" to R.string.cycle_tablecloths,
    "TECHNICAL_FABRICS" to R.string.cycle_technical_fabrics,
    "WARM_EMBRACE" to R.string.cycle_warm_embrace,
    "ANTI_ODOR" to R.string.cycle_anti_odor,
    "BABY_SANITIZER" to R.string.cycle_baby_sanitizer,
    "BED_LINEN" to R.string.cycle_bed_linen,
    "BLEACHING" to R.string.cycle_bleaching,
    "CHOCOLATE_STAINS" to R.string.cycle_chocolate_stains,
    "COLORED_ANTI_STAIN" to R.string.cycle_colored_anti_stain,
    "DARK" to R.string.cycle_dark,
    "DOWN_JACKETS" to R.string.cycle_down_jackets,
    "GYM_FIT" to R.string.cycle_gym_fit,
    "LINGERIE" to R.string.cycle_lingerie,
    "MEN_S_TROUSERS" to R.string.cycle_men_s_trousers,
    "NEW_CLOTHES" to R.string.cycle_new_clothes,
    "TIME_SAVER_COTTON" to R.string.cycle_time_saver_cotton,
    "NFC_PROGRAM_RAPID_DELICATES_30_MIN" to R.string.cycle_nfc_program_rapid_delicates_30_min
)

data class Settings(val temperature: Int, val spin: Int, val soil: Int)

class Cycle(private val source: JsonObject, val extra: Boolean, private val text: LocalText,
            private val careProfile: JsonObject? = null) {
    private fun code(key: String) = source[key]?.asString?.toIntOrNull() ?: 0
    val name = source["name"].asString
    val id = (if (extra) "extra." else "main.") + name
    val dry = source["program_type"].asString == "D"
    val selector = code("selector_position")
    val dryingType = code("drying_type")
    // Selector 15 is shared with downloaded programs. Its contents cannot be assumed.
    val canStart = !extra && selector in 1..14 && if (dry) dryingType in setOf(1, 9, 17) else dryingType == 0
    val care = name == "NFC_CARE_AUTO_CLEAN"
    internal val profile = if (extra) source else if (care) careProfile else null
    val combined = name.endsWith("WASH_AND_DRY_59_MIN")
    val kind = when {
        care -> text(R.string.care)
        combined -> text(R.string.wash_dry)
        dry -> text(R.string.dry)
        else -> text(R.string.wash)
    }
    val title = text(titles.getValue(name.removePrefix("NFC_PROGRAM_NAME_").removePrefix("2D_")
        .removePrefix("NFC_PROGRAM_DOWNLOAD_DRY_")))
    val defaults = if (extra) Settings(code("defaulttemp"), code("defaultspeed"), code("defaultsoil"))
        else Settings(code("default_temperature"), code("default_spin_speed"), code("default_soil_level"))
    private val editable = !extra && !dry && !care
    val temperatures = if (editable) (0..code("maximum_temperature")).toList() else listOf(defaults.temperature)
    val speeds = if (editable) (0..code("maximum_spin_speed")).toList() else listOf(defaults.spin)
    val levels = if (editable && code("minimum_soil_level") == 1 && code("maximum_soil_level") == 4)
        listOf(1, 2, 4) else listOf(defaults.soil)

    fun valid(s: Settings) = s.temperature in temperatures && s.spin in speeds && s.soil in levels

    fun duration(s: Settings): String? {
        val suffix = when (s.soil) { 4 -> "max"; 2 -> "medium"; else -> "min" }
        val minutes = code("remaining_time_soil_$suffix")
        return when {
            minutes <= 0 -> null
            minutes < 60 -> text(R.string.minutes, minutes)
            minutes % 60 == 0 -> text(R.string.hours, minutes / 60)
            else -> text(R.string.hours_minutes, minutes / 60, minutes % 60)
        }
    }

    fun summary(s: Settings) = listOfNotNull(
        kind,
        if (!dry && (temperatures.size > 1 || s.temperature > 0)) temperatureLabel(s.temperature, text) else null,
        if (!extra && speeds.size > 1) spinLabel(s.spin, text) else null
    ).joinToString("  ·  ")
}

fun temperatureLabel(code: Int, text: LocalText) = listOf(text(R.string.cold), "20 °C", "30 °C", "40 °C", "60 °C", "90 °C")[code]
fun spinLabel(code: Int, text: LocalText) = if (code == 0) text(R.string.no_spin) else text(R.string.rpm, 300 + code * 100)

data class Catalog(val model: String, val cycles: List<Cycle>) {
    companion object {
        fun read(reader: Reader, text: LocalText): Catalog {
            val root = JsonParser.parseReader(reader).asJsonObject
            require(root["interface_type"].asString == "3D_NFC")
            val stored = root.getAsJsonArray("storable_programs").map { it.asJsonObject }
            val clean = stored.single { it["name"].asString == "NFC_CARE_AUTO_CLEAN" }
            val main = root.getAsJsonArray("programs").map { it.asJsonObject }
                .filter { it["name"].asString != "OFF" }.map { Cycle(it, false, text, clean) }
            val extra = stored.filterNot { it === clean }.map { Cycle(it, true, text) }
            return Catalog(root["model"].asString, main + extra.sortedBy { it.title })
        }
    }
}
