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

        // 创建固定大小的线程池（3个线程）
        ExecutorService executor = Executors.newFixedThreadPool(3);

        // 提交多个 Runnable 任务（Lambda 表达式）
        for (int i = 0; i < 5; i++) {
            String json = "{\n" +
                    "  \"systemCode\": \"YWXT\"\n" +
                    "}";

            final int taskId = i + 1;
            executor.submit(() -> {
                sendPostRequest(json);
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


    private static void sendPostRequest(String base64Data) {
        try {
            URL url = new URL(TARGET_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.addRequestProperty("nsauthorization", "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzd29yZCI6IjRiZWU4ZjE1MDZhZThlOTMzMmNjMTRiYzI1MTI0Nzk1ZDliYTkwNTg0ZWQwZDljMzZjOTcyNDZmMzBjYzI0YzljZGNkYjllMTY3NDM2M2UzOTQ1ZWZhNjFiNzVhYWNkOTI3Zjk5MDExNzhkNzlmMTYwNWE2MjM0M2ZkYTZhODQyYmRkOGI5MzAzMGNhMzlkNzYyYzc2MWQ5NmU0MTUzMGE1OTkyM2ZkMTc3YmNkMzZmZTZkYmYwZTA0MTQxZDkyYmQyOTMwYWVkNzAwYTRhNzFiZTg3NmQ2MmQ3ZTk5MTkyZGNkZGMzOWQ1OWM3MDQ1NWUzZmMzNjg2NTUwMzlhZjA1NjU1YzVjMjEzZDUzYmE0ZTNhY2JmYWU1ZWRlN2IzM2RiYWUwYmM1M2Q0ZGE3N2IxOWUwOGJkZjJiZDNjZjVmZWUyYzI0NTk0YWQyNTk5ZDdkNjBmNTRkZDdjNmY1NmJkZGY5YzFlZWM4YWYwZmI5YmZjMmEwMGVmOWU5MGMxZjJiYTIxZjI2NjFhNzllMDJkZWUzNzkxNmUxZWMyNzhhMWIyMDY4NDk3YmYwYzk2MjUyNjMwZTEzYmM1MTY4MjRmODVjNmRkMGZiMmM2NTI5YzY4M2I4NWMzODdiZTk1NjA4ZWQ5OTIxYTc5YWM4NTgyMjFkY2FiM2VkMjY4OWI1IiwiZXhwIjoxNzQ3NzI4NjYzLCJpYXQiOjE3NDc3MjUwNjN9.YkaQAdUZ3bdfk11JG-2bszvFQQTtUsUdVhQJ2XXUn3s");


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
            System.out.printf("响应码: %d | data: %s%n",
                    responseCode, jsonNode.get("data").size());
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
