package it.candy.nfclibrary.st.ndef;

import java.util.Collection;
import java.util.Collections;
import java.util.Hashtable;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class NDEFSimplifiedMessageHandler {
    private static final Hashtable<String, NDEFSimplifiedMessageType> SupportedNDEFSimpleMsgList = new Hashtable<String, NDEFSimplifiedMessageType>() { // from class: it.candy.nfclibrary.st.ndef.NDEFSimplifiedMessageHandler.1
        {
            put("", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_EMPTY);
            put("Text", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_TEXT);
            put("BT Handover", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_BTHANDOVER);
            put("BT Handover", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_WIFIHANDOVER);
            put("vCard", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_VCARD);
            put("discoCtrl", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_EXT_M24SRDISCOCTRL);
            put("AAR", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_AAR);
            put("Mail", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_MAIL);
            put("Smart Poster", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_SP);
            put("Byte Message", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_EXT_CANDYCTRL);
            put("Transp Byte Message", NDEFSimplifiedMessageType.NDEF_SIMPLE_MSG_TYPE_EXT_TRANSP_CANDYCTRL);
        }
    };
    private NDEFSimplifiedMessage _curMessage = null;
    private stnfcndefhandler _ndefHandler;

    public NDEFSimplifiedMessageHandler(stnfcndefhandler stnfcndefhandlerVar) {
        this._ndefHandler = stnfcndefhandlerVar;
        if (stnfcndefhandlerVar != null) {
            parseNdefMsg();
        }
    }

    public NDEFSimplifiedMessage getNDEFSimplifiedMessage() {
        return this._curMessage;
    }

    public static Collection<String> getSupportedSimpleMsgStrList() {
        return Collections.list(SupportedNDEFSimpleMsgList.keys());
    }

    public static NDEFSimplifiedMessageType getMsgTypeFromStr(String str) {
        return SupportedNDEFSimpleMsgList.get(str);
    }

    public static String getStrFromMsgType(NDEFSimplifiedMessageType nDEFSimplifiedMessageType) {
        Hashtable<String, NDEFSimplifiedMessageType> hashtable = SupportedNDEFSimpleMsgList;
        if (hashtable.containsValue(nDEFSimplifiedMessageType)) {
            for (Map.Entry<String, NDEFSimplifiedMessageType> entry : hashtable.entrySet()) {
                if (nDEFSimplifiedMessageType == entry.getValue()) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }

    public static int getMsgPositionInList(NDEFSimplifiedMessageType nDEFSimplifiedMessageType) {
        return nDEFSimplifiedMessageType.ordinal();
    }

    void parseNdefMsg() {
        if (this._ndefHandler.getRecordNb() > 1) {
            NDEFMultipleRecordMessage nDEFMultipleRecordMessage = new NDEFMultipleRecordMessage();
            this._curMessage = nDEFMultipleRecordMessage;
            nDEFMultipleRecordMessage.setNDEFMessage((tnf) null, (byte[]) null, this._ndefHandler);
            return;
        }
        if (NDEFTextMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFTextMessage nDEFTextMessage = new NDEFTextMessage();
            this._curMessage = nDEFTextMessage;
            nDEFTextMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFURIMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0)) && this._ndefHandler.getpayload(0)[0] != 6) {
            NDEFURIMessage nDEFURIMessage = new NDEFURIMessage();
            this._curMessage = nDEFURIMessage;
            nDEFURIMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFSmsMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0)) && this._ndefHandler.getpayload(0)[0] == 0 && new String(this._ndefHandler.getpayload(0)).matches(".?(sms:).*")) {
            NDEFSmsMessage nDEFSmsMessage = new NDEFSmsMessage();
            this._curMessage = nDEFSmsMessage;
            nDEFSmsMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFURIMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0)) && this._ndefHandler.getpayload(0)[0] == 6) {
            NDEFMailMessage nDEFMailMessage = new NDEFMailMessage();
            this._curMessage = nDEFMailMessage;
            nDEFMailMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFVCardMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFVCardMessage nDEFVCardMessage = new NDEFVCardMessage();
            this._curMessage = nDEFVCardMessage;
            nDEFVCardMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFDiscoveryKitCtrlMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFDiscoveryKitCtrlMessage nDEFDiscoveryKitCtrlMessage = new NDEFDiscoveryKitCtrlMessage();
            this._curMessage = nDEFDiscoveryKitCtrlMessage;
            nDEFDiscoveryKitCtrlMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFBTHandoverMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFBTHandoverMessage nDEFBTHandoverMessage = new NDEFBTHandoverMessage();
            this._curMessage = nDEFBTHandoverMessage;
            nDEFBTHandoverMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFAarMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFAarMessage nDEFAarMessage = new NDEFAarMessage();
            this._curMessage = nDEFAarMessage;
            nDEFAarMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFSPMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFSPMessage nDEFSPMessage = new NDEFSPMessage();
            this._curMessage = nDEFSPMessage;
            nDEFSPMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
            return;
        }
        if (NDEFWifiHandoverMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFWifiHandoverMessage nDEFWifiHandoverMessage = new NDEFWifiHandoverMessage();
            this._curMessage = nDEFWifiHandoverMessage;
            nDEFWifiHandoverMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
        } else if (NDEFCandyCtrlMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFCandyCtrlMessage nDEFCandyCtrlMessage = new NDEFCandyCtrlMessage();
            this._curMessage = nDEFCandyCtrlMessage;
            nDEFCandyCtrlMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
        } else if (NDEFCandyCtrlTranspMessage.isSimplifiedMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0))) {
            NDEFCandyCtrlTranspMessage nDEFCandyCtrlTranspMessage = new NDEFCandyCtrlTranspMessage();
            this._curMessage = nDEFCandyCtrlTranspMessage;
            nDEFCandyCtrlTranspMessage.setNDEFMessage(this._ndefHandler.gettnf(0), this._ndefHandler.gettype(0), this._ndefHandler);
        }
    }
}
