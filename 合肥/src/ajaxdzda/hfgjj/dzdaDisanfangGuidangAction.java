package ajaxdzda.hfgjj;

import basic.BasicDateUtil;
import basic.BasicEndecrypt;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.javaclient.docClient;
import hfgjj.webservice.util.BusinessUtil;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdfoperator.MergeToPdf;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class dzdaDisanfangGuidangAction
        implements AjaxJsonInterface {
    private static Logger logger = Logger.getLogger("ajaxdzda.hfgjj.dzdaDisanfangGuidangAction");

    private final String fileType = "shujuliuhen";
    private final String newBusinessCode = "TEMP_LIUHEN";

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr("ajaxdzda.hfgjj.dzdaDisanfangGuidangAction");
        actionItem.response.setHeader("Content-type", "text/html;charset=UTF-8");
        actionItem.response.setCharacterEncoding("UTF-8");

        Map resultMap = new HashMap();
        String field01 = request.getParameter("field01");
        String business_code = request.getParameter("business_code");
        String aj_branch = request.getParameter("aj_branch");
        request.getParameter("user_code");
        String data = request.getParameter("xml_data");


        String newField01 = business_code + "-" + field01;
        String newAjType = dbExecuteTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + newBusinessCode + "')");

        cleanLiuHen(newAjType, newField01, dbExecuteTranMgr);

