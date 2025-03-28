/**
 * 中文到unicode编码的转换
 */
public class UnicodeTest {

    public static void main(String[] args) {
        String cn = "[变更] 抵押物[1]";
        System.out.println(cnToUnicode(cn));
        // 字符串 : \u5f00\u59cb\u4efb\u52a1 ，由于 \ 在java里是转义字符，要写出下面这种形式
       String unicode = "\\u90af\\u90f8\\u94a2\\u94c1\\u96c6\\u56e2\\u6709\\u9650\\u8d23\\u4efb\\u516c\\u53f8";
        System.out.println(unicodeToCn(unicode));
    }

    private static String unicodeToCn(String unicode) {
        /** 以 \ u 分割，因为java注释也能识别unicode，因此中间加了一个空格*/
        String[] strs = unicode.split("\\\\u");
        String returnStr = "";
        // 由于unicode字符串以 \ u 开头，因此分割出的第一个字符是""。
        for (int i = 1; i < strs.length; i++) {
            returnStr += (char) Integer.valueOf(strs[i], 16).intValue();
        }
        return returnStr;
    }

    private static String cnToUnicode(String cn) {
        char[] chars = cn.toCharArray();
        String returnStr = "";
        for (int i = 0; i < chars.length; i++) {
            returnStr += "\\u" + Integer.toString(chars[i], 16);
        }
        return returnStr;
    }





}