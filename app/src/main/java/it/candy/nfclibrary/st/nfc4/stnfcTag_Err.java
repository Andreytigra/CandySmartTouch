package it.candy.nfclibrary.st.nfc4;

/* JADX INFO: loaded from: classes2.dex */
public abstract class stnfcTag_Err {
    protected byte[] _SWField = {0, 0};
    protected byte[] _answer = null;

    public abstract boolean isError();

    public abstract boolean isSuccess();

    public abstract boolean isWarning();

    public abstract String translate();

    public void reset() {
        byte[] bArr = this._SWField;
        bArr[0] = 0;
        bArr[1] = 0;
        this._answer = null;
    }

    public void initBuff(int i) {
        this._answer = new byte[i];
    }

    public void resetBuff(int i) {
        this._answer = null;
    }

    public byte getSW1() {
        return this._SWField[0];
    }

    public byte getSW2() {
        return this._SWField[1];
    }

    public void setSW1(byte b) {
        this._SWField[0] = b;
    }

    public void setSW2(byte b) {
        this._SWField[1] = b;
    }

    public boolean hasAnswerData() {
        return this._answer.length != 0;
    }

    public byte[] get() {
        return this._SWField;
    }

    public byte[] getbuffAnswer() {
        return this._answer;
    }

    public void set(byte[] bArr) {
        if (bArr == null) {
            byte[] bArr2 = this._SWField;
            bArr2[0] = 0;
            bArr2[1] = 0;
        } else {
            if (bArr.length < 2) {
                reset();
                return;
            }
            byte[] bArr3 = this._SWField;
            bArr3[0] = bArr[bArr.length - 2];
            bArr3[1] = bArr[bArr.length - 1];
            if (bArr.length - 2 > 0) {
                byte[] bArr4 = this._answer;
                if (bArr4 == null || bArr4.length != bArr.length - 2) {
                    this._answer = new byte[bArr.length - 2];
                }
                System.arraycopy(bArr, 0, this._answer, 0, bArr.length - 2);
            }
        }
    }
}
