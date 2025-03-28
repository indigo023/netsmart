package util;

import basic.*;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import systemconfig.systemConfigMgr;
import wt.dzgjj.util.RSAUtils;
import wt.dzgjj.util.createQRImg;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.*;


public class CommonUtil {
    private static final Logger logger = Logger.getLogger("util.CommonUtil");

    private static final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();


    /**
     * 文件转成base64字符串
     *
     * @return base64String
     */
    //
    public static void createQRImg(String ajCode, String qrUrl, String tempPath) {
        int width = 298;
        int height = 298;
        String format = "jpg";

        Hashtable hints = new Hashtable();
        hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(qrUrl, BarcodeFormat.QR_CODE, width, height, hints);

            String outFilePath = BasicFileUtil.getMakeFilePath(tempPath, ajCode + "." + format);
            File outputFile = new File(outFilePath);
            createQRImg.writeToFile(bitMatrix, format, outputFile);
        } catch (WriterException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String fileToBase64(String filePath) {
        BufferedInputStream in = null;
        ByteArrayOutputStream byteOut = null;
        BufferedOutputStream out = null;
        try {
            in = new BufferedInputStream(new FileInputStream(filePath));
            byteOut = new ByteArrayOutputStream();
            out = new BufferedOutputStream(byteOut);
            byte[] buffer = new byte[1024];
            int len;
            while ((len = in.read(buffer)) != -1)
                out.write(buffer, 0, len);
            out.flush();
            String var6 = (new Base64()).encodeAsString(byteOut.toByteArray()).trim();
            return var6;
        } catch (FileNotFoundException var18) {
            var18.printStackTrace();
        } catch (IOException var19) {
            var19.printStackTrace();
        } finally {
            try {
                in.close();
                out.close();
            } catch (IOException var17) {
                var17.printStackTrace();
            }
        }
        return null;
    }

    public static boolean base64ToFile(String base64String, String outFilePath) {
        BufferedOutputStream out = null;
        try {
            out = new BufferedOutputStream(new FileOutputStream(outFilePath));
            out.write(Base64.decodeBase64(base64String));
            out.flush();
            out.close();
            return true;
        } catch (FileNotFoundException var4) {
            var4.printStackTrace();
        } catch (IOException var5) {
            var5.printStackTrace();
        }
        return false;
    }

    public static Map getMapByJson(JSONObject reqJson, boolean toUpperCaseBln) {
        Map<Object, Object> reqMap = new HashMap<>();
        Iterator<Map.Entry> it = reqJson.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry entry = it.next();
            if (toUpperCaseBln) {
                reqMap.put(entry.getKey().toString().toUpperCase(), entry.getValue());
                continue;
            }
            reqMap.put(entry.getKey(), entry.getValue());
        }
        return reqMap;
    }

