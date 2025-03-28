package util;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class FileToBase64 {
    public static String encodeBase64File(String path) throws Exception {
        File file = new File(path);
        FileInputStream inputFile = new FileInputStream(file);
        byte[] buffer = new byte[(int)file.length()];
        inputFile.read(buffer);
        inputFile.close();
        return (new BASE64Encoder()).encode(buffer);
    }

    public static void decoderBase64File(String base64Code, String targetPath) throws Exception {
        byte[] buffer = (new BASE64Decoder()).decodeBuffer(base64Code);
        FileOutputStream out = new FileOutputStream(targetPath);
        out.write(buffer);
        out.close();
    }

    public static void toFile(String base64Code, String targetPath) throws Exception {
        byte[] buffer = base64Code.getBytes();
        FileOutputStream out = new FileOutputStream(targetPath);
        out.write(buffer);
        out.close();
    }

    public static void main(String[] args) {
        try {
            String base64Code = encodeBase64File("E:\\捕获.png");
            System.out.println(base64Code);
            decoderBase64File(base64Code, "F:\\捕获1.png");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
