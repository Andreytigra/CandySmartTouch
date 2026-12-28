package it.candy.nfclibrary.st.nfc4;

import java.util.Hashtable;

/* JADX INFO: loaded from: classes2.dex */
public class stnfccchandler implements CCFileGenHandler {
    static final int MAX_FILES = 8;
    private Hashtable<stnfcProtectionLockStates, String> NdefTLockStateDescr;
    protected TLVBlock[] _mTLVBlockArray;
    protected short _mnbTLVBlocks;
    protected short mcclength;
    protected short mccmappingver;
    protected short mmaxbytesread;
    protected short mmaxbyteswritten;

    @Override // it.candy.nfclibrary.st.nfc4.CCFileGenHandler
    public byte getCCVersion() {
        return (byte) 0;
    }

    public class TLVBlock {
        protected short mtfield = 0;
        protected short mlfield = 0;
        protected int mfieldId = 0;
        protected int mndeffilelength = 0;
        protected short mreadeaccess = 0;
        protected short mwriteaccess = 0;
        protected short mextreadaccess = 0;
        protected short mextwriteaccess = 0;
        protected stnfcProtectionLockStates mextreadstate = stnfcProtectionLockStates.NDEF_LOCK_NO;
        protected stnfcProtectionLockStates mextwritestate = stnfcProtectionLockStates.NDEF_LOCK_NO;

        public TLVBlock() {
        }
    }

    public stnfccchandler() {
        this.NdefTLockStateDescr = new Hashtable<stnfcProtectionLockStates, String>() { // from class: it.candy.nfclibrary.st.nfc4.stnfccchandler.1
            {
                put(stnfcProtectionLockStates.NDEF_LOCK_NO, "NDEF no lock");
                put(stnfcProtectionLockStates.NDEF_LOCK_SOFT, "NDEF soft lock");
                put(stnfcProtectionLockStates.NDEF_LOCK_PERMANENT, "NDEF permanent lock");
            }
        };
        this.mcclength = (short) 0;
        this.mccmappingver = (short) 0;
        this.mmaxbytesread = (short) 0;
        this.mmaxbyteswritten = (short) 0;
        this._mnbTLVBlocks = (short) 1;
        TLVBlock[] tLVBlockArr = new TLVBlock[1];
        this._mTLVBlockArray = tLVBlockArr;
        tLVBlockArr[0].mtfield = (short) 0;
        this._mTLVBlockArray[0].mlfield = (short) 0;
        this._mTLVBlockArray[0].mfieldId = 0;
        this._mTLVBlockArray[0].mndeffilelength = 0;
        this._mTLVBlockArray[0].mreadeaccess = (short) 0;
        this._mTLVBlockArray[0].mwriteaccess = (short) 0;
        this._mTLVBlockArray[0].mextreadaccess = (short) 0;
        this._mTLVBlockArray[0].mextwriteaccess = (short) 0;
        this._mTLVBlockArray[0].mextreadstate = stnfcProtectionLockStates.NDEF_LOCK_NO;
        this._mTLVBlockArray[0].mextwritestate = stnfcProtectionLockStates.NDEF_LOCK_NO;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public stnfccchandler(byte[] bArr) {
        this.NdefTLockStateDescr = new Hashtable<stnfcProtectionLockStates, String>() { // from class: it.candy.nfclibrary.st.nfc4.stnfccchandler.1
            {
                put(stnfcProtectionLockStates.NDEF_LOCK_NO, "NDEF no lock");
                put(stnfcProtectionLockStates.NDEF_LOCK_SOFT, "NDEF soft lock");
                put(stnfcProtectionLockStates.NDEF_LOCK_PERMANENT, "NDEF permanent lock");
            }
        };
        short length = (short) bArr.length;
        if (length == 0 || length < 7) {
            this.mcclength = (short) 0;
            this.mccmappingver = (short) 0;
            this.mmaxbytesread = (short) 0;
            this.mmaxbyteswritten = (short) 0;
            this._mnbTLVBlocks = (short) 1;
            TLVBlock[] tLVBlockArr = new TLVBlock[1];
            this._mTLVBlockArray = tLVBlockArr;
            tLVBlockArr[0].mtfield = (short) 0;
            this._mTLVBlockArray[0].mlfield = (short) 0;
            this._mTLVBlockArray[0].mfieldId = 0;
            this._mTLVBlockArray[0].mndeffilelength = 0;
            this._mTLVBlockArray[0].mreadeaccess = (short) 0;
            this._mTLVBlockArray[0].mwriteaccess = (short) 0;
            this._mTLVBlockArray[0].mextreadaccess = (short) 0;
            this._mTLVBlockArray[0].mextwriteaccess = (short) 0;
            this._mTLVBlockArray[0].mextreadstate = stnfcProtectionLockStates.NDEF_LOCK_NO;
            this._mTLVBlockArray[0].mextwritestate = stnfcProtectionLockStates.NDEF_LOCK_NO;
            return;
        }
        this.mcclength = (short) (((bArr[0] << 8) & 255) + (bArr[1] & 255));
        this.mccmappingver = (short) (bArr[2] & 255);
        this.mmaxbytesread = (short) (((bArr[3] << 8) & 255) + (bArr[4] & 255));
        this.mmaxbyteswritten = (short) (((bArr[5] << 8) & 255) + (bArr[6] & 255));
        short length2 = (short) ((bArr.length - 7) / 8);
        this._mnbTLVBlocks = length2;
        this._mTLVBlockArray = new TLVBlock[length2];
        for (int i = 0; i < this._mnbTLVBlocks; i++) {
            this._mTLVBlockArray[i] = new TLVBlock();
            int i2 = i * 8;
            this._mTLVBlockArray[i].mtfield = bArr[i2 + 7];
            this._mTLVBlockArray[i].mlfield = bArr[i2 + 8];
            this._mTLVBlockArray[i].mfieldId = ((bArr[i2 + 9] & 255) << 8) + (bArr[i2 + 10] & 255);
            this._mTLVBlockArray[i].mndeffilelength = ((bArr[i2 + 11] & 255) << 8) + (bArr[i2 + 12] & 255);
            this._mTLVBlockArray[i].mreadeaccess = bArr[i2 + 13];
            this._mTLVBlockArray[i].mwriteaccess = bArr[i2 + 14];
            this._mTLVBlockArray[i].mextreadaccess = (short) 0;
            this._mTLVBlockArray[i].mextwriteaccess = (short) 0;
            this._mTLVBlockArray[i].mextreadstate = stnfcProtectionLockStates.NDEF_LOCK_NO;
            this._mTLVBlockArray[i].mextwritestate = stnfcProtectionLockStates.NDEF_LOCK_NO;
        }
    }

    public short getcclength() {
        return this.mcclength;
    }

    public short getccmappingver() {
        return this.mccmappingver;
    }

    public short getmaxbytesread() {
        return this.mmaxbytesread;
    }

    public short getmaxbyteswritten() {
        return this.mmaxbyteswritten;
    }

    @Override // it.candy.nfclibrary.st.nfc4.CCFileGenHandler
    public short getNbFile() {
        return this._mnbTLVBlocks;
    }

    public short getnbNDEFFile() {
        return this._mnbTLVBlocks;
    }

    public short getnbTLVblocks() {
        return this._mnbTLVBlocks;
    }

    public short gettfield(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mtfield;
        }
        return (short) 0;
    }

