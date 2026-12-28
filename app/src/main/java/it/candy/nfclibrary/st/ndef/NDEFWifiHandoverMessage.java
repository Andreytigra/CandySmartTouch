package it.candy.nfclibrary.st.ndef;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.util.Log;
import androidx.core.view.MotionEventCompat;
import it.candy.nfclibrary.models.CandyNFCCommandMessageBase;
import java.io.UnsupportedEncodingException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFWifiHandoverMessage extends NDEFSimplifiedMessage {
    private String TAG;
    public int _KeySharable;
    public String _mEncrKey;
    public String _mMacAddr;
    public int _mNetAuthType;
    public int _mNetEncrType;
    public int _mNetworkIndex;
    public String _mSSID;
    private byte[] _payload;

    public static boolean isSimplifiedMessage(tnf tnfVar, byte[] bArr) {
        return false;
    }

    public void set_mSSID(String str) {
    }

    public int getAuthType() {
        return this._mNetAuthType;
    }

    public int getEncrType() {
        return this._mNetEncrType;
    }

    public String getEncrKey() {
        return this._mEncrKey;
    }

    public NDEFWifiHandoverMessage() {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_WIFIHANDOVER);
        this.TAG = getClass().getName();
        this._mNetworkIndex = 1;
        this._mSSID = "";
        this._mNetAuthType = 0;
        this._mNetEncrType = 0;
        this._mEncrKey = "";
        this._mMacAddr = "";
        this._KeySharable = 0;
        this._payload = null;
    }

    public NDEFWifiHandoverMessage(String str, int i, int i2, String str2) {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_WIFIHANDOVER);
        this.TAG = getClass().getName();
        this._mNetworkIndex = 1;
        this._mSSID = str;
        this._mNetAuthType = i;
        this._mNetEncrType = i2;
        this._mEncrKey = str2;
        this._mMacAddr = "";
        this._KeySharable = 0;
        this._payload = null;
    }

    public String getSSID() {
        return this._mSSID;
    }

    private void parseWifiHandoverMessage(ByteBuffer byteBuffer) {
        byteBuffer.position(0);
        while (byteBuffer.remaining() > 0) {
            try {
                if (byteBuffer.get() != 16) {
                    Log.d(this.TAG, "Missing ID Attribute");
                }
                byte b = byteBuffer.get();
                int i = ((byteBuffer.get() & 255) << 8) + (byteBuffer.get() & 255);
                if (b == 3) {
                    byte[] bArr = new byte[i];
                    byteBuffer.get(bArr);
                    int i2 = 0;
                    for (int i3 = 0; i3 < i; i3++) {
                        i2 = (i2 << 8) + (bArr[i3] & 255);
                    }
                    this._mNetAuthType = i2;
                } else if (b == 32) {
                    byteBuffer.get(new byte[i]);
                } else if (b == 69) {
                    byte[] bArr2 = new byte[i];
                    byteBuffer.get(bArr2);
                    try {
                        this._mSSID = new String(bArr2, "UTF-8");
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                } else if (b != 14) {
                    if (b == 15) {
                        byte[] bArr3 = new byte[i];
                        byteBuffer.get(bArr3);
                        int i4 = 0;
                        for (int i5 = 0; i5 < i; i5++) {
                            i4 = (i4 << 8) + (bArr3[i5] & 255);
                        }
                        this._mNetEncrType = i4;
                    } else if (b == 38) {
                        byteBuffer.get(new byte[i]);
                    } else if (b == 39) {
                        byte[] bArr4 = new byte[i];
                        byteBuffer.get(bArr4);
                        try {
                            this._mEncrKey = new String(bArr4, "UTF-8");
                        } catch (UnsupportedEncodingException e2) {
                            e2.printStackTrace();
                        }
                    } else if (b == 73) {
                        byteBuffer.get(new byte[i]);
                    } else if (b == 74) {
                        byteBuffer.get(new byte[i]);
                    } else {
                        byteBuffer.position((byteBuffer.position() + i) - 1);
                    }
                }
            } catch (IllegalArgumentException unused) {
                Log.i(this.TAG, "Wifi : invalid Wifi parameter");
                return;
            } catch (BufferUnderflowException unused2) {
                Log.i(this.TAG, "Wifi: payload shorter than expected");
                return;
            }
        }
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void setNDEFMessage(tnf tnfVar, byte[] bArr, stnfcndefhandler stnfcndefhandlerVar) {
        if (isSimplifiedMessage(tnfVar, bArr)) {
            byte[] bArr2 = stnfcndefhandlerVar.getpayload(0);
            ByteBuffer byteBufferAllocate = ByteBuffer.allocate(bArr2.length);
            byteBufferAllocate.put(bArr2);
            parseWifiHandoverMessage(byteBufferAllocate);
        }
    }

    private void serialize() {
        byte[] bArr;
        byte[] bArr2;
        int i;
        byte[] bArr3;
        this._payload = null;
        byte[] bArr4 = {16, CandyNFCCommandMessageBase.GET_DW_BUZZER_MUTING, 0, 1, 16};
        byte[] bArr5 = {16, CandyNFCCommandMessageBase.FAT_START_PROGRAM_CYCLE, 0, 1, 1};
        byte[] bArr6 = {16, CandyNFCCommandMessageBase.SET_DW_WATER_HARDNESS};
        byte[] bArr7 = {16, CandyNFCCommandMessageBase.FAT_START_BEZEL_PROGRAM_CYCLE, 0, 0};
        byte[] bArr8 = {16, 32, 0, 6, 0, 0, 0, 0, 0, 0};
        byte[] bArr9 = {16, CandyNFCCommandMessageBase.SET_DW_BUZZER_MUTING, 0, 6, 0, 55, 42, 2, 1, 1};
        byte[] bArr10 = {16, CandyNFCCommandMessageBase.SET_DW_BUZZER_MUTING, 0, 6, 0, 55, 42, 0, 1, 32};
        byte[] bArr11 = new byte[5];
        System.arraycopy(bArr4, 0, bArr11, 0, 5);
        byte[] bArr12 = new byte[4];
        System.arraycopy(new byte[]{16, 14, 0, 0}, 0, bArr12, 0, 4);
        byte[] bArr13 = new byte[5];
        System.arraycopy(bArr5, 0, bArr13, 0, 5);
        int length = this._mSSID.getBytes().length;
        int i2 = 4 + length;
        byte[] bArr14 = new byte[i2];
        System.arraycopy(bArr6, 0, bArr14, 0, 2);
        bArr14[2] = (byte) ((this._mSSID.getBytes().length & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8);
        bArr14[3] = (byte) (this._mSSID.getBytes().length & 255);
        System.arraycopy(this._mSSID.getBytes(), 0, bArr14, 4, this._mSSID.getBytes().length);
        byte[] bArr15 = new byte[6];
        System.arraycopy(new byte[]{16, 3, 0, 2, 0, 0}, 0, bArr15, 0, 6);
        bArr15[5] = (byte) (this._mNetAuthType & 255);
        byte[] bArr16 = new byte[6];
        System.arraycopy(new byte[]{16, 15, 0, 2, 0, 0}, 0, bArr16, 0, 6);
        bArr16[5] = (byte) (this._mNetEncrType & 255);
        int i3 = length + 21;
        String str = this._mEncrKey;
        if (str == null || str.isEmpty()) {
            bArr = bArr15;
            bArr2 = bArr16;
            i = 10;
            bArr3 = null;
        } else {
            int length2 = this._mEncrKey.getBytes().length + 4;
            bArr2 = bArr16;
            bArr3 = new byte[length2];
            System.arraycopy(bArr7, 0, bArr3, 0, 4);
            bArr3[2] = (byte) ((this._mEncrKey.getBytes().length & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8);
            bArr3[3] = (byte) (this._mEncrKey.getBytes().length & 255);
            bArr = bArr15;
            System.arraycopy(this._mEncrKey.getBytes(), 0, bArr3, 4, this._mEncrKey.getBytes().length);
            i3 += length2;
            i = 10;
        }
        byte[] bArr17 = new byte[i];
        System.arraycopy(bArr8, 0, bArr17, 0, i);
        byte[] bArr18 = new byte[20];
        System.arraycopy(bArr9, 0, bArr18, 0, i);
        System.arraycopy(bArr10, 0, bArr18, i, i);
        int i4 = i3 + 30;
        bArr12[2] = (byte) ((i4 & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8);
        bArr12[3] = (byte) (i4 & 255);
        byte[] bArr19 = new byte[i3 + 39];
        this._payload = bArr19;
        System.arraycopy(bArr11, 0, bArr19, 0, 5);
        System.arraycopy(bArr12, 0, this._payload, 5, 4);
        System.arraycopy(bArr13, 0, this._payload, 9, 5);
        System.arraycopy(bArr14, 0, this._payload, 14, i2);
        byte[] bArr20 = bArr;
        System.arraycopy(bArr20, 0, this._payload, length + 18, 6);
        byte[] bArr21 = bArr2;
        System.arraycopy(bArr21, 0, this._payload, length + 24, 6);
        int length3 = length + 30;
        if (bArr3 != null) {
            System.arraycopy(bArr3, 0, this._payload, length3, bArr3.length);
            length3 += bArr3.length;
        }
        System.arraycopy(bArr17, 0, this._payload, length3, 10);
        System.arraycopy(bArr18, 0, this._payload, length3 + 10, 20);
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public NdefMessage getNDEFMessage() {
        serialize();
        return new NdefMessage(new NdefRecord[]{new NdefRecord((short) 2, "application/vnd.wfa.wsc".getBytes(), new byte[0], this._payload)});
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar) {
        serialize();
        stnfcndefhandlerVar.setNdefWiFiHandover(this._payload);
    }
}
