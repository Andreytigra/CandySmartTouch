package eureka.software.candysmarttouch

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.TagLostException
import android.nfc.tech.*
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.core.view.isVisible
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import eureka.software.candysmarttouch.databinding.ActivityDiagnosticsBinding
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.atomic.AtomicBoolean

class DiagnosticsActivity : AppCompatActivity() {
    private val localText = LocalText { id, args -> getString(id, *args) }
    private lateinit var ui: ActivityDiagnosticsBinding
    private val adapter by lazy { NfcAdapter.getDefaultAdapter(this) }
    private val clock = DateTimeFormatter.ofPattern("HH:mm:ss")
    private var scan: AtomicBoolean? = null
    private val comparison = MasterComparison(localText)
    private val timeout = Runnable { stop(getString(R.string.no_tag)) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityDiagnosticsBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.toolbar.setNavigationOnClickListener { finish() }
        ui.machine.text = getString(R.string.machine_model, MACHINE_MODEL)
        ViewCompat.setOnApplyWindowInsetsListener(ui.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ui.report.text = savedInstanceState?.getString("report") ?: "Android ${Build.VERSION.RELEASE}\n"
        if (savedInstanceState == null) {
            getSharedPreferences("catalog-v1", MODE_PRIVATE)
                .getString(StartCycleActivity.LAST_ATTEMPT, null)?.let { ui.report.append("$it\n") }
        }
        ui.pair.setOnClickListener {
            when {
                machineFile.exists() -> MaterialAlertDialogBuilder(this)
                    .setTitle(getString(R.string.unpair_title))
                    .setMessage(getString(R.string.unpair_body))
                    .setNegativeButton(getString(R.string.cancel), null)
                    .setPositiveButton(getString(R.string.remove)) { _, _ ->
                        showResult(if (machineFile.delete()) getString(R.string.unpaired) else getString(R.string.unpair_failed))
                        refreshPairing()
                    }.show()
                adapter?.isEnabled == true -> startScan(pairing = true)
                else -> startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
            }
        }
        ui.check.setOnClickListener {
            when {
                scan != null -> stop(getString(R.string.check_cancelled))
                adapter?.isEnabled == true -> startScan()
                else -> startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
            }
        }
        ui.copy.setOnClickListener {
            getSystemService(ClipboardManager::class.java)
                .setPrimaryClip(ClipData.newPlainText("Candy NFC", ui.report.text.toString()))
            Snackbar.make(ui.root, getString(R.string.log_copied), Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("report", ui.report.text.toString())
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        refreshPairing()
        ui.check.isEnabled = adapter != null
        ui.check.text = if (adapter?.isEnabled == false) getString(R.string.enable_nfc) else getString(R.string.check_nfc)
        ui.outcome.text = when (adapter?.isEnabled) {
            null -> getString(R.string.no_adapter)
            false -> getString(R.string.nfc_off)
            true -> getString(R.string.nfc_on)
        }
        line(ui.outcome.text.toString())
    }

    private fun refreshPairing() {
        val bound = savedMachine() != null
        ui.progress.isVisible = scan != null
        ui.bindingState.text = if (bound) getString(R.string.paired) else getString(R.string.not_paired)
        ui.pair.isEnabled = scan == null && (adapter != null || machineFile.exists())
        ui.pair.text = when {
            bound -> getString(R.string.unpair)
            machineFile.exists() -> getString(R.string.reset_pair)
            else -> getString(R.string.pair_nfc)
        }
    }

    private fun confirm(identity: MachineIdentity) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.pair_question, MACHINE_MODEL))
            .setMessage(getString(R.string.pair_prompt, identity.suffix))
            .setNegativeButton(getString(R.string.cancel), null)
            .setPositiveButton(getString(R.string.match)) { _, _ ->
                showResult(if (identity.bindTo(machineFile)) getString(R.string.paired) else getString(R.string.pair_failed))
                refreshPairing()
            }.show()
    }

    override fun onPause() {
        stop(getString(R.string.check_stopped))
        super.onPause()
    }

    private fun line(text: String) {
        val entry = "${LocalTime.now().format(clock)}  $text"
        Log.i("CandyNFC", entry)
        ui.report.append("$entry\n")
        ui.scroll.post { ui.scroll.scrollTo(0, ui.report.height) }
    }

