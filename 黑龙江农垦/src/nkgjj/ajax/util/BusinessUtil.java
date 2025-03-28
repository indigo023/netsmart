package nkgjj.ajax.util;

import basic.*;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import com.sun.image.codec.jpeg.JPEGCodec;
import com.sun.image.codec.jpeg.JPEGImageEncoder;
import database.DBExecuteMgr;
import database.DBExecuteTranInterface;
import database.DbField;
import database.DbFieldSqlUtil;
import database.cnfConnection.cnfDBExecuteMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import systemconfig.systemConfigMgr;

import javax.activation.DataHandler;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.*;

public class BusinessUtil
{
    public static final int totalFileSize = 10485760;
    private static Logger logger = Logger.getLogger(BusinessUtil.class.getName());


    public static String post(String url, Map<String, String> reqParam) throws Exception {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        try {
            // 创建httppost.
            HttpPost httppost = new HttpPost(url);
            //setConnectTimeout：设置连接超时时间，单位毫秒。
            // setConnectionRequestTimeout：设置从connect Manager获取Connection 超时时间，单位毫秒。
            // setSocketTimeout：请求获取数据的超时时间，单位毫秒。 如果访问一个接口，多少时间内无法返回数据，就直接放弃此次调用。
            RequestConfig defaultRequestConfig = RequestConfig.custom().setConnectTimeout(5000).setConnectionRequestTimeout(5000).setSocketTimeout(15000).build();
            httppost.setConfig(defaultRequestConfig);
            //装填参数
            List<NameValuePair> nvps = new ArrayList<NameValuePair>();
            if (reqParam != null) {
                for (Map.Entry<String, String> entry : reqParam.entrySet()) {
                    nvps.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
                }
            }
            UrlEncodedFormEntity reqEntity = new UrlEncodedFormEntity(nvps, "utf-8");
            httppost.setEntity(reqEntity);
            // 执行post请求.
            CloseableHttpResponse response = httpclient.execute(httppost);
            try {
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode != 200) {
                    throw new RuntimeException("请求失败");
                } else {
                    // 响应实体
                    HttpEntity entity = response.getEntity();
                    if (entity != null) {
                        // 响应内容
                        return EntityUtils.toString(entity, Charset.forName("UTF-8"));
                    }
                }
            } finally {
                response.close();
            }
        } finally {
            // 关闭连接,释放资源
            try {
                httpclient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
    public static boolean certPdf(String newPdfPathA, String signPdfB, String pdfJnxxNo) {
        boolean bRet = false;

        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");

        String selectCertNoSql = "SELECT CERT_SN FROM LOAN_MAIN_AJXXNAME WHERE ID=" + pdfJnxxNo;
        String certSN = DBExecuteMgr.getFirstSQLFieldValue(selectCertNoSql);
        if (BasicStringUtil.isNullString(certSN)) {
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        }
        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
            if (BasicStringUtil.isNotNullString(certSN)) {
                String[] split = certSN.split(",");
                for (int i = 0; i < split.length; i++) {
                    byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPathA));

                    logger.info("签章规则编号:" + split[i]);

                    ChannelMessage pdfSign = anySignClientTool.pdfSign(split[i], pdfBty);

                    logger.info("签章状态码：" + pdfSign.getStatusCode());
                    logger.info("签章状态信息：" + pdfSign.getStatusInfo());

                    if ("200".equals(pdfSign.getStatusCode())) {
                        ClientUtil.writeByteArrayToFile(new File(signPdfB), pdfSign.getBody());
                        bRet = true;
                    } else {
                        bRet = false;
                        break;
                    }
                }
            } else {
                logger.info("签章规则编号未配置");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bRet;
    }

    public static String getSysDate()
    {
        String dateNow = null;
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("YYYYMMdd");
        dateNow = dateFormat.format(date);
        return dateNow;
    }

    public static String getSysYear()
    {
        Calendar date = Calendar.getInstance();
        String year = String.valueOf(date.get(1));
        return year;
    }

    public   static  String getRootTempPath()
    {
        /*//这个返回的路径指向的 是ROOT中temp
        String rootPath = BusinessUtil.class.getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        String rootTempPath = BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");
        return rootTempPath;*/


        String classpath = BusinessUtil.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");

    }



    public static String getAjTypeByBusiness(String business_code) // -----基类
    {
        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + business_code + "')";
        String ajType = DBExecuteMgr.getFirstSQLFieldValue(getAjTypeSql);
        if (BasicStringUtil.isNotNullString(ajType))
        {
            return ajType;
        }
        return null;
    }

    public static String getAjCode(String ajType, String field01)
{
    String getAjCodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'AND AJ_TYPE = '" + ajType + "' ";
    String ajCode = DBExecuteMgr.getFirstSQLFieldValue(getAjCodeSql);
    if (BasicStringUtil.isNotNullString(ajCode))
    {
        return ajCode;
    }
    return null;
}
    public static docClient getServiceCon() {
        String ip = systemConfigMgr.getConfigString("svrAddr");
        int port = Integer.parseInt(systemConfigMgr.getConfigString("svrPort"));
        String name = systemConfigMgr.getConfigString("svrUser");
        String passwd = systemConfigMgr.getConfigString("svrPassword");
        docClient client = new docClient();
        if (client.connectServer(ip, port, name, passwd)) {
            return client;
        }
        return null;
    }

    public static boolean getAjTypeByBusiness(Map reqMap)
    {
        boolean bRet = false;

        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}')";

        String ajType = DBExecuteMgr.getFirstSQLFieldValue(BasicParamString.getParseString(getAjTypeSql, reqMap));
        if (BasicStringUtil.isNotNullString(ajType)) {
            reqMap.put("AJ_TYPE", ajType);
            bRet = true;
        }
        return bRet;
    }

