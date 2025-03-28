package hdwt;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class getDzhtPDFAction implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(getDzhtPDFAction.class.getName());

    String fileName = "";

    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        logger.info("进入getDzhtPDFAction接口成功!");
        //跨域处理，固定写法
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");

        String business_code = request.getParameter("FIELD03");
        String field01 = request.getParameter("FIELD01");
        String vName = request.getParameter("PDF_TYPE");
        if (BasicStringUtil.isNullString(business_code))
            business_code = request.getParameter("business_code");
        if (BasicStringUtil.isNullString(field01))
            field01 = request.getParameter("field01");
        if (BasicStringUtil.isNullString(vName))
            vName = request.getParameter("pdf_type");
        logger.info("请求参数中BUSINESS_CODE:" + business_code + "--FIELD01:" + field01 + "vName--:" + vName);
        if (BasicStringUtil.isNotNullString(business_code) && BasicStringUtil.isNotNullString(field01)) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(getDzhtPDFAction.class.getName());
            Map<Object, Object> dataMap = new HashMap<>();
            String aj_code = getAjcode(dbTran, business_code, field01, (Map)dataMap);
            logger.info("AJ_CODE:" + aj_code);
            if (BasicStringUtil.isNotNullString(aj_code)) {
                String jnxxNo = getJnxxNo(dbTran, (Map)dataMap, vName);
                logger.info("jnxxNo:" + jnxxNo);
                if (BasicStringUtil.isNotNullString(jnxxNo)) {
                    String selFileSql = "SELECT PAGE_NO,FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + aj_code + "' AND JNXX_NO='" + jnxxNo + "'";
                    Map map = dbTran.getSelectSQLFieldMap(selFileSql);
                    String pageNo = (String)map.get("PAGE_NO");
                    this.fileName = (String)map.get("FILE_NAME");
                    docClient client = getDocClient();
                    if (client != null) {
                        if (client.openDocument(aj_code, jnxxNo, 1)) {
                            logger.info("打开案卷目录成功--" + aj_code + "---" + jnxxNo);
                            String rootPath = getRootPath();
                            logger.info("rootPath:" + rootPath);
                            if (client.loadFile(Integer.parseInt(pageNo), BasicFileUtil.getMakeFilePath(rootPath, "temp", this.fileName))) {
                                logger.info("文件下载成功！");
                            } else {
                                logger.info("文件下载失败！");
                            }
                        } else {
                            logger.info("打开案卷目录失败--" + aj_code + "---" + jnxxNo);
                        }
                        client.closeDocument();
                    } else {
                        logger.info("链接文档服务器失败！" + client.getMessage());
                    }
                    client.disConnectServer();
                } else {
                    logger.info("JNXX_NO为空！");
                }
            } else {
                logger.info("AJ_CODE为空！");
            }
        } else {
            logger.info("请求参数中BUSINESS_CODE或者FIELD01为空");
        }
        return ajaxJsonActionItem.setAjaxReturnUrl("http://116.132.30.30:3366/temp/" + this.fileName);
    }

    public String getRootPath() {
        String classpath = getDzhtPDFAction.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    private static docClient getDocClient() {
        docClient client = new docClient();
        String upIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int updocPort = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(upIp, updocPort, "libo", "888888") ? client : null;
    }

    private String getFilePath(DBExecuteTranMgr dbTran, String aj_code, String jnxxNo) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(aj_code, jnxxNo);
        String fileName = dbTran.getFirstSQLFieldValue("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + aj_code + "' AND JNXX_NO='" + jnxxNo + "'");
        ajxxJnxxPath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
        return ajxxJnxxPath;
    }

    private String getJnxxNo(DBExecuteTranMgr dbTran, Map<String, String> dataMap, String vName) {
        String aj_type = dataMap.get("AJ_TYPE");
        logger.info("AJ_TYPE:" + aj_type);
        return dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE VNAME = '" + vName + "' AND AJ_TYPE='" + aj_type + "'");
    }

    private String getAjcode(DBExecuteTranMgr dbTran, String business_code, String field01, Map<String, String> dataMap) {
        String aj_type = getAjTypeByBusiness(dbTran, business_code);
        logger.info("aj_type:" + aj_type);
        String ajcodesql = "";
        if (BasicStringUtil.isNotNullString(aj_type)) {
            dataMap.put("AJ_TYPE", aj_type);
            ajcodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + aj_type + "' AND FIELD01='" + field01 + "'";
        }
        return dbTran.getFirstSQLFieldValue(ajcodesql);
    }

    private String getAjTypeByBusiness(DBExecuteTranMgr dbTran, String business_code) {
        String ajtypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + business_code + "')";
        return dbTran.getFirstSQLFieldValue(ajtypeSql);
    }
}
