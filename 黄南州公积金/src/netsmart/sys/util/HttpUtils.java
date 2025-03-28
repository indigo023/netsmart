package netsmart.sys.util;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;

import javax.net.ssl.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.UUID;

public class HttpUtils {
    public static String CONTENT_TYPE_FORM_URLENCODED = "x-www-form-urlencoded";

    public static String CONTENT_TYPE_FORM_DATA = "multipart/form-data";

    public static String CONTENT_TYPE_TEXT_PLAIN = "text/plain";

    private static String CHARSET = "UTF-8";

    private static URLConnection getURLConnection(String addr) {
        try {
            URLConnection conn = (new URL(addr)).openConnection();
            if (addr.startsWith("https:")) {
                SSLContext sc = SSLContext.getInstance("SSL");
                sc.init(null, new TrustManager[] { new X509TrustManager() {
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}

                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}

                    public X509Certificate[] getAcceptedIssuers() {
                        return null;
                    }
                },   }, new SecureRandom());
                SSLSocketFactory sslSocketFactory = sc.getSocketFactory();
                HttpsURLConnection.setDefaultSSLSocketFactory(sslSocketFactory);
                HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {
                    public boolean verify(String hostname, SSLSession session) {
                        return true;
                    }
                });
                ((HttpsURLConnection)conn).setSSLSocketFactory(sslSocketFactory);
            }
            return conn;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (KeyManagementException e) {
            e.printStackTrace();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static byte[] sendGet(String addr, Map<String, String> basicParams) {
        StringBuffer sb = new StringBuffer();
        if (basicParams != null)
            for (String key : basicParams.keySet())
                sb.append("&" + key + "=" + (String)basicParams.get(key));
        return sendRequest(addr, sb.toString().getBytes(), "GET", CONTENT_TYPE_FORM_URLENCODED);
    }

    public static String sendGetString(String addr, Map<String, String> basicParams) {
        byte[] sendGet = sendGet(addr, basicParams);
        try {
            return new String(sendGet, CHARSET);
        } catch (UnsupportedEncodingException e) {
            return "响应内容通过【" + CHARSET + "】解码失败，建议直接获取字节形式后再自行解码";
        }
    }

    public static byte[] sendPost(String addr, Map<String, String> basicParams) {
        StringBuffer sb = new StringBuffer();
        if (basicParams != null)
            for (String key : basicParams.keySet())
                sb.append("&" + key + "=" + (String)basicParams.get(key));
        return sendRequest(addr, sb.toString().getBytes(), "POST", CONTENT_TYPE_FORM_URLENCODED);
    }

    public static byte[] sendPost(String addr, Map<String, String> basicParams, Map<String, File> fileParams) {
        String boundary = UUID.randomUUID().toString();
        String prefix = "--", line_end = "\r\n";
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            StringBuffer sb = new StringBuffer();
            if (basicParams != null) {
                for (String key : basicParams.keySet()) {
                    sb.append("--" + boundary + "\r\n");
                    sb.append("Content-Disposition: form-data; name=\"" + key + "\"" + "\r\n");
                    sb.append("\r\n");
                    sb.append(basicParams.get(key));
                    sb.append("\r\n");
                }
                out.write(sb.toString().getBytes());
            }
            if (fileParams != null)
                for (String key : fileParams.keySet()) {
                    sb = new StringBuffer();
                    sb.append("--" + boundary + "\r\n");
                    sb.append("Content-Disposition: form-data; name=\"" + key + "\"; filename=\"" + ((File)fileParams.get(key)).getName() + "\"" + "\r\n");
                    sb.append("Content-Type: application/octet-stream; charset=" + CHARSET + "\r\n");
                    sb.append("\r\n");
                    out.write(sb.toString().getBytes());
                    out.write(FileUtils.readFileToByteArray(fileParams.get(key)));
                    out.write("\r\n".getBytes());
                }
            out.write(("--" + boundary + "--" + "\r\n").getBytes());
            String contentType = String.valueOf(CONTENT_TYPE_FORM_DATA) + ";boundary=" + boundary;
            return sendRequest(addr, out.toByteArray(), "POST", contentType);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static byte[] sendPost(String addr, String jsonData) {
        byte[] data = null;
        if (StringUtils.isNotBlank(jsonData))
            data = jsonData.getBytes();
        return sendRequest(addr, data, "POST", CONTENT_TYPE_TEXT_PLAIN);
    }

    public static String sendPostString(String addr, Map<String, String> basicParams) {
        byte[] sendPost = sendPost(addr, basicParams);
        try {
            return new String(sendPost, CHARSET);
        } catch (UnsupportedEncodingException e) {
            return "响应内容通过【" + CHARSET + "】解码失败，建议直接获取字节形式后再自行解码";
        }
    }

    public static String sendPostString(String addr, Map<String, String> basicParams, Map<String, File> fileParams) {
        byte[] sendPost = sendPost(addr, basicParams, fileParams);
        try {
            return new String(sendPost, CHARSET);
        } catch (UnsupportedEncodingException e) {
            return "响应内容通过【" + CHARSET + "】解码失败，建议直接获取字节形式后再自行解码";
        }
    }

    public static String sendPostString(String addr, String jsonData) {
        byte[] sendPost = sendPost(addr, jsonData);
        try {
            return new String(sendPost, CHARSET);
        } catch (UnsupportedEncodingException e) {
            return "响应内容通过【" + CHARSET + "】解码失败，建议直接获取字节形式后再自行解码";
        }
    }

    private static byte[] sendRequest(String addr, byte[] data, String method, String contentType) {
        URLConnection conn = getURLConnection(addr);
        if (conn == null)
            return null;
        BufferedReader in = null;
        try {
            if (conn instanceof HttpURLConnection && StringUtils.isNotBlank(method))
                ((HttpURLConnection)conn).setRequestMethod(method.toUpperCase());
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setUseCaches(false);
            conn.setReadTimeout(20000);
            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("Content-Type", contentType);
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            conn.connect();
            if (data != null) {
                DataOutputStream out = new DataOutputStream(conn.getOutputStream());
                out.write(data);
                out.flush();
                out.close();
            }
            InputStream res = conn.getInputStream();
            System.out.println("res.available()=====" + res.available());
            byte[] t = IOUtils.toByteArray(res);
            System.out.println("t.length====" + t.length);
            IOUtils.read(res, t);
            res.close();
            if (conn instanceof HttpURLConnection) {
                ((HttpURLConnection)conn).disconnect();
            } else if (conn instanceof HttpsURLConnection) {
                ((HttpsURLConnection)conn).disconnect();
            }
            return t;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (in != null)
                    in.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}
