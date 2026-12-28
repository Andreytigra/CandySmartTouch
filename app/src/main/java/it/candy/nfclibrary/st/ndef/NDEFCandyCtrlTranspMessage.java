package it.candy.nfclibrary.st.ndef;

import android.nfc.FormatException;
import android.nfc.NdefMessage;
import android.util.Log;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFCandyCtrlTranspMessage extends NDEFSimplifiedMessage {
    static final String TAG = "NDEFCandyCtrlMessage";
    byte[] _myarrayofBytes;
    int _mynbbytes;

    public static boolean isSimplifiedMessage(tnf tnfVar, byte[] bArr) {
        return true;
    }

    public NDEFCandyCtrlTranspMessage() {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_EXT_TRANSP_CANDYCTRL);
        this._mynbbytes = 1;
        this._myarrayofBytes = new byte[1];
    }

    public NDEFCandyCtrlTranspMessage(byte[] bArr) {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_EXT_TRANSP_CANDYCTRL);
        this._myarrayofBytes = null;
        this._mynbbytes = 1;
        if (bArr != null) {
            byte[] bArr2 = new byte[bArr.length];
            this._myarrayofBytes = bArr2;
            System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        }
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
        } else {
            try {
                byte[] bArr = new byte[bArrSerializeNDEFMessage.length + 4];
                bArr[0] = -44;
                bArr[1] = 1;
                bArr[2] = (byte) bArrSerializeNDEFMessage.length;
                bArr[3] = 2;
                System.arraycopy(bArrSerializeNDEFMessage, 0, bArr, 4, bArrSerializeNDEFMessage.length);
                return new NdefMessage(bArr);
            } catch (FormatException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public NdefMessage getNDEFMessage(String str) {
        byte[] bArrSerializeNDEFMessage = serializeNDEFMessage();
        if (bArrSerializeNDEFMessage == null) {
            Log.v(getClass().getName(), "Error in NDEF msg creation: No input Candy  Ctrl Message");
        } else {
            try {
                return new NdefMessage(bArrSerializeNDEFMessage);
            } catch (FormatException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar) {
        stnfcndefhandlerVar.setNdefProprietaryCandyTransCtrlMsg(serializeNDEFMessage());
    }
}
