package it.candy.nfclibrary.classes;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import android.util.Log;
import it.candy.nfclibrary.st.nfc4.NFCTag;
import it.candy.nfclibrary.st.nfc4.STNfcTagHandler;
import java.util.Random;

/* JADX INFO: loaded from: classes2.dex */
public class NFCUtility {
    private static final int POLYNOMIAL = 25443;
    private static final int PRESET_VALUE = 65535;

    public static byte[] appendArrays(byte[]... bArr) {
        int length = 0;
        for (byte[] bArr2 : bArr) {
            length += bArr2.length;
        }
        byte[] bArr3 = new byte[length];
        int i = 0;
        for (byte[] bArr4 : bArr) {
            int length2 = bArr4.length;
            System.arraycopy(bArr4, 0, bArr3, i, length2);
            i += length2;
        }
        return bArr3;
    }

    private static byte[] randomData(int i) {
        byte[] bArr = new byte[i];
        new Random().nextBytes(bArr);
        return bArr;
    }

    public static void whitening(byte[] bArr) {
        Log.e("white", Utility.debugArray(bArr));
        byte b = -1;
        byte b2 = 1;
        for (int i = 0; i < bArr.length; i++) {
            bArr[i] = (byte) (bArr[i] ^ b);
            int i2 = 0;
            while (i2 < 8) {
                byte b3 = (byte) ((b & 1) ^ ((b >> 5) & 1));
                b = (byte) (((b >> 1) & 127) | ((b2 << 7) & 128));
                i2++;
                b2 = b3;
            }
        }
    }

    public static void appendCRC(byte[] bArr, int i) {
        int length = (bArr.length - i) - 2;
        byte[] bArr2 = new byte[length];
        System.arraycopy(bArr, i, bArr2, 0, length);
        byte[] bArrIntToByteArray = Utility.intToByteArray(crc16(bArr2));
        int length2 = bArr.length;
        bArr[length2 - 2] = bArrIntToByteArray[0];
        bArr[length2 - 1] = bArrIntToByteArray[1];
    }

    public static int crc16(byte[] bArr) {
        int i = 65535;
        for (byte b : bArr) {
            i ^= b & 255;
            for (int i2 = 0; i2 < 8; i2++) {
                i = (i & 1) != 0 ? (i >>> 1) ^ POLYNOMIAL : i >>> 1;
            }
        }
        return (~i) & 65535;
    }

    public static void updateGPO(boolean z, Tag tag) {
        NFCTag nFCTag = new NFCTag(tag);
        Ndef.get(tag);
        if (nFCTag.setInSelectSysFileState() != 1) {
            Log.e("NFCUtility", "Can not put the tag in SYS selected State");
        }
        ((STNfcTagHandler) nFCTag.getSTTagHandler()).m24srSTStateCtrlcmd(z);
    }

    public static boolean validPack(byte[] bArr, NdefMessage ndefMessage) {
        if (ndefMessage == null) {
            return false;
        }
        NdefRecord[] records = ndefMessage.getRecords();
        if (records.length <= 1) {
            return false;
        }
        byte[] payload = records[1].getPayload();
        Log.e("ABC", ">" + Utility.debugArray(payload) + "<");
        return payload.length == 27 || payload.length == 20;
    }

    public static String[] getEEPROMData(NdefMessage ndefMessage) {
        if (ndefMessage == null) {
            return null;
        }
        NdefRecord[] records = ndefMessage.getRecords();
        if (records.length <= 1) {
            return null;
        }
        byte[] payload = records[1].getPayload();
        if (payload.length == 27) {
            byte[] bArr = new byte[16];
            System.arraycopy(payload, 0, bArr, 0, 16);
            String str = new String(bArr);
            byte[] bArr2 = new byte[1];
            System.arraycopy(payload, 16, bArr2, 0, 1);
            String str2 = new String(bArr2);
            byte[] bArr3 = new byte[8];
            System.arraycopy(payload, 17, bArr3, 0, 8);
            return new String[]{str, str2, new String(bArr3)};
        }
        if (payload.length != 20) {
            return null;
        }
        byte[] bArr4 = new byte[16];
        System.arraycopy(payload, 0, bArr4, 0, 16);
        String str3 = new String(bArr4);
        byte[] bArr5 = new byte[1];
        System.arraycopy(payload, 16, bArr5, 0, 1);
        String str4 = new String(bArr5);
        byte[] bArr6 = new byte[1];
        System.arraycopy(payload, 17, bArr6, 0, 1);
        return new String[]{str3, str4, new String(bArr6)};
    }
}
