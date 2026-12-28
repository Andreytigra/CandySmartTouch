package it.candy.nfclibrary.st.ndef;

import android.nfc.NdefMessage;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFMultipleRecordMessage extends NDEFSimplifiedMessage {
    private stnfcndefhandler _mndefHandler;

    public NDEFMultipleRecordMessage() {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MULTIPLE_RECORD);
        this._mndefHandler = null;
    }

    public NDEFMultipleRecordMessage(stnfcndefhandler stnfcndefhandlerVar) {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MULTIPLE_RECORD);
        this._mndefHandler = stnfcndefhandlerVar;
    }

    public void setNdefHandler(stnfcndefhandler stnfcndefhandlerVar) {
        this._mndefHandler = stnfcndefhandlerVar;
    }

    public stnfcndefhandler getNdefHandler() {
        return this._mndefHandler;
    }

    public boolean isSimplifiedMessage() {
        stnfcndefhandler stnfcndefhandlerVar = this._mndefHandler;
        return stnfcndefhandlerVar != null && stnfcndefhandlerVar.getRecordNb() > 1;
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void setNDEFMessage(tnf tnfVar, byte[] bArr, stnfcndefhandler stnfcndefhandlerVar) {
        if (stnfcndefhandlerVar.getRecordNb() > 1) {
            this._mndefHandler = stnfcndefhandlerVar;
        } else {
            this._mndefHandler = null;
        }
    }

    public void setNDEFMessage(tnf tnfVar, byte[] bArr, byte[] bArr2) {
        stnfcndefhandler stnfcndefhandlerVar = new stnfcndefhandler(bArr2);
        if (stnfcndefhandlerVar.getRecordNb() > 1) {
            this._mndefHandler = stnfcndefhandlerVar;
        } else {
            this._mndefHandler = null;
        }
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public NdefMessage getNDEFMessage() {
        stnfcndefhandler stnfcndefhandlerVar = this._mndefHandler;
        if (stnfcndefhandlerVar == null) {
            return null;
        }
        return stnfcndefhandlerVar.getNdefMessage();
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar) {
        this._mndefHandler = stnfcndefhandlerVar;
    }
}
