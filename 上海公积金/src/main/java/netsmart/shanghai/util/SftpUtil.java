package netsmart.shanghai.util;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * SFTP工具类，用于执行SFTP服务器上的文件操作。
 */
public class SftpUtil {

    private Session session;
    private ChannelSftp sftpChannel;

    /**
     * 构造函数，初始化SFTP连接。
     *
     * @param host     SFTP服务器的IP地址
     * @param port     SFTP服务器的端口号
     * @param username 用户名
     * @param password 密码
     */
    public SftpUtil(String host, int port, String username, String password) {
        try {
            JSch jsch = new JSch();
            session = jsch.getSession(username, host, port);
            session.setPassword(password);
            // 避免严格主机密钥检查
            Properties config = new Properties();
            config.put("StrictHostKeyChecking", "no");
            session.setConfig(config);
            session.connect();

            sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();
            System.out.println("SFTP服务器连接成功");
        } catch (Exception e) {
            System.out.println(host + ":" + port + "  初始化SFTP连接失败");
            e.printStackTrace();
        }
    }

    /**
     * 上传文件到SFTP服务器。
     *
     * @param remoteFilePath 远程文件的绝对路径
     * @param localFilePath  本地文件的绝对路径
     */
    public boolean uploadFile(String localFilePath, String remoteFilePath) {
        try {
            File localFile = new File(localFilePath);
            String remoteDir = remoteFilePath.substring(0, remoteFilePath.lastIndexOf('/'));
            String remoteFileName = remoteFilePath.substring(remoteFilePath.lastIndexOf('/') + 1);

            sftpChannel.cd(remoteDir);
            sftpChannel.put(new FileInputStream(localFile), remoteFileName);
            return true;
        } catch (SftpException | IOException e) {
            System.out.println("上传文件失败");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 从SFTP服务器下载文件。
     *
     * @param remoteFilePath 远程文件的绝对路径
     * @param localFilePath  本地文件的绝对路径
     */
    public boolean downloadFile(String localFilePath, String remoteFilePath) {
        try {
            String remoteDir = remoteFilePath.substring(0, remoteFilePath.lastIndexOf('/'));
            String remoteFileName = remoteFilePath.substring(remoteFilePath.lastIndexOf('/') + 1);

            sftpChannel.cd(remoteDir);
            sftpChannel.get(remoteFileName, new FileOutputStream(localFilePath));
            return true;
        } catch (SftpException | IOException e) {
            System.out.println("下载文件失败");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 删除SFTP服务器上的文件。
     *
     * @param filePath 文件的绝对路径
     */
    public boolean deleteFile(String filePath) {
        try {
            String dirPath = filePath.substring(0, filePath.lastIndexOf('/'));
            String fileName = filePath.substring(filePath.lastIndexOf('/') + 1);

            sftpChannel.cd(dirPath);
            sftpChannel.rm(fileName);
            return true;
        } catch (SftpException e) {
            System.out.println("删除文件失败");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 在SFTP服务器上创建目录。
     *
     * @param remotePath 待创建文件夹的完整路径
     * @return true 表示成功，false 表示失败
     */
    public boolean createDirectory(String remotePath) {
        try {
            if (remotePath.isEmpty()) {
                return true; // 空路径不需要创建
            }

            String[] pathSegments = remotePath.split("/");
            StringBuilder currentPath = new StringBuilder("/");

            for (String segment : pathSegments) {
                if (!segment.isEmpty()) {
                    currentPath.append(segment).append("/");
                    try {
                        sftpChannel.cd(currentPath.toString());
                    } catch (SftpException e) {
                        // 目录不存在，尝试创建
                        try {
                            sftpChannel.mkdir(currentPath.toString());
                        } catch (SftpException mkdirException) {
                            if (mkdirException.id == 3) { // Permission denied
                                System.err.println("[系统错误] 创建目录失败: 权限不足");
                                mkdirException.printStackTrace();
                                return false;
                            } else if (mkdirException.id == 2) { // No such file
                                System.err.println("[系统错误] 创建目录失败: 路径不存在");
                                mkdirException.printStackTrace();
                                return false;
                            } else {
                                System.err.println("[系统错误] 创建目录失败: " + mkdirException.getMessage());
                                mkdirException.printStackTrace();
                                return false;
                            }
                        }
                    }
                }
            }
            return true;
        } catch (Exception e) {
            System.err.println("[系统错误] 创建目录失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    /**
     * 删除SFTP服务器上的目录。
     *
     * @param remotePath 远程路径
     */
    public void deleteDirectory(String remotePath) {
        try {
            sftpChannel.rmdir(remotePath);
        } catch (SftpException e) {
            throw new RuntimeException("删除目录失败", e);
        }
    }

    /**
     * 断开SFTP连接。
     */
    public void disconnect() {
        if (sftpChannel != null && sftpChannel.isConnected()) {
            sftpChannel.disconnect();
        }
        if (session != null && session.isConnected()) {
            session.disconnect();
        }
    }
}
