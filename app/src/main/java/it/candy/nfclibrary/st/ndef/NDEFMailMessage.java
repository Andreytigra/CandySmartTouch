package it.candy.nfclibrary.st.ndef;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.util.Log;
import java.nio.charset.Charset;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFMailMessage extends NDEFSimplifiedMessage {
    private final byte _ID;
    private String _mContact;
    private String _mMessage;
    private String _mSubject;

    public byte get_ID() {
        return (byte) 6;
    }

    public NDEFMailMessage() {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_MAIL);
        this._ID = (byte) 6;
        this._mContact = "";
        this._mSubject = "";
        this._mMessage = "";
    }

    public NDEFMailMessage(String str, String str2, String str3) {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_MAIL);
        this._ID = (byte) 6;
        this._mContact = str;
        this._mSubject = str2;
        this._mMessage = str3;
    }

    public String get_mContact() {
        return this._mContact;
    }

    public void set_mContact(String str) {
        this._mContact = str;
    }

    public String get_mSubject() {
        return this._mSubject;
    }

    public void set_mSubject(String str) {
        this._mSubject = str;
    }

    public String get_mMessage() {
        return this._mMessage;
    }

    public void set_mMessage(String str) {
        this._mMessage = str;
    }

    public static boolean isSimplifiedMessage(tnf tnfVar, byte[] bArr) {
        return tnfVar == tnf.wellknown && Arrays.equals(bArr, NdefRecord.RTD_URI);
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void setNDEFMessage(tnf tnfVar, byte[] bArr, stnfcndefhandler stnfcndefhandlerVar) {
        if (isSimplifiedMessage(tnfVar, bArr) && stnfcndefhandlerVar.getpayload(0)[0] == 6) {
            byte[] bArr2 = stnfcndefhandlerVar.getpayload(0);
            String str = "";
            this._mContact = "";
            this._mSubject = "";
            this._mMessage = "";
            String[] strArrSplit = new String(bArr2).split("\\?");
            if (strArrSplit[0].isEmpty()) {
                return;
            }
            this._mContact = strArrSplit[0].substring(1);
            if (strArrSplit.length <= 1 || strArrSplit[1].isEmpty()) {
                return;
            }
            if (strArrSplit[1].matches("(subject=).*") || strArrSplit[1].matches("subject=*")) {
                String[] strArrSplit2 = strArrSplit[1].split("subject=");
                String[] strArrSplit3 = strArrSplit2[1].split("\\&body=", 2);
                if (!strArrSplit3[0].isEmpty()) {
                    this._mSubject = strArrSplit3[0];
                    if (strArrSplit3.length > 1 && !strArrSplit3[1].isEmpty()) {
                        str = strArrSplit3[1];
                    }
                    this._mMessage = str;
                    return;
                }
                this._mMessage = strArrSplit2[0];
                return;
            }
            String[] strArrSplit4 = strArrSplit[1].split("&body=", 2);
            if (strArrSplit4.length > 1 && !strArrSplit4[1].isEmpty()) {
                this._mMessage = strArrSplit4[1];
                String[] strArrSplit5 = strArrSplit4[0].split("subject=", 2);
                if (strArrSplit5.length > 1 && !strArrSplit5[1].isEmpty()) {
                    this._mSubject = strArrSplit5[1];
                    return;
                } else {
                    this._mSubject = strArrSplit5[0];
                    return;
                }
            }
            this._mMessage = strArrSplit4[0];
        }
    }

    public void setNDEFMessage(tnf tnfVar, byte[] bArr, byte[] bArr2) {
        if (isSimplifiedMessage(tnfVar, bArr) && bArr2[0] == 6) {
            byte[] bArr3 = (byte[]) bArr2.clone();
            String str = "";
            this._mContact = "";
            this._mSubject = "";
            this._mMessage = "";
            String str2 = new String(bArr3);
            String[] strArrSplit = str2.split("\\?");
            if (strArrSplit[0].isEmpty()) {
                return;
            }
            this._mContact = strArrSplit[0].substring(1);
            if (strArrSplit.length <= 1 || strArrSplit[1].isEmpty()) {
                return;
            }
            if (strArrSplit[1].matches("(subject=).*")) {
                String[] strArrSplit2 = strArrSplit[1].split("subject=");
                String[] strArrSplit3 = strArrSplit2[1].split("\\&body=", 2);
                if (!strArrSplit3[0].isEmpty()) {
                    this._mSubject = strArrSplit3[0];
                    if (strArrSplit3.length > 1 && !strArrSplit3[1].isEmpty()) {
                        str = strArrSplit3[1];
                    }
                    this._mMessage = str;
                    return;
                }
                this._mMessage = strArrSplit2[0];
                return;
            }
            String[] strArrSplit4 = str2.split("body=", 2);
            if (strArrSplit4.length > 1 && !strArrSplit4[1].isEmpty()) {
                this._mMessage = strArrSplit4[1];
            } else {
                this._mMessage = strArrSplit4[0];
            }
        }
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public NdefMessage getNDEFMessage() {
        if (this._mContact.isEmpty()) {
            Log.v(getClass().getName(), "Error in NDEF msg creation: No input Contact");
            return null;
        }
        String str = this._mContact + "?subject=" + this._mSubject + "&body=" + this._mMessage;
        byte[] bArr = new byte[str.getBytes(Charset.forName("US-ASCII")).length + 1];
        bArr[0] = 6;
        System.arraycopy(str.getBytes(Charset.forName("US-ASCII")), 0, bArr, 1, str.getBytes(Charset.forName("US-ASCII")).length);
        return new NdefMessage(new NdefRecord[]{new NdefRecord((short) 1, NdefRecord.RTD_URI, new byte[0], bArr)});
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar) {
        stnfcndefhandlerVar.setNdefRTDURI((byte) 6, this._mContact + "?subject=" + this._mSubject + "&body=" + this._mMessage);
    }
}
