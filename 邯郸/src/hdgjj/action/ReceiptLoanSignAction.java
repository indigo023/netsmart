package hdgjj.action;

import UserMgr.LoginUtil;
import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import util.CATools;
import util.DocumentUtil;
import util.linkHelpUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 *   邯郸二期回单固化接口
 *
 */
public class ReceiptLoanSignAction implements AjaxJsonInterface {


    private static final Logger logger = Logger.getLogger(ReceiptLoanSignAction.class.getName());
    private static final  String JnxxTile="业务回单";
    private static final  String SignFlag="1";
    private static final  String CAFlag="1";

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest httpServletRequest, RSMemoryMgr rsMemoryMgr) {

        boolean flag=false;

        //跨域请求需要添加
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        //获取访问请求链接
        String queryString = httpServletRequest.getQueryString();
        //连接数据库
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr(ReceiptLoanSignAction.class.getName());
        cnfDBExecuteTranMgr cnfDBExecuteTranMgr=new cnfDBExecuteTranMgr(ReceiptLoanSignAction.class.getName(),"ntgjj");
        String url = "";

        //设置返回resultMap
        Map resultMap = new HashMap();
        Map dataMap=new HashMap<String, String>();

        Map parseMapString = BasicStringUtil.getParseMapString(queryString, "&");

        String field01= linkHelpUtil.getValueByUpperKey(parseMapString, "field01");
        logger.info("FIELD01 ---:"+field01);
        String businessCode= linkHelpUtil.getValueByUpperKey(parseMapString, "business_code");
        logger.info("businessCode ---:"+businessCode);
        String fileType= linkHelpUtil.getValueByUpperKey(parseMapString, "file_type");
        logger.info("fileType ---:"+fileType);
        String flowCode= linkHelpUtil.getValueByUpperKey(parseMapString, "flow_code");
        logger.info("flowCode ---:"+flowCode);
        String signFlag= linkHelpUtil.getValueByUpperKey(parseMapString, "sign_flag");
        logger.info("signFlag ---:"+signFlag);
        String caFLag= linkHelpUtil.getValueByUpperKey(parseMapString, "ca_flag");
        logger.info("caFLag ---:"+caFLag);

        dataMap.put("FIELD01",field01);
        dataMap.put("BUSINESS_CODE",businessCode);
        dataMap.put("FILE_TYPE",fileType);
        dataMap.put("FLOW_CODE",flowCode);
        dataMap.put("SIGN_FLAG",signFlag);
        dataMap.put("CA_FLAG",caFLag);

        new LoginUtil().AutoLogin(httpServletRequest, "libo", true);

        if (uploadCaFile(dbExecuteTranMgr,cnfDBExecuteTranMgr,dataMap,resultMap)){
            if (SignFlag.equals(signFlag)){
                logger.info("该文件需要签字，开始签字");
                flag = true;
                url = "/hebca/receiptCa.jsp?action=queryPdfInfo&business_code=" + businessCode + "&ajCode=" + dataMap.get("AJ_CODE") + "&jnxxNo=" + dataMap.get("JNXX_NO") + "&field01=" + field01 + "&flow_code=" + flowCode + "&ca_flag=" + caFLag+"&file_type=" + fileType;
                System.out.println("url:" + url);
                try {
                    ajaxJsonActionItem.response.sendRedirect(url);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }else{
                logger.info("该文件不需要签字");
                flag = true;
                String serverAddr = "http://" + httpServletRequest.getLocalAddr() + ":" + httpServletRequest.getLocalPort();//获取本机地址+端口
                url = serverAddr+"//"+(String) dataMap.get("FILEPATH");
                System.out.println("url:" + url);
                resultMap.put("code", "1");
                resultMap.put("message", "固化成功!");
                resultMap.put("url",url);
            }

        }else {
            flag=false;
            System.out.println("固化文件上传失败");
        }

        ajaxJsonActionItem.response.setCharacterEncoding("UTF-8");
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        return flag;
    }

    // 查询固化数据
    public Map getPdfInfo(DBExecuteTranMgr dbTranMgr,cnfDBExecuteTranMgr cnfTranMgr, Map dataMap)
    {

        boolean rebt=false;

        String pdfTable = ((String) dataMap.get("FILE_TYPE")).toUpperCase();

        String selectSql="SELECT * FROM WZ_DA_PDF WHERE FIELD01='{:FIELD01}' AND BUSINESS_CODE='{:BUSINESS_CODE}' AND FILE_TYPE='{:FILE_TYPE}'";
        //判断固化的pdf是否存在需要固化的明细数据
        String mxSql="SELECT * FROM PDFMX_INFO WHERE TABLENAME='"+pdfTable+"'";

        String delSql="DELETE  FROM WZ_DA_PDF WHERE FIELD01='{:FIELD01}' AND BUSINESS_CODE='{:BUSINESS_CODE}' AND FILE_TYPE='{:FILE_TYPE}'";
        String delMXSql="DELETE  FROM "+pdfTable+"_MX WHERE FIELD01='{:FIELD01}' AND BUSINESS_CODE='{:BUSINESS_CODE}'";

        if (dbTranMgr.isExistsData(BasicParamString.getParseString(selectSql,dataMap))){
            System.out.println("存在这笔数据，将数据删除更新");
            System.out.println("mxsql  :"+BasicParamString.getParseString(mxSql,dataMap));
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(delSql,dataMap))&&dbTranMgr.isExistsData(BasicParamString.getParseString(mxSql,dataMap))){
                System.out.println("delMXSql   :"+BasicParamString.getParseString(delMXSql,dataMap));
                rebt=dbTranMgr.ExecuteUpdateSQL(BasicParamString.getParseString(delMXSql,dataMap))>0;
                logger.info("flag ====="+rebt);
            }else {
                logger.info("该业务没有浮动信息表格数据固化");
                rebt=true;
            }
        }else{
            rebt=true;
        }

        if (rebt){
            System.out.println(BasicParamString.getParseString(selectSql,dataMap));

            return cnfTranMgr.getSelectSQLFieldMap(BasicParamString.getParseString(selectSql,dataMap));
        }
       return null;
    }

    // 添加固化数据
    public boolean addPdfInfo(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfTranMgr, Map pdfInfo, Map<String, String> dataMap)
    {
        boolean flag = false;



        String dataType = "";
        String columnName = "";

        DbFieldSqlUtil dbField = new DbFieldSqlUtil("WZ_DA_PDF");

        Map fieldMap = dbTran.ExecuteSelectAllSQL("SELECT COLUMN_NAME,DATA_TYPE FROM USER_TAB_COLUMNS WHERE TABLE_NAME='WZ_DA_PDF' ORDER BY TO_NUMBER(COLUMN_ID)");
        Map tmpMap = null;
        for (int i = 1; i < fieldMap.size(); i++)
        {
            tmpMap = (Map) fieldMap.get(String.valueOf(i));

            dataType = (String) tmpMap.get("DATA_TYPE");
            columnName = (String) tmpMap.get("COLUMN_NAME");

            if ("NUMBER".equalsIgnoreCase(dataType) || "INTEGER".equalsIgnoreCase(dataType))
            {
                dbField.addInsertField(new DbField(columnName, (String) pdfInfo.get(columnName), "NUMBER"));
            }
            else if ("DATE".equalsIgnoreCase(dataType))
            {
                dbField.addInsertField(new DbField(columnName, "TO_DATE('" + pdfInfo.get(columnName) + "','YYYY-MM-DD hh24:mi:ss')", "NUMBER"));
            }
            else if ("VARCHAR2".equalsIgnoreCase(dataType) || "CHAR".equalsIgnoreCase(dataType))
            {
                dbField.addInsertField(new DbField(columnName, (String) pdfInfo.get(columnName)));
            }
        }

        logger.info(dbField.getInsertSql());

        if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql()))
        {
            String tableName = dataMap.get("FILE_TYPE").toUpperCase();
            //判断固化的pdf是否存在需要固化的明细数据
            String mxSql="SELECT * FROM PDFMX_INFO WHERE TABLENAME='"+tableName+"'";

            if (dbTran.isExistsData(mxSql))
            {
                tableName = tableName + "_MX";

                fieldMap = dbTran.ExecuteSelectAllSQL("SELECT COLUMN_NAME,DATA_TYPE FROM USER_TAB_COLUMNS WHERE TABLE_NAME='" + tableName + "' ORDER BY TO_NUMBER(COLUMN_ID)");

                Map mxMap = cnfTranMgr.ExecuteSelectAllSQL(BasicParamString.getParseString("SELECT * FROM " + tableName + " WHERE FIELD01='{:FIELD01}' AND BUSINESS_CODE='{:BUSINESS_CODE}' AND FILE_TYPE='{:FILE_TYPE}'", dataMap));
                Map mxTmpMap = null;
                for (int i = 1; i < mxMap.size(); i++)
                {
                    mxTmpMap = (Map) mxMap.get(String.valueOf(i));

                    dbField = new DbFieldSqlUtil(tableName);

                    for (int j = 1; j < fieldMap.size(); j++)
                    {
                        tmpMap = (Map) fieldMap.get(String.valueOf(j));

                        dataType = (String) tmpMap.get("DATA_TYPE");
                        columnName = (String) tmpMap.get("COLUMN_NAME");

                        if ("NUMBER".equalsIgnoreCase(dataType) || "INTEGER".equalsIgnoreCase(dataType))
                        {
                            dbField.addInsertField(new DbField(columnName, (String) mxTmpMap.get(columnName), "NUMBER"));
                        }
                        else if ("DATE".equalsIgnoreCase(dataType))
                        {
                            dbField.addInsertField(new DbField(columnName, "TO_DATE('" + mxTmpMap.get(columnName) + "','YYYY-MM-DD hh24:mi:ss')", "NUMBER"));
                        }
                        else if ("VARCHAR2".equalsIgnoreCase(dataType) || "CHAR".equalsIgnoreCase(dataType))
                        {
                            dbField.addInsertField(new DbField(columnName, (String) mxTmpMap.get(columnName)));
                        }
                    }

                    logger.info(dbField.getInsertSql());

                    if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql()))
                    {
                        flag = true;
                    }
                    else
                    {
                        flag = false;
                        break;
                    }
                }
            }
            else
            {
                flag = true;
            }
        }

        return flag;
    }

    //上传固化的文件
    public boolean uploadCaFile(DBExecuteTranMgr dbTranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map<String, String> dataMap,Map resultMap)
    {

        boolean bRet = false;

        if (DocumentUtil.getAjType(dbTranMgr,dataMap,resultMap))
        {
            String ajType = dataMap.get("AJ_TYPE");

            String jnxxNo=dbTranMgr.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE FILE_TYPE='"+dataMap.get("FILE_TYPE")+"' AND AJ_TYPE='"+ajType+"'");
            dataMap.put("JNXX_NO",jnxxNo);
            logger.info("获取的jnxxNo参数为-------------------jnxxno:" + jnxxNo);

            String ajCode = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + (String)dataMap.get("FIELD01") + "' AND AJ_TYPE='" + ajType + "'");
            dataMap.put("AJ_CODE", ajCode);

            Map pdfInfo = getPdfInfo(dbTranMgr,cnfTranMgr, dataMap);

            if (pdfInfo != null && pdfInfo.size() > 0)
            {
                if (dbTranMgr.beginTran(ReceiptLoanSignAction.class.getName()))
                {
                    if (addJnxxInfo(dbTranMgr,dataMap, ajCode, jnxxNo))
                    {
                        if (addPdfInfo(dbTranMgr, cnfTranMgr, pdfInfo, dataMap))
                        {
                            bRet = true;
                        }
                        else
                        {
                            resultMap.put("code", "0");
                            resultMap.put("message", "添加固化信息失败!");
                            logger.info("添加固化信息失败!");
                            bRet = false;
                        }
                    }
                    else
                    {
                        resultMap.put("code", "0");
                        resultMap.put("message", "添加固化目录失败!");
                        logger.info("添加固化目录失败!");
                        bRet = false;
                    }
                }

                if (bRet)
                {
                    dbTranMgr.commitTran();

                    System.out.println("数据插入完成--提交");

                    String fileName = BasicDateUtil.getCurrentDateSeriesString() + ".pdf";
                    String filePath = BasicFileUtil.getMakeStandardFilePath(DocumentUtil.getRootPath(), "temp", ajCode, fileName);

                    if (!BasicFileUtil.isExistFolder(BasicFileUtil.getFileParent(filePath)))
                    {
                        BasicFileUtil.makeDirectory(BasicFileUtil.getFileParent(filePath));
                    }

                    System.out.println("filePath:" + filePath);

                    filePath = makePdfFile(dataMap, dataMap.get("FILE_TYPE"), filePath);
                    String ajBranch = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

                    if (!dataMap.get("SIGN_FLAG").equals(SignFlag)&&dataMap.get("CA_FLAG").equals(CAFlag)){
                        String outPdfPath = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", BasicStringUtil.getRandomTimeString(4) + ".pdf");
                        if (CATools.PdfTextSignAndSeal(dbTranMgr,dataMap.get("JNXX_NO"),dataMap.get("FLOW_CODE"),ajBranch,filePath, outPdfPath)){
                            filePath=outPdfPath;
                        }
                    }

                    if (BasicStringUtil.isNotNullString(filePath) && BasicFileUtil.isExistFile(filePath) && BasicFileUtil.getFileSize(filePath) > 0)
                    {
                        if (insertFile(dbTranMgr, filePath, ajCode, jnxxNo))
                        {
                            dataMap.put("FILEPATH",filePath);
                            resultMap.put("code", String.valueOf(1));
                            resultMap.put("AJ_CODE", ajCode);
                            resultMap.put("message", "操作成功!");
                        }
                    }
                    else
                    {
                        System.out.println("签字文件获取失败！");
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "签字文件获取失败!");
                    }
                }
                else
                {
                    dbTranMgr.roolbackTran();
                }
            }else {
                System.out.println("签字固化数据获取失败！");
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "字固化数据获取失败！");
            }
        }
        else
        {
            bRet=false;
            logger.info("该业务类型未配置");
        }

        return bRet;
    }
    // 固化
    public String makePdfFile(Map flzlGdMap, String fileCode, String filePath)
    {
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(fileCode);
        File outFile = new File(filePath);

        boolean bRet = tmpField.writePdfTemplateFile(outFile, flzlGdMap);

        if (bRet)
        {
            return filePath;
        }

        return "";
    }

    // 上传签字文件
    public boolean insertFile(DBExecuteTranMgr dbTran, String makePdfFile, String ajCode, String jnxxNo)
    {
        boolean bRet = false;

        docClient client = DocumentUtil.getDocClient();

        if (client == null)
        {
            System.out.println("文档服务器连接失败");
            return false;
        }

        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";

        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND FILE_NUM > 0"))
        {
            if (client.cleanDocument(ajCode, jnxxNo))
            {
                System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNo + "  成功！");
                bRet = true;
            }
            else
            {
                System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNo + "  失败！" + client.getMessage());
                bRet = false;
            }
        }
        else
        {
            bRet = true;
        }

        if ((bRet) && (client.openDocument(ajCode, jnxxNo, 1)))
        {
            client.setFileDesc(pdfName3);
            if (client.appendFile(makePdfFile))
            {
                bRet = true;
                System.out.println("文件上传成功！");
            }
            else
            {
                System.out.println("文件上传失败！" + client.getMessage());
                bRet = false;
            }
        }
        else
        {
            System.out.println("打开文档失败！" + client.getMessage());
            bRet = false;
        }

        client.closeDocument();
        client.disConnectServer();

        return bRet;
    }

    /**
      添加目录信息
     */
    private boolean addJnxxInfo(DBExecuteTranMgr dbTran, Map dataMap, String ajCode, String jnxxNo)
    {
        boolean bRet = false;

        Map ajxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString("SELECT AJ_CODE,AJ_YEAR,AJ_DATE AS JNXX_DATE,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='{:AJ_CODE}'", dataMap));
        Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT ID JNXX_NO,NAME JNXX_TITLE,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);

        // 按照配置目录添加数据
        if (dbTran.isExistsData(BasicParamString.getParseString("SELECT JNXX_NO FROM  WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}", fieldMap, ajxxMap)))
        {
            bRet = true;
        }
        else
        {
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("");

            dbField.addInsertField(new DbField("AJ_CODE", (String) ajxxMap.get("AJ_CODE")));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String) ajxxMap.get("JNXX_DATE")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) ajxxMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("JNXX_NO", (String) fieldMap.get("JNXX_NO")));
            dbField.addInsertField(new DbField("JNXX_TITLE", (String) fieldMap.get("JNXX_TITLE")));
            dbField.addInsertField(new DbField("ITEM_ORDER", (String) fieldMap.get("ITEM_ORDER")));

            if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql()))
            {
                logger.info("案卷[" + ajCode + "]目录插入成功");
                bRet = true;
            }
            else
            {
                bRet = false;
                logger.info("添加回单目录失败");
                System.out.println("添加回单目录失败！" + dbField.getInsertSql());
            }
        }

        return bRet;
    }

}
