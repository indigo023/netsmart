package netsmart.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import systemconfig.systemConfigMgr;
import org.apache.commons.codec.binary.Base64;

import java.io.*;
import java.util.*;

public class SyncArchiveEtl implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(getClass());

    String message = "";

    public boolean addAjxx(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap, Map fieldMap) {
        boolean flag = false;
        String ywlxdm = (String)fieldMap.get("YWLXDM");
        String ajCode = "";
        String ajType = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
        if (BasicStringUtil.isNotNullString(ajType)) {
            ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + dataMap.get("YWLSH") + "' AND AJ_TYPE='" + ajType + "'");
            if (BasicStringUtil.isNullString(ajCode)) {
                String ajDate = (String)dataMap.get("YWRQ");
                String ajYear = ajDate.substring(0, 4);
                String ajNo = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface)dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", String.valueOf(ajYear) + "-000-" + ajType);
                ajNo = BasicStringUtil.fillLeftString(ajNo, 5, ajNo);
                ajCode = String.valueOf(ajYear) + "000" + ajType + ajNo;
                DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
                dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                dbField.addInsertField(new DbField("AJ_NAME", (String)dataMap.get("AJTM")));
                dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
                dbField.addInsertField(new DbField("AJ_DATE", (String)dataMap.get("YWRQ")));
                dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                dbField.addInsertField(new DbField("AJ_BRANCH", (String)dataMap.get("YWBLJGDM")));
                dbField.addInsertField(new DbField("AJ_NO", ajNo));
                dbField.addInsertField(new DbField("AJ_SAVETIME", "1", "NUMBER"));
                dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String)dataMap.get("YWCSJGDM")));
                dbField.addInsertField(new DbField("AJ_SCANMAN", (String)dataMap.get("CZGYZH")));
                dbField.addInsertField(new DbField("AJ_SCANDATE", BasicDateUtil.getCurrentDateString()));
                dbField.addInsertField(new DbField("FLAG", "0", "NUMBER"));
                dbField.addInsertField(new DbField("AJ_CUSTOM_ISNEED", "1", "NUMBER"));
                dbField.addInsertField(new DbField("FIELD01", (String)dataMap.get("YWLSH")));
                dbField.addInsertField(new DbField("FIELD02", (String)dataMap.get("YWLXMC")));
                dbField.addInsertField(new DbField("FIELD03", ywlxdm));
                dbField.addInsertField(new DbField("FIELD04", (String)dataMap.get("ZJHM")));
                dbField.addInsertField(new DbField("FIELD05", (String)dataMap.get("XM")));
                dbField.addInsertField(new DbField("FIELD06", (String)dataMap.get("DWZH")));
                dbField.addInsertField(new DbField("FIELD07", (String)dataMap.get("DWMC")));
                dbField.addInsertField(new DbField("FIELD08", (String)dataMap.get("YHHB")));
                dbField.addInsertField(new DbField("FIELD09", (String)dataMap.get("BLQD")));
                dbField.addInsertField(new DbField("FIELD10", (String)dataMap.get("JE")));
                dbField.addInsertField(new DbField("FIELD11", (String)dataMap.get("HTH")));
                dbField.addInsertField(new DbField("FIELD12", (String)dataMap.get("JKBH")));
                dbField.addInsertField(new DbField("FIELD13", (String)dataMap.get("JKR")));
                dbField.addInsertField(new DbField("FIELD14", (String)dataMap.get("DKQX")));
                dbField.addInsertField(new DbField("FIELD15", (String)dataMap.get("XMBH")));
                dbField.addInsertField(new DbField("FIELD16", (String)dataMap.get("XMMC")));
                dbField.addInsertField(new DbField("FIELD17", (String)dataMap.get("LPBH")));
                dbField.addInsertField(new DbField("FIELD18", (String)dataMap.get("LPMC")));
                dbField.addInsertField(new DbField("FIELD19", (String)dataMap.get("KFSBH")));
                dbField.addInsertField(new DbField("FIELD20", (String)dataMap.get("KFSMC")));
                dbField.addInsertField(new DbField("FIELD21", (String)dataMap.get("YWLB")));
                dbField.addInsertField(new DbField("FIELD22", (String)dataMap.get("DKKSRQ")));
                dbField.addInsertField(new DbField("FIELD23", (String)dataMap.get("DKZH")));
                dbField.addInsertField(new DbField("FIELD24", (String)dataMap.get("DKSXH")));
                dbField.addInsertField(new DbField("FIELD25", (String)dataMap.get("BGDD")));
                dbField.addInsertField(new DbField("FIELD26", (String)dataMap.get("SFCLZZ")));
                if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    flag = true;
                } else {
                    flag = false;
                    this.logger.error("添加案卷数据失败！" + dbField.getInsertSql());
                    this.message = "添加案卷数据失败！";
                }
            } else {
                this.logger.info("档案已存在！");
                flag = true;
            }
            if (flag) {
                dataMap.put("AJ_CODE", ajCode);
                flag = addJnxx(dbTranMgr, dataMap, ajType);
            }
        } else {
            this.logger.error("业务代码未配置！SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
            this.message = "业务代码未配置！";
        }
        return flag;
    }

    public boolean addJnxx(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap, String ajType) {
        boolean flag = false;
        String ajCode = (String)dataMap.get("AJ_CODE");
        List docList = (List)dataMap.get("docList");
        System.out.println("docList:" + docList.size());
        Map docMap = null;
        DbFieldSqlUtil dbField = null;
        for (Iterator<Map> iterator = docList.iterator(); iterator.hasNext(); ) {
            docMap = iterator.next();
            if (dbTranMgr.isNotExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + docMap.get("MLBH"))) {
                dbField = new DbFieldSqlUtil("");
                dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                dbField.addInsertField(new DbField("JNXX_NO", (String)docMap.get("MLBH"), "NUMBER"));
                dbField.addInsertField(new DbField("ITEM_ORDER", (String)docMap.get("MLXH"), "NUMBER"));
                dbField.addInsertField(new DbField("AJ_YEAR", ((String)dataMap.get("YWRQ")).substring(0, 4)));
                dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                dbField.addInsertField(new DbField("AJ_BRANCH", (String)dataMap.get("YWBLJGDM")));
                dbField.addInsertField(new DbField("JNXX_DATE", (String)docMap.get("CJRQ")));
                dbField.addInsertField(new DbField("JNXX_TITLE", (String)docMap.get("MLMC")));
                dbField.addInsertField(new DbField("JNXX_CUSTOM_ISNEED", (String)docMap.get("SFBS"), "NUMBER"));
                dbField.addInsertField(new DbField("FIELD01", (String)docMap.get("YCJYS")));
                dbField.addInsertField(new DbField("FIELD02", (String)docMap.get("CJYS")));
                dbField.addInsertField(new DbField("FIELD03", (String)docMap.get("CJRYGYH")));
                dbField.addInsertField(new DbField("FIELD04", (String)docMap.get("CLLB")));
                if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    flag = true;
                    continue;
                }
                this.logger.error("添加目录失败" + dbField.getInsertSql());
                flag = false;
                break;
            }
            this.logger.info("目录已存在！SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + docMap.get("MLBH"));
            flag = true;
        }
        return flag;
    }

    public boolean appendFile(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap, String srcPath) {
        boolean flag = false;
        docClient client = getDocClient();
        if (client != null) {
            List docList = (List)dataMap.get("docList");
            Map docMap = null;
            List fileList = null;
            String ajCode = (String)dataMap.get("AJ_CODE");
            String jnxxNo = "";
            String folderPath = "";
            for (Iterator<Map> iterator = docList.iterator(); iterator.hasNext(); ) {
                docMap = iterator.next();
                jnxxNo = (String)docMap.get("MLBH");
                folderPath = BasicFileUtil.getMakeStandardFilePath(srcPath, jnxxNo);
                client.cleanDocument(ajCode, jnxxNo);
                if (client.openDocument(ajCode, jnxxNo, 1)) {
                    System.out.println("folderPath:" + folderPath);
                    client.setLocalDirectory(folderPath);
                    fileList = (List)docMap.get("images");
                    if (fileList != null)
                        for (Iterator<String> iterator2 = fileList.iterator(); iterator2.hasNext(); ) {
                            String fileName = iterator2.next();
                            System.out.println(fileName);
                            if (client.appendFile(fileName)) {
                                flag = true;
                                continue;
                            }
                            flag = false;
                            this.logger.info("文件上传失败！" + client.getMessage());
                            this.message = "文件上传失败！";
                            break;
                        }
                }
                client.closeDocument();
                if (!flag)
                    break;
            }
            if (!flag)
                client.deleteMultDocument(ajCode);
            client.disConnectServer();
        } else {
            this.message = "连接文档服务失败！";
        }
        return flag;
    }

    public String baseToFile(String base64Content) {
        String fileName = BasicStringUtil.getRandomTimeString(4);
        String filePath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", String.valueOf(fileName) + ".zip");
        System.out.println("压缩文件临时路径:" + filePath);
        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        try {
            byte[] decode = Base64.decodeBase64(base64Content);
            ByteArrayInputStream byteInputStream = new ByteArrayInputStream(decode);
            bis = new BufferedInputStream(byteInputStream);
            File file = new File(filePath);
            File path = file.getParentFile();
            if (!path.exists())
                path.mkdirs();
            fos = new FileOutputStream(file);
            bos = new BufferedOutputStream(fos);
            byte[] buffer = new byte[1024];
            int length = bis.read(buffer);
            while (length != -1) {
                bos.write(buffer, 0, length);
                length = bis.read(buffer);
            }
            bos.flush();
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (bis != null)
                    bis.close();
                if (bos != null)
                    bos.close();
                if (fos != null)
                    fos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return "";
    }

    public int etlRun(EtlField field) {
        String runDesc = field.etlRunDesc;
        this.logger.info("开始同步数据归档！" + runDesc);
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(SyncArchiveEtl.class.getName());
        cnfDBExecuteTranMgr cnfGjjTranMgr = new cnfDBExecuteTranMgr("ZJB");
        BasicLoadDbDynamicFileUtil fileUtil = new BasicLoadDbDynamicFileUtil((DBExecuteTranInterface)cnfGjjTranMgr, SyncArchiveEtl.class.getName());
        Map fieldMap = null;
        Map<String, Object> xmlMap = null;
        String fileBase = "";
        String zipFilePath = "";
        boolean flag = false;
        ClobField colbfield = new ClobField();
        if (fileUtil.loadDbData("SELECT YWLSH,YWLXDM FROM ARC_DZDN_XSSJGDSJ WHERE FLAG=" + runDesc + " ORDER BY YWLXDM,YWLSH", 200))
            while (fileUtil.hasNext()) {
                fieldMap = fileUtil.next();
                if (fieldMap != null) {
                    flag = false;
                    colbfield = cnfGjjTranMgr.SelectClobField("SELECT GDSJ FROM ARC_DZDN_XSSJGDSJ WHERE YWLSH='" + fieldMap.get("YWLSH") + "' AND YWLXDM='" + fieldMap.get("YWLXDM") + "'", colbfield);
                    fileBase = colbfield.getClobString();
                    if (BasicStringUtil.isNotNullString(fileBase)) {
                        zipFilePath = baseToFile(fileBase);
                        if (BasicStringUtil.isNotNullString(zipFilePath) && BasicFileUtil.isExistFile(zipFilePath) && BasicFileUtil.getFileSize(zipFilePath) > 0L) {
                            String destDir = BasicStringUtil.cutRightString(zipFilePath, ".zip".length());
                            BasicFileUtil.makeDirectory(destDir);
                            this.logger.info("zipFilePath:" + zipFilePath + "    destDir:" + destDir);
                            if (unZip(zipFilePath, destDir, "gbk")) {
                                xmlMap = getAjxxMapFromXml(BasicFileUtil.getMakeStandardFilePath(destDir, "FLZLGD.xml"));
                                this.logger.info("xmlMap:" + xmlMap);
                                if (dbTranMgr.beginTran(SyncArchiveEtl.class.getName()))
                                    if (addAjxx(dbTranMgr, xmlMap, fieldMap)) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        this.message = "归档案卷添加失败！";
                                        this.logger.error(this.message);
                                    }
                                if (flag) {
                                    dbTranMgr.commitTran();
                                    if (appendFile(dbTranMgr, xmlMap, destDir)) {
                                        flag = true;
                                        this.message = "文件归档成功！";
                                        cnfGjjTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE ARC_DZDN_XSSJGDSJ SET FLAG=1 WHERE YWLSH='" + fieldMap.get("YWLSH") + "' AND YWLXDM='" + fieldMap.get("YWLXDM") + "'");
                                        BasicFileUtil.deleteFolder(destDir);
                                        BasicFileUtil.deleteFile(zipFilePath);
                                    } else {
                                        this.message = "文件上传失败！";
                                        this.logger.error(this.message);
                                        cnfGjjTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE ARC_DZDN_XSSJGDSJ SET FLAG=-1 WHERE YWLSH='" + fieldMap.get("YWLSH") + "' AND YWLXDM='" + fieldMap.get("YWLXDM") + "'");
                                        flag = false;
                                    }
                                } else {
                                    dbTranMgr.rollbackTran();
                                }
                            } else {
                                this.message = "归档文件压缩包解压失败！";
                                this.logger.error(this.message);
                            }
                        } else {
                            this.message = "归档文件转压缩包失败！";
                            this.logger.error(this.message);
                        }
                    } else {
                        this.message = "获取压缩包base64为空！";
                        this.logger.error(this.message);
                    }
                    if (!flag)
                        cnfGjjTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE ARC_DZDN_XSSJGDSJ SET FLAG=-1 WHERE YWLSH='" + fieldMap.get("YWLSH") + "' AND YWLXDM='" + fieldMap.get("YWLXDM") + "'");
                }
            }
        this.logger.info("同步数据归档完成！");
        return 1;
    }

    public Map<String, Object> getAjxxMapFromXml(String xmlPath) {
        HashMap<Object, Object> zipDataMap = new HashMap<Object, Object>();
        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(new File(xmlPath));
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        if (document != null) {
            Iterator<Element> it = document.getRootElement().elementIterator();
            List<Map<Object, Object>> list = new ArrayList();
            while (it.hasNext()) {
                Element docsElement = it.next();
                if ("docs".equals(docsElement.getName())) {
                    Iterator<Element> itt = docsElement.elementIterator();
                    while (itt.hasNext()) {
                        Element docsChild = itt.next();
                        if ("doc".equals(docsChild.getName())) {
                            Map<Object, Object> docMap = new TreeMap<Object, Object>();
                            Iterator<Element> iterator = docsChild.elementIterator();
                            while (iterator.hasNext()) {
                                Element docChild = iterator.next();
                                if ("images".equals(docChild.getName())) {
                                    List<String> imageList = new ArrayList();
                                    Iterator<Element> iterator4 = docChild.elementIterator();
                                    while (iterator4.hasNext())
                                        imageList.add(((Element)iterator4.next()).getStringValue());
                                    docMap.put("images", imageList);
                                    continue;
                                }
                                docMap.put(docChild.getName().toUpperCase(), docChild.getStringValue());
                            }
                            list.add(docMap);
                        }
                    }
                    continue;
                }
                zipDataMap.put(docsElement.getName().toUpperCase(), docsElement.getStringValue());
            }
            zipDataMap.put("docList", list);
        }
        return (Map)zipDataMap;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public String getRootPath() {
        String classpath = SyncArchiveEtl.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public boolean unZip(String zipFilename, String destFolder, String uniCode) {
        System.out.println("开始解压文件");
        BufferedInputStream bis = null;
        BufferedOutputStream bos = null;
        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(zipFilename, uniCode);
            Enumeration<ZipEntry> e = zipFile.getEntries();
            while (e.hasMoreElements()) {
                ZipEntry zipEntry = e.nextElement();
                String outPutPath = FilenameUtils.concat(destFolder, zipEntry.getName());
                if (zipEntry.isDirectory()) {
                    File file1 = new File(outPutPath);
                    if (!file1.exists())
                        file1.mkdirs();
                    continue;
                }
                String folderPath = FilenameUtils.getFullPath(outPutPath);
                File file = new File(folderPath);
                if (!file.exists())
                    file.mkdirs();
                bis = new BufferedInputStream(zipFile.getInputStream(zipEntry));
                bos = new BufferedOutputStream(new FileOutputStream(outPutPath), 1024);
                int readCount = 0;
                byte[] data = new byte[1024];
                while ((readCount = bis.read(data, 0, 1024)) != -1)
                    bos.write(data, 0, readCount);
                bis.close();
                bos.close();
            }
            return true;
        } catch (Exception ex) {
            this.logger.info(ex.getMessage());
            return false;
        } finally {
            try {
                if (bis != null)
                    bis.close();
                if (bos != null)
                    bos.close();
                if (zipFile != null)
                    ZipFile.closeQuietly(zipFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
