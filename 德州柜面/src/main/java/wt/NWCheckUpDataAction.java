package wt;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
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

    private DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("wt.NWCheckUpDataAction");

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        boolean createFlag = false;
        JSONObject reqJson = new JSONObject();
        Map<Object, Object> resultMap = new HashMap<Object, Object>();
        String fileTempPath = "";
        Vector<UploadFileField> vcFile = RequestDefine.getUploadFile(request);
        if (vcFile != null && vcFile.size() == 1) {
            UploadFileField field00 = vcFile.get(0);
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
        boolean connectServer = client.connectServer(docsvraddr, Integer.valueOf(docsvrport).intValue(), "libo",
                "888888");
        if (connectServer) {
            if ("create".equals(mode)) {
                if (createAjxx(reqJson, request, client, fileTempPath)) {
                    System.out.println("创建档案成功");
                    message = "创建档案成功";
                    code = "1";
                }
            } else if ("append".equals(mode)) {
                if (appendFile(reqJson, request, client, fileTempPath)) {
                    System.out.println("添加文件成功");
                    if (this.dbTranMgr.isExistsData("select count(*) from user_tables where table_name = 'WT_UPDATE_JNXX'"))
                        this.dbTranMgr.ExecuteUpdateSQL("DELETE WT_UPDATE_JNXX WHERE AJ_CODE = '" + (String)reqJson.get("ajcode") + "'");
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
            String ajCodeDir = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"),
                    ajCode);
            if (!BasicFileUtil.isExistFolder(ajCodeDir))
                BasicFileUtil.makeDirectory(ajCodeDir);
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
            String ajCodeDir = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"),
                    ajCode);
            if (!BasicFileUtil.isExistFolder(ajCodeDir))
                BasicFileUtil.makeDirectory(ajCodeDir);
            String filePath = BasicFileUtil.getMakeFilePath(ajCodeDir, "checkupdata.xml");
            BasicFileUtil.CopyFile(fileTempPath, filePath);
            if (BasicFileUtil.isExistFile(filePath)) {
                SAXReader reader = new SAXReader();
                Document doc = null;
                try {
                    doc = reader.read("file:" + filePath);
                } catch (DocumentException e) {
                    e.printStackTrace();
                }
                Map<Object, Object> datamap = new HashMap<Object, Object>();
                Element root = doc.getRootElement();
                String ajxxEleStr = root.elementText("ajxx");
                if (this.dbTranMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'")) {
                    Map ajxxMap = this.dbTranMgr
                            .getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'");
                    String ajScanMan = (String)ajxxMap.get("AJ_SCANMAN");
                    if ("wx".equals(ajScanMan) || "wt".equals(ajScanMan) || "app".equals(ajScanMan)|| "admin".equals(ajScanMan)) {
                        if ("29".equals(ajxxMap.get("FLAG"))) {
                            message = "该档案已经审批通过，不允许再更改";
                        } else if (client.deleteMultDocument(ajCode)) {
                            bRet = true;
                        } else {
                            message = "删除内网档案失败";
                        }
                    } else {
                        message = "内网存在不是网厅创建的相同档案";
                    }
                } else {
                    bRet = true;
                }
                if (bRet)
                    if (this.dbTranMgr.ExecuteUpdateOnlyoneSQL(ajxxEleStr)) {
                        for (Iterator<Element> i = root.elementIterator("jnxx"); i.hasNext(); ) {
                            Element foo = i.next();
                            if (!this.dbTranMgr.ExecuteUpdateOnlyoneSQL(foo.getText())) {
                                message = "JNXX插入失败！";
                                bRet = false;
                                break;
                            }
                        }
                        if (bRet) {
                            String nwAjType = this.dbTranMgr.getFirstSQLFieldValue(
                                    "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINES S WHERE BUSINESS_CODE='" +
                                            businessCode + "')");
                            if (!ajType.equals(nwAjType)) {
                                this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET AJ_TYPE = '" +
                                        nwAjType + "' WHERE AJ_CODE = '" + ajCode + "'");
                                this.dbTranMgr.ExecuteUpdateSQL("UPDATE  SET AJ_TYPE = '" + nwAjType +
                                        "' WHERE AJ_CODE = '" + ajCode + "'");
                            }
                        }
                    } else {
                        bRet = false;
                        message = "AJXX插入失败";
                    }
            } else {
                message = "解析base xml失败";
            }
        } else {
            message = "参数不全";
        }
        return bRet;
    }

    public static boolean CreateAjxx(cnfDBExecuteTranMgr neiwang, Map ajxxMap) {
        String ajxxSql2 = "INSERT INTO LOAN_MAIN_AJXX(AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_DESC,AJ_FILE,AJ_JNXXPAGE,AJ_ROOM,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,HANDTAKE_WKBL,BOX_WKBL,BOX_DOC_POS,AJ_HREF,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,BACKUP_FLAG,UPDATE_TIME,CREATE_TIME) VALUES('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_DATE}','{:AJ_TYPE}','{:AJ_BRANCH}','{:AJ_NO}',{:AJ_ONEEVENT},{:AJ_SAVETIME},'{:AJ_DESC}','0',{:AJ_JNXXPAGE},'{:AJ_ROOM}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SCANDATE}',100,'{:HANDTAKE_WKBL}','{:BOX_WKBL}',{:BOX_DOC_POS},'{:AJ_HREF}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}','{:FIELD12}','{:FIELD13}','{:FIELD14}','{:FIELD15}','{:FIELD16}','{:FIELD17}','{:FIELD18}','{:FIELD19}','{:FIELD20}','{:FIELD21}','{:FIELD22}','{:FIELD23}','{:FIELD24}','{:FIELD25}','{:FIELD26}','{:FIELD27}','{:FIELD28}','{:FIELD29}','{:FIELD30}','{:BACKUP_FLAG}',to_date('{:UPDATE_TIME}','yyyy-MM-dd hh24:mi:ss'),to_date('{:CREATE_TIME}','yyyy-MM-dd hh24:mi:ss'))";
        String parseString = BasicParamString.getParseString(ajxxSql2, ajxxMap);
        System.out.println("parseAjxxString:" + parseString);
        return neiwang.ExecuteUpdateOnlyoneSQL(parseString);
    }

    public static boolean CreateJnxx(Map jnxxMap, cnfDBExecuteTranMgr neiwang, String ajType) {
        boolean insertFlag = false;
        String insertJnxxSql = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,JNXX_DATE,JNXX_DOCNO,JNXX_TITLE,JNXX_PAPER,JNXX_DESC,JNXX_PAGES,JNXX_PAGESNO,DOC_FLAG,IMAGE_FLAG,PROCESS_FLAG,MODIFY_FLAG,MODIFY_MAN,MODIFY_TIME,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}',{:AJ_ONEEVENT},'{:JNXX_DATE}','{:JNXX_DOCNO}','{:JNXX_TITLE}',{:JNXX_PAPER},'{:JNXX_DESC}',{:JNXX_PAGES},{:JNXX_PAGESNO},{:DOC_FLAG},{:IMAGE_FLAG},{:PROCESS_FLAG},{:MODIFY_FLAG},'{:MODIFY_MAN}',to_date('{:MODIFY_TIME}','yyyy-MM-dd hh24:mi:ss'),'{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}')";
        for (int i = 1; i < jnxxMap.size(); i++) {
            ((Map<String, String>)jnxxMap.get(String.valueOf(i))).put("AJ_TYPE", ajType);
            boolean existsData = neiwang.isExistsData(BasicParamString.getParseString(
                    "SELECT * FROM  WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}",
                    (Map)jnxxMap.get(String.valueOf(i))));
            if (!existsData) {
                if (neiwang.ExecuteUpdateOnlyoneSQL(
                        BasicParamString.getParseString(insertJnxxSql, (Map)jnxxMap.get(String.valueOf(i))))) {
                    insertFlag = true;
                } else {
                    System.out.println("创建目录失败");
                    return false;
                }
            } else {
                insertFlag = true;
            }
        }
        return insertFlag;
    }
}
