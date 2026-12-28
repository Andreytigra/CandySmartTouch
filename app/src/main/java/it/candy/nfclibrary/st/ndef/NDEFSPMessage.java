package it.candy.nfclibrary.st.ndef;

import android.nfc.FormatException;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.util.Log;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFSPMessage extends NDEFSimplifiedMessage {
    private String TAG;
    private NdefMessage _mNDEFRecordlist;
    private byte[] _mpayload;

    public NDEFSPMessage() {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_SP);
        this.TAG = getClass().getName();
        this._mNDEFRecordlist = null;
        this._mpayload = null;
    }

    public NDEFSPMessage(byte[] bArr) {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_SP);
        this.TAG = getClass().getName();
        this._mpayload = (byte[]) bArr.clone();
        parseSPPayload(bArr);
    }

    private void parseSPPayload(byte[] bArr) {
        try {
            this._mNDEFRecordlist = new NdefMessage(bArr);
        } catch (FormatException e) {
            Log.d(this.TAG, " Cannot parse the payload to retrieve records");
            this._mNDEFRecordlist = null;
            e.printStackTrace();
        }
    }

    public NdefMessage get_mNDEFRecordlist() {
        return this._mNDEFRecordlist;
    }

    public void set_mNDEFRecordlist(NdefMessage ndefMessage) {
        this._mNDEFRecordlist = ndefMessage;
    }

    public byte[] get_mpayload() {
        return this._mpayload;
    }

    public void set_mpayload(byte[] bArr) {
        this._mpayload = bArr;
    }

    public static boolean isSimplifiedMessage(tnf tnfVar, byte[] bArr) {
        return tnfVar == tnf.wellknown && Arrays.equals(bArr, NdefRecord.RTD_SMART_POSTER);
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void setNDEFMessage(tnf tnfVar, byte[] bArr, stnfcndefhandler stnfcndefhandlerVar) {
        if (isSimplifiedMessage(tnfVar, bArr)) {
            parseSPPayload((byte[]) stnfcndefhandlerVar.getpayload(0).clone());
        }
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public NdefMessage getNDEFMessage() {
        if (this._mNDEFRecordlist == null || this._mpayload == null) {
            Log.v(getClass().getName(), "Error in NDEF msg creation: No input Smart Poster message");
            return null;
        }
        return new NdefMessage(new NdefRecord[]{new NdefRecord((short) 1, NdefRecord.RTD_SMART_POSTER, new byte[0], this._mpayload)});
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar) {
        stnfcndefhandlerVar.setNdefRTDSP(this._mpayload);
    }
}
