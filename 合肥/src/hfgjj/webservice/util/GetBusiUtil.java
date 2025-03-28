package hfgjj.webservice.util;

import basic.BasicDateUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranInterface;
import rsmemory.RSMemoryMgr;

import java.util.HashMap;
import java.util.Map;

public class GetBusiUtil
{
    public static String createRemark(Map selMap, String field)
    {
        StringBuffer remark = new StringBuffer();
        Map tmpMap = null;
        if (selMap.size() > 1)
        {
            String[] docCodeArr = new String[selMap.size() - 1];
            for (int i = 1; i < selMap.size(); i++)
            {
                tmpMap = (Map)selMap.get(String.valueOf(i));
                docCodeArr[(i - 1)] = ((String)tmpMap.get(field));
            }
            if (docCodeArr.length == 1)
            {
                remark.append(docCodeArr[0] + ";");
            }
            else
            {
                String docCode = "";
                String[] docCodeTmpArr = null;
                int docNum = 0;
                int docNumTmp = 0;
                boolean startBln = false;
                String remarkStart = "";
                String remarkEnd = "";
                for (int i = 0; i < docCodeArr.length; i++)
                {
                    docCode = docCodeArr[i];
                    docCodeTmpArr = docCodeArr[i].split("-");
                    docNum = Integer.valueOf(docCodeTmpArr[(docCodeTmpArr.length - 1)]).intValue();
                    if ((i == 0) || (docNum - docNumTmp == 1))
                    {
                        if (!startBln)
                        {
                            remarkStart = docCode;
                            remarkEnd = docCode;
                            startBln = true;
                        }
                        if (i == docCodeArr.length - 1)
                        {
                            remarkEnd = docCode;
                            remark.append(remarkStart + "至" + remarkEnd + ";");
                        }
                    }
                    else
                    {
                        if (!remarkStart.equals(remarkEnd))
                            remark.append(remarkStart + "至" + remarkEnd + ";");
                        else {
                            remark.append(remarkStart + ";");
                        }
                        remarkStart = docCode;
                        if (i == docCodeArr.length - 1) {
                            remark.append(remarkStart + ";");
                        }
                    }
                    docNumTmp = docNum;
                    remarkEnd = docCode;
                }
            }
        }
        else
        {
            return null;
        }
        return remark.toString();
    }

    public static boolean getAJNoLeftCode(DBExecuteTranInterface dbTran, Map reqMap, String ajBranch, String ajType, String ajYear)
    {
        String ajTypeDesc = "";
        if (getDocCodeByDocClass(dbTran, reqMap)) {
            ajTypeDesc = (String)reqMap.get("DOC_CODE");
        }
        System.out.println("getDocCode ajTypeDesc:" + ajTypeDesc);
        if (BasicStringUtil.isNullString(ajTypeDesc)) {
            return false;
        }
        String fieldLeftDesc = ajTypeDesc + "-" + ajYear + "-" + ajBranch;

        reqMap.put("FIELD_LEFT_DESC", fieldLeftDesc);

        return true;
    }

    public static boolean getAjTypeByBusinessCode(DBExecuteTranInterface dbTran, Map reqMap)
    {
        boolean bRet = false;

        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}')";

