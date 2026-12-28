package eureka.software.candysmarttouch

import android.app.Application
import com.google.android.material.color.DynamicColors

class SmartTouchApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
