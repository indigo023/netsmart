package com.webservice.util;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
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
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.activation.DataHandler;
import javax.imageio.ImageIO;
import net.sf.json.JSONObject;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

public class BusinessUtil {
    public static final int totalFileSize = 10485760;

    public static boolean checkFileSize(DataHandler dataHandler) {
        boolean bRet = false;
        if (dataHandler != null)
            try {
                int available = dataHandler.getInputStream().available();
                if (available <= 10485760)
                    bRet = true;
            } catch (IOException e) {
                e.printStackTrace();
            }
        return bRet;
    }

    public static boolean getAjTypeByBusiness(Map<String, String> reqMap) {
        boolean bRet = false;
        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}')";
        String ajType = DBExecuteMgr.getFirstSQLFieldValue(BasicParamString.getParseString(getAjTypeSql, reqMap));
        if (BasicStringUtil.isNotNullString(ajType)) {
            reqMap.put("AJ_TYPE", ajType);
            bRet = true;
        }
        return bRet;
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
        if (BasicStringUtil.isNotNullString(vName))
            viewMap = cnfdb.getSelectSQLFieldMap("SELECT * FROM " + vName + " WHERE FIELD01='" + field01 + "'");
        if (viewMap != null) {
            String fieldNum = "";
            for (int i = 2; i <= 30; i++) {
                fieldNum = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
                if (BasicStringUtil.isNotNullString((String)viewMap.get(fieldNum)))
                    dbField.addInsertField(new DbField(fieldNum, (String)viewMap.get(fieldNum)));
            }
        }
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
        if (BasicStringUtil.isNotNullString(vName))
            vNameMap = cnfdb.getSelectSQLFieldMap("SELECT * FROM " + vName + " WHERE FIELD01='" + field01 + "'");
        System.out.println("addCwFieldsSql.vNameMap:" + vNameMap);
        System.out.println("addCwFieldsSql.HZLX:" + (String)vNameMap.get("HZLX"));
        if (vNameMap != null) {
            String fieldNum = "";
            for (int i = 2; i <= 30; i++) {
                fieldNum = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
                if (BasicStringUtil.isNotNullString((String)vNameMap.get(fieldNum)))
                    dbField.addInsertField(new DbField(fieldNum, (String)vNameMap.get(fieldNum)));
            }
            String docCode = BasicParamString.getParseString("{:OPER_BRANCH}{:FIELD04}-{:FIELD05}公{:FIELD12}", fieldMap, vNameMap);
            dbField.addInsertField(new DbField("DOC_DOCCODE", docCode));
        }
    }

    public static boolean addJnxxRecord(DBExecuteTranInterface dbTran, String ajcode, String flzlno, String flzlmc) {
        Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajcode + "'");
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX", "AJ_CODE,JNXX_NO");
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

    public static Map handleFlzlXMLMap(DBExecuteTranInterface dbTran, String destZipDir, String ajType) {
        HashMap<Object, Object> zipDataMap = new HashMap<Object, Object>();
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
                List<Element> flzlList = document.selectNodes("/flzlGD/flzl");
                List<Element> fileList = null;
                zipDataMap.put("flzlSize", Integer.valueOf(flzlList.size()));
                for (int i = 0; i < flzlList.size(); i++) {
                    flzlElement = flzlList.get(i);
                    flzlno = flzlElement.elementTextTrim("flzlno");
                    fileList = flzlElement.selectNodes("file");
                    zipDataMap.put("flzl-" + i, flzlno);
                    flzlmc = flzlElement.elementTextTrim("flzlmc");
                    zipDataMap.put("flzlmc-" + i, flzlmc);
                    zipDataMap.put(String.valueOf(flzlno) + ".fileSize", Integer.valueOf(fileList.size()));
                    for (int j = 0; j < fileList.size(); j++) {
                        fileElement = fileList.get(j);
                        filemc = fileElement.elementTextTrim("filemc");
                        zipDataMap.put(String.valueOf(flzlno) + ".fileno" + j, fileElement.elementTextTrim("fileno"));
                        zipDataMap.put(String.valueOf(flzlno) + ".filemc" + j, filemc);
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
            String flzlmc = (String)flzlGDMap.get("flzlmc-" + i);
            System.out.println("insert目录:" + destZipPath + "/" + jnxx_no);
            client.setLocalDirectory(String.valueOf(destZipPath) + BasicFileUtil.getFileSeparatorChar() + jnxx_no);
            if (client.openDocument(ajCode, jnxx_no, 1)) {
                if (addFile(flzlGDMap, ajCode, jnxx_no, destZipPath, client)) {
                    bRet = true;
                } else {
                    bRet = false;
                    break;
                }
            } else {
                bRet = false;
                break;
            }
        }
        client.closeDocument();
        client.disConnectServer();
        return bRet;
    }

    public static boolean addFile(Map flzlGdMap, String ajCode, String jnxxNo, String destZipPath, docClient clientUtil) {
        boolean bRet = false;
        String filemc = null;
        for (int j = 0; j < ((Integer)flzlGdMap.get(String.valueOf(jnxxNo) + ".fileSize")).intValue(); j++) {
            filemc = (String)flzlGdMap.get(String.valueOf(jnxxNo) + ".filemc" + j);
            System.out.println("filemc--" + filemc);
            String path = String.valueOf(destZipPath) + BasicFileUtil.getFileSeparatorChar() + jnxxNo + BasicFileUtil.getFileSeparatorChar() + filemc;
            if (BasicFileUtil.isExistFile(path)) {
                clientUtil.setFileDescUTF(filemc);
                if (clientUtil.appendFile(filemc)) {
                    bRet = true;
                } else {
                    bRet = false;
                    System.out.println("client---append失败:" + path);
                    System.out.println("client---append失败:" +
                            clientUtil.getMessage());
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
            String flzlmc = (String)flzlGDMap.get("flzlmc-" + i);
            System.out.println("insert目录:" + destZipPath + "/" + jnxx_no);
            client.setLocalDirectory(String.valueOf(destZipPath) + BasicFileUtil.getFileSeparatorChar() + jnxx_no);
            if (client.openDocument(ajCode, jnxx_no, 1)) {
                if (singleAddFile(flzlGDMap, ajCode, jnxx_no, destZipPath, client)) {
                    bRet = true;
                } else {
                    bRet = false;
                    break;
                }
            } else {
                bRet = false;
                break;
            }
        }
        client.closeDocument();
        client.disConnectServer();
        return bRet;
    }

    public static boolean singleAddFile(Map flzlGdMap, String ajCode, String jnxxNo, String destZipPath, docClient clientUtil) {
        boolean bRet = false;
        String filemc = null;
        String selSql = "SELECT PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO} AND FILE_DESC='{:FILE_DESC}'  ";
        Map<Object, Object> pageMap = new TreeMap<Object, Object>();
        pageMap.put("AJ_CODE", ajCode);
        pageMap.put("JNXX_NO", jnxxNo);
        String pageNo = null;
        for (int j = 0; j < ((Integer)flzlGdMap.get(String.valueOf(jnxxNo) + ".fileSize")).intValue(); j++) {
            filemc = (String)flzlGdMap.get(String.valueOf(jnxxNo) + ".filemc" + j);
            System.out.println("filemc--" + filemc);
            pageMap.put("FILE_DESC", filemc);
            String path = String.valueOf(destZipPath) + BasicFileUtil.getFileSeparatorChar() + jnxxNo + BasicFileUtil.getFileSeparatorChar() + filemc;
            if (BasicFileUtil.isExistFile(path)) {
                pageNo = DBExecuteMgr.getFirstSQLFieldValue(BasicParamString.getParseString(selSql, pageMap));
                clientUtil.setFileDescUTF(filemc);
                if (BasicStringUtil.isNotNullString(pageNo)) {
                    if (clientUtil.replaceFile(Integer.parseInt(pageNo), filemc)) {
                        bRet = true;
                    } else {
                        bRet = false;
                        System.out.println("client---append失败:" + path);
                        System.out.println("client---append失败:" +
                                clientUtil.getMessage());
                        break;
                    }
                } else if (clientUtil.appendFile(filemc)) {
                    bRet = true;
                } else {
                    bRet = false;
                    System.out.println("client---append失败:" + path);
                    System.out.println("client---append失败:" +
                            clientUtil.getMessage());
                    break;
                }
            } else {
                bRet = false;
                break;
            }
        }
        return bRet;
    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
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

    public static String setReturnJson(Map datamap) {
        JSONObject jo = new JSONObject();
        jo.putAll(datamap);
        return jo.toString();
    }

    public static String uploadFile(DataHandler dataHandler) {
        OutputStream out = null;
        InputStream in = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStamp = sdf.format(new Date()).trim();
        timeStamp = String.valueOf(timeStamp) + BasicStringUtil.getRandomString(4);
        String srcFolder = BasicFileUtil.getMakeFilePath(getRootPath(), "temp");
        System.out.println("系统配置的路径:" + srcFolder);
        String destZipFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(srcFolder), String.valueOf(timeStamp) + ".zip");
        System.out.println("压缩文件临时路径:" + destZipFilePath);
        try {
            File fileSave = new File(destZipFilePath);
            in = dataHandler.getInputStream();
            out = new FileOutputStream(fileSave);
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
                out.flush();
            }
        } catch (IOException e) {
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

    public static String uploadFile(byte[] fileSource) {
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStamp = sdf.format(new Date()).trim();
        timeStamp = String.valueOf(timeStamp) + BasicStringUtil.getRandomString(4);
        String srcFolder = BasicFileUtil.getMakeFilePath(getRootPath(), "temp");
        System.out.println("系统配置的路径:" + srcFolder);
        String destZipFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(srcFolder), String.valueOf(timeStamp) + ".zip");
        System.out.println("压缩文件临时路径:" + destZipFilePath);
        try {
            File fileSave = new File(destZipFilePath);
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

    public static Map<String, Map<String, String>> xxxgetDataFromXml(DBExecuteTranInterface dbTran, String xmlPath) {
        Map<String, Map<String, String>> map = new HashMap<String, Map<String, String>>();
        try {
            SAXReader reader = new SAXReader();
            Document document = reader.read(new File(BasicFileUtil.getMakeFilePath(xmlPath, "FLZLGD.xml")));
            if (document != null) {
                Element flzlElement = null;
                Element fileElement = null;
                String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();
                String ajcode = dbTran.getFirstSQLFieldValue("select AJ_CODE from loan_main_ajxx where field01='" + field01 + "'");
                List<Element> flzlList = document.selectNodes("/flzlGD/flzl");
                List<Element> fileList = null;
                int num = 0;
                for (int i = 0; i < flzlList.size(); i++) {
                    flzlElement = flzlList.get(i);
                    Map<String, Map<String, String>> map2 = new HashMap<String, Map<String, String>>();
                    Map<String, String> dataMap = new HashMap<String, String>();
                    dataMap.put("sfzh", flzlElement.elementTextTrim("sfzh"));
                    dataMap.put("xingming", flzlElement.elementTextTrim("xingming"));
                    dataMap.put("sfbm", flzlElement.elementTextTrim("sfbm"));
                    dataMap.put("filecount", flzlElement.elementTextTrim("filecount"));
                    dataMap.put("ajcode", ajcode);
                    fileList = flzlElement.selectNodes("file");
                    for (int j = 0; j < fileList.size(); j++) {
                        Map<String, String> dataMap2 = new HashMap<String, String>();
                        dataMap2.putAll(dataMap);
                        fileElement = fileList.get(j);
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
            return false;
        }
    }
}
