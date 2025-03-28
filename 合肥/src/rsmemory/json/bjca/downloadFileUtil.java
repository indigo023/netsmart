package rsmemory.json.bjca;

import basic.*;
import database.DBExecuteMgr;
import database.DBExecuteTranInterface;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import storeMgr.util.StrCutUtil;

import java.util.Map;

public class downloadFileUtil
{
    public static final String sign_template_str = "loan_combine";
    static final Logger logger = Logger.getLogger("rsmemory.json.bjca.downloadFileUtil");

    public static boolean downloadFile(DBExecuteTranInterface dbTran, Map tmpJnxxMap, String ajCodeRandStr, String ajCode, String jnxxNo, String pdfName, String classPath)
    {
        boolean bRet = false;

        docClient clientUtil = StrCutUtil.getDocClient();
        System.out.println("clientUtil1:");
        if (clientUtil == null)
        {
            System.out.println("文档服务器连接失败");
            return false;
        }
        System.out.println("clientUtil2:");
        String srcFolder = BasicFileUtil.getMakeFilePath(classPath, "temp", ajCodeRandStr);

        System.out.println("临时存放文件夹:" + srcFolder);
        clientUtil.setLocalDirectory(srcFolder);

        if (clientUtil.openDocument(ajCode, jnxxNo, 1))
        {
            String selectFileSql = "SELECT FILE_NAME,FILE_DESC,PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND FILE_DESC='" + pdfName + "' ";
            String updSql = "UPDATE COMBINE_PDF_INFO SET PDF_PATH='{:ABS_PDF_PATH}' WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "' ";

            Map pageMap = DBExecuteMgr.getSelectSQLFieldMap(selectFileSql);
            System.out.println("临时存放文件夹:" + pageMap.size());
            String fileName = (String)pageMap.get("FILE_DESC");
            String pageNo = (String)pageMap.get("PAGE_NO");
            System.out.println("fileName:" + fileName);
            System.out.println("pageNo:" + pageNo);

            if (clientUtil.loadFile(BasicNumberUtil.getNumber(pageNo), fileName))
            {
                BasicFileUtil.getMakeFilePath(srcFolder, fileName);

                tmpJnxxMap.put("ABS_PDF_PATH", srcFolder);

                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql, tmpJnxxMap)))
                {
                    bRet = true;
                }
                else {
                    logger.info("执行语句失败!!!");
                }
            }
            else
            {
                logger.info("下载文件失败!!!");
            }
        }
        else
        {
            logger.info("文档打开失败了!aj_code:" + ajCode + ";jnxx_no:" + jnxxNo + ";;;" + clientUtil.getMessage());
        }

        clientUtil.closeDocument();
        clientUtil.disConnectServer();

        return bRet;
    }

    public static boolean downloadSignFile(DBExecuteTranInterface dbTran, String ajCodeRandStr, String ajCode, String jnxxNo, String pdfName)
    {
        boolean bRet = false;

        docClient clientUtil = StrCutUtil.getDocClient();
        System.out.println("clientUtil1:");
        if (clientUtil == null)
        {
            System.out.println("文档服务器连接失败");
            return false;
        }
        System.out.println("clientUtil2:");

        System.out.println("临时存放文件夹:" + ajCodeRandStr);
        clientUtil.setLocalDirectory(ajCodeRandStr);

        if (clientUtil.openDocument(ajCode, jnxxNo, 1))
        {
            String selectFileSql = "SELECT FILE_NAME,FILE_DESC,PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND FILE_DESC='" + pdfName + "' ";

            Map pageMap = DBExecuteMgr.getSelectSQLFieldMap(selectFileSql);
            System.out.println("临时存放文件夹:" + pageMap.size());
            String fileName = (String)pageMap.get("FILE_DESC");
            String pageNo = (String)pageMap.get("PAGE_NO");
            System.out.println("fileName:" + fileName);
            System.out.println("pageNo:" + pageNo);

            if (clientUtil.loadFile(BasicNumberUtil.getNumber(pageNo), fileName))
            {
                bRet = true;
            }
        }

        clientUtil.closeDocument();
        clientUtil.disConnectServer();

        return bRet;
    }

    public static boolean downloadSingleFile(Map singleDownMap, String classPath, String ajCode, String jnxxNo, String oldPdfName)
    {
        boolean bRet = false;

        docClient clientUtil = StrCutUtil.getDocClient();
        System.out.println("downloadSingleFile:");
        if (clientUtil == null)
        {
            System.out.println("文档服务器连接失败");
            return false;
        }
        System.out.println("downloadSingleFile:clientUtil Not Null");
        String ajCodeSingleStr = ajCode + "single" + BasicStringUtil.getRandomString(4);

        String srcFolder = BasicFileUtil.getMakeFilePath(classPath, "temp", ajCodeSingleStr);

        System.out.println("临时存放文件夹:" + srcFolder);
        clientUtil.setLocalDirectory(srcFolder);

        if (clientUtil.openDocument(ajCode, jnxxNo, 1))
        {
            String selectFileSql = "SELECT FILE_NAME,FILE_DESC,PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND FILE_DESC='" + oldPdfName + "' ";
            System.out.println("selectFileSql:" + selectFileSql);
            Map pageMap = DBExecuteMgr.getSelectSQLFieldMap(selectFileSql);
            System.out.println("pageMap:" + pageMap.size());
            System.out.println("临时存放文件夹:" + pageMap.size());
            String fileName = (String)pageMap.get("FILE_DESC");
            String pageNo = (String)pageMap.get("PAGE_NO");
            System.out.println("fileName:" + fileName);
            System.out.println("pageNo:" + pageNo);

            if (clientUtil.loadFile(BasicNumberUtil.getNumber(pageNo), fileName))
            {
                singleDownMap.put("DOWN_PATH", BasicFileUtil.getMakeFilePath(ajCodeSingleStr, fileName));

                bRet = true;
            }
        }

        clientUtil.closeDocument();
        clientUtil.disConnectServer();

        return bRet;
    }

    public static boolean getnewPosition(Map oldPosiMap, int signedCount, String nextWidth)
    {
        boolean bRet = false;

        String nextX = nextWidth;

        String signLeft = (String)oldPosiMap.get("Sign_Left");
        String signBottom = (String)oldPosiMap.get("Sign_Bottom");
        String signRight = (String)oldPosiMap.get("Sign_Right");
        String signTop = (String)oldPosiMap.get("Sign_Top");
        String pdfPage = (String)oldPosiMap.get("Pdfpage");

        String signStr = "";

        if (BasicStringUtil.isNotNullString(signLeft, signBottom, signRight, signTop))
        {
            String newSignLeft = signLeft + "+" + String.valueOf(signedCount) + "*(" + nextX + "+" + "(" + signRight + "-" + signLeft + "))";
            String newSignRight = signRight + "+" + String.valueOf(signedCount) + "*(" + nextX + "+" + "(" + signRight + "-" + signLeft + "))";

            logger.info("newSignLeft:" + newSignLeft);
            logger.info("newSignRight:" + newSignRight);

            newSignLeft = BasicStringCalUtil.computeString(newSignLeft);
            newSignRight = BasicStringCalUtil.computeString(newSignRight);

            logger.info("newSignLeft:" + newSignLeft);
            logger.info("newSignRight:" + newSignRight);

            signStr = "Sign_Left=" + newSignLeft + ";Sign_Bottom=" + signBottom + ";Sign_Right=" + newSignRight + ";Sign_Top=" + signTop + ";Pdfpage=" + pdfPage;
            logger.info("signStr:" + signStr);
            if (BasicStringUtil.isNotNullString(signStr))
            {
                oldPosiMap.put("signStr", signStr);

                bRet = true;
            }
        }

        return bRet;
    }

    public static boolean getnewPositionByKw(Map oldPosiMap, int signedCount, String nextWidth)
    {
        boolean bRet = false;

        String Keyword = (String)oldPosiMap.get("Keyword");
        String KeywordIndex = (String)oldPosiMap.get("KeywordIndex");
        String XOffset = (String)oldPosiMap.get("XOffset");
        String YOffset = (String)oldPosiMap.get("YOffset");
        String Width = (String)oldPosiMap.get("Width");
        String Height = (String)oldPosiMap.get("Height");

        String signStr = "";

        if (BasicStringUtil.isNotNullString(KeywordIndex, XOffset, YOffset, Width, Height))
        {
            String newSignLeft = XOffset + "+" + String.valueOf(signedCount) + "*(" + nextWidth + "+" + "(" + XOffset + "+" + Width + "))";

            System.out.println("newSignLeft:" + newSignLeft);

            newSignLeft = BasicStringCalUtil.computeString(newSignLeft);

            System.out.println("newSignLeft:" + newSignLeft);

            signStr = "Keyword=" + Keyword + ";KeywordIndex=" + KeywordIndex + ";XOffset=" + newSignLeft + ";YOffset=" + YOffset + ";Width=" + Width + ";Height=" + Height;

            if (BasicStringUtil.isNotNullString(signStr))
            {
                oldPosiMap.put("signStr", signStr);

                bRet = true;
            }
        }

        return bRet;
    }

    public static boolean getSignPosition(DBExecuteTranInterface dbTran, Map uuidMap, String ajCode, String jnxxNo)
    {
        boolean bRet = false;

        logger.info("ajCode:" + ajCode + "---jnxxNo:" + jnxxNo);

        String relationName = (String)uuidMap.get("RELATION_NAME");

        logger.info("rsmemory.json.bjca.GetSignPdfAction.getSignPosition.relationName:" + relationName);

        String selSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND SIGN_FLAG=1 AND RELATION_NAME='" + relationName + "'";
        logger.info("99999999999999999999999999999" + selSql);

        String getSql = "SELECT ITEM_ORDER FROM COMBINE_RELATION_POSITION WHERE RELATION_NAME='{:RELATION_NAME}'  AND SIGN_PDF_ID='" + jnxxNo + "'";

        String posiSql = "SELECT SIGN_POSITION,IMAGE_HEIGHT_WIDTH,PAGE_NUMBER,NEXT_WIDTH FROM COMBINE_PERSON_POSITION WHERE SIGN_PDF_ID='" + jnxxNo + "' AND ITEM_ORDER={:ITEM_ORDER}";

        Map relationMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getSql, uuidMap));
        logger.info("relationMap:" + relationMap.toString());

        if (relationMap.size() > 0)
        {
            Map signedPersonMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(posiSql, relationMap));
            logger.info("signedPersonMap:" + signedPersonMap);
            if (signedPersonMap.size() > 0)
            {
                String posiStr = (String)signedPersonMap.get("SIGN_POSITION");
                String nextWidth = (String)signedPersonMap.get("NEXT_WIDTH");
                logger.info("posiStr:" + posiStr + "nextWidth:" + nextWidth);
                int signedCount = dbTran.getRowCount(BasicParamString.getParseString(selSql, relationMap));
                logger.info("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&" + signedCount);
                Map oldPosiMap = BasicStringUtil.getParseMapString(posiStr);
                logger.info("oldPosiMap:" + oldPosiMap);

                if (oldPosiMap.size() > 0)
                {
                    if (getnewPosition(oldPosiMap, signedCount, nextWidth))
                    {
                        uuidMap.put("signStr", oldPosiMap.get("signStr"));
                        uuidMap.putAll(signedPersonMap);
                        bRet = true;
                    }
                }
            }
        }

        return bRet;
    }

    public static boolean getSignPositionByKw(DBExecuteTranInterface dbTran, Map uuidMap, String ajCode, String jnxxNo)
    {
        boolean bRet = false;

        String relationName = (String)uuidMap.get("RELATION_NAME");

        System.out.println("rsmemory.json.bjca.GetSignPdfAction.getSignPosition.relationName:" + relationName);

        String selSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND SIGN_FLAG=1 AND RELATION_NAME='" + relationName + "'";
        System.out.println("99999999999999999999999999999" + selSql);

        String getSql = "SELECT ITEM_ORDER FROM COMBINE_RELATION_POSITION WHERE RELATION_NAME='{:RELATION_NAME}'  AND SIGN_PDF_ID='" + jnxxNo + "'";

        String posiSql = "SELECT SIGN_POSITION,NEXT_WIDTH FROM COMBINE_KW_POSITION WHERE SIGN_PDF_ID='" + jnxxNo + "' AND ITEM_ORDER={:ITEM_ORDER}";

        Map relationMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getSql, uuidMap));
        System.out.println("relationMap:" + relationMap.toString());

        if (relationMap.size() > 0)
        {
            Map signedPersonMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(posiSql, relationMap));

            if (signedPersonMap.size() > 0)
            {
                String posiStr = (String)signedPersonMap.get("SIGN_POSITION");
                String nextWidth = (String)signedPersonMap.get("NEXT_WIDTH");

                int signedCount = dbTran.getRowCount(BasicParamString.getParseString(selSql, relationMap));
                System.out.println("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&" + signedCount);
                Map oldPosiMap = BasicStringUtil.getParseMapString(posiStr);

                if (oldPosiMap.size() > 0)
                {
                    if (getnewPositionByKw(oldPosiMap, signedCount, nextWidth))
                    {
                        uuidMap.put("signStr", oldPosiMap.get("signStr"));
                        uuidMap.putAll(signedPersonMap);
                        bRet = true;
                    }
                }
            }
        }

        return bRet;
    }
}