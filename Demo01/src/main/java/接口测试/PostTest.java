package 接口测试;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PostTest {
    private static final String TARGET_URL = "http://192.168.20.96/sword/archive/getClassification";
//    private static final String ROOT_PATH = "H:\\北京网智易通\\AI稽核\\OCR图片\\通用\\身份证30";

    public static void main(String[] args) throws IOException {
        String token = sendPostRequestToken("{\n" +
                "  \"appId\": \"dzdatest\",\n" +
                "  \"userCode\": \"admin\"\n" +
                "}");

        if (token == null || "null".equalsIgnoreCase(token)) {
            System.out.println("token为空");
            return;
        }
        token = token.replaceAll("\"", "");
        System.out.println("token = " + token);

        // 创建固定大小的线程池（3个线程）
        ExecutorService executor = Executors.newFixedThreadPool(5);

        // 提交多个 Runnable 任务（Lambda 表达式）
        for (int i = 0; i < 200; i++) {
            String json = "{\n" +
                    "  \"systemCode\": \"YWXT\"\n" +
                    "}";

            final int taskId = i + 1;
            final String finalToken = token;
            executor.submit(() -> {
                sendPostRequest(json, finalToken);
                System.out.println("任务 " + taskId + " 开始执行，线程：" + Thread.currentThread().getName());
//                try {
//
//                    Thread.sleep(1000);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
                System.out.println("任务 " + taskId + " 执行完毕");
            });
        }

        executor.shutdown(); // 关闭线程池（不再接受新任务，等待现有任务完成）
        System.out.println("所有任务已提交，主线程继续执行...");

    }


    private static void sendPostRequest(String base64Data, String token) {
        try {
            URL url = new URL(TARGET_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.addRequestProperty("nsauthorization", token);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = base64Data.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            String responseBody = readResponse(conn); // 新增响应内容读取
//            System.out.println("responseBody = " + responseBody);
// 需添加依赖：com.fasterxml.jackson.core:jackson-databind
            ObjectMapper mapper = new ObjectMapper();

// 1. String转JSON对象
            JsonNode jsonNode = mapper.readTree(responseBody);
            System.out.printf("响应码: %d | data: %s%n", responseCode, jsonNode.get("data").size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static String sendPostRequestToken(String base64Data) {
        try {
            URL url = new URL("http://192.168.20.96/sword/call/getAppToken");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = base64Data.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            String responseBody = readResponse(conn); // 新增响应内容读取
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(responseBody);
            if (jsonNode.get("data") != null) {
                return String.valueOf(jsonNode.get("data").get("tokenValue"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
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
