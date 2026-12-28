package it.candy.nfclibrary.st.ndef;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.util.Log;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFDiscoveryKitCtrlMessage extends NDEFSimplifiedMessage {
    public static final int FIXEDNBLED = 4;
    public static final int FIXEDNBTOKENS = 8;
    static final String TAG = "NDEFDiscoveryKit";
    private ledblinkspeed _ledBlinkSpeed;
    private boolean[] _ledBlinkState;
    private boolean[] _ledInitialState;
    private ctrlTockens[] ctrlTockensArray;

    public enum ledblinkspeed {
        OFF,
        LOW,
        MEDIUM,
        HIGH
    }

    public static int getFixednbled() {
        return 4;
    }

    public static int getFixednbtokens() {
        return 8;
    }

    public class ctrlTockens {
        public static final int FIXEDTOKENSIZE = 20;
        private short _backGrColor;
        private short _fontColor;
        private String _label;
        private String _value;

        public ctrlTockens() {
        }

        public String get_label() {
            return this._label;
        }

        public void set_label(String str) {
            this._label = str;
        }

        public String get_value() {
            return this._value;
        }

        public void set_value(String str) {
            this._value = str;
        }

        public short get_fontColor() {
            return this._fontColor;
        }

        public void set_fontColor(short s) {
            this._fontColor = s;
        }

        public short get_backGrColor() {
            return this._backGrColor;
        }

        public void set_backGrColor(short s) {
            this._backGrColor = s;
        }
    }

    public NDEFDiscoveryKitCtrlMessage() {
        super(NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_EXT_M24SRDISCOCTRL);
        this._ledInitialState = new boolean[4];
        for (int i = 0; i < 4; i++) {
            this._ledInitialState[i] = false;
        }
        this._ledBlinkState = new boolean[4];
        for (int i2 = 0; i2 < 4; i2++) {
            this._ledBlinkState[i2] = false;
        }
        this._ledBlinkSpeed = ledblinkspeed.OFF;
        this.ctrlTockensArray = new ctrlTockens[8];
        for (int i3 = 0; i3 < getFixednbtokens(); i3++) {
            this.ctrlTockensArray[i3] = new ctrlTockens();
        }
    }

    public boolean[] get_ledInitialState() {
        return this._ledInitialState;
    }

    public boolean get_ledInitialState(int i) {
        return this._ledInitialState[i];
    }

    public void set_ledInitialState(boolean[] zArr) {
        this._ledInitialState = zArr;
    }

    public void set_ledInitialState(int i, boolean z) {
        this._ledInitialState[i] = z;
    }

    public boolean[] get_ledBlinkState() {
        return this._ledBlinkState;
    }

    public boolean get_ledBlinkState(int i) {
        return this._ledBlinkState[i];
    }

    public void set_ledBlinkState(boolean[] zArr) {
        this._ledBlinkState = zArr;
    }

    public void set_ledBlinkState(int i, boolean z) {
        this._ledBlinkState[i] = z;
    }

    public ledblinkspeed get_ledBlinkSpeed() {
        return this._ledBlinkSpeed;
    }

    public void set_ledBlinkSpeed(ledblinkspeed ledblinkspeedVar) {
        this._ledBlinkSpeed = ledblinkspeedVar;
    }

    public ctrlTockens[] getCtrlTockensArray() {
        return this.ctrlTockensArray;
    }

    public ctrlTockens getCtrlTocken(int i) {
        if (i < 8) {
            return this.ctrlTockensArray[i];
        }
        return null;
    }

    public void setCtrlTockensArray(ctrlTockens[] ctrltockensArr) {
        this.ctrlTockensArray = ctrltockensArr;
    }

    public void setCtrlTockensArray(int i, String str, String str2, short s, short s2) {
        this.ctrlTockensArray[i].set_backGrColor(s);
        this.ctrlTockensArray[i].set_fontColor(s2);
        this.ctrlTockensArray[i].set_label(str);
        this.ctrlTockensArray[i].set_value(str2);
    }

    public void setCtrlTocken(ctrlTockens[] ctrltockensArr) {
        this.ctrlTockensArray = ctrltockensArr;
    }

    public static boolean isSimplifiedMessage(tnf tnfVar, byte[] bArr) {
        return tnfVar == tnf.external && Arrays.equals(bArr, "st.com:m24sr_discovery_democtrl".getBytes());
    }

    public void parseAndSetNDEFMessage(byte[] bArr) {
        if (bArr != null || bArr.length == 0) {
            for (int i = 0; i < 4; i++) {
                byte b = bArr[i];
                if (b == 1) {
                    this._ledInitialState[i] = true;
                    this._ledBlinkState[i] = false;
                } else if (b == 2) {
                    this._ledInitialState[i] = false;
                    this._ledBlinkState[i] = true;
                } else if (b == 3) {
                    this._ledInitialState[i] = true;
                    this._ledBlinkState[i] = true;
                } else {
                    this._ledInitialState[i] = false;
                    this._ledBlinkState[i] = false;
                }
            }
            byte b2 = bArr[4];
            if (b2 == 1) {
                this._ledBlinkSpeed = ledblinkspeed.LOW;
            } else if (b2 == 2) {
                this._ledBlinkSpeed = ledblinkspeed.MEDIUM;
            } else if (b2 == 3) {
                this._ledBlinkSpeed = ledblinkspeed.HIGH;
            } else {
                this._ledBlinkSpeed = ledblinkspeed.OFF;
            }
            int i2 = 5;
            for (int i3 = 0; i3 < 8; i3++) {
                this.ctrlTockensArray[bArr[i2] - 1].set_backGrColor((short) (bArr[i2 + 1] << (bArr[i2 + 2] + 8)));
                this.ctrlTockensArray[bArr[i2] - 1].set_fontColor((short) (bArr[i2 + 3] << (bArr[i2 + 4] + 8)));
                byte[] bArr2 = new byte[20];
                System.arraycopy(bArr, i2 + 5, bArr2, 0, 20);
                String[] strArrSplit = new String(bArr2).split(":");
                this.ctrlTockensArray[bArr[i2] - 1].set_label(strArrSplit[0]);
                if (strArrSplit.length > 1) {
                    this.ctrlTockensArray[bArr[i2] - 1].set_value(strArrSplit[1]);
                }
                i2 += 25;
            }
            return;
        }
        Log.d(TAG, "Can't set NDEF message from payload");
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void setNDEFMessage(tnf tnfVar, byte[] bArr, stnfcndefhandler stnfcndefhandlerVar) {
        if (isSimplifiedMessage(tnfVar, bArr)) {
            byte[] bArr2 = stnfcndefhandlerVar.getpayload(0);
            for (int i = 0; i < 4; i++) {
                byte b = bArr2[i];
                if (b == 1) {
                    this._ledInitialState[i] = true;
                    this._ledBlinkState[i] = false;
                } else if (b == 2) {
                    this._ledInitialState[i] = false;
                    this._ledBlinkState[i] = true;
                } else if (b == 3) {
                    this._ledInitialState[i] = true;
                    this._ledBlinkState[i] = true;
                } else {
                    this._ledInitialState[i] = false;
                    this._ledBlinkState[i] = false;
                }
            }
            byte b2 = bArr2[4];
            if (b2 == 1) {
                this._ledBlinkSpeed = ledblinkspeed.LOW;
            } else if (b2 == 2) {
                this._ledBlinkSpeed = ledblinkspeed.MEDIUM;
            } else if (b2 == 3) {
                this._ledBlinkSpeed = ledblinkspeed.HIGH;
            } else {
                this._ledBlinkSpeed = ledblinkspeed.OFF;
            }
            int i2 = 5;
            for (int i3 = 0; i3 < 8; i3++) {
                this.ctrlTockensArray[bArr2[i2] - 1].set_backGrColor((short) (bArr2[i2 + 1] << (bArr2[i2 + 2] + 8)));
                this.ctrlTockensArray[bArr2[i2] - 1].set_fontColor((short) (bArr2[i2 + 3] << (bArr2[i2 + 4] + 8)));
                byte[] bArr3 = new byte[20];
                System.arraycopy(bArr2, i2 + 5, bArr3, 0, 20);
                String[] strArrSplit = new String(bArr3).split(":");
                this.ctrlTockensArray[bArr2[i2] - 1].set_label(strArrSplit[0]);
                if (strArrSplit.length > 1) {
                    this.ctrlTockensArray[bArr2[i2] - 1].set_value(strArrSplit[1]);
                }
                i2 += 25;
            }
            return;
        }
        Log.d(TAG, "Can't set NDEF message from ST ndefHandler object");
    }

    public byte[] serializeNDEFMessage() {
        int i;
        String str;
        byte[] bytes;
        byte[] bArr = new byte[205];
        int i2 = 0;
        while (true) {
            byte b = 2;
            i = 4;
            if (i2 >= 4) {
                break;
            }
            byte b2 = this._ledInitialState[i2] ? (byte) 1 : (byte) 0;
            bArr[i2] = b2;
            if (!this._ledBlinkState[i2]) {
                b = 0;
            }
            bArr[i2] = (byte) (b2 + b);
            i2++;
        }
        int i3 = AnonymousClass1.$SwitchMap$it$candy$nfclibrary$st$ndef$NDEFDiscoveryKitCtrlMessage$ledblinkspeed[this._ledBlinkSpeed.ordinal()];
        if (i3 == 1) {
            bArr[4] = 1;
        } else if (i3 == 2) {
            bArr[4] = 2;
        } else if (i3 == 3) {
            bArr[4] = 3;
        } else {
            bArr[4] = 0;
        }
        int i4 = 0;
        while (i4 < 8) {
            int i5 = i4 + 1;
            bArr[i + 1] = (byte) i5;
            bArr[i + 2] = (byte) ((this.ctrlTockensArray[i4].get_backGrColor() & 65280) >> 8);
            bArr[i + 3] = (byte) (this.ctrlTockensArray[i4].get_backGrColor() & 255);
            bArr[i + 4] = (byte) ((this.ctrlTockensArray[i4].get_fontColor() & 65280) >> 8);
            bArr[i + 5] = (byte) (this.ctrlTockensArray[i4].get_fontColor() & 255);
            String strSubstring = this.ctrlTockensArray[i4].get_label();
            if (strSubstring.isEmpty()) {
                str = "";
            } else {
                str = ":";
            }
            if (!this.ctrlTockensArray[i4].get_label().isEmpty()) {
                strSubstring = strSubstring + str + this.ctrlTockensArray[i4].get_value();
            }
            if (strSubstring.length() > 20) {
                strSubstring = strSubstring.substring(0, 20);
            } else if (strSubstring.length() < 20) {
                while (strSubstring.length() != 20) {
                    strSubstring = strSubstring + " ";
                }
            }
            try {
                bytes = strSubstring.getBytes("UTF-8");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
                bytes = null;
            }
            if (bytes != null) {
                System.arraycopy(bytes, 0, bArr, i + 6, bytes.length);
            } else {
                Log.d("TAG", "Serial Token " + i4 + " error");
            }
            i += 25;
            i4 = i5;
        }
        return bArr;
    }

    /* JADX INFO: renamed from: it.candy.nfclibrary.st.ndef.NDEFDiscoveryKitCtrlMessage$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$it$candy$nfclibrary$st$ndef$NDEFDiscoveryKitCtrlMessage$ledblinkspeed;

        static {
            int[] iArr = new int[ledblinkspeed.values().length];
            $SwitchMap$it$candy$nfclibrary$st$ndef$NDEFDiscoveryKitCtrlMessage$ledblinkspeed = iArr;
            try {
                iArr[ledblinkspeed.LOW.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$NDEFDiscoveryKitCtrlMessage$ledblinkspeed[ledblinkspeed.MEDIUM.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$NDEFDiscoveryKitCtrlMessage$ledblinkspeed[ledblinkspeed.HIGH.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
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
            Log.v(getClass().getName(), "Error in NDEF msg creation: No input M24Discovery Ctrl Message");
            return null;
        }
        return new NdefMessage(new NdefRecord[]{new NdefRecord((short) 1, NdefRecord.RTD_SMART_POSTER, new byte[0], bArrSerializeNDEFMessage)});
    }

    @Override // it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage
    public void updateSTNDEFMessage(stnfcndefhandler stnfcndefhandlerVar) {
        stnfcndefhandlerVar.setNdefProprietaryExtm24srDiscoveryCtrlMsg(serializeNDEFMessage());
    }
}
