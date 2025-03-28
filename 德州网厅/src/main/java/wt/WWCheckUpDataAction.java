package wt;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicSplitStringUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import httpvardefine.ApplicationDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;
import util.CommonUtil;
import util.uploadFileUtil;
import wt.dzgjj.util.WriteErrorLogUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class WWCheckUpDataAction implements AjaxJsonInterface {
    private String code = "0";

    private String message = "转移档案失败";

    private final Logger logger = Logger.getLogger("wt.WWCheckUpDataAction");

    private final String source = systemConfigMgr.getConfigString("RSA.source");

    private final String urlstr = systemConfigMgr.getConfigString("nwhostAddr") + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=NWCheckUpDataAction&JsFrame=miniui&vailduserlogin=false";

    private final DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("wt.WWCheckUpDataAction");

    private static JSONObject postJson(String address, JSONObject json) {
        PrintWriter out = null;
        try {
            URL url = new URL(address);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setRequestMethod("POST");
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.connect();
            OutputStreamWriter outWriter = new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8);
            out = new PrintWriter(outWriter);
            out.print(json.toString());
            out.flush();
            out.close();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuffer sb = new StringBuffer();
            String lines;
            while ((lines = reader.readLine()) != null) {
                lines = new String(lines.getBytes(), StandardCharsets.UTF_8);
                sb.append(lines);
            }
            JSONObject resultJson = JSONObject.fromObject(sb.toString());
            reader.close();
            connection.disconnect();
            return resultJson;
        } catch (MalformedURLException var10) {
            var10.printStackTrace();
        } catch (UnsupportedEncodingException var11) {
            var11.printStackTrace();
        } catch (IOException var12) {
            var12.printStackTrace();
        }
        return null;
    }

    private static void Parameter(Map<String, String> map) {
        HashMap<String, String> toMap = new HashMap<>();
        toMap.put("JKLX", "MODE");
        toMap.put("YWLXDM", "BUSINESS_CODE");
        toMap.put("YWBLJGDM", "AJ_BRANCH");
        toMap.put("YWCSJGDM", "AJ_SCANBRANCH");
        toMap.put("BLQD", "USER");
        toMap.put("YWLCDM", "FLOW_CODE");
        toMap.put("AJTM", "AJ_NAME");
        toMap.put("YWRQ", "AJ_DATE");
        toMap.put("TIME", "TIME");
        toMap.put("YWLSH", "FIELD01");
        toMap.put("ZJHM", "FIELD02");
        toMap.put("DWZH", "FIELD03");
        toMap.put("GRZH", "FIELD04");
        toMap.put("JKHTBH", "FIELD05");
        toMap.put("HDDZ", "CALLBACK_URL");
        if (map.get("BUSINESS_CODE") == null && map.get("YWLXDM") != null) {
            Iterator<Map.Entry<String, String>> var2 = map.entrySet().iterator();
            while (var2.hasNext()) {
                Map.Entry<String, String> entry = var2.next();
                String mapKey = entry.getKey();
                String mapValue = toMap.get(mapKey);
                if (mapValue != null) {
                    System.out.println(mapKey + "：" + mapValue);
                    map.put(mapValue, map.remove(mapKey));
                }
            }
        }
    }

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        WriteErrorLogUtil.writeErrLog("WWCheckUpDataAction", "ajaxExecute", request.getQueryString(), "wtLog", "wtLog.txt");
        boolean bRet = false;
        String encodeData = request.getParameter("encodeData");
        String field01 = "";
        String businessCode = "";
        String newField01 = "";
        boolean changeField01 = true;
        if (BasicStringUtil.isNullString(encodeData)) {
            System.out.println("encodeData为空，不进行RSA加解密");
            field01 = request.getParameter("field01");
            businessCode = request.getParameter("business_code");
            newField01 = request.getParameter("newField01");
            System.out.println("newField01:" + newField01);
            if (BasicStringUtil.isNullString(newField01)) {
                newField01 = request.getParameter("newfield01");
                if (BasicStringUtil.isNullString(newField01))
                    changeField01 = false;
            }
            System.out.println("newField01:" + newField01);
        } else {
            System.out.println("encodeData不为空，进行RSA加解密");
            Map<String, String> decodeMap = CommonUtil.getRSAdecodeData(encodeData);
            Parameter(decodeMap);
            field01 = decodeMap.get("FIELD01");
            businessCode = decodeMap.get("BUSINESS_CODE");
            newField01 = decodeMap.get("NEWFIELD01");
            if (BasicStringUtil.isNullString(newField01)) {
                newField01 = decodeMap.get("newfield01");
                if (BasicStringUtil.isNullString(newField01))
                    changeField01 = false;
            }
            System.out.println("newField01:" + newField01);
        }
        String ajType = "";
        String messageType = "";
        Map<Object, Object> resultMap = new HashMap<>();
        System.out.println("+++++++++++++++field01：" + field01 + ",business_code:" + businessCode + ",newField01:" + newField01);
        if (BasicStringUtil.isNotNullString(field01, businessCode)) {
            String ajCode = this.dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + businessCode + "'))  ");
            ajType = this.dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
            System.out.println("-----------------------------被转移外网档案aj_code为：  " + ajCode);
            String existSql = "SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "'";
            if (BasicStringUtil.isNotNullString(ajCode)) {
                if (changeField01) {
                    String upSql = "UPDATE LOAN_MAIN_AJXX SET FIELD01 = '" + newField01 + "',FIELD20='" + field01 + "' WHERE FIELD01 = '" + field01 + "'";
                    System.out.println(upSql);
                    if ("dzgjjwt".equals(systemConfigMgr.getConfigString("RSA.source"))) {
                        String str1 = "UPDATE LOAN_MAIN_AJXX SET FIELD01 = '" + newField01 + "_QMZL',FIELD20='" + field01 + "_QMZL' WHERE FIELD01 = '" + field01 + "_QMZL'";
                        String str2 = "select * from loan_main_ajxx where FIELD01 = '" + field01 + "_QMZL' and FIELD03 = 'QMZL'";
                        if (this.dbTranMgr.isExistsData(str2) && !this.dbTranMgr.ExecuteUpdateOnlyoneSQL(str1)) {
                            System.out.println("更新流水号失败");
                            messageType = "更新流水号失败";
                            resultMap.put("code", Integer.valueOf(0));
                            resultMap.put("message", messageType);
                            actionItem.setAjaxReturnMap(resultMap);
                            return false;
                        }
                    }
                    if (!this.dbTranMgr.ExecuteUpdateOnlyoneSQL(upSql)) {
                        System.out.println("更新流水号失败");
                        messageType = "更新流水号失败";
                        resultMap.put("code", Integer.valueOf(0));
                        resultMap.put("message", messageType);
                        actionItem.setAjaxReturnMap(resultMap);
                        return false;
                    }
                }
                if (this.dbTranMgr.getRowCount(existSql) <= 0) {
                    System.out.println("外网没有提交图片，无法转移");
                    messageType = "外网没有提交图片，无法转移";
                    resultMap.put("code", Integer.valueOf(0));
                    resultMap.put("message", messageType);
                    actionItem.setAjaxReturnMap(resultMap);
                    return true;
                }
                Map ajxxMap = this.dbTranMgr.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                String QMupSql = null;
                Map jnxxMap = this.dbTranMgr.ExecuteSelectAllSQL("SELECT * FROM  WHERE AJ_CODE='" + ajCode + "'");
                String ajCodeDir = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode);
                if (!BasicFileUtil.isExistFolder(ajCodeDir))
                    BasicFileUtil.makeDirectory(ajCodeDir);
                if (ajxxMap.size() > 0) {
                    if (createAjxx(ajxxMap, jnxxMap, ajCodeDir, businessCode, ajCode, ajType)) {
                        if (appendFile(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode, businessCode, ajType, jnxxMap)) {
                            this.code = "1";
                            this.message = "推送文件成功";
                            String updateSql = "UPDATE LOAN_MAIN_AJXX SET FLAG = '9' WHERE FIELD01= '{:FIELD01}' AND FIELD02='{:FIELD02}' AND FIELD03='{:FIELD03}'";
                            DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, ajxxMap));
                            BasicFileUtil.deleteFolder(BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode + "-append"));
                        } else {
                            this.message = "推送文件失败！";
                        }
                    } else {
                        this.message = "创建档案失败！";
                    }
                } else {
                    this.message = "档案没有图片，不能转移，" + field01 + "，业务代码为" + businessCode + "的档案";
                }
            } else {
                this.message = "ajcode为空！";
            }
        } else {
            this.message = "field01/business_code/user均不能为空。";
        }
        resultMap.put("code", this.code);
        resultMap.put("message", this.message);
        actionItem.setAjaxReturnMap(resultMap);
        return false;
    }

    private boolean appendFile(String tempPath, String ajCode, String businessCode, String ajType, Map jnxxMap) {
        boolean bRet = false;
        String ajCodeAppendDir = BasicFileUtil.getMakeFilePath(tempPath, ajCode + "-append");
        if (!BasicFileUtil.isExistFolder(ajCodeAppendDir))
            BasicFileUtil.makeDirectory(ajCodeAppendDir);
        Element root = DocumentHelper.createElement("scanfiles");
        Document document = DocumentHelper.createDocument(root);
        Element jnxxnoEle = root.addElement("jnxxno");
        Element batchSubmitFileNotCleanJnxxEle = root.addElement("batchSubmitFileNotCleanJnxx");
        batchSubmitFileNotCleanJnxxEle.addText("true");
        String xmlPath = BasicFileUtil.getMakeFilePath(ajCodeAppendDir, "scanbatch.xml");
        String zipPath = BasicFileUtil.getMakeFilePath(ajCodeAppendDir, "scanbatch.zip");
        List<String> files = new ArrayList();
        docClient client = new docClient();
        String jnxxNo = "";
        new HashMap<>();
        new HashMap<>();
        String fileName = "";
        String docsvraddr = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        String docsvrport = systemConfigMgr.getConfigString("docsvrconfig.docsvrport");
        boolean connectServer = client.connectServer(docsvraddr, Integer.valueOf(docsvrport).intValue(), "libo", "888888");
        if (connectServer) {
            if (client.setLocalDirectory(ajCodeAppendDir)) {
                Map jnxxMapCell = null;
                for (int i = 1; i < jnxxMap.size(); i++) {
                    Element element = root.addElement("jnxx");
                    jnxxMapCell = (Map) jnxxMap.get(String.valueOf(i));
                    jnxxNo = (String) jnxxMapCell.get("JNXX_NO");
                    if (i == 1) {
                        jnxxnoEle.addText(jnxxNo);
                    } else {
                        jnxxnoEle.addText("," + jnxxNo);
                    }
                    if (!client.openDocument(ajCode, jnxxNo, 1)) {
                        this.message = "案卷打开失败";
                        break;
                    }
                    Map fileMap = this.dbTranMgr.ExecuteSelectAllSQL(BasicParamString.getParseString("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO} ORDER BY JNXX_NO,PAGE_NO", jnxxMapCell));
                    for (int j = 1; j < fileMap.size(); j++) {
                        Element fileEle = element.addElement("file");
                        Map fileMapCell = (Map) fileMap.get(String.valueOf(j));
                        fileName = client.loadFile(j);
                        if (BasicStringUtil.isNotNullString((String) fileMapCell.get("FILE_DESC"))) {
                            fileEle.addText(fileName + "?FILE_DESC=" + fileMapCell.get("FILE_DESC"));
                            System.out.println("file:" + fileEle.getText());
                        } else {
                            fileEle.addText(fileName);
                        }
                        files.add(fileName);
                    }
                }
                OutputFormat format = new OutputFormat("   ", true, "GB2312");
                Element jnxxEle = null;
                System.out.println("filePath:" + ajCodeAppendDir);
                System.out.println("zipPath:" + zipPath);
                System.out.println("files:" + files);
                try {
                    XMLWriter writer = new XMLWriter(new FileOutputStream(new File(xmlPath)), format);
                    writer.write(document);
                    files.add(xmlPath);
                    zipFiles(ajCodeAppendDir, files, new File(zipPath));
                    writer.close();
                    if (BasicFileUtil.isExistFile(zipPath))
                        bRet = true;
                } catch (UnsupportedEncodingException var28) {
                    var28.printStackTrace();
                } catch (FileNotFoundException var29) {
                    var29.printStackTrace();
                } catch (IOException var30) {
                    var30.printStackTrace();
                }
            } else {
                this.message = "设置工作目录失败";
            }
        } else {
            this.message = "文档服务器连接失败！";
        }
        client.closeDocument();
        client.disConnectServer();
        if (bRet) {
            bRet = transZip(zipPath, ajCode, ajType, businessCode);
        }
        return bRet;
    }

    private boolean transZip(String zipPath, String ajCode, String ajType, String businessCode) {
        boolean bRet = false;
        String url = this.urlstr + "&mode=append&businesscode=" + businessCode + "&ajtype=" + ajType + "&ajcode=" + ajCode;
        String upResult = "";
        try {
            upResult = uploadFileUtil.uploadFile(new File(zipPath), url);
        } catch (IOException var9) {
            var9.printStackTrace();
        }
        JSONObject jsonText = JSONObject.fromObject(upResult);
        bRet = "1".equals(jsonText.get("code").toString());
        return bRet;
    }

    private void zipFiles(String filePath, List<String> srcfile, File zipfile) {
        byte[] buf = new byte[1024];
        try {
            ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zipfile));
            for (int i = 0; i < srcfile.size(); i++) {
                this.logger.info(srcfile.get(i));
                File file = new File(srcfile.get(i));
                FileInputStream in = new FileInputStream(BasicFileUtil.getMakeFilePath(filePath, file.getName()));
                out.putNextEntry(new ZipEntry(file.getName()));
                int len;
                while ((len = in.read(buf)) > 0)
                    out.write(buf, 0, len);
                out.closeEntry();
                in.close();
            }
            out.close();
            System.out.println("压缩完成.");
        } catch (Exception var10) {
            var10.printStackTrace();
        }
    }

    private boolean createAjxx(Map ajxxMap, Map jnxxMap, String ajCodeDir, String businessCode, String ajCode, String ajType) {
        Element root = DocumentHelper.createElement("checkupdata");
        Document document = DocumentHelper.createDocument(root);
        writeAjxxDoc(root, ajxxMap);
        writeJnxxDoc(root, jnxxMap);
        String xmlPath = BasicFileUtil.getMakeFilePath(ajCodeDir, "checkupdata.xml");
        OutputFormat format = new OutputFormat("", true, "GB2312");
        XMLWriter writer = null;
        try {
            writer = new XMLWriter(new FileOutputStream(new File(xmlPath)), format);
            writer.write(document);
            writer.close();
        } catch (UnsupportedEncodingException var16) {
            var16.printStackTrace();
        } catch (FileNotFoundException var17) {
            var17.printStackTrace();
        } catch (IOException var18) {
            var18.printStackTrace();
        }
        String url = this.urlstr + "&mode=create&businesscode=" + businessCode + "&ajtype=" + ajType + "&ajcode=" + ajCode;
        String upResult = "";
        try {
            upResult = uploadFileUtil.uploadFile(new File(xmlPath), url);
        } catch (IOException var15) {
            var15.printStackTrace();
        }
        JSONObject jsonText = JSONObject.fromObject(upResult);
        return "1".equals(jsonText.get("code").toString());
    }

    private void writeAjxxDoc(Element root, Map ajxxMap) {
        String ajxxSql = "";
        if ("bcgjjwt".equals(this.source)) {
            ajxxSql = "INSERT INTO LOAN_MAIN_AJXX(AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_DESC,AJ_FILE,AJ_JNXXPAGE,AJ_ROOM,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,HANDTAKE_WKBL,BOX_WKBL,BOX_DOC_POS,AJ_HREF,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,BACKUP_FLAG) VALUES('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_DATE}','{:AJ_TYPE}','{:AJ_BRANCH}','{:AJ_NO}',{:AJ_ONEEVENT},{:AJ_SAVETIME},'{:AJ_DESC}','0',{:AJ_JNXXPAGE},'{:AJ_ROOM}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SCANDATE}',100,'{:HANDTAKE_WKBL}','{:BOX_WKBL}',{:BOX_DOC_POS},'{:AJ_HREF}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD18}','{:FIELD19}','{:FIELD20}','{:FIELD21}','{:FIELD22}','{:FIELD23}','{:FIELD24}','{:FIELD25}','{:FIELD26}','{:FIELD27}','{:FIELD28}','{:FIELD29}','{:FIELD30}','{:BACKUP_FLAG}')";
        } else {
            ajxxSql = "INSERT INTO LOAN_MAIN_AJXX(AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_DESC,AJ_FILE,AJ_JNXXPAGE,AJ_ROOM,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,HANDTAKE_WKBL,BOX_WKBL,BOX_DOC_POS,AJ_HREF,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,BACKUP_FLAG) VALUES('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_DATE}','{:AJ_TYPE}','{:AJ_BRANCH}','{:AJ_NO}',{:AJ_ONEEVENT},{:AJ_SAVETIME},'{:AJ_DESC}','0',{:AJ_JNXXPAGE},'{:AJ_ROOM}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SCANDATE}',100,'{:HANDTAKE_WKBL}','{:BOX_WKBL}',{:BOX_DOC_POS},'{:AJ_HREF}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}','{:FIELD12}','{:FIELD13}','{:FIELD14}','{:FIELD15}','{:FIELD16}','{:FIELD17}','{:FIELD18}','{:FIELD19}','{:FIELD20}','{:FIELD21}','{:FIELD22}','{:FIELD23}','{:FIELD24}','{:FIELD25}','{:FIELD26}','{:FIELD27}','{:FIELD28}','{:FIELD29}','{:FIELD30}','{:BACKUP_FLAG}')";
        }
        String parseString = BasicParamString.getParseString(ajxxSql, ajxxMap);
        Element ajxxEle = root.addElement("ajxx");
        ajxxEle.addText(parseString);
    }

    private void writeJnxxDoc(Element root, Map jnxxMap) {
        String insertJnxxSql = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,JNXX_DATE,JNXX_DOCNO,JNXX_TITLE,JNXX_PAPER,JNXX_DESC,JNXX_PAGES,JNXX_PAGESNO,DOC_FLAG,IMAGE_FLAG,PROCESS_FLAG,MODIFY_FLAG,MODIFY_MAN,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}',{:AJ_ONEEVENT},'{:JNXX_DATE}','{:JNXX_DOCNO}','{:JNXX_TITLE}',{:JNXX_PAPER},'{:JNXX_DESC}',{:JNXX_PAGES},{:JNXX_PAGESNO},{:DOC_FLAG},{:IMAGE_FLAG},{:PROCESS_FLAG},{:MODIFY_FLAG},'{:MODIFY_MAN}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}')";
        for (int i = 1; i < jnxxMap.size(); i++) {
            Element jnxxEle = root.addElement("jnxx");
            String parseString = BasicParamString.getParseString(insertJnxxSql, (Map) jnxxMap.get(String.valueOf(i)));
            jnxxEle.addText(parseString);
        }
    }

    private boolean decodeParamWithoutEncode(String decodeData, Map<String, String> resultMap) throws UnsupportedEncodingException {
        boolean bRet = false;
        String[] strArr = decodeData.split("&");
        BasicSplitStringUtil split = new BasicSplitStringUtil();
        for (int i = 1; i < strArr.length; i++) {
            if (split.splitString(strArr[i], "="))
                resultMap.put(split.getSplit1(), split.getSplit2());
        }
        bRet = true;
        return bRet;
    }
}
