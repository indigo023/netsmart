package hdgjj.hebca;

import basic.*;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import hdgjj.util.ZipUtil;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class hebcaDocLoanSignAction extends Action {
    public static final String singleuse = "onlyone";
    Logger logger = Logger.getLogger(hebcaDocLoanSignAction.class.getName());
    String jnxxNo = "10000";
    String jnxxTitle = "承诺书";

    private boolean addJnxxInfo(DBExecuteTranInterface dbTran, Map dataMap, Map resultMap) {
        System.out.println("dataMap:" + dataMap);

        boolean bRet = false;

        String getAjxxSql = "SELECT AJ_CODE,AJ_YEAR,AJ_DATE AS JNXX_DATE,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='{:AJ_CODE}' ";
        String insJnxxSql1 = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:JNXX_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}')";
        String exiJnxxSql1 = "SELECT JNXX_NO FROM  WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";

        Map ajxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getAjxxSql, dataMap));
        if (ajxxMap.size() > 0) {
            if (dbTran.isExistsData(BasicParamString.getParseString(exiJnxxSql1, dataMap))) {
                bRet = true;
            } else {
                System.out.println(BasicParamString.getParseString(insJnxxSql1, dataMap, ajxxMap));
                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insJnxxSql1, dataMap, ajxxMap))) {
                    System.out.println("正常案卷[" + dataMap.get("AJ_CODE") + "]目录插入成功");
                    bRet = true;
                } else {
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", "添加目录失败！");
                    System.out.println("添加目录失败！");
                    bRet = false;
                }
            }
        }
        return bRet;
    }

    public ActionForward execute(ActionMapping mapping, ActionForm actionForm, HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        System.out.println(request.getQueryString());

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        String field01 = request.getParameter("field01");
        String businessCode = request.getParameter("business_code");
        jnxxNo = request.getParameter("jnxxNo");
        String name = "";
        String cardtype = "";
        name = request.getParameter("name");
        cardtype = request.getParameter("cardtype");

        if ((BasicStringUtil.isNotNullString(name)) && (BasicStringUtil.isNotNullString(cardtype))) {
            name = URLDecoder.decode(name, "UTF-8");
            cardtype = URLDecoder.decode(cardtype, "UTF-8");
        }
        String cardno = request.getParameter("cardno");
        System.out.println("hebca.hebcaDocLoanSignAction=======================" + action);

        if (BasicStringUtil.isNullString(action)) {
            Map resultMap = uploadCaFile(field01, businessCode, name, cardtype, cardno);
            if (resultMap.size() > 0) {
                String code = (String) resultMap.get("code");
                if ("1".equals(code)) {
                    request.setAttribute("ajCode", resultMap.get("AJ_CODE"));
                    request.setAttribute("JNXX_NO", this.jnxxNo);

                    return mapping.findForward("success");
                }
                RequestDefine.setRequestErrMsg(request, (String) resultMap.get("message"));
                return mapping.findForward("failure");
            }
        } else if ("queryPdfInfo".equals(action)) {
            return mapping.findForward("success");
        }
        RequestDefine.setRequestErrMsg(request, "签字文件固化失败！");
        return mapping.findForward("failure");
    }

    private boolean getAjType(DBExecuteTranMgr dbTran, Map dataMap, Map resultMap) {
        boolean flag = false;

        String docId = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}'", dataMap));
        if (BasicStringUtil.isNotNullString(docId)) {
            String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=" + docId);
            if (BasicStringUtil.isNotNullString(ajType)) {
                dataMap.put("AJ_TYPE", ajType);
                flag = true;
            } else {
                resultMap.put("code", String.valueOf(0));
                resultMap.put("msg", "该业务代码未配置！");
                System.out.println("2-该业务代码未配置！");
            }
        } else {
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "该业务代码未配置！");
            System.out.println("1-该业务代码未配置！");
        }
        return flag;
    }

    private docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    private boolean insertFile(DBExecuteTranInterface dbTran, String makePdfFile, Map dataMap, Map resultMap) {
        boolean bRet = false;

        docClient client = getDocClient();

        String jnxxNum = (String) dataMap.get("JNXX_NO");
        if (client == null) {
            System.out.println("文档服务器连接失败");
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "文档服务连接失败！");
            return false;
        }
        String ajCode = (String) dataMap.get("AJ_CODE");

        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";
        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
            if (client.cleanDocument(ajCode, jnxxNum))
                bRet = true;
            else {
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

    private String makePdfFile(Map printMap, String vName, String filePath) {
        System.out.println(printMap + "    " + vName + "    " + filePath);

        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(vName);
        File outFile = new File(filePath);

        boolean bRet = tmpField.writePdfTemplateFile(outFile, printMap);
        if (bRet) {
            System.out.println("bRet:" + bRet + "  filePath:" + filePath);
            return filePath;
        }
        return "";
    }

    public Map uploadCaFile(String field01, String businessCode, String name, String cardtype, String cardno) {
        this.logger.info("接收参数-----field01:" + field01);
        this.logger.info("接收参数-----businessCode:" + businessCode);
        this.logger.info("接收参数-----name:" + name);
        this.logger.info("接收参数-----cardtype:" + cardtype);
        this.logger.info("接收参数-----cardno:" + cardno);

        boolean flag = false;

        Map resultMap = new HashMap();
        Map dataMap = new HashMap();

        dataMap.put("FIELD01", field01);
        dataMap.put("BUSINESS_CODE", businessCode);
        dataMap.put("JNXX_NO", this.jnxxNo);

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(hebcaDocLoanSignAction.class.getName());
        if (getAjType(dbTran, dataMap, resultMap)) {
            if (BasicStringUtil.isNotNullString(name, cardtype, cardno)) {
                Map personMap = new HashMap();

                personMap.put("FIELD01", name);
                personMap.put("FIELD02", cardtype);
                personMap.put("FIELD03", cardno);

                String filePath = BasicFileUtil.getMakeStandardFilePath(ZipUtil.getRootPath(), "temp", BasicDateUtil.getCurrentDateSeriesString() + ".pdf");

                String makePdfFile = makePdfFile(personMap, "cns", filePath);
                if ((BasicFileUtil.isExistFile(makePdfFile)) && (BasicFileUtil.getFileSize(makePdfFile) > 0L)) {
                    String ajCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND AJ_TYPE='{:AJ_TYPE}'", dataMap));
                    if (BasicStringUtil.isNotNullString(ajCode)) {
                        dataMap.put("AJ_CODE", ajCode);
                        resultMap.put("AJ_CODE", ajCode);
                        dataMap.put("ITEM_ORDER", "1");
                        dataMap.put("JNXX_TITLE", this.jnxxTitle);

                        if (updateSignPerson(dbTran, dataMap, personMap)) {
                            flag = true;
                        } else {
                            flag = false;
                            System.out.println("签字人备份信息失败");
                        }

                    } else {
                        flag = false;

                        System.out.println("案卷不存在，请先采集!" + BasicParamString.getParseString("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND AJ_TYPE='{:AJ_TYPE}'", dataMap));
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "案卷不存在，请先采集!");
                    }
                    if ((flag) && (dbTran.beginTran(hebcaDocLoanSignAction.class.getName()))) {
                        if (addJnxxInfo(dbTran, dataMap, resultMap)) {
                            flag = true;
                        } else {
                            flag = false;
                            resultMap.put("code", String.valueOf(0));
                            resultMap.put("message", "签字目录插入失败!");
                        }
                    }
                    if (flag) {
                        dbTran.commitTran();

                        System.out.println("数据插入完成--提交");
                        if (insertFile(dbTran, makePdfFile, dataMap, resultMap)) {
                            resultMap.put("code", String.valueOf(1));
                            resultMap.put("message", "操作成功！");

                            this.logger.info("操作成功!");
                        }
                    } else {
                        dbTran.roolbackTran();
                        System.out.println("数据插入失败--回滚");
                    }
                } else {
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", "签字文件固化失败！");
                    flag = false;
                }
            } else {
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "承诺人信息为空！");
            }
        }
        System.out.println("返回信息：" + resultMap);

        return resultMap;
    }

    private boolean updateSignPerson(DBExecuteTranInterface dbTran, Map dataMap, Map personMap) {
        boolean bRet = false;

        String insertSQl1 = " INSERT INTO COMBINE_PERSON_INFO(AJ_CODE,ID_STATUS,SIGN_NAME,RELATION_NAME,JNXX_NO,ID_CARD) VALUES('{:AJ_CODE}','签字人','{:FIELD01}','{:FIELD01}',{:JNXX_NO},'{:FIELD03}')";
        String exitSql = "SELECT * FROM COMBINE_PERSON_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";

        if (dbTran.isNotExistsData(BasicParamString.getParseString(exitSql, dataMap, personMap))) {
            this.logger.info("*****insertSQl :******" + BasicParamString.getParseString(insertSQl1, personMap, dataMap));
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSQl1, personMap, dataMap)))
                bRet = true;
            else
                this.logger.info("****************签字人备份数据失败，请检查参数****************************");
        } else {
            bRet = true;
        }
        return bRet;
    }
}