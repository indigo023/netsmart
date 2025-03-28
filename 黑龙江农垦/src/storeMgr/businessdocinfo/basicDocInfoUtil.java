//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package storeMgr.businessdocinfo;

import basic.BasicHmacMd5;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import weblogic.entitlement.util.Logger;

import java.util.Map;

public class basicDocInfoUtil {
    static final Logger logger = Logger.getLogger("storeMgr.businessdocinfo.basicDocInfoUtil");

    public basicDocInfoUtil() {
    }

    public static Map getAjxxByCode(String instanceCode, String ajType, String syscode, String ywlxcode, String accnum, String sfzh) {
        String strSql = "";
        (new StringBuilder(String.valueOf(syscode))).append(ywlxcode).toString();
        if (BasicStringUtil.isNullString(accnum)) {
            System.out.println("strSql查询判定--：0");
            if (ajType != "092" && !ajType.equals("092")) {
                if (batchYewu(syscode, ywlxcode, accnum)) {
                    System.out.println("strSql查询判定--：1");
                    strSql = "SELECT AJ_CODE,AJ_NAME,FIELD02 FROM LOAN_MAIN_AJXX WHERE FIELD01='" + instanceCode + "' AND AJ_TYPE='" + ajType + "' AND FIELD03='" + instanceCode + "'";
                } else {
                    System.out.println("strSql查询判定--：2");
                    strSql = "SELECT AJ_CODE,AJ_NAME,FIELD02 FROM LOAN_MAIN_AJXX WHERE FIELD01='" + instanceCode + "' AND AJ_TYPE='" + ajType + "'";
                }
            } else if (sfzh != null && !sfzh.equals("") && !sfzh.equals("null")) {
                System.out.println("strSql判定--：092---单笔");
                strSql = "SELECT AJ_CODE,AJ_NAME,FIELD02 FROM LOAN_MAIN_AJXX WHERE FIELD01='" + instanceCode + "' AND AJ_TYPE='" + ajType + "' AND FIELD10='" + sfzh + "'";
            } else {
                System.out.println("strSql判定--：092---批量");
                strSql = "SELECT AJ_CODE,AJ_NAME,FIELD02 FROM LOAN_MAIN_AJXX WHERE FIELD01='" + instanceCode + "' AND AJ_TYPE='" + ajType + "' AND FIELD03='" + instanceCode + "' AND (FIELD10 IS NULL OR FIELD10 = '')";
            }
        } else {
            System.out.println("strSql判定--：3");
            strSql = "SELECT AJ_CODE,AJ_NAME,FIELD02 FROM LOAN_MAIN_AJXX WHERE FIELD01='" + instanceCode + "' AND AJ_TYPE='" + ajType + "' AND FIELD03='" + accnum + "'";
        }

        System.out.println("strSql 最终结果为----：" + strSql);
        return DBExecuteMgr.getSelectSQLFieldMap(strSql);
    }

    public static Map getZqdaAjxxByCode(String field01, String ajType, String accNum) {
        String selSql = "SELECT AJ_CODE,AJ_NAME,FIELD02 FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + field01 + "' ";
        if (BasicStringUtil.isNotNullString(accNum)) {
            selSql = selSql + " AND FIELD03='" + accNum + "'";
        } else {
            selSql = selSql + " AND FIELD03='" + field01 + "'";
        }

        return DBExecuteMgr.getSelectSQLFieldMap(selSql);
    }

    public static String getDocIdByCode(String paramString) {
        return DBExecuteMgr.getFirstSQLFieldValue("SELECT ID FROM BASIC_DOC_INFO WHERE CODE='" + paramString + "'");
    }

