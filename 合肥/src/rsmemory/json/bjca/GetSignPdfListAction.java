package rsmemory.json.bjca;

import basic.BasicEndecrypt;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GetSignPdfListAction
        implements AjaxJsonInterface
{
    static final Logger logger = Logger.getLogger("rsmemory.json.bjca.GetSignPdfListAction");

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2)
    {
        boolean bRet = false;

        logger.info("GetSignPdfListAction:");

        String httpUrl = systemConfigMgr.getConfigString("ca.downurl");

        logger.info("httpUrl:" + httpUrl);
        String uuidStr = arg1.getParameter("uuid");

        String randomStr = "";
        String jnxxNo = "";
        System.out.println("uuidStr:" + uuidStr);

        String strSql = "SELECT LINK_UUID,UUID,RAND_STR,AJ_CODE,JNXX_NO FROM COMBINE_MAKE_UUID WHERE LINK_UUID= '" + uuidStr + "' ";
        System.out.println("strSql:" + strSql);
        Map linkMap = DBExecuteMgr.getSelectSQLFieldMap(strSql);
        logger.info("linkMap:" + linkMap.size());
        if (linkMap.size() > 0)
        {
            uuidStr = (String)linkMap.get("UUID");
            randomStr = (String)linkMap.get("RAND_STR");
            jnxxNo = (String)linkMap.get("JNXX_NO");

            logger.info("GetSignPdfListAction--uuidStr:" + uuidStr);
            logger.info("GetSignPdfListAction--randomStr:" + randomStr);
            if (BasicStringUtil.isNullString(uuidStr))
            {
                return false;
            }
            strSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER FROM COMBINE_PERSON_INFO WHERE UUID='" + uuidStr + "' AND JNXX_NO=" + jnxxNo;

            Map uuidMap = DBExecuteMgr.getSelectSQLFieldMap(strSql);
            logger.info("uuidMap:" + uuidMap.size());
            logger.info("uuidMap:" + uuidMap.toString());
            String tmpAjCode = (String)uuidMap.get("AJ_CODE");
            String signName = (String)uuidMap.get("SIGN_NAME");
            String idCard = (String)uuidMap.get("ID_CARD");
            logger.info("signName:" + signName + "---" + idCard);
            logger.info("tmpAjCode:" + tmpAjCode);

            String newAjCode = DBExecuteMgr.getFirstSQLFieldValue("SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE='" + tmpAjCode + "' AND JNXX_NO=" + jnxxNo);

            Map signMap = new TreeMap();

            String selSql1 = "SELECT PDF_PATH,PDF_NAME,JNXX_NO FROM COMBINE_PDF_INFO WHERE AJ_CODE='" + newAjCode + "' ORDER BY SIGN_FLAG DESC";

            logger.info("selSql1:" + selSql1);
            Map pathMap = DBExecuteMgr.ExecuteSelectAllSQL(selSql1);
            logger.info("pathMap1:" + pathMap.size());
            if (pathMap.size() > 1)
            {
                logger.info("pathMap2:" + pathMap.size());
                DBExecuteTranMgr dbTran = new DBExecuteTranMgr("rsmemory.json.bjca.GetSignPdfListAction");

                String classPath = GetSignPdfListAction.class.getClassLoader().getResource("/").getPath();

                classPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath));
                logger.info("----------------classpath:" + classPath);

                List pathArrayList = new ArrayList();

                Map pathTmpMap = null;

                String pdfTmpName = "";
                String pdfTmpJnxxNo = "";

                String ajCodeRandStr = tmpAjCode + randomStr;
                if (dbTran.beginTran(GetSignPdfListAction.class.getName())) {
                    logger.info("准备进入循环");
                    for (int iNum = 1; iNum < pathMap.size(); iNum++)
                    {
                        pathTmpMap = (Map)pathMap.get(String.valueOf(iNum));
                        pdfTmpName = (String)pathTmpMap.get("PDF_NAME");
                        pdfTmpJnxxNo = (String)pathTmpMap.get("JNXX_NO");
                        logger.info("pdfTmpName:" + pdfTmpName);
                        pathTmpMap.put("name", "追加证据文件" + iNum);
                        pathTmpMap.put("url", httpUrl + ajCodeRandStr + "/" + pdfTmpName);

                        logger.info("url:" + pathTmpMap.get("url"));
                        logger.info("代签字PDF文件路径:"+BasicFileUtil.getMakeStandardFilePath(classPath, "temp", ajCodeRandStr,pdfTmpName));



                        if (downloadFileUtil.downloadFile(dbTran, pathTmpMap, ajCodeRandStr, newAjCode, pdfTmpJnxxNo, pdfTmpName, classPath))
                        {
                            String pdfBase = BasicEndecrypt.getBASE64FromFile(BasicFileUtil.getMakeStandardFilePath(classPath, "temp", ajCodeRandStr,pdfTmpName));
                            pathTmpMap.put("pdfbase", pdfBase);
                            pathArrayList.add(pathTmpMap);

                            bRet = true;
                        }
                        else
                        {
                            bRet = false;
                            break;
                        }
                    }
                }
                logger.info("状态:" + bRet);
                if (bRet)
                    dbTran.commitTran();
                else {
                    dbTran.roolbackTran();
                }
                if (bRet)
                {
                    bRet = false;

                    signMap.put("fileinfo", pathArrayList);

                    logger.info("jnxxNo:" + jnxxNo);

                    String signType = dbTran.getFirstSQLFieldValue("SELECT SIGN_TYPE FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);

                    logger.info("signType:" + signType);

                    if ("0".equals(signType))
                    {
                        logger.info("getSignPosition:" + signType);

                        Map locationinfoMap = new TreeMap();
                        if (downloadFileUtil.getSignPosition(dbTran, uuidMap, tmpAjCode, jnxxNo))
                        {
                            bRet = true;

                            String signStr = (String)uuidMap.get("signStr");

                            logger.info("signStr:" + signStr);

                            locationinfoMap = BasicStringUtil.getParseMapString(signStr);

                            signMap.put("locationinfo", locationinfoMap);

                            Map signinfoMap = new TreeMap();
                            signinfoMap.put("user", signName);
                            signinfoMap.put("signcard", idCard);

                            logger.info("signinfoMap:" + signinfoMap);

                            signMap.put("signinfo", signinfoMap);

                            Map controlMap = new TreeMap();

                            controlMap.put("signscreenbutton", Boolean.valueOf(false));
                            controlMap.put("signconfirmshowpdf", Boolean.valueOf(true));
                            controlMap.put("signshowpdfpage", Boolean.valueOf(true));
                            controlMap.put("facescreenframe", Boolean.valueOf(true));

                            signMap.put("controlinfo", controlMap);
                        }
                    }
                    else
                    {
                        logger.info("getSignPositionByKw:" + signType);

                        Map locationinfoMap = new TreeMap();

                        if (downloadFileUtil.getSignPositionByKw(dbTran, uuidMap, tmpAjCode, jnxxNo))
                        {
                            bRet = true;

                            String signStr = (String)uuidMap.get("signStr");

                            logger.info("signStr:" + signStr);

                            locationinfoMap = BasicStringUtil.getParseMapString(signStr);

                            signMap.put("locationinfo", locationinfoMap);

                            Map signinfoMap = new TreeMap();
                            signinfoMap.put("user", signName);
                            signinfoMap.put("signcard", idCard);

                            signMap.put("signinfo", signinfoMap);

                            Map controlMap = new TreeMap();

                            controlMap.put("signscreenbutton", Boolean.valueOf(false));
                            controlMap.put("signconfirmshowpdf", Boolean.valueOf(true));
                            controlMap.put("signshowpdfpage", Boolean.valueOf(true));
                            controlMap.put("facescreenframe", Boolean.valueOf(true));
                            controlMap.put("setposkeyword", Boolean.valueOf(true));

                            signMap.put("controlinfo", controlMap);
                        }
                    }
                }
            }
            logger.info("signMap:" + signMap.toString());
            arg0.setAjaxContentType("text/html;charset=utf-8");
            arg0.setAjaxReturnMap(signMap);
            System.out.println("GetSignPdfListAction------ signMap:" + signMap);
        }
        else
        {
            bRet = false;
        }
        return bRet;
    }
}