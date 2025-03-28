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
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Http/Https请求工具
 *
 * @author LiuXin
 * HttpUtil
 * 2020年12月27日
 */
public class HttpUtils {

	/**
	 * x-www-form-urlencoded
	 */
	public static String CONTENT_TYPE_FORM_URLENCODED = "x-www-form-urlencoded";

	/**
	 * multipart/form-data
	 */
	public static String CONTENT_TYPE_FORM_DATA = "multipart/form-data";

	/**
	 * text/plain
	 */
	public static String CONTENT_TYPE_TEXT_PLAIN = "text/plain";

	private static String CHARSET = "UTF-8";

	private static URLConnection getURLConnection(String addr) {
		try {
			URLConnection conn = new URL(addr).openConnection();
			if (addr.startsWith("https:")) {
				SSLContext sc = SSLContext.getInstance("SSL");
				sc.init(null, new TrustManager[] { new X509TrustManager() {

					public X509Certificate[] getAcceptedIssuers() {
						return null;
					}

					public void checkClientTrusted(X509Certificate[] certs, String authType) {
					}

					public void checkServerTrusted(X509Certificate[] certs, String authType) {
					}
				} }, new java.security.SecureRandom());
				SSLSocketFactory sslSocketFactory = sc.getSocketFactory();
				HttpsURLConnection.setDefaultSSLSocketFactory(sslSocketFactory);
				HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {

					public boolean verify(String hostname, SSLSession session) {
						return true;
					}
				});
				((HttpsURLConnection) conn).setSSLSocketFactory(sslSocketFactory);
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

	private static byte[] sendRequest(String addr, byte[] data, String method, String contentType) {
		URLConnection conn = getURLConnection(addr);
		if (conn == null) {
			return null;
		}
		BufferedReader in = null;
		try {
			if (conn instanceof HttpURLConnection && StringUtils.isNotBlank(method)) {
				((HttpURLConnection) conn).setRequestMethod(method.toUpperCase());
			}
			conn.setDoInput(true);
			conn.setDoOutput(true);
			conn.setUseCaches(false);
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
//			InputStream res = conn.getInputStream();
//			byte[] t = new byte[res.available()];
//			IOUtils.read(res, t);
//			res.close();
//
//			if (conn instanceof HttpURLConnection) {
//				((HttpURLConnection) conn).disconnect();
//			}
//			else if (conn instanceof HttpsURLConnection)
//			{
//				((HttpsURLConnection) conn).disconnect();
//			}
//
//			return t;
			return IOUtils.toByteArray(conn.getInputStream());
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (in != null) {
					in.close();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	/**
	 * GET请求
	 *
	 * @param addr 请求地址
	 * @param basicParams 键值对数据
	 * @return
	 */
	public static byte[] sendGet(String addr, Map<String, String> basicParams) {
		StringBuffer sb = new StringBuffer();
		if (basicParams != null) {
			for (String key : basicParams.keySet()) {
				sb.append("&" + key + "=" + basicParams.get(key));
			}
		}
		return sendRequest(addr, sb.toString().getBytes(), "GET", HttpUtils.CONTENT_TYPE_FORM_URLENCODED);
	}

	public static String sendGetString(String addr, Map<String, String> basicParams) {
		byte[] sendGet = sendGet(addr, basicParams);
		try {
			return new String(sendGet, CHARSET);
		} catch (UnsupportedEncodingException e) {
			return "响应内容通过【" + CHARSET + "】解码失败，建议直接获取字节形式后再自行解码";
		}
	}

	/**
	 * POST请求
	 *
	 * @param addr 请求地址
	 * @param basicParams 键值对数据
	 * @return
	 */
	public static byte[] sendPost(String addr, Map<String, String> basicParams) {
		StringBuffer sb = new StringBuffer();
		if (basicParams != null) {
			for (String key : basicParams.keySet()) {
				sb.append("&" + key + "=" + basicParams.get(key));
			}
		}
		return sendRequest(addr, sb.toString().getBytes(), "POST", HttpUtils.CONTENT_TYPE_FORM_URLENCODED);
	}

	public static String sendPostString(String addr, Map<String, String> basicParams) {
		byte[] sendPost = sendPost(addr, basicParams);
		try {
			return new String(sendPost, CHARSET);
		} catch (UnsupportedEncodingException e) {
			return "响应内容通过【" + CHARSET + "】解码失败，建议直接获取字节形式后再自行解码";
		}
	}

	/**
	 * POST请求
	 *
	 * @param addr 请求地址
	 * @param jsonData JSON格式字符串数据
	 * @return
	 */
	public static byte[] sendPost(String addr, String jsonData) {
		byte[] data = null;
		if (StringUtils.isNotBlank(jsonData)) {
			data = jsonData.getBytes();
		}
		return sendRequest(addr, data, "POST", HttpUtils.CONTENT_TYPE_TEXT_PLAIN);
	}

	public static String sendPostString(String addr, String jsonData) {
		byte[] sendPost = sendPost(addr, jsonData);
		try {
			return new String(sendPost, CHARSET);
		} catch (UnsupportedEncodingException e) {
			return "响应内容通过【" + CHARSET + "】解码失败，建议直接获取字节形式后再自行解码";
		}
	}

	/**
	 * POST请求上传文件
	 *
	 * @param addr 请求地址
	 * @param basicParams 键值对普通数据
	 * @param fileParams 键值对文件数据
	 * @return
	 */
	public static byte[] sendPost(String addr, Map<String, String> basicParams, Map<String, File> fileParams) {
		// 边界标识  随机生成
		final String boundary = UUID.randomUUID().toString();
		final String prefix = "--", line_end = "\r\n";
		try {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			StringBuffer sb = new StringBuffer();
			if (basicParams != null) {
				for (String key : basicParams.keySet()) {
					sb.append(prefix + boundary + line_end);
					sb.append("Content-Disposition: form-data; name=\"" + key + "\"" + line_end);
					sb.append(line_end);
					sb.append(basicParams.get(key));
					sb.append(line_end);
				}
				out.write(sb.toString().getBytes());
			}
			if (fileParams != null) {
				for (String key : fileParams.keySet()) {
					sb = new StringBuffer();
					sb.append(prefix + boundary + line_end);
					sb.append("Content-Disposition: form-data; name=\"" + key + "\"; filename=\"" + fileParams.get(key).getName() + "\"" + line_end);
					sb.append("Content-Type: application/octet-stream; charset=" + CHARSET + line_end);
					sb.append(line_end);
					out.write(sb.toString().getBytes());
					out.write(FileUtils.readFileToByteArray(fileParams.get(key)));
					out.write(line_end.getBytes());
				}
			}
			out.write((prefix + boundary + prefix + line_end).getBytes());
			String contentType = HttpUtils.CONTENT_TYPE_FORM_DATA + ";boundary=" + boundary;
			return sendRequest(addr, out.toByteArray(), "POST", contentType);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static String sendPostString(String addr, Map<String, String> basicParams, Map<String, File> fileParams) {
		byte[] sendPost = sendPost(addr, basicParams, fileParams);
		try {
			return new String(sendPost, CHARSET);
		} catch (UnsupportedEncodingException e) {
			return "响应内容通过【" + CHARSET + "】解码失败，建议直接获取字节形式后再自行解码";
		}
	}

	public static String sendForm(String path, Map<String ,Object> params, Map<String, String> header){
		URL u = null;
		HttpURLConnection con = null;
		// 构建请求参数
		StringBuffer sb = new StringBuffer();
		if (params != null) {
			for (Map.Entry<String, Object> e : params.entrySet()) {
				sb.append(e.getKey());
				sb.append("=");
				sb.append(e.getValue());
				sb.append("&");
			}
			//去掉最后一个&
			sb.substring(0, sb.length() - 1);
		}
		// 尝试发送请求
		try {
			u = new URL(path);
			con = (HttpURLConnection) u.openConnection();
			con.setRequestMethod("POST");
			con.setDoOutput(true);
			con.setDoInput(true);
			con.setUseCaches(false);
			con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
			for (String key : header.keySet()) {
				con.setRequestProperty(key, header.get(key));
			}
			OutputStreamWriter osw = new OutputStreamWriter(con.getOutputStream(), "UTF-8");
			osw.write(sb.toString());
			osw.flush();
			osw.close();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (con != null) {
				con.disconnect();
			}
		}

		// 读取返回内容
		StringBuffer buffer = new StringBuffer();
		try {
			//一定要有返回值，否则无法把请求发送给server端。
			BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
			String temp;
			while ((temp = br.readLine()) != null) {
				buffer.append(temp);
				buffer.append("\n");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return buffer.toString();
	}

	public static String sendForm(String path, Map<String ,Object> params) {
		return sendForm(path, params, new HashMap<String, String>());
	}
}
