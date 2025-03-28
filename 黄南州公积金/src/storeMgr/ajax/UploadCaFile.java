package storeMgr.ajax;

import basic.*;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.*;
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
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class UploadCaFile implements AjaxJsonInterface {
    Logger logger = Logger.getLogger(getClass());

    public String addAjxx(DBExecuteTranMgr dbTranMgr, Map requestMap, String ajType, String ywlsh) {
        String ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'");
        if (BasicStringUtil.isNotNullString(ajCode))
            return ajCode;
        String ajDate = BasicDateUtil.getCurrentDateString();
        String ajYear = BasicDateUtil.getCurrentYearString();
        String ajNo = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface) dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", String.valueOf(ajYear) + "-000-" + ajType);
        ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
        ajCode = String.valueOf(ajYear) + "000" + ajType + ajNo;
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
        if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql()))
            return ajCode;
        this.logger.info("创建案卷失败！" + dbField.getInsertSql());
        return "";
    }

    public boolean addData(DBExecuteTranMgr dbExecute, Map dataMap, String tableName) {
        String dataType = "";
        String columnName = "";
        DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);
        Map fieldMap = dbExecute.ExecuteSelectAllSQL("SELECT COLUMN_NAME,DATA_TYPE FROM USER_TAB_COLUMNS WHERE TABLE_NAME='" + tableName + "' ORDER BY TO_NUMBER(COLUMN_ID)");
        Map tmpMap = null;
        for (int i = 1; i < fieldMap.size(); i++) {
            tmpMap = (Map) fieldMap.get(String.valueOf(i));
            dataType = (String) tmpMap.get("DATA_TYPE");
            columnName = (String) tmpMap.get("COLUMN_NAME");
            if ("NUMBER".equalsIgnoreCase(dataType) || "INTEGER".equalsIgnoreCase(dataType)) {
                if (BasicStringUtil.isNotNullString((String) dataMap.get(columnName)))
                    dbField.addInsertField(new DbField(columnName, (String) dataMap.get(columnName), "NUMBER"));
            } else if ("DATE".equalsIgnoreCase(dataType)) {
                if (BasicStringUtil.isNotNullString((String) dataMap.get(columnName)))
                    dbField.addInsertField(new DbField(columnName, "TO_DATE('" + dataMap.get(columnName) + "','YYYY-MM-DD hh24:mi:ss')", "NUMBER"));
            } else if ("VARCHAR2".equalsIgnoreCase(dataType) || "CHAR".equalsIgnoreCase(dataType)) {
                dbField.addInsertField(new DbField(columnName, (String) dataMap.get(columnName)));
            }
        }
        if (dbExecute.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            this.logger.info("插入" + tableName + "数据成功！");
            return true;
        }
        this.logger.info("插入" + tableName + "数据失败！" + dbField.getInsertSql());
        return false;
    }

    public boolean addJnxx(DBExecuteTranMgr dbTranMgr, Map dataMap, Map fieldMap, String ajType, String jnxxNo) {
        boolean flag = true;
        String ajCode = (String) dataMap.get("AJ_CODE");
        Map ajxxMap = dbTranMgr.getSelectSQLFieldMap("SELECT AJ_YEAR,AJ_BRANCH,AJ_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
        DbFieldSqlUtil dbField = null;
        Map allJnxxMap = dbTranMgr.ExecuteSelectAllSQL("SELECT ID,NAME,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "'");
        Map jnxxMap = null;
        for (int i = 1; i < allJnxxMap.size(); i++) {
            jnxxMap = (Map) allJnxxMap.get(String.valueOf(i));
            if (dbTranMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxMap.get("ID"))) {
                flag = true;
            } else {
                dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX");
                dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                dbField.addInsertField(new DbField("JNXX_NO", (String) jnxxMap.get("ID"), "NUMBER"));
                dbField.addInsertField(new DbField("ITEM_ORDER", (String) jnxxMap.get("ITEM_ORDER"), "NUMBER"));
                dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxMap.get("AJ_YEAR")));
                dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxMap.get("AJ_BRANCH")));
                dbField.addInsertField(new DbField("JNXX_DATE", (String) ajxxMap.get("AJ_DATE")));
                dbField.addInsertField(new DbField("JNXX_TITLE", (String) jnxxMap.get("NAME")));
                if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    flag = true;
                } else {
                    this.logger.error("添加目录数据失败！");
                    flag = false;
                    break;
                }
            }
        }
        return flag;
    }

    public boolean addSignPersonInfo(DBExecuteTranMgr dbTran, List<Map<String, String>> personList, String ajCode, String jnxxNo) {
        boolean bRet = false;
        String insertSql = "INSERT INTO COMBINE_PERSON_INFO(AJ_CODE,ID_CARD,SIGN_NAME,RELATION_NAME,UUID,CARD_TYPE,JNXX_NO) VALUES('" + ajCode + "','{:SFZH}','{:XM}','{:SFBM}','{:UUID}','1'," + jnxxNo + ")";
        String existSql = "SELECT UUID FROM COMBINE_PERSON_INFO WHERE SIGN_NAME='{:XM}' AND RELATION_NAME='{:SFBM}' AND AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo;
        String updateSql = "UPDATE COMBINE_PERSON_INFO SET SIGN_FLAG=0 WHERE SIGN_NAME='{:XM}' AND RELATION_NAME='{:SFBM}' AND AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo;
        String xm = "";
        String sfzh = "";
        Map<String, String> personMap = null;
        for (int i = 0; i < personList.size(); i++) {
            personMap = personList.get(i);
            xm = personMap.get("XM");
            sfzh = personMap.get("SFZH");
            String[] split1 = xm.split(",");
            String[] split2 = sfzh.split(",");
            if (split1.length != split2.length) {
                this.logger.info("签字人信息个数不对应！" + xm + "   " + sfzh);
                bRet = false;
                break;
            }
            for (int j = 0; j < split1.length; j++) {
                personMap.put("XM", split1[j]);
                personMap.put("SFZH", split2[j]);
                personMap.put("UUID", UUID.randomUUID().toString());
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
            }
            if (!bRet)
                break;
        }
        return bRet;
    }

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String ywlxdm = request.getParameter("YWLXDM");
        String ywlsh = request.getParameter("YWLSH");
        String wjdm = request.getParameter("WJDM");
        String qzsj = request.getParameter("QZSJ");
        String qzwj = request.getParameter("QZWJ");
        String jdxx = request.getParameter("JDXX");
        this.logger.info("接口入参：YWLXDM:" + ywlxdm + ",YWLSH:" + ywlsh + ",WJDM:" + wjdm + ",JDXX:" + jdxx);
        boolean flag = false;
        String message = "";
        String fileName = "";
        String ajCode = "";
        String jnxxNo = "";
        String signFlag = "0";
        String caFlag = "0";
        String ruleNum = "";
        DBExecuteTranMgr dbExe = new DBExecuteTranMgr(UploadCaFile.class.getName());
        if (BasicStringUtil.isNotNullString(ywlxdm, ywlsh, wjdm, qzsj)) {
            String ajType = dbExe.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
            if (BasicStringUtil.isNotNullString(ajType)) {
                qzsj = qzsj.replaceAll(" ", "+");
                this.logger.info("接口入参：QZSJ:" + qzsj);
                Map<String, Object> dataMap = null;
                try {
                    String string = new String(Base64.getDecoder().decode(qzsj), "UTF-8");
                    this.logger.info(string);
                    dataMap = BasicJsonUtil.getMapFromJson(string);
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                this.logger.info("档案不存在，需创建" + ajCode);
                if (dataMap != null && dataMap.size() > 0) {
                    if (dbExe.beginTran(UploadCaFile.class.getName())) {
                        ajCode = addAjxx(dbExe, dataMap, ajType, ywlsh);
                        if (BasicStringUtil.isNotNullString(ajCode)) {
                            dataMap.put("AJ_CODE", ajCode);
                            Map fieldMap = dbExe.getSelectSQLFieldMap("SELECT ID,NAME,ITEM_ORDER,CA_FLAG,SIGN_FLAG,RULE_NUM FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND FILE_CODE='" + wjdm + "'");
                            jnxxNo = (String) fieldMap.get("ID");
                            if (BasicStringUtil.isNotNullString(jnxxNo)) {
                                signFlag = (String) fieldMap.get("SIGN_FLAG");
                                caFlag = (String) fieldMap.get("CA_FLAG");
                                ruleNum = (String) fieldMap.get("RULE_NUM");
                                if (addJnxx(dbExe, dataMap, fieldMap, ajType, jnxxNo)) {
                                    if ("1".equals(caFlag) && !"DKSQSPB2".equals(wjdm)) {
                                        this.logger.info("需签字！");
                                        List personList = (List) dataMap.get("person_data");
                                        if (addSignPersonInfo(dbExe, personList, ajCode, jnxxNo)) {
                                            flag = true;
                                        } else {
                                            message = "添加签字人数据失败！";
                                        }
                                    } else {
                                        this.logger.info("无需签字！");
                                        flag = true;
                                    }
                                } else {
                                    message = "添加归档文件目录数据失败！";
                                }
                            } else {
                                message = "文件代码【" + wjdm + "】未配置！";
                                this.logger.error(String.valueOf(message) + "SELECT ID,NAME,ITEM_ORDER,CA_FLAG,SIGN_FLAG FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND FILE_CODE='" + wjdm + "'");
                            }
                        } else {
                            message = "添加归档案卷失败！";
                            this.logger.error(String.valueOf(message) + "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'");
                        }
                    }
                    if (flag) {
                        flag = false;
                        dbExe.commitTran();
                        fileName = String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf";
                        String filePath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", ajCode, fileName);
                        if (!BasicFileUtil.isExistFolder(BasicFileUtil.getFileParent(filePath)))
                            BasicFileUtil.makeDirectory(BasicFileUtil.getFileParent(filePath));

                        //固化前根据贷款期限对贷款开始日期及结束日期进行赋值
                        try {
                            if (BasicStringUtil.isNotNullString(String.valueOf(dataMap.get("DKQX")))) {
                                String KSRQ = dbExe.getFirstSQLFieldValue("SELECT TO_CHAR(SYSDATE, 'YYYY\"年\"MM\"月\"DD\"日\"') AS KSRQ FROM dual");
                                String DKQX = String.valueOf(dataMap.get("DKQX")).replace("年", "");
//                                int dataMap_DKQX = Integer.parseInt(DKQX) * 12;
                                int dataMap_DKQX = Integer.parseInt(DKQX);
                                String JSRQ = dbExe.getFirstSQLFieldValue("SELECT TO_CHAR(ADD_MONTHS(SYSDATE, " + dataMap_DKQX + "), 'YYYY\"年\"MM\"月\"DD\"日\"') AS JSRQ FROM dual");
                                dataMap.put("KSRQ", KSRQ);
                                dataMap.put("JSRQ", JSRQ);
                            }
                        } catch (NumberFormatException e) {
                            e.printStackTrace();
                        }

                        this.logger.info("dataMap = " + dataMap);

                        filePath = makePdfFile(dataMap, wjdm, filePath);
                        if (BasicStringUtil.isNotNullString(filePath) && BasicFileUtil.isExistFile(filePath) && BasicFileUtil.getFileSize(filePath) > 0L) {
                            if ("1".equals(signFlag) && "0".equals(caFlag)) {
                                String newFile = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", ajCode, String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf");
                                if (signPdf(filePath, newFile, ruleNum)) {
                                    flag = true;
                                    filePath = newFile;
                                    fileName = BasicFileUtil.getFileName(newFile);
                                } else {
                                    message = "签章失败！";
                                }
                            } else {
                                flag = true;
                            }
                            if (flag && insertFile(dbExe, filePath, ajCode, jnxxNo)) {
                                flag = true;
                            } else {
                                message = "上传签字文件失败！";
                            }
                        } else {
                            message = "签字文件数据转文件失败！";
                        }
                    } else {
                        dbExe.rollbackTran();
                        this.logger.info("数据添加出错，回滚！");
                    }
                } else {
                    message = "解析签字人信息失败！";
                }
            } else {
                message = "业务类型代码【" + ywlxdm + "】未配置！";
                this.logger.error(String.valueOf(message) + "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
            }
        } else if (BasicStringUtil.isNullString(ywlxdm)) {
            message = "业务类型代码为空！";
        } else if (BasicStringUtil.isNullString(ywlsh)) {
            message = "业务流水号为空！";
        } else if (BasicStringUtil.isNullString(wjdm)) {
            message = "文件代码为空！";
        } else if (BasicStringUtil.isNullString(qzsj)) {
            message = "签字数据为空！";
        } else if (BasicStringUtil.isNullString(qzwj)) {
            message = "签字文件为空！";
        }
        String url = "";
        if (flag) {
            this.logger.info("signFlag:" + signFlag);
            if ("1".equals(caFlag)) {
                if ("SQ".equalsIgnoreCase(jdxx)) {
                    url = "/netsmart/controlclient/sign/huiyanshuju/index.html?AJ_CODE=" + ajCode + "&JNXX_NO=" + jnxxNo + "&JDXX=" + jdxx;
                } else if ("YH".equalsIgnoreCase(jdxx) || "CS".equalsIgnoreCase(jdxx) || "FH".equalsIgnoreCase(jdxx)) {
                    url = "/netsmart/controlclient/sign/ukeySign/index.html?AJ_CODE=" + ajCode + "&JNXX_NO=" + jnxxNo + "&JDXX=" + jdxx;
                }
            } else {
                url = "/temp/" + ajCode + "/" + fileName;
            }
        } else {
            try {
                url = "/message.html?message=" + URLDecoder.decode(message, "utf-8");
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

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public String getRootPath() {
        String classpath = UploadCaFile.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public boolean insertFile(DBExecuteTranMgr dbTran, String makePdfFile, String ajCode, String jnxxNum) {
        boolean bRet = false;
        if (dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum))
            return true;
        docClient client = getDocClient();
        if (client == null) {
            this.logger.error("文档服务器连接失败");
            return false;
        }
        client.cleanDocument(ajCode, jnxxNum);
        if (client.openDocument(ajCode, jnxxNum, 1)) {
            client.setLocalDirectory(BasicFileUtil.getFileParent(makePdfFile));
            String pdfName = BasicFileUtil.getFileName(makePdfFile);
            if (client.appendFile(pdfName)) {
                bRet = true;
                System.out.println("文件上传成功！");
            } else {
                this.logger.error("文件上传失败！ajCode:" + ajCode + ",jnxxNo:" + jnxxNum + ",pdfName:" + pdfName + "," + client.getMessage());
                bRet = false;
            }
        } else {
            this.logger.error("打开文档失败！" + client.getMessage());
            bRet = false;
        }
        client.closeDocument();
        client.disConnectServer();
        return bRet;
    }

    public String makePdfFile(Map printMap, String vName, String filePath) {
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(vName);
        File outFile = new File(filePath);
        if (tmpField.writePdfTemplateFile(outFile, printMap)) {
            System.out.println("filePath:" + filePath);
            return filePath;
        }
        return "";
    }

    public boolean signPdf(String filePath, String signFilePath, String ruleNum) {
        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");
        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(filePath));
            ChannelMessage message = anySignClientTool.pdfSign(ruleNum, pdfBty);
            this.logger.info("状态码： " + message.getStatusCode());
            this.logger.info("状态信息： " + message.getStatusInfo());
            if ("200".equals(message.getStatusCode())) {
                ClientUtil.writeByteArrayToFile(new File(signFilePath), message.getBody());
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
