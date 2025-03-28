package etl;

import basic.BasicFileUtil;
import basic.BasicFtpUtil;

public class ftpTest {
    public static void main(String[] args) {
        BasicFtpUtil util= new BasicFtpUtil();
        if (util.loginFtp("127.0.0.1", 21, "indigoes", "123456")){
            System.out.println(1);
            String path =BasicFileUtil.getMakeStandardFilePath("", "excel.zip");
            System.out.println("path = " + path);
            System.out.println(util.getFile(path, "G:\\桌面\\pdfPath\\123.zip"));
            System.out.println(util.getMessage());
        }else {
            System.out.println(util.getMessage());
        }
        util.logoutFtp();


        /*String server = "127.0.0.1";
        int port = 21;
        String username = "indigoes";
        String password = "123456";
        String remoteFilePath = "H:\\excel.zip";
        String localFilePath = "H:\\123.zip";

        FTPClient ftpClient = new FTPClient();
        try {
            ftpClient.connect(server, port);
            ftpClient.login(username, password);
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

            FileOutputStream fos = new FileOutputStream(localFilePath);
            ftpClient.retrieveFile(remoteFilePath, fos);
            fos.close();

            System.out.println("文件下载成功！");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.logout();
                    ftpClient.disconnect();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }*/








    }

    public static String downloadFileByFtp(String imgpath, String imgName, String filePath, BasicFtpUtil ftp)
    {
        boolean putFile = false;

        System.out.println("源文件：" + imgpath + imgName + "    目标文件：" + BasicFileUtil.getMakeFilePath(filePath, imgName));
        putFile = ftp.getFile(imgpath + imgName, BasicFileUtil.getMakeFilePath(filePath, imgName));
        System.out.println(putFile + "  " + ftp.getMessage());

        if (putFile)
        {
            String download = BasicFileUtil.getMakeFilePath(filePath, imgName);


        }
        else
        {
            System.out.println();
        }

        return "";
    }
}
