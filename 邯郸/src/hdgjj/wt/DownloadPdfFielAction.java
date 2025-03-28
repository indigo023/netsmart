package hdgjj.wt;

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
import systemconfig.systemConfigMgr;
import util.DocumentUtil;
import util.FileToBase64;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class DownloadPdfFielAction
        implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(DownloadPdfFielAction.class.getName());
    String fileName = "";

    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        logger.info("进入DownloadPdfFielAction接口成功!");

        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");

        String ajcode = request.getParameter("ajcode");
        String jnxxno = request.getParameter("jnxxno");
        Map<String, String> resultMap = new HashMap();
        LoginUtil util = new LoginUtil();
        util.AutoLogin(request, "libo", true);

        logger.info("请求参数中ajcode:" + ajcode + "--jnxxno:" + jnxxno);

        if ((BasicStringUtil.isNotNullString(ajcode)) && (BasicStringUtil.isNotNullString(jnxxno))) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DownloadPdfFielAction.class.getName());

            Map dataMap = new HashMap();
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
                                String filePath = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", fileName);
                                try {
                                    String base64 = FileToBase64.encodeBase64File(filePath);
                                    if (base64!=null){
                                        resultMap.put("code","1");
                                        resultMap.put("data",base64);
                                        resultMap.put("message","base64转码成功！");
                                        logger.info("base64转码成功！");
                                    }else {
                                        logger.info("base64转码失败！");
                                        resultMap.put("code","0");
                                        resultMap.put("message","base64转码失败！");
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
            logger.info("请求参数中BUSINESS_CODE或者FIELD01为空");
        }


        ajaxJsonActionItem.setAjaxContentType("text/html;charset=utf-8");
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        return true;

    }

    public String getRootPath() {
        String classpath = DownloadPdfFielAction.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    private static docClient getDocClient() {
        docClient client = new docClient();
        String upIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int updocPort = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(upIp, updocPort, "libo", "888888") ? client : null;
    }


}