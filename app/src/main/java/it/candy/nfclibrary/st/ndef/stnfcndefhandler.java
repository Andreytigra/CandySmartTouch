package it.candy.nfclibrary.st.ndef;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.util.Log;
import it.candy.nfclibrary.classes.Utility;
import it.candy.nfclibrary.models.CandyNFCCommandMessageBase;
import it.candy.nfclibrary.st.nfc4.stnfchelper;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class stnfcndefhandler {
    final int MAX_SUPPORTED_NDEF_MESSAGE_NB;
    final int MAX_SUPPORTED_NDEF_RECORD_NB;
    private String TAG;
    protected NdefMessage _mNdefMessage;
    protected byte[] buffer;
    protected int mnbndefrecord;
    protected stndefrecord[] mstnfcndefrecord;
    protected ndefError status;

    public int getFilesNb() {
        return 1;
    }

    public class stndefrecord {
        public boolean mMBFlag = false;
        public boolean mMEFlag = false;
        public boolean mCFFlag = false;
        public boolean mSRFlag = false;
        public boolean mILFlag = false;
        public tnf mTNF = tnf.empty;
        public int mtypelength = 0;
        public int mpayloadlength = 0;
        public int mIDLength = 0;
        public byte[] mtype = null;
        public byte[] mid = null;
        public byte[] mpayload = null;
        protected stndefrecstatus status = stndefrecstatus.STATE_NDEFREC_UNSET;
        protected boolean mMBTransparent = false;

        protected void checkTypeLength() {
        }

        stndefrecord() {
        }

        public void setmMBTransparent(boolean z) {
            this.mMBTransparent = z;
        }

        public void setmMBFlag(boolean z) {
            this.mMBFlag = z;
        }

        public void setmMEFlag(boolean z) {
            this.mMEFlag = z;
        }

        public void setmCFFlag(boolean z) {
            this.mCFFlag = z;
        }

        public void setmSRFlag(boolean z) {
            this.mSRFlag = z;
        }

        public void setmILFlag(boolean z) {
            this.mILFlag = z;
        }

        public void setmTNF(tnf tnfVar) {
            this.mTNF = tnfVar;
        }

        public void setMtypelength(int i) {
            this.mtypelength = i;
        }

        public void setMpayloadlength(int i) {
            this.mpayloadlength = i;
        }

        public void setmIDLength(int i) {
            this.mIDLength = i;
        }

        public void setMtype(byte[] bArr) {
            if (bArr == null) {
                this.mtype = null;
            }
            byte[] bArr2 = new byte[bArr.length];
            this.mtype = bArr2;
            System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        }

        public void setMid(byte[] bArr) {
            if (bArr == null) {
                this.mid = null;
            }
            byte[] bArr2 = new byte[bArr.length];
            this.mid = bArr2;
            System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        }

        public void setMpayload(byte[] bArr) {
            if (bArr == null) {
                this.mpayload = null;
            }
            byte[] bArr2 = new byte[bArr.length];
            this.mpayload = bArr2;
            System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        }

        public void setStatus(stndefrecstatus stndefrecstatusVar) {
            this.status = stndefrecstatusVar;
        }

        public byte[] serialize() {
            int length;
            byte iDlength;
            int i;
            if (!this.mMBTransparent) {
                byte[] bArr = {0, 0, 0, 0};
                byte b = isamessagebegin() ? (byte) (-128) : (byte) 0;
                byte b2 = (byte) (isamessageend() ? b | 64 : b & 0xBF);
                byte b3 = (byte) (isachunkedmessage() ? b2 | 32 : b2 & (-33));
                byte b4 = (byte) (isashortrecord() ? b3 | 16 : b3 & 0xEF);
                byte b5 = (byte) (((byte) (isIDpresent() ? b4 | 8 : b4 & (-9))) & (-8));
                switch (AnonymousClass1.$SwitchMap$it$candy$nfclibrary$st$ndef$tnf[this.mTNF.ordinal()]) {
                    case 1:
                        break;
                    case 2:
                        i = b5 | 1;
                        b5 = (byte) i;
                        break;
                    case 3:
                        i = b5 | 2;
                        b5 = (byte) i;
                        break;
                    case 4:
                        i = b5 | 3;
                        b5 = (byte) i;
                        break;
                    case 5:
                        i = b5 | 4;
                        b5 = (byte) i;
                        break;
                    case 6:
                        i = b5 | 5;
                        b5 = (byte) i;
                        break;
                    case 7:
                        i = b5 | 6;
                        b5 = (byte) i;
                        break;
                    case 8:
                        b5 = (byte) (b5 | 7);
                        this.status = stndefrecstatus.STATE_NDEFREC_TNF_RFU_USED;
                        break;
                    default:
                        b5 = b5;
                        this.status = stndefrecstatus.STATE_NDEFREC_TNF_RFU_USED;
                        break;
                }
                byte b6 = (byte) (gettypelength() & 255);
                int length2 = 6;
                if (this.mSRFlag) {
                    bArr[3] = (byte) this.mpayloadlength;
                    length = 3;
                } else {
                    int i2 = this.mpayloadlength;
                    bArr[0] = (byte) (((-16777216) & i2) >> 24);
                    bArr[1] = (byte) ((16711680 & i2) >> 16);
                    bArr[2] = (byte) ((65280 & i2) >> 8);
                    bArr[3] = (byte) (i2 & 255);
                    length = 6;
                }
                if (this.mILFlag) {
                    iDlength = (byte) getIDlength();
                    length++;
                } else {
                    iDlength = 0;
                }
                byte[] bArr2 = this.mtype;
                if (bArr2 != null) {
                    length += bArr2.length;
                }
                byte[] bArr3 = this.mid;
                if (bArr3 != null) {
                    length += bArr3.length;
                }
                byte[] bArr4 = this.mpayload;
                if (bArr4 != null) {
                    length += bArr4.length;
                }
                byte[] bArr5 = new byte[length];
                bArr5[0] = b5;
                bArr5[1] = b6;
                if (this.mSRFlag) {
                    bArr5[2] = bArr[3];
                    length2 = 3;
                } else {
                    System.arraycopy(bArr, 0, bArr5, 2, 4);
                }
                if (this.mILFlag) {
                    bArr5[length2] = (byte) (iDlength & 255);
                    length2++;
                }
                byte[] bArr6 = this.mtype;
                if (bArr6 != null) {
                    System.arraycopy(bArr6, 0, bArr5, length2, bArr6.length);
                    length2 += this.mtype.length;
                }
                byte[] bArr7 = this.mid;
                if (bArr7 != null) {
                    System.arraycopy(bArr7, 0, bArr5, length2, bArr7.length);
                    length2 += this.mid.length;
                }
                byte[] bArr8 = this.mpayload;
                if (bArr8 != null) {
                    System.arraycopy(bArr8, 0, bArr5, length2, bArr8.length);
                }
                return bArr5;
            }
            byte[] bArr9 = this.mpayload;
            byte[] bArr10 = new byte[bArr9 != null ? bArr9.length : 0];
            if (bArr9 != null) {
                System.arraycopy(bArr9, 0, bArr10, 0, bArr9.length);
            }
            return bArr10;
        }

        protected boolean isamessagebegin() {
            return this.mMBFlag;
        }

        protected boolean isamessageend() {
            return this.mMEFlag;
        }

        protected boolean isachunkedmessage() {
            return this.mCFFlag;
        }

        protected boolean isashortrecord() {
            return this.mSRFlag;
        }

        protected boolean isIDpresent() {
            return this.mILFlag;
        }

        protected tnf gettnf() {
            return this.mTNF;
        }

        protected String getTNFtoString() {
            return this.mTNF.toString();
        }

        protected int gettypelength() {
            return this.mtypelength;
        }

        protected int getpayloadlength() {
            return this.mpayloadlength;
        }

        protected int getIDlength() {
            return this.mIDLength;
        }

        protected byte[] getID() {
            if (this.mILFlag) {
                return this.mid;
            }
            return null;
        }

        protected byte[] gettype() {
            if (this.mtypelength != 0) {
                return this.mtype;
            }
            return null;
        }

        protected byte[] getpayload() {
            if (this.mpayloadlength != 0) {
                return this.mpayload;
            }
            return null;
        }

        protected stndefrecstatus getStatus() {
            return this.status;
        }
    }

    /* JADX INFO: renamed from: it.candy.nfclibrary.st.ndef.stnfcndefhandler$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$it$candy$nfclibrary$st$ndef$tnf;

        static {
            int[] iArr = new int[tnf.values().length];
            $SwitchMap$it$candy$nfclibrary$st$ndef$tnf = iArr;
            try {
                iArr[tnf.empty.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$tnf[tnf.wellknown.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$tnf[tnf.media.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$tnf[tnf.uri.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$tnf[tnf.external.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$tnf[tnf.unknow.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$tnf[tnf.unchanged.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$ndef$tnf[tnf.rfu.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }

    public stnfcndefhandler() {
        this.MAX_SUPPORTED_NDEF_MESSAGE_NB = 1;
        this.MAX_SUPPORTED_NDEF_RECORD_NB = 10;
        this.TAG = getClass().getName();
        this.mnbndefrecord = 0;
        this.buffer = null;
        this.mstnfcndefrecord = new stndefrecord[10];
        this.status = ndefError.ERR_NDEF_UNKNOWN;
    }

    public stnfcndefhandler(byte[] bArr) {
        this.MAX_SUPPORTED_NDEF_MESSAGE_NB = 1;
        this.MAX_SUPPORTED_NDEF_RECORD_NB = 10;
        this.TAG = getClass().getName();
        this.mstnfcndefrecord = new stndefrecord[10];
        if (bArr == null || bArr.length == 0) {
            this.status = ndefError.ERR_NDEF_UNKNOWN;
            this.buffer = null;
            setNdefEmpty();
        } else {
            byte[] bArr2 = new byte[bArr.length];
            this.buffer = bArr2;
            System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
            this.status = parseNdefBuffer((short) 0);
        }
        Log.d("NFCC", Utility.debugArray(this.buffer));
    }

    public stnfcndefhandler(byte[] bArr, short s) {
        this.MAX_SUPPORTED_NDEF_MESSAGE_NB = 1;
        this.MAX_SUPPORTED_NDEF_RECORD_NB = 10;
        this.TAG = getClass().getName();
        this.mstnfcndefrecord = new stndefrecord[10];
        if (bArr == null || bArr.length == 0) {
            this.status = ndefError.ERR_NDEF_UNKNOWN;
            this.buffer = null;
            setNdefEmpty();
        } else {
            byte[] bArr2 = new byte[bArr.length];
            this.buffer = bArr2;
            System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
            this.status = parseNdefBuffer(s);
        }
        Log.d("NFCC", Utility.debugArray(this.buffer));
    }

    public void setNdefEmpty() {
        setNdefEmpty(0);
    }

    public void setNdefEmpty(int i) {
        this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
        this.mstnfcndefrecord[i] = new stndefrecord();
        this.mstnfcndefrecord[i].setmSRFlag(true);
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.empty);
        this.mstnfcndefrecord[i].setmIDLength(0);
        this.mstnfcndefrecord[i].setMtypelength(0);
        this.mstnfcndefrecord[i].setMpayloadlength(0);
        this.mstnfcndefrecord[i].setMpayload(null);
        this.buffer = null;
    }

    public void setNdefAar(String str) {
        setNdefAar(str, 0);
    }

    public void setNdefAar(String str, int i) {
        byte[] bytes;
        if (str.isEmpty()) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        int length = str.getBytes().length;
        byte[] bArr = new byte[length];
        System.arraycopy(str.getBytes(), 0, bArr, 0, str.getBytes().length);
        if (length > 255) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.external);
        this.mstnfcndefrecord[i].setMtypelength(15);
        try {
            bytes = "android.com:pkg".getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            Log.d(this.TAG, "Unalbe to convert external type in byte UTF8");
            e.printStackTrace();
            bytes = null;
        }
        this.mstnfcndefrecord[i].setMtype(bytes);
        this.mstnfcndefrecord[i].setmIDLength(0);
        byte[] bArr2 = new byte[length];
        System.arraycopy(bArr, 0, bArr2, 0, length);
        this.mstnfcndefrecord[i].setMpayloadlength(length);
        this.mstnfcndefrecord[i].setMpayload(bArr2);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public void setNdefProprietaryExtm24srDiscoveryCtrlMsg(byte[] bArr) {
        setNdefProprietaryExtm24srDiscoveryCtrlMsg(bArr, 0);
    }

    public void setNdefProprietaryExtm24srDiscoveryCtrlMsg(byte[] bArr, int i) {
        byte[] bytes;
        if (bArr == null || bArr.length == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        if (bArr.length > 255) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.external);
        this.mstnfcndefrecord[i].setMtypelength(31);
        try {
            bytes = "st.com:m24sr_discovery_democtrl".getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            Log.d(this.TAG, "Unalbe to convert external type in byte UTF8");
            e.printStackTrace();
            bytes = null;
        }
        this.mstnfcndefrecord[i].setMtype(bytes);
        this.mstnfcndefrecord[i].setmIDLength(0);
        int length = bArr.length;
        byte[] bArr2 = new byte[length];
        System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        this.mstnfcndefrecord[i].setMpayloadlength(length);
        this.mstnfcndefrecord[i].setMpayload(bArr2);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public void setNdefVCard(String str) {
        setNdefVCard(str, 0);
    }

    public void setNdefVCard(String str, int i) {
        byte[] bytes;
        if (str == null || str.length() == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        Charset.forName("UTF-8");
        if (str.length() > 255) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.media);
        this.mstnfcndefrecord[i].setMtypelength("text/x-vCard".getBytes().length);
        try {
            bytes = "text/x-vCard".getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            Log.d(this.TAG, "Unalbe to convert Vcard type in byte UTF8");
            e.printStackTrace();
            bytes = null;
        }
        this.mstnfcndefrecord[i].setMtype(bytes);
        this.mstnfcndefrecord[i].setmIDLength(0);
        byte[] bArr = new byte[str.getBytes().length];
        System.arraycopy(str.getBytes(), 0, bArr, 0, str.getBytes().length);
        this.mstnfcndefrecord[i].setMpayloadlength(str.getBytes().length);
        this.mstnfcndefrecord[i].setMpayload(bArr);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public void setNdefRTDSP(byte[] bArr) {
        setNdefRTDSP(bArr, 0);
    }

    public void setNdefRTDSP(byte[] bArr, int i) {
        if (bArr == null || bArr.length == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        if (bArr.length > 255) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.wellknown);
        this.mstnfcndefrecord[i].setMtypelength(2);
        this.mstnfcndefrecord[i].setMtypelength("Sp".getBytes().length);
        this.mstnfcndefrecord[i].setMtype("Sp".getBytes());
        this.mstnfcndefrecord[i].setmIDLength(0);
        int length = bArr.length;
        byte[] bArr2 = new byte[length];
        System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        this.mstnfcndefrecord[i].setMpayloadlength(length);
        this.mstnfcndefrecord[i].setMpayload(bArr2);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public void setNdefRTDURI(byte b, String str) {
        setNdefRTDURI(b, str, 0);
    }

    public void setNdefRTDURI(byte b, String str, int i) {
        if (str == null || str.length() == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        Charset charsetForName = Charset.forName("UTF-8");
        if (str.getBytes().length > 254) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.wellknown);
        this.mstnfcndefrecord[i].setMtypelength(1);
        this.mstnfcndefrecord[i].setMtype(new byte[]{CandyNFCCommandMessageBase.GET_TD_WARNINGS});
        this.mstnfcndefrecord[i].setmIDLength(0);
        byte[] bytes = str.getBytes(charsetForName);
        int length = bytes.length + 1;
        byte[] bArr = new byte[length];
        bArr[0] = b;
        System.arraycopy(bytes, 0, bArr, 1, bytes.length);
        this.mstnfcndefrecord[i].setMpayloadlength(length);
        this.mstnfcndefrecord[i].setMpayload(bArr);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public void setNdefBTHandover(byte[] bArr) {
        setNdefBTHandover(bArr, 0);
    }

    public void setNdefBTHandover(byte[] bArr, int i) {
        byte[] bytes;
        if (bArr == null || bArr.length == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        Charset.forName("UTF-8");
        if (bArr.length > 255) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.media);
        this.mstnfcndefrecord[i].setMtypelength("application/vnd.bluetooth.ep.oob".getBytes().length);
        try {
            bytes = "application/vnd.bluetooth.ep.oob".getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            Log.d(this.TAG, "Unalbe to convert BT type in byte UTF8");
            e.printStackTrace();
            bytes = null;
        }
        this.mstnfcndefrecord[i].setMtype(bytes);
        this.mstnfcndefrecord[i].setmIDLength(0);
        this.mstnfcndefrecord[i].setMpayloadlength(bArr.length);
        this.mstnfcndefrecord[i].setMpayload(bArr);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public void setNdefWiFiHandover(byte[] bArr) {
        setNdefWiFiHandover(bArr, 0);
    }

    public void setNdefWiFiHandover(byte[] bArr, int i) {
        byte[] bytes;
        if (bArr == null || bArr.length == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        Charset.forName("UTF-8");
        if (bArr.length > 255) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.media);
        this.mstnfcndefrecord[i].setMtypelength("application/vnd.wfa.wsc".getBytes().length);
        try {
            bytes = "application/vnd.wfa.wsc".getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            Log.d(this.TAG, "Unalbe to convert Wifi type in byte UTF8");
            e.printStackTrace();
            bytes = null;
        }
        this.mstnfcndefrecord[i].setMtype(bytes);
        this.mstnfcndefrecord[i].setmIDLength(0);
        this.mstnfcndefrecord[i].setMpayloadlength(bArr.length);
        this.mstnfcndefrecord[i].setMpayload(bArr);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public void setNdefRTDText(String str) {
        setNdefRTDText(str, 0);
    }

    public void setNdefRTDText(String str, int i) {
        if (str == null || str.length() == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        byte[] bytes = Locale.getDefault().getLanguage().getBytes(Charset.forName("US-ASCII"));
        Charset charsetForName = Charset.forName("UTF-8");
        if (str.length() > 254 - bytes.length) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.wellknown);
        this.mstnfcndefrecord[i].setMtypelength(1);
        this.mstnfcndefrecord[i].setMtype(new byte[]{CandyNFCCommandMessageBase.START_TD_PROGRAM_CYCLE_DRY});
        this.mstnfcndefrecord[i].setmIDLength(0);
        byte[] bytes2 = str.getBytes(charsetForName);
        int length = bytes.length + 1 + bytes2.length;
        byte[] bArr = new byte[length];
        bArr[0] = (byte) ((char) bytes.length);
        System.arraycopy(bytes, 0, bArr, 1, bytes.length);
        System.arraycopy(bytes2, 0, bArr, bytes.length + 1, bytes2.length);
        this.mstnfcndefrecord[i].setMpayloadlength(length);
        this.mstnfcndefrecord[i].setMpayload(bArr);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public ndefError parseNdefBufferIncludingOffset(short s) {
        return parseNdefBuffer(s);
    }

    public ndefError parseNdefBuffer(short s) {
        if (s != 0 && s != 2) {
            return ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
        }
        byte[] bArr = this.buffer;
        if (bArr == null || bArr.length == 0) {
            return ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
        }
        int i = 0;
        while (true) {
            try {
                this.mstnfcndefrecord[i] = new stndefrecord();
                byte b = (byte) (this.buffer[s] & 255);
                this.mstnfcndefrecord[i].mMBFlag = ((byte) (b & 128)) != 128;
                this.mstnfcndefrecord[i].mMEFlag = ((b >> 6) & 1) != 0;
                this.mstnfcndefrecord[i].mCFFlag = ((b >> 5) & 1) != 0;
                this.mstnfcndefrecord[i].mSRFlag = ((b >> 4) & 1) != 0;
                this.mstnfcndefrecord[i].mILFlag = ((b >> 3) & 1) != 0;
                switch (b & 7) {
                    case 0:
                        this.mstnfcndefrecord[i].mTNF = tnf.empty;
                        break;
                    case 1:
                        this.mstnfcndefrecord[i].mTNF = tnf.wellknown;
                        break;
                    case 2:
                        this.mstnfcndefrecord[i].mTNF = tnf.media;
                        break;
                    case 3:
                        this.mstnfcndefrecord[i].mTNF = tnf.uri;
                        break;
                    case 4:
                        this.mstnfcndefrecord[i].mTNF = tnf.external;
                        break;
                    case 5:
                        this.mstnfcndefrecord[i].mTNF = tnf.unknow;
                        break;
                    case 6:
                        this.mstnfcndefrecord[i].mTNF = tnf.unchanged;
                        break;
                    case 7:
                        this.mstnfcndefrecord[i].mTNF = tnf.rfu;
                        this.mstnfcndefrecord[i].status = stndefrecstatus.STATE_NDEFREC_TNF_RFU_USED;
                        break;
                    default:
                        this.mstnfcndefrecord[i].mTNF = tnf.rfu;
                        this.mstnfcndefrecord[i].status = stndefrecstatus.STATE_NDEFREC_TNF_RFU_USED;
                        break;
                }
                short s2 = (short) (s + 1);
                this.mstnfcndefrecord[i].mtypelength = this.buffer[s2] & 255;
                this.mstnfcndefrecord[i].checkTypeLength();
                if (this.mstnfcndefrecord[i].mSRFlag) {
                    byte[] bArr2 = this.buffer;
                    if (s2 <= bArr2.length) {
                        s2 = (short) (s2 + 1);
                        this.mstnfcndefrecord[i].mpayloadlength = bArr2[s2] & 255;
                    }
                } else {
                    for (int i2 = 0; i2 < 4; i2++) {
                        this.mstnfcndefrecord[i].mpayloadlength <<= 8;
                        s2 = (short) (s2 + 1);
                        this.mstnfcndefrecord[i].mpayloadlength += this.buffer[s2] & 255;
                    }
                }
                if (this.mstnfcndefrecord[i].mILFlag) {
                    s2 = (short) (s2 + 1);
                    this.mstnfcndefrecord[i].mIDLength = this.buffer[s2] & 255;
                } else {
                    this.mstnfcndefrecord[i].mIDLength = 0;
                }
                if (this.mstnfcndefrecord[i].mtypelength != 0) {
                    stndefrecord stndefrecordVar = this.mstnfcndefrecord[i];
                    stndefrecordVar.mtype = new byte[stndefrecordVar.mtypelength];
                    short s3 = (short) (s2 + 1);
                    System.arraycopy(this.buffer, s3, this.mstnfcndefrecord[i].mtype, 0, this.mstnfcndefrecord[i].mtypelength);
                    s2 = (short) (s3 + (this.mstnfcndefrecord[i].mtypelength - 1));
                } else {
                    this.mstnfcndefrecord[i].mtype = null;
                }
                if (this.mstnfcndefrecord[i].mIDLength != 0) {
                    stndefrecord stndefrecordVar2 = this.mstnfcndefrecord[i];
                    stndefrecordVar2.mid = new byte[stndefrecordVar2.mIDLength];
                    short s4 = (short) (s2 + 1);
                    System.arraycopy(this.buffer, s4, this.mstnfcndefrecord[i].mid, 0, this.mstnfcndefrecord[i].mIDLength);
                    s2 = (short) (s4 + (this.mstnfcndefrecord[i].mIDLength - 1));
                } else {
                    this.mstnfcndefrecord[i].mid = null;
                }
                if (this.mstnfcndefrecord[i].mpayloadlength != 0 && this.mstnfcndefrecord[i].mpayloadlength < this.buffer.length - s2) {
                    stndefrecord stndefrecordVar3 = this.mstnfcndefrecord[i];
                    stndefrecordVar3.mpayload = new byte[stndefrecordVar3.mpayloadlength];
                    short s5 = (short) (s2 + 1);
                    System.arraycopy(this.buffer, s5, this.mstnfcndefrecord[i].mpayload, 0, this.mstnfcndefrecord[i].mpayloadlength);
                    s2 = (short) (s5 + (this.mstnfcndefrecord[i].mpayloadlength - 1));
                } else {
                    this.mstnfcndefrecord[i].mpayload = null;
                }
                int i3 = s2 + 1;
                if (this.buffer.length != i3 && i < 9) {
                    this.mstnfcndefrecord[i].status = stndefrecstatus.STATE_NDEFREC_OK;
                    i++;
                    s = (short) i3;
                } else {
                    break;
                }
            } catch (Exception unused) {
                Log.v(getClass().getName(), "parseNdefBuffer error: malformed NDEF HEADER");
                this.mstnfcndefrecord[i].status = stndefrecstatus.STATE_NDEFREC_DATA_MISSED;
                this.status = ndefError.ERR_NDEF_HEADER_CORRUPTED;
                return ndefError.ERR_NDEF_HEADER_CORRUPTED;
            }
        }
        this.mstnfcndefrecord[i].status = stndefrecstatus.STATE_NDEFREC_OK;
        this.status = ndefError.ERR_NDEF_OK;
        this.mnbndefrecord = i + 1;
        return ndefError.ERR_NDEF_OK;
    }

    public boolean isamessagebegin(int i) {
        return this.mstnfcndefrecord[i].isamessagebegin();
    }

    public boolean isamessageend(int i) {
        return this.mstnfcndefrecord[i].isamessageend();
    }

    public boolean isachunkedmessage(int i) {
        return this.mstnfcndefrecord[i].isachunkedmessage();
    }

    public boolean isashortrecord(int i) {
        return this.mstnfcndefrecord[i].isashortrecord();
    }

    public boolean isIDpresent(int i) {
        return this.mstnfcndefrecord[i].isIDpresent();
    }

    public tnf gettnf(int i) {
        return this.mstnfcndefrecord[i].gettnf();
    }

    public String getTNFtoString(int i) {
        return this.mstnfcndefrecord[i].getTNFtoString();
    }

    public int gettypelength(int i) {
        return this.mstnfcndefrecord[i].gettypelength();
    }

    public int getpayloadlength(int i) {
        return this.mstnfcndefrecord[i].getpayloadlength();
    }

    public int getIDlength(int i) {
        return this.mstnfcndefrecord[i].getIDlength();
    }

    public byte[] getID(int i) {
        return this.mstnfcndefrecord[i].getID();
    }

    public byte[] gettype(int i) {
        return this.mstnfcndefrecord[i].gettype();
    }

    public byte[] getpayload(int i) {
        return this.mstnfcndefrecord[i].getpayload();
    }

    public byte[] serialize() {
        byte[][] bArr = new byte[10][];
        int length = 0;
        for (int i = 0; i < this.mnbndefrecord; i++) {
            byte[] bArrSerialize = this.mstnfcndefrecord[i].serialize();
            bArr[i] = bArrSerialize;
            length += bArrSerialize.length;
        }
        byte[] bArr2 = new byte[length];
        int length2 = 0;
        for (int i2 = 0; i2 < this.mnbndefrecord; i2++) {
            byte[] bArr3 = bArr[i2];
            System.arraycopy(bArr3, 0, bArr2, length2, bArr3.length);
            length2 += bArr[i2].length;
        }
        return bArr2;
    }

    public String getPayloadtoHex(int i) {
        return i > this.mnbndefrecord ? "Payload not available for the requested NDEF message " + String.valueOf(i) : stnfchelper.bytArrayToHex(this.mstnfcndefrecord[i].mpayload);
    }

    public byte[] getPayloadtoByte(int i) {
        if (i > this.mnbndefrecord) {
            return null;
        }
        return this.mstnfcndefrecord[i].mpayload;
    }

    public ndefError getStatus() {
        return this.status;
    }

    public int getNLEN() {
        return this.buffer.length;
    }

    public int getRecordNb(int i) {
        return this.mnbndefrecord;
    }

    public int getRecordNb() {
        return this.mnbndefrecord;
    }

    public NdefMessage getNdefMessage() {
        NdefRecord[] ndefRecordArr = new NdefRecord[10];
        stndefrecord[] stndefrecordVarArr = this.mstnfcndefrecord;
        if (stndefrecordVarArr == null || stndefrecordVarArr.length == 0) {
            return null;
        }
        int i = 0;
        int i2 = 0;
        while (true) {
            stndefrecord[] stndefrecordVarArr2 = this.mstnfcndefrecord;
            if (i >= stndefrecordVarArr2.length) {
                if (i2 > 0 && i2 < 10) {
                    NdefRecord[] ndefRecordArr2 = new NdefRecord[i2];
                    for (int i3 = 0; i3 < i2; i3++) {
                        ndefRecordArr2[i3] = ndefRecordArr[i3];
                    }
                    return new NdefMessage(ndefRecordArr2);
                }
                return new NdefMessage(ndefRecordArr);
            }
            if (stndefrecordVarArr2[i] != null) {
                i2++;
                short s = 5;
                switch (AnonymousClass1.$SwitchMap$it$candy$nfclibrary$st$ndef$tnf[this.mstnfcndefrecord[i].gettnf().ordinal()]) {
                    case 1:
                        s = 0;
                        break;
                    case 2:
                        s = 1;
                        break;
                    case 3:
                        s = 2;
                        break;
                    case 4:
                        s = 3;
                        break;
                    case 5:
                        s = 4;
                        break;
                    case 7:
                        s = 6;
                        break;
                }
                ndefRecordArr[i] = new NdefRecord(s, this.mstnfcndefrecord[i].gettype(), this.mstnfcndefrecord[i].getID(), this.mstnfcndefrecord[i].getpayload());
            }
            i++;
        }
    }

    public void setNdefProprietaryCandyCtrlMsg(byte[] bArr) {
        setNdefProprietaryCandyCtrlMsg(bArr, 0);
    }

    public void setNdefProprietaryCandyCtrlMsg(byte[] bArr, int i) {
        byte[] bytes;
        if (bArr == null || bArr.length == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        if (bArr.length > 255) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.external);
        this.mstnfcndefrecord[i].setMtypelength(14);
        try {
            bytes = "candy.com:ctrl".getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            Log.d(this.TAG, "Unalbe to convert external type in byte UTF8");
            e.printStackTrace();
            bytes = null;
        }
        this.mstnfcndefrecord[i].setMtype(bytes);
        this.mstnfcndefrecord[i].setmIDLength(0);
        int length = bArr.length;
        byte[] bArr2 = new byte[length];
        System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        this.mstnfcndefrecord[i].setMpayloadlength(length);
        this.mstnfcndefrecord[i].setMpayload(bArr2);
        this.mnbndefrecord = 1;
        this.buffer = serialize();
    }

    public void setNdefProprietaryCandyTransCtrlMsg(byte[] bArr) {
        setNdefProprietaryCandyTranspCtrlMsg(bArr, 0);
    }

    public void setNdefProprietaryCandyTranspCtrlMsg(byte[] bArr, int i) {
        if (bArr == null || bArr.length == 0) {
            this.status = ndefError.ERR_NDEF_UNINTIALIZED_BUFFER;
            return;
        }
        this.mstnfcndefrecord[i] = new stndefrecord();
        if (bArr.length > 255) {
            this.mstnfcndefrecord[i].setmSRFlag(false);
        } else {
            this.mstnfcndefrecord[i].setmSRFlag(true);
        }
        this.mstnfcndefrecord[i].setmMBFlag(true);
        this.mstnfcndefrecord[i].setmMEFlag(true);
        this.mstnfcndefrecord[i].setmCFFlag(false);
        this.mstnfcndefrecord[i].setmILFlag(false);
        this.mstnfcndefrecord[i].setmTNF(tnf.external);
        this.mstnfcndefrecord[i].setMtypelength(21);
        int length = bArr.length;
        byte[] bArr2 = new byte[length];
        System.arraycopy(bArr, 0, bArr2, 0, bArr.length);
        this.mstnfcndefrecord[i].setMpayloadlength(length);
        this.mstnfcndefrecord[i].setMpayload(bArr2);
        this.mnbndefrecord = 1;
        this.mstnfcndefrecord[i].setmMBTransparent(true);
        this.buffer = serialize();
    }
}