    public static Map getMapByJson(JSONObject reqJson) {
        Map<Object, Object> reqMap = new HashMap<>();
        Iterator<Map.Entry> it = reqJson.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry entry = it.next();
            if (entry.getValue() instanceof JSONObject) {
                JSONObject tmpJson = (JSONObject) entry.getValue();
                if (tmpJson.isNullObject()) {
                    reqMap.put(entry.getKey(), "");
                    continue;
                }
                reqMap.put(entry.getKey(), entry.getValue());
                continue;
            }
            reqMap.put(entry.getKey(), entry.getValue());
        }
        System.out.println(reqMap);
        return reqMap;
    }

    public static String downloadDKWTFile(String pdfTempDirPath, String ajCode, String jnxxNo) {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        String resultFilePath = "";
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                String loadFile = client.loadFile(1);
                System.out.println("loadFile:" + loadFile);
                resultFilePath = BasicFileUtil.getMakeFilePath(pdfTempDirPath, loadFile);
                System.out.println("resultFilePath:" + resultFilePath);
            } else {
                System.out.println("打开目录失败:" + ajCode + "," + jnxxNo + "," + client.getMessage());
            }
        }
        client.closeDocument();
        client.disConnectServer();
        return resultFilePath;
    }

    public static String downloadFileOnly(Map<String, String> reqMap) {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        String resultFilePath = "";
        if (connectServer) {
            client.setLocalDirectory(reqMap.get("WORK_PATH"));
            if (client.openDocument(reqMap.get("AJ_CODE"), reqMap.get("JNXX_NO"), 1)) {
                String loadFile = client.loadFile(1);
                System.out.println("loadFile:" + loadFile);
                resultFilePath = BasicFileUtil.getMakeFilePath(reqMap.get("WORK_PATH"), loadFile);
                System.out.println("resultFilePath:" + resultFilePath);
                reqMap.put("PDF_FILEPATH", resultFilePath);
            } else {
                System.out.println("打开目录失败:" + reqMap.get("AJ_CODE") + "," + reqMap.get("JNXX_NO") + "," + client.getMessage());
            }
        }
        client.closeDocument();
        client.disConnectServer();
        return resultFilePath;
    }

    public static String getBefFlowJnxxNo(String jnxxNo, String pdfType) {
        String selSql = "SELECT ID FROM PDF_CUSTOM_JNXX WHERE JNXX_NO = '" + jnxxNo + "' AND CODE = '" + pdfType + "-SIGN'";
        String nowId = dbTran.getFirstSQLFieldValue(selSql);
        if (BasicStringUtil.isNullString(nowId))
            return "0";
        int idInt = Integer.valueOf(nowId).intValue() - 1;
        String selJnxxSql = "SELECT JNXX_NO FROM PDF_CUSTOM_JNXX WHERE ID = '" + idInt + "'";
        System.out.println("selJnxxSql:" + selJnxxSql);
        return dbTran.getFirstSQLFieldValue(selJnxxSql);
    }

    public static boolean deleteFile(String ajCode, String jnxxNo) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.deleteDocument(ajCode, jnxxNo);
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName, String pdfTempDirPath, boolean cleanBln, String fileDesc, String chartset) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (!createJnxx(ajCode, jnxxNo, jnxxTitle)) {
                logger.info("创建目录失败:" + client.getMessage());
            } else if (cleanBln && (!cleanBln || !client.cleanDocument(ajCode, jnxxNo))) {
                logger.info("清除目录失败:" + client.getMessage());
            } else if (client.openDocument(ajCode, jnxxNo, 1)) {
                client.setFileDescUTF(fileDesc);
                if (client.appendFile(fileName)) {
                    appendFlag = true;
                } else {
                    logger.info("文件上传失败:" + client.getMessage());
                }
            } else {
                logger.info("打开案卷失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName, String pdfTempDirPath, boolean cleanBln, String fileDesc) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (!createJnxx(ajCode, jnxxNo, jnxxTitle)) {
                logger.info("创建目录失败:" + client.getMessage());
            } else if (cleanBln && (!cleanBln || !client.cleanDocument(ajCode, jnxxNo))) {
                logger.info("清除目录失败:" + client.getMessage());
            } else if (client.openDocument(ajCode, jnxxNo, 1)) {
                client.setFileDesc(fileDesc);
                if (client.appendFile(fileName)) {
                    appendFlag = true;
                } else {
                    logger.info("文件上传失败:" + client.getMessage());
                }
            } else {
                logger.info("打开案卷失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName, String pdfTempDirPath, boolean cleanBln) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (!createJnxx(ajCode, jnxxNo, jnxxTitle)) {
                logger.info("创建目录失败:" + client.getMessage());
            } else if (cleanBln && (!cleanBln || !client.cleanDocument(ajCode, jnxxNo))) {
                logger.info("清除目录失败:" + client.getMessage());
            } else if (client.openDocument(ajCode, jnxxNo, 1)) {
                if (client.appendFile(fileName)) {
                    appendFlag = true;
                } else {
                    logger.info("文件上传失败:" + client.getMessage());
                }
            } else {
                logger.info("打开案卷失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName, String pdfTempDirPath) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (createJnxx(ajCode, jnxxNo, jnxxTitle)) {
                client.cleanDocument(ajCode, jnxxNo);
                if (client.openDocument(ajCode, jnxxNo, 1)) {
                    if (client.appendFile(fileName)) {
                        appendFlag = true;
                    } else {
                        logger.info("文件上传失败:" + client.getMessage());
                    }
                } else {
                    logger.info("打开案卷失败:" + client.getMessage());
                }
            } else {
                logger.info("创建目录失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    public static JSONObject getPostParameters(HttpServletRequest request) {
        JSONObject jo = null;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), StandardCharsets.UTF_8));
            StringBuffer sb = new StringBuffer();
            String temp;
            while ((temp = br.readLine()) != null)
                sb.append(temp);
            br.close();
            String acceptjson = sb.toString();
            if (BasicStringUtil.isNotNullString(acceptjson))
                jo = JSONObject.fromObject(acceptjson);
        } catch (IOException var6) {
            var6.printStackTrace();
        }
        return jo;
    }

    public static JSONObject getParameters(HttpServletRequest request) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), StandardCharsets.UTF_8));
        StringBuffer sb = new StringBuffer();
        String temp;
        while ((temp = br.readLine()) != null)
            sb.append(temp);
        br.close();
        String acceptjson = sb.toString();
        JSONObject jo = null;
        if (BasicStringUtil.isNotNullString(acceptjson))
            jo = JSONObject.fromObject(acceptjson);
        return jo;
    }

    public static JSONObject getJson(String urlStr) {
        InputStream is = null;
        try {
            URL url = new URL(urlStr);
            is = url.openStream();
            BufferedReader rd = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            String jsonText = readAll(rd);
            JSONObject json = JSONObject.fromObject(jsonText);
            JSONObject var6 = json;
            return var6;
        } catch (MalformedURLException var18) {
            var18.printStackTrace();
        } catch (IOException var19) {
            var19.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException var17) {
                var17.printStackTrace();
            }
        }
        return null;
    }

    private static String readAll(Reader rd) throws IOException {
        StringBuilder sb = new StringBuilder();
        int cp;
        while ((cp = rd.read()) != -1)
            sb.append((char) cp);
        return sb.toString();
    }

    public static JSONObject postJson(String address, JSONObject json, String chartset) {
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
            OutputStreamWriter outWriter = new OutputStreamWriter(connection.getOutputStream(), chartset);
            out = new PrintWriter(outWriter);
            out.print(json);
            out.flush();
            out.close();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuffer sb = new StringBuffer();
            String lines;
            while ((lines = reader.readLine()) != null) {
                lines = new String(lines.getBytes(), chartset);
                sb.append(lines);
            }
            JSONObject resultJson = JSONObject.fromObject(sb.toString());
            reader.close();
            connection.disconnect();
            return resultJson;
        } catch (MalformedURLException var11) {
            var11.printStackTrace();
        } catch (UnsupportedEncodingException var12) {
            var12.printStackTrace();
        } catch (IOException var13) {
            var13.printStackTrace();
        }
        return null;
    }

    public static JSONObject postJson(String address, JSONObject json) {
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
            out.print(json);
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

    public static boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle) {
        boolean retFlag = false;
        String existJnxx = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
        if (BasicStringUtil.isNullString(existJnxx)) {
            Map<String, String> tmpMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_type,aj_year,aj_branch,AJ_DATE JNXX_DATE from loan_main_ajxx where aj_code ='" + ajCode + "'");
            String item_order = dbTran.getFirstSQLFieldValue("select (count(*)+1) from  where aj_code ='" + ajCode + "' ");
            tmpMap.put("ITEM_ORDER", item_order);
            tmpMap.put("JNXX_TITLE", jnxxTitle);
            tmpMap.put("JNXX_NO", jnxxNo);
            String insertSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}'  ) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap))) {
                logger.info("插入" + jnxxTitle + "目录数据成功");
                retFlag = true;
            } else {
                System.out.println("插入" + jnxxTitle + "目录数据成功");
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }

    public static String transHttpChar(String callbackUrl) {
        if (BasicStringUtil.isNullString(callbackUrl))
            return "";
        String result = callbackUrl.replaceAll("%23", "#");
        result = result.replaceAll("%25", "%");
        result = result.replaceAll("%26", "&");
        result = result.replaceAll("%2B", "+");
        result = result.replaceAll("%2F", "/");
        result = result.replaceAll("%5C", "\\");
        result = result.replaceAll("%3D", "=");
        result = result.replaceAll("%3F", "?");
        result = result.replaceAll("%20", " ");
        result = result.replaceAll("%2E", ".");
        result = result.replaceAll("%3A", ":");
        result = result.replaceAll("%2b", "+");
        result = result.replaceAll("%2f", "/");
        result = result.replaceAll("%5c", "\\");
        result = result.replaceAll("%3d", "=");
        result = result.replaceAll("%3f", "?");
        result = result.replaceAll("%2e", ".");
        result = result.replaceAll("%3a", ":");
        return result;
    }

    public static void main(String[] args) {
        System.out.println(transHttpCharBak("http://xlm04.miappcs.12329app.com/hybrid/d00043600/?code=081Tiz000i01oN1Lfo000pvkWr4Tiz0A&state=gh_de9d6874ccd0#/txtqExtract?btvt=1645770566000&txtqcallback=sign"));
    }

    public static String transHttpCharBak(String callbackUrl) {
        if (BasicStringUtil.isNullString(callbackUrl))
            return "";
        String result = callbackUrl.replaceAll("#", "%23");
        result = result.replaceAll("%", "%25");
        result = result.replaceAll("&", "%26");
        result = result.replaceAll("\\+", "%2B");
        result = result.replaceAll("/", "%2F");
        result = result.replaceAll("\\\\", "%5C");
        result = result.replaceAll("=", "%3D");
        result = result.replaceAll("\\?", "%3F");
        result = result.replaceAll(" ", "%20");
        result = result.replaceAll("\\.", "%2E");
        result = result.replaceAll(":", "%3A");
        return result;
    }

    public static Map getRSAdecodeData(String encodeData, String privateKey) {
        System.out.println("=================sdfsdfsd===================================");
        Map<Object, Object> returnMap = new HashMap<>();
        String decodeData = "";
        try {
            try {
                decodeData = RSAUtils.privateDecrypt(encodeData, RSAUtils.getPrivateKey(privateKey));
            } catch (RuntimeException runtimeException) {
                System.out.println("按PC端解析失败");
                decodeData = RSAUtils.privateDecryptWX(encodeData, RSAUtils.getPrivateKey(privateKey));
                char[] ch = decodeData.toCharArray();
                StringBuffer newDecodeData = new StringBuffer();
                for (int i = 0; i < ch.length; i++) {
                    int iTmp = ch[i];
                    if (iTmp != 0)
                        newDecodeData.append(ch[i]);
                }
                decodeData = new String(newDecodeData);
            }
        } catch (NoSuchAlgorithmException var19) {
            var19.printStackTrace();
        } catch (InvalidKeySpecException var20) {
            var20.printStackTrace();
        }
        decodeData = decodeData.replace("%25", "%");
        Map parseMap = BasicStringUtil.getParseMapString(decodeData, "&");
        System.out.println(parseMap);
        String callBackUrl = (String) parseMap.get("CALLBACK_URL");
        if (BasicStringUtil.isNullString(callBackUrl))
            callBackUrl = (String) parseMap.get("callback_url");
        try {
            decodeData = decodeData.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
            decodeData = URLDecoder.decode(decodeData, "UTF-8");
        } catch (UnsupportedEncodingException var12) {
            var12.printStackTrace();
        }
        if (decodeData.startsWith("{")) {
            JSONObject reqJson = JSONObject.fromObject(decodeData);
            returnMap = getMapByJson(reqJson, true);
            if (returnMap.containsKey("USER"))
                returnMap.put("user", returnMap.get("USER"));
            if (returnMap.containsKey("MODE"))
                returnMap.put("mode", returnMap.get("MODE"));
        } else if (decodeData.startsWith("&")) {
            System.out.println("&");
            String[] strArr = decodeData.split("&");
            BasicSplitStringUtil split = new BasicSplitStringUtil();
            for (int i = 1; i < strArr.length; i++) {
                if (split.splitString(strArr[i], "="))
                    returnMap.put(split.getSplit1().toUpperCase(), split.getSplit2());
            }
            if (returnMap.containsKey("USER"))
                returnMap.put("user", returnMap.get("USER"));
            if (returnMap.containsKey("MODE"))
                returnMap.put("mode", returnMap.get("MODE"));
        }
        if (BasicStringUtil.isNotNullString(callBackUrl))
            try {
                returnMap.put("CALLBACK_URL", transHttpChar(URLDecoder.decode(callBackUrl, "UTF-8")));
            } catch (UnsupportedEncodingException var11) {
                var11.printStackTrace();
            }
        callBackUrl = (String) returnMap.get("CALLBACK_URL");
        if (BasicStringUtil.isNotNullString(callBackUrl)) {
            System.out.println("callBackUrl:" + callBackUrl);
            System.out.println("=================sdfsdfsd===================================");
            try {
                RSAUtils.privateDecrypt(callBackUrl, RSAUtils.getPrivateKey(privateKey));
            } catch (RuntimeException runtimeException) {
                System.out.println("按PC端解析失败");
                try {
                    callBackUrl = RSAUtils.privateDecryptWX(callBackUrl, RSAUtils.getPrivateKey(privateKey));
                    char[] ch = callBackUrl.toCharArray();
                    StringBuffer newDecodeData = new StringBuffer();
                    for (int i = 0; i < ch.length; i++) {
                        int iTmp = ch[i];
                        if (iTmp != 0)
                            newDecodeData.append(ch[i]);
                    }
                    callBackUrl = new String(newDecodeData);
                    returnMap.put("CALLBACK_URL", transHttpChar(URLDecoder.decode(callBackUrl, "UTF-8")));
                } catch (InvalidKeySpecException | NoSuchAlgorithmException var13) {
                    var13.printStackTrace();
                } catch (UnsupportedEncodingException var14) {
                    var14.printStackTrace();
                }
            } catch (NoSuchAlgorithmException var16) {
                var16.printStackTrace();
            } catch (InvalidKeySpecException var17) {
                var17.printStackTrace();
            }
            try {
                returnMap.put("CALLBACK_URL", transHttpChar(URLDecoder.decode(callBackUrl, "UTF-8")));
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
            }
        }
        return returnMap;
    }

    public static Map getRSAdecodeData(String encodeData) {
        Map<Object, Object> returnMap = new HashMap<>();
        String privateKey = "MIIBVAIBADANBgkqhkiG9w0BAQEFAASCAT4wggE6AgEAAkEAh_DtWmjzcP6cA6VOXdKXN4bJbChtZlmuXjCBoBup5HcEnrhkm461BYc5rxGjly7mKBTD0iDLmfJDO-g3jAHu2QIDAQABAkB02X5cQWxIC0L1y0jyUstSmlRW2OU4ngvIwK8bfcvqKbJQ-cTW5gTh8qU3GalMe1qD36qHwfx3RfgnJbCHf4OBAiEA3dmhTc7Ptgmj56_uBGJ57ArXdgQJQkcKjNSzCUXMjmkCIQCc3elOFYCt-btFC9Y3GPJeDcKphwPc2CP80XTnZPEu8QIgEpBfew9POkBcQsrp89v5r9LIbMuxqqYfL-GsiZ4Zm-ECIGgCg7UwcLfqRA9N_-VcdyeBvDanvRnrfkEdqIPc3EYhAiEA0-mWibmW4aUmv0KG66eYXfIMN1JAruqIUBuCiDORjXQ";
        String decodeData = "";
        try {
            try {
                decodeData = RSAUtils.privateDecrypt(encodeData, RSAUtils.getPrivateKey(privateKey));
            } catch (RuntimeException runtimeException) {
                System.out.println("按PC端解析失败");
                decodeData = RSAUtils.privateDecryptWX(encodeData, RSAUtils.getPrivateKey(privateKey));
                char[] ch = decodeData.toCharArray();
                StringBuffer newDecodeData = new StringBuffer();
                for (int i = 0; i < ch.length; i++) {
                    int iTmp = ch[i];
                    if (iTmp != 0)
                        newDecodeData.append(ch[i]);
                }
                decodeData = new String(newDecodeData);
            }
        } catch (NoSuchAlgorithmException var20) {
            var20.printStackTrace();
        } catch (InvalidKeySpecException var21) {
            var21.printStackTrace();
        }
        decodeData = decodeData.replace("%25", "%");
        Map parseMap = BasicStringUtil.getParseMapString(decodeData, "&");
        String callBackUrl = (String) parseMap.get("CALLBACK_URL");
        if (BasicStringUtil.isNullString(callBackUrl))
            callBackUrl = (String) parseMap.get("callback_url");
        try {
            decodeData = decodeData.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
            decodeData = URLDecoder.decode(decodeData, "UTF-8");
        } catch (UnsupportedEncodingException var13) {
            var13.printStackTrace();
        }
        if (decodeData.startsWith("{")) {
            JSONObject reqJson = JSONObject.fromObject(decodeData);
            returnMap = getMapByJson(reqJson, true);
            if (returnMap.containsKey("USER"))
                returnMap.put("user", returnMap.get("USER"));
            if (returnMap.containsKey("MODE"))
                returnMap.put("mode", returnMap.get("MODE"));
        } else if (decodeData.startsWith("&")) {
            System.out.println("&");
            String[] strArr = decodeData.split("&");
            BasicSplitStringUtil split = new BasicSplitStringUtil();
            for (int i = 1; i < strArr.length; i++) {
                if (split.splitString(strArr[i], "="))
                    returnMap.put(split.getSplit1().toUpperCase(), split.getSplit2());
            }
            if (returnMap.containsKey("USER"))
                returnMap.put("user", returnMap.get("USER"));
            if (returnMap.containsKey("MODE"))
                returnMap.put("mode", returnMap.get("MODE"));
        }
        if (BasicStringUtil.isNotNullString(callBackUrl))
            try {
                returnMap.put("CALLBACK_URL", transHttpChar(URLDecoder.decode(callBackUrl, "UTF-8")));
            } catch (UnsupportedEncodingException var12) {
                var12.printStackTrace();
            }
        if ("dzgjjwt".equals(systemConfigMgr.getConfigString("RSA.source"))) {
            System.out.println("=======这里被执行了===============");
            callBackUrl = (String) returnMap.get("CALLBACK_URL");
            if (BasicStringUtil.isNotNullString(callBackUrl)) {
                System.out.println("callBackUrl:" + callBackUrl);
                try {
                    callBackUrl = RSAUtils.privateDecrypt(callBackUrl, RSAUtils.getPrivateKey(privateKey));
                } catch (RuntimeException runtimeException) {
                    System.out.println("按PC端解析失败");
                    try {
                        callBackUrl = RSAUtils.privateDecryptWX(callBackUrl, RSAUtils.getPrivateKey(privateKey));
                        char[] ch = callBackUrl.toCharArray();
                        StringBuffer newDecodeData = new StringBuffer();
                        for (int i = 0; i < ch.length; i++) {
                            int iTmp = ch[i];
                            if (iTmp != 0)
                                newDecodeData.append(ch[i]);
                        }
                        callBackUrl = new String(newDecodeData);
                        returnMap.put("CALLBACK_URL", transHttpChar(URLDecoder.decode(callBackUrl, "UTF-8")));
                    } catch (InvalidKeySpecException | NoSuchAlgorithmException var14) {
                        var14.printStackTrace();
                    } catch (UnsupportedEncodingException var15) {
                        var15.printStackTrace();
                    }
                } catch (NoSuchAlgorithmException var17) {
                    var17.printStackTrace();
                } catch (InvalidKeySpecException var18) {
                    var18.printStackTrace();
                }
                try {
                    returnMap.put("CALLBACK_URL", transHttpChar(URLDecoder.decode(callBackUrl, "UTF-8")));
                } catch (UnsupportedEncodingException unsupportedEncodingException) {
                }
            }
        }
        return returnMap;
    }

    public static String getCommonHostAddr() {
        return systemConfigMgr.getConfigString("hostAddr");
    }

    public static String getCommonNWHostAddr() {
        return systemConfigMgr.getConfigString("nwhostAddr");
    }

    public static String getWTNewAjCode(String ajBranch, String ajType) {
        String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always", BasicDateUtil.getCurrentYearString() + "-" + ajBranch + "-" + ajType);
        ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
        String ajCodeStr = systemConfigMgr.getConfigString("RSA.wtajcodeprefix");
        if (BasicStringUtil.isNullString(ajCodeStr))
            ajCodeStr = "22";
        return ajCodeStr + BasicDateUtil.getCurrentYearString() + ajBranch + ajType + ajNo;
    }

    public static List<String> pdfToImagePath(String ajCode, String filePath, String tempPath) {
        List<String> list = new ArrayList<>();
        String fileDirectory = BasicFileUtil.getMakeFilePath(tempPath, ajCode);
        File file = new File(filePath);
        try {
            File f = new File(fileDirectory);
            if (!f.exists())
                f.mkdir();
            PDDocument doc = PDDocument.load(file);
            PDFRenderer renderer = new PDFRenderer(doc);
            int pageCount = doc.getNumberOfPages();
            for (int i = 0; i < pageCount; i++) {
                BufferedImage image = renderer.renderImage(i, 1.25F);
                String imagePath = BasicFileUtil.getMakeFilePath(fileDirectory, ajCode + "_sign_view_" + i + ".jpg");
                ImageIO.write(image, "PNG", new File(imagePath));
                list.add(imagePath);
            }
            doc.close();
        } catch (IOException var13) {
            var13.printStackTrace();
        }
        return list;
    }

    public static boolean copyDocumentWithJnxxNoCleanByFileDesc(DBExecuteTranMgr dbTran, docClient client, String shareAjCode, String shareJnxxNo, String ajCode, String ajxxNo, String workPath, boolean cleanBln, String fileDesc) {
        String message = "";
        boolean bRet = false;
        if (client.setLocalDirectory(workPath)) {
            int fileCount = dbTran.getRowCount("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + shareAjCode + "' AND JNXX_NO = '" + shareJnxxNo + "'");
            if (fileCount == 0) {
                bRet = true;
                message = "共享档案中该目录无文件，业务档案无需共享";
            } else {
                if (cleanBln) {
                    Map pageMap = dbTran.ExecuteSelectAllSQL("SELECT PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode + "' AND JNXX_NO = '" + ajxxNo + "' AND FILE_DESC = '" + fileDesc + "' ORDER BY PAGE_NO DESC");
                    System.out.println("pageMap:" + pageMap);
                    if (pageMap.size() > 0 && client.openDocument(ajCode, ajxxNo, 1)) {
                        for (int j = 1; j < pageMap.size(); j++) {
                            Map pageMapCell = (Map) pageMap.get(String.valueOf(j));
                            System.out.println("pageMapCell:" + pageMapCell);
                            System.out.println(Integer.valueOf((String) pageMapCell.get("PAGE_NO")));
                            if (!client.deleteFile(Integer.valueOf((String) pageMapCell.get("PAGE_NO")).intValue())) {
                                message = "删除已有档案图片失败" + client.getMessage();
                                break;
                            }
                        }
                        client.closeDocument();
                    }
                }
                for (int i = 0; i < fileCount; i++) {
                    bRet = false;
                    if (!client.openDocument(shareAjCode, shareJnxxNo, 1)) {
                        message = "打开共享案卷目录失败" + client.getMessage();
                        break;
                    }
                    String tmpFileName = client.loadFile(Integer.valueOf(i + 1).intValue());
                    if (!BasicFileUtil.isExistFile(BasicFileUtil.getMakeFilePath(workPath, tmpFileName))) {
                        message = "共享档案图片下载后不存在" + client.getMessage();
                        break;
                    }
                    if (!client.openDocument(ajCode, ajxxNo, 1)) {
                        message = "打开业务案卷目录失败" + client.getMessage();
                        break;
                    }
                    client.setFileDesc(fileDesc);
                    if (!client.appendFile(tmpFileName)) {
                        message = "添加新建案卷文件失败" + client.getMessage();
                        break;
                    }
                    bRet = true;
                    message = "添加业务案卷文件成功";
                }
            }
        } else {
            message = "设置工作路径失败";
        }
        System.out.println(message);
        client.closeDocument();
        return bRet;
    }

    public static boolean copyMultDocument(String ajCode, String newAjCode) {
        boolean bRet = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer)
            return client.copyMultDocument(ajCode, newAjCode);
        logger.info("文档服务连接失败:" + client.getMessage());
        client.closeDocument();
        return bRet;
    }

    public static boolean copyDocumentWithJnxxNo(DBExecuteTranMgr dbTran, docClient client, String shareAjCode, String shareJnxxNo, String ajCode, String ajxxNo, String workPath, boolean cleanBln) {
        String message = "";
        boolean bRet = false;
        if (client.setLocalDirectory(workPath)) {
            int fileCount = dbTran.getRowCount("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + shareAjCode + "' AND JNXX_NO = '" + shareJnxxNo + "'");
            if (fileCount == 0) {
                bRet = true;
                message = "共享档案中该目录无文件，业务档案无需共享";
            } else if (!cleanBln || (cleanBln && client.cleanDocument(ajCode, ajxxNo))) {
                for (int i = 0; i < fileCount; i++) {
                    bRet = false;
                    if (!client.openDocument(shareAjCode, shareJnxxNo, 1)) {
                        message = "打开共享案卷目录失败" + client.getMessage();
                        break;
                    }
                    String tmpFileName = client.loadFile(Integer.valueOf(i + 1).intValue());
                    if (!BasicFileUtil.isExistFile(BasicFileUtil.getMakeFilePath(workPath, tmpFileName))) {
                        message = "共享档案图片下载后不存在" + client.getMessage();
                        break;
                    }
                    if (!client.openDocument(ajCode, ajxxNo, 1)) {
                        message = "打开业务案卷目录失败" + client.getMessage();
                        break;
                    }
                    if (!client.appendFile(tmpFileName)) {
                        message = "添加新建案卷文件失败" + client.getMessage();
                        break;
                    }
                    bRet = true;
                    message = "添加业务案卷文件成功";
                }
            } else {
                message = "清除业务档案目录失败" + client.getMessage();
            }
        } else {
            message = "设置工作路径失败";
        }
        System.out.println(message);
        client.closeDocument();
        return bRet;
    }

    public static boolean saveUrlAs(String photoUrl, String fileName) {
        try {
            URL url = new URL(photoUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            DataInputStream in = new DataInputStream(connection.getInputStream());
            DataOutputStream out = new DataOutputStream(new FileOutputStream(fileName));
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) > 0)
                out.write(buffer, 0, count);
            out.close();
            in.close();
            return true;
        } catch (Exception var8) {
            var8.printStackTrace();
            return false;
        }
    }


    public static List pdfToImagePath(String ajCode, String downloadFilePath, String tempPath, String pdfJnxxNo) {
        return null;
    }
}
