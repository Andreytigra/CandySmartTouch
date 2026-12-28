package it.candy.nfclibrary.st.ndef;

import android.nfc.NdefMessage;

/* JADX INFO: loaded from: classes2.dex */
public abstract class NDEFSimplifiedMessage {
    private NDEFSimplifiedMessageType _Type;

    public static boolean isSimplifiedMessage(tnf tnfVar, byte[] bArr) {
        return false;
    }

    public abstract NdefMessage getNDEFMessage();

    public abstract void setNDEFMessage(tnf tnfVar, byte[] bArr, stnfcndefhandler stnfcndefhandlerVar);

    public abstract void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar);

    protected NDEFSimplifiedMessage(NDEFSimplifiedMessageType nDEFSimplifiedMessageType) {
        this._Type = nDEFSimplifiedMessageType;
    }

    public final NDEFSimplifiedMessageType getType() {
        return this._Type;
    }
}