    public short getlfield(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mlfield;
        }
        return (short) 0;
    }

    // This driver only handles fixed-length NDEF File Control TLVs (Type 4 v2).
    static stnfccchandler parseDirectory(byte[] bytes) {
        if (bytes.length < 15 || (bytes.length - 7) % 8 != 0 ||
                ((bytes[0] & 255) << 8 | (bytes[1] & 255)) != bytes.length) return null;
        stnfccchandler cc = new stnfccchandler(bytes);
        for (int index = 0; index < cc.getnbNDEFFile(); index++) {
            if (cc.gettfield(index) != 4 || cc.getlfield(index) != 6 ||
                    cc.getndeffilelength(index) < 2) return null;
            int id = cc.getfieldId(index);
            if (id == 0 || id == 0xE102 || id == 0xE103 || id == 0x3F00 ||
                    id == 0x3FFF || id == 0xFFFF) return null;
            for (int prev = 0; prev < index; prev++) {
                if (cc.getfieldId(prev) == id) return null;
            }
        }
        return cc;
    }

    boolean selectFile(stnfcTagGenHandler handler, int slot) {
        // The array index belongs to the Android driver, not to the ISO file namespace.
        return slot >= 0 && slot < getnbNDEFFile() &&
                handler.selectNdef(getfieldId(slot)).m_err_value == 1;
    }

    public int getfieldId(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mfieldId;
        }
        return 0;
    }

    public int getndeffilelength(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mndeffilelength;
        }
        return 0;
    }

    public short getreadaccess(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mreadeaccess;
        }
        return (short) 0;
    }

    public short getwriteaccess(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mwriteaccess;
        }
        return (short) 0;
    }

    public short getextreadaccess(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mextreadaccess;
        }
        return (short) 0;
    }

    public short getextwriteaccess(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mextwriteaccess;
        }
        return (short) 0;
    }

    public boolean isNDEFLOCKWrite(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mwriteaccess == -128 || this._mTLVBlockArray[i].mextwriteaccess == -128;
        }
        return false;
    }

    @Override // it.candy.nfclibrary.st.nfc4.CCFileGenHandler
    public boolean isNDEFLOCKRead(int i) {
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        if (tLVBlock != null) {
            return tLVBlock.mreadeaccess == -128 || this._mTLVBlockArray[i].mextreadaccess == -128;
        }
        return false;
    }

    public boolean isNDEFPermanentLOCKWrite(int i) {
        if (this._mTLVBlockArray[i].mextwritestate == stnfcProtectionLockStates.NDEF_LOCK_PERMANENT) {
            return true;
        }
        if (this._mTLVBlockArray[i].mextwritestate == stnfcProtectionLockStates.NDEF_LOCK_SOFT) {
            return false;
        }
        TLVBlock tLVBlock = this._mTLVBlockArray[i];
        return tLVBlock != null && tLVBlock.mwriteaccess == -1;
    }

    @Override // it.candy.nfclibrary.st.nfc4.CCFileGenHandler
    public boolean isNDEFPermanentLOCKRead(int i) {
        TLVBlock tLVBlock;
        TLVBlock[] tLVBlockArr = this._mTLVBlockArray;
        if (i >= tLVBlockArr.length) {
            return false;
        }
        if (tLVBlockArr[i].mextreadstate == stnfcProtectionLockStates.NDEF_LOCK_PERMANENT) {
            return true;
        }
        return (this._mTLVBlockArray[i].mextreadstate == stnfcProtectionLockStates.NDEF_LOCK_SOFT || (tLVBlock = this._mTLVBlockArray[i]) == null || tLVBlock.mreadeaccess != -2) ? false : true;
    }

    public String getNDEFRWLockState(int i, boolean z) {
        if (z) {
            return this.NdefTLockStateDescr.get(this._mTLVBlockArray[i].mextreadstate);
        }
        return this.NdefTLockStateDescr.get(this._mTLVBlockArray[i].mextwritestate);
    }

    public void setextwriteaccessenabled(int i, boolean z) {
        if (z) {
            this._mTLVBlockArray[i].mextwriteaccess = (short) -128;
        } else {
            this._mTLVBlockArray[i].mextwriteaccess = (short) 0;
        }
    }

    public void setextreadaccessenabled(int i, boolean z) {
        if (z) {
            this._mTLVBlockArray[i].mextreadaccess = (short) -128;
        } else {
            this._mTLVBlockArray[i].mextreadaccess = (short) 0;
        }
    }

    public void resetextwriteaccessenabled(int i) {
        this._mTLVBlockArray[i].mextwriteaccess = (short) 0;
        resetWlockState(i);
    }

    public void resetextreadaccessenabled(int i) {
        this._mTLVBlockArray[i].mextreadaccess = (short) 0;
        resetRlockState(i);
    }

    private void setWlockState(int i, stnfcProtectionLockStates stnfcprotectionlockstates) {
        this._mTLVBlockArray[i].mextwritestate = stnfcprotectionlockstates;
    }

    private void setRlockState(int i, stnfcProtectionLockStates stnfcprotectionlockstates) {
        this._mTLVBlockArray[i].mextreadstate = stnfcprotectionlockstates;
    }

    private void resetWlockState(int i) {
        this._mTLVBlockArray[i].mextwritestate = stnfcProtectionLockStates.NDEF_LOCK_NO;
    }

    private void resetRlockState(int i) {
        this._mTLVBlockArray[i].mextreadstate = stnfcProtectionLockStates.NDEF_LOCK_NO;
    }

    public void setProtectionWLockState(int i, boolean z, stnfcProtectionLockStates stnfcprotectionlockstates) {
        setextwriteaccessenabled(i, z);
        setWlockState(i, stnfcprotectionlockstates);
    }

    public void setProtectionRLockState(int i, boolean z, stnfcProtectionLockStates stnfcprotectionlockstates) {
        setextreadaccessenabled(i, z);
        setRlockState(i, stnfcprotectionlockstates);
    }

    @Override // it.candy.nfclibrary.st.nfc4.CCFileGenHandler
    public int getCCLength() {
        return this.mcclength;
    }
}
