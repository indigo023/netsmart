package czgjjnw;

import UserMgr.LoginUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import sun.misc.BASE64Encoder;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;

public class DownloadPdfFielAction
        implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(DownloadPdfFielAction.class.getName());
    String fileName = "";

    private static String getRootPath() {
        String classpath = DownloadPdfFielAction.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    private static docClient getDocClient() {
        docClient client = new docClient();
        String upIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int updocPort = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(upIp, updocPort, "libo", "888888") ? client : null;
    }

    private static String encodeBase64File(String path) throws Exception {
        File file = new File(path);
        FileInputStream inputFile = new FileInputStream(file);
        byte[] buffer = new byte[(int) file.length()];
        inputFile.read(buffer);
        inputFile.close();
        return (new BASE64Encoder()).encode(buffer);
    }

    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        logger.info("进入DownloadPdfFielAction接口成功!");

        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DownloadPdfFielAction.class.getName());


        String field01 = request.getParameter("field01");
        String field03 = request.getParameter("field03");
        String file_code = request.getParameter("file_code");

        Map<String, String> resultMap = new HashMap();
        LoginUtil util = new LoginUtil();
        util.AutoLogin(request, "libo", true);

        String ajtype = getAjTypeByBusiness(dbTran, field03);
        if (BasicStringUtil.isNotNullString(ajtype)) {
            String ajcode = getAjcode(dbTran, field01, ajtype);
            if (BasicStringUtil.isNotNullString(ajcode)) {
                String jnxxno = getJnxxNo(dbTran, ajtype, file_code);
                if (BasicStringUtil.isNotNullString(jnxxno)) {
                    if ((BasicStringUtil.isNotNullString(ajcode)) && (BasicStringUtil.isNotNullString(jnxxno))) {
                        logger.info("AJ_CODE:" + ajcode);
                        if (BasicStringUtil.isNotNullString(ajcode)) {
                            logger.info("jnxxNo:" + jnxxno);
                            if (BasicStringUtil.isNotNullString(jnxxno)) {
                                String selFileSql = "SELECT PAGE_NO,FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajcode + "' AND JNXX_NO='" + jnxxno + "'";
                                Map map = dbTran.getSelectSQLFieldMap(selFileSql);
                                String pageNo = (String) map.get("PAGE_NO");
                                this.fileName = ((String) map.get("FILE_NAME"));

                                docClient client = getDocClient();
                                if (client != null) {
                                    logger.info("链接文档服务器成功--");
                                    if (client.openDocument(ajcode, jnxxno, 1)) {
                                        logger.info("打开案卷目录成功--" + ajcode + "---" + jnxxno);
                                        String rootPath = getRootPath();
                                        logger.info("rootPath:" + rootPath);
                                        if (client.loadFile(Integer.parseInt(pageNo), BasicFileUtil.getMakeFilePath(rootPath, "temp", fileName))) {
                                            String filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", fileName);
                                            try {
                                                String base64 = encodeBase64File(filePath);
                                                if (base64 != null) {
                                                    resultMap.put("code", "1");
                                                    resultMap.put("data", base64);
                                                    resultMap.put("message", "base64转码成功！");
                                                    logger.info("base64转码成功！");
                                                } else {
                                                    logger.info("base64转码失败！");
                                                    resultMap.put("code", "0");
                                                    resultMap.put("message", "base64转码失败！");
                                                }
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        } else {
                                            logger.info("文件下载失败！");
                                        }
                                    } else {
                                        logger.info("打开案卷目录失败--" + ajcode + "---" + jnxxno);
                                        logger.info("打开案卷目录失败！" + client.getMessage());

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
                        logger.info("案卷不存在！");
                        resultMap.put("code", "0");
                        resultMap.put("message", "案卷不存在！");
                    }
                } else {
                    logger.info("目录不存在！");
                    resultMap.put("code", "0");
                    resultMap.put("message", "目录不存在！");
                }
            } else {
                logger.info("档案不存在！");
                resultMap.put("code", "0");
                resultMap.put("message", "档案不存在！");
            }
        } else {
            logger.info("ajType为空！");
            resultMap.put("code", "0");
            resultMap.put("message", "ajType为空！");
        }


        ajaxJsonActionItem.setAjaxContentType("text/html;charset=utf-8");
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        return true;

    }

    private String getJnxxNo(DBExecuteTranMgr dbTranMgr, String ajtype, String FILE_CODE) {
        String getJnxxSql = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE= '" + ajtype + "' AND FILE_CODE = '" + FILE_CODE + "'";
        return dbTranMgr.getFirstSQLFieldValue(getJnxxSql);
    }

    private String getAjcode(DBExecuteTranMgr dbTranMgr, String field01, String ajtype) {
        String ajcodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajtype + "' AND FIELD01='" + field01 + "'";
        return dbTranMgr.getFirstSQLFieldValue(ajcodesql);
    }

    private String getAjTypeByBusiness(DBExecuteTranMgr dbTranMgr, String FIELD03) {
        String ajtypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + FIELD03 + "')";
        return dbTranMgr.getFirstSQLFieldValue(ajtypeSql);
    }


}