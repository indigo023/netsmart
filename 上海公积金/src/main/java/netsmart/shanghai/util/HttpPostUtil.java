package netsmart.shanghai.util;

import basic.BasicFileUtil;
import org.springframework.util.ObjectUtils;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HttpPostUtil {
    private static final String PROTOCOL = "TLS";

    /**
     * 生产环境新增
     */
    static {
        try {
            // 创建一个信任所有证书的TrustManager
            TrustManager[] trustManagers = new TrustManager[] { new TrustAllX509() };

            // 创建一个允许所有主机名的HostnameVerifier
            SSLContext sslContext = SSLContext.getInstance(PROTOCOL);
            sslContext.init(null, trustManagers, new SecureRandom());

            // 设置默认的SSLSocketFactory
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new RuntimeException("Failed to initialize the custom SSL context", e);
        }
    }

    public static String getRootTempPath() {
        String classpath = HttpPostUtil.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");
    }


    public static void writeTxt(String str, String txtPath) {
        String content;
        content = str;

        try {
            List<String> lines = Collections.singletonList(content);
            Path filePath = Paths.get(txtPath);
            Files.write(filePath, lines, StandardCharsets.UTF_8);
            System.out.println("文本已成功写入到文件中！");
        } catch (IOException e) {
            System.err.println("写入文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static String sendFilePost(String urlStr, File file) {
        StringBuilder response = new StringBuilder();
        try {
            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // 设置请求方法为POST
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setDoInput(true);

            // 设置超时时间
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            // 设置请求头
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=----WebKitFormBoundary7MA4YWxkTrZu0gW");

            // 创建边界字符串
            String boundary = "----WebKitFormBoundary7MA4YWxkTrZu0gW";
            String CRLF = "\r\n";

            // 使用DataOutputStream来发送数据
            try (DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream())) {
                // 开始发送文件部分
                outputStream.writeBytes("--" + boundary + CRLF);
                outputStream.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"" + file.getName() + "\"" + CRLF);
                outputStream.writeBytes("Content-Type: application/octet-stream" + CRLF);
                outputStream.writeBytes(CRLF);

                // 将文件内容写入输出流
                try (BufferedInputStream fileInput = new BufferedInputStream(new FileInputStream(file))) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fileInput.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                }

                // 结束文件部分
                outputStream.writeBytes(CRLF);
                outputStream.writeBytes("--" + boundary + "--" + CRLF);

                // 刷新数据到服务器
                outputStream.flush();
            }

            // 检查响应码
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // 读取服务器响应
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                }
            } else {
                // 处理非200响应的情况
                System.out.println("请求失败，响应代码:  " + responseCode);
            }
        } catch (Exception e) {
            // 异常处理，可能需要更详细的日志记录或通知机制
            System.out.println("请求错误: " + e.getMessage());
            e.printStackTrace();
        }
        return response.toString();
    }

    /**
     * 发送 HTTPS POST 请求
     *
     * @param urlStr    目标 URL
     * @param jsonInput JSON 输入字符串
     * @return 响应字符串
     * @throws Exception 异常
     */
    public static String sendHttpsPostRequest(String urlStr, String jsonInput) {

        StringBuilder response = new StringBuilder();
        try {
            URL url = new URL(urlStr);
            HttpsURLConnection con = (HttpsURLConnection) url.openConnection();

            // 设置请求方法为POST
            con.setRequestMethod("POST");

            // 添加请求头
            con.setRequestProperty("User-Agent", "Mozilla/5.0");
            con.setRequestProperty("Accept-Language", "en-US,en;q=0.5");
            con.setRequestProperty("Content-Type", "application/json; utf-8");

            // 发送POST请求必须设置允许输出
            con.setDoOutput(true);

            // 获取连接的输出流
            if (jsonInput!=null) {
                OutputStream os = con.getOutputStream();
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }


            // 获取响应码
            int responseCode = con.getResponseCode();
            if (responseCode != 200) {
                throw new RuntimeException("Failed : HTTP error code : " + responseCode);
            }

            // 读取响应
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            response = new StringBuilder();
            String inputLine;

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
        } catch (IOException e) {
            // 异常处理，可能需要更详细的日志记录或通知机制
            System.out.println("请求错误: " + e.getMessage());
            e.printStackTrace();
        }

        return response.toString();
    }


    public static String sendPost(String urlStr, String param) {
        StringBuilder response = new StringBuilder();
        try {
            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // 设置请求方法为POST
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setDoInput(true);

            // 设置超时时间
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(30000);

            // 设置请求头
            connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            // 发送请求体数据
            if (!ObjectUtils.isEmpty(param)) {
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = param.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
            }

            // 检查响应码
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // 读取服务器响应
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                }
            } else {
                // 处理非200响应的情况
                System.out.println("请求失败，响应代码:  " + responseCode);
            }
        } catch (Exception e) {
            // 异常处理，可能需要更详细的日志记录或通知机制
            System.out.println("请求错误: " + e.getMessage());
            e.printStackTrace();
        }
        return response.toString();
    }

    public static String sendPostGJ(String urlStr, String param) {
        StringBuilder response = new StringBuilder();
        try {
            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // 设置请求方法为POST
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setDoInput(true);

            // 设置超时时间
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            // 设置请求头
            connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
//            connection.setRequestProperty("clientId", "capinfo111");//测试环境
            connection.setRequestProperty("clientId", "bjwzyt");//生产环境新增
            // 发送请求体数据
            if (!ObjectUtils.isEmpty(param)) {
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = param.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
            }

            // 检查响应码
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // 读取服务器响应
                try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                }
            } else {
                // 处理非200响应的情况
                System.out.println("请求失败，响应代码:  " + responseCode);
            }
        } catch (Exception e) {
            // 异常处理，可能需要更详细的日志记录或通知机制
            System.out.println("请求错误: " + e.getMessage());
            e.printStackTrace();
        }
        return response.toString();
    }


    /**
     * Map中key值转大写
     */
    public Map<String, String> toUppercaseMap(Map<String, String> map) {

        map = map.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toUpperCase(),
                        Map.Entry::getValue
                ));
        return map;
    }

    public static Map<String, String> getMapFromString(String input) {
        Map<String, String> map;


        try {
            // 去除字符串中的花括号和空格
            String cleanedInput = input.replace("{", "").replace("}", "").replace(" ", "").replace("\n", "");

            // 按逗号分割字符串
            String[] keyValuePairs = cleanedInput.split(",");

            // 创建一个HashMap来存储键值对
            map = new HashMap<>();

            // 遍历键值对数组，将每个键值对添加到map中
            for (String pair : keyValuePairs) {
                // 按等号分割键值对
                String[] entry = pair.split("=");

                // 检查数组长度，处理空值情况
                if (entry.length == 2) {
                    // 将键值对添加到map中
                    map.put(entry[0], entry[1]);
                } else if (entry.length == 1) {
                    // 将没有值的键值对添加到map中，值为空字符串
                    map.put(entry[0], "");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return map;
    }
}
