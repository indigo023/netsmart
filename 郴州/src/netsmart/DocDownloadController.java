package netsmart;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import sun.misc.BASE64Encoder;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Controller
@RequestMapping(value = "/netsmart/docDownloadController")
public class DocDownloadController {
    Logger logger = Logger.getLogger(getClass());
    String message = "";

    public static void main(String[] args) {

        Map<String, String> map = new HashMap<>();

        map.put("a", "a");
        map.put("b", "b");
        map.put("c", "c");
        map.put("d", "d");
        map.put("e", "e");


        map = map.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toUpperCase(),
                        Map.Entry::getValue
                ));
        System.out.println(map);


        Map<String, String> upperCaseMap = new HashMap<>();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey().toUpperCase();
            String value = entry.getValue();
            upperCaseMap.put(key, value);
        }
        System.out.println(upperCaseMap);

    }

    @ResponseBody
    @RequestMapping(value = "/docDownload", produces = "text/plain;charset=UTF-8")
    public String docDownload(HttpServletRequest request, HttpServletResponse response) {
        // 跨域请求需要添加
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setCharacterEncoding("UTF-8");
        // 获取访问请求链接
        String queryString = request.getQueryString();
        logger.info("queryString:" + queryString);
        // 根据 & 将链接转为 Map
        Map<String, String> parseMapString = BasicStringUtil.getParseMapString(queryString, "&");


        parseMapString = parseMapString.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toUpperCase(),
                        Map.Entry::getValue
                ));


        // 根据参数名获取链接参数值
        String field01 = (String) parseMapString.get("YWLSH");
        String businessCode = (String) parseMapString.get("YWLXDM");
        String source = (String) parseMapString.get("SOURCE");

//        Map resultMap = getData(request, field01, businessCode, source);
        return getData(request, field01, businessCode, source);
    }


    @ResponseBody
    @RequestMapping(value = "/picDownload", produces = "text/plain;charset=UTF-8")
    public String picDownload(HttpServletRequest request, HttpServletResponse response) {
        // 跨域请求需要添加
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setCharacterEncoding("UTF-8");
        // 获取访问请求链接
        String queryString = request.getQueryString();
        logger.info("queryString:" + queryString);
        // 根据 & 将链接转为 Map
        Map<String, String> parseMapString = BasicStringUtil.getParseMapString(queryString, "&");


        parseMapString = parseMapString.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toUpperCase(),
                        Map.Entry::getValue
                ));

        // 根据参数名获取链接参数值
        String field01 = (String) parseMapString.get("YWLSH");
        String businessCode = (String) parseMapString.get("YWLXDM");
        String jnxxNo = (String) parseMapString.get("MLBH");

