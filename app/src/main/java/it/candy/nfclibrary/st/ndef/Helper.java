package it.candy.nfclibrary.st.ndef;


/* JADX INFO: loaded from: classes2.dex */
public class Helper {
    private static final char[] HEX_ARRAY = "0123456789ABCDEF".toCharArray();

    public static String castHexKeyboard(String str) {
        String upperCase = str.toUpperCase();
        char[] charArray = upperCase.toCharArray();
        String str2 = "";
        for (int i = 0; i < upperCase.length(); i++) {
            char c = charArray[i];
            if (c != '0' && c != '1' && c != '2' && c != '3' && c != '4' && c != '5' && c != '6' && c != '7' && c != '8' && c != '9' && c != 'A' && c != 'B' && c != 'C' && c != 'D' && c != 'E') {
                charArray[i] = 'F';
            }
            str2 = str2 + charArray[i];
        }
        return str2;
    }

    public static boolean checkDataHexa(String str) {
        String upperCase = str.toUpperCase();
        char[] charArray = upperCase.toCharArray();
        boolean z = true;
        for (int i = 0; i < upperCase.length(); i++) {
            char c = charArray[i];
            if (c != '0' && c != '1' && c != '2' && c != '3' && c != '4' && c != '5' && c != '6' && c != '7' && c != '8' && c != '9' && c != 'A' && c != 'B' && c != 'C' && c != 'D' && c != 'E' && c != 'F') {
                z = false;
            }
        }
        return z;
    }

    public static String checkAndChangeDataHexa(String str) {
        String upperCase = str.toUpperCase();
        char[] charArray = upperCase.toCharArray();
        String str2 = "";
        for (int i = 0; i < upperCase.length(); i++) {
            char c = charArray[i];
            if (c == '0' || c == '1' || c == '2' || c == '3' || c == '4' || c == '5' || c == '6' || c == '7' || c == '8' || c == '9' || c == 'A' || c == 'B' || c == 'C' || c == 'D' || c == 'E' || c == 'F') {
                str2 = str2 + charArray[i];
            }
        }
        return str2;
    }

    public static boolean checkFileName(String str) {
        char[] charArray = str.toCharArray();
        boolean z = true;
        for (int i = 0; i < str.length(); i++) {
            char c = charArray[i];
            if (c != '0' && c != '1' && c != '2' && c != '3' && c != '4' && c != '5' && c != '6' && c != '7' && c != '8' && c != '9' && c != 'a' && c != 'b' && c != 'c' && c != 'd' && c != 'e' && c != 'f' && c != 'g' && c != 'h' && c != 'i' && c != 'j' && c != 'k' && c != 'l' && c != 'm' && c != 'n' && c != 'o' && c != 'p' && c != 'q' && c != 'r' && c != 's' && c != 't' && c != 'u' && c != 'v' && c != 'w' && c != 'x' && c != 'y' && c != 'z' && c != 'A' && c != 'B' && c != 'C' && c != 'D' && c != 'E' && c != 'F' && c != 'G' && c != 'H' && c != 'I' && c != 'J' && c != 'K' && c != 'L' && c != 'M' && c != 'N' && c != 'O' && c != 'P' && c != 'Q' && c != 'R' && c != 'S' && c != 'T' && c != 'U' && c != 'V' && c != 'W' && c != 'X' && c != 'Y' && c != 'Z' && c != '.' && c != '_') {
                z = false;
            }
        }
        return z;
    }

    public static String checkAndChangeFileName(String str) {
        char[] charArray = str.toCharArray();
        String str2 = "";
        for (int i = 0; i < str.length(); i++) {
            char c = charArray[i];
            if (c == '0' || c == '1' || c == '2' || c == '3' || c == '4' || c == '5' || c == '6' || c == '7' || c == '8' || c == '9' || c == 'a' || c == 'b' || c == 'c' || c == 'd' || c == 'e' || c == 'f' || c == 'g' || c == 'h' || c == 'i' || c == 'j' || c == 'k' || c == 'l' || c == 'm' || c == 'n' || c == 'o' || c == 'p' || c == 'q' || c == 'r' || c == 's' || c == 't' || c == 'u' || c == 'v' || c == 'w' || c == 'x' || c == 'y' || c == 'z' || c == 'A' || c == 'B' || c == 'C' || c == 'D' || c == 'E' || c == 'F' || c == 'G' || c == 'H' || i == 'I' || i == 'J' || i == 'K' || i == 'L' || i == 'M' || i == 'N' || i == 'O' || i == 'P' || i == 'Q' || i == 'R' || i == 'S' || i == 'T' || i == 'U' || i == 'V' || i == 'W' || i == 'X' || i == 'Y' || i == 'Z' || c == '.' || c == '_') {
                str2 = str2 + charArray[i];
            }
        }
        return str2;
    }

