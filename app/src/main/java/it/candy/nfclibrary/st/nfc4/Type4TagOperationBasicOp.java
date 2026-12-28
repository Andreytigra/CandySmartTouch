package it.candy.nfclibrary.st.nfc4;

import android.nfc.Tag;
import android.nfc.TagLostException;
import android.nfc.tech.IsoDep;
import android.util.Log;
import it.candy.nfclibrary.st.ndef.Helper;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class Type4TagOperationBasicOp implements Type4TagIso7816Commands {
    private String TAG;
    public Iso7816_4Err _lasttranscieveAnswer;
    protected Tag currentTag;
    protected IsoDep isoDepCurrentTag;

    public Type4TagOperationBasicOp() {
        this.TAG = "Type4TagOperationBasicOp";
        this.currentTag = null;
        this.isoDepCurrentTag = null;
        this._lasttranscieveAnswer = new Iso7816_4Err();
    }

    public Type4TagOperationBasicOp(Tag tag) {
        this.TAG = "Type4TagOperationBasicOp";
        this.currentTag = null;
        this.isoDepCurrentTag = null;
        this._lasttranscieveAnswer = new Iso7816_4Err();
        this.currentTag = tag;
    }

    public Iso7816_4Err getError() {
        return this._lasttranscieveAnswer;
    }

    public int requestATS() {
        byte[] bArr = {1};
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        IsoDep isoDep = this.isoDepCurrentTag;
        if (isoDep == null) {
            return 0;
        }
        byte b = bArr[0];
        if (b != 1 && b != -86) {
            return 0;
        }
        try {
            if (!isoDep.isConnected()) {
                this.isoDepCurrentTag.close();
                this.isoDepCurrentTag.connect();
            }
            Log.v(this.TAG, "==> requestATS request: " + Helper.ConvertHexByteArrayToString(NdefSelectAppliFrame));
            byte[] bArrTransceive = this.isoDepCurrentTag.transceive(NdefSelectAppliFrame);
            Log.v(this.TAG, "==> answer: " + Helper.ConvertHexByteArrayToString(bArrTransceive));
            if (bArrTransceive[0] == -112 && bArrTransceive[1] == 0) {
                return 1;
            }
            this.isoDepCurrentTag.close();
            return 0;
        } catch (TagLostException e) {
            throw new RuntimeException("fail", e);
        } catch (IOException e2) {
            throw new RuntimeException("fail", e2);
        }
    }

    public byte[] transcievecmd(byte[] bArr) {
        this._lasttranscieveAnswer.reset();
        try {
            if (this.isoDepCurrentTag == null) {
                this.isoDepCurrentTag = IsoDep.get(this.currentTag);
            }
            if (!this.isoDepCurrentTag.isConnected()) {
                this.isoDepCurrentTag.connect();
                this.isoDepCurrentTag.setTimeout(500);
            }
            Log.v(this.TAG, "==> transcievecmd request: " + Helper.ConvertHexByteArrayToString(bArr));
            byte[] bArrTransceive = this.isoDepCurrentTag.transceive(bArr);
            Log.v(this.TAG, "==> answer: " + Helper.ConvertHexByteArrayToString(bArrTransceive));
            return bArrTransceive;
        } catch (IOException unused) {
            Log.d(this.TAG, " Tranceive " + bArr.toString() + " IOexception");
            return null;
        } catch (IllegalStateException unused2) {
            Log.d(this.TAG, " Tranceive " + bArr.toString() + " IllegalStateException");
            return null;
        }
    }

    public int getMaxtranscievecmd(int i) {
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        int maxTransceiveLength = this.isoDepCurrentTag.getMaxTransceiveLength();
        return i > maxTransceiveLength ? maxTransceiveLength : i;
    }

    public void settranscievetimeout(int i) {
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        this.isoDepCurrentTag.setTimeout(i);
    }

    public int gettranscievetimeout() {
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        return this.isoDepCurrentTag.getTimeout();
    }

    public int requestCCSelect() {
        byte[] bArr = {1};
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        byte b = bArr[0];
        if (b != 1 && b != -86) {
            return 0;
        }
        try {
            if (!this.isoDepCurrentTag.isConnected()) {
                this.isoDepCurrentTag.connect();
                this.isoDepCurrentTag.setTimeout(500);
            }
            Log.v(this.TAG, "==> requestCCSelect request: " + Helper.ConvertHexByteArrayToString(CCSelect));
            byte[] bArrTransceive = this.isoDepCurrentTag.transceive(CCSelect);
            Log.v(this.TAG, "==> answer: " + Helper.ConvertHexByteArrayToString(bArrTransceive));
            if (bArrTransceive[0] == -112 && bArrTransceive[1] == 0) {
                return 1;
            }
            this.isoDepCurrentTag.close();
            return 0;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("fail", e);
        }
    }

    public int requestSysSelect() {
        byte[] bArr = {1};
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        byte b = bArr[0];
        if (b != 1 && b != -86) {
            return 0;
        }
        try {
            if (!this.isoDepCurrentTag.isConnected()) {
                this.isoDepCurrentTag.connect();
                this.isoDepCurrentTag.setTimeout(500);
            }
            Log.v(this.TAG, "==> requestSysSelect request: " + Helper.ConvertHexByteArrayToString(SYSSelect));
            byte[] bArrTransceive = this.isoDepCurrentTag.transceive(SYSSelect);
            Log.v(this.TAG, "==> answer: " + Helper.ConvertHexByteArrayToString(bArrTransceive));
            if (bArrTransceive[0] == -112 && bArrTransceive[1] == 0) {
                return 1;
            }
            this.isoDepCurrentTag.close();
            return 0;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("fail", e);
        }
    }

    public int requestCCReadLength() {
        byte[] bArr = {1};
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        byte b = bArr[0];
        if (b != 1 && b != -86) {
            return 0;
        }
        try {
            if (!this.isoDepCurrentTag.isConnected()) {
                this.isoDepCurrentTag.connect();
                this.isoDepCurrentTag.setTimeout(500);
            }
            Log.v(this.TAG, "==> requestCCReadLength request: " + Helper.ConvertHexByteArrayToString(CCReadLength));
            byte[] bArrTransceive = this.isoDepCurrentTag.transceive(CCReadLength);
            Log.v(this.TAG, "==> answer: " + Helper.ConvertHexByteArrayToString(bArrTransceive));
            if (bArrTransceive[2] == -112 && bArrTransceive[3] == 0) {
                return ((bArrTransceive[0] & 255) << 8) + (bArrTransceive[1] & 255);
            }
            this.isoDepCurrentTag.close();
            return 0;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("fail", e);
        }
    }

    public int requestSysReadLength() {
        byte[] bArr = {1};
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        byte b = bArr[0];
        if (b != 1 && b != -86) {
            return 0;
        }
        try {
            if (!this.isoDepCurrentTag.isConnected()) {
                this.isoDepCurrentTag.connect();
                this.isoDepCurrentTag.setTimeout(500);
            }
            Log.v(this.TAG, "==> requestSysReadLength request: " + Helper.ConvertHexByteArrayToString(SYSReadLength));
            byte[] bArrTransceive = this.isoDepCurrentTag.transceive(SYSReadLength);
            Log.v(this.TAG, "==> answer: " + Helper.ConvertHexByteArrayToString(bArrTransceive));
            if (bArrTransceive[2] == -112 && bArrTransceive[3] == 0) {
                return ((bArrTransceive[0] & 255) << 8) + (bArrTransceive[1] & 255);
            }
            this.isoDepCurrentTag.close();
            return 0;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("fail", e);
        }
    }

    private int requestSingleReadBinary(int i, byte[] bArr) {
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        byte[] bArr2 = new byte[readBinary.length];
        System.arraycopy(readBinary, 0, bArr2, 0, readBinary.length);
        bArr2[4] = (byte) (i & 255);
        try {
            if (!this.isoDepCurrentTag.isConnected()) {
                this.isoDepCurrentTag.connect();
                this.isoDepCurrentTag.setTimeout(500);
            }
            Log.v(this.TAG, "==> requestSingleReadBinary request: " + Helper.ConvertHexByteArrayToString(bArr2));
            byte[] bArrTransceive = this.isoDepCurrentTag.transceive(bArr2);
            Log.v(this.TAG, "Read response length: " + bArrTransceive.length);
            if (bArrTransceive[i] == -112 && bArrTransceive[i + 1] == 0) {
                System.arraycopy(bArrTransceive, 0, bArr, 0, i);
                return 1;
            }
            this.isoDepCurrentTag.close();
            return 0;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("fail", e);
        }
    }

    private int requestReadBinary(int i, byte[] bArr, NFCTag nFCTag) {
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        byte[] bArr2 = new byte[readBinary.length];
        short s = nFCTag != null ? nFCTag.getmaxbytesread() : (short) 244;
        System.arraycopy(readBinary, 0, bArr2, 0, readBinary.length);
        int i2 = i;
        int i3 = 0;
        while (i2 > 0) {
            int i4 = i2 > s ? s : i2;
            i2 -= i4;
            bArr2[2] = (byte) ((65280 & i3) >> 8);
            bArr2[3] = (byte) (i3 & 255);
            bArr2[4] = (byte) (i4 & 255);
            try {
                if (!this.isoDepCurrentTag.isConnected()) {
                    this.isoDepCurrentTag.connect();
                    this.isoDepCurrentTag.setTimeout(500);
                }
                Log.v(this.TAG, "==> requestReadBinary request: " + Helper.ConvertHexByteArrayToString(bArr2));
                byte[] bArrTransceive = this.isoDepCurrentTag.transceive(bArr2);
                Log.v(this.TAG, "Read response length: " + bArrTransceive.length);
                if (bArrTransceive[i4] == -112 && (i == 36 || bArrTransceive[i4 + 1] == 0)) {
                    System.arraycopy(bArrTransceive, 0, bArr, i3, i4);
                    i3 += i4;
                } else {
                    this.isoDepCurrentTag.close();
                    return 0;
                }
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException("fail", e);
            }
        }
        return 1;
    }

    public int requestCCRead(int i, byte[] bArr, NFCTag nFCTag) {
        return requestReadBinary(i, bArr, nFCTag);
    }

    public int requestSysRead(int i, byte[] bArr, NFCTag nFCTag) {
        return requestReadBinary(i, bArr, nFCTag);
    }

    public int readNdeflength() {
        byte[] bArr = {1};
        if (this.isoDepCurrentTag == null) {
            this.isoDepCurrentTag = IsoDep.get(this.currentTag);
        }
        byte b = bArr[0];
        if (b != 1 && b != -86) {
            return 0;
        }
        try {
            if (!this.isoDepCurrentTag.isConnected()) {
                this.isoDepCurrentTag.connect();
                this.isoDepCurrentTag.setTimeout(500);
            }
            Log.v(this.TAG, "==> readNdeflength request: " + Helper.ConvertHexByteArrayToString(ndefreadlengthcmd));
            byte[] bArrTransceive = this.isoDepCurrentTag.transceive(ndefreadlengthcmd);
            Log.v(this.TAG, "==> answer: " + Helper.ConvertHexByteArrayToString(bArrTransceive));
            if (bArrTransceive[2] == -112 && bArrTransceive[3] == 0) {
                return ((bArrTransceive[0] & 255) << 8) + (bArrTransceive[1] & 255);
            }
            this.isoDepCurrentTag.close();
            return 0;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("fail", e);
        }
    }

    public int readNdefBinary(byte[] bArr, NFCTag nFCTag) {
        return requestReadBinary(bArr.length, bArr, nFCTag);
    }

    public void closeConnection() {
        if (this.isoDepCurrentTag.isConnected()) {
            try {
                this.isoDepCurrentTag.close();
                this.isoDepCurrentTag = null;
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException("fail", e);
            }
        }
    }
}
