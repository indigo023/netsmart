package storeMgr;

import org.apache.commons.lang.StringUtils;
import systemconfig.systemConfigMgr;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CheckPasswordUtil {
    public static String[] KEYBOARD_SLOPE_ARR = new String[] {
            "!qaz", "1qaz", "@wsx", "2wsx", "#edc", "3edc", "$rfv", "4rfv", "%tgb", "5tgb",
            "^yhn", "6yhn", "&ujm", "7ujm", "*ik,", "8ik,", "(ol.", "9ol.", ")p;/", "0p;/",
            "+[;.", "=[;.", "_pl,", "-pl,", ")okm", "0okm", "(ijn", "9ijn", "*uhb", "8uhb",
            "&ygv", "7ygv", "^tfc", "6tfc", "%rdx", "5rdx", "$esz", "4esz" };

    public static String[] KEYBOARD_HORIZONTAL_ARR = new String[] { "01234567890-=", "!@#$%^&*()_+", "qwertyuiop[]", "QWERTYUIOP{}", "asdfghjkl;'", "ASDFGHJKL:", "zxcvbnm,./", "ZXCVBNM<>?" };

    public static String DEFAULT_SPECIAL_CHAR = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";

    public static String SPECIAL_CHAR = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";

    String message = "";

    public void setMessage(String msg) {
        this.message = msg;
    }

    public String getMessage() {
        return this.message;
    }

    public static boolean checkContainCase(String password) {
        char[] chPass = password.toCharArray();
        boolean flag = false;
        int char_count = 0;
        for (int i = 0; i < chPass.length; i++) {
            if (Character.isLetter(chPass[i]))
                char_count++;
        }
        if (char_count >= 1)
            flag = true;
        return flag;
    }

    public static boolean checkContainDigit(String password) {
        char[] chPass = password.toCharArray();
        boolean flag = false;
        int num_count = 0;
        for (int i = 0; i < chPass.length; i++) {
            if (Character.isDigit(chPass[i]))
                num_count++;
        }
        if (num_count >= 1)
            flag = true;
        return flag;
    }

    public static boolean checkContainLowerCase(String password) {
        char[] chPass = password.toCharArray();
        boolean flag = false;
        int char_count = 0;
        for (int i = 0; i < chPass.length; i++) {
            if (Character.isLowerCase(chPass[i]))
                char_count++;
        }
        if (char_count >= 1)
            flag = true;
        return flag;
    }

    public static boolean checkContainSpecialChar(String password) {
        char[] chPass = password.toCharArray();
        boolean flag = false;
        int special_count = 0;
        for (int i = 0; i < chPass.length; i++) {
            if (SPECIAL_CHAR.indexOf(chPass[i]) != -1)
                special_count++;
        }
        if (special_count >= 1)
            flag = true;
        return flag;
    }

    public static boolean checkContainUpperCase(String password) {
        char[] chPass = password.toCharArray();
        boolean flag = false;
        int char_count = 0;
        for (int i = 0; i < chPass.length; i++) {
            if (Character.isUpperCase(chPass[i]))
                char_count++;
        }
        if (char_count >= 1)
            flag = true;
        return flag;
    }

    public static boolean checkKeyboardSlantSite(String password, int repetitions, boolean isLower) {
        String t_password = new String(password);
        t_password = t_password.toLowerCase();
        int n = t_password.length();
        boolean flag = false;
        int arrLen = KEYBOARD_SLOPE_ARR.length;
        int limit_num = repetitions;
        for (int i = 0; i + limit_num <= n; i++) {
            String str = t_password.substring(i, i + limit_num);
            String distinguishStr = password.substring(i, i + limit_num);
            for (int j = 0; j < arrLen; j++) {
                String configStr = KEYBOARD_SLOPE_ARR[j];
                String revOrderStr = (new StringBuffer(KEYBOARD_SLOPE_ARR[j])).reverse().toString();
                if (isLower) {
                    String UpperStr = KEYBOARD_SLOPE_ARR[j].toUpperCase();
                    if (configStr.indexOf(distinguishStr) != -1 || UpperStr.indexOf(distinguishStr) != -1) {
                        flag = true;
                        return flag;
                    }
                    String revUpperStr = (new StringBuffer(UpperStr)).reverse().toString();
                    if (revOrderStr.indexOf(distinguishStr) != -1 || revUpperStr.indexOf(distinguishStr) != -1) {
                        flag = true;
                        return flag;
                    }
                } else {
                    if (configStr.indexOf(str) != -1) {
                        flag = true;
                        return flag;
                    }
                    if (revOrderStr.indexOf(str) != -1) {
                        flag = true;
                        return flag;
                    }
                }
            }
        }
        return flag;
    }

    public static boolean checkLateralKeyboardSite(String password, int repetitions, boolean isLower) {
        String t_password = new String(password);
        t_password = t_password.toLowerCase();
        int n = t_password.length();
        boolean flag = false;
        int arrLen = KEYBOARD_HORIZONTAL_ARR.length;
        int limit_num = repetitions;
        for (int i = 0; i + limit_num <= n; i++) {
            String str = t_password.substring(i, i + limit_num);
            String distinguishStr = password.substring(i, i + limit_num);
            for (int j = 0; j < arrLen; j++) {
                String configStr = KEYBOARD_HORIZONTAL_ARR[j];
                String revOrderStr = (new StringBuffer(KEYBOARD_HORIZONTAL_ARR[j])).reverse().toString();
                if (isLower) {
                    String UpperStr = KEYBOARD_HORIZONTAL_ARR[j].toUpperCase();
                    if (configStr.indexOf(distinguishStr) != -1 || UpperStr.indexOf(distinguishStr) != -1) {
                        flag = true;
                        return flag;
                    }
                    String revUpperStr = (new StringBuffer(UpperStr)).reverse().toString();
                    if (revOrderStr.indexOf(distinguishStr) != -1 || revUpperStr.indexOf(distinguishStr) != -1) {
                        flag = true;
                        return flag;
                    }
                } else {
                    if (configStr.indexOf(str) != -1) {
                        flag = true;
                        return flag;
                    }
                    if (revOrderStr.indexOf(str) != -1) {
                        flag = true;
                        return flag;
                    }
                }
            }
        }
        return flag;
    }

    public static boolean checkPasswordLength(String password, String minNum, String maxNum) {
        boolean flag = false;
        if (StringUtils.isBlank(maxNum)) {
            minNum = StringUtils.isBlank(minNum) ? "0" : minNum;
            if (password.length() >= Integer.parseInt(minNum))
                flag = true;
        } else {
            minNum = StringUtils.isBlank(minNum) ? "0" : minNum;
            if (password.length() >= Integer.parseInt(minNum) && password.length() <= Integer.parseInt(maxNum))
                flag = true;
        }
        return flag;
    }

    public static boolean checkSequentialChars(String password, int repetitions, boolean isLower) {
        String t_password = new String(password);
        boolean flag = false;
        int limit_num = repetitions;
        int normal_count = 0;
        int reversed_count = 0;
        if (!isLower)
            t_password = t_password.toLowerCase();
        int n = t_password.length();
        char[] pwdCharArr = t_password.toCharArray();
        for (int i = 0; i + limit_num <= n; i++) {
            normal_count = 0;
            reversed_count = 0;
            for (int j = 0; j < limit_num - 1; j++) {
                if (pwdCharArr[i + j + 1] - pwdCharArr[i + j] == 1) {
                    normal_count++;
                    if (normal_count == limit_num - 1)
                        return true;
                }
                if (pwdCharArr[i + j] - pwdCharArr[i + j + 1] == 1) {
                    reversed_count++;
                    if (reversed_count == limit_num - 1)
                        return true;
                }
            }
        }
        return flag;
    }

    public static boolean checkSequentialSameChars(String password, int repetitions) {
        String t_password = new String(password);
        int n = t_password.length();
        char[] pwdCharArr = t_password.toCharArray();
        boolean flag = false;
        int limit_num = repetitions;
        int count = 0;
        for (int i = 0; i + limit_num <= n; i++) {
            count = 0;
            for (int j = 0; j < limit_num - 1; j++) {
                if (pwdCharArr[i + j] == pwdCharArr[i + j + 1]) {
                    count++;
                    if (count == limit_num - 1)
                        return true;
                }
            }
        }
        return flag;
    }

    public static boolean checkRegEx(String password) {
        String regEx = "[`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]";
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(password);
        return m.find();
    }

    public static boolean checkNum(String password) {
        String regex2 = ".*[0-9].*";
        return password.matches(regex2);
    }

    public static boolean checkSn(String password) {
        String regex1 = ".*[a-zA-z].*";
        return password.matches(regex1);
    }

    public boolean checkPwd(String password) {
        boolean bool = false;
        String message = "";
        String configString = systemConfigMgr.getConfigString("complexpassword");
        if (checkPasswordLength(password, configString, "")) {
            if (checkRegEx(password)) {
                if (checkNum(password)) {
                    if (checkSn(password)) {
                        if (!"HBYTGJJ@110hbytgjj".equals(password)) {
                            bool = true;
                        } else {
                            message = "当前密码为原密码，请修改密码！";
                        }
                    } else {
                        message = "密码必须含有字母";
                    }
                } else {
                    message = "密码必须含有数字";
                }
            } else {
                message = "密码必须含有特殊字符";
            }
        } else {
            message = "密码长度必须大于" + configString + "位";
        }
        setMessage(message);
        return bool;
    }
}
