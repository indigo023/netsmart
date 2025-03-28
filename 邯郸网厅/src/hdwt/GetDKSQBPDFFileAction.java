package hdwt;

import UserMgr.LoginUtil;
import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;
import util.DocumentUtil;
import util.RSAUtils;
import util.linkHelpUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class GetDKSQBPDFFileAction implements AjaxJsonInterface {
    private final Logger logger = Logger.getLogger(GetDKSQBPDFFileAction.class.getName());

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        boolean flag = false;
        this.logger.info("贷款申请表固化接口开始");
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("hdwt.GetDKSQBPDFFileAction");
        Map<Object, Object> dateMap = new HashMap<>();
        Map<String, String> resultMap = new HashMap<>();
        LoginUtil util = new LoginUtil();
        util.AutoLogin(request, "libo", true);
        String queryString = request.getQueryString();
        Map parseMapString = BasicStringUtil.getParseMapString(queryString, "&");
        String encodeData = (String)parseMapString.get("encodeData");
        this.logger.info("加密的参数********** ：" + encodeData);
        if (BasicStringUtil.isNullString(encodeData))
            encodeData = request.getParameter("encodeData");
        String privateKey = systemConfigMgr.getConfigString("RSA.privateKey");
        String decodedData = null;
        String url = "";
        try {
            decodedData = RSAUtils.privateDecrypt(encodeData, RSAUtils.getPrivateKey(privateKey));
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (InvalidKeySpecException e) {
            e.printStackTrace();
        }
        System.out.println("解密后，**************************************明文：");
        System.out.println(decodedData);
        if (uploadSignFile(dbTranMgr, decodedData, dateMap, resultMap)) {
            try {
                url = "/hebca/caSignView.jsp?business_code=" + dateMap.get("BUSINESSCODE") + "&ajCode=" + dateMap.get("AJ_CODE") + "&jnxxNo=" + dateMap.get("JNXX_NO") + "&field01=" + dateMap.get("FIELD01");
                System.out.println("url:" + url);
                actionItem.response.sendRedirect(url);
                flag = true;
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            this.logger.info("申请表固化失败");
        }
        if (flag) {
            resultMap.put("code", "1");
            resultMap.put("message", "固化成功！");
        }
        System.out.println("resultMap:" + resultMap);
        actionItem.setAjaxContentType("text/html;charset=utf-8");
        actionItem.setAjaxReturnMap(resultMap);
        return true;
    }

    public boolean uploadSignFile(DBExecuteTranMgr dbTranMgr, String decodedData, Map<Object, Object> dateMap, Map<String, String> resultMap) {
        boolean bRet = false;
        Map parseMapString = BasicStringUtil.getParseMapString(decodedData, "&");
        Map pdfdateMap = linkHelpUtil.toUpperKey(parseMapString);
        String businessCode = (String)parseMapString.get("businessCode");
        this.logger.info("业务代码为 ：" + businessCode);
        String field01 = (String)parseMapString.get("field01");
        this.logger.info("实例号为  ：" + field01);
        String pdfType = (String)parseMapString.get("pdf_type");
        this.logger.info("pdf类型为    ：" + pdfType);
        String ajCode = "";
        String ajType = "";
        String ajTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')";
        ajType = dbTranMgr.getFirstSQLFieldValue(ajTypeSql);
        this.logger.info("ajType---------- :" + ajType);
        ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "'AND FIELD01='" + field01 + "'");
        this.logger.info("ajCode---------- :" + ajCode);
        dateMap.put("FIELD01", field01);
        dateMap.put("AJ_CODE", ajCode);
        dateMap.put("BUSINESSCODE", businessCode);
        dateMap.put("AJ_TYPE", ajType);
        dateMap.put("VNAME", pdfType);
        if (BasicStringUtil.isNotNullString(ajType)) {
            if (BasicStringUtil.isNotNullString(ajCode)) {
                if (backUpPdfdate(dbTranMgr, pdfdateMap, dateMap)) {
                    String PdfFile = makePdfFile(dateMap, "dksp");
                    if (BasicStringUtil.isNotNullString(PdfFile) && BasicFileUtil.isExistFile(PdfFile)) {
                        this.logger.info("申请表固化成功");
                        if (appendFile(dbTranMgr, dateMap, resultMap, PdfFile, pdfdateMap)) {
                            this.logger.info("文件上传成功");
                            bRet = true;
                        } else {
                            bRet = false;
                            resultMap.put("code", "0");
                            resultMap.put("message", resultMap.get("message"));
                            this.logger.info("归档失败！");
                        }
                    } else {
                        bRet = false;
                        resultMap.put("code", "0");
                        resultMap.put("message", "固化失败！");
                        this.logger.info("固化失败！");
                    }
                } else {
                    bRet = false;
                    System.out.println("备份固化数据失败");
                }
            } else {
                bRet = false;
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "该档案未创建");
                this.logger.info("该档案未创建");
            }
        } else {
            bRet = false;
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "该业务类型未配置");
            this.logger.info("该业务类型未配置");
        }
        return bRet;
    }

    private boolean backUpPdfdate(DBExecuteTranMgr dbTranMgr, Map pdfdateMap, Map dataMap) {
        boolean bRet = false;
        String instsql = "insert into DKSQB (FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,FIELD31,FIELD32,FIELD33,FIELD34,FIELD35,FIELD36,FIELD37,FIELD38,DKSQB_TYPE,FIELD42,FIELD43,FIELD44,FIELD45,FIELD46,FIELD47,FIELD48,FIELD49,FIELD50,FIELD51,FIELD52,FIELD53,FIELD54,FIELD55,FIELD56,FIELD57,FIELD58,FIELD59) values('{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}','{:FIELD12}','{:FIELD13}','{:FIELD14}','{:FIELD15}','{:FIELD16}','{:FIELD17}','{:FIELD18}','{:FIELD19}','{:FIELD20}','{:FIELD21}','{:FIELD22}','{:FIELD23}','{:FIELD24}','{:FIELD25}','{:FIELD26}','{:FIELD27}','{:FIELD28}','{:FIELD29}','{:FIELD30}','{:FIELD31}','{:FIELD32}','{:FIELD33}','{:FIELD34}','{:FIELD35}','{:FIELD36}','{:FIELD37}','{:FIELD38}','{:DKSQB_TYPE}','{:FIELD02}','{:FIELD36}','{:FIELD37}','{:FIELD45}','{:FIELD46}','{:FIELD47}','{:FIELD48}','{:FIELD49}','{:FIELD50}','{:FIELD51}','{:FIELD52}','{:FIELD53}','{:FIELD54}','{:FIELD55}','{:FIELD56}','{:FIELD57}','{:FIELD58}','{:FIELD59}')";
        String exitSql = "SELECT * FROM DKSQB WHERE FIELD01='{:FIELD01}'";
        String updateSql = "UPDATE DKSQB SET FIELD02='{:FIELD02}',FIELD03='{:FIELD03}',FIELD04='{:FIELD04}',FIELD05='{:FIELD05}',FIELD06='{:FIELD06}',FIELD07='{:FIELD07}',FIELD08='{:FIELD08}',FIELD09='{:FIELD09}',FIELD10='{:FIELD10}',FIELD11='{:FIELD11}',FIELD12='{:FIELD12}',FIELD13='{:FIELD13}',FIELD14='{:FIELD14}',FIELD15='{:FIELD15}',FIELD16='{:FIELD16}',FIELD17='{:FIELD17}',FIELD18='{:FIELD18}',FIELD19='{:FIELD19}',FIELD20='{:FIELD20}',FIELD21='{:FIELD21}',FIELD22='{:FIELD22}',FIELD23='{:FIELD23}',FIELD24='{:FIELD24}',FIELD25='{:FIELD25}',FIELD26='{:FIELD26}',FIELD27='{:FIELD27}',FIELD28='{:FIELD28}',FIELD29='{:FIELD29}',FIELD30='{:FIELD30}',FIELD31='{:FIELD31}',FIELD32='{:FIELD32}',FIELD33='{:FIELD33}',FIELD34='{:FIELD34}',FIELD35='{:FIELD35}',FIELD36='{:FIELD36}',FIELD37='{:FIELD37}',FIELD38='{:FIELD38}',DKSQB_TYPE='{:DKSQB_TYPE}',FIELD42='{:FIELD02}',FIELD43='{:FIELD36}',FIELD44='{:FIELD37}',FIELD45='{:FIELD45}',FIELD46='{:FIELD46}',FIELD47='{:FIELD47}',FIELD48='{:FIELD48}',FIELD49='{:FIELD49}',FIELD50='{:FIELD50}',FIELD51='{:FIELD51}',FIELD52='{:FIELD52}',FIELD53='{:FIELD53}',FIELD54='{:FIELD54}',FIELD55='{:FIELD55}',FIELD56='{:FIELD56}',FIELD57='{:FIELD57}',FIELD58='{:FIELD58}',FIELD59='{:FIELD59}' WHERE FIELD01='{:FIELD01}'";
        if (dbTranMgr.isExistsData(BasicParamString.getParseString(exitSql, pdfdateMap))) {
            System.out.println("存在该数据，更新这笔固化数据");
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, pdfdateMap)))
                bRet = true;
        } else if (dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(instsql, pdfdateMap))) {
            bRet = true;
            this.logger.info("成功插入一条数据！");
        } else {
            this.logger.info("解析链接失败后，插入数据失败了，sql:" + instsql);
            return false;
        }
        return bRet;
    }

    private boolean appendFile(DBExecuteTranMgr dbTran, Map dataMap, Map<String, String> resultMap, String PdfFile, Map pdfdateMap) {
        boolean bRet = false;
        String ghJnxxSql = "SELECT ID,NAME,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='{:AJ_TYPE}' AND VNAME='" + (String)dataMap.get("VNAME") + "'";
        Map ghjnxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(ghJnxxSql, dataMap));
        if (ghjnxxMap.size() > 1) {
            dataMap.put("JNXX_NO", ghjnxxMap.get("ID"));
            dataMap.put("ITEM_ORDER", ghjnxxMap.get("ITEM_ORDER"));
            dataMap.put("JNXX_TITLE", ghjnxxMap.get("NAME"));
            dataMap.put("VNAME", ghjnxxMap.get("VNAME"));
            if (updateSignPerson((DBExecuteTranInterface)dbTran, dataMap, pdfdateMap)) {
                if (insertFile((DBExecuteTranInterface)dbTran, dataMap, resultMap, PdfFile)) {
                    bRet = true;
                } else {
                    bRet = false;
                }
            } else {
                bRet = false;
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "个人固化信息不全！");
            }
        } else {
            bRet = false;
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "固化目录未配置！");
            System.out.println("固化目录未配置！" + BasicParamString.getParseString(ghJnxxSql, dataMap));
        }
        return bRet;
    }

    private boolean updateSignPerson(DBExecuteTranInterface dbTran, Map dataMap, Map pdfdateMap) {
        boolean bRet = false;
        String exitSql = "SELECT * FROM COMBINE_PERSON_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String insertSQl1 = "";
        insertSQl1 = " INSERT INTO COMBINE_PERSON_INFO(AJ_CODE,ID_STATUS,SIGN_NAME,RELATION_NAME,JNXX_NO,ID_CARD) VALUES('{:AJ_CODE}','借款申请人','{:FIELD02}','{:FIELD02}',{:JNXX_NO},'{:FIELD04}')";
        if (dbTran.isNotExistsData(BasicParamString.getParseString(exitSql, dataMap, pdfdateMap))) {
            if (BasicStringUtil.isNotNullString((String)pdfdateMap.get("FIELD02"))) {
                bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSQl1, pdfdateMap, dataMap));
            } else {
                bRet = false;
                this.logger.info("*****************签字信息有误，请检查**********************");
            }
        } else {
            bRet = true;
        }
        return bRet;
    }

    private boolean insertFile(DBExecuteTranInterface dbTran, Map dataMap, Map<String, String> resultMap, String makePdfFile) {
        boolean bRet = false;
        docClient client = DocumentUtil.getDocClient();
        String jnxxNum = (String)dataMap.get("JNXX_NO");
        if (client == null) {
            System.out.println("文档服务器连接失败");
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "文档服务连接失败！");
            return false;
        }
        String ajCode = (String)dataMap.get("AJ_CODE");
        String pdfName3 = "dksqb-" + BasicDateUtil.getCurrentDateSeriesString() + ".pdf";
        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
            if (client.cleanDocument(ajCode, jnxxNum)) {
                bRet = true;
            } else {
                bRet = false;
                System.err.println("清空案卷失败！");
            }
        } else {
            bRet = true;
        }
        if (bRet) {
            if (client.openDocument(ajCode, jnxxNum, 1)) {
                if (BasicFileUtil.isExistFile(makePdfFile)) {
                    client.setFileDesc(pdfName3);
                    if (client.appendFile(makePdfFile)) {
                        bRet = true;
                        System.out.println("文件上传成功！");
                    } else {
                        System.err.println("文件上传失败！" + client.getMessage());
                        bRet = false;
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("msg", "文件上传失败！");
                    }
                } else {
                    bRet = false;
                    System.err.println("文件不存在！" + makePdfFile);
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("msg", "文件不存在！");
                }
                client.closeDocument();
            } else {
                System.err.println("打开文档失败！" + client.getMessage());
                bRet = false;
                resultMap.put("code", String.valueOf(0));
                resultMap.put("msg", "打开文档失败！");
            }
            client.disConnectServer();
        } else {
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "签字文件上传失败！");
        }
        return bRet;
    }

    private String makePdfFile(Map dateMap, String Vname) {
        System.out.println(dateMap);
        String filenName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
        String filePath = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", filenName);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(Vname);
        File outFile = new File(filePath);
        boolean bRet = tmpField.writePdfTemplateFile(outFile, dateMap);
        if (bRet) {
            System.out.println("bRet:" + bRet);
            return filePath;
        }
        return "";
    }
}
