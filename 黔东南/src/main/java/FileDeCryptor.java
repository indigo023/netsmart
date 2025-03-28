import basic.BasicFileUtil;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class FileDeCryptor {

    private static final byte[] keyBytes = new byte[]{17, 34, 79, 88, -120, 16, 64, 56, 40, 37, 121, 81, -53, -35, 85, 102, 119, 41, 116, -104, 48, 64, 54, -30};

    private static final String eName = "DESede";

    public static void main(String[] args) {
        String filePath = "E:\\桌面\\img\\1729820626201.jpg";
        String newFilePath = "E:\\桌面\\img\\123\\1729820626201.jpg";
        FileDeCryptor deCryptor = new FileDeCryptor();

        try {
            deCryptor.decryptFile(filePath, newFilePath);
        } catch (Exception e) {
            System.err.println("解密异常");
            e.printStackTrace();
        }
    }

    public void decryptFile(String filePath, String newFilePath) {
        File file = new File(filePath);
        if (file.exists()) {
            getJmFile(file, filePath);
            if (BasicFileUtil.isExistFile(newFilePath)) {
                System.out.println("解密完成: " + newFilePath);
            } else {
                System.out.println("解密失败");
            }
        } else {
            System.out.println("文件不存在!");
        }
    }

    public void getJmFile(File file, String filePath) {
        try {
            String fileName = file.getName();
            ByteArrayOutputStream swapStream = new ByteArrayOutputStream();
            FileInputStream is1 = new FileInputStream(file);
            byte[] buffer = new byte[1024];

            int rc;
            while ((rc = is1.read(buffer, 0, 1024)) > 0) {
                swapStream.write(buffer, 0, rc);
            }

            byte[] data = swapStream.toByteArray();
            byte[] data2 = getDnc(data, keyBytes);
            createFile(fileName, data2, filePath);
            swapStream.close();
            is1.close();
        } catch (Exception var12) {
            var12.printStackTrace();
        }
    }

    public byte[] getDnc(byte[] bt, byte[] sKeyName) {
        SecretKey desKey = new SecretKeySpec(sKeyName, eName);
        return DesDec(bt, desKey);
    }

    public byte[] DesDec(byte[] bt, SecretKey key) {
        byte[] pText = null;

        try {
            Cipher cp = Cipher.getInstance(eName);
            cp.init(Cipher.DECRYPT_MODE, key);
            pText = cp.doFinal(bt);
        } catch (Exception var6) {
            var6.printStackTrace();
        }

        return pText;
    }

    public void createFile(String fileName, byte[] content, String filePath) {
        try {
            String drive = BasicFileUtil.getFileParent(filePath);
            System.out.println("drive = " + drive);
            String newPath = drive + File.separatorChar + "123" + File.separatorChar + fileName;

            File file = new File(newPath.substring(0, newPath.lastIndexOf("\\")));
            if (!file.exists()) {
                file.mkdirs();
            }

            FileOutputStream out = new FileOutputStream(newPath);
            out.write(content);
            out.close();
        } catch (Exception var7) {
            var7.printStackTrace();
        }
    }

}
