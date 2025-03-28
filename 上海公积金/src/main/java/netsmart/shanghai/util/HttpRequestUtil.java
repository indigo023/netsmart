package netsmart.shanghai.util;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class HttpRequestUtil {

    public static String doPost(String url, Map<String, String> paramMap, Map<String, String> headers) {
        try {
            // 创建URL对象
            URL urlObj = new URL(url);
            // 打开连接
            HttpURLConnection connection = (HttpURLConnection) urlObj.openConnection();
            // 设置请求方法为POST
            connection.setRequestMethod("POST");
            // 允许输出
            connection.setDoOutput(true);
            // 设置请求头，包括Content-Type为application/json
            connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            // 如果有额外的headers，添加它们
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    connection.setRequestProperty(entry.getKey(), entry.getValue());
                }
            }

            // 将参数转换为JSON字符串
            StringBuilder jsonParam = new StringBuilder();
            if (paramMap != null && !paramMap.isEmpty()) {
                jsonParam.append("{");
                boolean first = true;
                for (Map.Entry<String, String> entry : paramMap.entrySet()) {
                    if (!first) {
                        jsonParam.append(",");
                    }
                    jsonParam.append("\"").append(entry.getKey()).append("\":\"")
                            .append(entry.getValue()).append("\"");
                    first = false;
                }
                jsonParam.append("}");
            }
            System.out.println("jsonParam = " + jsonParam);

            // 写入请求体
            try (OutputStream os = connection.getOutputStream()) {
                os.write(jsonParam.toString().getBytes(StandardCharsets.UTF_8));
            }

            // 获取响应码，200表示成功
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // 如果需要读取响应，可以在这里处理
                return readResponse(connection.getInputStream());
//                return "Request successful";
            } else {
                // 返回错误信息或者读取错误流
                return "Request failed with response code: " + responseCode;
            }
        } catch (Exception e) {
            // 处理异常
            return "An error occurred: " + e.getMessage();
        }
    }

    // 用于读取响应的辅助方法，这里仅作为示例，实际应用中可能需要更复杂的处理
    private static String readResponse(java.io.InputStream is) throws Exception {
        byte[] buffer = new byte[1024];
        int length;
        StringBuilder sb = new StringBuilder();
        while ((length = is.read(buffer)) != -1) {
            sb.append(new String(buffer, 0, length, StandardCharsets.UTF_8));
        }
        return sb.toString();
    }
}
