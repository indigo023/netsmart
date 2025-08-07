package storeMgr;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.commons.lang.StringUtils;

import java.util.Map;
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

    public static boolean checkComplexPassword(String password, Map<String, String> passwordMap) {
        String code = "0";
        String message = "";
        if (checkPasswordLength(password, "8", "16")) {
            if (checkPassword(password)) {
                if (isSpecialChar(password)) {
                    if (HasDigit(password)) {
                        code = "1";
                    } else {
                        message = "密码必须包含数字！";
                    }
                } else {
                    message = "密码必须包含特殊字符！";
                }
            } else {
                message = "密码必须包含大小写字母！";
            }
        } else {
            message = "密码长度必须大于8至16位";
        }
        passwordMap.put("code", code);
        passwordMap.put("message", message);
        if ("1".equals(code))
            return true;
        return false;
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

    public static boolean HasDigit(String content) {
        boolean flag = false;
        Pattern p = Pattern.compile(".*\\d+.*");
        Matcher m = p.matcher(content);
        if (m.matches())
            flag = true;
        return flag;
    }

    public static boolean isSpecialChar(String str) {
        String regEx = "[ _`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]|\n|\r|\t";
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(str);
        return m.find();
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

    public static boolean checkPassword(String password) {
        boolean retFlag = false;
        boolean matches = password.matches(".*[a-z]+.*");
        boolean matches2 = password.matches(".*[A-Z]+.*");
        if (matches && matches2)
            retFlag = true;
        return retFlag;
    }

    public static boolean checkThreeDig(String password) {
        boolean retFlag = false;
        boolean matches = password.matches("(.*?)([0-9]{3,})(.*?)");
        if (matches)
            retFlag = true;
        return retFlag;
    }

    public static boolean checkSameDigPassword(String password) {
        if (checkThreeDig(password)) {
            char[] chars = password.toCharArray();
            for (int i = 0; i < chars.length - 2; i++) {
                if (Character.isDigit(chars[i]) && Character.isDigit(chars[i + 1]) && Character.isDigit(chars[i + 2])) {
                    int n1 = chars[i];
                    int n2 = chars[i + 1];
                    int n3 = chars[i + 2];
                    if (n1 == n2 && n1 == n3)
                        return false;
                    if ((n1 + 1 == n2 && n1 + 2 == n3) || (n1 - 1 == n2 && n1 - 2 == n3))
                        return false;
                }
            }
        }
        return true;
    }

    public static void main(String[] args) {
        String password = "abc";
        System.out.println(checkSequentialChars(password, 3, false));
        System.out.println(checkSequentialChars(password, 3, true));
    }

    public static boolean chekcPasswordTime(String username, String password, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        String lastUpdateTime = dbTran.getFirstSQLFieldValue("select name from users where name ='" + username + "' and last_update_time is not null and (sysdate-last_update_time) < 90 ");
        if (BasicStringUtil.isNotNullString(lastUpdateTime)) {
            retFlag = true;
        } else {
            System.out.println("从未改过密码或密码超过90天未修改，需要先改密码！");
            retFlag = false;
        }
        return retFlag;
    }

    public static boolean markLockData(String username, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        if (dbTran.isExistsData("select name from users where name ='" + username + "'")) {
            String updateLockTimeSql = "update users set last_retry_time=to_date('" + BasicDateUtil.getCurrentDateTimeString() + "','yyyy-mm-dd hh24:mi:ss') where name ='" + username + "'";
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateLockTimeSql)) {
                if (dbTran.isExistsData("select retry_time from users where name ='" + username + "' and retry_time >=5 and  is_lock =0"))
                    if (!dbTran.ExecuteUpdateOnlyoneSQL("update users set is_lock =1 where name ='" + username + "'"))
                        System.out.println("锁定账号时，系统操作失败了！");
            } else {
                System.out.println("代码异常，记录密码错误次数和操作时间失败了！updateLockTimeSql：" + updateLockTimeSql);
            }
        }
        return retFlag;
    }

    public static boolean unLockUser(String username, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        if (dbTran.isExistsData("select is_lock from users where name ='" + username + "' and is_lock=1 ")) {
            String lockTime = dbTran.getFirstSQLFieldValue("select last_retry_time from users where name ='" + username + "'");
            System.out.println("lockTime：" + lockTime);
            long minutes = BasicDateUtil.getMinuteInterval(BasicDateUtil.getCurrentDateTimeString(), lockTime);
            System.out.println("minutes:" + minutes);
            if (minutes >= 10L) {
                System.out.println("开始解锁账号:" + username);
                if (!dbTran.ExecuteUpdateOnlyoneSQL("update users set is_lock =0,retry_time=0,last_retry_time=null where name ='" + username + "'")) {
                    System.out.println("解锁账号时，系统操作失败了！");
                } else {
                    System.out.println("解锁账号成功！");
                }
                retFlag = true;
            }
        }
        return retFlag;
    }
}
