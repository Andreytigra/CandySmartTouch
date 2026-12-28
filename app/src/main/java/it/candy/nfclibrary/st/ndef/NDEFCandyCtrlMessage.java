package it.candy.nfclibrary.st.ndef;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.util.Log;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFCandyCtrlMessage extends NDEFSimplifiedMessage {
    static final String TAG = "NDEFCandyCtrlMessage";
    byte[] _myarrayofBytes;
    int _mynbbytes;

    public NDEFCandyCtrlMessage() {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_EXT_CANDYCTRL);
        this._mynbbytes = 10;
        this._myarrayofBytes = new byte[10];
    }

    public static boolean isSimplifiedMessage(tnf tnfVar, byte[] bArr) {
        return tnfVar == tnf.external && Arrays.equals(bArr, "candy.com:ctrl".getBytes());
    }

    public void parseAndSetNDEFMessage(byte[] bArr) {
        if (bArr != null || bArr.length == 0) {
            int length = bArr.length;
            byte[] bArr2 = this._myarrayofBytes;
            if (length == bArr2.length) {
                System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
                return;
            }
            byte[] bArr3 = new byte[bArr.length];
            this._myarrayofBytes = bArr3;
            System.arraycopy(bArr, 0, bArr3, 0, bArr.length);
            return;
        }
        Log.d(TAG, "Can't set NDEF message from payload");
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void setNDEFMessage(tnf tnfVar, byte[] bArr, stnfcndefhandler stnfcndefhandlerVar) {
        if (isSimplifiedMessage(tnfVar, bArr)) {
            byte[] bArr2 = stnfcndefhandlerVar.getpayload(0);
            int length = bArr2.length;
            byte[] bArr3 = this._myarrayofBytes;
            if (length == bArr3.length) {
                System.arraycopy(bArr2, 0, bArr3, 0, bArr2.length);
                return;
            }
            byte[] bArr4 = new byte[bArr2.length];
            this._myarrayofBytes = bArr4;
            System.arraycopy(bArr2, 0, bArr4, 0, bArr2.length);
            return;
        }
        Log.d(TAG, "Can't set NDEF message from ST ndefHandler object");
    }

    public byte[] serializeNDEFMessage() {
        byte[] bArr = new byte[this._myarrayofBytes.length];
        int i = 0;
        while (true) {
            byte[] bArr2 = this._myarrayofBytes;
            if (i >= bArr2.length) {
                return bArr;
            }
            bArr[i] = bArr2[i];
            i++;
        }
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public NdefMessage getNDEFMessage() {
        byte[] bArrSerializeNDEFMessage = serializeNDEFMessage();
        if (bArrSerializeNDEFMessage == null) {
            Log.v(getClass().getName(), "Error in NDEF msg creation: No input M24Discovery Ctrl Message");
            return null;
        }
        return new NdefMessage(new NdefRecord[]{new NdefRecord((short) 1, NdefRecord.RTD_SMART_POSTER, new byte[0], bArrSerializeNDEFMessage)});
    }

    public NdefMessage getNDEFMessage(String str) {
        byte[] bArrSerializeNDEFMessage = serializeNDEFMessage();
        if (bArrSerializeNDEFMessage == null) {
            Log.v(getClass().getName(), "Error in NDEF msg creation: No input Candy  Ctrl Message");
            return null;
        }
        return new NdefMessage(new NdefRecord[]{NdefRecord.createExternal("candy.com", str, bArrSerializeNDEFMessage)});
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar) {
        stnfcndefhandlerVar.setNdefProprietaryCandyCtrlMsg(serializeNDEFMessage());
    }
}
