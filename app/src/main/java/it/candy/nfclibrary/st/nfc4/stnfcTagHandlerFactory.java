package it.candy.nfclibrary.st.nfc4;

import android.nfc.Tag;

/* JADX INFO: loaded from: classes2.dex */
public class stnfcTagHandlerFactory {
    public stnfcTagGenHandler getTagHandler(String str, Tag tag, String str2) {
        if (str == null) {
            return null;
        }
        if (str.equalsIgnoreCase("STNfcTagHandler")) {
            return new STNfcTagHandler(tag);
        }
        str.equalsIgnoreCase("STNfcTagVHandler");
        return null;
    }
}
