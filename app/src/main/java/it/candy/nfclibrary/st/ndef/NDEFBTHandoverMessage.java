package it.candy.nfclibrary.st.ndef;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.util.Log;
import androidx.core.view.MotionEventCompat;
import it.candy.nfclibrary.st.nfc4.stnfchelper;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFBTHandoverMessage extends NDEFSimplifiedMessage {
    private static final LinkedHashMap<String, NDEFDeviceClassCode> SupportedDeviceClassCodesList = new LinkedHashMap<String, NDEFDeviceClassCode>() { // from class: it.candy.nfclibrary.st.ndef.NDEFBTHandoverMessage.1
        {
            put("", NDEFDeviceClassCode.NDEF_RTD_CLASS_UNDEF);
            put("Printer", NDEFDeviceClassCode.NDEF_RTD_CLASS_PRINTER);
            put("Camera", NDEFDeviceClassCode.NDEF_RTD_CLASS_CAMERA);
            put("Smartphone", NDEFDeviceClassCode.NDEF_RTD_CLASS_SMARTPHONE);
            put("Headset", NDEFDeviceClassCode.NDEF_RTD_CLASS_HEADSET);
        }
    };
    private String TAG;
    private byte[] _UUIDClassBuff;
    private byte _UUIDClassList;
    private byte[] _deviceClass;
    private NDEFDeviceClassCode _deviceClassCode;
    private String _deviceName;
    private byte[] _macAddr;
    private byte[] _payload;

    public static boolean isSimplifiedMessage(tnf tnfVar, byte[] bArr) {
        return false;
    }

    public NDEFBTHandoverMessage() {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_BTHANDOVER);
        this.TAG = getClass().getName();
        this._deviceClassCode = NDEFDeviceClassCode.NDEF_RTD_CLASS_UNDEF;
        this._macAddr = null;
        this._deviceName = null;
        this._deviceClass = null;
        this._UUIDClassBuff = null;
        this._UUIDClassList = (byte) 0;
        this._payload = null;
    }

    public NDEFBTHandoverMessage(NDEFDeviceClassCode nDEFDeviceClassCode, byte[] bArr, String str) {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_BTHANDOVER);
        this.TAG = getClass().getName();
        this._deviceClassCode = nDEFDeviceClassCode;
        this._macAddr = (byte[]) bArr.clone();
        this._deviceName = str;
        this._deviceClass = null;
        this._UUIDClassBuff = null;
        this._UUIDClassList = (byte) 0;
        this._payload = null;
    }

    public NDEFBTHandoverMessage(String str, String str2) {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_BTHANDOVER);
        this.TAG = getClass().getName();
        this._deviceClassCode = NDEFDeviceClassCode.NDEF_RTD_CLASS_UNDEF;
        this._macAddr = stnfchelper.hexStringToByteArray(str2.replaceAll(":", ""));
        this._deviceName = str;
        this._deviceClass = null;
        this._UUIDClassBuff = null;
        this._UUIDClassList = (byte) 0;
    }

    public NDEFDeviceClassCode get_deviceClassCode() {
        return this._deviceClassCode;
    }

    public void set_deviceClassCode(NDEFDeviceClassCode nDEFDeviceClassCode) {
        this._deviceClassCode = nDEFDeviceClassCode;
    }

    public byte[] get_macAddr() {
        return this._macAddr;
    }

    public String get_stringmacAddr() {
        return stnfchelper.bytArrayToHex(this._macAddr);
    }

    public void set_macAddr(byte[] bArr) {
        if (bArr != null) {
            this._macAddr = (byte[]) bArr.clone();
        }
    }

    public String get_deviceName() {
        return this._deviceName;
    }

    public void set_deviceName(String str) {
        this._deviceName = str;
    }

    public static ArrayList<String> getSupportedDeviceClassCodesList() {
        return new ArrayList<>(Collections.synchronizedSet(SupportedDeviceClassCodesList.keySet()));
    }

    public static NDEFDeviceClassCode getDeviceClassCodeFromStr(String str) {
        return SupportedDeviceClassCodesList.get(str);
    }

    public static int getURICodePositionInList(NDEFDeviceClassCode nDEFDeviceClassCode) {
        return nDEFDeviceClassCode.ordinal();
    }

    private void parseBtOob(ByteBuffer byteBuffer) {
        try {
            byteBuffer.position(2);
            byte[] bArr = new byte[6];
            byteBuffer.get(bArr);
            for (int i = 0; i < 3; i++) {
                byte b = bArr[i];
                int i2 = 5 - i;
                bArr[i] = bArr[i2];
                bArr[i2] = b;
            }
            this._macAddr = (byte[]) bArr.clone();
            this._deviceName = null;
            while (byteBuffer.remaining() > 0) {
                byte b2 = byteBuffer.get();
                byte b3 = byteBuffer.get();
                if (b3 == 13) {
                    byte[] bArr2 = new byte[3];
                    this._deviceClass = bArr2;
                    byteBuffer.get(bArr2);
                } else {
                    switch (b3) {
                        case 2:
                            this._UUIDClassList = (byte) 2;
                            byte[] bArr3 = new byte[b2 - 1];
                            this._UUIDClassBuff = bArr3;
                            byteBuffer.get(bArr3);
                            break;
                        case 3:
                            this._UUIDClassList = (byte) 3;
                            byte[] bArr4 = new byte[b2 - 1];
                            this._UUIDClassBuff = bArr4;
                            byteBuffer.get(bArr4);
                            break;
                        case 4:
                            this._UUIDClassList = (byte) 4;
                            byte[] bArr5 = new byte[b2 - 1];
                            this._UUIDClassBuff = bArr5;
                            byteBuffer.get(bArr5);
                            break;
                        case 5:
                            this._UUIDClassList = (byte) 5;
                            byte[] bArr6 = new byte[b2 - 1];
                            this._UUIDClassBuff = bArr6;
                            byteBuffer.get(bArr6);
                            break;
                        case 6:
                            this._UUIDClassList = (byte) 6;
                            byte[] bArr7 = new byte[b2 - 1];
                            this._UUIDClassBuff = bArr7;
                            byteBuffer.get(bArr7);
                            break;
                        case 7:
                            this._UUIDClassList = (byte) 7;
                            byte[] bArr8 = new byte[b2 - 1];
                            this._UUIDClassBuff = bArr8;
                            byteBuffer.get(bArr8);
                            break;
                        case 8:
                            byte[] bArr9 = new byte[b2 - 1];
                            byteBuffer.get(bArr9);
                            this._deviceName = new String(bArr9, Charset.forName("UTF-8"));
                            break;
                        case 9:
                            if (this._deviceName == null) {
                                byte[] bArr10 = new byte[b2 - 1];
                                byteBuffer.get(bArr10);
                                this._deviceName = new String(bArr10, Charset.forName("UTF-8"));
                            }
                            break;
                        default:
                            byteBuffer.position((byteBuffer.position() + b2) - 1);
                            break;
                    }
                }
            }
        } catch (IllegalArgumentException unused) {
            Log.i(this.TAG, "BT OOB: invalid BT address");
        } catch (BufferUnderflowException unused2) {
            Log.i(this.TAG, "BT OOB: payload shorter than expected");
        }
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void setNDEFMessage(tnf tnfVar, byte[] bArr, stnfcndefhandler stnfcndefhandlerVar) {
        if (isSimplifiedMessage(tnfVar, bArr)) {
            byte[] bArr2 = stnfcndefhandlerVar.getpayload(0);
            ByteBuffer byteBufferAllocate = ByteBuffer.allocate(bArr2.length);
            byteBufferAllocate.put(bArr2);
            parseBtOob(byteBufferAllocate);
        }
    }

    private void serialize() {
        byte[] bArr;
        byte[] bArr2;
        int i;
        byte[] bArr3 = null;
        this._payload = null;
        int length = this._macAddr.length;
        byte[] bArr4 = new byte[length];
        int i2 = 0;
        while (true) {
            byte[] bArr5 = this._macAddr;
            if (i2 >= bArr5.length) {
                break;
            }
            bArr4[i2] = bArr5[(bArr5.length - i2) - 1];
            i2++;
        }
        String str = this._deviceName;
        if (str == null || str.length() == 0) {
            bArr = null;
        } else {
            bArr = new byte[this._deviceName.getBytes().length + 2];
            bArr[0] = (byte) ((this._deviceName.getBytes().length + 1) & 255);
            bArr[1] = 9;
            System.arraycopy(this._deviceName.getBytes(), 0, bArr, 2, this._deviceName.getBytes().length);
        }
        byte[] bArr6 = this._deviceClass;
        if (bArr6 == null || bArr6.length == 0) {
            bArr2 = null;
        } else {
            bArr2 = new byte[bArr6.length + 2];
            bArr2[0] = (byte) ((bArr6.length + 1) & 255);
            bArr2[1] = 13;
            System.arraycopy(bArr6, 0, bArr2, 2, bArr6.length);
        }
        byte[] bArr7 = this._UUIDClassBuff;
        if (bArr7 != null && bArr7.length != 0) {
            bArr3 = new byte[bArr7.length + 2];
            bArr3[0] = (byte) ((bArr7.length + 1) & 255);
            bArr3[1] = this._UUIDClassList;
            System.arraycopy(bArr7, 0, bArr3, 2, bArr7.length);
        }
        byte[] bArr8 = new byte[(bArr != null ? bArr.length : 0) + length + (bArr2 != null ? bArr2.length : 0) + (bArr3 != null ? bArr3.length : 0) + 2];
        this._payload = bArr8;
        bArr8[1] = (byte) ((bArr8.length & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8);
        bArr8[0] = (byte) (bArr8.length & 255);
        System.arraycopy(bArr4, 0, bArr8, 2, length);
        if (bArr != null) {
            i = length + 2;
            System.arraycopy(bArr, 0, this._payload, i, bArr.length);
        } else {
            i = 2;
        }
        if (bArr2 != null) {
            System.arraycopy(bArr2, 0, this._payload, i + bArr.length, bArr2.length);
            int length2 = bArr.length;
        }
        if (bArr3 != null) {
            System.arraycopy(bArr3, 0, this._payload, length + 2 + bArr.length + bArr2.length, bArr3.length);
        }
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public NdefMessage getNDEFMessage() {
        byte[] bArr;
        byte[] bArr2;
        int i;
        byte[] bArr3 = this._macAddr;
        byte[] bArr4 = null;
        if (bArr3 == null) {
            Log.v(getClass().getName(), "Error in NDEF msg creation: No input URI");
            return null;
        }
        int length = bArr3.length;
        byte[] bArr5 = new byte[length];
        int i2 = 0;
        while (true) {
            byte[] bArr6 = this._macAddr;
            if (i2 >= bArr6.length) {
                break;
            }
            bArr5[i2] = bArr6[(bArr6.length - i2) - 1];
            i2++;
        }
        String str = this._deviceName;
        if (str == null || str.length() == 0) {
            bArr = null;
        } else {
            bArr = new byte[this._deviceName.getBytes().length + 2];
            bArr[0] = (byte) ((this._deviceName.getBytes().length + 1) & 255);
            bArr[1] = 9;
            System.arraycopy(this._deviceName.getBytes(), 0, bArr, 2, this._deviceName.getBytes().length);
        }
        byte[] bArr7 = this._deviceClass;
        if (bArr7 == null || bArr7.length == 0) {
            bArr2 = null;
        } else {
            bArr2 = new byte[bArr7.length + 2];
            bArr2[0] = (byte) ((bArr7.length + 1) & 255);
            bArr2[1] = 13;
            System.arraycopy(bArr7, 0, bArr2, 2, bArr7.length);
        }
        byte[] bArr8 = this._UUIDClassBuff;
        if (bArr8 != null && bArr8.length != 0) {
            bArr4 = new byte[bArr8.length + 2];
            bArr4[0] = (byte) ((bArr8.length + 1) & 255);
            bArr4[1] = this._UUIDClassList;
            System.arraycopy(bArr8, 0, bArr4, 2, bArr8.length);
        }
        int length2 = (bArr != null ? bArr.length : 0) + length + (bArr2 != null ? bArr2.length : 0) + (bArr4 != null ? bArr4.length : 0) + 2;
        byte[] bArr9 = new byte[length2];
        bArr9[1] = (byte) ((65280 & length2) >> 8);
        bArr9[0] = (byte) (length2 & 255);
        System.arraycopy(bArr5, 0, bArr9, 2, length);
        if (bArr != null) {
            i = length + 2;
            System.arraycopy(bArr, 0, bArr9, i, bArr.length);
        } else {
            i = 2;
        }
        if (bArr2 != null) {
            System.arraycopy(bArr2, 0, bArr9, i + bArr.length, bArr2.length);
            int length3 = bArr.length;
        }
        if (bArr4 != null) {
            System.arraycopy(bArr4, 0, bArr9, length + 2 + bArr.length + bArr2.length, bArr4.length);
        }
        return new NdefMessage(new NdefRecord[]{new NdefRecord((short) 2, "application/vnd.bluetooth.ep.oob".getBytes(), new byte[0], bArr9)});
    }

    public void setDeviceClass(byte[] bArr) {
        this._deviceClass = (byte[]) bArr.clone();
    }

    public void setServiceClass(byte b, byte[] bArr) {
        this._UUIDClassBuff = (byte[]) bArr.clone();
        this._UUIDClassList = b;
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar) {
        serialize();
        stnfcndefhandlerVar.setNdefBTHandover(this._payload);
    }
}
