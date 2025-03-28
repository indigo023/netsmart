package ajax;

import basic.*;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.databaseIDMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DocSignAction
        implements AjaxJsonInterface {
    Logger logger = Logger.getLogger(getClass());
    String message = "";

    public String addAjxx(DBExecuteTranMgr dbTranMgr, Map requestMap, String ajType, String ywlsh) {
        String ajDate = BasicDateUtil.getCurrentDateString();
        String ajYear = BasicDateUtil.getCurrentYearString();

        String ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajYear + "-000-" + ajType);
        ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");

        String ajCode = ajYear + "000" + ajType + ajNo;

        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
        dbField.addInsertField(new DbField("AJ_CODE", ajCode));
        dbField.addInsertField(new DbField("AJ_NAME", (String) requestMap.get("AJTM")));
        dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
        dbField.addInsertField(new DbField("AJ_DATE", ajDate));
        dbField.addInsertField(new DbField("AJ_TYPE", ajType));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String) requestMap.get("YWBLJGDM")));
        dbField.addInsertField(new DbField("AJ_NO", ajNo));
        dbField.addInsertField(new DbField("AJ_SAVETIME", "1"));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String) requestMap.get("YWBLJGDM")));
        dbField.addInsertField(new DbField("AJ_SCANMAN", (String) requestMap.get("CZGYZH")));
        dbField.addInsertField(new DbField("AJ_SCANDATE", BasicDateUtil.getCurrentDateString()));
        dbField.addInsertField(new DbField("FIELD01", ywlsh));
        dbField.addInsertField(new DbField("FIELD13", (String) requestMap.get("BLQD")));

        if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            return ajCode;
        }

        this.logger.info("创建案卷失败！" + dbField.getInsertSql());

        return "";
    }

    public boolean addCombineInfo(DBExecuteTranMgr dbTran, Map paraMap) {
        boolean bRet = false;

        String existSql = "SELECT AJ_CODE FROM COMBINE_PDF_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String updateSql = "UPDATE COMBINE_PDF_INFO SET FILE_TYPE='{:FILE_TYPE}',PDF_NEWNAME='{:PDF_NEWNAME}',PDF_NAME='{:PDF_NAME}',SIGN_FLAG={:SIGN_FLAG} WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String addCombineSql = "INSERT INTO COMBINE_PDF_INFO(AJ_CODE,JNXX_NO,FILE_TYPE,PDF_NAME,SIGN_FLAG,PDF_NEWNAME,PDF_PATH) VALUES('{:AJ_CODE}',{:JNXX_NO},'{:FILE_TYPE}','{:PDF_NAME}',{:SIGN_FLAG},'{:PDF_NEWNAME}','{:PDF_PATH}')";
        this.logger.info(BasicParamString.getParseString(addCombineSql, paraMap));

        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, paraMap))) {
            this.logger.info("COMBINE_PDF_INFO表存在数据！");
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, paraMap));
        } else {
            this.logger.info("COMBINE_PDF_INFO表不存在数据！");
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(addCombineSql, paraMap));
        }

        this.logger.info("bRet:" + bRet);

        return bRet;
    }

    public boolean addJnxxInfo(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo) {
        boolean bRet = false;
        this.logger.info("ajxxMap:SELECT AJ_CODE,AJ_YEAR,AJ_DATE AS JNXX_DATE,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
        Map ajxxMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_DATE AS JNXX_DATE,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
        this.logger.info("ajxxMap:" + ajxxMap);
        Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT ID JNXX_NO,NAME JNXX_TITLE,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);

        if (dbTran.isExistsData(BasicParamString.getParseString("SELECT JNXX_NO FROM  WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}", fieldMap, ajxxMap))) {
            bRet = true;
        } else {
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("");

            dbField.addInsertField(new DbField("AJ_CODE", (String) ajxxMap.get("AJ_CODE")));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String) ajxxMap.get("JNXX_DATE")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) ajxxMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("JNXX_NO", (String) fieldMap.get("JNXX_NO")));
            dbField.addInsertField(new DbField("JNXX_TITLE", (String) fieldMap.get("JNXX_TITLE")));
            dbField.addInsertField(new DbField("ITEM_ORDER", (String) fieldMap.get("ITEM_ORDER")));

            if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                bRet = true;
            } else {
                bRet = false;
                this.logger.info("添加签字目录失败！" + dbField.getInsertSql());
                this.message = "添加签字目录失败！";
            }
        }

        return bRet;
    }

    public boolean addSignPersonInfo(DBExecuteTranMgr dbTran, List personList, String ajCode, String jnxxNo) {
        boolean bRet = false;

        String insertSql = "INSERT INTO COMBINE_PERSON_INFO(AJ_CODE,ID_CARD,SIGN_NAME,RELATION_NAME,UUID,CARD_TYPE,JNXX_NO) VALUES('" + ajCode + "','{:QZRSFZ}','{:QZRXM}','{:QZRSFBM}','{:UUID}','1'," + jnxxNo + ")";
        String existSql = "SELECT UUID FROM COMBINE_PERSON_INFO WHERE SIGN_NAME='{:QZRXM}' AND RELATION_NAME='{:QZRSFBM}' AND AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo;
        String updateSql = "UPDATE COMBINE_PERSON_INFO SET SIGN_FLAG=0 WHERE SIGN_NAME='{:QZRXM}' AND RELATION_NAME='{:QZRSFBM}' AND AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo;

        Map personMap = null;
        String person = "";
        String[] split = null;
        for (int i = 0; i < personList.size(); i++) {
            person = (String) personList.get(i);
            split = person.split("~");

            if (split.length > 2) {
                personMap = new HashMap();

                personMap.put("UUID", UUID.randomUUID().toString());
                personMap.put("QZRXM", split[0]);
                personMap.put("QZRSFZ", split[1]);
                personMap.put("QZRSFBM", split[2]);

                if (dbTran.isExistsData(BasicParamString.getParseString(existSql, personMap))) {
                    dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, personMap));
                    bRet = true;
                } else if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, personMap))) {
                    bRet = true;
                    this.logger.info("插入表【COMBINE_PERSON_INFO】数据成功");
                } else {
                    this.logger.info("添加签字人信息失败！" + BasicParamString.getParseString(insertSql, personMap));
                    bRet = false;
                    break;
                }
            } else {
                this.logger.info("签字人信息不完整！" + person);
                bRet = false;
                break;
            }
        }

        return bRet;
    }

    public boolean addTableData(DBExecuteTranMgr dbTranMgr, List tableData, String ywlsh, String ywlxdm) {
        boolean flag = false;
        int num = 1;
        String table = "";
        for (int i = 0; i < tableData.size(); i++) {
            table = (String) tableData.get(i);

            if ((BasicStringUtil.isNotNullString(table)) && (table.contains("###"))) {
                num++;
            } else {
                DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_PDFTABLE_INFO");
                dbField.addInsertField(new DbField("YWLSH", ywlsh));
                dbField.addInsertField(new DbField("YWLXDM", ywlxdm));
                dbField.addInsertField(new DbField("TABLEID", String.valueOf(num), "NUMBER"));
                dbField.addInsertField(new DbField("ITEM_ORDER", String.valueOf(i + 1), "NUMBER"));

                String[] split = table.split("~");
                for (int j = 0; j < split.length; j++) {
                    dbField.addInsertField(new DbField("FIELD" + BasicStringUtil.fillLeftString(String.valueOf(j + 2), 2, "0"), split[j]));
                }

                if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    flag = true;
                } else {
                    this.logger.info("添加表格数据失败！" + dbField.getInsertSql());
                    flag = false;
                    break;
                }
            }
        }

        return flag;
    }

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        this.logger.info("进入签字固化接口！");

        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        actionItem.response.setHeader("Access-Control-Allow-Methods", "*");
        actionItem.response.setHeader("Access-Control-Max-Age", "3600");
        actionItem.response.setHeader("Access-Control-Allow-Headers", "*");
        actionItem.response.setHeader("Access-Control-Allow-Credentials", "true");

        String ywlxdm = request.getParameter("YWLXDM");
        String ywlsh = request.getParameter("YWLSH");
        String wjdm = request.getParameter("WJDM");
        String bdsj = request.getParameter("BDSJ");

        this.logger.info("接口参数：YWLXDM:" + ywlxdm + "   YWLSH:" + ywlsh + "   WJDM:" + wjdm + "   BDSJ:" + bdsj);

        boolean flag = false;
        String ajCode = "";
        String jnxxNo = "";
        String caFlag = "0";
        String fileName = BasicDateUtil.getCurrentDateSeriesString() + ".pdf";

        if (BasicStringUtil.isNotNullString(ywlxdm, ywlsh, wjdm, bdsj)) {
            try {
                bdsj = URLDecoder.decode(bdsj, "utf-8");
            } catch (UnsupportedEncodingException e1) {
                e1.printStackTrace();
            }

            this.logger.info(bdsj);

            DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(DocSignAction.class.getName());
            String ajType = getAjType(dbTranMgr, ywlxdm);
            if (BasicStringUtil.isNotNullString(ajType)) {
                Map requestMap = BasicJsonUtil.getMapFromJson(bdsj);
                requestMap.put("YWLXDM", ywlxdm);
                requestMap.put("YWLSH", ywlsh);
                requestMap.put("WJDM", wjdm);

                this.logger.info("requestMap:" + requestMap);

                Map fieldMap = dbTranMgr.getSelectSQLFieldMap("SELECT ID,CA_FLAG,SIGN_FLAG FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND FILE_CODE='" + wjdm + "'");
                if (fieldMap.size() > 0) {
                    jnxxNo = (String) fieldMap.get("ID");

                    ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'");
                    if (dbTranMgr.beginTran(DocSignAction.class.getName())) {
                        if (BasicStringUtil.isNullString(ajCode)) {
                            ajCode = addAjxx(dbTranMgr, requestMap, ajType, ywlsh);
                        } else {
                            dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD13='" + requestMap.get("BLQD") + "' WHERE AJ_CODE='" + ajCode + "'");
                        }

                        if (BasicStringUtil.isNotNullString(ajCode)) {
                            if (addJnxxInfo(dbTranMgr, ajCode, jnxxNo)) {
                                caFlag = (String) fieldMap.get("CA_FLAG");

                                if ("1".equals(caFlag)) {
                                    List personList = (List) requestMap.get("personData");
                                    if (addSignPersonInfo(dbTranMgr, personList, ajCode, jnxxNo)) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        this.logger.info("添加签字人信息失败!");
                                        this.message = "添加签字人信息失败！";
                                    }
                                } else {
                                    flag = true;
                                }

                                if (flag) {
                                    List tableData = (List) requestMap.get("tableData");
                                    if ((tableData != null) && (tableData.size() > 0)) {
                                        dbTranMgr.ExecuteUpdateSQL("DELETE FROM BASIC_PDFTABLE_INFO WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "'");
                                        if (addTableData(dbTranMgr, tableData, ywlsh, ywlxdm)) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                        }
                                    } else {
                                        flag = true;
                                    }
                                }
                            }
                        } else {
                            this.logger.info("创建归档案卷失败！");
                            this.message = "创建归档案卷失败！";
                        }
                    }

                    if (flag) {
                        flag = false;

                        dbTranMgr.commitTran();
                        this.logger.info("数据插入完成--提交");

                        String filePath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", ajCode, fileName);

                        if (!BasicFileUtil.isExistFolder(BasicFileUtil.getFileParent(filePath))) {
                            BasicFileUtil.makeDirectory(BasicFileUtil.getFileParent(filePath));
                        }

                        requestMap.remove("tableData");

                        filePath = makePdfFile(requestMap, wjdm, filePath);

                        if ((BasicStringUtil.isNotNullString(filePath)) && (BasicFileUtil.isExistFile(filePath)) && (BasicFileUtil.getFileSize(filePath) > 0L)) {
                            if (insertFile(dbTranMgr, filePath, ajCode, jnxxNo)) {
                                flag = true;
                            } else {
                                this.message = "固化文件上传失败！";
                            }
                        } else {
                            this.message = "固化文件失败！";
                        }
                    } else {
                        dbTranMgr.rollbackTran();
                    }
                } else {
                    this.logger.info("签字归档目录未配置！SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND FILE_CODE='" + wjdm + "'");
                    this.message = "签字归档目录未配置！";
                }
            } else {
                this.logger.info("业务类型代码【" + ywlxdm + "】未配置！");
                this.message = ("业务类型代码【" + ywlxdm + "】未配置！");
            }
        } else if (BasicStringUtil.isNullString(ywlxdm)) {
            this.logger.info("业务类型代码为空！");
            this.message = "业务类型代码为空！";
        } else if (BasicStringUtil.isNullString(ywlsh)) {
            this.logger.info("业务流水号为空！");
            this.message = "业务流水号为空！";
        } else if (BasicStringUtil.isNullString(wjdm)) {
            this.logger.info("文件代码为空！");
            this.message = "文件代码为空！";
        } else if (BasicStringUtil.isNullString(bdsj)) {
            this.logger.info("表单固化数据为空！");
            this.message = "表单固化数据为空！";
        }

        String str3 = request.getRemoteAddr();
        String str4 = request.getRequestURI();
        String str5 = request.getRequestURL().toString();

        Object localObject = request.getRemoteHost();
        int i = request.getRemotePort();

        this.logger.info("getDocumentServer addr:" + str3);
        this.logger.info("getDocumentServer uri:" + str4);
        this.logger.info("getDocumentServer url:" + str5);
        this.logger.info("getDocumentServer remote:" + (String) localObject);
        this.logger.info("getDocumentServer port:" + i);

        if (BasicStringUtil.isNotNullString(str5)) {
            int j = str5.indexOf("//");
            int k = str5.indexOf("/", j + 2);

            if ((j > 0) && (k > 0)) {
                String str6 = str5.substring(j + 2, k);
                String str7 = null;
                int m = 0;
                String[] arrayOfString;
                if ((arrayOfString = str6.split(":")) != null) {
                    if (arrayOfString.length == 1) {
                        str7 = arrayOfString[0];
                        m = 80;
                    } else if (arrayOfString.length == 2) {
                        str7 = arrayOfString[0];
                        m = BasicNumberUtil.getNumber(arrayOfString[1]);
                    }

                    localObject = str7;
                    i = m;
                }

                this.logger.info("getDocumentServer url urlremote:" + str7);
                this.logger.info("getDocumentServer url urlport:" + m);
            }
        }

        this.logger.info("addr:" + localObject + "   port:" + i);

        String url = "";

        if (flag) {
            if ("0".equals(caFlag)) {
                url = "http://" + localObject + ":" + i + "/temp/" + ajCode + "/" + fileName;
            } else {
                url = "http://" + localObject + ":" + i + "/netsmart/controlclient/sign/showSignatory.html?AJ_CODE=" + ajCode + "&JNXX_NO=" + jnxxNo;
            }
        } else {
            try {
                url = "http://" + localObject + ":" + i + "/scandoc/message.html?message=" + URLDecoder.decode(this.message, "utf-8");
            } catch (UnsupportedEncodingException e1) {
                e1.printStackTrace();
            }
        }

        this.logger.info("url:" + url);
        try {
            actionItem.response.sendRedirect(url);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return true;
    }

    public String getAjType(DBExecuteTranMgr dbTranMgr, String ywlxdm) {
        return dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public String getRootPath() {
        String classpath = DocSignAction.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public boolean insertFile(DBExecuteTranMgr dbTran, String makePdfFile, String ajCode, String jnxxNum) {
        boolean bRet = false;

        docClient client = getDocClient();

        if (client == null) {
            this.logger.info("文档服务器连接失败");
            return false;
        }

        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";

        if (client.openDocument(ajCode, jnxxNum, 1)) {
            client.setLocalDirectory(BasicFileUtil.getFileParent(makePdfFile));
            String pdfName = BasicFileUtil.getFileName(makePdfFile);

            if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
                if (client.replaceFile(1, pdfName)) {
                    System.out.println("替换文件：" + ajCode + "   目录：" + jnxxNum + "  成功！");
                    bRet = true;
                } else {
                    this.logger.info("替换文件失败！ajCode:" + ajCode + ",jnxxNo:" + jnxxNum + ",pdfName:" + pdfName + "," + client.getMessage());
                    bRet = false;
                }
            } else {
                client.setFileDesc(pdfName3);
                if (client.appendFile(pdfName)) {
                    bRet = true;
                    System.out.println("文件上传成功！");
                } else {
                    this.logger.info("文件上传失败！ajCode:" + ajCode + ",jnxxNo:" + jnxxNum + ",pdfName:" + pdfName + "," + client.getMessage());
                    bRet = false;
                }
            }
        } else {
            this.logger.info("打开文档失败！" + client.getMessage());
            bRet = false;
        }

        client.closeDocument();

        client.disConnectServer();

        if (bRet) {
            String srcFolder = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", ajCode);

            this.logger.info("srcFolder:" + srcFolder);

            String newPdfName3 = "new-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";

            Map paraMap = new HashMap();
            paraMap.put("AJ_CODE", ajCode);
            paraMap.put("JNXX_NO", jnxxNum);
            paraMap.put("FILE_TYPE", "pdf");
            paraMap.put("PDF_PATH", srcFolder);
            paraMap.put("PDF_NAME", pdfName3);
            paraMap.put("PDF_NEWNAME", newPdfName3);
            paraMap.put("SIGN_FLAG", "1");

            this.logger.info("paraMap:" + paraMap);

            if (addCombineInfo(dbTran, paraMap)) {
                bRet = true;
            } else {
                bRet = false;
            }
        }

        return bRet;
    }

    public String makePdfFile(Map printMap, String fileCode, String filePath) {
        System.out.println("printMap:" + printMap);

        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(fileCode);
        File outFile = new File(filePath);

        boolean bRet = tmpField.writePdfTemplateFile(outFile, printMap);

        if (bRet) {
            this.logger.info("bRet:" + bRet + "  filePath:" + filePath);
            return filePath;
        }

        return "";
    }
}