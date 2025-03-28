package storeMgr.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.Session;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.databaseIDMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.log4j.Logger;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

public class ZipArchiveEtl implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(getClass());

    Session session;

    Channel channel;

    ChannelSftp sftp;

    String ajBranch = "01000000";

    String ajScanMan = "auto";

    public int etlRun(EtlField field) {
        this.logger.info("开始执行财务压缩包归档！");
        String runDesc = field.etlRunDesc;
        String saveFile = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "lzgjj");
        if (!BasicFileUtil.isExistFolder(saveFile))
            BasicFileUtil.makeDirectory(saveFile);
        String zipFilePath = "";
        String zipFileName = "";
        String filePath = "";
        String fileName = "";
        String rq = "";
        String pzh = "";
        String ajCode = "";
        boolean flag = false;
        List<String> list = null;
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(ZipArchiveEtl.class.getName());
        String ajType = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='KJPZ')");
        List<String> zipFileList = download(runDesc, saveFile);
        for (int i = 0; i < zipFileList.size(); i++) {
            zipFilePath = zipFileList.get(i);
            zipFileName = BasicFileUtil.getFileNameNotType(zipFilePath);
            flag = false;
            String destDir = BasicStringUtil.cutRightString(zipFilePath, ".zip".length());
            BasicFileUtil.makeDirectory(destDir);
            if (unZip(zipFilePath, destDir, "GBK")) {
                list = new ArrayList();
                list = getFileList(list, destDir);
                System.out.println("list:" + list);
                if (list.size() > 0) {
                    rq = zipFileName.substring(0, 8);
                    pzh = zipFileName.substring(8);
                    ajCode = addAjxx(dbTranMgr, pzh, rq, ajType);
                    if (BasicStringUtil.isNotNullString(ajCode)) {
                        int n = 1;
                        for (int j = list.size() - 1; j >= 0; j--) {
                            filePath = list.get(j);
                            if (BasicFileUtil.getFileNameNotType(filePath).contains(zipFileName)) {
                                fileName = BasicFileUtil.getFileNameNotType(filePath).replaceAll(zipFileName, "");
                                if ("记账凭证".equals(fileName)) {
                                    n = 1;
                                } else if ("凭证明细汇总表".equals(fileName)) {
                                    n = 2;
                                }
                                if (addJnxx(dbTranMgr, ajCode, String.valueOf(n), fileName))
                                    if (appendFile(ajCode, String.valueOf(n), filePath)) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        break;
                                    }
                            } else {
                                n = 3;
                                if (addJnxx(dbTranMgr, ajCode, String.valueOf(n), "银行电子回单"))
                                    if (appendFile(ajCode, String.valueOf(n), filePath)) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        break;
                                    }
                            }
                        }
                        if (flag) {
                            addJnxx(dbTranMgr, ajCode, String.valueOf(4), "其他");
                            BasicFileUtil.deleteFile(zipFilePath);
                            BasicFileUtil.deleteFolder(destDir);
                        }
                    }
                }
            }
        }
        this.logger.info("财务压缩包归档执行完成！");
        return 1;
    }

    public List download(String directory, String saveFile) {
        List<String> list = new ArrayList();
        String ftpHost = systemConfigMgr.getConfigString("ftp.addr");
        Integer ftpPort = Integer.valueOf(systemConfigMgr.getConfigString("ftp.port"));
        String ftpUserName = systemConfigMgr.getConfigString("ftp.userName");
        String ftpPassword = systemConfigMgr.getConfigString("ftp.passWord");
        FTPClient ftpClient = new FTPClient();
        try {
            System.out.println("ftpHost:" + ftpHost + "   ftpPort:" + ftpPort + "   ftpUserName:" + ftpUserName);
            ftpClient.connect(ftpHost, ftpPort.intValue());
            if (ftpClient.login(ftpUserName, ftpPassword)) {
                ftpClient.setBufferSize(1024);
                ftpClient.setFileType(2);
                ftpClient.changeWorkingDirectory(directory);
                FTPFile[] files = ftpClient.listFiles();
                if (files != null && files.length > 0) {
                    FileOutputStream fos = null;
                    for (int i = 0; i < files.length; i++) {
                        String name = files[i].getName();
                        fos = new FileOutputStream(BasicFileUtil.getMakeStandardFilePath(saveFile, name));
                        if (ftpClient.retrieveFile(name, fos)) {
                            if (files[i].getSize() == BasicFileUtil.getFileSize(BasicFileUtil.getMakeStandardFilePath(saveFile, name)))
                                ftpClient.dele(name);
                            System.out.println("文件下载成功！" + BasicFileUtil.getMakeStandardFilePath(saveFile, name) + BasicFileUtil.getFileSize(BasicFileUtil.getMakeStandardFilePath(saveFile, name)));
                            list.add(BasicFileUtil.getMakeStandardFilePath(saveFile, name));
                        } else {
                            System.out.println("FTP文件地址+——+——+——+——：" + BasicFileUtil.getMakeStandardFilePath(saveFile, name));
                        }
                        fos.close();
                        fos = null;
                    }
                } else {
                    System.out.println("文件不存在，请检查文件路径是否正确");
                }
                ftpClient.disconnect();
            } else {
                System.out.println("登录【ftp服务器】失败!");
            }
        } catch (SocketException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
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
            this.logger.info("解压完成！");
            return true;
        } catch (Exception ex) {
            this.logger.info("解压异常！");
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

    public String addAjxx(DBExecuteTranMgr dbTranMgr, String pzh, String rq, String ajType) {
        String ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + pzh + rq + "' AND AJ_TYPE='" + ajType + "'");
        if (BasicStringUtil.isNullString(ajCode)) {
            String ajYear = rq.substring(0, 4);
            String ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajYear + "-000-" + ajType);
            ajNo = BasicStringUtil.fillLeftString(ajNo, 6, "0");
            ajCode = ajYear + "000" + ajType + ajNo;
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
            dbField.addInsertField(new DbField("AJ_CODE", ajCode));
            dbField.addInsertField(new DbField("AJ_NAME", pzh));
            dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
            dbField.addInsertField(new DbField("AJ_DATE", rq));
            dbField.addInsertField(new DbField("AJ_TYPE", ajType));
            dbField.addInsertField(new DbField("AJ_NO", ajNo));
            dbField.addInsertField(new DbField("AJ_SAVETIME", "1", "NUMBER"));
            dbField.addInsertField(new DbField("AJ_SCANBRANCH", this.ajBranch));
            dbField.addInsertField(new DbField("AJ_BRANCH", this.ajBranch));
            dbField.addInsertField(new DbField("AJ_SCANMAN", this.ajScanMan));
            dbField.addInsertField(new DbField("AJ_SCANDATE", BasicDateUtil.getCurrentDateString()));
            dbField.addInsertField(new DbField("FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("FIELD01", pzh));
            if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                this.logger.error("添加案卷数据失败！" + dbField.getInsertSql());
                ajCode = "";
            }
        }
        return ajCode;
    }

    public boolean addJnxx(DBExecuteTranMgr dbTranMgr, String ajCode, String jnxxNo, String jnxxTitle) {
        boolean flag = false;
        String newJnxxNo = dbTranMgr.getFirstSQLFieldValue("SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
        if (BasicStringUtil.isNullString(newJnxxNo)) {
            Map ajxxMap = dbTranMgr.getSelectSQLFieldMap("SELECT AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX", "AJ_CODE,JNXX_NO");
            dbField.addInsertField(new DbField("AJ_CODE", ajCode));
            dbField.addInsertField(new DbField("JNXX_NO", jnxxNo, "NUMBER"));
            dbField.addInsertField(new DbField("ITEM_ORDER", jnxxNo, "NUMBER"));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) ajxxMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String) ajxxMap.get("AJ_DATE")));
            dbField.addInsertField(new DbField("JNXX_TITLE", jnxxTitle));
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                newJnxxNo = jnxxNo;
                this.logger.info("目录添加成功！");
                flag = true;
            } else {
                this.logger.info("目录添加失败！" + dbField.getInsertSql());
                flag = false;
            }
        } else {
            this.logger.info("目录已存在！");
            flag = true;
        }
        return flag;
    }

    public List getFileList(List<String> list, String folderPath) {
        File file = new File(folderPath);
        if (file.exists()) {
            File[] files = file.listFiles();
            for (int i = 0; i < files.length; i++) {
                if (files[i].isDirectory()) {
                    folderPath = files[i].getAbsolutePath();
                    getFileList(list, folderPath);
                } else if (files[i].isFile()) {
                    list.add(files[i].getAbsolutePath());
                }
            }
        }
        return list;
    }

    public boolean appendFile(String ajCode, String jnxxNo, String filePath) {
        boolean flag = false;
        docClient client = getDocClient();
        if (client != null) {
            if (!"3".equals(jnxxNo))
                client.cleanDocument(ajCode, jnxxNo);
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                this.logger.info("filePath:" + filePath);
                if (client.appendFile(filePath)) {
                    flag = true;
                } else {
                    this.logger.error("文件上传失败！" + client.getMessage());
                }
                client.closeDocument();
            } else {
                this.logger.error("打开案卷目录失败！" + client.getMessage());
            }
            client.disConnectServer();
        } else {
            this.logger.error("文档服务连接失败！");
        }
        return flag;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public String getRootPath() {
        String classpath = ZipArchiveEtl.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }
}
