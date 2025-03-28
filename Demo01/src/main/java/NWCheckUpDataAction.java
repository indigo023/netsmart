//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//


import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import httpvardefine.ApplicationDefine;
import httpvardefine.RequestDefine;
import httpvardefine.UploadFileField;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Vector;

public class NWCheckUpDataAction implements AjaxJsonInterface {
    private static Logger logger = Logger.getLogger("wt.CheckUpDataAction");
    private static String code = "0";
    private static String message = "转移档案失败";
    private static String BUSINESSCODE = "grrzk";
    private DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("wt.NWCheckUpDataAction");

    public NWCheckUpDataAction() {
    }

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        boolean createFlag = false;
        String isHaveFileSql = "";
        JSONObject reqJson = new JSONObject();
        Map resultMap = new HashMap();
        String fileTempPath = "";
        Vector vcFile = RequestDefine.getUploadFile(request);
        if (vcFile != null && vcFile.size() == 1) {
            UploadFileField field00 = (UploadFileField)vcFile.get(0);
            logger.info("field00.uploadFilePath:---------------" + field00.uploadFilePath);
            fileTempPath = field00.uploadFilePath;
        }

        System.out.println(request.getQueryString());
        String mode = request.getParameter("mode");
        String ajcode = request.getParameter("ajcode");
        String ajtype = request.getParameter("ajtype");
        String businesscode = request.getParameter("businesscode");
        reqJson.put("mode", mode);
        reqJson.put("ajcode", ajcode);
        reqJson.put("ajtype", ajtype);
        reqJson.put("businesscode", businesscode);
        String docsvraddr = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        String docsvrport = systemConfigMgr.getConfigString("docsvrconfig.docsvrport");
        docClient client = new docClient();
        boolean connectServer = client.connectServer(docsvraddr, Integer.valueOf(docsvrport), "libo", "888888");
        if (connectServer) {
            if ("create".equals(mode)) {
                if (this.createAjxx(reqJson, request, client, fileTempPath)) {
                    System.out.println("创建档案成功");
                    message = "创建档案成功";
                    code = "1";
                }
            } else if ("append".equals(mode)) {
                isHaveFileSql = "SELECT * FROM  WHERE AJ_CODE = '" + ajcode + "'";
                if (DBExecuteMgr.isExistsData(isHaveFileSql) && this.appendFile(reqJson, request, client, fileTempPath)) {
                    System.out.println("添加文件成功");
                    if (DBExecuteMgr.isExistsData("select count(*) from user_tables where table_name = 'WT_UPDATE_JNXX'")) {
                        DBExecuteMgr.ExecuteUpdateSQL("DELETE WT_UPDATE_JNXX WHERE AJ_CODE = '" + (String)reqJson.get("ajcode") + "'");
                    }

                    Map selMap = this.dbTranMgr.getSelectSQLFieldMap("SELECT FIELD01,FIELD02 FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajcode + "'");
                    String wtfield01 = (String)selMap.get("FIELD01");
                    String field02 = (String)selMap.get("FIELD02");
                    logger.info("该笔案卷的流水号为 ：" + wtfield01);
                    if (BUSINESSCODE.equals(businesscode) && wtfield01.contains(".wt")) {
                        String field01 = wtfield01.substring(0, wtfield01.indexOf("."));
                        logger.info("截取后字符串为 ：" + field01);
                        logger.info("updatesql1:UPDATE LOAN_MAIN_AJXX SET FIELD01 = '" + field01 + ".bak',FIELD02= '" + field02 + ".bak' WHERE FIELD01 = '" + field01 + "'");
                        if (this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD01 = '" + field01 + ".bak',FIELD02= '" + field02 + ".bak' WHERE FIELD01 = '" + field01 + "'")) {
                            System.out.println("原先案卷已废除");
                            logger.info("updatesql2:UPDATE LOAN_MAIN_AJXX SET FIELD01 = '" + field01 + "' WHERE FIELD01 = '" + field01 + ".wt'");
                            this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD01 = '" + field01 + "' WHERE FIELD01 = '" + field01 + ".wt'");
                        }
                    }

                    message = "添加文件成功";
                    code = "1";
                }
            } else {
                message = "未知的模式";
            }
        } else {
            message = "文档服务器连接失败";
        }

        client.closeDocument();
        client.disConnectServer();
        resultMap.put("code", code);
        resultMap.put("message", message);
        actionItem.setAjaxReturnMap(resultMap);
        return false;
    }

