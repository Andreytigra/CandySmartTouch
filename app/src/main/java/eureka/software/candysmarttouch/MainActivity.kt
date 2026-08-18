package eureka.software.candysmarttouch

import eureka.software.candysmarttouch.R

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.tech.Ndef
import android.nfc.Tag
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import it.candy.nfclibrary.classes.NFCLibrary;
import it.candy.nfclibrary.models.StartProgramCommand;

open class CandyNFCCommandMessageBase(private val payload: ByteArray) {
    fun getData(): ByteArray = payload
}

interface NFCSendCommandInterface {
    fun onNFCCommandFailure(exc: Exception, candyNFCCommandMessageBase: CandyNFCCommandMessageBase)
    fun onNFCCommandSuccess(bArr: ByteArray?, candyNFCCommandMessageBase: CandyNFCCommandMessageBase)
    fun onNFCTagPresenceConfirmed(candyNFCCommandMessageBase: CandyNFCCommandMessageBase)
    fun onUpdateJob(i: Int, i2: Int, candyNFCCommandMessageBase: CandyNFCCommandMessageBase)
}

class MainActivity(
    intentFiltersArray: Array<IntentFilter?>?,
    techListsArray: Array<Array<String?>?>?
) : AppCompatActivity() {

    private var nfcAdapter: NfcAdapter? = null
    private var pendingIntent: PendingIntent? = null
    private var intentFiltersArray: Array<IntentFilter?>? = null
    private var techListsArray: Array<Array<String?>?>? = null


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        val intent = Intent(this, javaClass).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val ndef = IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED).apply {
            try {
                addDataType("text/plain")
            } catch (e: IntentFilter.MalformedMimeTypeException) {
                throw RuntimeException("fail", e)
            }
        }
        intentFiltersArray = arrayOf(ndef)

        // Create tech lists for NFC tags
        techListsArray = arrayOf(
            arrayOf(Ndef::class.java.name)
        )

        val btnPrepareNfc = findViewById<Button>(R.id.btnPrepareNfc)

        btnPrepareNfc.setOnClickListener {
            if (nfcAdapter?.isEnabled == false) {
                val intent = Intent(android.provider.Settings.ACTION_NFC_SETTINGS)
                startActivity(intent)
            } else {
                Toast.makeText(this@MainActivity, "Attempting to start washing program", Toast.LENGTH_SHORT).show()

                // Create a command for starting a washing program
                val command = StartProgramCommand(11.toByte()) // START_PROGRAM_CYCLE

                // In a real implementation, this would send the actual NFC command
                NFCLibrary.sendCommand(command, object : it.candy.nfclibrary.interfaces.NFCSendCommandInterface {
                    override fun onNFCCommandFailure(
                        exc: Exception?,
                        candyNFCCommandMessageBase: it.candy.nfclibrary.models.CandyNFCCommandMessageBase?
                    ) {
                        Toast.makeText(this@MainActivity, R.string.program_failed, Toast.LENGTH_SHORT).show()
                    }

                    override fun onNFCCommandSuccess(
                        bArr: ByteArray?,
                        candyNFCCommandMessageBase: it.candy.nfclibrary.models.CandyNFCCommandMessageBase?
                    ) {
                        Toast.makeText(this@MainActivity, R.string.program_started, Toast.LENGTH_SHORT).show()
                    }

                    override fun onNFCTagPresenceConfirmed(
                        candyNFCCommandMessageBase: it.candy.nfclibrary.models.CandyNFCCommandMessageBase?
                    ) {
                        // Tag detected
                    }

                    override fun onUpdateJob(
                        i: Int,
                        i2: Int,
                        candyNFCCommandMessageBase: it.candy.nfclibrary.models.CandyNFCCommandMessageBase?
                    ) {
                        // Update progress
                    }
                })
            }
        }
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        for (i in 0 until len step 2) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
        }
        return data
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }
}