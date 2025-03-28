package netsmart.abbyy.service.util;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ToNumber {
    public static String ChineseConvertToNumber(String chineseAmount) {
        if (chineseAmount == null || chineseAmount.length() <= 0 || chineseAmount == "")
            return null;
        chineseAmount = chineseAmount.replace("元", "").replace("整", "");
        char[] wordCharArray = chineseAmount.toCharArray();
        BigDecimal numberAmount = BigDecimal.ZERO;
        boolean fen = false;
        boolean jiao = false;
        boolean shi = false;
        boolean bai = false;
        boolean qian = false;
        boolean wan = false;
        boolean yi = false;
        for (int i = wordCharArray.length - 1; i >= 0; i--) {
            BigDecimal currentPlaceAmount = BigDecimal.ZERO;
            if (wordCharArray[i] == '分') {
                fen = true;
            } else if (wordCharArray[i] == '角') {
                jiao = true;
            } else if (wordCharArray[i] != '元') {
                if (wordCharArray[i] == '拾') {
                    shi = true;
                } else if (wordCharArray[i] == '佰') {
                    bai = true;
                } else if (wordCharArray[i] == '仟') {
                    qian = true;
                } else if (wordCharArray[i] == '万') {
                    wan = true;
                } else if (wordCharArray[i] == '亿') {
                    yi = true;
                } else {
                    double t = 0.0D;
                    if (fen) {
                        t = ConvertNameToSmall(wordCharArray[i]) * 0.01D;
                    } else if (jiao) {
                        t = ConvertNameToSmall(wordCharArray[i]) * 0.1D;
                    } else if (shi) {
                        t = (ConvertNameToSmall(wordCharArray[i]) * 10);
                    } else if (bai) {
                        t = (ConvertNameToSmall(wordCharArray[i]) * 100);
                    } else if (qian) {
                        t = (ConvertNameToSmall(wordCharArray[i]) * 1000);
                    } else {
                        t = ConvertNameToSmall(wordCharArray[i]);
                    }
                    currentPlaceAmount = new BigDecimal(t);
                    if (yi) {
                        currentPlaceAmount = currentPlaceAmount.multiply(new BigDecimal(100000000));
                    } else if (wan) {
                        currentPlaceAmount = currentPlaceAmount.multiply(new BigDecimal(10000));
                    }
                    numberAmount = numberAmount.add(currentPlaceAmount);
                    fen = false;
                    jiao = false;
                    shi = false;
                    bai = false;
                    qian = false;
                }
            }
        }
        return numberAmount.setScale(2, 4).toString();
    }

    private static int ConvertNameToSmall(char chinese) {
        int number = 0;
        String s = String.valueOf(chinese);
        if ("零".equals(s))
            number = 0;
        if ("壹".equals(s))
            number = 1;
        if ("贰".equals(s))
            number = 2;
        if ("叁".equals(s))
            number = 3;
        if ("肆".equals(s))
            number = 4;
        if ("伍".equals(s))
            number = 5;
        if ("陆".equals(s))
            number = 6;
        if ("柒".equals(s))
            number = 7;
        if ("捌".equals(s))
            number = 8;
        if ("玖".equals(s))
            number = 9;
        return number;
    }

    public static boolean isStartWithNumber(String str) {
        Pattern pattern = Pattern.compile("[0-9]*");
        Matcher isNum = pattern.matcher((new StringBuilder(String.valueOf(str.charAt(0)))).toString());
        if (!isNum.matches())
            return false;
        return true;
    }

    public static void main(String[] args) {
        String fieldNumber = "伍万肆仟肆佰零贰元玖角陆分";
        if (!isStartWithNumber(fieldNumber) && fieldNumber.contains("元")) {
            System.out.println("1:===" + fieldNumber);
            fieldNumber = ChineseConvertToNumber(fieldNumber);
            System.out.println(fieldNumber);
        } else {
            System.out.println("1231231");
        }
        System.out.println(fieldNumber);
    }
}