    private fun showResult(text: String) {
        ui.outcome.text = text
        line(text)
    }

    private fun stop(result: String) {
        if (scan == null) return
        scan = null
        ui.root.removeCallbacks(timeout)
        runCatching { adapter?.disableReaderMode(this) }
            .onFailure { line(getString(R.string.reader_stop, it.javaClass.simpleName)) }
        ui.check.setText(R.string.check_nfc)
        refreshPairing()
        showResult(result)
    }

    private fun startScan(pairing: Boolean = false) {
        val session = AtomicBoolean()
        scan = session
        refreshPairing()
        ui.check.text = getString(R.string.cancel_scan)
        ui.outcome.text = if (pairing) getString(R.string.pair_hold) else getString(R.string.waiting_tag)
        line(ui.outcome.text.toString())
        ui.root.postDelayed(timeout, 30_000)
        val flags = NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or
            NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V
        try {
            adapter!!.enableReaderMode(this, { tag ->
                if (session.compareAndSet(false, true)) {
                    runOnUiThread {
                        if (scan === session) {
                            ui.root.removeCallbacks(timeout)
                            line(getString(R.string.tag_found, tag.techList.joinToString { it.substringAfterLast('.') }))
                        }
                    }
                    var master: ByteArray? = null
                    val result = inspect(tag, { text ->
                        runOnUiThread { if (scan === session) line(text) }
                    }, { master = it })
                    runOnUiThread {
                        if (scan === session) {
                            stop(result)
                            val record = master
                            val identity = record?.let(MachineIdentity::read)
                            val saved = savedMachine()
                            if (record != null) line(comparison.compare(record))
                            when {
                                identity == null && record != null ->
                                    showResult(getString(R.string.invalid_serial))
                                identity != null && pairing -> confirm(identity)
                                identity != null && saved != null ->
                                    showResult(if (identity.matches(saved)) getString(R.string.paired_match) else getString(R.string.different_machine))
                            }
                        }
                    }
                }
            }, flags, null)
        } catch (e: Exception) {
            stop(getString(R.string.reader_start_error, e.javaClass.simpleName))
        }
    }

    // ReaderCallback runs off the UI thread. Never log the tag UID or record payloads.
    private fun inspect(tag: Tag, log: (String) -> Unit, onMaster: (ByteArray) -> Unit): String {
        var stage = getString(R.string.protocol)
        try {
            val tech: TagTechnology = Ndef.get(tag) ?: IsoDep.get(tag) ?: NfcV.get(tag)
                ?: NfcA.get(tag) ?: NfcB.get(tag) ?: NfcF.get(tag)
                ?: return getString(R.string.unsupported_protocol)
            stage = getString(R.string.connecting, tech.javaClass.simpleName)
            log(stage)
            tech.use {
                tech.connect()
                log(getString(R.string.connected))
                if (tech is IsoDep) {
                    stage = getString(R.string.type4_check)
                    log(getString(R.string.no_android_ndef, stage))
                    return Type4Check.run(localText, tech::transceive, log) { bytes ->
                        try {
                            describe(android.nfc.NdefMessage(bytes), log, onMaster)
                        } catch (_: android.nfc.FormatException) {
                            getString(R.string.ndef_parse_error)
                        }
                    }
                }
                if (tech !is Ndef) return getString(R.string.only_connected)
                stage = getString(R.string.reading_ndef)
                log(getString(R.string.capacity, stage, tech.type, tech.maxSize))
                val message = tech.ndefMessage ?: return getString(R.string.no_message)
                return describe(message, log, onMaster)
            }
        } catch (e: TagLostException) {
            return getString(R.string.hold_still, stage)
        } catch (e: Exception) {
            return "$stage: ${e.javaClass.simpleName}"
        }
    }

    private fun describe(message: android.nfc.NdefMessage, log: (String) -> Unit,
                         onMaster: (ByteArray) -> Unit): String {
        log(getString(R.string.records, message.records.size))
        message.records.forEachIndexed { index, record ->
            val size = record.payload.size
            val kind = recordKind(localText, record.tnf.toInt(), record.type, size)
            log(getString(R.string.record_details, index + 1, record.tnf, size, kind))
        }
        val master = message.machineRecord() ?: return getString(R.string.no_candy)
        onMaster(master)
        return getString(R.string.parsed)
    }
}
