package AI稽核;

import basic.BasicJsonUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class FenLeiTest {
    private static final String TARGET_URL = "http://59.172.93.178:11091/lab/ocr/predict/ticket";
    private static final String ROOT_PATH = "H:\\北京网智易通\\AI稽核\\OCR图片\\通用\\身份证30";

    public static void main(String[] args) throws IOException {
        ExecutorService executor = Executors.newFixedThreadPool(10);

        processFiles(Paths.get(ROOT_PATH), executor);

        // 在完成所有文件处理后关闭线程池
        executor.shutdown();
        try {
            if (executor.awaitTermination(1, TimeUnit.HOURS)) {
                System.out.println("所有文件处理完成！");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static void processFiles(Path rootPath, ExecutorService executor) throws IOException {
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(rootPath)) {
            for (Path path : stream) {
                if (Files.isDirectory(path)) {
                    processFiles(path, executor); // 递归处理子目录
                } else {
                    executor.execute(() -> {
                        try {
                            processSingleFile(path);
                        } catch (Exception e) {
                            // 处理异常
                            e.printStackTrace();
                        }
                    });
                }
            }
        }
    }


    private static void processSingleFile(Path filePath) {
        try {
            byte[] fileContent = Files.readAllBytes(filePath);
            String base64Data = Base64.getEncoder().encodeToString(fileContent);
            sendPostRequest(base64Data, filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void sendPostRequest(String base64Data, Path filePath) {
        try {
            URL url = new URL(TARGET_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            Map<String, Object> map = new HashMap<>();
            map.put("image", base64Data);
            map.put("scene", "classify_online_FL");
            String jsonPayload = BasicJsonUtil.getJsonFromMap(map);


            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            String responseBody = readResponse(conn); // 新增响应内容读取
// 需添加依赖：com.fasterxml.jackson.core:jackson-databind
            ObjectMapper mapper = new ObjectMapper();

// 1. String转JSON对象
            JsonNode jsonNode = mapper.readTree(responseBody);
            System.out.printf("响应码: %d | 模板代码: %s | 文件路径: %s%n",
                    responseCode, jsonNode.get("data").get("class"), filePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 新增响应内容读取方法
    private static String readResponse(HttpURLConnection conn) {
        try {
            InputStream inputStream = conn.getResponseCode() < 400
                    ? conn.getInputStream()
                    : conn.getErrorStream();

            if (inputStream == null) return "[No Response Body]";

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString().trim();
            }
        } catch (IOException e) {
            return "[Failed to read response: " + e.getMessage() + "]";
        }
    }
}
