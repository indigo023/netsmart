package lanzhou;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class AppendZhengXinFile {
    private static final Logger logger = Logger.getLogger(AppendZhengXinFile.class.getName());

    public FTPClient ftpClient = null;

    public docClient docClient = null;

    public static void main(String[] args) {

//        String bankIp = "127.0.0.1";
//        int port = 21;
//        String bankUser = "root";
//        String password = "123456";
//        loginIn(bankIp, port, bankUser, password);
//

        String input = "apple,banana,cherry";

        try {
            // 使用英文逗号分隔字符串
            String[] fruits = input.split(",");

            // 循环处理每个子字符串
            for (String fruit : fruits) {
                System.out.println(fruit);
            }
        } catch (NullPointerException e) {
            System.out.println("输入字符串为null");
        } catch (Exception e) {
            System.out.println("发生异常: " + e.getMessage());
        }
    }

    public boolean appendZxFile(String ajCode) {
        logger.info("开始同步征信报告--" + ajCode);
        boolean bRet = false;
        String ip = systemConfigMgr.getConfigString("ftp.addr");
        int port = Integer.parseInt(systemConfigMgr.getConfigString("ftp.port"));
        String userName = systemConfigMgr.getConfigString("ftp.userName");
        String passWord = systemConfigMgr.getConfigString("ftp.passWord");
        String fileName = ".pdf";
        if (!login(ip, port, userName, passWord))
            return false;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(AppendZhengXinFile.class.getName());
        cnfDBExecuteTranMgr cnfTranMgr = new cnfDBExecuteTranMgr(AppendZhengXinFile.class.getName(), "ZJB");
        String field = getSfzByAjCode(dbTran, ajCode, "FIELD04");
        logger.info("身份证号：" + field);
        addFile(ajCode, "/zxbg", fileName, field, "个人信用报告");
        field = getSfzByAjCode(dbTran, ajCode, "FIELD01");
        logger.info("身份证号2：" + field);
        addFile(ajCode, "/hxtq", fileName, field, "ywwj");
        String posfz = cnfTranMgr.getFirstSQLFieldValue("SELECT POZJHM FROM WZDASJB WHERE YWDJH='" + field + "'");
        logger.info("配偶及共同借款人身份证号：" + posfz);
        try {
            // 使用英文逗号分隔字符串
            String[] fruits = posfz.split(",");
            // 循环处理每个子字符串
            for (String fruit : fruits) {
                addFile(ajCode, "/zxbg", fileName, fruit, "个人信用报告");
            }
        } catch (NullPointerException e) {
            logger.error("输入字符串为null");
        } catch (Exception e) {
            logger.error("发生异常: " + e.getMessage());
        }
        logout();
        return true;
    }

    public boolean addFile(String ajCode, String downUrl, String fileName, String sfz, String jnxxTitle) {
        boolean bRet = false;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(AppendZhengXinFile.class.getName());
        if (BasicStringUtil.isNullString(sfz)) {
            logger.info("该案卷上没有字段");
            return false;
        }
        fileName = sfz + fileName;
        logger.info("fileName:" + fileName);
        String jnxxNo = getJnxxNo(dbTran, ajCode, jnxxTitle);
        logger.info("jnxxNo:" + jnxxNo);
        if (BasicStringUtil.isNullString(jnxxNo)) {
            logger.info("此业务类型不需要同步" + jnxxTitle + "--" + ajCode + "--" + fileName);
            return false;
        }
        if (!checkExistFile(downUrl, fileName)) {
            logger.info("该下载路径下未找到对应文件" + fileName);
            return false;
        }
        String downLoadPath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", ajCode + BasicStringUtil.getRandomString(5));
        logger.info("downLoadPath:" + downLoadPath);
        if (!BasicFileUtil.isExistFolder(downLoadPath))
            BasicFileUtil.makeDirectory(downLoadPath);
        if (!downloadFile(downUrl, fileName, downLoadPath)) {
            logger.info("从FTP服务器下载文件失败" + fileName);
            return false;
        }
        if (appendFile(dbTran, ajCode, jnxxNo, fileName, downLoadPath)) {
            logger.info(jnxxTitle + "同步完成--" + ajCode + "   " + fileName);
            BasicFileUtil.deleteFolder(downLoadPath);
            deleteFile(downUrl, fileName);
            bRet = true;
        }
        return bRet;
    }

    private String getSfzByAjCode(DBExecuteTranMgr dbTran, String ajCode, String field) {
        return dbTran.getFirstSQLFieldValue("SELECT " + field + " FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
    }

    public boolean deleteFile(String pathname, String filename) {
        boolean flag = false;
        try {
            System.out.println("开始删除文件");
            this.ftpClient.changeWorkingDirectory(pathname);
            this.ftpClient.dele(filename);
            this.ftpClient.logout();
            flag = true;
            System.out.println("删除文件成功");
        } catch (Exception e) {
            System.out.println("删除文件失败");
            e.printStackTrace();
            if (this.ftpClient.isConnected())
                try {
                    this.ftpClient.disconnect();
                } catch (IOException e1) {
                    e.printStackTrace();
                }
        } finally {
            if (this.ftpClient.isConnected())
                try {
                    this.ftpClient.disconnect();
                } catch (IOException e2) {
                    e2.printStackTrace();
                }
        }
        return flag;
    }

    private boolean appendFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String downLoadPath) {
        boolean bRet = false;
        this.docClient = getDocClient();
        if (this.docClient == null) {
            logger.info("连接文档服务器失败");
            return bRet;
        }
        if (!this.docClient.setLocalDirectory(downLoadPath)) {
            logger.info("设置工作路径失败" + this.docClient.getMessage());
            return bRet;
        }
        if (this.docClient.openDocument(ajCode, jnxxNo, 1)) {
            if (this.docClient.appendFile(fileName)) {
                bRet = true;
                logger.info("上传成功");
            } else {
                logger.info("上传文件失败-" + this.docClient.getMessage());
            }
            this.docClient.closeDocument();
        } else {
            logger.info("打开案卷目录失败" + this.docClient.getMessage());
        }
        this.docClient.disConnectServer();
        return bRet;
    }

    private static docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public static boolean isChineseChar(char c) {
        return String.valueOf(c).matches("[一-龥]");
    }

    private String getJnxxNo(DBExecuteTranMgr dbTran, String ajCode, String jnxxTitle) {
        String ajType = dbTran.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
        String selSql = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND FILE_CODE='" + jnxxTitle + "'";
        for (int i = 0; i < jnxxTitle.length(); i++) {
            char charAt = jnxxTitle.charAt(i);
            if (isChineseChar(charAt)) {
                selSql = "SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE LIKE '%" + jnxxTitle + "%'";
                break;
            }
        }
        return dbTran.getFirstSQLFieldValue(selSql);
    }

    public boolean downloadFile(String pathname, String filename, String localpath) {
        OutputStream os = null;
        try {
            System.out.println("开始下载文件");
            this.ftpClient.changeWorkingDirectory(pathname);
            File localFile = new File(localpath + "/" + filename);
            if (!localFile.exists())
                localFile.createNewFile();
            os = new FileOutputStream(localFile);
            this.ftpClient.retrieveFile(filename, os);
            os.close();
            System.out.println("下载文件成功");
            return true;
        } catch (Exception e) {
            System.out.println("下载文件失败");
            e.printStackTrace();
            if (os != null)
                try {
                    os.close();
                } catch (IOException e3) {
                    e.printStackTrace();
                }
        } finally {
            if (os != null)
                try {
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
        }
        return false;
    }

    private String getRootPath() {
        String classpath = getClass().getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public boolean checkExistFile(String path, String fileName) {
        String oldPathName = BasicFileUtil.getMakeFilePath(path, fileName);
        String newPathName = oldPathName + "_XXX";
        String newnewPathName = newPathName.replace("_XXX", "");
        try {
            boolean renameFlag = this.ftpClient.rename(oldPathName, newPathName);
            if (renameFlag) {
                boolean renameOverFlag = this.ftpClient.rename(newPathName, newnewPathName);
                if (renameOverFlag) {
                    System.out.println("------文件存在！newnewPathName：" + newnewPathName);
                } else {
                    System.out.println("发生严重问题，文件名改动后，无法还原！！！！！将被改文件名为 newPathName：" + newPathName);
                }
                return renameOverFlag;
            }
            System.out.println("------文件不存在！oldPathName：" + oldPathName);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean login(String bankIp, int port, String bankUser, String password) {
        boolean bRet = false;
        this.ftpClient = new FTPClient();
        this.ftpClient.setControlEncoding("utf-8");
        try {
            System.out.println("connecting...ftp服务器:" + bankIp + ":" + port);
            this.ftpClient.connect(bankIp, port);
            this.ftpClient.login(bankUser, password);
            String LOCAL_CHARSET = "GBK";
            if (FTPReply.isPositiveCompletion(this.ftpClient.sendCommand("OPTS UTF8", "ON")))
                LOCAL_CHARSET = "UTF-8";
            this.ftpClient.setControlEncoding(LOCAL_CHARSET);
            this.ftpClient.setFileType(2);
            int replyCode = this.ftpClient.getReplyCode();
            if (!FTPReply.isPositiveCompletion(replyCode)) {
                System.out.println("connect failed...ftp服务器:" + bankIp + ":" + port);
            } else {
                System.out.println("connect successful...ftp服务器:" + bankIp + ":" + port);
                bRet = true;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bRet;
    }

    public void logout() {
        if (this.ftpClient != null)
            try {
                this.ftpClient.logout();
            } catch (Exception exception) {
                try {
                    this.ftpClient.disconnect();
                } catch (Exception ignored) {
                }
            } finally {
                try {
                    this.ftpClient.disconnect();
                } catch (Exception ignored) {
                }
            }
    }

    public static boolean loginIn(String bankIp, int port, String bankUser, String password) {
        boolean bRet = false;
        FTPClient ftpClient = new FTPClient();
        ftpClient.setControlEncoding("utf-8");
        try {
            System.out.println("connecting...ftp服务器:" + bankIp + ":" + port);
            ftpClient.connect(bankIp, port);
            ftpClient.login(bankUser, password);
            String LOCAL_CHARSET = "GBK";
            if (FTPReply.isPositiveCompletion(ftpClient.sendCommand("OPTS UTF8", "ON")))
                LOCAL_CHARSET = "UTF-8";
            ftpClient.setControlEncoding(LOCAL_CHARSET);
            ftpClient.setFileType(2);
            int replyCode = ftpClient.getReplyCode();
            if (!FTPReply.isPositiveCompletion(replyCode)) {
                System.out.println("connect failed...ftp服务器:" + bankIp + ":" + port);
            } else {
                System.out.println("connect successful...ftp服务器:" + bankIp + ":" + port);
                bRet = true;
            }
            String oldPathName = BasicFileUtil.getMakeFilePath("/ofd", "1234.doc");
            String newPathName = oldPathName + "_XXX";
            String newnewPathName = newPathName.replace("_XXX", "");
            try {
                boolean renameFlag = ftpClient.rename(oldPathName, newPathName);
                if (renameFlag) {
                    boolean renameOverFlag = ftpClient.rename(newPathName, newnewPathName);
                    System.out.println("------文件存在！newnewPathName：" + newnewPathName);
                    return renameOverFlag;
                }
                System.out.println("------文件不存在！oldPathName：" + oldPathName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bRet;
    }


}
