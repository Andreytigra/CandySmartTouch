package eureka.software.candysmarttouch

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var nfcAdapter: NfcAdapter? = null
    private var isWriteModeActive = false

    // Your exact 18 bytes from the log entry
    private val hexPayload = "d4010e02800b0502070100000000ff00f4fe"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        val btnPrepareNfc = findViewById<Button>(R.id.btnPrepareNfc)

        // 1. Проверка: Есть ли вообще NFC в самом железе телефона
        if (nfcAdapter == null) {
            Toast.makeText(this, "NFC hardware is not available on this device", Toast.LENGTH_LONG).show()
            btnPrepareNfc.isEnabled = false
            return
        }

        btnPrepareNfc.setOnClickListener {
            // 2. Проверка перед действием: Включен ли NFC прямо сейчас
            if (!nfcAdapter!!.isEnabled) {
                Toast.makeText(this, "Please enable NFC first!", Toast.LENGTH_SHORT).show()

                // Открываем экран системных настроек NFC
                val intent = Intent(android.provider.Settings.ACTION_NFC_SETTINGS)
                startActivity(intent)
            } else {
                // Если всё включено — запускаем ваш стандартный режим записи
                isWriteModeActive = true
                Toast.makeText(this, "Bring the device close to the appliance/tag now", Toast.LENGTH_SHORT).show()
                enableNfcForegroundDispatch()
            }
        }
    }

    // Helper to turn your hex log string into a usable raw byte array
    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        for (i in 0 until len step 2) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
        }
        return data
    }

    private fun enableNfcForegroundDispatch() {
        val intent = Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_MUTABLE)
        val filters = arrayOf(IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED))
        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, filters, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    // This triggers automatically whenever an NFC tag touches the back of the phone
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (isWriteModeActive && NfcAdapter.ACTION_TAG_DISCOVERED == intent.action) {
            val detectedTag: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
            detectedTag?.let {
                if (writeNfcData(it)) {
                    Toast.makeText(this, "Write Successful!", Toast.LENGTH_SHORT).show()
                    isWriteModeActive = false // Reset state
                } else {
                    Toast.makeText(this, "Write Failed. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun writeNfcData(tag: Tag): Boolean {
        val payloadBytes = hexStringToByteArray(hexPayload)

        // Creating an NDEF record with an External Type or MIME type payload
        // Note: If the appliance reads raw data instead of NDEF format,
        // you would need to use MifareUltralight or IsoDep transceive commands instead.
        val ndefRecord = NdefRecord.createMime("application/octet-stream", payloadBytes)
        val ndefMessage = NdefMessage(arrayOf(ndefRecord))

        return try {
            val ndef = Ndef.get(tag)
            if (ndef != null) {
                ndef.connect()
                if (!ndef.isWritable) {
                    return false
                }
                if (ndef.maxSize < ndefMessage.toByteArray().size) {
                    return false
                }
                ndef.writeNdefMessage(ndefMessage)
                ndef.close()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}