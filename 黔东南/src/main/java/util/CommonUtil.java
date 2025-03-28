package util;

import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;

import java.util.Map;

public class CommonUtil {
    public static Map getRSAdecodeData(String replaceAll) {
        return null;
    }

    public static void createQRImg(String uuid, String qrUrl, String tempPath) {
    }

    public static String transHttpChar(String callbackUrl) {
        return null;
    }

    public static JSONObject postJson(String str, JSONObject jsonObject) {
        return null;
    }

    public static void copyDocumentWithJnxxNo(String selSql, String ajCode) {
    }

    public static boolean createJnxx(String aj_code, String jnxx_no, String jnxx_title) {
        return false;
    }

    public static boolean copyDocumentWithJnxxNoCleanByFileDesc(DBExecuteTranMgr dbTranMgr, docClient client, String aj_code, String jnxx_no, String aj_code1, String jnxx_no1, String tempPath, boolean b, String relateBusinessCode) {
        return false;
    }
}
