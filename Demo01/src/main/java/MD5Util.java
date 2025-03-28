import org.apache.commons.codec.digest.DigestUtils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5Util {

    public static String getFileMD5(File file) throws IOException, NoSuchAlgorithmException {
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        FileInputStream fis = new FileInputStream(file);
        BufferedInputStream bis = new BufferedInputStream(fis);
        byte[] buffer = new byte[1024];
        int len;
        while ((len = bis.read(buffer)) != -1) {
            md5.update(buffer, 0, len);
        }
        bis.close();
        fis.close();
        byte[] md5Bytes = md5.digest();
        StringBuilder md5StrBuilder = new StringBuilder();
        for (byte md5Byte : md5Bytes) {
            String hex = Integer.toHexString(md5Byte & 0xff);
            if (hex.length() == 1) {
                md5StrBuilder.append("0");
            }
            md5StrBuilder.append(hex);
        }
        return md5StrBuilder.toString();
    }


    public static void main(String[] args) throws IOException, NoSuchAlgorithmException {
        File file = new File("G:\\图片\\123465.jpg");
        File file1 = new File("G:\\图片\\123465 - 副本.jpg");
        String md52 = DigestUtils.md5Hex(new FileInputStream("G:\\图片\\123465.jpg"));
        System.out.println(md52);
        String md5 = getFileMD5(file);
        String md51 = getFileMD5(file1);
        System.out.println("MD5 of file " + file.getName() + " is: " + md5);
        System.out.println("MD5 of file " + file1.getName() + " is: " + md51);

    }
}