/*
        docAjxxJnxxCreateUtil sc = new docAjxxJnxxCreateUtil(dbExecuteTranMgr);//--------可以去掉
*/
        if (createTempAJ(aj_branch, newField01, newBusinessCode, dbExecuteTranMgr)) {
            logger.info("临时留痕档案创建成功");
            try {
                data = new String(URLDecoder.decode(data, "utf-8"));
            } catch (UnsupportedEncodingException e) {
                resultMap.put("code", Integer.valueOf(0));
                resultMap.put("message", "xml转码失败!");
                logger.info("xml转码失败");
                e.printStackTrace();
                actionItem.setAjaxReturnMap(resultMap);
                return true;
            }
            logger.info("----------------xmldata  :" + data);
            logger.info("----------------field01  :" + field01);
            logger.info("----------------business_code  :" + business_code);
            logger.info("----------------newbusiness_code  :" + newBusinessCode);

            if (BasicStringUtil.isNotNullString(field01, business_code, data)) {
                String xmlPath = BasicFileUtil.getMakeStandardFilePath(BusinessUtil.getRootTempPath(), BasicStringUtil.getRandomTimeString(4) + ".xml");  //--------------同其他，要改动
                boolean fileFromStringBASE64 = BasicEndecrypt.getFileFromStringBASE64(xmlPath, data);

                if (fileFromStringBASE64) {
                    SAXReader reader = new SAXReader();
                    Document document = null;
                    try {
                        document = reader.read(xmlPath);
                    } catch (DocumentException localDocumentException) {
                        resultMap.put("code", Integer.valueOf(0));
                        resultMap.put("message", "读取xml配置失败!");
                        logger.info("读取xml配置文件失败");
                        actionItem.setAjaxReturnMap(resultMap);
                        return true;
                    }

                    String ajType = BusinessUtil.getAjTypeByBusiness(newBusinessCode); // ---------基类

                    String ajCode = BusinessUtil.getAjCode(ajType, newField01, aj_branch);//-------基类

                    String jnxxNo = dbExecuteTranMgr.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE ='" + ajType + "' AND FILE_TYPE ='" + fileType + "'"); // --------这个条件 shujuliuhen  ，作为常量，放在最外面。 放在里面，不便于阅读，不知道有这么一个定值。
                    logger.info("--------" + ajType);
                    logger.info("jnxxno-----" + jnxxNo);

                    String haveLiuhen = "select aj_code from  where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo;

                   /* String createJnxx = "insert into (aj_code,JNXX_NO,ITEM_ORDER,AJ_YEAR," +
                            "AJ_TYPE,AJ_BRANCH,JNXX_TITLE,JNXX_PAPER,JNXX_PAGES,JNXX_PAGESNO,FILE_NUM," +
                            "DOC_SIZE,SVR_CODE,VOLUME_ID,DOC_FLAG,IMAGE_FLAG,PROCESS_FLAG,MODIFY_FLAG," +
                            "SHARE_JNXX_NO,SHARE_FILE_NUM,SHARE_USE_FLAG,SHARE_OWNER_FLAG,SHARE_INIT_FLAG) " +
                            "values ('" + ajCode + "'," + jnxxNo + ",99,'" + getSysYear() + "','" + ajType + "'," +
                            "'" + aj_branch + "','留痕目录',1,1,0,0,0,0,0,0,1,0,0,0,0,0,0,0)";  //--------改成sql帮助类。*/


                    String sysYear = BusinessUtil.getSysYear();
                    DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE");

                    String jnxxTitle = dbExecuteTranMgr.getFirstSQLFieldValue("SELECT MAX(NAME) FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE= '" + ajType + "'");

                    dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                    dbField.addInsertField(new DbField("JNXX_NO", jnxxNo, "NUMBER"));
                    dbField.addInsertField(new DbField("ITEM_ORDER", "200", "NUMBER"));
                    dbField.addInsertField(new DbField("AJ_YEAR", sysYear));
                    dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                    dbField.addInsertField(new DbField("AJ_BRANCH", aj_branch));
                    dbField.addInsertField(new DbField("JNXX_TITLE", jnxxTitle));
                    dbField.addInsertField(new DbField("JNXX_PAPER", "1", "NUMBER"));
                    dbField.addInsertField(new DbField("JNXX_PAGES", "1", "NUMBER"));
                    dbField.addInsertField(new DbField("JNXX_PAGESNO", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("FILE_NUM", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("DOC_SIZE", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("SVR_CODE", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("VOLUME_ID", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("DOC_FLAG", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("IMAGE_FLAG", "1", "NUMBER"));
                    dbField.addInsertField(new DbField("PROCESS_FLAG", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("MODIFY_FLAG", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("SHARE_JNXX_NO", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("SHARE_FILE_NUM", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("SHARE_USE_FLAG", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("SHARE_OWNER_FLAG", "0", "NUMBER"));
                    dbField.addInsertField(new DbField("SHARE_INIT_FLAG", "0", "NUMBER"));


                    String createJnxx = dbField.getInsertSql();

                    if (dbExecuteTranMgr.isNotExistsData(haveLiuhen)) {
                        if (dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(createJnxx)) {
                            logger.info("---------创建留痕目录成功！！！");
                            List pdfList = new ArrayList();
                            if (guHuaPdf(document, ajCode, resultMap, dbExecuteTranMgr, actionItem, pdfList)) {
                                logger.info("pdflist-----------------------------------" + pdfList.toString());
                                String fullPath = MergePdf(pdfList);
                                pdfList.add(fullPath);
                                logger.info(pdfList.toString());

                                int mode = 1;

                                docClient client = BusinessUtil.getServiceCon(); //---基类合并。
                                if (client != null) {
                                    if (appendFileNoDir(client, ajCode, jnxxNo, mode, fullPath)) {
                                        logger.info("------------------案卷目录上传文件成功！");
                                        resultMap.put("code", Integer.valueOf(1));
                                        resultMap.put("message", "固化凭证成功!");

                                        if (delTempFile(pdfList)) {
                                            logger.info("临时文件删除成功！");
                                        } else {
                                            logger.info("临时文件删除失败！");
                                        }

                                    } else {

                                        //--------这里必须要改。文档服务都没关闭，就return出去了。这个返回必须删掉撤走。
                                        logger.info("------------------案卷目录上传文件失败！");
                                        resultMap.put("code", Integer.valueOf(0));
                                        resultMap.put("message", "固化凭证失败!");
                                        /*actionItem.setAjaxReturnMap(resultMap);
                                        return true;*/
                                    }
                                    client.disConnectServer();
                                } else {
                                    resultMap.put("code", Integer.valueOf(0));
                                    resultMap.put("message", "固化凭证失败!");
                                    logger.info("----------文档服务连接失败！" + client.getMessage());
                                   /* actionItem.setAjaxReturnMap(resultMap);
                                    return true;*/
                                }

                            } else {
                                resultMap.put("code", Integer.valueOf(0));
                                resultMap.put("message", "固化PDF失败!");
                                logger.info("----------固化PDF失败！");
//                                logger.info("抵押权证信息！");
                               /* actionItem.setAjaxReturnMap(resultMap);
                                return true;*/
                            }
                        } else {
                            resultMap.put("code", Integer.valueOf(0));
                            resultMap.put("message", "创建留痕目录失败!");
                            logger.error("---------创建留痕目录失败！！！sql语句---" + createJnxx);
                            /*actionItem.setAjaxReturnMap(resultMap);
                            return true;*/
                        }
                    } else {
                        logger.info("---------留痕目录已存在！！！");
                        resultMap.put("code", Integer.valueOf(0));
                        resultMap.put("message", "留痕目录已存在!");
                    }
                } else {
                    resultMap.put("code", Integer.valueOf(0));
                    resultMap.put("message", "生成xml临时文件失败!");
                    logger.info("生成xml临时文件失败！");
                    logger.info("----------生成xml临时文件失败");
                   /* actionItem.setAjaxReturnMap(resultMap);
                    return true;*/
                }
            } else {
                resultMap.put("code", Integer.valueOf(0));
                resultMap.put("message", "固化凭证参数为空!");
                logger.info("固化凭证参数为空！");
                logger.info("----------固化凭证参数为空");
               /* actionItem.setAjaxReturnMap(resultMap);
                return true;*/
            }
        } else {
            logger.info("临时留痕档案创建失败");
/*
            logger.info("-----" + sc.getMessage());
*/
            resultMap.put("code", Integer.valueOf(0));
            resultMap.put("message", "固化凭证参数为空!");
        }

        actionItem.setAjaxReturnMap(resultMap);
        return true;
    }

    /*public static String getAjTypeByBusiness(String business_code)
    {
        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + business_code + "')";
        String ajType = dbExecuteTranMgr.getFirstSQLFieldValue(getAjTypeSql);
        if (BasicStringUtil.isNotNullString(ajType)) {
            return ajType;
        }
        return null;
    }

    public static String getAjCode(String ajType, String field01, String aj_branch) {
        String getAjCodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'AND AJ_TYPE = '" + ajType + "' AND AJ_BRANCH ='"+aj_branch+"'";
        String ajCode = dbExecuteTranMgr.getFirstSQLFieldValue(getAjCodeSql);
        if (BasicStringUtil.isNotNullString(ajCode)) {
            return ajCode;
        }
        return null;
    }*/

    /*public static docClient getServiceCon() {
        String ip = systemConfigMgr.getConfigString("svrAddr");
        int port = Integer.parseInt(systemConfigMgr.getConfigString("svrPort"));
        String name = systemConfigMgr.getConfigString("svrUser");
        String passwd = systemConfigMgr.getConfigString("svrPassword");
        docClient client = new docClient();

        if (client.connectServer(ip, port, name, passwd)) {
            return client;
        }
        return null;
    }*/

    public static boolean appendFileNoDir(docClient client, String ajCode, String jnxxNo, int mode, String fullPath) {
        boolean flag = false;
        if (client.openDocument(ajCode, jnxxNo, mode)) {
            if (client.appendFile(fullPath)) {
                logger.info("文件上传成功！");
                flag = true;
            } else {
                logger.info("文件上传失败！" + client.getMessage());
            }

            client.closeDocument();
        } else {
            logger.info("打开案卷失败！" + client.getMessage());

        }

        return flag;
    }

    //--参照群里PDF合并，进行修改替换。
    public static String MergePdf(List pdfList) {
/*
        PDFMergerUtility mergePdf = new PDFMergerUtility();
*/

        MergeToPdf pdfUtil = new MergeToPdf();

        String destinationFileName = BasicDateUtil.getCurrentDateString() + BasicStringUtil.getRandomTimeString(4) + ".pdf";

        String bothPath = BusinessUtil.getRootTempPath();
        /*File file3 = new File(bothPath);
        try {
            if (!file3.exists())
                file3.mkdirs();
        }
        catch (Exception e1) {
            e1.printStackTrace();
        }*/
        for (int i = 0; i < pdfList.size(); i++) {
/*
            mergePdf.addSource((String)pdfList.get(i));
*/
            pdfUtil.addPdfPath((String) pdfList.get(i));
        }

//        String fullPath = bothPath + File.separator + destinationFileName;
        String fullPath = BasicFileUtil.getMakeStandardFilePath(bothPath, destinationFileName);
//        pdfUtil.setDestinationFileName(fullPath);

        pdfUtil.mergePdfFile(fullPath);
//        try
//        {
//            try {
//                mergePdf.mergeDocuments();
//                logger.info("pdf文件合并成功");
//            }
//            catch (IOException e) {
//                e.printStackTrace();
//            }
//        } catch (COSVisitorException e) {
//            e.printStackTrace();
//        }

        return fullPath;
    }

    public boolean delTempFile(List pdfList) {
        boolean res = false;
        for (int i = 0; i < pdfList.size(); i++) {
            BasicFileUtil.deleteFile((String) pdfList.get(i));
            res = true;
        }

        return res;
    }

    /*public static String getSysYear()
    {
        Calendar date = Calendar.getInstance();
        String year = String.valueOf(date.get(1));
        return year;
    }*/

    /*public String getSysDate()
    {
        String dateNow = null;
        Date date = new Date();
        logger.info(date);
        SimpleDateFormat dateFormat = new SimpleDateFormat("YYYYMMdd");
        dateNow = dateFormat.format(date);
        return dateNow;
    }*/

    public void cleanLiuHen(String newAjType, String newField01, DBExecuteTranMgr dbExecuteTranMgr) {
        if (dbExecuteTranMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + newField01 + "'AND AJ_TYPE = '" + newAjType + "'")) {
            logger.info("该笔档案已经进行过留痕！");
            String newAjCode = dbExecuteTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + newField01 + "'AND AJ_TYPE = '" + newAjType + "'");
            if (dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL("update loan_main_ajxx SET field01 = field01 || '_bak' where aj_code = '" + newAjCode + "'")) {
                logger.info("清除上次留痕信息成功!!!");
            } else {
                logger.info("清除上次留痕信息失败!!!");
            }
        } else {
            logger.info("该笔档案未进行过留痕!!!");
        }
    }

    public boolean createTempAJ(String aj_branch, String newField01, String newBusinessCode, DBExecuteTranMgr dbExecuteTranMgr) {
        boolean isSuccess = false;
        Map ajMap = new HashMap();
        ajMap.put("AJ_DATE", BusinessUtil.getSysDate());
        ajMap.put("AJ_YEAR", BusinessUtil.getSysYear());
        ajMap.put("AJ_NAME", "临时第三方存放案卷");
        ajMap.put("AJ_BRANCH", aj_branch);
        ajMap.put("AJ_SCANBRANCH", aj_branch);
        ajMap.put("mode", "SCAN");
        ajMap.put("FIELD01", newField01);

        logger.info(ajMap.toString());

        docAjxxJnxxCreateUtil sc = new docAjxxJnxxCreateUtil(dbExecuteTranMgr);
        if (sc.createDocument(newBusinessCode, ajMap, null)) {
            isSuccess = true;
        }
        return isSuccess;
    }

    public boolean guHuaPdf(Document document, String ajCode, Map resultMap, DBExecuteTranMgr dbExecuteTranMgr, AjaxJsonActionItem actionItem, List pdfList) {
        boolean isSuccess = false;
        List flzlList = document.selectNodes("/flzlGD/data");

        int dataNum = 0;

        for (int j = 0; j < flzlList.size(); j++) {
            Element flzlElement = (Element) flzlList.get(j);
            String fileType = flzlElement.elementTextTrim("file_type");
            String tableName = fileType + "_INFO";

            String selSql = "select id from " + tableName + " where aj_code = '" + ajCode + "'";
            String delSql = "delete from " + tableName + " where aj_code = '" + ajCode + "'";
            logger.info("selSql---" + selSql);
            if (dbExecuteTranMgr.isExistsData(selSql)) {
                dbExecuteTranMgr.ExecuteUpdateSQL(delSql);
            } else {
                logger.info("--------留痕信息不存在！！！");
            }


            //----下面这些最好改成帮助类，另，如果必须要拼sql，那么需要把string改成StringBuffer，防止内存泄漏
            if (BasicStringUtil.isNotNullString(fileType)) {

                if (insertSqlData(ajCode, flzlElement, tableName, dbExecuteTranMgr)) {
                    Map ajcd = new HashMap();
                    ajcd.put("AJ_CODE", ajCode);
                    logger.info("ajCode-----------------" + ajCode);
                    String temppath = systemConfigMgr.getConfigString("downloadpath.path");  //------看看具体逻辑，看是否需要修改。
                    logger.info("temppath-----------------" + temppath);
                    String filename = ajCode + BasicStringUtil.getRandomTimeString(4) + ".pdf";
                    logger.info("fileType-----------------" + fileType);
                    PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(fileType);
                    File outFile = new File(BasicFileUtil.getMakeStandardFilePath(temppath, filename));//------改成standar....

                    if (tmpField.writePdfTemplateFile(outFile, ajcd)) {
                        String fullPath = BasicFileUtil.getMakeStandardFilePath(temppath, filename);//------改成standar....

                        pdfList.add(fullPath);
                        logger.info("------固化PDF成功,路径为：" + fullPath);

                        isSuccess = true;
                    } else {
                        logger.info("-------固化PDF失败！！！");
                        resultMap.put("code", "0");
                        resultMap.put("message", "固化PDF失败");
                    }
                } else {
                    logger.info("-------插入待固化失败到固化表中失败了!！！！");
                    resultMap.put("code", "0");
                    resultMap.put("message", "插入待固化失败到固化表中失败了");
                }

            } else {
                logger.info("-------xml中filetype为空！！！");
                resultMap.put("code", "0");
                resultMap.put("message", "ml中filetype为空");
            }
        }
        actionItem.setAjaxReturnMap(resultMap);
        return isSuccess;
    }


    private boolean insertSqlData(String ajCode, Element flzlElement, String tableName, DBExecuteTranMgr dbExecuteTranMgr) {
        boolean flag = false;
        int dataNum = Integer.parseInt(flzlElement.elementTextTrim("data_num"));
        Map resMap = new HashMap();
        resMap.put("aj_code", ajCode);
        String tempString = null;

//        for (int i = 1; i <= dataNum; i++) {
//            tempString = String.format("%02d", new Object[] { Integer.valueOf(i) });
//            resMap.put("data_" + tempString, flzlElement.elementTextTrim("data_" + tempString));
//        }
//        String sql01 = "insert into " + tableName + "(aj_code,";
//        for (int i = 1; i <= dataNum; i++) {
//            tempString = "data_" + String.format("%02d", new Object[] { Integer.valueOf(i) }) + ",";
//            sql01 = sql01 + tempString;
//        }

//        sql01 = sql01.substring(0, sql01.length() - 1);
//        sql01 = sql01 + ") values('{:aj_code}',";
//        for (int i = 1; i <= dataNum; i++) {
//            tempString = "'{:data_" + String.format("%02d", new Object[] { Integer.valueOf(i) }) + "}',";
//            sql01 = sql01 + tempString;
//        }


        DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName, "AJ_CODE");
        dbField.addInsertField(new DbField("AJ_CODE", ajCode));

        String id = dbExecuteTranMgr.getSequence("S_" + tableName);
        dbField.addInsertField(new DbField("ID", id));


        String colName = "";
        for (int i = 1; i <= dataNum; i++) {
            colName = "data_" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            dbField.addInsertField(new DbField(colName, flzlElement.elementTextTrim(colName)));
        }

        String insertSql = dbField.getInsertSql();
        logger.info("获取到的sql为:" + insertSql);


//        sql01 = sql01.substring(0, sql01.length() - 1);
//        sql01 = sql01 + ")";
//        sql01 = BasicParamString.getParseString(sql01, resMap);

        if (dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(insertSql)) {
            logger.info("------记录xml签名数据成功了");
            flag = true;
        } else {
            logger.info("-----进行数据库记录插入操作失败了，失败的sql为：" + insertSql);
        }
        return flag;
    }


}