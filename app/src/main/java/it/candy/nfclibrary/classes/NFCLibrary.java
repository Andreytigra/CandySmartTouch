package it.candy.nfclibrary.classes;

import android.nfc.Tag;
import android.util.Log;
import it.candy.nfclibrary.models.CandyNFCCommandMessageBase;
import it.candy.nfclibrary.st.ndef.NDEFCandyCtrlTranspMessage;
import it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessage;
import it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessageHandler;
import it.candy.nfclibrary.st.ndef.stndefwritestatus;
import it.candy.nfclibrary.st.nfc4.NFCTag;
import it.candy.nfclibrary.st.nfc4.stnfchelper;

/* JADX INFO: loaded from: classes2.dex */
public class NFCLibrary {
    public static final byte[] DEFAULT_PASSWORD = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    private static final String TAG = "NFCLibrary";
    private static String _modificationpassword;
    private static byte[] _modificationpassword128bitslong;
    private static String _password;
    private static byte[] _password128bitslong;

    public static byte[] readCommandResponseMessageFromSlot(int i, CandyNFCCommandMessageBase candyNFCCommandMessageBase) {
        NDEFSimplifiedMessage nDEFSimplifiedMessage;
        NFCTag nFCTag = new NFCTag(STDriver.getCurrentTag());
        byte[] response = null;
        try {
            if (nFCTag.pingTag()) {
                STDriver.useSlot(i);
                nFCTag.decodeTag();
                NDEFSimplifiedMessageHandler nDEFSimplifiedHandler = nFCTag.getNDEFSimplifiedHandler(i);
                if (nDEFSimplifiedHandler != null && (nDEFSimplifiedMessage = nDEFSimplifiedHandler.getNDEFSimplifiedMessage()) != null && nDEFSimplifiedMessage.getNDEFMessage() != null) {
                    byte[] byteArray = nDEFSimplifiedHandler.getNDEFSimplifiedMessage().getNDEFMessage().toByteArray();
                    Log.d(TAG, "read " + byteArray.length + " bytes");
                    if (candyNFCCommandMessageBase.correctResponse(byteArray)) {
                        response = candyNFCCommandMessageBase.getResponse(byteArray);
                    }
                }
            } else {
                Log.d("--", "no ping");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }

    public static stndefwritestatus writeMessageWithStatus(NDEFSimplifiedMessage nDEFSimplifiedMessage, int i) {
        initiatePasswordsWrite();
        try {
            Tag currentTag = STDriver.getCurrentTag();
            NFCTag nFCTag = new NFCTag(currentTag);
            STDriver.useSlot(i);
            if (nFCTag.pingTag()) {
                stndefwritestatus stndefwritestatusVarWriteLockedNDEFMessage = nFCTag.writeLockedNDEFMessage(nDEFSimplifiedMessage);
                try {
                    Thread.sleep(200L);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (stndefwritestatusVarWriteLockedNDEFMessage == stndefwritestatus.WRITE_STATUS_OK) {
                    NFCUtility.updateGPO(false, currentTag);
                    try {
                        Thread.sleep(1200L);
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                    NFCUtility.updateGPO(true, currentTag);
                }
                return stndefwritestatusVarWriteLockedNDEFMessage;
            }
            return stndefwritestatus.WRITE_STATUS_ERR_TAG_LOST;
        } catch (Exception e3) {
            Log.w(TAG, "NFC write: " + e3.getClass().getSimpleName());
            return stndefwritestatus.WRITE_STATUS_ERR_IO;
        }
    }

    protected static void initiatePasswordsWrite() {
        _modificationpassword = "AA";
        _password128bitslong = null;
        String str = _password;
        if (str != null) {
            _password128bitslong = new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
            System.arraycopy(stnfchelper.hexStringToByteArray(str), 0, _password128bitslong, 0, _password.length() / 2);
        }
        _modificationpassword128bitslong = null;
        String str2 = _modificationpassword;
        if (str2 != null) {
            _modificationpassword128bitslong = new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
            System.arraycopy(stnfchelper.hexStringToByteArray(str2), 0, _modificationpassword128bitslong, 0, _modificationpassword.length() / 2);
        }
    }

}
