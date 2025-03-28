//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package storeMgr.businessdocinfo;

import database.DBExecuteMgr;

import java.text.SimpleDateFormat;
import java.util.Date;

public class InterfaceUtil {
    public InterfaceUtil() {
    }

    public static String getOrgCode(String branch_code) {
        String sql = "SELECT BRANCH_CODE FROM BASIC_BRANCH_INFO WHERE BASIC_BRANCH_INFO.CODE='" + branch_code + "'";
        return DBExecuteMgr.getFirstSQLFieldValue(sql);
    }

    public static String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String time = dateFormat.format(new Date());
        return time;
    }
}
