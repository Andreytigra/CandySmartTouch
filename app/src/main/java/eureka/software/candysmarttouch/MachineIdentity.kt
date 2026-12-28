package eureka.software.candysmarttouch

import android.content.Context
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import java.io.File
import java.io.IOException
import java.security.MessageDigest

internal const val MACHINE_MODEL = "GVSW45 485TWHC-S"

internal fun NdefMessage.machineRecord(): ByteArray? {
    val parts = records
    if (parts.size != 2 || parts[0].tnf != NdefRecord.TNF_WELL_KNOWN ||
        !parts[0].type.contentEquals(NdefRecord.RTD_URI)) return null
    val record = parts[1]
    return record.payload.takeIf { isMaster(record.tnf.toInt(), record.type, it.size) }
}

internal class MachineIdentity private constructor(val suffix: String, private val fingerprint: ByteArray) {
    fun matches(saved: ByteArray?) = saved != null && MessageDigest.isEqual(saved, fingerprint)

    fun bindTo(file: File): Boolean {
        return try {
            if (!file.createNewFile()) return false
            file.writeBytes(fingerprint)
            matches(file.readBytes())
        } catch (_: IOException) {
            false
        }
    }

    companion object {
        fun read(master: ByteArray): MachineIdentity? {
            if (master.size != 27) return null
            val digits = master.copyOfRange(0, 16)
            // Candy uses ASCII in getEEPROMData; older records use one numeric digit per byte.
            if (digits.all { it.toInt() in 0..9 }) {
                for (i in digits.indices) digits[i] = (digits[i] + 48).toByte()
            }
            if (!digits.all { it.toInt() in 48..57 } || digits.all { it == digits[0] }) return null
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update("CandySmartTouch:$MACHINE_MODEL:".toByteArray())
            return MachineIdentity(String(digits, 12, 4, Charsets.US_ASCII), digest.digest(digits))
        }
    }
}

internal val Context.machineFile get() = File(noBackupFilesDir, "machine-v1")
internal fun Context.savedMachine(): ByteArray? = try {
    machineFile.takeIf { it.length() == 32L }?.readBytes()
} catch (_: IOException) {
    null
}
