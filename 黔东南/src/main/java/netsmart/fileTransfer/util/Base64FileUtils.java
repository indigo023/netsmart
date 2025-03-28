package netsmart.fileTransfer.util;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

public class Base64FileUtils {

    /**
     * 将文件转换为Base64字符串
     *
     * @param filePath 文件路径
     * @return Base64字符串
     * @throws Exception 如果读取文件或编码过程中发生错误
     */
    public static String fileToBase64(String filePath) throws Exception {
        byte[] fileContent = Files.readAllBytes(Paths.get(filePath));
        return Base64.getEncoder().encodeToString(fileContent);
    }

    /**
     * 将Base64字符串转换为文件
     *
     * @param base64String Base64字符串
     * @param outputPath   输出文件路径
     * @throws Exception 如果解码或写入文件过程中发生错误
     */
    public static void base64ToFile(String base64String, String outputPath) throws Exception {
        byte[] fileContent = Base64.getDecoder().decode(base64String);
        Files.write(Paths.get(outputPath), fileContent);
    }

    public static void main(String[] args) {
        try {
            // 测试文件转Base64
            String filePath = "E:\\桌面\\12345.png";
            String base64String = fileToBase64(filePath);
            System.out.println("Base64 String: " + base64String);

            // 测试Base64转文件
            String outputPath = "E:\\桌面\\123456.png";
            base64ToFile(base64String, outputPath);
            System.out.println("File written to: " + outputPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
