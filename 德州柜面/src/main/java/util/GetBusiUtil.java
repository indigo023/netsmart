package util;

import basic.*;
import database.DBExecuteMgr;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import rsmemory.RSMemoryMgr;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class GetBusiUtil {
    public static String getJnxxNo(DBExecuteTranMgr dbTran, String ajType, String pdfType) {
        String selSql = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND VNAME='" + pdfType + "'";
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public static String getAjCode(DBExecuteTranMgr dbTran, String ywlsh, String ajType) {
        String selSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'";
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public static String getAjType(DBExecuteTranMgr dbTran, String ywlxdm) {
        String selSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')";
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public static boolean getAjTypeByBusiness(DBExecuteTranInterface dbTran, Map<String, String> reqMap) {
        boolean bRet = false;
        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}')";
        System.out.println("getBusiSql:" + BasicParamString.getParseString(getAjTypeSql, reqMap));
        String ajType = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getAjTypeSql, reqMap));
        System.out.println("ajType:" + ajType);
        if (BasicStringUtil.isNotNullString(ajType)) {
            reqMap.put("AJ_TYPE", ajType);
            bRet = true;
        }
        return bRet;
    }

    public static boolean getDocCodeByBusiness(RSMemoryMgr rsMgr, Map<String, String> reqMap) {
        boolean bRet = false;
        String getBusiSql = "SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID=(SELECT ID FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}')";
        String busiCode = rsMgr.dbExecTran.getFirstSQLFieldValue(BasicParamString.getParseString(getBusiSql, reqMap));
        if (BasicStringUtil.isNotNullString(busiCode)) {
            reqMap.put("DOC_CODE", busiCode);
            bRet = true;
        }
        return bRet;
    }

    public static boolean getDocCodeByDocClass(DBExecuteTranInterface dbTran, Map<String, String> reqMap) {
        boolean bRet = false;
        String getBusiSql = "SELECT DOC_CLASS FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}' ";
        String busiCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getBusiSql, reqMap));
        if (BasicStringUtil.isNotNullString(busiCode)) {
            reqMap.put("DOC_CODE", busiCode);
            bRet = true;
        }
        return bRet;
    }

    public static boolean sgetPreArchiveCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch, String ajType, String ajYear) {
        boolean bRet = false;
        String fieldOtherDesc = "";
        if (sgetPreArchiveLeftCode(rsMgr, reqMap, ajBranch, ajType, ajYear)) {
            fieldOtherDesc = (String)reqMap.get("FIELD_LEFT_DESC");
            String wkblCode = rsMgr.dbExecTran.getFirstSQLFieldValue("SELECT FIELDID FROM PREARCHIVE_FIELD_IDINFO WHERE FIELDOTHERDESC='" + fieldOtherDesc + "' ORDER BY FIELDID ASC ");
            if (BasicStringUtil.isNotNullString(wkblCode)) {
                if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL("DELETE FROM PREARCHIVE_FIELD_IDINFO WHERE FIELDOTHERDESC='" + fieldOtherDesc + "' AND FIELDID=" + wkblCode))
                    bRet = true;
            } else {
                wkblCode = getFieldNextValue(rsMgr.dbExecTran, "PREARCHIVE_WKBL", "PRE_ARCHIVE_CODE", "year", fieldOtherDesc);
                bRet = true;
            }
            wkblCode = fieldOtherDesc + "-" + BasicStringUtil.fillLeftString(wkblCode, 5, "0");
            reqMap.put("PRE_ARCHIVE_CODE", wkblCode);
        }
        return bRet;
    }

    public static boolean sgetArchiveCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch, String ajType, String ajYear) {
        boolean bRet = false;
        String fieldOtherDesc = "";
        String wkblCode = "";
        System.out.println("reqMap:" + reqMap.toString());
        if (sgetArchiveLoadOtherDesc(rsMgr, reqMap, ajBranch, ajType, ajYear))
            fieldOtherDesc = (String)reqMap.get("ARCHIVE_OTHER_DESC");
        System.out.println("fieldOtherDesc:" + fieldOtherDesc);
        if (BasicStringUtil.isNotNullString(fieldOtherDesc)) {
            wkblCode = rsMgr.dbExecTran.getFirstSQLFieldValue("SELECT FIELDID FROM ARCHIVE_FIELD_IDINFO WHERE FIELDOTHERDESC='" + fieldOtherDesc + "' ORDER BY FIELDID ASC ");
            if (BasicStringUtil.isNotNullString(wkblCode)) {
                if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL("DELETE FROM ARCHIVE_FIELD_IDINFO WHERE FIELDOTHERDESC='" + fieldOtherDesc + "' AND FIELDID=" + wkblCode))
                    bRet = true;
            } else {
                wkblCode = getFieldNextValue(rsMgr.dbExecTran, "ARCHIVE_WKBL", "ARCHIVE_CODE", "year", fieldOtherDesc);
                bRet = true;
            }
        }
        wkblCode = fieldOtherDesc + "-" + BasicStringUtil.fillLeftString(wkblCode, 5, "0");
        reqMap.put("ARCHIVE_CODE", wkblCode);
        return bRet;
    }

    public static boolean getAJNoLeftCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap, String ajBranch, String ajType, String ajYear) {
        String ajTypeDesc = "";
        if (getDocCodeByDocClass(dbTran, reqMap))
            ajTypeDesc = (String)reqMap.get("DOC_CODE");
        System.out.println("getDocCode ajTypeDesc:" + ajTypeDesc);
        if (BasicStringUtil.isNullString(ajTypeDesc))
            return false;
        String fieldLeftDesc = ajTypeDesc + "-" + ajYear + "-" + ajBranch;
        reqMap.put("FIELD_LEFT_DESC", fieldLeftDesc);
        return true;
    }

    public static boolean sgetPreArchiveLeftCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch, String ajType, String ajYear) {
        String ajTypeDesc = "";
        if (getDocCodeByBusiness(rsMgr, reqMap))
            ajTypeDesc = (String)reqMap.get("DOC_CODE");
        System.out.println("getDocCode ajTypeDesc:" + ajTypeDesc);
        if (BasicStringUtil.isNullString(ajTypeDesc))
            return false;
        String fieldLeftDesc = ajTypeDesc + "-" + ajYear + "-" + ajBranch;
        reqMap.put("FIELD_LEFT_DESC", fieldLeftDesc);
        return true;
    }

    public static boolean getHaveAjNoDocCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap, String ajBranch, String ajType, String ajYear) {
        boolean bRet = false;
        System.out.println("getHaveAjNoDocCode");
        String fieldLeftDesc = "";
        if (getAJNoLeftCode(dbTran, reqMap, ajBranch, ajType, ajYear)) {
            fieldLeftDesc = (String)reqMap.get("FIELD_LEFT_DESC");
            if (makeAjNoField(dbTran, reqMap, ajType, ajYear, ajBranch)) {
                String wkblCode = getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "year", (String)reqMap.get("FIELD_OTHER_DESC"));
                System.out.println("wkblCode:" + wkblCode);
                if (wkblCode.length() <= 5)
                    wkblCode = BasicStringUtil.fillLeftString(wkblCode, 5, "0");
                reqMap.put("AJ_NO", wkblCode);
                reqMap.put("AJ_CODE", ajYear + ajBranch + ajType + wkblCode);
                wkblCode = fieldLeftDesc + "-" + wkblCode;
                bRet = true;
            } else {
                bRet = false;
            }
        }
        return bRet;
    }

    public static boolean getWenshuDocCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap, String dataSource, String ajBranch, String ajType, String ajDate) {
        boolean bRet = false;
        String fieldLeftDesc = dataSource + "-" + ajDate;
        System.out.println("fieldLeftDesc:" + fieldLeftDesc);
        String wkblCode = getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "day", fieldLeftDesc);
        if (wkblCode.length() <= 3)
            wkblCode = BasicStringUtil.fillLeftString(wkblCode, 3, "0");
        System.out.println("wkblCode:" + wkblCode);
        wkblCode = fieldLeftDesc + "-" + wkblCode;
        System.out.println("wkblCode:" + wkblCode);
        reqMap.put("DOC_DOCCODE", wkblCode);
        bRet = true;
        return bRet;
    }

    private static boolean makeAjNoField(DBExecuteTranInterface dbTran, Map<String, String> reqMap, String strDocType, String ajYear, String ajBranch) {
        System.out.println("makeAjNoField");
        boolean bRet = false;
        String docArchive = DBExecuteMgr.getSelectSQLFieldValue("SELECT DOC_PACKAGETYPE FROM BASIC_DOC_INFO WHERE CODE='" + strDocType + "'", "DOC_PACKAGETYPE");
        System.out.println("docArchive:" + docArchive);
        if (BasicStringUtil.isNotNullString(strDocType)) {
            String loadOtherDesc = null;
            if ("1".equalsIgnoreCase(docArchive)) {
                loadOtherDesc = ajYear + "-" + ajBranch + "-" + strDocType;
            } else {
                loadOtherDesc = ajYear + "-000-" + strDocType;
            }
            reqMap.put("FIELD_OTHER_DESC", loadOtherDesc);
            if (reqMap.containsKey("FIELD_OTHER_DESC"))
                bRet = true;
        }
        return bRet;
    }

    public static boolean sgetPreWkblCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch) {
        String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "PREARCHIVE_WKBL", "WKBL_CODE", "day", ajBranch);
        wkblCode = "7" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");
        reqMap.put("WKBL_CODE", wkblCode);
        return true;
    }

    public static boolean sgetPreHandTakeWkblCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch) {
        String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "PREARCHIVE_HANDTAKE_WKBL", "ID", "day", ajBranch);
        wkblCode = "8" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");
        reqMap.put("WKBL_CODE", wkblCode);
        return true;
    }

    public static boolean sgetArchiveWkblCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch) {
        String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "ARCHIVE_WKBL", "WKBL_CODE", "day", ajBranch);
        wkblCode = "9" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");
        reqMap.put("ARCHIVE_WKBL_CODE", wkblCode);
        return true;
    }

    public static boolean sgetHandTakeWkblCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch) {
        String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "DOC_HANDTAKE_WKBL", "ID", "day", ajBranch);
        wkblCode = "1" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");
        reqMap.put("WKBL_CODE", wkblCode);
        return true;
    }

    public static boolean sgetArchiveHandTakeWkblCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch) {
        String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "ARCHIVE_HANDTAKE_WKBL", "ID", "day", ajBranch);
        wkblCode = "6" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");
        reqMap.put("WKBL_CODE", wkblCode);
        return true;
    }

    public static Map sgetRoomStack(String paramString) {
        String str = " SELECT CODE,NAME,ROOM_FLAG,STACK_BACK,STACK_ROW,STACK_COL,STACK_BOX,STACK_ORDER,BOX_COUNT,STACK_LENGTH FROM BASIC_ROOM_INFO WHERE ID=" + paramString;
        return DBExecuteMgr.getSelectSQLFieldMap(str);
    }

    public static String sgetRoomStackItemTitle(String paramString1, String paramString2, int paramInt1, int paramInt2) {
        String str1 = "没有档案架信息";
        String str2 = null;
        String str3 = null;
        Map localMap;
        if ((localMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT STACK_LENGTH,USED_LENGTH,STACK_BOX,BOX_PLACE,STACK_FLAG,STACK_DESC FROM BASIC_ROOM_STACKINFO WHERE ROOM_ID=" + paramString1 + " and STACK_BACK=" + paramString2 + " and STACK_ROW=" + paramInt1 + " and STACK_COL=" + paramInt2)) != null && !localMap.isEmpty()) {
            str2 = (String)localMap.get("STACK_LENGTH");
            str3 = (String)localMap.get("USED_LENGTH");
            double doubleStr2 = BasicNumberUtil.getDouble(str2);
            double doubleStr3 = BasicNumberUtil.getDouble(str3);
            if (doubleStr2 > 0.0D && doubleStr3 > 0.0D && str2.equals(str3)) {
                str1 = "装满[100%]";
            } else if (doubleStr3 == 0.0D) {
                str1 = "空格[0%]";
            } else {
                double rateDouble = BasicNumberUtil.getScaledHalfUp(doubleStr3 * 100.0D / doubleStr2, 2);
                str1 = "已装[" + rateDouble + "%]";
            }
        }
        return str1;
    }

    public static String sgetRoomStackItemSpan(String paramString1, String paramString2, int paramInt1, int paramInt2) {
        String str1 = "没有档案架信息";
        String str2 = null;
        String str3 = null;
        String str6 = sgetRoomStackSide(paramString1);
        if ("-1".equals(str6)) {
            paramString2 = "1";
        } else if ("0".equals(str6)) {
            paramString2 = str6;
        }
        Map localMap;
        if ((localMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT STACK_LENGTH,USED_LENGTH,STACK_BOX,BOX_PLACE,STACK_FLAG,STACK_DESC FROM BASIC_ROOM_STACKINFO WHERE ROOM_ID=" + paramString1 + " and STACK_BACK=" + paramString2 + " and STACK_ROW=" + paramInt1 + " and STACK_COL=" + paramInt2)) != null) {
            str2 = (String)localMap.get("STACK_LENGTH");
            str3 = (String)localMap.get("USED_LENGTH");
            double doubleStr2 = BasicNumberUtil.getDouble(str2);
            double doubleStr3 = BasicNumberUtil.getDouble(str3);
            if (BasicUtil.getNumber(str2) > 0 && BasicUtil.getNumber(str3) > 0 && str2.equals(str3)) {
                str1 = "<span  style='margin-right:1px;border:1px solid maroon;width:";
                str1 = str1 + (doubleStr3 * 100.0D / doubleStr2);
                str1 = str1 + "%;background:yellowgreen;'></span>";
            } else {
                str1 = "<span  style='margin-right:1px;border:1px solid maroon;width:";
                str1 = str1 + (doubleStr3 * 100.0D / doubleStr2);
                str1 = str1 + "%;background:cornflowerblue;'></span>";
            }
        }
        return str1;
    }

    public static String sgetRoomStackSide(String paramString) {
        String str1 = "0";
        String str2;
        Map<?, String> localMap;
        if ((localMap = DBExecuteMgr.ExecuteSelectAllSQL(str2 = "SELECT STACK_BACK,COUNT(*) FROM BASIC_ROOM_STACKINFO WHERE ROOM_ID=" + paramString + " group by STACK_BACK")) != null)
            if (localMap.size() == 3) {
                str1 = "1";
            } else if (localMap.size() == 2) {
                String str3 = (localMap = DBExecuteMgr.getSelectSQLFieldMap(str2)).get("STACK_BACK");
                if ("0".equalsIgnoreCase(str3)) {
                    str1 = "0";
                } else if ("1".equalsIgnoreCase(str3)) {
                    str1 = "-1";
                }
            }
        return str1;
    }

    public static String sgetDocCodeById(String strId) {
        String strSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=" + strId;
        return DBExecuteMgr.getFirstSQLFieldValue(strSql);
    }

    public static boolean sgetArchiveLoadOtherDesc(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch, String ajType, String ajYear) {
        boolean bRet = false;
        String ajTypeDesc = "";
        if (getDocCodeByBusiness(rsMgr, reqMap))
            ajTypeDesc = (String)reqMap.get("DOC_CODE");
        if (BasicStringUtil.isNullString(ajTypeDesc)) {
            System.out.println(BasicParamString.getParseString("获取档案类型{:AJ_TYPE}的档案归档类别号失败!", reqMap));
            return false;
        }
        String fieldOtherDesc = "";
        String wenshuAjType = systemConfigMgr.getConfigString("wenshuAjType");
        if (ajType.equals(wenshuAjType)) {
            String saveTimeId = (String)reqMap.get("SAVE_TIME_CODE");
            if (BasicStringUtil.isNotNullString(saveTimeId))
                fieldOtherDesc = ajTypeDesc + "·" + ajYear + "-" + ajBranch.substring(0, 2) + "-" + saveTimeId;
        } else {
            fieldOtherDesc = ajTypeDesc + "-" + ajBranch.substring(0, 2) + "-" + ajYear;
        }
        if (BasicStringUtil.isNotNullString(fieldOtherDesc)) {
            reqMap.put("ARCHIVE_OTHER_DESC", fieldOtherDesc);
            bRet = true;
        }
        return bRet;
    }

    public static String getDocCodeNum(String docStr) {
        String leftStr = "";
        String docAll = docStr;
        for (int splitNum = 1; splitNum < docAll.length(); splitNum++) {
            leftStr = docStr.substring(0, 1);
            if ("0".equals(leftStr))
                docStr = docStr.substring(1, docStr.length());
        }
        System.out.println("docStr:" + docStr);
        return docStr;
    }

    public static boolean getWenshuArchiveNum(Map<String, String> paraMap, String docSaveStr) {
        boolean bRet = false;
        String selSql = "SELECT NAME FROM CNF_DOC_SAVETIME WHERE CODE=" + docSaveStr;
        String saveName = DBExecuteMgr.getFirstSQLFieldValue(selSql);
        if (BasicStringUtil.isNotNullString(saveName)) {
            if ("永久".equals(saveName) || "永久".equals(docSaveStr)) {
                paraMap.put("SAVE_TIME_CODE", "Y");
            } else if ("30年".equals(saveName) || "30年".equals(docSaveStr)) {
                paraMap.put("SAVE_TIME_CODE", "D30");
            } else if ("10年".equals(saveName) || "10年".equals(docSaveStr)) {
                paraMap.put("SAVE_TIME_CODE", "D10");
            } else if ("5年".equals(saveName) || "5年".equals(docSaveStr)) {
                paraMap.put("SAVE_TIME_CODE", "D5");
            }
            if (paraMap.containsKey("SAVE_TIME_CODE"))
                bRet = true;
        }
        return bRet;
    }

    public static String getAjbranch(DBExecuteTranMgr dbTran, String ajCode) {
        String selSql = "SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public static String getAjScanBranch(DBExecuteTranMgr dbTran, String ajCode) {
        String selSql = "SELECT AJ_SCANBRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public static String getAjJnxxNo(DBExecuteTranMgr dbTran, String ajCode, String ajType, String pdfType) {
        String selSql1 = "SELECT  ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND VNAME='" + pdfType + "'";
        String jnxx_no = dbTran.getFirstSQLFieldValue(selSql1);
        System.out.println("jnxx_no:"+jnxx_no);
        String selSql = "SELECT JNXX_NO FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxx_no + "' AND FILE_NUM>0 AND DOC_SIZE>0 ";
        System.out.println("selSql:"+selSql);
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public boolean getWenshuSaveTimeMap(Map<String, String> newSaveMap, String docSaveStr) {
        boolean bRet = false;
        String selSql = "SELECT CODE,NAME FROM AJ_TYPE_SAVETIME WHERE AJ_TYPE='" + docSaveStr + "'";
        System.out.println("selSql:" + selSql);
        Map saveTimeMap = DBExecuteMgr.ExecuteSelectAllSQL(selSql);
        System.out.println("3");
        Map tmpMap = null;
        System.out.println("4:" + saveTimeMap.size());
        String docType = null;
        String docName = null;
        for (int iNum = 1; iNum < saveTimeMap.size(); iNum++) {
            tmpMap = (Map)saveTimeMap.get(String.valueOf(iNum));
            docType = (String)tmpMap.get("CODE");
            docName = (String)tmpMap.get("NAME");
            newSaveMap.put(docType, docName);
        }
        return bRet;
    }

    public static String getFieldNextValue(DBExecuteTranInterface dbTran, String paramString1, String paramString2, String paramString3, String paramString4) {
        String str1 = null;
        String str2 = null;
        String str3 = null;
        boolean bRet = false;
        if (dbTran != null && BasicStringUtil.isNotNullString(paramString1, paramString2, paramString3)) {
            if (BasicStringUtil.isNullString(paramString4))
                paramString4 = "0";
            str2 = "SELECT FIELDID from RS_FIELD_IDINFO Where TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
            str2 = str2 + " AND FIELDOTHERDESC='" + paramString4 + "'";
            str3 = " TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
            str3 = str3 + " AND FIELDOTHERDESC='" + paramString4 + "'";
            if (!dbTran.isExistsData(str2)) {
                str2 = "INSERT INTO RS_FIELD_IDINFO(TABLENAME,TABLEFIELD,FIELDID,FIELDTYPE,FIELDOTHERDESC)VALUES('" + paramString1 + "','" + paramString2 + "',1,'" + paramString3 + "','" + paramString4 + "')";
                bRet = dbTran.ExecuteUpdateOnlyoneSQL(str2);
            } else {
                str2 = "UPDATE RS_FIELD_IDINFO SET FIELDID=FIELDID+1 WHERE " + str3;
                bRet = dbTran.ExecuteUpdateOnlyoneSQL(str2);
            }
            if (bRet) {
                str2 = "SELECT FIELDID from RS_FIELD_IDINFO Where TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
                str2 = str2 + " AND FIELDOTHERDESC='" + paramString4 + "'";
                str1 = dbTran.getSelectSQLFieldValue(str2, "FIELDID");
            }
        }
        return str1;
    }

    public static String sgetDashijiTopicInfoId(DBExecuteTranInterface dbTran, String desc) {
        String topicId = dbTran.getFirstSQLFieldValue("SELECT S_DASHIJI_TOPIC_INFO.NEXTVAL FROM DUAL");
        topicId = "TO" + topicId;
        return topicId;
    }

    public static String sgetDashijiGroupInfoId(DBExecuteTranInterface dbTran, String desc) {
        String groupId = dbTran.getFirstSQLFieldValue("SELECT S_DASHIJI_GROUP_INFO.NEXTVAL FROM DUAL");
        return groupId;
    }

    public static boolean sgetBasicMergeInfo(RSMemoryMgr rsMgr, Map<String, String> reqMap) {
        boolean bRet = false;
        String insSql = "INSERT INTO BASIC_MERGE_INFO(WKBL_CODE,WKBL_DATE,OPER_MAN,OPER_BRANCH) VALUES('{:WKBL_CODE}','{:WKBL_DATE}','{:OPER_MAN}','{:OPER_BRANCH}')";
        String operUser = (String)reqMap.get("OPER_MAN");
        String wkblCode = getFieldNextValue(rsMgr.dbExecTran, "BASIC_MERGE_INFO", "WKBL_CODE", "alaways", operUser);
        wkblCode = operUser + BasicStringUtil.fillLeftString(wkblCode, 5, "0");
        if (BasicStringUtil.isNotNullString(wkblCode)) {
            Map<Object, Object> paraMap = new HashMap<>();
            paraMap.put("OPER_MAN", operUser);
            paraMap.put("WKBL_CODE", wkblCode);
            paraMap.put("WKBL_DATE", BasicDateUtil.getCurrentDateString());
            paraMap.put("OPER_BRANCH", reqMap.get("OPER_BRANCH"));
            if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, paraMap))) {
                reqMap.put("WKBL_CODE", wkblCode);
                bRet = true;
            }
        }
        return bRet;
    }

    public static boolean sgetBasicGuidangInfo(RSMemoryMgr rsMgr, Map<String, String> reqMap) {
        boolean bRet = false;
        String insSql = "INSERT INTO BASIC_ARCHIVE_INFO(WKBL_CODE,WKBL_DATE,OPER_MAN,OPER_BRANCH) VALUES('{:WKBL_CODE}','{:WKBL_DATE}','{:OPER_MAN}','{:OPER_BRANCH}')";
        String operUser = rsMgr.getRowChangeSqlParseValue("log", "user");
        String operBranch = rsMgr.getRowChangeSqlParseValue("log", "branchcode");
        String wkblCode = getFieldNextValue(rsMgr.dbExecTran, "BASIC_ARCHIVE_INFO", "WKBL_CODE", "alaways", operUser);
        wkblCode = operUser + BasicStringUtil.fillLeftString(wkblCode, 5, "0");
        if (BasicStringUtil.isNotNullString(wkblCode)) {
            Map<Object, Object> paraMap = new HashMap<>();
            paraMap.put("OPER_MAN", operUser);
            paraMap.put("WKBL_CODE", wkblCode);
            paraMap.put("WKBL_DATE", BasicDateUtil.getCurrentDateString());
            paraMap.put("OPER_BRANCH", operBranch);
            if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, paraMap))) {
                reqMap.put("ARCHIVE_BILL_CODE", wkblCode);
                bRet = true;
            }
        }
        return bRet;
    }

    public static boolean sgetAllWkblCode(RSMemoryMgr rsMgr, Map<String, String> reqMap, String keyCode) {
        boolean bRet = false;
        StringBuffer ajCodeBuffer = new StringBuffer("(");
        Map selMap = rsMgr.getSelectMakeFlagRowMap();
        Map tmpMap = null;
        String wkblCode = null;
        for (int i = 1; i < selMap.size(); i++) {
            tmpMap = (Map)selMap.get(String.valueOf(i));
            wkblCode = (String)tmpMap.get(keyCode);
            System.out.println("wkblCode:" + wkblCode);
            System.out.println("ajCodeBuffer1:" + ajCodeBuffer.toString());
            if (BasicStringUtil.isNotNullString(wkblCode)) {
                ajCodeBuffer.append("'");
                ajCodeBuffer.append(wkblCode);
                ajCodeBuffer.append("',");
                bRet = true;
            } else {
                bRet = false;
                break;
            }
        }
        System.out.println("ajCodeBuffer2:" + ajCodeBuffer.toString());
        ajCodeBuffer.delete(ajCodeBuffer.length() - 1, ajCodeBuffer.length());
        System.out.println("ajCodeBuffer3:" + ajCodeBuffer.toString());
        ajCodeBuffer.append(")");
        System.out.println("ajCodeBuffer4:" + ajCodeBuffer.toString());
        reqMap.put("PRE_BUFFER", ajCodeBuffer.toString());
        return bRet;
    }

    public static String sgetDestoryOrderWkblCode(DBExecuteTranInterface dbTran, String desc) {
        String id = dbTran.getFirstSQLFieldValue("SELECT S_DESTROY_ORDER.NEXTVAL FROM DUAL");
        id = "DE" + id;
        return id;
    }

    public static String createRemark(Map selMap, String field) {
        StringBuffer remark = new StringBuffer();
        Map tmpMap = null;
        if (selMap.size() > 1) {
            String[] docCodeArr = new String[selMap.size() - 1];
            for (int i = 1; i < selMap.size(); i++) {
                tmpMap = (Map)selMap.get(String.valueOf(i));
                docCodeArr[i - 1] = (String)tmpMap.get(field);
            }
            if (docCodeArr.length == 1) {
                remark.append(docCodeArr[0] + ";");
            } else {
                String docCode = "";
                String[] docCodeTmpArr = (String[])null;
                int docNum = 0;
                int docNumTmp = 0;
                boolean startBln = false;
                String remarkStart = "";
                String remarkEnd = "";
                for (int j = 0; j < docCodeArr.length; j++) {
                    docCode = docCodeArr[j];
                    docCodeTmpArr = docCodeArr[j].split("-");
                    docNum = Integer.valueOf(docCodeTmpArr[docCodeTmpArr.length - 1]).intValue();
                    if (j == 0 || docNum - docNumTmp == 1) {
                        if (!startBln) {
                            remarkStart = docCode;
                            remarkEnd = docCode;
                            startBln = true;
                        }
                        if (j == docCodeArr.length - 1) {
                            remarkEnd = docCode;
                            remark.append(remarkStart + "至" + remarkEnd + ";");
                        }
                    } else {
                        if (!remarkStart.equals(remarkEnd)) {
                            remark.append(remarkStart + "至" + remarkEnd + ";");
                        } else {
                            remark.append(remarkStart + ";");
                        }
                        remarkStart = docCode;
                        if (j == docCodeArr.length - 1)
                            remark.append(remarkStart + ";");
                    }
                    docNumTmp = docNum;
                    remarkEnd = docCode;
                }
            }
        } else {
            return null;
        }
        return remark.toString();
    }

    public static boolean sgetBoxId(RSMemoryMgr rsMgr, Map<String, String> reqMap, String ajBranch) {
        String boxId = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "DOC_BOX_WKBL", "BOX_ID", "day", ajBranch);
        boxId = "2" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(boxId, 3, "0");
        reqMap.put("BOX_ID", boxId);
        return true;
    }

    public static boolean sgetAjxxSuperVisorCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap) {
        String ajBranch = (String)reqMap.get("AJ_BRANCH");
        String ajType = (String)reqMap.get("AJ_TYPE");
        String superCode = databaseIDMgr.getFieldNextValue(dbTran, "SUPERVISOR_AJXX_MAIN", "SUPERVISOR_CODE", "always", ajBranch + ajType);
        superCode = "S" + ajBranch + ajType + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(superCode, 3, "0");
        reqMap.put("SUPERVISOR_CODE", superCode);
        return true;
    }

    public static boolean sgetAjxxManSuperVisorCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap) {
        String ajBranch = (String)reqMap.get("AJ_BRANCH");
        String ajType = (String)reqMap.get("AJ_TYPE");
        String superCode = databaseIDMgr.getFieldNextValue(dbTran, "SUPERVISOR_MAN_AJXX_MAIN", "SUPERVISOR_CODE", "always", ajBranch + ajType);
        superCode = "S" + ajBranch + ajType + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(superCode, 3, "0");
        reqMap.put("SUPERVISOR_CODE", superCode);
        return true;
    }

    public static boolean sgetPreArchiveSuperVisorCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap) {
        String ajBranch = (String)reqMap.get("AJ_BRANCH");
        String ajType = (String)reqMap.get("AJ_TYPE");
        String superCode = databaseIDMgr.getFieldNextValue(dbTran, "SUPERVISOR_PREARCHIVE_MAIN", "SUPERVISOR_CODE", "always", ajBranch + ajType);
        superCode = "S" + ajBranch + ajType + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(superCode, 3, "0");
        reqMap.put("SUPERVISOR_CODE", superCode);
        return true;
    }

    public static boolean sgetPreArchiveManSuperVisorCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap) {
        String ajBranch = (String)reqMap.get("AJ_BRANCH");
        String ajType = (String)reqMap.get("AJ_TYPE");
        String superCode = databaseIDMgr.getFieldNextValue(dbTran, "SUPERVISOR_MAN_PREARCHIVE_MAIN", "SUPERVISOR_CODE", "always", ajBranch + ajType);
        superCode = "S" + ajBranch + ajType + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(superCode, 3, "0");
        reqMap.put("SUPERVISOR_CODE", superCode);
        return true;
    }

    public static boolean sgetBorrowCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap, String branchCode) {
        String bororwCodeNo = databaseIDMgr.getFieldNextValue(dbTran, "BORROW_DOC_INFO", "BORROW_CODE", "day", branchCode);
        String borrowCode = "BR" + branchCode + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(bororwCodeNo, 3, "0");
        reqMap.put("BORROW_CODE", borrowCode);
        return true;
    }

    public static String getField01(DBExecuteTranMgr dbTran, String ajCode) {
        String selSql = "SELECT FIELD01 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public static String getBusinessCode(DBExecuteTranMgr dbTran, String ajCode) {
        String selSql = "SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID=(SELECT ID FROM BASIC_DOC_INFO WHERE CODE=(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'))";
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public static String getPdfType(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo) {
        String selSql = "SELECT VNAME FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo + " AND AJ_TYPE=(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "')";
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public static String getAjscanman(DBExecuteTranMgr dbTran, String ajCode) {
        String selSql = "SELECT AJ_SCANMAN FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
        return dbTran.getFirstSQLFieldValue(selSql);
    }
}
