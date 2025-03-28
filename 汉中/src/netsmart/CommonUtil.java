package netsmart;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import systemconfig.systemConfigMgr;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.*;
import java.util.Map.Entry;

public class CommonUtil {
    private static Logger logger = Logger.getLogger("util.CommonUtil");
    private static DBExecuteTranMgr dbTran = new DBExecuteTranMgr();



    public static Map getMapByJson(JSONObject reqJson, boolean toUpperCaseBln) {
        Map reqMap = new HashMap();
        // 循环转换
        Iterator it = reqJson.entrySet().iterator();
        while (it.hasNext()) {
            Entry entry = (Entry) it.next();
            if (toUpperCaseBln) {
                reqMap.put(entry.getKey().toString().toUpperCase(), entry.getValue());
            } else {
                reqMap.put(entry.getKey(), entry.getValue());
            }
        }
        return reqMap;
    }

    public static Map getMapByJson(JSONObject reqJson) {
        Map reqMap = new HashMap();
        // 循环转换
        Iterator it = reqJson.entrySet().iterator();
        while (it.hasNext()) {
            Entry entry = (Entry) it.next();
            String value = "";
            String key = (String) entry.getKey();
            if (entry.getValue() instanceof JSONObject) {
                JSONObject tmpJson = (JSONObject) entry.getValue();
                if (tmpJson.isNullObject()) {
                    reqMap.put(entry.getKey(), "");
                } else {
                    reqMap.put(entry.getKey(), entry.getValue());
                }
            } else {
                reqMap.put(entry.getKey(), entry.getValue());
            }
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
            if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                String loadFile = client.loadFile(1);
                System.out.println("loadFile:" + loadFile);
                if (BasicStringUtil.isNullString(loadFile)) {
                    resultFilePath = null;
                } else {
                    resultFilePath = BasicFileUtil.getMakeFilePath(pdfTempDirPath, loadFile);
                    System.out.println("resultFilePath:" + resultFilePath);
                }
            } else {
                System.out.println("打开目录失败:" + ajCode + "," + jnxxNo + "," + client.getMessage());
            }
        }
        client.closeDocument();
        client.disConnectServer();
        return resultFilePath;
    }

    /**
     * 入参：AJ_CODE,JNXX_NO,WORK_PATH 回参：FILE_PATH 适用于目录只有一个文件时，比如凭证查询，证明查询等
     * 返回文件路径
     *
     * @param reqMap
     * @return
     */
    public static String downloadFileOnly(Map reqMap) {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        String resultFilePath = "";
        if (connectServer) {
            client.setLocalDirectory((String) reqMap.get("WORK_PATH"));
            if (client.openDocument((String) reqMap.get("AJ_CODE"), (String) reqMap.get("JNXX_NO"),
                    docClient.DOC_WRITE_MODE)) {
                String loadFile = client.loadFile(1);
                System.out.println("loadFile:" + loadFile);
                resultFilePath = BasicFileUtil.getMakeFilePath((String) reqMap.get("WORK_PATH"), loadFile);
                System.out.println("resultFilePath:" + resultFilePath);
                reqMap.put("PDF_FILEPATH", resultFilePath);
            } else {
                System.out.println("打开目录失败:" + (String) reqMap.get("AJ_CODE") + "," + (String) reqMap.get("JNXX_NO")
                        + "," + client.getMessage());
            }
        }
        client.closeDocument();
        client.disConnectServer();
        return resultFilePath;
    }

    public static String getBefFlowJnxxNo(String jnxxNo, String pdfType) {
        String selSql = "SELECT ID FROM PDF_CUSTOM_JNXX WHERE JNXX_NO = '" + jnxxNo + "' AND CODE = '" + pdfType
                + "-SIGN'";
        String nowId = dbTran.getFirstSQLFieldValue(selSql);
        if (BasicStringUtil.isNullString(nowId)) {
            return "0";
        } else {
            int idInt = Integer.valueOf(nowId) - 1;
            String selJnxxSql = "SELECT JNXX_NO FROM PDF_CUSTOM_JNXX WHERE ID = '" + idInt + "'";
            System.out.println("selJnxxSql:" + selJnxxSql);
            return dbTran.getFirstSQLFieldValue(selJnxxSql);
        }
    }

    public static String getBefFlowJnxxNo(String ajCode, String jnxxNo, String pdfType) {
        String selSql = "SELECT ID FROM PDF_CUSTOM_JNXX WHERE JNXX_NO = '" + jnxxNo + "' AND CODE = '" + pdfType
                + "-SIGN'";
        System.out.println("getBefFlowJnxxNo:" + selSql);
        String nowId = dbTran.getFirstSQLFieldValue(selSql);
        if (BasicStringUtil.isNullString(nowId)) {
            return "0";
        } else {
            int idInt = Integer.valueOf(nowId) - 1;
            String selJnxxSql = "SELECT JNXX_NO FROM PDF_CUSTOM_JNXX WHERE ID = '" + idInt + "'";
            System.out.println("selJnxxSql:" + selJnxxSql);
            return dbTran.getFirstSQLFieldValue(selJnxxSql);
        }
    }

    public static String getBefFlowJnxxNo(String ajCode, String jnxxNo, String pdfType, String flowCode) {
        if ("10".equals(flowCode) && "DKSQB".equals(pdfType)) {
            Map flowMap = dbTran.getSelectSQLFieldMap("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + pdfType + "'");
            System.out.println("flowMap:" + flowMap);
            String flowJnxxNo = (String) flowMap.get("JNXX_NO");
            return flowJnxxNo;
        } else if ("15".equals(flowCode) && "DKSQB".equals(pdfType)) {
            return getBefFlowJnxxNo(ajCode, jnxxNo, pdfType);
        } else if ("20".equals(flowCode) && "DKSQB".equals(pdfType)) {
            String selSql = "SELECT JNXX_NO FROM PDF_CUSTOM_JNXX WHERE FLOW_CODE = '15' AND CODE = '" + pdfType + "-SIGN'";
            if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE = '" + ajCode + "' "
                    + " AND JNXX_NO = (SELECT JNXX_NO FROM PDF_CUSTOM_JNXX WHERE FLOW_CODE = '15' AND CODE = '" + pdfType + "-SIGN')"
                    + " AND FILE_NUM > 0")) {
                return dbTran.getFirstSQLFieldValue("SELECT JNXX_NO FROM PDF_CUSTOM_JNXX WHERE FLOW_CODE = '15' AND CODE = '" + pdfType + "-SIGN'");
            } else {
                return dbTran.getFirstSQLFieldValue("SELECT JNXX_NO FROM PDF_CUSTOM_JNXX WHERE FLOW_CODE = '10' AND CODE = '" + pdfType + "-SIGN'");
            }
        } else {
            return getBefFlowJnxxNo(ajCode, jnxxNo, pdfType);
        }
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

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName,
                                     String pdfTempDirPath, boolean cleanBln, String fileDesc, String chartset) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (createJnxx(ajCode, jnxxNo, jnxxTitle))
            // if(client.insertDocJnxx(ajCode, jnxxNo, jnxxTitle))
            {
                if (!cleanBln || (cleanBln && client.cleanDocument(ajCode, jnxxNo))) {
                    if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                        client.setFileDescUTF(fileDesc);
                        if (client.appendFile(fileName)) {
                            // BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath,
                            // fileName));
                            appendFlag = true;
                        } else {
                            logger.info("文件上传失败:" + client.getMessage());
                        }
                    } else {
                        logger.info("打开案卷失败:" + client.getMessage());
                    }
                } else {
                    logger.info("清除目录失败:" + client.getMessage());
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

    public static boolean replaceFileByFileDesc(String ajCode, String jnxxNo, String jnxxTitle, String fileName,
                                                String pdfTempDirPath, boolean cleanBln, String fileDesc) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (createJnxx(ajCode, jnxxNo, jnxxTitle))
            // if(client.insertDocJnxx(ajCode, jnxxNo, jnxxTitle))
            {
                if (!cleanBln || (cleanBln && client.cleanDocument(ajCode, jnxxNo))) {
                    if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                        String pageNo = dbTran.getFirstSQLFieldValue("SELECT PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode
                                + "' AND JNXX_NO = '" + jnxxNo + "' AND FILE_DESC = '" + fileDesc + "'");
                        if (client.deleteFile(Integer.valueOf(pageNo))) {
                            client.setFileDesc(fileDesc);
                            if (client.appendFile(fileName)) {
                                // BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath,
                                // fileName));
                                appendFlag = true;
                            } else {
                                logger.info("文件上传失败:" + client.getMessage());
                            }
                        } else {
                            logger.info("文件删除失败:" + client.getMessage());
                        }
                    } else {
                        logger.info("打开案卷失败:" + client.getMessage());
                    }
                } else {
                    logger.info("清除目录失败:" + client.getMessage());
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

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName,
                                     String pdfTempDirPath, boolean cleanBln, String fileDesc) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (createJnxx(ajCode, jnxxNo, jnxxTitle))
            // if(client.insertDocJnxx(ajCode, jnxxNo, jnxxTitle))
            {
                if (!cleanBln || (cleanBln && client.cleanDocument(ajCode, jnxxNo))) {
                    if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                        client.setFileDesc(fileDesc);
                        if (client.appendFile(fileName)) {
                            // BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath,
                            // fileName));
                            appendFlag = true;
                        } else {
                            logger.info("文件上传失败:" + client.getMessage());
                        }
                    } else {
                        logger.info("打开案卷失败:" + client.getMessage());
                    }
                } else {
                    logger.info("清除目录失败:" + client.getMessage());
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

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName,
                                     String pdfTempDirPath, boolean cleanBln) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (createJnxx(ajCode, jnxxNo, jnxxTitle))
            // if(client.insertDocJnxx(ajCode, jnxxNo, jnxxTitle))
            {
                if (!cleanBln || (cleanBln && client.cleanDocument(ajCode, jnxxNo))) {
                    if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                        if (client.appendFile(fileName)) {
                            // BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath,
                            // fileName));
                            appendFlag = true;
                        } else {
                            logger.info("文件上传失败:" + client.getMessage());
                        }
                    } else {
                        logger.info("打开案卷失败:" + client.getMessage());
                    }
                } else {
                    logger.info("清除目录失败:" + client.getMessage());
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

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName,
                                     String pdfTempDirPath) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (createJnxx(ajCode, jnxxNo, jnxxTitle))
            // if(client.insertDocJnxx(ajCode, jnxxNo, jnxxTitle))
            {
                client.cleanDocument(ajCode, jnxxNo);
                if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                    if (client.appendFile(fileName)) {
                        // BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath,
                        // fileName));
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
            BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), "utf-8"));
            StringBuffer sb = new StringBuffer("");
            String temp;
            while ((temp = br.readLine()) != null) {
                sb.append(temp);
            }
            br.close();
            String acceptjson = sb.toString();
            if (BasicStringUtil.isNotNullString(acceptjson)) {
                jo = JSONObject.fromObject(acceptjson);
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return jo;
    }

    public static JSONObject getParameters(HttpServletRequest request) throws UnsupportedEncodingException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), "utf-8"));
        StringBuffer sb = new StringBuffer("");
        String temp;
        while ((temp = br.readLine()) != null) {
            sb.append(temp);
        }
        br.close();
        String acceptjson = sb.toString();
        JSONObject jo = null;
        if (BasicStringUtil.isNotNullString(acceptjson)) {
            jo = JSONObject.fromObject(acceptjson);
        }
        return jo;
    }

    public static JSONObject getJson(String urlStr) {
        InputStream is = null;
        try {
            URL url = new URL(urlStr);
            is = url.openStream();
            BufferedReader rd = new BufferedReader(new InputStreamReader(is, Charset.forName("UTF-8")));
            String jsonText = readAll(rd);
            JSONObject json = JSONObject.fromObject(jsonText);
            return json;
        } catch (MalformedURLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        return null;
    }

    private static String readAll(Reader rd) throws IOException {
        StringBuilder sb = new StringBuilder();
        int cp;
        while ((cp = rd.read()) != -1) {
            sb.append((char) cp);
        }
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

            StringBuffer sb = new StringBuffer("");
            String lines;
            while ((lines = reader.readLine()) != null) {
                lines = new String(lines.getBytes(), chartset);
                sb.append(lines);
            }
            JSONObject resultJson = JSONObject.fromObject(sb.toString());
            reader.close();
            connection.disconnect();
            return resultJson;
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static JSONObject postJson(String address, JSONObject json, int timeout) {
        PrintWriter out = null;
        try {
            URL url = new URL(address);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setRequestMethod("POST");
            connection.setUseCaches(false);
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.connect();

            OutputStreamWriter outWriter = new OutputStreamWriter(connection.getOutputStream(), "utf-8");
            out = new PrintWriter(outWriter);
            out.print(json);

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
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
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

            OutputStreamWriter outWriter = new OutputStreamWriter(connection.getOutputStream(), "utf-8");
            out = new PrintWriter(outWriter);
            out.print(json);

            out.flush();
            out.close();

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));

            StringBuffer sb = new StringBuffer("");
            String lines;
            while ((lines = reader.readLine()) != null) {
                lines = new String(lines.getBytes(), "utf-8");
                sb.append(lines);
            }
            String decodedData = sb.toString();

            JSONObject resultJson = JSONObject.fromObject(sb.toString());
            reader.close();
            connection.disconnect();
            return resultJson;
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle) {
        boolean retFlag = false;
        String existJnxx = dbTran.getFirstSQLFieldValue(
                "SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
        if (BasicStringUtil.isNullString(existJnxx)) {
            Map tmpMap = dbTran.getSelectSQLFieldMap(
                    "select aj_code,aj_type,aj_year,aj_branch,AJ_DATE JNXX_DATE from loan_main_ajxx where aj_code ='"
                            + ajCode + "'");
            String item_order = dbTran
                    .getFirstSQLFieldValue("select (count(*)+1) from  where aj_code ='" + ajCode + "' ");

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
        if (BasicStringUtil.isNullString(callbackUrl)) {
            return "";
        }
        String result = callbackUrl;

        result = result.replaceAll("%23", "#");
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

    public static String transHttpCharBak(String callbackUrl) {

        if (BasicStringUtil.isNullString(callbackUrl)) {
            return "";
        }
        String result = callbackUrl;
        result = result.replaceAll("#", "%23");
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




    private static boolean isLetterDigitOrChinese(String str, boolean isNullBln) {
        String regex = "^[()（）a-z0-9A-Z一-龥]+$";
        if (isNullBln) {
            if (BasicStringUtil.isNullString(str)) {
                return false;
            }

            return str.matches(regex);
        }

        if (BasicStringUtil.isNullString(str)) {
            return true;
        }

        return str.matches(regex);
    }

    public static String getCommonHostAddr() {
        return systemConfigMgr.getConfigString("hostAddr");
    }

    public static String getCommonNWHostAddr() {
        return systemConfigMgr.getConfigString("nwhostAddr");
    }

    public static String getWTNewAjCode(String ajBranch, String ajType) {
        String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always",
                BasicDateUtil.getCurrentYearString() + "-" + ajBranch + "-" + ajType);
        ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
        String ajCodeStr = systemConfigMgr.getConfigString("RSA.wtajcodeprefix");
        if (BasicStringUtil.isNullString(ajCodeStr)) {
            ajCodeStr = "22";
        }
        return ajCodeStr + BasicDateUtil.getCurrentYearString() + ajBranch + ajType + ajNo;
    }

    /**
     * 将PDF指定页数转成图片，返回还是返回整个list
     *
     * @param filePath
     * @return
     */
    public static List<String> pdfToImagePath(String ajCode, String filePath, String tempPath, String index) {
        List<String> list = new ArrayList<String>();
        String fileDirectory = BasicFileUtil.getMakeFilePath(tempPath, ajCode);
        // String fileDirectory =
        // filePath.substring(0,filePath.lastIndexOf("."));//获取去除后缀的文件路径

        String imagePath;
        File file = new File(filePath);
        try {
            File f = new File(fileDirectory);
            if (!f.exists()) {
                f.mkdir();
            }
            PDDocument doc = PDDocument.load(file);
            PDFRenderer renderer = new PDFRenderer(doc);
            int pageCount = doc.getNumberOfPages();
            for (int i = 0; i < pageCount; i++) {
                // 方式1,第二个参数是设置缩放比(即像素)
                // BufferedImage image = renderer.renderImageWithDPI(i, 296);
                // 方式2,第二个参数是设置缩放比(即像素)
                imagePath = BasicFileUtil.getMakeFilePath(fileDirectory, ajCode + "_sign_view_" + i + ".jpg");
                if (i == (Integer.valueOf(index) - 1)) {
                    System.out.println("做PDF转换图片处理");
                    BufferedImage image = renderer.renderImage(Integer.valueOf(index) - 1, 1.25f); // 第二个参数越大生成图片分辨率越高，转换时间也就越长
                    // imagePath = fileDirectory + "/"+i + ".jpg";
                    ImageIO.write(image, "PNG", new File(imagePath));
                }
                list.add(imagePath);
            }
            doc.close(); // 关闭文件,不然该pdf文件会一直被占用。
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 将PDF按页数每页转换成一个jpg图片
     *
     * @param filePath
     * @return
     */
    public static List<String> pdfToImagePath(String ajCode, String filePath, String tempPath) {
        List<String> list = new ArrayList<String>();
        String fileDirectory = BasicFileUtil.getMakeFilePath(tempPath, ajCode);
        // String fileDirectory =
        // filePath.substring(0,filePath.lastIndexOf("."));//获取去除后缀的文件路径

        String imagePath;
        File file = new File(filePath);
        try {
            File f = new File(fileDirectory);
            if (!f.exists()) {
                f.mkdir();
            }
            PDDocument doc = PDDocument.load(file);
            PDFRenderer renderer = new PDFRenderer(doc);
            int pageCount = doc.getNumberOfPages();
            for (int i = 0; i < pageCount; i++) {
                // 方式1,第二个参数是设置缩放比(即像素)
                // BufferedImage image = renderer.renderImageWithDPI(i, 296);
                // 方式2,第二个参数是设置缩放比(即像素)
                BufferedImage image = renderer.renderImage(i, 1.25f); // 第二个参数越大生成图片分辨率越高，转换时间也就越长
                imagePath = BasicFileUtil.getMakeFilePath(fileDirectory, ajCode + "_sign_view_" + i + ".jpg");
                // imagePath = fileDirectory + "/"+i + ".jpg";
                ImageIO.write(image, "PNG", new File(imagePath));
                list.add(imagePath);
            }
            doc.close(); // 关闭文件,不然该pdf文件会一直被占用。
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void main(String[] args) {
//		pdfToImagePath("123", "E:\\Users\\yuzq\\Documents\\WeChat Files\\wxid_6417684178311\\FileStorage\\File\\2022-08\\20220831181638209GNRX.pdf", "D://");
//		System.out.println(BasicHmacMd5.HMAC_MD5("4548", "888888"));
        String filePath = "F:\\测试图片与文本\\银行卡.png";
        String outPath = "F:\\测试图片与文本\\123.pdf";
//        System.out.println(fileToBase64(filePath));
    }

    public static boolean copyDocumentWithJnxxNoCleanByFileDesc(DBExecuteTranMgr dbTran, docClient client,
                                                                String shareAjCode, String shareJnxxNo, String ajCode, String ajxxNo, String workPath, boolean cleanBln,
                                                                String fileDesc) {
        String message = "";
        boolean bRet = false;
        if (client.setLocalDirectory(workPath)) {
            int fileCount = dbTran.getRowCount("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + shareAjCode
                    + "' AND JNXX_NO = '" + shareJnxxNo + "'");
            if (fileCount == 0) {
                bRet = true;
                message = "共享档案中该目录无文件，业务档案无需共享";
            } else {

                if (cleanBln) {
                    // 删除已经存在该渠道聚合进来的档案，重新添加，而不影响其他渠道聚合的档案
                    Map pageMap = dbTran.ExecuteSelectAllSQL(
                            "SELECT PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode + "' AND JNXX_NO = '"
                                    + ajxxNo + "' AND FILE_DESC = '" + fileDesc + "' ORDER BY PAGE_NO DESC");
                    System.out.println("pageMap:" + pageMap);
                    Map pageMapCell = new HashMap();
                    if (pageMap.size() > 0) {
                        if (client.openDocument(ajCode, ajxxNo, docClient.DOC_WRITE_MODE)) {
                            for (int i = 1; i < pageMap.size(); i++) {
                                pageMapCell = (Map) pageMap.get(String.valueOf(i));
                                System.out.println("pageMapCell:" + pageMapCell);
                                System.out.println(Integer.valueOf((String) pageMapCell.get("PAGE_NO")));
                                if (!client.deleteFile(Integer.valueOf((String) pageMapCell.get("PAGE_NO")))) {
                                    message = "删除已有档案图片失败" + client.getMessage();
                                    break;
                                }
                            }
                            client.closeDocument();
                        }
                    }
                }

                for (int i = 0; i < fileCount; i++) {
                    bRet = false;
                    if (client.openDocument(shareAjCode, shareJnxxNo, docClient.DOC_WRITE_MODE)) {
                        String tmpFileName = client.loadFile(Integer.valueOf(i + 1));
                        if (BasicFileUtil.isExistFile(BasicFileUtil.getMakeFilePath(workPath, tmpFileName))) {
                            if (client.openDocument(ajCode, ajxxNo, docClient.DOC_WRITE_MODE)) {
                                client.setFileDesc(fileDesc);
                                if (client.appendFile(tmpFileName)) {
                                    bRet = true;
                                    message = "添加业务案卷文件成功";
                                } else {
                                    message = "添加新建案卷文件失败" + client.getMessage();
                                    break;
                                }
                            } else {
                                message = "打开业务案卷目录失败" + client.getMessage();
                                break;
                            }

                        } else {
                            message = "共享档案图片下载后不存在" + client.getMessage();
                            break;
                        }
                    } else {
                        message = "打开共享案卷目录失败" + client.getMessage();
                        break;
                    }
                }
            }
        } else {
            message = "设置工作路径失败";
        }
        System.out.println(message);
        client.closeDocument();
        return bRet;
    }

    public static boolean copyDocumentWithJnxxNo(String oldAjCode, String newAjCode) {

        boolean bRet = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            Map oldJnxxMap = dbTran.ExecuteSelectAllSQL("SELECT * FROM  WHERE AJ_CODE = '" + oldAjCode + "'");
            System.out.println("oldJnxxMap:" + oldJnxxMap);
            Map oldJnxxMapCell = new HashMap();
            for (int i = 1; i < oldJnxxMap.size(); i++) {
                oldJnxxMapCell = (Map) oldJnxxMap.get(String.valueOf(i));
                System.out.println("oldJnxxMapCell:" + oldJnxxMapCell);
                String oldJnxxTitle = (String) oldJnxxMapCell.get("JNXX_TITLE");
                String oldJnxxNo = (String) oldJnxxMapCell.get("JNXX_NO");
                String oldFileNum = (String) oldJnxxMapCell.get("FILE_NUM");
                Map newJnxxMap = dbTran.getSelectSQLFieldMap("SELECT * FROM  WHERE AJ_CODE = '" + newAjCode + "' AND JNXX_TITLE = '" + oldJnxxTitle + "'");
                System.out.println("newJnxxMap:" + newJnxxMap);
                if (newJnxxMap.size() > 1) {
                    String newJnxxNo = (String) newJnxxMap.get("JNXX_NO");
                    System.out.println("不需要创建目录");
                    if (!"0".equals(oldFileNum)) {
                        if (!client.copyDocumentWithJnxxNo(oldAjCode, oldJnxxNo, newAjCode, newJnxxNo)) {
                            return false;
                        }
                    }
                } else {
                    if (CommonUtil.createJnxx(newAjCode, oldJnxxNo, oldJnxxTitle)) {
                        System.out.println("创建目录成功");
                        if (!"0".equals(oldFileNum)) {
                            System.out.println("文件数量不为0");
                            if (!client.copyDocumentWithJnxxNo(oldAjCode, oldJnxxNo, newAjCode, oldJnxxNo)) {
                                System.out.println("同步不成功" + client.getMessage());
                                return false;
                            } else {
                                System.out.println("同步成功");
                            }
                        }
                    } else {
                        break;
                    }
                }
            }
            bRet = true;
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.closeDocument();
        return bRet;
    }

    public static boolean copyMultDocument(String ajCode, String newAjCode) {
        boolean bRet = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            return client.copyMultDocument(ajCode, newAjCode);
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.closeDocument();
        return bRet;
    }

    public static boolean copyDocumentWithJnxxNo(DBExecuteTranMgr dbTran, docClient client, String shareAjCode,
                                                 String shareJnxxNo, String ajCode, String ajxxNo, String workPath, boolean cleanBln) {
        String message = "";
        boolean bRet = false;
        if (client.setLocalDirectory(workPath)) {
            int fileCount = dbTran.getRowCount("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + shareAjCode
                    + "' AND JNXX_NO = '" + shareJnxxNo + "'");
            if (fileCount == 0) {
                bRet = true;
                message = "共享档案中该目录无文件，业务档案无需共享";
            } else {

                if (!cleanBln || (cleanBln && client.cleanDocument(ajCode, ajxxNo))) {
                    for (int i = 0; i < fileCount; i++) {
                        bRet = false;
                        if (client.openDocument(shareAjCode, shareJnxxNo, docClient.DOC_WRITE_MODE)) {
                            String tmpFileName = client.loadFile(Integer.valueOf(i + 1));
                            if (BasicFileUtil.isExistFile(BasicFileUtil.getMakeFilePath(workPath, tmpFileName))) {
                                if (client.openDocument(ajCode, ajxxNo, docClient.DOC_WRITE_MODE)) {
                                    if (client.appendFile(tmpFileName)) {
                                        bRet = true;
                                        message = "添加业务案卷文件成功";
                                    } else {
                                        message = "添加新建案卷文件失败" + client.getMessage();
                                        break;
                                    }
                                } else {
                                    message = "打开业务案卷目录失败" + client.getMessage();
                                    break;
                                }

                            } else {
                                message = "共享档案图片下载后不存在" + client.getMessage();
                                break;
                            }
                        } else {
                            message = "打开共享案卷目录失败" + client.getMessage();
                            break;
                        }
                    }
                } else {
                    message = "清除业务档案目录失败" + client.getMessage();
                }
            }
        } else {
            message = "设置工作路径失败";
        }
        System.out.println(message);
        client.closeDocument();
        return bRet;
    }

    public static boolean saveUrlAs(String photoUrl, String fileName) {
        // 此方法只能用户HTTP协议
        try {
            URL url = new URL(photoUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            DataInputStream in = new DataInputStream(connection.getInputStream());
            DataOutputStream out = new DataOutputStream(new FileOutputStream(fileName));
            byte[] buffer = new byte[4096];
            int count = 0;
            while ((count = in.read(buffer)) > 0) {
                out.write(buffer, 0, count);
            }
            out.close();
            in.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