        String ajType = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getAjTypeSql, reqMap));
        if (BasicStringUtil.isNotNullString(ajType))
        {
            reqMap.put("AJ_TYPE", ajType);
            bRet = true;
        }
        return bRet;
    }

    public static boolean getDocCodeByBusiness(RSMemoryMgr rsMgr, Map reqMap)
    {
        boolean bRet = false;

        String getBusiSql = "SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID=(SELECT ID FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}')";

        String busiCode = rsMgr.dbExecTran.getFirstSQLFieldValue(BasicParamString.getParseString(getBusiSql, reqMap));
        if (BasicStringUtil.isNotNullString(busiCode))
        {
            reqMap.put("DOC_CODE", busiCode);
            bRet = true;
        }
        return bRet;
    }

    public static boolean getDocCodeByDocClass(DBExecuteTranInterface dbTran, Map reqMap)
    {
        boolean bRet = false;

        String getBusiSql = "SELECT DOC_CLASS FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}' ";

        String busiCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getBusiSql, reqMap));
        if (BasicStringUtil.isNotNullString(busiCode))
        {
            reqMap.put("DOC_CODE", busiCode);
            bRet = true;
        }
        return bRet;
    }

    public static String getDocCodeNum(String docStr)
    {
        String leftStr = "";
        String docAll = docStr;
        for (int splitNum = 1; splitNum < docAll.length(); splitNum++)
        {
            leftStr = docStr.substring(0, 1);
            if ("0".equals(leftStr)) {
                docStr = docStr.substring(1, docStr.length());
            }
        }
        System.out.println("docStr:" + docStr);

        return docStr;
    }

    public static String getFieldNextValue(DBExecuteTranInterface dbTran, String paramString1, String paramString2, String paramString3, String paramString4)
    {
        String str1 = null;
        String str2 = null;
        String str3 = null;

        boolean bRet = false;
        if ((dbTran != null) && (BasicStringUtil.isNotNullString(paramString1, paramString2, paramString3)))
        {
            if (BasicStringUtil.isNullString(paramString4)) {
                paramString4 = "0";
            }
            str2 = "SELECT FIELDID from RS_FIELD_IDINFO Where TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
            str2 = str2 + " AND FIELDOTHERDESC='" + paramString4 + "'";

            str3 = " TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
            str3 = str3 + " AND FIELDOTHERDESC='" + paramString4 + "'";
            if (!dbTran.isExistsData(str2))
            {
                str2 = "INSERT INTO RS_FIELD_IDINFO(TABLENAME,TABLEFIELD,FIELDID,FIELDTYPE,FIELDOTHERDESC)VALUES('" + paramString1 + "','" + paramString2 + "',1,'" + paramString3 + "','" + paramString4 + "')";
                bRet = dbTran.ExecuteUpdateOnlyoneSQL(str2);
            }
            else
            {
                str2 = "UPDATE RS_FIELD_IDINFO SET FIELDID=FIELDID+1 WHERE " + str3;
                bRet = dbTran.ExecuteUpdateOnlyoneSQL(str2);
            }
            if (bRet)
            {
                str2 = "SELECT FIELDID from RS_FIELD_IDINFO Where TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
                str2 = str2 + " AND FIELDOTHERDESC='" + paramString4 + "'";

                str1 = dbTran.getSelectSQLFieldValue(str2, "FIELDID");
            }
        }
        return str1;
    }

    public static boolean getHaveAjNoDocCode(DBExecuteTranInterface dbTran, Map reqMap, String ajBranch, String ajType, String ajYear)
    {
        boolean bRet = false;
        System.out.println("getHaveAjNoDocCode");
        String fieldLeftDesc = "";
        if (getAJNoLeftCode(dbTran, reqMap, ajBranch, ajType, ajYear))
        {
            fieldLeftDesc = (String)reqMap.get("FIELD_LEFT_DESC");
            if (makeAjNoField(dbTran, reqMap, ajType, ajYear, ajBranch))
            {
                String wkblCode = getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "year", (String)reqMap.get("FIELD_OTHER_DESC"));
                System.out.println("wkblCode:" + wkblCode);
                if (wkblCode.length() <= 5) {
                    wkblCode = BasicStringUtil.fillLeftString(wkblCode, 5, "0");
                }
                reqMap.put("AJ_NO", wkblCode);

                reqMap.put("AJ_CODE", ajYear + ajBranch + ajType + wkblCode);

                wkblCode = fieldLeftDesc + "-" + wkblCode;

                bRet = true;
            }
            else
            {
                bRet = false;
            }
        }
        return bRet;
    }

    public static boolean getWenshuArchiveNum(Map paraMap, String docSaveStr)
    {
        boolean bRet = false;

        String selSql = "SELECT NAME FROM CNF_DOC_SAVETIME WHERE CODE=" + docSaveStr;

        String saveName = DBExecuteMgr.getFirstSQLFieldValue(selSql);
        if (BasicStringUtil.isNotNullString(saveName))
        {
            if (("永久".equals(saveName)) || ("永久".equals(docSaveStr)))
                paraMap.put("SAVE_TIME_CODE", "Y");
            else if (("30年".equals(saveName)) || ("30年".equals(docSaveStr)))
                paraMap.put("SAVE_TIME_CODE", "D30");
            else if (("10年".equals(saveName)) || ("10年".equals(docSaveStr)))
                paraMap.put("SAVE_TIME_CODE", "D10");
            else if (("5年".equals(saveName)) || ("5年".equals(docSaveStr))) {
                paraMap.put("SAVE_TIME_CODE", "D5");
            }
            if (paraMap.containsKey("SAVE_TIME_CODE")) {
                bRet = true;
            }
        }
        return bRet;
    }

    public static boolean getWenshuDocCode(DBExecuteTranInterface dbTran, Map reqMap, String dataSource, String ajBranch, String ajType, String ajDate)
    {
        boolean bRet = false;

        String fieldLeftDesc = dataSource + "-" + ajDate;

        System.out.println("fieldLeftDesc:" + fieldLeftDesc);

        String wkblCode = getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "day", fieldLeftDesc);
        if (wkblCode.length() <= 3) {
            wkblCode = BasicStringUtil.fillLeftString(wkblCode, 3, "0");
        }
        System.out.println("wkblCode:" + wkblCode);
        wkblCode = fieldLeftDesc + "-" + wkblCode;
        System.out.println("wkblCode:" + wkblCode);
        reqMap.put("DOC_DOCCODE", wkblCode);

        bRet = true;

        return bRet;
    }

    private static boolean makeAjNoField(DBExecuteTranInterface dbTran, Map reqMap, String strDocType, String ajYear, String ajBranch)
    {
        System.out.println("makeAjNoField");
        boolean bRet = false;

        String docArchive = DBExecuteMgr.getSelectSQLFieldValue("SELECT DOC_PACKAGETYPE FROM BASIC_DOC_INFO WHERE CODE='" + strDocType + "'", "DOC_PACKAGETYPE");

        System.out.println("docArchive:" + docArchive);
        if (BasicStringUtil.isNotNullString(strDocType))
        {
            String loadOtherDesc = null;
            if ("1".equalsIgnoreCase(docArchive))
                loadOtherDesc = ajYear + "-" + ajBranch + "-" + strDocType;
            else {
                loadOtherDesc = ajYear + "-000-" + strDocType;
            }
            reqMap.put("FIELD_OTHER_DESC", loadOtherDesc);
            if (reqMap.containsKey("FIELD_OTHER_DESC")) {
                bRet = true;
            }
        }
        return bRet;
    }

    public static boolean sgetAllWkblCode(RSMemoryMgr rsMgr, Map reqMap, String keyCode)
    {
        boolean bRet = false;

        StringBuffer ajCodeBuffer = new StringBuffer("(");
        Map selMap = rsMgr.getSelectMakeFlagRowMap();

        Map tmpMap = null;
        String wkblCode = null;
        for (int i = 1; i < selMap.size(); i++)
        {
            tmpMap = (Map)selMap.get(String.valueOf(i));

            wkblCode = (String)tmpMap.get(keyCode);
            System.out.println("wkblCode:" + wkblCode);
            System.out.println("ajCodeBuffer1:" + ajCodeBuffer.toString());
            if (BasicStringUtil.isNotNullString(wkblCode))
            {
                ajCodeBuffer.append("'");
                ajCodeBuffer.append(wkblCode);
                ajCodeBuffer.append("',");
                bRet = true;
            }
            else
            {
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

    public static boolean sgetBasicGuidangInfo(RSMemoryMgr rsMgr, Map reqMap)
    {
        boolean bRet = false;

        String insSql = "INSERT INTO BASIC_ARCHIVE_INFO(WKBL_CODE,WKBL_DATE,OPER_MAN,OPER_BRANCH) VALUES('{:WKBL_CODE}','{:WKBL_DATE}','{:OPER_MAN}','{:OPER_BRANCH}')";

        String operUser = rsMgr.getRowChangeSqlParseValue("log", "user");
        String operBranch = rsMgr.getRowChangeSqlParseValue("log", "branchcode");

        String wkblCode = getFieldNextValue(rsMgr.dbExecTran, "BASIC_ARCHIVE_INFO", "WKBL_CODE", "alaways", operUser);

        wkblCode = operUser + BasicStringUtil.fillLeftString(wkblCode, 5, "0");
        if (BasicStringUtil.isNotNullString(wkblCode))
        {
            Map paraMap = new HashMap();

            paraMap.put("OPER_MAN", operUser);
            paraMap.put("WKBL_CODE", wkblCode);
            paraMap.put("WKBL_DATE", BasicDateUtil.getCurrentDateString());
            paraMap.put("OPER_BRANCH", operBranch);
            if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, paraMap)))
            {
                reqMap.put("ARCHIVE_BILL_CODE", wkblCode);
                bRet = true;
            }
        }
        return bRet;
    }

    public static boolean sgetBasicMergeInfo(RSMemoryMgr rsMgr, Map reqMap)
    {
        boolean bRet = false;

        String insSql = "INSERT INTO BASIC_MERGE_INFO(WKBL_CODE,WKBL_DATE,OPER_MAN,OPER_BRANCH) VALUES('{:WKBL_CODE}','{:WKBL_DATE}','{:OPER_MAN}','{:OPER_BRANCH}')";

        String operUser = (String)reqMap.get("OPER_MAN");

        String wkblCode = getFieldNextValue(rsMgr.dbExecTran, "BASIC_MERGE_INFO", "WKBL_CODE", "alaways", operUser);

        wkblCode = operUser + BasicStringUtil.fillLeftString(wkblCode, 5, "0");
        if (BasicStringUtil.isNotNullString(wkblCode))
        {
            Map paraMap = new HashMap();

            paraMap.put("OPER_MAN", operUser);
            paraMap.put("WKBL_CODE", wkblCode);
            paraMap.put("WKBL_DATE", BasicDateUtil.getCurrentDateString());
            paraMap.put("OPER_BRANCH", reqMap.get("OPER_BRANCH"));
            if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, paraMap)))
            {
                reqMap.put("WKBL_CODE", wkblCode);
                bRet = true;
            }
        }
        return bRet;
    }

    public static String sgetDashijiGroupInfoId(DBExecuteTranInterface dbTran, String desc)
    {
        String groupId = dbTran.getFirstSQLFieldValue("SELECT S_DASHIJI_GROUP_INFO.NEXTVAL FROM DUAL");

        return groupId;
    }

    public static String sgetDashijiTopicInfoId(DBExecuteTranInterface dbTran, String desc)
    {
        String topicId = dbTran.getFirstSQLFieldValue("SELECT S_DASHIJI_TOPIC_INFO.NEXTVAL FROM DUAL");
        topicId = "TO" + topicId;
        return topicId;
    }

    public static String sgetDestoryOrderWkblCode(DBExecuteTranInterface dbTran, String desc)
    {
        String id = dbTran.getFirstSQLFieldValue("SELECT S_DESTROY_ORDER.NEXTVAL FROM DUAL");
        id = "DE" + id;
        return id;
    }

    public boolean getWenshuSaveTimeMap(Map newSaveMap, String docSaveStr)
    {
        boolean bRet = false;

        String selSql = "SELECT CODE,NAME FROM AJ_TYPE_SAVETIME WHERE AJ_TYPE='" + docSaveStr + "'";
        System.out.println("selSql:" + selSql);
        Map saveTimeMap = DBExecuteMgr.ExecuteSelectAllSQL(selSql);
        System.out.println("3");
        Map tmpMap = null;
        System.out.println("4:" + saveTimeMap.size());

        String docType = null;
        String docName = null;
        for (int iNum = 1; iNum < saveTimeMap.size(); iNum++)
        {
            tmpMap = (Map)saveTimeMap.get(String.valueOf(iNum));

            docType = (String)tmpMap.get("CODE");
            docName = (String)tmpMap.get("NAME");

            newSaveMap.put(docType, docName);
        }
        return bRet;
    }
}