    public static String StringForceDigit(String str, int i) {
        if (str == null) {
            return "";
        }
        String strReplaceAll = str.replaceAll(" ", "");
        if (strReplaceAll.length() == 4) {
            return strReplaceAll;
        }
        if (strReplaceAll.length() < i) {
            while (strReplaceAll.length() != i) {
                strReplaceAll = "0".concat(strReplaceAll);
            }
        }
        return strReplaceAll;
    }

    public static String ConvertHexByteToString(byte b) {
        if (b < 0) {
            return "" + Integer.toString(b + 256, 16) + " ";
        }
        if (b <= 15) {
            return "0" + Integer.toString(b, 16) + " ";
        }
        return "" + Integer.toString(b, 16) + " ";
    }

    public static String ConvertHexByteArrayToString(byte[] bArr) {
        String str = "";
        for (int i = 0; i < bArr.length; i++) {
            byte b = bArr[i];
            if (b < 0) {
                str = str + Integer.toString(bArr[i] + 256, 16) + " ";
            } else if (b <= 15) {
                str = str + "0" + Integer.toString(bArr[i], 16) + " ";
            } else {
                str = str + Integer.toString(bArr[i], 16) + " ";
            }
        }
        return str;
    }

    public static String FormatStringAddressStart(String str, String str2) {
        String strStringForceDigit = StringForceDigit(str, 4);
        if (strStringForceDigit.length() > 4) {
            strStringForceDigit = str2.replace(" ", "");
        }
        int iConvertStringToInt = ConvertStringToInt(strStringForceDigit);
        int iConvertStringToInt2 = ConvertStringToInt(StringForceDigit(str2, 4));
        if (iConvertStringToInt > iConvertStringToInt2) {
            iConvertStringToInt = iConvertStringToInt2;
        }
        return ConvertIntToHexFormatString(iConvertStringToInt).toUpperCase();
    }

    public static String FormatValueByteWrite(String str) {
        return castHexKeyboard(StringForceDigit(str, 2)).toUpperCase();
    }

    public static String ConvertIntToHexFormatString(int i) {
        return ConvertHexByteArrayToString(ConvertIntTo2bytesHexaFormat(i)).replaceAll(" ", "");
    }

    public static String FormatStringNbBlock(String str, String str2, String str3) {
        String strStringForceDigit = StringForceDigit(str, 4);
        if (strStringForceDigit.length() > 4) {
            strStringForceDigit = str3.replace(" ", "");
        }
        int iConvertStringToInt = ConvertStringToInt(strStringForceDigit);
        int iConvertStringToInt2 = ConvertStringToInt(str2);
        int iConvertStringToInt3 = ConvertStringToInt(StringForceDigit(str3, 4));
        if (iConvertStringToInt2 + iConvertStringToInt > iConvertStringToInt3) {
            iConvertStringToInt = (iConvertStringToInt3 - iConvertStringToInt2) + 1;
        }
        return StringForceDigit(ConvertIntToHexFormatString(iConvertStringToInt), 4);
    }

    public static String FormatStringNbBlockInteger(String str, String str2, String str3) {
        String strStringForceDigit = StringForceDigit(str, 4);
        if (strStringForceDigit.length() > 4) {
            strStringForceDigit = str3.replace(" ", "");
        }
        int i = Integer.parseInt(strStringForceDigit);
        int iConvertStringToInt = ConvertStringToInt(str2);
        int iConvertStringToInt2 = ConvertStringToInt(StringForceDigit(str3, 4));
        if (iConvertStringToInt + i > iConvertStringToInt2 + 1) {
            i = (iConvertStringToInt2 - iConvertStringToInt) + 1;
        }
        return StringForceDigit(Integer.toString(i, 10), 4);
    }

    public static byte[] ConvertStringToHexBytes(String str) {
        char[] charArray = str.toUpperCase().replaceAll(" ", "").toCharArray();
        char[] cArr = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        byte[] bArr = {0, 0};
        int i = 0;
        for (int i2 = 0; i2 <= 1; i2++) {
            int i3 = 0;
            while (i3 <= 15) {
                if (charArray[i2] == cArr[i3]) {
                    if (i2 == 1) {
                        i += i3;
                        i3 = 15;
                    } else if (i2 == 0) {
                        i3 *= 16;
                        i += i3;
                        i3 = 15;
                    }
                }
                i3++;
            }
        }
        bArr[0] = (byte) i;
        int i4 = 0;
        for (int i5 = 2; i5 <= 3; i5++) {
            int i6 = 0;
            while (i6 <= 15) {
                if (charArray[i5] == cArr[i6]) {
                    if (i5 == 3) {
                        i4 += i6;
                        i6 = 15;
                    } else if (i5 == 2) {
                        i6 *= 16;
                        i4 += i6;
                        i6 = 15;
                    }
                }
                i6++;
            }
        }
        bArr[1] = (byte) i4;
        return bArr;
    }

