package netsmart.shanghai.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

public class FileBase64Utils {

    /**
     * 将文件转换为 Base64 编码的字符串。
     *
     * @param filePath 文件路径
     * @return Base64 编码的字符串
     */
    public static String fileToBase64(String filePath) {
        try {
            Path path = Paths.get(filePath);
            byte[] fileContent = Files.readAllBytes(path);
            return Base64.getEncoder().encodeToString(fileContent);
        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + filePath, e);
        }
    }

    /**
     * 将 Base64 编码的字符串转换为文件。
     *
     * @param base64Str Base64 编码的字符串
     * @param outputFilePath 输出文件的路径
     */
    public static void base64ToFile(String base64Str, String outputFilePath) {
        byte[] decodedBytes = Base64.getDecoder().decode(base64Str);
        Path path = Paths.get(outputFilePath);
        try {
            Files.write(path, decodedBytes);
        } catch (IOException e) {
            throw new RuntimeException("Error writing file: " + outputFilePath, e);
        }
    }


}
