package it.candy.nfclibrary.st.nfc4;

import android.nfc.FormatException;
import android.nfc.NdefMessage;
import android.nfc.Tag;
import android.nfc.TagLostException;
import android.nfc.tech.IsoDep;
import android.nfc.tech.Ndef;
import android.nfc.tech.NdefFormatable;
import android.nfc.tech.NfcV;
import android.util.Log;
import android.widget.Toast;
import it.candy.nfclibrary.classes.NFCLibrary;
import it.candy.nfclibrary.classes.STDriver;
import it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage;
import it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessageHandler;
import it.candy.nfclibrary.st.ndef.stndefwritestatus;
import it.candy.nfclibrary.st.ndef.stnfcndefhandler;
import java.io.IOException;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class NFCTag {
    public static String[] ICManufacturers = {"Unknown", "Motorola", "STMicroelectronics", "Hitachi Ltd", "NXP Semiconductors", "Infineon Technologies", "Cylink", "Texas Instruments", "Fujitsu Limited", "Matsushita Electronics Corporation", "NEC", "Oki Electric Industry Co. Ltd", "Toshiba Corp.", "Mitsubishi Electric Corp.", "Samsung Electronics Co. Ltd", "Hyundai Electronics Industries Co. Ltd", "LG-Semiconductors Co. Ltd", "Emosyn-EM Microelectronics", "Inside Technology", "ORGA Kartensysteme GmbH", "SHARP Corporation", "ATMEL", "EM Microelectronic-Marin SA", "KSW Microtec GmbH", "Unknown", "XICOR, Inc.", "Sony Corporation", "Malaysia Microelectronic Solutions Sdn Bhd (MY)", "Emosyn (US)", "Shanghai Fudan Microelectronics Co Ltd (CN)", "Magellan Technology Pty Limited (AU)", "Melexis NV BO (CH)", "Renesas Technology Corp (JP)", "TAGSYS (FR)", "Transcore (US)", "Shanghai Belling Corp Ltd (CN)", "Masktech Germany GmbH (DE)", "Innovision Research and Technology", "Hitachi ULSI Systems Co Ltd (JP)", "Cypak AB (SE)", "Ricoh (JP)", "ASK (FR)", "Unicore Microsystems LLC (RU)", "Dallas semiconductor/Maxim (US)", "Impinj Inc (US)", "RightPlug Alliance (US)", "Broadcom Corporation (US)", "MStar Semiconductor Inc (TW)", "BeeDar Technology Inc (US)", "RFIDsec (DK)", "Schweizer Electronic AG (DE)", "AMIC Technology Corp (TW)", "Mikron JSC (RU)", "Fraunhofer Institute for Photonic Microsystems (DE)", "IDS Microship AG (CH)", "Kovio (US)", "AHMT Microelectronic Ltd (CH)", "Silicon Craft Technology (TH)", "Advanced Film Device Inc. (JP)", "Nitecrest Ltd (UK)", "Verayo Inc. (US)", "HID Global (US)", "Productivity Engineering Gmbh (DE)", "AMS (Austria Microsystems)", "Gemalto SA (FR)", "Renesas Electronics Corporation (JP)", "3Alogics Inc (KR)", "Top TroniQ Asia Limited (Hong Kong)", "Gentag Inc (USA)"};
    static final String TAG = "NFCTag";
    public static final int TAG_TYPE4_CC_FILE_TLV_TYPE_NDEF = 4;
    public static final int TAG_TYPE4_CC_FILE_TLV_TYPE_PROPRIETARY = 5;
    private static final NfcMenus[] basicMenusLRList;
    private static final NfcMenus[] basicMenusList;
    private static final intProductDescr[] intProductsDescr;
    private static final NfcMenus[] m24lrMenusList;
    private static final NfcMenus[] m24srMenusDemoList;
    private static final NfcMenus[] m24srMenusList;
    private static int m_ModelChanged = 0;
    private static String m_ModelName = "NA";
    private static final NfcMenus[] rx95hfMenusList;
    private Hashtable<NfcTagTypes, String> TagsTypesDescr;
    private Toast WFNFCTAPToast;
    private byte[] _BinContent;
    private int _BlckNb;
    private int _BytesPerBlck;
    private CCFileGenHandler _CCHandler;
    private int _ManufacturerID;
    private int _MemSize;
    private stnfcndefhandler[] _NDEFHandlerArray;
    private NDEFSimplifiedMessageHandler[] _NDEFSimplifiedHandlerArray;
    private NdefMessage[] _NdefMsgs;
    private stnfcTagGenHandler _STTagHandler;
    private SysFileGenHandler _SYSHandler;
    private Tag _Tag;
    private NfcTagTypes _Type;
    private int[] _UID;
    private String _UIDStr;
    private int _intID;
    private int _mFileNB;
    private int _mcurrentValidTLVBlockID;
    public int mProductCode;
    private stnfcTagHandlerFactory m_stnfcTagHandlerFactory;
    public boolean tagInvalidate;

    public enum NfcTagTypes {
        NFC_TAG_TYPE_UNKNOWN,
        NFC_TAG_TYPE_1,
        NFC_TAG_TYPE_2,
        NFC_TAG_TYPE_3,
        NFC_TAG_TYPE_4A,
        NFC_TAG_TYPE_4B,
        NFC_TAG_TYPE_A,
        NFC_TAG_TYPE_B,
        NFC_TAG_TYPE_F,
        NFC_TAG_TYPE_V
    }

    private enum intProductIDs {
        PRODUCT_UNKNOWN,
        PRODUCT_UNKNOWN_LR,
        PRODUCT_ST_UNKNOWN,
        PRODUCT_ST_LRI64,
        PRODUCT_ST_LRI512,
        PRODUCT_ST_LRI1k,
        PRODUCT_ST_LRI2k,
        PRODUCT_ST_LRiS2K,
        PRODUCT_ST_LRiS64k,
        PRODUCT_ST_M24LR01E_R,
        PRODUCT_ST_M24LR02E_R,
        PRODUCT_ST_M24LR04E_R,
        PRODUCT_ST_M24LR08E_R,
        PRODUCT_ST_M24LR16E_R,
        PRODUCT_ST_M24LR32E_R,
        PRODUCT_ST_M24LR64E_R,
        PRODUCT_ST_M24LR64_R,
        PRODUCT_ST_M24LR128E_R,
        PRODUCT_ST_M24LR256E_R,
        PRODUCT_ST_M24SR02,
        PRODUCT_ST_M24SR04,
        PRODUCT_ST_M24SR16,
        PRODUCT_ST_M24SR64,
        PRODUCT_ST_T24SR64,
        PRODUCT_ST_RX95HF,
        PRODUCT_ST_ST25TA02K,
        PRODUCT_ST_ST25TA02K_P,
        PRODUCT_ST_ST25TA02K_D,
        PRODUCT_ST_ST25TA16K,
        PRODUCT_ST_ST25TA512,
        PRODUCT_ST_ST25TA64K,
        PRODUCT_ST_ST25DV64K,
        PRODUCT_ST_ST25DV04K,
        PRODUCT_ST_SRTAG2KL,
        PRODUCT_ST_ST95HF
    }

    private int decodeTagTypeV() {
        return 1;
    }

    private void toastStatus(String str) {
    }

    public int getM_ModelChanged() {
        return m_ModelChanged;
    }

    static {
        NfcMenus[] nfcMenusArr = {NfcMenus.NFC_MENU_SMART_VIEW_NDEF_FILE, NfcMenus.NFC_MENU_NDEF_FILES, NfcMenus.NFC_MENU_TAG_INFO};
        basicMenusList = nfcMenusArr;
        NfcMenus[] nfcMenusArr2 = {NfcMenus.NFC_MENU_SMART_VIEW_NDEF_FILE, NfcMenus.NFC_MENU_NDEF_FILES, NfcMenus.NFC_MENU_TAG_INFO, NfcMenus.NFC_MENU_M24LR_DEMO};
        basicMenusLRList = nfcMenusArr2;
        NfcMenus[] nfcMenusArr3 = {NfcMenus.NFC_MENU_SMART_VIEW_NDEF_FILE, NfcMenus.NFC_MENU_NDEF_FILES, NfcMenus.NFC_MENU_TAG_INFO, NfcMenus.NFC_MENU_CC_FILE_LR, NfcMenus.NFC_MENU_SYS_FILE_LR, NfcMenus.NFC_MENU_LR_TOOLS, NfcMenus.NFC_MENU_M24LR_DEMO};
        m24lrMenusList = nfcMenusArr3;
        NfcMenus[] nfcMenusArr4 = {NfcMenus.NFC_MENU_SMART_VIEW_NDEF_FILE, NfcMenus.NFC_MENU_NDEF_FILES, NfcMenus.NFC_MENU_TAG_INFO, NfcMenus.NFC_MENU_TOOLS, NfcMenus.NFC_MENU_CC_FILE, NfcMenus.NFC_MENU_SYS_FILE, NfcMenus.NFC_MENU_M24SR_DEMO};
        m24srMenusDemoList = nfcMenusArr4;
        NfcMenus[] nfcMenusArr5 = {NfcMenus.NFC_MENU_SMART_VIEW_NDEF_FILE, NfcMenus.NFC_MENU_NDEF_FILES, NfcMenus.NFC_MENU_TAG_INFO, NfcMenus.NFC_MENU_TOOLS, NfcMenus.NFC_MENU_CC_FILE, NfcMenus.NFC_MENU_SYS_FILE};
        m24srMenusList = nfcMenusArr5;
        NfcMenus[] nfcMenusArr6 = {NfcMenus.NFC_MENU_SMART_VIEW_NDEF_FILE, NfcMenus.NFC_MENU_NDEF_FILES, NfcMenus.NFC_MENU_TAG_INFO, NfcMenus.NFC_MENU_TOOLS, NfcMenus.NFC_MENU_CC_FILE};
        rx95hfMenusList = nfcMenusArr6;
        intProductsDescr = new intProductDescr[]{new intProductDescr("Unknown tag", "", 0, 0, 0, 0, 0, "", nfcMenusArr), new intProductDescr("Unknown tag", "", 0, 0, 0, 0, 0, "", nfcMenusArr2), new intProductDescr("ST tag", "", 0, 0, 0, 0, 0, "", nfcMenusArr), new intProductDescr("LRI64", "", 8, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("LRI512", "", 64, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("LRI1k", "", 128, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("LRI2k", "", 256, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("LRiS2K", "", 256, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("LRiS64k", "", 8192, 2048, 4, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR01E-R", "", 128, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR02E-R", "", 256, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR04E-R", "", 512, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR08E-R", "", 1024, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR16E-R", "", 2048, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR32E-R", "", 4096, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR64E-R", "", 8192, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR64-R", "", 8192, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR128E-R", "", 16384, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24LR256E-R", "", 32768, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("M24SR02", "", 256, 0, 0, 0, 0, "", nfcMenusArr4), new intProductDescr("M24SR04", "", 512, 0, 0, 0, 0, "", nfcMenusArr4), new intProductDescr("M24SR16", "", 2048, 0, 0, 0, 0, "", nfcMenusArr4), new intProductDescr("M24SR64", "", 8192, 0, 0, 0, 0, "", nfcMenusArr4), new intProductDescr("SRTAG64", "", 8192, 0, 0, 0, 0, "", nfcMenusArr5), new intProductDescr("RX95HF", "", 0, 0, 0, 0, 0, "", nfcMenusArr6), new intProductDescr("ST25TA02K", "", 2048, 0, 0, 0, 0, "", nfcMenusArr5), new intProductDescr("ST25TA02K-P", "", 2048, 0, 0, 0, 0, "", nfcMenusArr5), new intProductDescr("ST25TA02K-D", "", 2048, 0, 0, 0, 0, "", nfcMenusArr5), new intProductDescr("ST25TA16k", "", 16384, 0, 0, 0, 0, "", nfcMenusArr5), new intProductDescr("ST25TA512", "", 512, 0, 0, 0, 0, "", nfcMenusArr5), new intProductDescr("ST25TA64K", "", 8192, 0, 0, 0, 0, "", nfcMenusArr5), new intProductDescr("ST25DV64K", "", 8192, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("ST25DV04K", "", 512, 0, 0, 0, 0, "", nfcMenusArr3), new intProductDescr("SRTAG2KL", "", 2048, 0, 0, 0, 0, "", nfcMenusArr5), new intProductDescr("ST95HF", "", 0, 0, 0, 0, 0, "", nfcMenusArr6)};
    }

    private static class intProductDescr {
        public String _AddDescr;
        public String _FootNote;
        public int _Logo;
        public NfcMenus[] _MenusList;
        public String _ModelName;
        public int _TranspLogo;
        public int _intBlckNb;
        public int _intBytesPerBlck;
        public int _intMemSize;

        public intProductDescr(String str, String str2, int i, int i2, int i3, int i4, int i5, String str3, NfcMenus[] nfcMenusArr) {
            this._ModelName = str;
            this._AddDescr = str2;
            this._intMemSize = i;
            this._intBlckNb = i2;
            this._intBytesPerBlck = i3;
            this._Logo = i4;
            this._TranspLogo = i5;
            this._FootNote = str3;
            this._MenusList = nfcMenusArr;
        }
    }

    public NFCTag(Tag tag) {
        this.TagsTypesDescr = new Hashtable<NfcTagTypes, String>() { // from class: it.candy.nfclibrary.st.nfc4.NFCTag.1
            {
                put(NfcTagTypes.NFC_TAG_TYPE_UNKNOWN, "Unknown tag type");
                put(NfcTagTypes.NFC_TAG_TYPE_1, "NFC Forum Type 1 tag");
                put(NfcTagTypes.NFC_TAG_TYPE_2, "NFC Forum Type 2 tag");
                put(NfcTagTypes.NFC_TAG_TYPE_3, "NFC Forum Type 3 tag");
                put(NfcTagTypes.NFC_TAG_TYPE_4A, "NFC Forum Type 4A tag");
                put(NfcTagTypes.NFC_TAG_TYPE_4B, "NFC Forum Type 4B tag");
                put(NfcTagTypes.NFC_TAG_TYPE_A, "ISO/IEC 14443A / ISO/IEC 18092 tag");
                put(NfcTagTypes.NFC_TAG_TYPE_B, "ISO/IEC 14443B tag");
                put(NfcTagTypes.NFC_TAG_TYPE_F, "FeliCa tag (JIS X6319-4)");
                put(NfcTagTypes.NFC_TAG_TYPE_V, "ISO/IEC 15693 tag");
            }
        };
        this._STTagHandler = null;
        this._CCHandler = null;
        this._SYSHandler = null;
        this._Tag = tag;
        this._NdefMsgs = null;
        this.tagInvalidate = true;
        this._NDEFHandlerArray = new stnfcndefhandler[8];
        this._NDEFSimplifiedHandlerArray = new NDEFSimplifiedMessageHandler[8];
        this._mFileNB = 0;
        this._mcurrentValidTLVBlockID = -1;
        this.m_stnfcTagHandlerFactory = new stnfcTagHandlerFactory();
        parseTag();
    }

    public NFCTag(Tag tag, NdefMessage[] ndefMessageArr) {
        this.TagsTypesDescr = new Hashtable<NfcTagTypes, String>() { // from class: it.candy.nfclibrary.st.nfc4.NFCTag.1
            {
                put(NfcTagTypes.NFC_TAG_TYPE_UNKNOWN, "Unknown tag type");
                put(NfcTagTypes.NFC_TAG_TYPE_1, "NFC Forum Type 1 tag");
                put(NfcTagTypes.NFC_TAG_TYPE_2, "NFC Forum Type 2 tag");
                put(NfcTagTypes.NFC_TAG_TYPE_3, "NFC Forum Type 3 tag");
                put(NfcTagTypes.NFC_TAG_TYPE_4A, "NFC Forum Type 4A tag");
                put(NfcTagTypes.NFC_TAG_TYPE_4B, "NFC Forum Type 4B tag");
                put(NfcTagTypes.NFC_TAG_TYPE_A, "ISO/IEC 14443A / ISO/IEC 18092 tag");
                put(NfcTagTypes.NFC_TAG_TYPE_B, "ISO/IEC 14443B tag");
                put(NfcTagTypes.NFC_TAG_TYPE_F, "FeliCa tag (JIS X6319-4)");
                put(NfcTagTypes.NFC_TAG_TYPE_V, "ISO/IEC 15693 tag");
            }
        };
        this._STTagHandler = null;
        this._CCHandler = null;
        this._SYSHandler = null;
        this._mcurrentValidTLVBlockID = -1;
        this._NdefMsgs = null;
        this.tagInvalidate = false;
        this._Tag = tag;
        this._NdefMsgs = (NdefMessage[]) ndefMessageArr.clone();
        this.tagInvalidate = true;
        this._NDEFHandlerArray = new stnfcndefhandler[8];
        this._NDEFSimplifiedHandlerArray = new NDEFSimplifiedMessageHandler[8];
        this._mFileNB = 0;
        this._mcurrentValidTLVBlockID = -1;
        this.m_stnfcTagHandlerFactory = new stnfcTagHandlerFactory();
        parseTag();
    }

    public Tag getTag() {
        return this._Tag;
    }

    public int[] getUID() {
        return this._UID;
    }

    public String getUIDStr() {
        return this._UIDStr;
    }

    public NdefMessage[] getNdefMessages() {
        return this._NdefMsgs;
    }

    public int getCurrentValideTLVBlokID() {
        return this._mcurrentValidTLVBlockID;
    }

    public boolean isaValideTLVBlockIDSelected() {
        return this._mcurrentValidTLVBlockID != -1;
    }

    public void setCurrentValideTLVBlokID(int i) {
        this._mcurrentValidTLVBlockID = i;
    }

    public stnfcTagGenHandler getSTTagHandler() {
        return this._STTagHandler;
    }

    public String getModel() {
        return intProductsDescr[this._intID]._ModelName;
    }

    public String getAddDescr() {
        return intProductsDescr[this._intID]._AddDescr;
    }

    public String getFootNote() {
        return intProductsDescr[this._intID]._FootNote;
    }

    public NfcMenus[] getMenusList() {
        return intProductsDescr[this._intID]._MenusList;
    }

    public NfcTagTypes getType() {
        return this._Type;
    }

    public String getTypeStr() {
        return this.TagsTypesDescr.get(this._Type);
    }

    public int getMemSize() {
        return this._MemSize;
    }

    public int getBlckNb() {
        return this._BlckNb;
    }

    public int getBytesPerBlck() {
        return this._BytesPerBlck;
    }

    public CCFileGenHandler getCCHandler() {
        return this._CCHandler;
    }

    public short getmaxbytesread() {
        stnfccchandler stnfccchandlerVar = (stnfccchandler) getCCHandler();
        if (stnfccchandlerVar == null || stnfccchandlerVar.getmaxbytesread() <= 0) {
            return (short) 246;
        }
        return stnfccchandlerVar.getmaxbytesread();
    }

    public short getmaxbyteswritten() {
        stnfccchandler stnfccchandlerVar = (stnfccchandler) getCCHandler();
        if (stnfccchandlerVar != null) {
            stnfccchandlerVar.getmaxbyteswritten();
            if (stnfccchandlerVar.getmaxbyteswritten() > 0) {
                return stnfccchandlerVar.getmaxbyteswritten();
            }
        }
        return (short) 244;
    }

    public boolean isSRTAG2KL() {
        return this.mProductCode == 162;
    }

    public boolean isST25TA02K() {
        int i = this.mProductCode;
        return i == 242 || i == 197 || i == 229 || i == 196 || i == 162;
    }

    public boolean isM24SR() {
        int i = this.mProductCode;
        return i == 130 || i == 134 || i == 133 || i == 132 || i == 140 || i == 196 || i == 128;
    }

    public stnfcndefhandler getNDEFHandler(int i) {
        if (i == -1) {
            Log.e(getClass().getName(), " getNDEFHandler with value: " + i);
            return this._NDEFHandlerArray[0];
        }
        return this._NDEFHandlerArray[i];
    }

    public NDEFSimplifiedMessageHandler getNDEFSimplifiedHandler(int i) {
        if (i == -1) {
            Log.e(getClass().getName(), " getNDEFSimplifiedHandler with value: " + i);
            return this._NDEFSimplifiedHandlerArray[0];
        }
        return this._NDEFSimplifiedHandlerArray[i];
    }

    boolean initialWriteDenied;

    public stndefwritestatus writeLockedNDEFMessage(NDEFSimplifiedMessage nDEFSimplifiedMessage) {
        initialWriteDenied = false;
        int slot = STDriver.getSlot();
        // Never send the cached contents back before serializing the new request.
        if (slot < 0 || slot >= this._NDEFHandlerArray.length || slot >= this._mFileNB) {
            return stndefwritestatus.WRITE_STATUS_ERR_NOT_SUPPORTED;
        }
        this._mcurrentValidTLVBlockID = slot;
        if (nDEFSimplifiedMessage.getNDEFMessage() == null) {
            Log.v(getClass().getName(), "writeNDEFMessage error: pb in NdefMessage retrieval, NULL message");
            return stndefwritestatus.WRITE_STATUS_ERR_MALFORMED_STRUCTURE;
        }
        if (getNDEFHandler(this._mcurrentValidTLVBlockID) == null) {
            this._NDEFHandlerArray[this._mcurrentValidTLVBlockID] = new stnfcndefhandler();
        }
        nDEFSimplifiedMessage.updateSTNDEFMessage(getNDEFHandler(this._mcurrentValidTLVBlockID));
        NDEFSimplifiedMessageHandler[] nDEFSimplifiedMessageHandlerArr = this._NDEFSimplifiedHandlerArray;
        if (nDEFSimplifiedMessageHandlerArr[0] == null) {
            nDEFSimplifiedMessageHandlerArr[0] = new NDEFSimplifiedMessageHandler(this._NDEFHandlerArray[0]);
        }
        if (getModel().contains("24SR") || getModel().contains("SRTAG") || getModel().contains("ST25TA")) {
            if (setInSelectNDEFState(this._mcurrentValidTLVBlockID) != 1) {
                this._STTagHandler.closeConnection();
                return stndefwritestatus.WRITE_STATUS_ERR_TAG_LOST;
            }
            if (!this._STTagHandler.updateBinarywithPassword(this._NDEFHandlerArray[this._mcurrentValidTLVBlockID].serialize(), NFCLibrary.DEFAULT_PASSWORD, this)) {
                Log.v(getClass().getName(), "Error in writLockedNDEFFile: Failed to update binary");
                this._STTagHandler.closeConnection();
                return initialWriteDenied ? stndefwritestatus.WRITE_STATUS_ERR_ACCESS_DENIED
                        : stndefwritestatus.WRITE_STATUS_ERR_PASSWORD_REQUIRED;
            }
            this._STTagHandler.closeConnection();
            decodeTagType4A();
            return stndefwritestatus.WRITE_STATUS_OK;
        }
        return stndefwritestatus.WRITE_STATUS_ERR_LOCKED_TAG_NOT_SUPPORTED;
    }

    public stndefwritestatus writeNDEFMessage(NDEFSimplifiedMessage nDEFSimplifiedMessage) {
        stndefwritestatus stndefwritestatusVarWriteNDEFMessage;
        stndefwritestatus stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_NOT_SUPPORTED;
        int i = this._mcurrentValidTLVBlockID;
        if (i == -1) {
            Log.v(getClass().getName(), "writeNDEFMessage error: pb in NdefMessage retrieval, _mcurrentValidTLVBlockID = -1");
            stndefwritestatusVarWriteNDEFMessage = writeNDEFMessage(nDEFSimplifiedMessage, getCurrentValideTLVBlokID() == -1 ? 0 : getCurrentValideTLVBlokID());
        } else {
            stndefwritestatusVarWriteNDEFMessage = writeNDEFMessage(nDEFSimplifiedMessage, i);
        }
        if (stndefwritestatusVarWriteNDEFMessage == stndefwritestatus.WRITE_STATUS_OK) {
            decodeTag();
        }
        return stndefwritestatusVarWriteNDEFMessage;
    }

    public stndefwritestatus writeNDEFMessage(NDEFSimplifiedMessage nDEFSimplifiedMessage, int i) {
        boolean zIsWritable;
        stndefwritestatus stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_NOT_SUPPORTED;
        stndefwritestatus stndefwritestatusVar2 = stndefwritestatus.WRITE_STATUS_ERR_NOT_SUPPORTED;
        this._mcurrentValidTLVBlockID = i;
        if (this._Type == NfcTagTypes.NFC_TAG_TYPE_4A) {
            NdefMessage nDEFMessage = nDEFSimplifiedMessage.getNDEFMessage();
            if (nDEFMessage == null) {
                Log.v(getClass().getName(), "writeNDEFMessage error: pb in NdefMessage retrieval, NULL message");
                stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_MALFORMED_STRUCTURE;
            } else {
                if (getNDEFHandler(this._mcurrentValidTLVBlockID) == null) {
                    this._NDEFHandlerArray[this._mcurrentValidTLVBlockID] = new stnfcndefhandler();
                }
                nDEFSimplifiedMessage.updateSTNDEFMessage(getNDEFHandler(this._mcurrentValidTLVBlockID));
                NDEFSimplifiedMessageHandler[] nDEFSimplifiedMessageHandlerArr = this._NDEFSimplifiedHandlerArray;
                int i2 = this._mcurrentValidTLVBlockID;
                if (nDEFSimplifiedMessageHandlerArr[i2] == null) {
                    nDEFSimplifiedMessageHandlerArr[i2] = new NDEFSimplifiedMessageHandler(this._NDEFHandlerArray[i]);
                }
                stnfccchandler stnfccchandlerVar = (stnfccchandler) getCCHandler();
                int i3 = stnfccchandlerVar == null ? -1 : stnfccchandlerVar.getndeffilelength(this._mcurrentValidTLVBlockID);
                int length = nDEFMessage.toByteArray().length;
                if (length >= i3) {
                    Log.v(getClass().getName(), "Write NDEF Message issue:  Bytes of msg to Write:" + length + " Available bytes space to Write:" + i3);
                    Log.v(getClass().getName(), "writNDEFFile error: IO ERR");
                    stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_IO;
                } else {
                    try {
                        Ndef ndef = Ndef.get(getTag());
                        if (ndef != null) {
                            if (!ndef.isConnected()) {
                                ndef.connect();
                            }
                            zIsWritable = ndef.isWritable();
                            ndef.close();
                        } else {
                            zIsWritable = true;
                        }
                    } catch (Exception unused) {
                        Log.d("TAG", " Writable Check - IO TAG error");
                        zIsWritable = false;
                    }
                    if (getModel().contains("24SR") || getModel().contains("SRTAG") || getModel().contains("ST25TA")) {
                        if (setInSelectNDEFState(this._mcurrentValidTLVBlockID) != 1) {
                            this._STTagHandler.closeConnection();
                            return stndefwritestatus.WRITE_STATUS_ERR_TAG_LOST;
                        }
                        if (!this._STTagHandler.isNDEFWriteUnLocked()) {
                            this._STTagHandler.closeConnection();
                            return stndefwritestatus.WRITE_STATUS_ERR_PASSWORD_REQUIRED;
                        }
                        if (writeNDEFFile() == 0) {
                            Log.v(getClass().getName(), "writLockedNDEFFile error: IO ERR");
                            stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_IO;
                        } else {
                            stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_OK;
                        }
                        this._STTagHandler.closeConnection();
                        decodeTagType4A();
                    } else if (!zIsWritable) {
                        stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_LOCKED_TAG_NOT_SUPPORTED;
                    } else {
                        Ndef ndef2 = Ndef.get(this._Tag);
                        NdefFormatable ndefFormatable = ndef2 == null ? NdefFormatable.get(this._Tag) : null;
                        try {
                            if (ndef2 != null) {
                                if (!ndef2.isConnected()) {
                                    ndef2.connect();
                                }
                                if (!ndef2.isWritable()) {
                                    Log.v(getClass().getName(), "writeNDEFMessage error: tag is read-only");
                                    ndef2.close();
                                    return stndefwritestatus.WRITE_STATUS_ERR_READ_ONLY_TAG;
                                }
                                ndef2.writeNdefMessage(nDEFMessage);
                                ndef2.close();
                                decodeTagType4A();
                                this._NdefMsgs = new NdefMessage[]{nDEFMessage};
                                return stndefwritestatus.WRITE_STATUS_OK;
                            } else if (ndefFormatable != null) {
                                ndefFormatable.connect();
                                ndefFormatable.format(nDEFMessage);
                                ndefFormatable.close();
                                decodeTagType4A();
                                this._NdefMsgs = new NdefMessage[]{nDEFMessage};
                                return stndefwritestatus.WRITE_STATUS_OK;
                            }
                        } catch (FormatException unused2) {
                            Log.v(getClass().getName(), "writeNDEFMessage error: malformed NdefMessage");
                            stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_MALFORMED_STRUCTURE;
                        } catch (TagLostException unused3) {
                            Log.v(getClass().getName(), "writeNDEFMessage error: tag is no more in the range of the device");
                            stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_TAG_LOST;
                        } catch (IOException unused4) {
                            Log.v(getClass().getName(), "writeNDEFMessage error: I/O error on the tag");
                            stndefwritestatusVar = stndefwritestatus.WRITE_STATUS_ERR_IO;
                        }
                    }
                }
            }
            return stndefwritestatusVar;
        }
        NfcTagTypes nfcTagTypes = NfcTagTypes.NFC_TAG_TYPE_V;
        return stndefwritestatusVar2;
    }

    public byte[] getBinContent() {
        return this._BinContent;
    }

    public SysFileGenHandler getSYSHandler() {
        return this._SYSHandler;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return (obj instanceof NFCTag) && this._UIDStr.equals(((NFCTag) obj).getUIDStr());
    }

    private void parseTag() {
        this._Type = decodeTagType(this._Tag);
        decodeTagID(this._Tag.getId());
        identifyProduct();
        intProductDescr[] intproductdescrArr = intProductsDescr;
        this._MemSize = intproductdescrArr[this._intID]._intMemSize;
        this._BlckNb = intproductdescrArr[this._intID]._intBlckNb;
        this._BytesPerBlck = intproductdescrArr[this._intID]._intBytesPerBlck;
        if (m_ModelName == "NA") {
            m_ModelChanged = 0;
            m_ModelName = getModel();
        }
        String str = m_ModelName;
        if (str != "NA" && str != getModel()) {
            m_ModelChanged = 1;
            m_ModelName = getModel();
        } else {
            m_ModelChanged = 0;
            m_ModelName = getModel();
        }
        decodeTag();
    }

    private static NfcTagTypes decodeTagType(Tag tag) {
        NfcTagTypes nfcTagTypes = NfcTagTypes.NFC_TAG_TYPE_UNKNOWN;
        List listAsList = Arrays.asList(tag.getTechList());
        Ndef ndef = Ndef.get(tag);
        if (ndef != null) {
            if (ndef.getType().equals("org.nfcforum.ndef.type1")) {
                return NfcTagTypes.NFC_TAG_TYPE_1;
            }
            if (ndef.getType().equals("org.nfcforum.ndef.type2")) {
                return NfcTagTypes.NFC_TAG_TYPE_2;
            }
            if (ndef.getType().equals("org.nfcforum.ndef.type3")) {
                return NfcTagTypes.NFC_TAG_TYPE_3;
            }
            if (!ndef.getType().equals("org.nfcforum.ndef.type4")) {
                return listAsList.contains("android.nfc.tech.NfcV") ? NfcTagTypes.NFC_TAG_TYPE_V : nfcTagTypes;
            }
            if (listAsList.contains("android.nfc.tech.NfcA")) {
                return NfcTagTypes.NFC_TAG_TYPE_4A;
            }
            return listAsList.contains("android.nfc.tech.NfcB") ? NfcTagTypes.NFC_TAG_TYPE_4B : nfcTagTypes;
        }
        if (IsoDep.get(tag) != null) {
            if (listAsList.contains("android.nfc.tech.NfcA")) {
                return NfcTagTypes.NFC_TAG_TYPE_4A;
            }
            return listAsList.contains("android.nfc.tech.NfcB") ? NfcTagTypes.NFC_TAG_TYPE_4B : nfcTagTypes;
        }
        if (listAsList.contains("android.nfc.tech.NfcA")) {
            return NfcTagTypes.NFC_TAG_TYPE_A;
        }
        if (listAsList.contains("android.nfc.tech.NfcB")) {
            return NfcTagTypes.NFC_TAG_TYPE_B;
        }
        if (listAsList.contains("android.nfc.tech.NfcF")) {
            return NfcTagTypes.NFC_TAG_TYPE_F;
        }
        return listAsList.contains("android.nfc.tech.NfcV") ? NfcTagTypes.NFC_TAG_TYPE_V : nfcTagTypes;
    }

    private void decodeTagID(byte[] bArr) {
        int[] iArr = new int[bArr.length];
        this._UID = iArr;
        char[] cArr = new char[(iArr.length * 3) - 1];
        this.mProductCode = 0;
        int i = AnonymousClass2.$SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[this._Type.ordinal()];
        if (i == 1) {
            for (int i2 = 0; i2 < bArr.length; i2++) {
                this._UID[i2] = bArr[(bArr.length - 1) - i2] & 255;
                int i3 = i2 * 3;
                cArr[i3] = Character.forDigit((bArr[(bArr.length - 1) - i2] & 240) >> 4, 16);
                cArr[i3 + 1] = Character.forDigit(bArr[(bArr.length - 1) - i2] & 15, 16);
                if (i2 < bArr.length - 1) {
                    cArr[i3 + 2] = ' ';
                }
            }
            int[] iArr2 = this._UID;
            int i4 = iArr2[1];
            this._ManufacturerID = i4;
            this.mProductCode = 1;
            if (i4 == 2) {
                this.mProductCode = iArr2[2];
            }
        } else if (i == 2) {
            for (int i5 = 0; i5 < bArr.length; i5++) {
                int[] iArr3 = this._UID;
                byte b = bArr[i5];
                iArr3[i5] = b & 255;
                int i6 = i5 * 3;
                cArr[i6] = Character.forDigit((b & 240) >> 4, 16);
                cArr[i6 + 1] = Character.forDigit(bArr[i5] & 15, 16);
                if (i5 < bArr.length - 1) {
                    cArr[i6 + 2] = ' ';
                }
            }
            int[] iArr4 = this._UID;
            if (iArr4.length >= 7) {
                int i7 = iArr4[0];
                this._ManufacturerID = i7;
                if (i7 == 2) {
                    this.mProductCode = iArr4[1];
                }
            } else {
                this._ManufacturerID = 0;
            }
        } else {
            for (int i8 = 0; i8 < bArr.length; i8++) {
                int[] iArr5 = this._UID;
                byte b2 = bArr[i8];
                iArr5[i8] = b2 & 255;
                int i9 = i8 * 3;
                cArr[i9] = Character.forDigit((b2 & 240) >> 4, 16);
                cArr[i9 + 1] = Character.forDigit(bArr[i8] & 15, 16);
                if (i8 < bArr.length - 1) {
                    cArr[i9 + 2] = ' ';
                }
            }
            this._ManufacturerID = 0;
        }
        String str = new String(cArr);
        this._UIDStr = str;
        this._UIDStr = str.toUpperCase(Locale.US);
        if (this._ManufacturerID > ICManufacturers.length) {
            this._ManufacturerID = 0;
        }
    }

    /* JADX INFO: renamed from: it.candy.nfclibrary.st.nfc4.NFCTag$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes;

        static {
            int[] iArr = new int[NfcTagTypes.values().length];
            $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes = iArr;
            try {
                iArr[NfcTagTypes.NFC_TAG_TYPE_V.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[NfcTagTypes.NFC_TAG_TYPE_4A.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[NfcTagTypes.NFC_TAG_TYPE_1.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[NfcTagTypes.NFC_TAG_TYPE_2.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[NfcTagTypes.NFC_TAG_TYPE_3.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[NfcTagTypes.NFC_TAG_TYPE_4B.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[NfcTagTypes.NFC_TAG_TYPE_A.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[NfcTagTypes.NFC_TAG_TYPE_B.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$it$candy$nfclibrary$st$nfc4$NFCTag$NfcTagTypes[NfcTagTypes.NFC_TAG_TYPE_F.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
        }
    }

    private void identifyProduct() {
        this._intID = intProductIDs.PRODUCT_UNKNOWN.ordinal();
        if (this._Type == NfcTagTypes.NFC_TAG_TYPE_V) {
            this._intID = intProductIDs.PRODUCT_UNKNOWN_LR.ordinal();
        }
        if (this._Type == NfcTagTypes.NFC_TAG_TYPE_4A) {
            this._intID = intProductIDs.PRODUCT_UNKNOWN.ordinal();
        }
        if (this._ManufacturerID == 2) {
            this._intID = intProductIDs.PRODUCT_ST_UNKNOWN.ordinal();
            if (this._Type == NfcTagTypes.NFC_TAG_TYPE_V) {
                int i = this.mProductCode;
                if ((i & 252) == 20) {
                    this._intID = intProductIDs.PRODUCT_ST_LRI64.ordinal();
                    return;
                }
                if ((i & 252) == 0) {
                    this._intID = intProductIDs.PRODUCT_ST_LRI512.ordinal();
                    return;
                }
                if ((i & 252) == 64) {
                    this._intID = intProductIDs.PRODUCT_ST_LRI1k.ordinal();
                    return;
                }
                if ((i & 252) == 32) {
                    this._intID = intProductIDs.PRODUCT_ST_LRI2k.ordinal();
                    return;
                }
                if ((i & 252) == 40) {
                    this._intID = intProductIDs.PRODUCT_ST_LRiS2K.ordinal();
                    return;
                }
                if ((i & 252) == 68) {
                    this._intID = intProductIDs.PRODUCT_ST_LRiS64k.ordinal();
                    return;
                }
                if ((i & 252) == 72) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR01E_R.ordinal();
                    return;
                }
                if ((i & 252) == 80) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR02E_R.ordinal();
                    return;
                }
                if ((i & 252) == 88) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR04E_R.ordinal();
                    return;
                }
                if ((i & 252) == 96) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR08E_R.ordinal();
                    return;
                }
                if ((i & 252) == 76) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR16E_R.ordinal();
                    return;
                }
                if ((i & 252) == 84) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR32E_R.ordinal();
                    return;
                }
                if ((i & 252) == 92) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR64E_R.ordinal();
                    return;
                }
                if ((i & 252) == 44) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR64_R.ordinal();
                    return;
                }
                if ((i & 252) == 100) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR128E_R.ordinal();
                    return;
                }
                if ((i & 252) == 108) {
                    this._intID = intProductIDs.PRODUCT_ST_M24LR256E_R.ordinal();
                    return;
                }
                if (i == 38) {
                    this._intID = intProductIDs.PRODUCT_ST_ST25DV64K.ordinal();
                    return;
                } else if (i == 6) {
                    this._intID = intProductIDs.PRODUCT_ST_ST25DV04K.ordinal();
                    return;
                } else {
                    this._intID = intProductIDs.PRODUCT_UNKNOWN_LR.ordinal();
                    return;
                }
            }
            if (this._Type == NfcTagTypes.NFC_TAG_TYPE_4A) {
                int i2 = this.mProductCode;
                if (i2 == 130) {
                    this._intID = intProductIDs.PRODUCT_ST_M24SR02.ordinal();
                    return;
                }
                if (i2 == 134) {
                    this._intID = intProductIDs.PRODUCT_ST_M24SR04.ordinal();
                    return;
                }
                if (i2 == 133) {
                    this._intID = intProductIDs.PRODUCT_ST_M24SR16.ordinal();
                    return;
                }
                if (i2 == 132 || i2 == 140) {
                    this._intID = intProductIDs.PRODUCT_ST_M24SR64.ordinal();
                    return;
                }
                if (i2 == 128) {
                    this._intID = intProductIDs.PRODUCT_ST_RX95HF.ordinal();
                    return;
                }
                if (i2 == 226) {
                    this._intID = intProductIDs.PRODUCT_ST_ST25TA02K.ordinal();
                    return;
                }
                if (i2 == 162) {
                    this._intID = intProductIDs.PRODUCT_ST_ST25TA02K_P.ordinal();
                    return;
                }
                if (i2 == 242) {
                    this._intID = intProductIDs.PRODUCT_ST_ST25TA02K_D.ordinal();
                    return;
                }
                if (i2 == 197) {
                    this._intID = intProductIDs.PRODUCT_ST_ST25TA16K.ordinal();
                    return;
                }
                if (i2 == 229) {
                    this._intID = intProductIDs.PRODUCT_ST_ST25TA512.ordinal();
                    return;
                }
                if (i2 == 196) {
                    this._intID = intProductIDs.PRODUCT_ST_ST25TA64K.ordinal();
                } else if (i2 == 196) {
                    this._intID = intProductIDs.PRODUCT_ST_T24SR64.ordinal();
                } else if (i2 == 162) {
                    this._intID = intProductIDs.PRODUCT_ST_SRTAG2KL.ordinal();
                }
            }
        }
    }

    public int decodeTag() {
        if (getType() == NfcTagTypes.NFC_TAG_TYPE_4A) {
            return decodeTagType4A();
        }
        if (getType() == NfcTagTypes.NFC_TAG_TYPE_2) {
            return decodeTagType2();
        }
        if (getType() == NfcTagTypes.NFC_TAG_TYPE_V) {
            return decodeTagTypeV();
        }
        return 1;
    }

    private int decodeTagType2() {
        this._STTagHandler = this.m_stnfcTagHandlerFactory.getTagHandler("STNfcTagHandler", this._Tag, getModel());
        NdefMessage[] ndefMessageArr = this._NdefMsgs;
        if (ndefMessageArr == null || ndefMessageArr.length == 0) {
            Log.d(TAG, "Error : decodeTagType2 : NDEF Message Empty");
            return 0;
        }
        this._mFileNB = ndefMessageArr.length;
        this._mcurrentValidTLVBlockID = 0;
        for (int i = 0; i < this._mFileNB; i++) {
            byte[] bArr = (byte[]) this._NdefMsgs[i].toByteArray().clone();
            int length = bArr.length;
            byte[] bArr2 = new byte[this._NdefMsgs[i].toByteArray().length + 2];
            bArr2[0] = (byte) ((65280 & length) >> 8);
            bArr2[1] = (byte) (length & 255);
            System.arraycopy(bArr, 0, bArr2, 2, bArr.length);
            this._NDEFHandlerArray[i] = new stnfcndefhandler(bArr2, (short) 2);
            this._NDEFSimplifiedHandlerArray[i] = new NDEFSimplifiedMessageHandler(this._NDEFHandlerArray[i]);
        }
        isASystemFileTag();
        return 1;
    }

    private stnfccchandler readType4Directory() {
        this._CCHandler = null;
        this._mFileNB = 0;
        if (this._STTagHandler.requestCCSelect() != 1) return null;
        int length = this._STTagHandler.requestCCReadLength();
        if (length < 15 || length > 7 + 8 * this._NDEFHandlerArray.length) return null;
        byte[] bytes = new byte[length];
        if (this._STTagHandler.requestCCRead(length, bytes, this) != 1) return null;
        stnfccchandler directory = stnfccchandler.parseDirectory(bytes);
        if (directory != null) {
            this._CCHandler = directory;
            this._mFileNB = directory.getnbNDEFFile();
        }
        return directory;
    }

    private int decodeTagType4A() {
        this._STTagHandler = this.m_stnfcTagHandlerFactory.getTagHandler("STNfcTagHandler", this._Tag, getModel());
        try {
            if (this._STTagHandler.SelectCommand().m_err_value != 1) {
                Log.v(getClass().getName(), "Error in decodeTagType4A: Cannot select NDEF Tag application");
                return 0;
            }
            stnfccchandler directory = readType4Directory();
            if (directory == null) return 0;
            for (int i2 = 0; i2 < this._mFileNB; i2++) {
                this._NDEFHandlerArray[i2] = null;
                this._NDEFSimplifiedHandlerArray[i2] = null;
                try {
                    if (directory.selectFile(this._STTagHandler, i2)) {
                        int readNdeflength = this._STTagHandler.readNdeflength();
                        if (readNdeflength > 0 && readNdeflength <= directory.getndeffilelength(i2) - 2) {
                            byte[] bArr2 = new byte[readNdeflength + 2];
                            if (this._STTagHandler.readNdefBinary(bArr2, this) == 1) {
                                this._NDEFHandlerArray[i2] = new stnfcndefhandler(bArr2, (short) 2);
                                this._NDEFSimplifiedHandlerArray[i2] = new NDEFSimplifiedMessageHandler(this._NDEFHandlerArray[i2]);
                            } else {
                                Log.v(getClass().getName(), "Error in decodeTagType4A: Failed to read NDEF file content");
                            }
                        }
                    }
                } catch (Exception unused) {
                    Log.v(getClass().getName(), "Error in decodeTagType4A: Exception when accessing NDEF file");
                    this._NDEFHandlerArray[i2] = null;
                    this._NDEFSimplifiedHandlerArray[i2] = null;
                }
            }
            this._mcurrentValidTLVBlockID = 0;
            if (isASystemFileTag()) {
                try {
                    if (this._STTagHandler.requestSysSelect() == 1) {
                        int requestSysReadLength = this._STTagHandler.requestSysReadLength();
                        if (requestSysReadLength > 0) {
                            byte[] bArr3 = new byte[requestSysReadLength];
                            if (this._STTagHandler.requestSysRead(requestSysReadLength, bArr3, this) == 1) {
                                this._SYSHandler = new sysfileHandler(bArr3, this);
                            }
                        }
                    }
                } catch (Exception unused2) {
                    Log.v(getClass().getName(), "Error in decodeTagType4A: Exception when accessing SYS file");
                    this._SYSHandler = null;
                }
            }
            return 1;
        } catch (Exception e) {
            Log.v(getClass().getName(), "Error in decodeTagType4A: General Exception");
            e.printStackTrace();
            return 0;
        } finally {
            try {
                this._STTagHandler.closeConnection();
            } catch (Exception ignored) {
                Log.v(getClass().getName(), "Error in decodeTagType4A: Exception when closing Tag Handler");
            }
        }
    }

    private boolean isASystemFileTag() {
        Boolean bool = false;
        Tag tag = this._Tag;
        if (tag != null) {
            this._Type = decodeTagType(tag);
            decodeTagID(this._Tag.getId());
            identifyProduct();
            for (NfcMenus nfcMenus : intProductsDescr[this._intID]._MenusList) {
                if (nfcMenus == NfcMenus.NFC_MENU_SYS_FILE) {
                    bool = true;
                }
            }
        }
        return bool.booleanValue();
    }

    public int writeNDEFFile() {
        if (this._mcurrentValidTLVBlockID == -1) {
            this._mcurrentValidTLVBlockID = 0;
        }
        return writeNDEFFile(this._mcurrentValidTLVBlockID);
    }

    public int writeNDEFFile(int i) {
        this._mcurrentValidTLVBlockID = i;
        if (setInSelectNDEFState(i) == 0) {
            Log.d("TAG", "writLockedNDEFFile Failed to select NDEF File");
            return 0;
        }
        stnfcndefhandler stnfcndefhandlerVar = this._NDEFHandlerArray[this._mcurrentValidTLVBlockID];
        if (stnfcndefhandlerVar != null && this._STTagHandler.updateBinary(stnfcndefhandlerVar.serialize(), this)) {
            return 1;
        }
        Log.v(getClass().getName(), "Error in writLockedNDEFFile: Failed to update binary");
        return 0;
    }

    public int readLockedNDEFFile(String str) {
        int i = this._mcurrentValidTLVBlockID;
        int i2 = 0;
        if (i == -1) {
            return 0;
        }
        setInSelectNDEFState(i);
        if (str.length() % 2 != 0) {
            str = str + "F";
        }
        byte[] bArr = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
        System.arraycopy(stnfchelper.hexStringToByteArray(str), 0, bArr, 0, str.length() / 2);
        if (this._STTagHandler.isNDEFReadUnLocked(bArr)) {
            byte[] bArr2 = new byte[this._STTagHandler.readNdeflength() + 2];
            int ndefBinary = this._STTagHandler.readNdefBinary(bArr2, this);
            if (ndefBinary != 1) {
                Log.v(getClass().getName(), "Error in decodeTagType4A: Failed to read NDEF file content");
            } else {
                this._NDEFHandlerArray[this._mcurrentValidTLVBlockID] = new stnfcndefhandler(bArr2, (short) 2);
                this._NDEFSimplifiedHandlerArray[this._mcurrentValidTLVBlockID] = new NDEFSimplifiedMessageHandler(this._NDEFHandlerArray[this._mcurrentValidTLVBlockID]);
                i2 = ndefBinary;
            }
        }
        this._STTagHandler.closeConnection();
        return i2;
    }

    public int setInSelectSysFileState() {
        int iRequestSysSelect;
        if (this._STTagHandler == null) {
            this._STTagHandler = this.m_stnfcTagHandlerFactory.getTagHandler("STNfcTagHandler", this._Tag, getModel());
        }
        try {
            iRequestSysSelect = this._STTagHandler.SelectCommand().m_err_value;
        } catch (Exception unused) {
            Log.v(getClass().getName(), "IO Exceotion - Cannot select NDEF Tag application");
            iRequestSysSelect = 1;
        }
        if (iRequestSysSelect != 1) {
            Log.v(getClass().getName(), "Error in decodeTagType4A: Cannot select NDEF Tag application");
        } else {
            try {
                iRequestSysSelect = this._STTagHandler.requestSysSelect();
            } catch (Exception unused2) {
                Log.v(getClass().getName(), "IO Exceotion in decodeTagType4A: Cannot select SYS file");
            }
            if (iRequestSysSelect != 1) {
                Log.v(getClass().getName(), "Error in decodeTagType4A: annot select SYS file");
            }
        }
        return iRequestSysSelect;
    }

    public int setInselectNDEFState() {
        return setInSelectNDEFState(0);
    }

    public int setInSelectNDEFState(int i) {
        if (this._STTagHandler == null) {
            this._STTagHandler = this.m_stnfcTagHandlerFactory.getTagHandler("STNfcTagHandler", this._Tag, getModel());
        }
        try {
            if (this._STTagHandler.SelectCommand().m_err_value != 1) {
                Log.v(getClass().getName(), "Error in setInSelectNDEFState: Cannot select NDEF Tag application");
                return 0;
            }
            stnfccchandler directory = readType4Directory();
            if (directory == null || !directory.selectFile(this._STTagHandler, i)) {
                Log.v(getClass().getName(), "Error in setInSelectNDEFState: Cannot select NDEF file " + i);
                return 0;
            }
            return 1;
        } catch (Exception e) {
            Log.v(getClass().getName(), "IO Exception in setInSelectNDEFState");
            e.printStackTrace();
            return 0;
        }
    }

    public boolean pingTag() {
        NfcV nfcV;
        IsoDep isoDep;
        try {
            Ndef ndef = Ndef.get(getTag());
            if (getType() == NfcTagTypes.NFC_TAG_TYPE_4A && (isoDep = IsoDep.get(getTag())) != null) {
                try {
                    isoDep.close();
                    isoDep.connect();
                    if (isoDep.isConnected()) {
                        isoDep.close();
                        return true;
                    }
                    isoDep.close();
                    return false;
                } catch (IOException e) {
                    e.printStackTrace();
                    Log.d(TAG, "IOException while Tag Ping !");
                    return false;
                }
            }
            Log.e("pingTag", "point b");
            if (getType() == NfcTagTypes.NFC_TAG_TYPE_V && (nfcV = NfcV.get(getTag())) != null) {
                try {
                    nfcV.close();
                    nfcV.connect();
                    if (nfcV.isConnected()) {
                        nfcV.close();
                        return true;
                    }
                    nfcV.close();
                    return false;
                } catch (IOException unused) {
                    Log.d(TAG, "IOException while Tag Ping !");
                    return false;
                }
            }
            Log.e("pingTag", "point c");
            if (ndef == null) {
                NdefFormatable ndefFormatable = NdefFormatable.get(getTag());
                if (ndefFormatable != null) {
                    try {
                        ndefFormatable.close();
                        ndefFormatable.connect();
                        if (ndefFormatable.isConnected()) {
                            ndefFormatable.close();
                            return true;
                        }
                        ndefFormatable.close();
                        return false;
                    } catch (IOException unused2) {
                        Log.d(TAG, "IOException while Tag Ping !");
                    }
                }
                return false;
            }
            try {
                ndef.close();
                ndef.connect();
                if (ndef.isConnected()) {
                    ndef.close();
                    return true;
                }
                ndef.close();
                return false;
            } catch (IOException unused3) {
                Log.d(TAG, "IOException while Tag Ping !");
                return false;
            }
        } catch (SecurityException e) {
            Log.e(TAG, "SecurityException while Tag Ping (tag likely out of date): " + e.getMessage());
            return false;
        } catch (Exception e) {
            Log.e(TAG, "General Exception while Tag Ping: " + e.getMessage());
            return false;
        }
    }

    public int reportactionstatus(String str, int i) {
        Log.d("TAG", str);
        toastStatus(str);
        return i;
    }
}
