package hdgjj.webservice;

import basic.*;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;
import util.ZipUtil;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class commitLetterAjxxJnxxLoanUpLoadServiceUtil
{
    Logger logger = Logger.getLogger(commitLetterAjxxJnxxLoanUpLoadServiceUtil.class.getName());
    String jnxxNo = "10000";
    String jnxxTitle = "承诺书";

    private boolean addJnxxInfo(DBExecuteTranInterface dbTran, Map dataMap, Map resultMap)
    {
        System.out.println("dataMap:" + dataMap);

        boolean bRet = false;

        String getAjxxSql = "SELECT AJ_CODE,AJ_YEAR,AJ_DATE AS JNXX_DATE,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='{:AJ_CODE}' ";
        String insJnxxSql1 = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:JNXX_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}')";
        String exiJnxxSql1 = "SELECT JNXX_NO FROM  WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";

        Map ajxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getAjxxSql, dataMap));
        if (ajxxMap.size() > 0) {
            if (dbTran.isExistsData(BasicParamString.getParseString(exiJnxxSql1, dataMap)))
            {
                bRet = true;
            }
            else
            {
                System.out.println(BasicParamString.getParseString(insJnxxSql1, dataMap, ajxxMap));
                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insJnxxSql1, dataMap, ajxxMap)))
                {
                    System.out.println("正常案卷[" + dataMap.get("AJ_CODE") + "]目录插入成功");
                    bRet = true;
                }
                else
                {
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", "添加目录失败！");
                    System.out.println("添加目录失败！");
                    bRet = false;
                }
            }
        }
        return bRet;
    }

    private boolean getAjType(DBExecuteTranMgr dbTran, Map dataMap, Map resultMap)
    {
        boolean flag = false;

        String docId = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}'", dataMap));
        if (BasicStringUtil.isNotNullString(docId))
        {
            String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=" + docId);
            if (BasicStringUtil.isNotNullString(ajType))
            {
                dataMap.put("AJ_TYPE", ajType);
                flag = true;
            }
            else
            {
                resultMap.put("code", String.valueOf(0));
                resultMap.put("msg", "该业务代码未配置！");
                System.out.println("2-该业务代码未配置！");
            }
        }
        else
        {
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "该业务代码未配置！");
            System.out.println("1-该业务代码未配置！");
        }
        return flag;
    }

    private docClient getDocClient()
    {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    private boolean insertFile(DBExecuteTranInterface dbTran, String makePdfFile, Map dataMap, Map resultMap)
    {
        boolean bRet = false;

        docClient client = getDocClient();

        String jnxxNum = (String)dataMap.get("JNXX_NO");
        if (client == null)
        {
            System.out.println("文档服务器连接失败");
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "文档服务连接失败！");
            return false;
        }
        String ajCode = (String)dataMap.get("AJ_CODE");

        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";
        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0"))
        {
            if (client.cleanDocument(ajCode, jnxxNum)) {
                bRet = true;
            } else {
                System.err.println("清空案卷失败！");
            }
        }
        else {
            bRet = true;
        }
        if (bRet)
        {
            if (client.openDocument(ajCode, jnxxNum, 1))
            {
                if (BasicFileUtil.isExistFile(makePdfFile))
                {
                    client.setFileDesc(pdfName3);
                    if (client.appendFile(makePdfFile))
                    {
                        bRet = true;
                        System.out.println("文件上传成功！");
                    }
                    else
                    {
                        System.err.println("文件上传失败！" + client.getMessage());
                        bRet = false;
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("msg", "文件上传失败！");
                    }
                }
                else
                {
                    bRet = false;
                    System.err.println("文件不存在！" + makePdfFile);
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("msg", "文件不存在！");
                }
                client.closeDocument();
            }
            else
            {
                System.err.println("打开文档失败！" + client.getMessage());
                bRet = false;
                resultMap.put("code", String.valueOf(0));
                resultMap.put("msg", "打开文档失败！");
            }
            client.disConnectServer();
        }
        else
        {
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "签字文件上传失败！");
        }
        return bRet;
    }

    private String makePdfFile(Map printMap, String vName, String filePath)
    {
        System.out.println(printMap + "    " + vName + "    " + filePath);

        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(vName);
        File outFile = new File(filePath);

        boolean bRet = tmpField.writePdfTemplateFile(outFile, printMap);
        if (bRet)
        {
            System.out.println("bRet:" + bRet + "  filePath:" + filePath);
            return filePath;
        }
        return "";
    }

    public String uploadCaFile(String field01, String businessCode, String personInfo)
    {
        this.logger.info("commitLetterAjxxJnxxLoanUpLoadServiceUtil接收参数-----field01:" + field01);
        this.logger.info("commitLetterAjxxJnxxLoanUpLoadServiceUtil接收参数-----businessCode:" + businessCode);
        this.logger.info("commitLetterAjxxJnxxLoanUpLoadServiceUtil接收参数-----zipFileBase:" + personInfo);

        boolean flag = false;

        Map resultMap = new HashMap();
        Map dataMap = new HashMap();

        dataMap.put("FIELD01", field01);
        dataMap.put("BUSINESS_CODE", businessCode);
        dataMap.put("JNXX_NO", this.jnxxNo);

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(commitLetterAjxxJnxxLoanUpLoadServiceUtil.class.getName());
        if (getAjType(dbTran, dataMap, resultMap)) {
            if (BasicStringUtil.isNotNullString(personInfo))
            {
                String[] split = personInfo.split(",");

                Map personMap = new HashMap();

                personMap.put("FIELD01", split[0]);
                personMap.put("FIELD02", split[1]);
                personMap.put("FIELD03", split[2]);

                String filePath = BasicFileUtil.getMakeStandardFilePath(ZipUtil.getRootPath(), "temp", BasicDateUtil.getCurrentDateSeriesString() + ".pdf");

                String makePdfFile = makePdfFile(personMap, "cns", filePath);
                if ((BasicFileUtil.isExistFile(makePdfFile)) && (BasicFileUtil.getFileSize(makePdfFile) > 0L))
                {
                    String ajCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND AJ_TYPE='{:AJ_TYPE}'", dataMap));
                    if (BasicStringUtil.isNotNullString(ajCode))
                    {
                        dataMap.put("AJ_CODE", ajCode);
                        dataMap.put("ITEM_ORDER", "1");
                        dataMap.put("JNXX_TITLE", this.jnxxTitle);

                        flag = true;
                    }
                    else
                    {
                        flag = false;

                        System.out.println("案卷不存在，请先采集!" + BasicParamString.getParseString("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND AJ_TYPE='{:AJ_TYPE}'", dataMap));
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "案卷不存在，请先采集!");
                    }
                    if ((flag) && (dbTran.beginTran(commitLetterAjxxJnxxLoanUpLoadServiceUtil.class.getName()))) {
                        if (addJnxxInfo(dbTran, dataMap, resultMap))
                        {
                            flag = true;
                        }
                        else
                        {
                            flag = false;
                            resultMap.put("code", String.valueOf(0));
                            resultMap.put("message", "签字目录插入失败!");
                        }
                    }
                    if (flag)
                    {
                        dbTran.commitTran();

                        System.out.println("数据插入完成--提交");
                        if (insertFile(dbTran, makePdfFile, dataMap, resultMap))
                        {
                            resultMap.put("code", String.valueOf(1));
                            resultMap.put("message", "操作成功！");

                            this.logger.info("操作成功!");
                        }
                    }
                    else
                    {
                        dbTran.roolbackTran();
                        System.out.println("数据插入失败--回滚");
                    }
                }
                else
                {
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", "签字文件固化失败！");
                    flag = false;
                }
            }
            else
            {
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "承诺人信息为空！");
            }
        }
        Element root = DocumentHelper.createElement("root");
        root.addElement("code").addText((String)resultMap.get("code"));
        root.addElement("msg").addText((String)resultMap.get("message"));

        Document document = DocumentHelper.createDocument(root);

        System.out.println("返回信息：" + document.asXML());

        return document.asXML();
    }
}
