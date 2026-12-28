package it.candy.nfclibrary.st.ndef;

import android.util.Log;
import java.util.Arrays;
import java.util.Scanner;

/* JADX INFO: loaded from: classes2.dex */
public class VCardParser {
    String[] _StringArray;
    Scanner _scanner;
    String _string2parse;

    public VCardParser(byte[] bArr) {
        String string = bArr.toString();
        this._string2parse = string;
        if (string.isEmpty()) {
            return;
        }
        this._scanner = new Scanner(this._string2parse);
    }

    public VCardParser(String str) {
        this._string2parse = str;
        this._StringArray = str.split("\\n");
        if (this._string2parse.isEmpty()) {
            return;
        }
        this._scanner = new Scanner(str);
    }

    public int parse(VcardHandler vcardHandler) {
        this._scanner.useDelimiter("\n");
        while (this._scanner.hasNext()) {
            String[] strArrSplit = this._scanner.next().split(":");
            if (strArrSplit.length >= 2) {
                String[] strArrSplit2 = strArrSplit[0].split(";");
                String[] strArrSplit3 = strArrSplit[1].split(";");
                if (strArrSplit2[0].equals("BEGIN")) {
                    Log.d("Parser", "BEGIN Flag detected!");
                } else if (strArrSplit2[0].equals("END")) {
                    Log.d("Parser", "END Flag detected!");
                } else if (strArrSplit2[0].equals("VERSION")) {
                    Log.d("Parser", "VERSION Flag detected!");
                    Log.d("Parser", "Current Version is  " + strArrSplit3[0]);
                } else if (strArrSplit2[0].equals("N")) {
                    Log.d("Parser", "NAME Flag detected!");
                    Log.d("Parser", "Current NAME is  " + Arrays.toString(strArrSplit3));
                    vcardHandler.setName(appendStringFromArrayString(strArrSplit3));
                } else if (strArrSplit2[0].equals("FN")) {
                    Log.d("Parser", "FULL NAME Flag detected!");
                    Log.d("Parser", "Current FULL NAME is" + Arrays.toString(strArrSplit3));
                    vcardHandler.setFormatedName(appendStringFromArrayString(strArrSplit3));
                } else if (strArrSplit2[0].equals("EMAIL")) {
                    Log.d("Parser", "EMAIL Flag detected!");
                    Log.d("Parser", "Current EMAIL is" + Arrays.toString(strArrSplit3));
                    vcardHandler.setEmail(appendStringFromArrayString(strArrSplit3));
                } else if (strArrSplit2[0].equals("NICKNAME")) {
                    Log.d("Parser", "NICKNAME Flag detected!");
                    Log.d("Parser", "Current EMAIL is" + Arrays.toString(strArrSplit3));
                    vcardHandler.setNickName(appendStringFromArrayString(strArrSplit3));
                } else if (strArrSplit2[0].equals("TEL")) {
                    Log.d("Parser", "TEL Flag detected!");
                    Log.d("Parser", "Current TEL is" + Arrays.toString(strArrSplit3));
                    vcardHandler.setNumber(appendStringFromArrayString(strArrSplit3));
                } else if (strArrSplit2[0].equals("ADR")) {
                    Log.d("Parser", "ADR Flag detected!");
                    Log.d("Parser", "Current ADR is" + Arrays.toString(strArrSplit3));
                    vcardHandler.setSPAddr(appendStringFromArrayString(strArrSplit3));
                } else if (strArrSplit2[0].equals("URL")) {
                    Log.d("Parser", "WebSite URI Flag detected!");
                    Log.d("Parser", "Current URI is" + Arrays.toString(strArrSplit3));
                    vcardHandler.setWebSite(appendStringFromArrayString(strArrSplit3));
                } else if (strArrSplit2[0].equals("PHOTO")) {
                    String str = strArrSplit3[0];
                    boolean z = false;
                    while (this._scanner.hasNext() && !z) {
                        String[] strArrSplit4 = this._scanner.next().split(":");
                        if (strArrSplit4.length == 1) {
                            str = str + strArrSplit4[0];
                        } else {
                            z = true;
                        }
                    }
                    Log.d("Parser", "PHOTO Flag detected!");
                    Log.d("Parser", "Current Photo is" + Arrays.toString(strArrSplit3));
                    vcardHandler.setPhoto(str);
                } else {
                    Log.d("Parser", "Token " + strArrSplit2[0] + " not yet handled!");
                }
            }
        }
        return 0;
    }

    private String appendStringFromArrayString(String[] strArr) {
        StringBuffer stringBuffer = new StringBuffer();
        for (String str : strArr) {
            stringBuffer.append(str);
            stringBuffer.append(" ");
        }
        return stringBuffer.toString();
    }
}
