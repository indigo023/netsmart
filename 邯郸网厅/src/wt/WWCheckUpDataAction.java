package wt;

import basic.*;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import httpvardefine.ApplicationDefine;
import net.coobird.thumbnailator.Thumbnails;
import net.sf.json.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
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
import util.RSAUtils;
import util.WriteErrorLogUtil;
import util.uploadFileUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class WWCheckUpDataAction implements AjaxJsonInterface {
    private static String code = "0";

    private static String message = "转移档案失败";

    private static Logger logger = Logger.getLogger("wt.WWCheckUpDataAction");

    private String urlstr = systemConfigMgr.getConfigString("nwhostAddr") + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=NWCheckUpDataAction&JsFrame=miniui&vailduserlogin=false";

    private DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("wt.WWCheckUpDataAction");

    private static final String[] FAST_DOWN = new String[] { "WT_TQ_1201", "WT_TQ_1125", "WT_TQ_1142", "WT_TQ_1202", "WT_TQ_1131" };

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        WriteErrorLogUtil.writeErrLog("WWCheckUpDataAction", "ajaxExecute", request.getQueryString(), "wtLog", "wtLog.txt");
        boolean bRet = false;
        String encodeData = request.getParameter("encodeData");
        Map<String, String> parseMapString = new HashMap<>();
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
            String str1 = systemConfigMgr.getConfigString("RSA.privateKey");
            String str2 = "";
            try {
                str2 = RSAUtils.privateDecrypt(encodeData, RSAUtils.getPrivateKey(str1));
                str2 = str2.replace("%25", "%");
                if (str2.startsWith("&")) {
                    System.out.println("按&解析成Map");
                    decodeParamWithoutEncode(str2, parseMapString);
                } else if (str2.startsWith("{")) {
                    System.out.println("按json解析成map");
                    parseMapString = BasicJsonUtil.getMapFromJson(str2);
                }
            } catch (NoSuchAlgorithmException var19) {
                var19.printStackTrace();
            } catch (InvalidKeySpecException var20) {
                var20.printStackTrace();
            } catch (UnsupportedEncodingException var21) {
                var21.printStackTrace();
            }
            field01 = (String)parseMapString.get("field01");
            businessCode = (String)parseMapString.get("business_code");
            newField01 = (String)parseMapString.get("newField01");
            if (BasicStringUtil.isNullString(newField01)) {
                newField01 = (String)parseMapString.get("newfield01");
                if (BasicStringUtil.isNullString(newField01))
                    changeField01 = false;
            }
            System.out.println("newField01:" + newField01);
        }
        String ajType = "";
        String messageType = "";
        Map<Object, Object> resultMap = new HashMap<>();
        boolean isSpecialBus = false;
        for (String targetBus : FAST_DOWN) {
            if (targetBus.equalsIgnoreCase(businessCode)) {
                logger.info("是特殊业务");
                logger.info("targetBus：" + targetBus);
                isSpecialBus = true;
            }
        }
        System.out.println("+++++++++++++++field01：" + field01 + ",business_code:" + businessCode + ",newField01:" + newField01);
        if (BasicStringUtil.isNotNullString(field01, businessCode)) {
            String ajCode = this.dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + businessCode + "'))");
            ajType = this.dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
            System.out.println("-----------------------------被转移外网档案aj_code为：  " + ajCode);
            String existSql = "SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "'";
            if (BasicStringUtil.isNotNullString(ajCode)) {
                if (changeField01) {
                    String upSql = "UPDATE LOAN_MAIN_AJXX SET FIELD01 = '" + newField01 + "',FIELD20='" + field01 + "' WHERE FIELD01 = '" + field01 + "'";
                    System.out.println(upSql);
                    if (!this.dbTranMgr.ExecuteUpdateOnlyoneSQL(upSql)) {
                        System.out.println("更新流水号失败");
                        messageType = "更新流水号失败";
                        resultMap.put("code", Integer.valueOf(0));
                        resultMap.put("message", messageType);
                        actionItem.setAjaxReturnMap(resultMap);
                        return false;
                    }
                }
                String isHaveNoScanDataSql = "SELECT a.NAME,a.IS_NEED,a.DEFAULT_NUMBER,b.FILE_NUM FROM (SELECT * FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE = '" + ajType + "') a LEFT JOIN (SELECT * FROM  WHERE AJ_CODE = '" + ajCode + "') b ON (a.Id = b.JNXX_NO) WHERE (b.FILE_NUM = 0 and a.is_need > 0)";
                boolean existsData = this.dbTranMgr.isExistsData(isHaveNoScanDataSql);
                if (!isSpecialBus &&
                        existsData) {
                    System.out.println("必扫目录没有图片，无法转移");
                    messageType = "必扫目录没有图片，无法提交";
                    resultMap.put("code", Integer.valueOf(0));
                    resultMap.put("message", messageType);
                    actionItem.setAjaxReturnMap(resultMap);
                    return false;
                }
                Map ajxxMap = this.dbTranMgr.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                Map jnxxMap = null;
                jnxxMap = this.dbTranMgr.ExecuteSelectAllSQL("SELECT * FROM  WHERE AJ_CODE='" + ajCode + "'");
                String ajCodeDir = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode);
                if (!BasicFileUtil.isExistFolder(ajCodeDir))
                    BasicFileUtil.makeDirectory(ajCodeDir);
                if (ajxxMap.size() > 0) {
                    if (createAjxx(ajxxMap, jnxxMap, ajCodeDir, businessCode, ajCode, ajType)) {
                        if (appendFile(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode, businessCode, ajType, jnxxMap)) {
                            code = "1";
                            message = "推送文件成功";
                            this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FLAG = '9' WHERE AJ_CODE='" + ajCode + "'");
                            BasicFileUtil.deleteFolder(BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode + "-append"));
                        } else {
                            message = "推送文件失败！";
                        }
                    } else {
                        message = "创建档案失败！";
                    }
                } else {
                    message = "档案没有图片，不能转移，" + field01 + "，业务代码为" + businessCode + "的档案";
                }
            } else {
                message = "ajcode为空！";
            }
        } else {
            message = "field01/business_code/user均不能为空。";
        }
        resultMap.put("code", code);
        resultMap.put("message", message);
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
                    jnxxMapCell = (Map)jnxxMap.get(String.valueOf(i));
                    jnxxNo = (String)jnxxMapCell.get("JNXX_NO");
                    if (i == 1) {
                        jnxxnoEle.addText(jnxxNo);
                    } else {
                        jnxxnoEle.addText("," + jnxxNo);
                    }
                    if (!client.openDocument(ajCode, jnxxNo, 1)) {
                        message = "案卷打开失败";
                        break;
                    }
                    Map fileMap = this.dbTranMgr.ExecuteSelectAllSQL(BasicParamString.getParseString("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO} ORDER BY JNXX_NO,PAGE_NO", jnxxMapCell));
                    for (int j = 1; j < fileMap.size(); j++) {
                        Element fileEle = element.addElement("file");
                        Map fileMapCell = (Map)fileMap.get(String.valueOf(j));
                        fileName = client.loadFile(j);
                        if (BasicFileUtil.getFileSize(BasicFileUtil.getMakeFilePath(ajCodeAppendDir, fileName)) / 1024L > 1024L) {
                            System.out.println("该图片大于1024KB，需要压缩");
                            String fileType = BasicFileUtil.getFileType(BasicFileUtil.getMakeFilePath(ajCodeAppendDir, fileName));
                            String newFileName = BasicFileUtil.getSingleFileName("." + fileType);
                            String newFile = "";
                            try {
                                byte[] bytes = FileUtils.readFileToByteArray(new File(BasicFileUtil.getMakeFilePath(ajCodeAppendDir, fileName)));
                                newFile = BasicFileUtil.getMakeFilePath(ajCodeAppendDir, newFileName);
                                bytes = compressPicForScale(bytes, 1024L, newFile);
                                FileUtils.writeByteArrayToFile(new File(newFile), bytes);
                            } catch (IOException var36) {
                                var36.printStackTrace();
                            }
                            BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(ajCodeAppendDir, fileName));
                            fileName = newFileName;
                        }
                        if (BasicStringUtil.isNotNullString((String)fileMapCell.get("FILE_DESC"))) {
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
                } catch (UnsupportedEncodingException var33) {
                    var33.printStackTrace();
                } catch (FileNotFoundException var34) {
                    var34.printStackTrace();
                } catch (IOException var35) {
                    var35.printStackTrace();
                }
            } else {
                message = "设置工作目录失败";
            }
        } else {
            message = "文档服务器连接失败！";
        }
        client.closeDocument();
        client.disConnectServer();
        if (bRet) {
            bRet = false;
            if (transZip(zipPath, ajCode, ajType, businessCode))
                bRet = true;
        }
        return bRet;
    }

    public static byte[] compressPicForScale(byte[] imageBytes, long desFileSize, String imageId) {
        if (imageBytes != null && imageBytes.length > 0 && imageBytes.length >= desFileSize * 1024L) {
            long srcSize = imageBytes.length;
            System.out.println(srcSize);
            double accuracy = getAccuracy(srcSize / 1024L);
            try {
                while (imageBytes.length > desFileSize * 1024L) {
                    ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes);
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream(imageBytes.length);
                    Thumbnails.of(new InputStream[] { inputStream }).scale(accuracy).outputQuality(accuracy).toOutputStream(outputStream);
                    imageBytes = outputStream.toByteArray();
                }
                System.out.println("【图片压缩】imageId={" + imageId + "} | 图片原大小={" + (srcSize / 1024L) + "}kb | 压缩后大小={" + (imageBytes.length / 1024) + "}kb");
            } catch (Exception exception) {}
            return imageBytes;
        }
        return imageBytes;
    }

    private static double getAccuracy(long size) {
        double accuracy;
        if (size < 900L) {
            accuracy = 0.9D;
        } else if (size < 2047L) {
            accuracy = 0.85D;
        } else if (size < 3275L) {
            accuracy = 0.82D;
        } else {
            accuracy = 0.8D;
        }
        return accuracy;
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
        if ("1".equals(jsonText.get("code").toString())) {
            bRet = true;
        } else {
            bRet = false;
        }
        return bRet;
    }

    private void zipFiles(String filePath, List<String> srcfile, File zipfile) {
        byte[] buf = new byte[1024];
        try {
            ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zipfile));
            for (int i = 0; i < srcfile.size(); i++) {
                logger.info(srcfile.get(i));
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
        String ajxxSql = "INSERT INTO LOAN_MAIN_AJXX(AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_DESC,AJ_FILE,AJ_JNXXPAGE,AJ_ROOM,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,HANDTAKE_WKBL,BOX_WKBL,BOX_DOC_POS,AJ_HREF,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,BACKUP_FLAG) VALUES('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_DATE}','{:AJ_TYPE}','{:AJ_BRANCH}','{:AJ_NO}',{:AJ_ONEEVENT},{:AJ_SAVETIME},'{:AJ_DESC}','0',{:AJ_JNXXPAGE},'{:AJ_ROOM}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SCANDATE}',100,'{:HANDTAKE_WKBL}','{:BOX_WKBL}',{:BOX_DOC_POS},'{:AJ_HREF}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}','{:FIELD12}','{:FIELD13}','{:FIELD14}','{:FIELD15}','{:FIELD16}','{:FIELD17}','{:FIELD18}','{:FIELD19}','{:FIELD20}','{:FIELD21}','{:FIELD22}','{:FIELD23}','{:FIELD24}','{:FIELD25}','{:FIELD26}','{:FIELD27}','{:FIELD28}','{:FIELD29}','{:FIELD30}','{:BACKUP_FLAG}')";
        String parseString = BasicParamString.getParseString(ajxxSql, ajxxMap);
        Element ajxxEle = root.addElement("ajxx");
        ajxxEle.addText(parseString);
    }

    private void writeJnxxDoc(Element root, Map jnxxMap) {
        String insertJnxxSql = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,JNXX_DATE,JNXX_DOCNO,JNXX_TITLE,JNXX_PAPER,JNXX_DESC,JNXX_PAGES,JNXX_PAGESNO,DOC_FLAG,IMAGE_FLAG,PROCESS_FLAG,MODIFY_FLAG,MODIFY_MAN,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}',{:AJ_ONEEVENT},'{:JNXX_DATE}','{:JNXX_DOCNO}','{:JNXX_TITLE}',{:JNXX_PAPER},'{:JNXX_DESC}',{:JNXX_PAGES},{:JNXX_PAGESNO},{:DOC_FLAG},{:IMAGE_FLAG},{:PROCESS_FLAG},{:MODIFY_FLAG},'{:MODIFY_MAN}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}')";
        for (int i = 1; i < jnxxMap.size(); i++) {
            Element jnxxEle = root.addElement("jnxx");
            String parseString = BasicParamString.getParseString(insertJnxxSql, (Map)jnxxMap.get(String.valueOf(i)));
            jnxxEle.addText(parseString);
        }
    }

    private static JSONObject postJson(String address, JSONObject json) {
        PrintWriter out = null;
        try {
            URL url = new URL(address);
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setRequestMethod("POST");
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.connect();
            OutputStreamWriter outWriter = new OutputStreamWriter(connection.getOutputStream(), "utf-8");
            out = new PrintWriter(outWriter);
            out.print(json.toString());
            out.flush();
            out.close();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuffer sb = new StringBuffer("");
            String lines;
            while ((lines = reader.readLine()) != null) {
                lines = new String(lines.getBytes(), "utf-8");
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

    private static String fileToBase64(File file) {
        Base64 encoder = new Base64();
        FileInputStream fin = null;
        BufferedInputStream bin = null;
        ByteArrayOutputStream baos = null;
        BufferedOutputStream bout = null;
        try {
            fin = new FileInputStream(file);
            bin = new BufferedInputStream(fin);
            baos = new ByteArrayOutputStream();
            bout = new BufferedOutputStream(baos);
            byte[] buffer = new byte[1024];
            int len;
            for (len = bin.read(buffer); len != -1; len = bin.read(buffer))
                bout.write(buffer, 0, len);
            bout.flush();
            byte[] bytes = baos.toByteArray();
            String var10 = encoder.encodeAsString(bytes);
            return var10;
        } catch (FileNotFoundException var20) {
            var20.printStackTrace();
        } catch (IOException var21) {
            var21.printStackTrace();
        } finally {
            try {
                fin.close();
                bin.close();
                bout.close();
            } catch (IOException var19) {
                var19.printStackTrace();
            }
        }
        return null;
    }
}