    public static void addCwFieldsSql(cnfDBExecuteTranMgr cnfdb, Map fieldMap, DbFieldSqlUtil dbField, String vName, String field01) {
        dbField.addInsertField(new DbField("AJ_CODE", (String)fieldMap.get("AJ_CODE")));
        dbField.addInsertField(new DbField("AJ_NAME", (String)fieldMap.get("AJ_NAME")));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String)fieldMap.get("OPER_BRANCH")));
        dbField.addInsertField(new DbField("AJ_DATE", (String)fieldMap.get("OPER_DATE")));
        dbField.addInsertField(new DbField("AJ_NO", (String)fieldMap.get("AJ_NO")));
        dbField.addInsertField(new DbField("AJ_ONEEVENT", "1"));
        dbField.addInsertField(new DbField("AJ_SAVETIME", "1"));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String)fieldMap.get("BRANCH_CODE")));
        dbField.addInsertField(new DbField("AJ_SCANDATE", (String)fieldMap.get("OPER_DATE")));
        dbField.addInsertField(new DbField("AJ_SCANMAN", (String)fieldMap.get("USER_CODE")));
        dbField.addInsertField(new DbField("AJ_TYPE", (String)fieldMap.get("AJ_TYPE")));
        dbField.addInsertField(new DbField("AJ_YEAR", BasicDateUtil.getCurrentYearString()));

        dbField.addInsertField(new DbField("RECV_BRANCH", (String)fieldMap.get("OPER_BRANCH")));

        dbField.addInsertField(new DbField("BUSINESS_TYPE", (String)fieldMap.get("BUSINESS_TYPE")));
        dbField.addInsertField(new DbField("FLAG", "0", "NUMBER"));

        dbField.addInsertField(new DbField("FIELD01", field01));

        Map vNameMap = null;
        if (BasicStringUtil.isNotNullString(vName)) {
            vNameMap = cnfdb.getSelectSQLFieldMap("SELECT * FROM " + vName + " WHERE FIELD01='" + field01 + "'");
        }
        System.out.println("addCwFieldsSql.vNameMap:" + vNameMap);
        System.out.println("addCwFieldsSql.HZLX:" + (String)vNameMap.get("HZLX"));
        if (vNameMap != null) {
            String fieldNum = "";
            for (int i = 2; i <= 30; i++) {
                fieldNum = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
                if (BasicStringUtil.isNotNullString((String)vNameMap.get(fieldNum))) {
                    dbField.addInsertField(new DbField(fieldNum, (String)vNameMap.get(fieldNum)));
                }
            }
            String docCode = BasicParamString.getParseString("{:OPER_BRANCH}{:FIELD04}-{:FIELD05}公{:FIELD12}", fieldMap, vNameMap);

            dbField.addInsertField(new DbField("DOC_DOCCODE", docCode));
        }
    }

    public static void addFieldsSql(cnfDBExecuteMgr cnfdb, Map fieldMap, DbFieldSqlUtil dbField, String vName, String field01) {
        Map viewMap = null;

        dbField.addInsertField(new DbField("AJ_CODE", (String)fieldMap.get("AJ_CODE")));
        dbField.addInsertField(new DbField("AJ_NAME", (String)fieldMap.get("AJ_NAME")));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String)fieldMap.get("BRANCH_CODE")));
        dbField.addInsertField(new DbField("AJ_DATE", (String)fieldMap.get("OPER_DATE")));
        dbField.addInsertField(new DbField("AJ_NO", (String)fieldMap.get("AJ_NO")));
        dbField.addInsertField(new DbField("AJ_ONEEVENT", "1"));
        dbField.addInsertField(new DbField("AJ_SAVETIME", "1"));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String)fieldMap.get("OPER_BRANCH")));
        dbField.addInsertField(new DbField("AJ_SCANDATE", (String)fieldMap.get("OPER_DATE")));
        dbField.addInsertField(new DbField("AJ_SCANMAN", (String)fieldMap.get("USER_CODE")));
        dbField.addInsertField(new DbField("AJ_TYPE", (String)fieldMap.get("AJ_TYPE")));
        dbField.addInsertField(new DbField("AJ_YEAR", BasicDateUtil.getCurrentYearString()));

        dbField.addInsertField(new DbField("RECV_BRANCH", (String)fieldMap.get("BRANCH_CODE")));
        dbField.addInsertField(new DbField("GET_BRANCH", (String)fieldMap.get("BRANCH_CODE")));
        dbField.addInsertField(new DbField("BUSINESS_TYPE", (String)fieldMap.get("BUSINESS_TYPE")));
        dbField.addInsertField(new DbField("FLAG", "0", "NUMBER"));
        dbField.addInsertField(new DbField("DOC_DOCCODE", (String)fieldMap.get("DOC_DOCCODE")));
        dbField.addInsertField(new DbField("FIELD01", field01));
        if (BasicStringUtil.isNotNullString(vName)) {
            viewMap = cnfdb.getSelectSQLFieldMap("SELECT * FROM " + vName + " WHERE FIELD01='" + field01 + "'");
        }
        if (viewMap != null) {
            String fieldNum = "";
            for (int i = 2; i <= 30; i++) {
                fieldNum = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
                if (BasicStringUtil.isNotNullString((String)viewMap.get(fieldNum)))
                    dbField.addInsertField(new DbField(fieldNum, (String)viewMap.get(fieldNum)));
            }
        }
    }

    public static boolean addFile(Map flzlGdMap, String ajCode, String jnxxNo, String destZipPath, docClient clientUtil)
    {
        boolean bRet = false;

        String filemc = null;
        for (int j = 0; j < ((Integer)flzlGdMap.get(jnxxNo + ".fileSize")).intValue(); j++) {
            filemc = (String)flzlGdMap.get(jnxxNo + ".filemc" + j);
            System.out.println("filemc--" + filemc);

            String path = destZipPath + BasicFileUtil.getFileSeparatorChar() + jnxxNo + BasicFileUtil.getFileSeparatorChar() + filemc;
            if (BasicFileUtil.isExistFile(path)) {
                clientUtil.setFileDesc(filemc);
                if (clientUtil.appendFile(filemc)) {
                    bRet = true;
                } else {
                    bRet = false;
                    System.out.println("client---append失败:" + path);
                    System.out.println("client---append失败:" + clientUtil.getMessage());
                    break;
                }
            } else {
                bRet = false;
                break;
            }
        }
        return bRet;
    }

    public static boolean addJnxxRecord(DBExecuteTranInterface dbTran, String ajcode, String flzlno, String flzlmc) {
        Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajcode + "'");

        DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE,JNXX_NO");
        dbField.addInsertField(new DbField("AJ_CODE", (String)fieldMap.get("AJ_CODE")));
        dbField.addInsertField(new DbField("AJ_YEAR", (String)fieldMap.get("AJ_YEAR")));
        dbField.addInsertField(new DbField("AJ_TYPE", (String)fieldMap.get("AJ_TYPE")));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String)fieldMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_ONEEVENT", (String)fieldMap.get("AJ_ONEEVENT")));
        dbField.addInsertField(new DbField("JNXX_DATE", (String)fieldMap.get("JNXX_DATE")));

        dbField.addInsertField(new DbField("JNXX_NO", flzlno));
        dbField.addInsertField(new DbField("JNXX_TITLE", flzlmc));

        return dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
    }

    public static boolean checkFileSize(DataHandler dataHandler) {
        boolean bRet = false;
        if (dataHandler != null) {
            try {
                int available = dataHandler.getInputStream().available();
                if (available <= 10485760)
                    bRet = true;
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        return bRet;
    }

    public static boolean CompressImage(String srcFile, String destFile, double tDouble) {
        File file = new File(srcFile);
        try {
            Image img = ImageIO.read(file);
            int width = img.getWidth(null);
            int height = img.getHeight(null);

            int w = (int)(width * tDouble);
            int h = (int)(height * tDouble);

            BufferedImage image = new BufferedImage(w, h, 1);
            image.getGraphics().drawImage(img, 0, 0, w, h, null);
            FileOutputStream newimageout = new FileOutputStream(destFile);
            JPEGImageEncoder encoder = JPEGCodec.createJPEGEncoder(newimageout);
            encoder.encode(image);
            newimageout.close();

            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public static docClient getRealDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public static String getRootPath() {
        String classpath = BusinessUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static Map handleFlzlXMLMap(DBExecuteTranInterface dbTran, String destZipDir, String ajType) {
        HashMap zipDataMap = new HashMap();
        try {
            SAXReader reader = new SAXReader();
            Document document = reader.read(new File(BasicFileUtil.getMakeFilePath(destZipDir, "FLZLGD.xml")));
            if (document != null) {
                String flzlno = null;
                String flzlmc = null;
                String filemc = null;
                Element flzlElement = null;
                Element fileElement = null;
                String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();
                String ajcode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + field01 + "'");

                zipDataMap.put("field01", field01);
                zipDataMap.put("ajcode", ajcode);

                List flzlList = document.selectNodes("/flzlGD/flzl");
                List fileList = null;
                zipDataMap.put("flzlSize", Integer.valueOf(flzlList.size()));
                for (int i = 0; i < flzlList.size(); i++) {
                    flzlElement = (Element)flzlList.get(i);
                    flzlno = flzlElement.elementTextTrim("flzlno");
                    fileList = flzlElement.selectNodes("file");
                    zipDataMap.put("flzl-" + i, flzlno);
                    flzlmc = flzlElement.elementTextTrim("flzlmc");
                    zipDataMap.put("flzlmc-" + i, flzlmc);
                    zipDataMap.put(flzlno + ".fileSize", Integer.valueOf(fileList.size()));
                    for (int j = 0; j < fileList.size(); j++) {
                        fileElement = (Element)fileList.get(j);
                        filemc = fileElement.elementTextTrim("filemc");
                        zipDataMap.put(flzlno + ".fileno" + j, fileElement.elementTextTrim("fileno"));
                        zipDataMap.put(flzlno + ".filemc" + j, filemc);
                    }
                }
            }
        } catch (DocumentException e) {
            e.printStackTrace();
            zipDataMap = null;
        }
        return zipDataMap;
    }

    public static boolean insertFile(String destZipPath, Map flzlGDMap) {
        boolean bRet = false;

        docClient client = getDocClient();
        if (client == null) {
            System.out.println("文档服务器连接失败");
            return false;
        }
        String ajCode = (String)flzlGDMap.get("ajcode");
        for (int i = 0; i < ((Integer)flzlGDMap.get("flzlSize")).intValue(); i++) {
            String jnxx_no = (String)flzlGDMap.get("flzl-" + i);
            flzlGDMap.get("flzlmc-" + i);
            System.out.println("insert目录:" + destZipPath + "/" + jnxx_no);

            client.setLocalDirectory(destZipPath + BasicFileUtil.getFileSeparatorChar() + jnxx_no);
            if (client.openDocument(ajCode, jnxx_no, 1)) {
                if (addFile(flzlGDMap, ajCode, jnxx_no, destZipPath, client)) {
                    bRet = true;
                    client.closeDocument();
                } else {
                    bRet = false;
                    client.closeDocument();
                    break;
                }
            } else {
                bRet = false;
                client.closeDocument();
                break;
            }
        }
        client.disConnectServer();

        return bRet;
    }

    public static String setReturnJson(Map datamap) {
        JSONObject jo = new JSONObject();
        jo.putAll(datamap);
        return jo.toString();
    }

    public static boolean singleAddFile(Map flzlGdMap, String ajCode, String jnxxNo, String destZipPath, docClient clientUtil) {
        boolean bRet = false;

        String filemc = null;

        String selSql = "SELECT PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO} AND FILE_DESC='{:FILE_DESC}'  ";

        Map pageMap = new TreeMap();

        pageMap.put("AJ_CODE", ajCode);
        pageMap.put("JNXX_NO", jnxxNo);

        String pageNo = null;
        for (int j = 0; j < ((Integer)flzlGdMap.get(jnxxNo + ".fileSize")).intValue(); j++) {
            filemc = (String)flzlGdMap.get(jnxxNo + ".filemc" + j);
            System.out.println("filemc--" + filemc);

            pageMap.put("FILE_DESC", filemc);

            String path = destZipPath + BasicFileUtil.getFileSeparatorChar() + jnxxNo + BasicFileUtil.getFileSeparatorChar() + filemc;
            if (BasicFileUtil.isExistFile(path)) {
                pageNo = DBExecuteMgr.getFirstSQLFieldValue(BasicParamString.getParseString(selSql, pageMap));

                clientUtil.setFileDesc(filemc);
                if (BasicStringUtil.isNotNullString(pageNo)) {
                    if (clientUtil.replaceFile(Integer.parseInt(pageNo), filemc)) {
                        bRet = true;
                    } else {
                        bRet = false;
                        System.out.println("client---append失败:" + path);
                        System.out.println("client---append失败:" + clientUtil.getMessage());
                        break;
                    }
                } else if (clientUtil.appendFile(filemc)) {
                    bRet = true;
                } else {
                    bRet = false;
                    System.out.println("client---append失败:" + path);
                    System.out.println("client---append失败:" + clientUtil.getMessage());
                    break;
                }
            } else {
                bRet = false;
                break;
            }
        }
        return bRet;
    }

    public static boolean singleInsertFile(String destZipPath, Map flzlGDMap) {
        boolean bRet = false;

        docClient client = getDocClient();
        if (client == null) {
            System.out.println("文档服务器连接失败");
            return false;
        }
        String ajCode = (String)flzlGDMap.get("ajcode");
        for (int i = 0; i < ((Integer)flzlGDMap.get("flzlSize")).intValue(); i++) {
            String jnxx_no = (String)flzlGDMap.get("flzl-" + i);
            flzlGDMap.get("flzlmc-" + i);
            System.out.println("insert目录:" + destZipPath + "/" + jnxx_no);

            client.setLocalDirectory(destZipPath + BasicFileUtil.getFileSeparatorChar() + jnxx_no);
            if (client.openDocument(ajCode, jnxx_no, 1)) {
                if (singleAddFile(flzlGDMap, ajCode, jnxx_no, destZipPath, client)) {
                    bRet = true;
                    client.closeDocument();
                } else {
                    bRet = false;
                    client.closeDocument();
                    break;
                }
            } else {
                bRet = false;
                client.closeDocument();
                break;
            }
        }
        client.disConnectServer();

        return bRet;
    }

    public static String uploadFile(byte[] fileSource) {
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStamp = sdf.format(new Date()).trim();

        timeStamp = timeStamp + BasicStringUtil.getRandomTimeString(4);

        String srcFolder = BasicFileUtil.getMakeFilePath(getRootPath(), "temp");

        System.out.println("系统配置的路径:" + srcFolder);

        String destZipFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(srcFolder), timeStamp + ".zip");
        System.out.println("压缩文件临时路径:" + destZipFilePath);
        try {
            new File(destZipFilePath);
            fos = new FileOutputStream(destZipFilePath);
            bos = new BufferedOutputStream(fos);
            bos.write(fileSource);
            bos.flush();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("路径错误!!");
            return null;
        } finally {
            try {
                if (bos != null) {
                    bos.close();
                    bos = null;
                }
                if (fos != null) {
                    fos.close();
                    fos = null;
                }
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("文件流关闭异常,上传文件失败!");
                return null;
            }
        }
        return destZipFilePath;
    }

    public static String uploadFile(DataHandler dataHandler) {
        OutputStream out = null;
        InputStream in = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStamp = sdf.format(new Date()).trim();

        timeStamp = timeStamp + BasicStringUtil.getRandomTimeString(4);

        String srcFolder = BasicFileUtil.getMakeFilePath(getRootPath(), "temp");
        System.out.println("系统配置的路径:" + srcFolder);

        String destZipFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(srcFolder), timeStamp + ".zip");
        System.out.println("压缩文件临时路径:" + destZipFilePath);
        try {
            File fileSave = new File(destZipFilePath);
            in = dataHandler.getInputStream();
            out = new FileOutputStream(fileSave);

            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1)
            {
                out.write(buf, 0, len);
                out.flush();
            }
        }
        catch (IOException e)
        {
            byte[] buf;
            e.printStackTrace();
            System.out.println("dataHandler 路径错误!!");
            return null;
        } finally {
            try {
                if (in != null) {
                    in.close();
                    in = null;
                }
                if (out != null) {
                    out.close();
                    out = null;
                }
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("文件流关闭异常,上传文件失败!");
                return null;
            }
        }
        return destZipFilePath;
    }

    public static Map<String, Map<String, String>> xxxgetDataFromXml(DBExecuteTranInterface dbTran, String xmlPath) {
        Map map = new HashMap();
        try {
            SAXReader reader = new SAXReader();
            Document document = reader.read(new File(BasicFileUtil.getMakeFilePath(xmlPath, "FLZLGD.xml")));
            if (document != null) {
                Element flzlElement = null;
                Element fileElement = null;
                String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();
                String ajcode = dbTran.getFirstSQLFieldValue("select AJ_CODE from loan_main_ajxx where field01='" + field01 + "'");

                List flzlList = document.selectNodes("/flzlGD/flzl");
                List fileList = null;

                int num = 0;
                for (int i = 0; i < flzlList.size(); i++) {
                    flzlElement = (Element)flzlList.get(i);

                    Map map2 = new HashMap();
                    Map dataMap = new HashMap();

                    dataMap.put("sfzh", flzlElement.elementTextTrim("sfzh"));
                    dataMap.put("xingming", flzlElement.elementTextTrim("xingming"));
                    dataMap.put("sfbm", flzlElement.elementTextTrim("sfbm"));
                    dataMap.put("filecount", flzlElement.elementTextTrim("filecount"));
                    dataMap.put("ajcode", ajcode);
                    fileList = flzlElement.selectNodes("file");
                    for (int j = 0; j < fileList.size(); j++) {
                        Map dataMap2 = new HashMap();
                        dataMap2.putAll(dataMap);

                        fileElement = (Element)fileList.get(j);
                        dataMap2.put("fileno", fileElement.elementTextTrim("fileno"));
                        dataMap2.put("fileflag", fileElement.elementTextTrim("fileflag"));
                        dataMap2.put("filemc", fileElement.elementTextTrim("filemc"));

                        map2.put(String.valueOf(num), dataMap2);
                        num++;
                    }
                    map.putAll(map2);
                }
            }
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        return map;
    }
}