package eureka.software.candysmarttouch

import androidx.annotation.StringRes

/** Resolves UI strings using the activity's locale, including Android's per-app override. */
fun interface LocalText {
    operator fun invoke(@StringRes id: Int, vararg args: Any): String
}