    private boolean appendFile(JSONObject reqJson, HttpServletRequest request, docClient client, String fileTempPath) {
        boolean bRet = false;
        String businessCode = (String)reqJson.get("businesscode");
        String ajCode = (String)reqJson.get("ajcode");
        String ajType = (String)reqJson.get("ajtype");
        if (!BasicStringUtil.isNullString(businessCode, ajCode, ajType)) {
            String ajCodeDir = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode);
            if (!BasicFileUtil.isExistFolder(ajCodeDir)) {
                BasicFileUtil.makeDirectory(ajCodeDir);
            }

            String zipPath = BasicFileUtil.getMakeFilePath(ajCodeDir, "scanbatch.zip");
            BasicFileUtil.CopyFile(fileTempPath, zipPath);
            if (BasicFileUtil.isExistFile(zipPath)) {
                if (client.scanCleanFile(ajCode)) {
                    logger.info("清除file成功");
                    if (client.scanBatchFile(ajCode, zipPath)) {
                        logger.info("上传batch成功");
                        bRet = true;
                    } else {
                        message = "上传batch失败:" + client.getMessage();
                        logger.info(message);
                    }
                } else {
                    message = "清除文件失败";
                }
            } else {
                message = "base解析失败";
            }
        } else {
            message = "参数不全";
        }

        return bRet;
    }

    private boolean createAjxx(JSONObject reqJson, HttpServletRequest request, docClient client, String fileTempPath) {
        boolean bRet = false;
        String businessCode = (String)reqJson.get("businesscode");
        String ajCode = (String)reqJson.get("ajcode");
        String ajType = (String)reqJson.get("ajtype");
        if (!BasicStringUtil.isNullString(businessCode, ajCode, ajType)) {
            String ajCodeDir = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode);
            if (!BasicFileUtil.isExistFolder(ajCodeDir)) {
                BasicFileUtil.makeDirectory(ajCodeDir);
            }

            String filePath = BasicFileUtil.getMakeFilePath(ajCodeDir, "checkupdata.xml");
            BasicFileUtil.CopyFile(fileTempPath, filePath);
            if (BasicFileUtil.isExistFile(filePath)) {
                SAXReader reader = new SAXReader();
                Document doc = null;

                try {
                    doc = reader.read("file:" + filePath);
                } catch (DocumentException var18) {
                    var18.printStackTrace();
                }

                new HashMap();
                Element root = doc.getRootElement();
                String ajxxEleStr = root.elementText("ajxx");
                if (this.dbTranMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'")) {
                    Map ajxxMap = this.dbTranMgr.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'");
                    String ajScanMan = (String)ajxxMap.get("AJ_SCANMAN");
                    if (!"wx".equals(ajScanMan) && !"wt".equals(ajScanMan) && !"app".equals(ajScanMan) && !"wt_gpy".equals(ajScanMan)) {
                        message = "内网存在不是网厅创建的相同档案";
                    } else if ("29".equals((String)ajxxMap.get("FLAG"))) {
                        message = "该档案已经审批通过，不允许再更改";
                    } else if (client.deleteMultDocument(ajCode)) {
                        bRet = true;
                    } else {
                        message = "删除内网档案失败";
                    }
                } else {
                    bRet = true;
                }

                if (bRet) {
                    if (this.dbTranMgr.ExecuteUpdateOnlyoneSQL(ajxxEleStr)) {
                        Iterator i = root.elementIterator("jnxx");

                        while(i.hasNext()) {
                            Element foo = (Element)i.next();
                            if (!this.dbTranMgr.ExecuteUpdateOnlyoneSQL(foo.getText())) {
                                message = "JNXX插入失败！";
                                bRet = false;
                                break;
                            }
                        }

                        if (bRet) {
                            String nwAjType = this.dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
                            if (!ajType.equals(nwAjType)) {
                                this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET AJ_TYPE = '" + nwAjType + "' WHERE AJ_CODE = '" + ajCode + "'");
                                this.dbTranMgr.ExecuteUpdateSQL("UPDATE  SET AJ_TYPE = '" + nwAjType + "' WHERE AJ_CODE = '" + ajCode + "'");
                            }
                        }
                    } else {
                        bRet = false;
                        message = "AJXX插入失败";
                    }
                }
            } else {
                message = "解析base xml失败";
            }
        } else {
            message = "参数不全";
        }

        return bRet;
    }
}
