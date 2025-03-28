package storeMgr.etl.util;

import basic.BasicFileUtil;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;

import java.io.IOException;

public class FtpUtil {
    private final FTPClient ftpClient;

    /**
     * 构造函数，初始化FTP连接。
     *
     * @param host     FTP服务器的IP地址
     * @param port     FTP服务器的端口号
     * @param username 用户名
     * @param password 密码
     */
    public FtpUtil(String host, int port, String username, String password) {
        ftpClient = new FTPClient();
        try {
            ftpClient.connect(host, port);
            int replyCode = ftpClient.getReplyCode();
            if (!FTPReply.isPositiveCompletion(replyCode)) {
                System.out.println(host + ":" + port + " 连接FTP服务器失败");
                ftpClient.disconnect();
                return;
            }
            boolean loginSuccess = ftpClient.login(username, password);
            if (loginSuccess) {
                ftpClient.enterLocalPassiveMode();
                ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
                System.out.println("FTP服务器连接成功");
            } else {
                System.out.println("FTP服务器登录失败");
            }
        } catch (IOException e) {
            System.out.println(host + ":" + port + " 连接FTP服务器失败");
            e.printStackTrace();
        }
    }

    public void disconnect() {
        if (ftpClient.isConnected()) {
            try {
                ftpClient.logout();
                ftpClient.disconnect();
                System.out.println("FTP服务器断开连接");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 从FTP服务器下载文件。
     *
     * @param remoteFilePath FTP服务器上文件的绝对路径
     * @param localFilePath  下载后文件的本地路径
     * @return 下载是否成功
     */
    public boolean downloadFile(String remoteFilePath, String localFilePath) {

        try {
            remoteFilePath = BasicFileUtil.getMakeFilePath(ftpClient.printWorkingDirectory(), remoteFilePath);
            java.io.FileOutputStream fos = new java.io.FileOutputStream(localFilePath);
            boolean success = ftpClient.retrieveFile(remoteFilePath, fos);
            if (success) {
                System.out.println("文件下载成功: " + remoteFilePath);
            } else {
                System.out.println("文件下载失败: " + remoteFilePath);
            }
            return success;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        FtpUtil ftpUtil = new FtpUtil("ftp.example.com", 21, "username", "password");
        // 使用 ftpUtil 进行文件操作
        ftpUtil.downloadFile("/path/to/remote/file.txt", "C:/path/to/local/file.txt");
        ftpUtil.disconnect();
    }
}
