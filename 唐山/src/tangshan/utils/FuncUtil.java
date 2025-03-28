package tangshan.utils;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import com.cloopen.rest.sdk.utils.encoder.BASE64Encoder;
import com.sun.pdfview.PDFFile;
import com.sun.pdfview.PDFPage;
import com.sun.pdfview.PDFRenderer;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpMethod;
import org.apache.commons.httpclient.NameValuePair;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.params.HttpConnectionManagerParams;
import org.apache.log4j.Logger;
import rsmemory.pdf.pdftemplateform.ImageDPIUtil;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import sun.misc.BASE64Decoder;
import systemconfig.systemConfigMgr;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FuncUtil {
    private static final Logger log = Logger.getLogger("netsmart.zjgjj.ajax.util.FuncUtil");

    public static String getRootPath() {
        String classpath = FuncUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static String setReturnJson(Map datamap) {
        JSONObject jo = new JSONObject();
        jo.putAll(datamap);
        return jo.toString();
    }

    public static boolean makeDir(String localPath, Map<String, String> resultMap) {
        boolean flag = false;
        if (BasicFileUtil.isExistFolder(localPath)) {
            flag = true;
        } else if (BasicFileUtil.makeDirectory(localPath)) {
            flag = true;
        } else {
            log.info("创建存放下载文件的文件夹失败了，localPath:" + localPath);
            resultMap.put("code", "0");
            resultMap.put("message", "创建存放下载文件的文件夹失败了。");
        }
        return flag;
    }

    public static JSONObject getPostParameters(HttpServletRequest request) {
        JSONObject jo = null;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader((InputStream)request.getInputStream(), "utf-8"));
            StringBuffer sb = new StringBuffer("");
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

    public static String encodeBase64File(String path) throws Exception {
        File file = new File(path);
        FileInputStream inputFile = new FileInputStream(file);
        InputStreamReader in = new InputStreamReader(new FileInputStream(file), "UTF-8");
        byte[] buffer = new byte[(int)file.length()];
        inputFile.read(buffer);
        inputFile.close();
        String base64Str = (new BASE64Encoder()).encode(buffer);
        return base64Str;
    }

    public static String getToken() {
        log.info("进入token生成方法");
        String ywip = systemConfigMgr.getConfigString("zhenjiang.ywip");
        log.info("ywip" + ywip);
        String tokenurl = ywip + "oauth/token";
        log.info("tokenurl" + tokenurl);
        String tokenUser = systemConfigMgr.getConfigString("zhenjiang.token.username");
        String tokenPassword = systemConfigMgr.getConfigString("zhenjiang.token.password");
        String tokenClient = systemConfigMgr.getConfigString("zhenjiang.token.clientAuth");
        Map<Object, Object> tokenMap = new HashMap<>();
        tokenMap.put("username", tokenUser);
        tokenMap.put("password", tokenPassword);
        tokenMap.put("grant_type", tokenClient);
        String retStr = connection((Map)tokenMap, tokenurl);
        Map<String, Object> dataMap = null;
        String accessToken = "";
        if (BasicStringUtil.isNotNullString(retStr)) {
            JSONObject jSONObject = JSONObject.fromObject(retStr);
            accessToken = (String)jSONObject.get("access_token");
        } else {
            log.error("---获取token失败---,username:" + tokenUser + ",password:" + tokenPassword + ",clientAuth:" + tokenClient);
        }
        log.info("进入token生成完毕");
        return accessToken;
    }

    public static String connection(Map<String, String> map, String strURL) {
        HttpClient httpClient = new HttpClient();
        httpClient.getParams().setAuthenticationPreemptive(true);
        HttpConnectionManagerParams managerParams = httpClient.getHttpConnectionManager().getParams();
        managerParams.setConnectionTimeout(30000);
        managerParams.setSoTimeout(120000);
        PostMethod postMethod = new PostMethod(strURL);
        String strResponse = null;
        StringBuffer buffer = new StringBuffer();
        try {
            NameValuePair[] nvps = new NameValuePair[map.size()];
            int index = 0;
            for (String key : map.keySet())
                nvps[index++] = new NameValuePair(key, map.get(key));
            postMethod.setRequestBody(nvps);
            System.out.println("---设置请求头--");
            postMethod.setRequestHeader("Authorization", "Basic c2VydmljZToxMjM=");
            postMethod.setRequestHeader("open-appid", "ywpt");
            int statusCode = httpClient.executeMethod((HttpMethod)postMethod);
            if (statusCode != 200)
                throw new IllegalStateException("Method failed: " + postMethod.getStatusLine());
            BufferedReader reader = null;
            reader = new BufferedReader(new InputStreamReader(postMethod.getResponseBodyAsStream(), "UTF-8"));
            while ((strResponse = reader.readLine()) != null)
                buffer.append(strResponse);
        } catch (Exception ex) {
            throw new IllegalStateException(ex.toString());
        } finally {
            postMethod.releaseConnection();
        }
        String str = buffer.toString();
        return str;
    }

    public static String interfaceUtil(String path, String data, String req) {
        try {
            URL url = new URL(path + "&open-appid=ywpt");
            log.info("---请求业务系统链接---" + url);
            HttpURLConnection conn = (HttpURLConnection)url.openConnection();
            PrintWriter out = null;
            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");
            conn.setRequestProperty("Authorization", "Basic c2VydmljZToxMjM=");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            if ("GET" == req) {
                conn.setRequestMethod("GET");
                conn.connect();
            } else if ("POST" == req) {
                conn.setRequestMethod("POST");
                out = new PrintWriter(conn.getOutputStream());
                out.print(data);
                out.flush();
            } else {
                System.out.println("---确认请求类型（需大写）req:" + req);
            }
            InputStream is = conn.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String str = "";
            String retStr = "";
            while ((str = br.readLine()) != null) {
                str = new String(str.getBytes(), "utf-8");
                System.out.println(str);
                retStr = retStr + str;
            }
            is.close();
            conn.disconnect();
            if (!BasicStringUtil.isNotNullString(retStr))
                log.info("---接口调用返回结果为空---");
            return retStr;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("调用接口时001失败了", e);
            return null;
        }
    }

    public static Map<String, String> getStringToMap(String str) {
        String[] strings = str.split("&");
        Map<Object, Object> dataMap = new HashMap<>();
        for (int i = 0; i < strings.length; i++) {
            String a01 = strings[i];
            String aKey = a01.substring(0, a01.indexOf("="));
            String aValue = a01.substring(a01.indexOf("=") + 1, a01.length());
            dataMap.put(aKey, aValue);
        }
        return (Map)dataMap;
    }

    public static String getAjtypebyBusinessCode(String businessCode, DBExecuteTranMgr dbTran) {
        String ajType = "";
        String selsql = "select code from basic_doc_info where id = (select doc_id from basic_doc_business where business_code = '" + businessCode + "')";
        ajType = dbTran.getFirstSQLFieldValue(selsql);
        if (BasicStringUtil.isNullString(ajType))
            log.error("此业务类型没有配置！");
        return ajType;
    }

    public static String getAjCodebyField01AjType(String field01, String ajType, DBExecuteTranMgr dbTran) {
        return dbTran.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01 = '" + field01 + "' and aj_type = '" + ajType + "'");
    }

    public static boolean makePath(String localPath) {
        boolean retFlag = false;
        if (!BasicFileUtil.isExistFolder(localPath)) {
            if (BasicFileUtil.makeDirectory(localPath)) {
                retFlag = true;
            } else {
                log.error("创建文件存放路径失败了，localpath:" + localPath);
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }

    public static void decoderBase64File(String base64Code, String targetPath) throws Exception {
        byte[] buffer = (new BASE64Decoder()).decodeBuffer(base64Code);
        FileOutputStream out = new FileOutputStream(targetPath);
        out.write(buffer);
        out.close();
    }

    public static boolean getPdfFile(DBExecuteTranMgr dbTran, String localPath, String fileName, Map xmlDataMap) {
        boolean retFlag = false;
        if (!BasicFileUtil.isExistFolder(localPath)) {
            if (BasicFileUtil.makeDirectory(localPath)) {
                retFlag = true;
            } else {
                log.error("创建文件存放路径失败了，localpath:" + localPath);
            }
        } else {
            retFlag = true;
        }
        if (retFlag) {
            retFlag = false;
            String fileTypeCode = (String)xmlDataMap.get("FILETYPE");
            if (makeXmlPdfFile(dbTran, xmlDataMap, localPath, fileName, fileTypeCode)) {
                retFlag = true;
                log.info("pdf生成成功!生成的pdf位置在：path:" + BasicFileUtil.getMakeFilePath(localPath, fileName));
            } else {
                retFlag = false;
            }
        } else {
            log.info("文件夹创建失败了！");
        }
        return retFlag;
    }

    public static boolean makeXmlPdfFile(DBExecuteTranMgr dbTran, Map flzlGdMap, String localPath, String fileName, String typeCode) {
        String filePathName = BasicFileUtil.getMakeFilePath(localPath, fileName);
        System.out.println("----生成文件时code为：" + typeCode);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(typeCode);
        File outFile = new File(filePathName);
        boolean bRet = tmpField.writePdfTemplateFile(outFile, flzlGdMap);
        if (bRet) {
            log.info("----PDF生成成功了，FIELD01:" + flzlGdMap.get("FIELD01") + ";路径为：" + filePathName);
        } else {
            log.info("--------PDF生成失败了");
        }
        return bRet;
    }

    public boolean certPdf(DBExecuteTranMgr dbTran, String newPdfPath, String signPdf, String pdfTmpJnxxNo) {
        boolean bRet = false;
        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");
        String certSN = dbTran.getFirstSQLFieldValue("SELECT CERT_SN FROM BS_TYPE_CODE_INFO WHERE TYPE_CODE = (SELECT FILE_TYPE_CODE FROM LOAN_MAIN_AJXXNAME WHERE ID =" + pdfTmpJnxxNo + ")");
        if (BasicStringUtil.isNullString(certSN))
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPath));
            if (BasicStringUtil.isNotNullString(certSN)) {
                ChannelMessage pdfSign = anySignClientTool.pdfSign(certSN, pdfBty);
                log.info("66667-2-签章状态码：" + pdfSign.getStatusCode());
                log.info("666607-3-签章状态信息：" + pdfSign.getStatusInfo());
                if ("200".equals(pdfSign.getStatusCode())) {
                    ClientUtil.writeByteArrayToFile(new File(signPdf), pdfSign.getBody());
                    bRet = true;
                }
            } else {
                log.info("66667-4-签章规则编号未配置");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bRet;
    }

    public static boolean deletereloaddata(String tablename, String ywlsh, String businessCode, DBExecuteTranMgr dbTran) {
        boolean retflag = false;
        String selsql = "";
        String updatsql = "";
        String uid = UUID.randomUUID().toString();
        if (BasicStringUtil.isNotNullString(businessCode)) {
            selsql = "select field01 from " + tablename + " where field01 ='" + ywlsh + "' and business_code = '" + businessCode + "' ";
            updatsql = "update " + tablename + " set field01 = field01||'" + uid + "_bak' where field01 = '" + ywlsh + "' and business_code = '" + businessCode + "'  ";
        } else {
            selsql = "select field01 from " + tablename + " where field01 ='" + ywlsh + "' ";
            updatsql = "update " + tablename + " set field01 = field01||'" + uid + "_bak' where field01 = '" + ywlsh + "'  ";
        }
        if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selsql))) {
            if (dbTran.ExecuteUpdateSQL(updatsql) > 0) {
                log.info("注释旧数据成功");
                retflag = true;
            } else {
                log.error("注释旧数据失败！tablename:" + tablename + "，updatsql:" + updatsql);
                return false;
            }
        } else {
            retflag = true;
        }
        return retflag;
    }

    public boolean certreocrd(DBExecuteTranMgr dbTran, String newPdfPath, String signPdf, String pdfTmpJnxxNo) {
        boolean bRet = false;
        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");
        String certSN = dbTran.getFirstSQLFieldValue("SELECT CERT_SN FROM BS_TYPE_CODE_INFO WHERE jnxx_NO =" + pdfTmpJnxxNo);
        if (BasicStringUtil.isNullString(certSN))
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        log.info("本文件签章代码为:" + certSN);
        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPath));
            if (BasicStringUtil.isNotNullString(certSN)) {
                ChannelMessage pdfSign = anySignClientTool.pdfSign(certSN, pdfBty);
                log.info("66667-2-签章状态码：" + pdfSign.getStatusCode());
                log.info("666607-3-签章状态信息：" + pdfSign.getStatusInfo());
                if ("200".equals(pdfSign.getStatusCode())) {
                    ClientUtil.writeByteArrayToFile(new File(signPdf), pdfSign.getBody());
                    bRet = true;
                }
            } else {
                log.info("66667-4-签章规则编号未配置");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bRet;
    }

    public static boolean cleanFile(String ajCode) {
        boolean bRet = false;
        docClient client = getDocClient();
        if (client != null)
            bRet = client.scanCleanFile(ajCode);
        client.closeDocument();
        client.disConnectServer();
        return bRet;
    }

    public static boolean appendAjxxFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String fileDesc, String localPath) {
        boolean bRet = false;
        checkData(ajCode, dbTran);
        docClient client = getDocClient();
        if (client != null) {
            log.info("文档服务连接成功");
            String existData = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
            if (BasicStringUtil.isNotNullString(existData)) {
                client.setLocalDirectory(localPath);
                log.info("准备打开案卷：" + ajCode + "  目录：" + jnxxNo);
                if (client.openDocument(ajCode, jnxxNo, 1)) {
                    client.setFileDescUTF(fileDesc);
                    log.info("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
                    if (client.appendFile(fileName)) {
                        log.info(fileName + "上传成功");
                        bRet = true;
                    } else {
                        log.info("---上传失败时，等待500ms，重新上传---");
                        try {
                            Thread.sleep(200L);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        if (client.appendFile(fileName)) {
                            System.out.println(fileName + "上传成功");
                            bRet = true;
                        } else {
                            log.info("--文件上传失败了3，ajCode:" + ajCode + ",fileName:" + fileName + ",文档服务报错：" + client
                                    .getMessage());
                        }
                    }
                } else {
                    log.info("打开案卷失败!" + client.getMessage());
                }
            } else {
                System.out.println("案卷" + ajCode + "下不存在目录:" + jnxxNo);
            }
            client.closeDocument();
            client.disConnectServer();
        } else {
            log.info("文档服务连接失败了。。。。");
        }
        if (bRet) {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '200' where aj_code = '" + ajCode + "'");
        } else {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '0' where aj_code = '" + ajCode + "'");
        }
        return bRet;
    }

    public static String loadAjFile(String ajCode, String jnxxNo, String pageNo, String localPath) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        checkData(ajCode, dbTran);
        docClient client = getDocClient();
        String fileName = "";
        if (client != null) {
            client.setLocalDirectory(localPath);
            log.info("---下载文件---ajCode:" + ajCode + ",jnxxNo:" + jnxxNo + ",pageNo:" + pageNo);
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                fileName = client.loadFile(BasicNumberUtil.getNumber(pageNo));
            } else {
                log.info("打开文档服务失败了：" + client.getMessage());
            }
            client.closeDocument();
            client.disConnectServer();
        } else {
            log.info("文档服务连接失败了！");
        }
        if (BasicStringUtil.isNotNullString(fileName)) {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '200' where aj_code = '" + ajCode + "'");
        } else {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '0' where aj_code = '" + ajCode + "'");
        }
        return fileName;
    }

    public static boolean deleteAjFileByPageNo(String ajCode, String jnxxNo, String pageNo) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        checkData(ajCode, dbTran);
        boolean retflag = false;
        docClient client = getDocClient();
        if (client != null) {
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                if (client.deleteFile(BasicNumberUtil.getNumber(pageNo))) {
                    retflag = true;
                } else {
                    log.info("---删除文件失败了：" + client.getMessage());
                }
            } else {
                log.info("打开文档服务失败了：" + client.getMessage());
            }
            client.closeDocument();
            client.disConnectServer();
        } else {
            log.info("文档服务连接失败了！");
        }
        if (retflag) {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '200' where aj_code = '" + ajCode + "'");
        } else {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '0' where aj_code = '" + ajCode + "'");
        }
        return retflag;
    }

    public static boolean ajcleanDocuments(String ajCode, String jnxxNo) {
        boolean bRet = false;
        docClient client = getDocClient();
        if (client != null) {
            log.info("文档服务连接成功");
            if (client.cleanDocument(ajCode, jnxxNo)) {
                bRet = true;
                log.info("删除旧文件成功，ajCode：" + ajCode + ",jnxxNo:" + jnxxNo);
            } else {
                log.info("---删除失败时，等待500ms，重新删除---");
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (client.cleanDocument(ajCode, jnxxNo)) {
                    bRet = true;
                    log.info("删除旧文件成功2，ajCode：" + ajCode + ",jnxxNo:" + jnxxNo);
                } else {
                    log.info("删除旧文件失败了2：ajCode:" + ajCode + ",jnxxNo" + jnxxNo + ",文档服务报错：" + client.getMessage());
                }
            }
            client.closeDocument();
            client.disConnectServer();
        } else {
            log.info("文档服务连接失败了。。。。");
        }
        return bRet;
    }

    public static boolean ajcleanDocumentswithdbTran(String ajCode, String jnxxNo, DBExecuteTranMgr dbTran) {
        boolean bRet = false;
        checkData(ajCode, dbTran);
        docClient client = getDocClient();
        if (client != null) {
            log.info("文档服务连接成功");
            if (client.cleanDocument(ajCode, jnxxNo)) {
                bRet = true;
                log.info("删除旧文件成功，ajCode：" + ajCode + ",jnxxNo:" + jnxxNo);
            } else {
                log.info("---删除失败时，等待500ms，重新删除---");
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (client.cleanDocument(ajCode, jnxxNo)) {
                    bRet = true;
                    log.info("删除旧文件成功2，ajCode：" + ajCode + ",jnxxNo:" + jnxxNo);
                } else {
                    log.info("删除旧文件失败了2：ajCode:" + ajCode + ",jnxxNo" + jnxxNo + ",文档服务报错：" + client.getMessage());
                }
            }
            client.closeDocument();
            client.disConnectServer();
        } else {
            log.info("文档服务连接失败了。。。。");
        }
        if (bRet) {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '200' where aj_code = '" + ajCode + "'");
        } else {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '0' where aj_code = '" + ajCode + "'");
        }
        return bRet;
    }

    public static boolean appendAjxxAndCleanFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String fileDesc, String localPath) {
        boolean bRet = false;
        checkData(ajCode, dbTran);
        docClient client = getDocClient();
        if (client != null) {
            log.info("文档服务连接成功");
            String existData = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
            if (BasicStringUtil.isNotNullString(existData)) {
                if (client.cleanDocument(ajCode, jnxxNo)) {
                    log.info("---删除旧文件成功---");
                } else {
                    log.info("---删除失败时，等待500ms，重新删除---");
                    try {
                        Thread.sleep(500L);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    if (client.cleanDocument(ajCode, jnxxNo)) {
                        bRet = true;
                        log.info("删除旧文件成功2，ajCode：" + ajCode + ",jnxxNo:" + jnxxNo);
                    } else {
                        log.info("删除旧文件失败了2：ajCode:" + ajCode + ",jnxxNo" + jnxxNo + ",文档服务报错：" + client.getMessage());
                    }
                }
            } else {
                System.out.println("案卷" + ajCode + "下不存在目录:" + jnxxNo + "进行创建");
                String jnxxTitle = dbTran.getFirstSQLFieldValue("select name from loan_main_ajxxname where id = " + jnxxNo);
                createJnxx(ajCode, jnxxNo, jnxxTitle, dbTran);
            }
            client.setLocalDirectory(localPath);
            log.info("准备打开案卷：" + ajCode + ",目录：" + jnxxNo);
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                client.setFileDescUTF(fileDesc);
                System.out.println("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
                if (client.appendFile(fileName)) {
                    System.out.println(fileName + "上传成功");
                    bRet = true;
                } else {
                    log.info("---上传失败时，等待500ms，重新上传---");
                    try {
                        Thread.sleep(500L);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    if (client.appendFile(fileName)) {
                        System.out.println(fileName + "上传成功");
                        bRet = true;
                    } else {
                        log.info("--文件上传失败了2，ajCode:" + ajCode + ",fileName:" + fileName + ",文档服务报错：" + client
                                .getMessage());
                    }
                }
            } else {
                log.info("打开案卷失败!" + client.getMessage());
            }
            client.closeDocument();
            client.disConnectServer();
        } else {
            log.info("文档服务连接失败了。。。。");
        }
        if (bRet) {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '200' where aj_code = '" + ajCode + "'");
        } else {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '0' where aj_code = '" + ajCode + "'");
        }
        return bRet;
    }

    private static void checkData(String ajCode, DBExecuteTranMgr dbTran) {
        String fileFlag = dbTran.getFirstSQLFieldValue("select file_flag from bs_file_ckeck where aj_code = '" + ajCode + "'");
        if (BasicStringUtil.isNullString(fileFlag)) {
            dbTran.ExecuteUpdateOnlyoneSQL("insert into bs_file_ckeck (aj_code,file_flag) values ('" + ajCode + "','100')");
        } else if ("100".equals(fileFlag)) {
            for (int i = 1; i < 9; i++) {
                log.info("---当前业务正在操作中，第" + i + "次等待200ms---");
                try {
                    Thread.sleep(200L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (!"100".equals(dbTran.getFirstSQLFieldValue("select file_flag from bs_file_ckeck where aj_code = '" + ajCode + "'"))) {
                    log.info("---等待完毕，开始处理---");
                    dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '100' where aj_code = '" + ajCode + "'");
                    break;
                }
                if (i == 8)
                    log.info("---该档案处理已超时---");
            }
        } else {
            dbTran.ExecuteUpdateSQL("update bs_file_ckeck set file_flag = '100' where aj_code = '" + ajCode + "'");
        }
    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return client.connectServer(ip, port, "libo", "8080") ? client : null;
    }

    public static String createAjxx(String ywlsh, String ywlxdm, String ajtm, DBExecuteTranMgr dbTran, Map<String, String> retMap, String ywrq, String ywcsjgdm, String ywbljgdm, String czgyzh) {
        String ajType = getAjtypebyBusinessCode(ywlxdm, dbTran);
        String ajCode = dbTran.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01 = '" + ywlsh + "' and aj_type = '" + ajType + "'");
        if (BasicStringUtil.isNullString(ajCode)) {
            Map<Object, Object> ajxxMap = new HashMap<>();
            ajxxMap.put("FIELD01", ywlsh);
            ajxxMap.put("BUSINESS_CODE", ywlxdm);
            ajxxMap.put("AJ_NAME", ajtm);
            ajxxMap.put("AJ_BRANCH", ywcsjgdm);
            ajxxMap.put("AJ_SCANMAN", czgyzh);
            ajxxMap.put("AJ_SCANBRANCH", ywbljgdm);
            ajxxMap.put("AJ_DATE", ywrq);
            docAjxxJnxxCreateUtil docAjxxJnxx = new docAjxxJnxxCreateUtil(null);
            if (docAjxxJnxx.createDocument(ywlxdm, ajxxMap, null)) {
                ajCode = docAjxxJnxx.getAjCode();
                log.info("档案创建成功了,ajCode:" + ajCode);
            } else {
                log.info("创建档案失败了，失败信息为：" + docAjxxJnxx.getMessage());
                retMap.put("message", "创建档案失败了！ ajxxMap:" + ajxxMap + ";失败信息为：" + docAjxxJnxx.getMessage());
            }
        }
        return ajCode;
    }

    public static boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        if (!dbTran.isExistsData("select aj_code from loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + "")) {
            Map ajxxMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_year,aj_branch,aj_type from loan_main_ajxx where aj_code ='" + ajCode + "'");
            Map<Object, Object> jnxxMap = new HashMap<>();
            jnxxMap.put("JNXX_DATE", ajxxMap.get("AJ_DATE"));
            jnxxMap.put("JNXX_TITLE", jnxxTitle);
            jnxxMap.put("JNXX_NO", jnxxNo);
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT (NVL(MAX(ITEM_ORDER),0)+1) FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "'");
            jnxxMap.put("ITEM_ORDER", itemOrder);
            String insertSql = "insert into loan_main_jnxx (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}','{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
            insertSql = BasicParamString.getParseString(insertSql, ajxxMap, jnxxMap);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                retFlag = true;
                log.info("---添加目录成功---");
            } else {
                log.info("10080-创建存放文件目录失败了，insertSql :" + insertSql);
            }
        } else {
            log.info("10081-案卷：" + ajCode + "目录jnxx_no" + jnxxNo + "已存在，无需创建");
            retFlag = true;
        }
        return retFlag;
    }

    public static boolean instSignData(String filetype, Map xmlDataMap, DBExecuteTranMgr dbTran) {
        boolean flag = false;
        if (dbTran.isExistsData("SELECT FIELD01 FROM " + filetype + " WHERE FIELD01='" + (String)xmlDataMap
                .get("FIELD01") + "'")) {
            String uuidstr = UUID.randomUUID().toString();
            dbTran.ExecuteUpdateSQL("update " + filetype + " set field01= (field01 || '" + uuidstr + "' || '_bak') where  FIELD01='" + (String)xmlDataMap
                    .get("FIELD01") + "'");
        }
        String instsql = dbTran.getFirstSQLFieldValue("select ins_sql from BS_TYPE_CODE_INFO where type_code ='" + filetype + "'  ");
        if (BasicStringUtil.isNotNullString(instsql)) {
            instsql = BasicParamString.getParseString(instsql, xmlDataMap);
            if (dbTran.ExecuteUpdateOnlyoneSQL(instsql)) {
                flag = true;
                log.info("签字明细信息成功插入一条数据！");
            } else {
                log.error("签字明细信息成功插入一条数据失败了，sql:" + instsql);
                return false;
            }
        } else {
            flag = true;
            log.info("该类型没有明细需要处理：fileType:" + filetype);
        }
        return flag;
    }

    public static Map getMapFromJson(String jsonData) {
        JSONObject jSONObject = null;
        if (BasicStringUtil.isNotNullString(jsonData))
            jSONObject = JSONObject.fromObject(jsonData);
        return jSONObject;
    }

    public static Map getNotNullMap(Map<String, String> xmldataMap, String typeCode, DBExecuteTranMgr dbTran) {
        List<Map> columnNameList = dbTran.ExecuteSelectAllSQL2List("select column_name from user_col_comments where table_name = '" + typeCode + "'");
        Map columnNameMap = null;
        for (int i = 0; i < columnNameList.size(); i++) {
            columnNameMap = columnNameList.get(i);
            String column = (String)columnNameMap.get("COLUMN_NAME");
            column = column.toLowerCase();
            if (xmldataMap.get(column) == null)
                xmldataMap.put(column, "");
        }
        return xmldataMap;
    }

    public static boolean pdfPageToImage(String pdfFilePathName, String pngFilePath, String paramString, double paramDouble, int paramInt) {
        boolean bool = false;
        String str = null;
        ImageDPIUtil localImageDPIUtil = new ImageDPIUtil();
        String fileName = null;
        double _$2 = 0.0D;
        double _$1 = 0.0D;
        if (BasicFileUtil.isExistFolder(pngFilePath)) {
            paramString = "jpg";
            try {
                RandomAccessFile localRandomAccessFile = new RandomAccessFile(new File(pdfFilePathName), "r");
                FileChannel localFileChannel = localRandomAccessFile.getChannel();
                MappedByteBuffer localMappedByteBuffer = localFileChannel.map(FileChannel.MapMode.READ_ONLY, 0L, localFileChannel.size());
                PDFFile localPDFFile = new PDFFile(localMappedByteBuffer);
                int i = localPDFFile.getNumPages();
                PDFPage localPDFPage = null;
                if (paramInt > 0 && paramInt <= i) {
                    localPDFPage = localPDFFile.getPage(paramInt);
                    int j = (int)(localPDFPage.getPageBox().getWidth() * paramDouble);
                    int k = (int)(localPDFPage.getPageBox().getHeight() * paramDouble);
                    BufferedImage localBufferedImage = new BufferedImage(j, k, 1);
                    Graphics2D localGraphics2D = localBufferedImage.createGraphics();
                    localGraphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    PDFRenderer localPDFRenderer = new PDFRenderer(localPDFPage, localGraphics2D, new Rectangle(0, 0, j, k), null, Color.WHITE);
                    try {
                        localPDFPage.waitForFinish();
                    } catch (Exception localException2) {
                        localException2.printStackTrace();
                    }
                    localPDFRenderer.run();
                    localGraphics2D.dispose();
                    String outfilePathName = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(pngFilePath), BasicNumberUtil.fillString(paramInt, 3, "0") + "." + paramString);
                    ImageIO.write(localBufferedImage, paramString, new File(outfilePathName));
                    bool = true;
                    fileName = BasicNumberUtil.fillString(paramInt, 3, "0") + "." + paramString;
                    _$2 = BasicNumberUtil.getScaled((localPDFPage.getWidth() / 28.346457F), 2);
                    _$1 = BasicNumberUtil.getScaled((localPDFPage.getHeight() / 28.346457F), 2);
                    str = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(pngFilePath), fileName);
                    localImageDPIUtil.imageChangeDpi(str, 300);
                } else {
                    log.info("本页码并不存在!");
                }
            } catch (Exception localException1) {
                localException1.printStackTrace();
            }
        } else {
            log.info("图像存取目录不存在!");
        }
        return bool;
    }
}