//        Map resultMap = getData(request, field01, businessCode, source);
        return getPicData(request, field01, businessCode, jnxxNo);
    }

    private void compressPic(String rootTempPath) {
        String newFileName = BasicFileUtil.getSingleFileName("." + BasicFileUtil.getFileType(rootTempPath));

        String newFile = "";
        try {
            byte[] bytes = FileUtils.readFileToByteArray(new File(rootTempPath));
            newFile = BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(rootTempPath), newFileName);
            bytes = compressPicForScale(bytes, 1024L, newFile);
            FileUtils.writeByteArrayToFile(new File(newFile), bytes);
        } catch (IOException e1) {
            e1.printStackTrace();
        }

        BasicFileUtil.deleteFile(rootTempPath);
        BasicFileUtil.renameFile(newFile, rootTempPath);
    }

    /**
     * 根据指定大小压缩图片
     *
     * @param imageBytes  源图片字节数组
     * @param desFileSize 指定图片大小,单位kb
     * @param imageId     影像编号
     * @return 压缩质量后的图片字节数组
     */
    public byte[] compressPicForScale(byte[] imageBytes, long desFileSize, String imageId) {
        if (imageBytes == null || imageBytes.length <= 0 || imageBytes.length < desFileSize * 1024) {
            return imageBytes;
        }
        long srcSize = imageBytes.length;
        double accuracy = getAccuracy(srcSize / 1024);
        try {
            while (imageBytes.length > desFileSize * 1024) {
                ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream(imageBytes.length);
                Thumbnails.of(inputStream).scale(accuracy).outputQuality(accuracy).toOutputStream(outputStream);
                imageBytes = outputStream.toByteArray();
            }
            logger.info("【图片压缩】imageId={" + imageId + "} | 图片原大小={" + srcSize / 1024 + "}kb | 压缩后大小={" + imageBytes.length / 1024 + "}kb");
            // logger.info("【图片压缩】imageId={} | 图片原大小={}kb | 压缩后大小={}kb");
        } catch (Exception e) {
            logger.error("【图片压缩】msg=图片压缩失败!", e);
        }
        return imageBytes;
    }

    /**
     * 自动调节精度(经验数值)
     *
     * @param size 源图片大小
     * @return 图片压缩质量比
     */
    private double getAccuracy(long size) {
        double accuracy;
        if (size < 900) {
            accuracy = 0.85;
        } else if (size < 2047) {
            accuracy = 0.6;
        } else if (size < 3275) {
            accuracy = 0.44;
        } else {
            accuracy = 0.4;
        }
        return accuracy;
    }

    public String getAjType(DBExecuteTranMgr dbTranMgr, String ywlxdm) {
        return dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
    }

    public String getBaseFromFile(String filePath) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        FileInputStream fin = null;
        try {
            fin = new FileInputStream(filePath);
            int read;
            byte[] bytes = new byte[1024];
            while ((read = fin.read(bytes)) > 0) {
                out.write(bytes, 0, read);
            }

            bytes = out.toByteArray();
            fin.close();
            out.close();

            return new BASE64Encoder().encode(bytes);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (fin != null) {
                    fin.close();
                }
                if (out != null) {
                    out.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return null;
    }

    public String getData(HttpServletRequest request, String ywlsh, String ywlxdm, String source) {
        logger.info("接收参数：ywlsh：" + ywlsh + "    ywlxdm：" + ywlxdm);

        Element root = DocumentHelper.createElement("root");

        List<File> fileList = new ArrayList<File>();

        String folderPath = "";
        String ajCode = "";

        boolean flag = false;

        if (BasicStringUtil.isNotNullString(ywlxdm, ywlsh)) {
            DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(DocDownloadController.class.getName());
            String ajType = getAjType(dbTranMgr, ywlxdm);
            if (BasicStringUtil.isNotNullString(ajType)) {
                ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + ywlsh + "' AND AJ_TYPE='" + ajType + "'");
                if (BasicStringUtil.isNotNullString(ajCode)) {
                    if (dbTranMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "'")) {
                        folderPath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", "docDownload", ajCode);
                        if (loadFile(dbTranMgr, root, fileList, ajCode, ywlsh, ywlxdm, folderPath, source)) {
                            flag = true;
                        }
                    } else {
                        message = "档案系统并没有该档案资料文件!";
                    }
                } else {
                    message = "档案数据不存在!";
                }
            } else {
                message = "业务代码【" + ywlxdm + "】档案系统未配置!";
            }
        } else if (BasicStringUtil.isNullString(ywlsh)) {
            message = "业务流水号为空!";
        } else if (BasicStringUtil.isNullString(ywlxdm)) {
            message = "业务类型代码为空!";
        }

        Document document = DocumentHelper.createDocument(root);
        logger.info("document.asXML():" + document.asXML());

        String xmlPath = BasicFileUtil.getMakeStandardFilePath(folderPath, "FLZLGD.xml");
        BasicFileUtil.writeFileString(xmlPath, document.asXML(), "utf-8");
        fileList.add(new File(xmlPath));

        logger.info("fileList:" + fileList);

        String url = systemConfigMgr.getConfigString("localServerAddress");


        Map returnMap = new TreeMap();

        String downloadUrl = "";
        if (flag) {
            String zipPath = BasicFileUtil.getMakeStandardFilePath(folderPath, BasicStringUtil.getRandomTimeString(4) + ".zip");


            if (flag && toZip(fileList, zipPath)) {
                message = "查询成功!";
//                returnMap.put("code", "1");
//                returnMap.put("base", getBaseFromFile(zipPath));
                File file = new File(zipPath);
                String fileName = file.getName();
                System.out.println(fileName); // 输出：file.txt
                downloadUrl = url + "/temp/" + fileName;
            } else {
                message = "文件压缩失败!";
                returnMap.put("code", "0");
            }
        } else {
            returnMap.put("code", "0");
        }

        returnMap.put("message", message);

        return downloadUrl;
    }

    public String getPicData(HttpServletRequest request, String ywlsh, String ywlxdm, String jnxxNo) {
        logger.info("接收参数：ywlsh：" + ywlsh + "    ywlxdm：" + ywlxdm + "    mlbh：" + jnxxNo);


        List<File> fileList = new ArrayList<File>();

        String folderPath = "";
        String ajCode = "";

        boolean flag = false;

        if (BasicStringUtil.isNotNullString(ywlxdm, ywlsh)) {
            DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(DocDownloadController.class.getName());
            String ajType = getAjType(dbTranMgr, ywlxdm);
            if (BasicStringUtil.isNotNullString(ajType)) {
                ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + ywlsh + "' AND AJ_TYPE='" + ajType + "'");
                if (BasicStringUtil.isNotNullString(ajCode)) {
                    if (dbTranMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'")) {
                        folderPath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", "picDownload", ajCode);


                        docClient client = getDocClient();
                        if (client != null) {
                            String fileName = "";
                            Map allFileMap = null;
                            Map fileMap = null;


                            client.setLocalDirectory(folderPath);

                            if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                                allFileMap = dbTranMgr.ExecuteSelectAllSQL("SELECT FILE_NAME,PAGE_NO,FILE_SHA1 FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " ORDER BY PAGE_NO");
                                for (int j = 1; j < allFileMap.size(); j++) {
                                    fileMap = (Map) allFileMap.get(String.valueOf(j));
                                    fileName = (String) fileMap.get("FILE_NAME");
                                    fileName = j + "-" + fileName;
                                    if (client.loadFile(Integer.valueOf((String) fileMap.get("PAGE_NO")), fileName)) {
                                        if (BasicFileUtil.getFileSize(BasicFileUtil.getMakeStandardFilePath(folderPath, fileName)) / 1024L > 1024L) {
                                            compressPic(BasicFileUtil.getMakeStandardFilePath(folderPath, fileName));
                                        }
                                        fileList.add(new File(BasicFileUtil.getMakeStandardFilePath(folderPath, fileName)));
                                        flag = true;
                                    } else {
                                        logger.error("下载失败，" + client.getMessage());
                                    }
                                }

                                if (!flag) {
                                }
                            } else {
                                flag = false;
                                logger.info("打开案卷目录失败！" + client.getMessage());
                                message = "打开案卷目录失败！";
                            }

                        } else {
                            message = "文档服务连接失败！";
                        }
                    } else {
                        message = "档案系统并没有该档案资料文件!";
                    }
                } else {
                    message = "档案数据不存在!";
                }
            } else {
                message = "业务代码【" + ywlxdm + "】档案系统未配置!";
            }
        } else if (BasicStringUtil.isNullString(ywlsh)) {
            message = "业务流水号为空!";
        } else if (BasicStringUtil.isNullString(ywlxdm)) {
            message = "业务类型代码为空!";
        }

        logger.info("fileList:" + fileList);
        String url = systemConfigMgr.getConfigString("localServerAddress");

        Map returnMap = new TreeMap();

        String downloadUrl = "";
        if (flag) {
            String zipPath = BasicFileUtil.getMakeStandardFilePath(folderPath, BasicStringUtil.getRandomTimeString(4) + ".zip");

            if (flag && toPicZip(fileList, zipPath)) {
                message = "查询成功!";
//                returnMap.put("code", "1");
//                returnMap.put("base", getBaseFromFile(zipPath));
                File file = new File(zipPath);
                String fileName = file.getName();
                System.out.println(fileName); // 输出：file.txt
                downloadUrl = url + "/temp/" + fileName;
            } else {
                message = "文件压缩失败!";
                returnMap.put("code", "0");
            }
        } else {
            returnMap.put("code", "0");
        }

        returnMap.put("message", message);

        return downloadUrl;
    }

    public docClient getDocClient() {
        docClient client = new docClient();

        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

        return client.connectServer(ip, port, "libo", "8080") ? client : null;
    }

    public String getRootPath() {
        String classpath = DocDownloadController.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public boolean loadFile(DBExecuteTranMgr dbTranMgr, Element root, List<File> fileList, String ajCode, String ywlsh, String ywlxdm, String folderPath, String source) {
        boolean flag = false;
        Element doc = null;
        Element images = null;


        docClient client = getDocClient();
        if (client != null) {
            String jnxxNo = "";
            String fileName = "";

            Map allJnxxMap = dbTranMgr.ExecuteSelectAllSQL("SELECT JNXX_NO,JNXX_TITLE,FILE_NUM FROM  WHERE AJ_CODE='" + ajCode + "' AND FILE_NUM>0 ORDER BY JNXX_NO");
            Map jnxxMap = null;
            Map allFileMap = null;
            Map fileMap = null;
            for (int i = 1; i < allJnxxMap.size(); i++) {
                jnxxMap = (Map) allJnxxMap.get(String.valueOf(i));
                jnxxNo = (String) jnxxMap.get("JNXX_NO");

                doc = root.addElement("ml");
                doc.addElement("mlbh").addText(String.valueOf(jnxxNo));
                doc.addElement("mlmc").addText((String) jnxxMap.get("JNXX_TITLE"));

                images = doc.addElement("wj");

                client.setLocalDirectory(BasicFileUtil.getMakeStandardFilePath(folderPath, jnxxNo));

                if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                    allFileMap = dbTranMgr.ExecuteSelectAllSQL("SELECT FILE_NAME,PAGE_NO,FILE_SHA1 FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " ORDER BY PAGE_NO");
                    for (int j = 1; j < allFileMap.size(); j++) {
                        fileMap = (Map) allFileMap.get(String.valueOf(j));
                        fileName = (String) fileMap.get("FILE_NAME");
                        fileName = j + "-" + fileName;
                        images.addElement("wjmc").addText(fileName);

                        if (client.loadFile(Integer.valueOf((String) fileMap.get("PAGE_NO")), fileName)) {
                            if (BasicFileUtil.getFileSize(BasicFileUtil.getMakeStandardFilePath(folderPath, jnxxNo, fileName)) / 1024L > 1024L) {
                                compressPic(BasicFileUtil.getMakeStandardFilePath(folderPath, jnxxNo, fileName));
                            }

                            fileList.add(new File(BasicFileUtil.getMakeStandardFilePath(folderPath, jnxxNo, fileName)));
                            flag = true;
                        }
                    }

                    if (!flag) {
                        break;
                    }
                } else {
                    flag = false;
                    logger.info("打开案卷目录失败！" + client.getMessage());
                    message = "打开案卷目录失败！";
                    break;
                }
            }
        } else {
            message = "文档服务连接失败！";
        }

        return flag;
    }

    public boolean toZip(List<File> srcFiles, String zipPath) {
        logger.info("开始压缩！");
        long start = System.currentTimeMillis();
        ZipOutputStream zos = null;
        FileOutputStream out = null;
        FileInputStream in = null;
        try {
            out = new FileOutputStream(new File(zipPath));
            zos = new ZipOutputStream(out);

            for (File srcFile : srcFiles) {
                in = new FileInputStream(srcFile);
                if (srcFile.getName().equalsIgnoreCase("FLZLGD.xml")) {
                    zos.putNextEntry(new ZipEntry(srcFile.getName()));
                } else {
                    zos.putNextEntry(new ZipEntry(BasicFileUtil.getMakeStandardFilePath(BasicFileUtil.getFileName(srcFile.getParent()), srcFile.getName())));
                }

                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) != -1) {
                    zos.write(buf, 0, len);
                }
                zos.closeEntry();
                in.close();
            }

            long end = System.currentTimeMillis();
            System.out.println("压缩完成！" + (end - start) + " ms");

            return true;
        } catch (Exception e) {
            return false;
        } finally {
            try {
                if (zos != null) {
                    zos.close();
                }

                if (in != null) {
                    in.close();
                }

                if (out != null) {
                    out.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    public boolean toPicZip(List<File> srcFiles, String zipPath) {
        logger.info("开始压缩！");
        long start = System.currentTimeMillis();
        ZipOutputStream zos = null;
        FileOutputStream out = null;
        FileInputStream in = null;
        try {
            out = new FileOutputStream(new File(zipPath));
            zos = new ZipOutputStream(out);

            for (File srcFile : srcFiles) {
                in = new FileInputStream(srcFile);
                zos.putNextEntry(new ZipEntry(srcFile.getName()));


                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) != -1) {
                    zos.write(buf, 0, len);
                }
                zos.closeEntry();
                in.close();
            }

            long end = System.currentTimeMillis();
            System.out.println("压缩完成！" + (end - start) + " ms");

            return true;
        } catch (Exception e) {
            return false;
        } finally {
            try {
                if (zos != null) {
                    zos.close();
                }

                if (in != null) {
                    in.close();
                }

                if (out != null) {
                    out.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}