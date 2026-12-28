package eureka.software.candysmarttouch

import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import com.google.android.material.button.MaterialButton
import eureka.software.candysmarttouch.databinding.ActivityStartCycleBinding
import androidx.core.view.isVisible
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import it.candy.nfclibrary.classes.NFCLibrary
import it.candy.nfclibrary.classes.STDriver
import it.candy.nfclibrary.st.ndef.NDEFCandyCtrlTranspMessage
import it.candy.nfclibrary.st.ndef.stndefwritestatus
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.atomic.AtomicBoolean

class StartCycleActivity : AppCompatActivity() {
    private val localText = LocalText { id, args -> getString(id, *args) }
    companion object {
        // The vendor driver uses a process-wide current tag.
        private val driverBusy = AtomicBoolean()

        internal const val LAST_ATTEMPT = "lastCycleResult"
    }

    private val unknown get() = getString(R.string.unknown_result)
    private val nfc by lazy { NfcAdapter.getDefaultAdapter(this) }
    private lateinit var ui: ActivityStartCycleBinding
    private lateinit var status: TextView
    private lateinit var start: MaterialButton
    private lateinit var back: MaterialButton
    private lateinit var cycle: Cycle
    private lateinit var selected: Settings
    private var store: StoreCommand? = null
    private var uploaded = false
    private var delay = 0
    private var confirmed = false
    private fun delayLabel(steps: Int) = if (steps == 0) getString(R.string.immediate)
        else getString(R.string.delay_value, steps / 2, steps % 2 * 30)
    private var session: Transfer? = null
    private val timeout = Runnable { interruptSession(getString(R.string.timeout)) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val catalog = assets.open("candy-catalog.json").bufferedReader().use { Catalog.read(it, localText) }
        val c = catalog.cycles.singleOrNull { it.id == intent.getStringExtra("cycle") }
        val params = intent.getIntArrayExtra("settings")
        if (catalog.model != MACHINE_MODEL || c == null || (!c.canStart && c.profile == null) || params?.size != 3) {
            finish()
            return
        }
        val settings = Settings(params[0], params[1], params[2])
        if (!c.valid(settings)) {
            finish()
            return
        }
        cycle = c
        selected = settings
        if (c.profile != null) store = StoreCommand(c)
        ui = ActivityStartCycleBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.toolbar.setNavigationOnClickListener { finish() }
        ViewCompat.setOnApplyWindowInsetsListener(ui.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ui.machine.text = getString(R.string.machine_model, catalog.model)
        ui.machine.setCompoundDrawablesRelativeWithIntrinsicBounds(c.icon(), 0, 0, 0)
        ui.title.text = c.title
        val soil = when (settings.soil) { 1 -> getString(R.string.light_lower); 2 -> getString(R.string.medium_lower); else -> getString(R.string.heavy_lower) }
        ui.summary.text = buildString {
            append(c.summary(settings))
            if (c.levels.size > 1) append(getString(R.string.soil_value, soil))
        }
        ui.time.text = c.duration(settings)?.let { getString(R.string.estimated, it) }
        ui.drying.isVisible = c.dry || c.selector == 14
        status = ui.status
        start = ui.actions.confirmLaunch
        back = ui.actions.goBack
        ui.delayField.isVisible = !c.care && store == null
        ui.delay.setSimpleItems((0..46).map(::delayLabel).toTypedArray())
        delay = savedInstanceState?.getInt("delay") ?: 0
        ui.delay.setText(delayLabel(delay), false)
        ui.delay.setOnItemClickListener { _, _, index, _ -> if (!confirmed) delay = index }
        if (store != null) {
            ui.toolbar.setTitle(R.string.upload_title)
            ui.instructionsTitle.setText(R.string.upload_title)
            ui.instructions.setText(R.string.upload_help)
            start.setText(R.string.upload_confirm)
            ui.drying.isVisible = false
        }
        start.setOnClickListener { arm() }
        back.setOnClickListener { finish() }
        if (savedInstanceState?.getBoolean("confirmed") == true) {
            confirmed = true
            ui.delayField.isEnabled = false
            start.isEnabled = false
            status.text = savedInstanceState.getString("result") ?: unknown
        }
    }

    private fun arm() {
        if (savedMachine() == null) {
            status.setText(R.string.no_pair)
            return
        }
        val adapter = nfc
        if (adapter == null || !adapter.isEnabled) {
            status.setText(R.string.no_nfc)
            return
        }
        if (session != null || !start.isEnabled || confirmed) return
        if (uploaded && cycle.care && !ui.emptyDrum.isChecked) return
        confirmed = true
        ui.delayField.isEnabled = false
        ui.emptyDrum.isEnabled = false
        start.isEnabled = false
        val attempt = Transfer()
        session = attempt
        ui.progress.isVisible = true
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        status.setText(R.string.hold_phone)
        back.text = getString(R.string.cancel_wait)
        status.postDelayed(timeout, 30_000)
        try {
            adapter.enableReaderMode(this, { tag ->
                if (attempt.claim()) transfer(attempt, tag)
            }, NfcAdapter.FLAG_READER_NFC_A, null)
        } catch (_: Exception) {
            complete(attempt, getString(R.string.reader_unavailable))
        }
    }

    private fun matches(tag: Tag): Boolean {
        val dep = IsoDep.get(tag) ?: return false
        return dep.use {
            dep.connect()
            var matches = false
            Type4Check.run(localText, dep::transceive, {}) { bytes ->
                val identity = NdefMessage(bytes).machineRecord()?.let(MachineIdentity::read)
                matches = identity?.matches(savedMachine()) == true
                ""
            }
            matches
        }
    }

    private fun transfer(attempt: Transfer, tag: Tag) {
        fun progress(text: String) = runOnUiThread {
            if (session === attempt) {
                status.text = text
                back.text = getString(R.string.close_screen)
            }
        }
        if (!driverBusy.compareAndSet(false, true)) {
            runOnUiThread { complete(attempt, getString(R.string.transfer_busy, unknown)) }
            return
        }
        var writing = false
        var stored = false
        val result = try {
            progress(getString(R.string.checking_tag))
            if (!matches(tag)) {
                getString(R.string.wrong_machine)
            } else {
                STDriver.setCurrentTag(tag)
                STDriver.useSlot(1)
                val profile = store
                val frame = when {
                    profile == null -> CycleCommand(cycle, selected, delay).data
                    !uploaded -> profile.data
                    else -> profile.startFor(NFCLibrary.readCommandResponseMessageFromSlot(1, profile), delay)
                }
                if (frame == null) {
                    runOnUiThread { complete(attempt, getString(R.string.verify_failed)) }
                    return
                }
                val message = NDEFCandyCtrlTranspMessage(frame)
                var writeStatus: stndefwritestatus? = null
                val outcome = attempt.send {
                    writing = true
                    progress(getString(R.string.transferring))
                    writeStatus = NFCLibrary.writeMessageWithStatus(message, 1)
                    writeStatus == stndefwritestatus.WRITE_STATUS_OK
                }
                when (outcome) {
                    TransferResult.CANCELLED -> getString(R.string.cancelled_before)
                    TransferResult.UNCERTAIN -> when (writeStatus) {
                        stndefwritestatus.WRITE_STATUS_ERR_ACCESS_DENIED ->
                            getString(R.string.denied)
                        stndefwritestatus.WRITE_STATUS_ERR_NOT_SUPPORTED,
                        stndefwritestatus.WRITE_STATUS_ERR_LOCKED_TAG_NOT_SUPPORTED ->
                            getString(R.string.unsupported_tag)
                        stndefwritestatus.WRITE_STATUS_ERR_TAG_LOST -> getString(R.string.tag_lost, unknown)
                        else -> getString(R.string.write_unconfirmed, writeStatus, unknown)
                    }
                    TransferResult.WRITTEN -> {
                        stored = profile != null && !uploaded
                        when {
                            stored -> getString(R.string.upload_done)
                            delay > 0 -> getString(R.string.delay_sent, delayLabel(delay))
                            else -> getString(R.string.sent)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            val reason = e.javaClass.simpleName
            if (writing) "$reason. $unknown" else getString(R.string.tag_check_error, reason)
        } finally {
            STDriver.setCurrentTag(null)
            driverBusy.set(false)
        }
        runOnUiThread {
            if (session !== attempt) return@runOnUiThread
            complete(attempt, result)
            if (stored) {
                uploaded = true
                status.postDelayed({
                    if (!isDestroyed && !isFinishing) offerStart()
                }, 5000)
            }
        }
    }

    private fun offerStart() {
        confirmed = false
        ui.toolbar.setTitle(R.string.start_title)
        ui.instructionsTitle.setText(R.string.before_start)
        ui.instructions.setText(R.string.verify_upload)
        ui.delayField.isVisible = !cycle.care
        ui.delayField.isEnabled = true
        ui.drying.isVisible = cycle.dry || cycle.care
        if (cycle.care) ui.drying.setText(R.string.care_note)
        ui.emptyDrum.isVisible = cycle.care
        ui.emptyDrum.isEnabled = true
        ui.emptyDrum.setOnCheckedChangeListener { _, checked -> start.isEnabled = checked && !confirmed }
        status.setText(R.string.wait_confirm)
        start.setText(R.string.confirm_start)
        start.isEnabled = !cycle.care
    }

    private fun interruptSession(reason: String) {
        val attempt = session ?: return
        val outcome = if (attempt.stopBeforeWrite()) getString(R.string.not_sent) else unknown
        complete(attempt, "$reason $outcome")
    }

    private fun complete(attempt: Transfer, result: String) {
        if (session !== attempt) return
        attempt.stop()
        session = null
        ui.progress.isVisible = false
        status.removeCallbacks(timeout)
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        runCatching { nfc?.disableReaderMode(this) }
        status.text = result
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM HH:mm:ss"))
        getSharedPreferences("catalog-v1", MODE_PRIVATE).edit()
            .putString(LAST_ATTEMPT, getString(R.string.last_attempt, timestamp, result)).apply()
        Log.i("CandyNFC", result)
        back.setText(R.string.back)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("confirmed", confirmed || uploaded)
        outState.putInt("delay", delay)
        if (session == null) outState.putString("result", status.text.toString())
        super.onSaveInstanceState(outState)
    }

    override fun onPause() {
        interruptSession(getString(R.string.interrupted))
        super.onPause()
    }
}