    public static byte[] ConvertStringToHexBytesArray(String str) {
        String strReplaceAll = str.toUpperCase().replaceAll(" ", "");
        char[] charArray = strReplaceAll.toCharArray();
        char[] cArr = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        byte[] bArr = new byte[strReplaceAll.length() / 2];
        int length = strReplaceAll.length();
        int i = 0;
        for (int i2 = 0; i2 < length; i2++) {
            int i3 = 0;
            while (i3 <= 15) {
                if (charArray[i2] == cArr[i3]) {
                    int i4 = i2 % 2;
                    if (i4 == 1) {
                        i += i3;
                        i3 = 15;
                    } else if (i4 == 0) {
                        i3 *= 16;
                        i += i3;
                        i3 = 15;
                    }
                }
                i3++;
            }
            if (i2 % 2 == 1) {
                bArr[i2 / 2] = (byte) i;
                i = 0;
            }
        }
        return bArr;
    }

    public static byte ConvertStringToHexByte(String str) {
        char[] charArray = str.toUpperCase().toCharArray();
        char[] cArr = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        int i = 0;
        for (int i2 = 0; i2 <= 1; i2++) {
            int i3 = 0;
            while (i3 <= 15) {
                if (charArray[i2] == cArr[i3]) {
                    if (i2 == 1) {
                        i += i3;
                        i3 = 15;
                    } else if (i2 == 0) {
                        i3 *= 16;
                        i += i3;
                        i3 = 15;
                    }
                }
                i3++;
            }
        }
        return (byte) i;
    }

    public static byte[] ConvertIntTo2bytesHexaFormat(int i) {
        int i2 = i / 256;
        return new byte[]{(byte) i2, (byte) (i - (i2 * 256))};
    }

    public static int Convert2bytesHexaFormatToInt(byte[] bArr) {
        int i = bArr[1];
        if (i <= -1) {
            i += 256;
        }
        int i2 = bArr[0];
        return i + (i2 <= -1 ? (i2 * 256) + 256 : i2 * 256);
    }

    public static int ConvertStringToInt(String str) {
        if (str.length() > 2) {
            return Integer.parseInt(str.substring(2, 4), 16) + (Integer.parseInt(str.substring(0, 2), 16) * 256);
        }
        return Integer.parseInt(str.substring(0, 2), 16);
    }

    public static String[] buildArrayBlocks(byte[] bArr, int i) {
        String[] strArr = new String[i];
        int i2 = bArr[1];
        if (i2 < 0) {
            i2 += 256;
        }
        int i3 = 0;
        int i4 = bArr[0];
        if (i4 < 0) {
            i4 += 256;
        }
        int i5 = i2 + (i4 * 256);
        while (i3 < i) {
            if (i3 == 14) {
                i3 = 14;
            }
            strArr[i3] = "Block  " + ConvertIntToHexFormatString(i3 + i5).toUpperCase();
            i3++;
        }
        return strArr;
    }

    public static String[] buildArrayValueBlocks(byte[] bArr, int i) {
        String[] strArr = new String[i];
        int i2 = 1;
        for (int i3 = 0; i3 < i; i3++) {
            strArr[i3] = "";
            strArr[i3] = strArr[i3] + ConvertHexByteToString(bArr[i2]).toUpperCase();
            strArr[i3] = strArr[i3] + " ";
            strArr[i3] = strArr[i3] + ConvertHexByteToString(bArr[i2 + 1]).toUpperCase();
            strArr[i3] = strArr[i3] + " ";
            strArr[i3] = strArr[i3] + ConvertHexByteToString(bArr[i2 + 2]).toUpperCase();
            strArr[i3] = strArr[i3] + " ";
            strArr[i3] = strArr[i3] + ConvertHexByteToString(bArr[i2 + 3]).toUpperCase();
            i2 += 4;
        }
        return strArr;
    }

    public static String bytesToHex(byte[] bArr) {
        char[] cArr = new char[bArr.length * 2];
        for (int i = 0; i < bArr.length; i++) {
            byte b = bArr[i];
            int i2 = i * 2;
            char[] cArr2 = HEX_ARRAY;
            cArr[i2] = cArr2[(b & 255) >>> 4];
            cArr[i2 + 1] = cArr2[b & 15];
        }
        return new String(cArr);
    }
}