    public static Map getDocInfoMapByCode(String paramString) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT ID,PARENT_ID,OWNSTRING,CODE,NAME || '(' || DOC_CLASS  || ')' NAME,LEVELS,HAS_CHILD,ITEM_ORDER,INDEX_COUNT,DOC_HREF,BOX_HREF,DOC_TYPE,DOC_TIME,DOC_IMAGE,DOC_CLASS,DOC_SAVE,DOC_FLAG FROM BASIC_DOC_INFO WHERE CODE='" + paramString + "'");
    }

    public static boolean existUser(String paramString) {
        String strSql = "SELECT NAME FROM USERS WHERE NAME='" + paramString + "'";
        return DBExecuteMgr.isExistsData(strSql);
    }

    public static boolean addUser(Map userMap, Map basicBranchMap) {
        boolean bRet = false;
        String insertSql1 = "INSERT INTO USERS(ID,NAME,USERNAME,YW_BRANCH_CODE,PASSWORD,BRANCH_CODE,IS_LOCK) VALUES({:ID},'{:NAME}','{:USERNAME}','{:YW_BRANCH_CODE}','{:PASSWORD}','{:BRANCH_CODE}',1)";
        String insertSql2 = "INSERT INTO USERS_BRANCHS(USER_ID,BRANCH_ID,USER_RIGHT,RIGHT_CODE) VALUES({:ID},{:BRANCH_ID},1,0)";
        String insertSql3 = "INSERT INTO GROUPS_USERS(GROUP_ID,USER_ID) VALUES(1244,{:ID})";
        String userId = getUserIdSequence();
        String passWd = null;

        try {
            passWd = BasicHmacMd5.HMAC_MD5(String.valueOf(userId), "888888");
        } catch (Exception var9) {
            logger.error(var9.getMessage());
        }

        userMap.put("ID", userId);
        userMap.put("PASSWORD", passWd);
        if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql1, userMap, basicBranchMap)) && DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql2, userMap, basicBranchMap)) && DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql3, userMap))) {
            bRet = true;
        }

        return bRet;
    }

    public static String getUserIdSequence() {
        String selSql = "SELECT (S_USERS.NEXTVAL) AS NEXT_NUM FROM DUAL";
        return DBExecuteMgr.getFirstSQLFieldValue(selSql);
    }

    public static Map getCwdaAjxxInfoMap(String paramString1, String paramString2) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='077' and AJ_DATE='" + paramString1 + "' and FIELD01='" + paramString2 + "'");
    }

    public static Map getGddaAjxxInfoMap(String ywlsh, String aj_branch, String aj_type) {
        String str = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + aj_type + "' and FIELD01='" + ywlsh + "' and AJ_BRANCH IN (SELECT CODE FROM BASIC_BRANCH_INFO WHERE BRANCH_CODE =(SELECT BRANCH_CODE FROM BASIC_BRANCH_INFO WHERE CODE='" + aj_branch + "') )";
        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getGddaAjxxInfoMap(String ywlsh, String aj_type) {
        String str = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + aj_type + "' and FIELD01='" + ywlsh + "'";
        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static String getGddaexitts(String jkhth) {
        String str = "SELECT aj_scanman FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='013' and FIELD01='" + jkhth + "'";
        return DBExecuteMgr.getFirstSQLFieldValue(str);
    }

    public static boolean checkstateGdda(String jkhth) {
        String str = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='013' and FIELD01='" + jkhth + "' and FLAG='0' ";
        return DBExecuteMgr.isExistsData(str);
    }

    public static Map getGddabgAjxxInfoMap(String jkhth, String aj_branch, String rq) {
        String str = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='090' and FIELD01='" + jkhth + "' and FIELD07='" + rq + "' ";
        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getGddabglisgAjxxInfoMap(String jkhth, String aj_branch) {
        String str = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='090' and FIELD01='" + jkhth + "' ";
        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getGddaAjxxInfoMap(String paramString) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='077' and FIELD01='" + paramString + "'");
    }

    public static Map getGjdaAjxxInfoMap(String paramString1, String paramString2, String ywy) {
        String str = "SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='075' and AJ_DATE='" + paramString1 + "' and FIELD01='" + paramString2 + "'";
        if (BasicStringUtil.isNotNullString(ywy)) {
            str = str + " and AJ_SCANMAN='" + ywy + "'";
        }

        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getdwAjxxInfoMap(String paramString1, String paramString2, String ywy) {
        String str = "SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='084' and AJ_DATE='" + paramString1 + "' and FIELD01='" + paramString2 + "'";
        if (BasicStringUtil.isNotNullString(ywy)) {
            str = str + " and AJ_SCANMAN='" + ywy + "'";
        }

        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getHbjdaAjxxInfoMap(String paramString1, String paramString2, String czy) {
        String str = "SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='012' and AJ_DATE='" + paramString1 + "' and FIELD01='" + paramString2 + "'";
        if (BasicStringUtil.isNotNullString(czy)) {
            str = str + " and AJ_SCANMAN='" + czy + "'";
        }

        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getZqdaAjxxInfoMap(String paramString) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='014' and FIELD02='" + paramString + "'");
    }

    public static Map getZqdaAjxxInfoMapofmyself(String paramString, String ywy) {
        String str = "SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='012' and FIELD03='" + paramString + "'";
        if (BasicStringUtil.isNotNullString(ywy)) {
            str = str + " and AJ_SCANMAN='" + ywy + "'";
        }

        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getWttqAjxxInfoMap(String paramString, String sfzh) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='076' and FIELD01='" + paramString + "' AND FIELD03='" + sfzh + "'");
    }

    public static Map getYdtqAjxxInfoMap(String paramString, String sfzh) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='083' and FIELD01='" + paramString + "' AND FIELD03='" + sfzh + "'");
    }

    public static Map getwdbgAjxxInfoMap(String paramString) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='084' and FIELD01='" + paramString + "'");
    }

    public static Map getgrxxbgAjxxInfoMap(String paramString, String bgrq, String grzh, String ywy) {
        String str = "SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='085' and FIELD01='" + paramString + "' and FIELD05='" + bgrq + "' and FIELD03='" + grzh + "'";
        if (BasicStringUtil.isNotNullString(ywy)) {
            str = str + " and AJ_SCANMAN='" + ywy + "'";
        }

        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getldglAjxxInfoMap(String ldbh, String xmbm) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='086' and FIELD01='" + ldbh + "' and FIELD02='" + xmbm + "'");
    }

    public static Map getldglbgAjxxInfoMap(String ldbh, String xmbm) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='092' and FIELD01='" + ldbh + "' and FIELD02='" + xmbm + "' and FIELD06='" + InterfaceUtil.getCurrentDate() + "'");
    }

    public static Map getxmglAjxxInfoMap(String xmbh) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='074' and FIELD01='" + xmbh + "'");
    }

    public static Map getxmglbgAjxxInfoMap(String xmbh) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='091' and FIELD01='" + xmbh + "' and FIELD05='" + InterfaceUtil.getCurrentDate() + "'");
    }

    public static Map getsfdwglbgAjxxInfoMap(String xmbh) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='093' and FIELD01='" + xmbh + "' and  FIELD04='" + InterfaceUtil.getCurrentDate() + "'");
    }

    public static Map gettxqzAjxxInfoMap(String hth) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='077' and FIELD18='" + hth + "'");
    }

    public static Map getsfdwglAjxxInfoMap(String xmbh) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='089' and FIELD01='" + xmbh + "'");
    }

    public static Map getDwzczyAjxxInfoMap(String paramString1) {
        String str = "SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='088' and FIELD03='" + paramString1 + "'";
        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static Map getCjtqAjxxInfoMap(String paramString) {
        return DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='087' and FIELD02='" + paramString + "'");
    }

    public static boolean ifUpdateRight(String user_id) {
        String sql = "select * from groups_users t where t.user_id=" + user_id + " and t.group_id in(select r.group_id from resources g,resources_groups r where g.id=r.resource_id and g.name='高级档案管理员修改图像')";
        return DBExecuteMgr.isExistsData(sql);
    }

    public static String getUserID(String userName) {
        String sql = "select id from users where name='" + userName + "'";
        String user = DBExecuteMgr.getFirstSQLFieldValue(sql);
        return user == null ? null : user;
    }

    public static boolean batchYewu(String syscode, String ywlxcode, String accnum) {
        boolean bRet = false;
        String ywcode = syscode + ywlxcode;
        if ("zqda050001a".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050001b".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda0500023".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050024".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050019".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050002".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050025".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050004".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050005".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050015".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050101".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050102".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050104".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050103".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050109".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050106".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050111".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050199".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda150012".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050500".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjdagjda010002".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010015".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010012".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010016".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010027".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010028".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050001c".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050001d".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050020".equals(ywcode) && BasicStringUtil.isNullString(accnum)) {
            bRet = true;
        }

        return bRet;
    }
}
