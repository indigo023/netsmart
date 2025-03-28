//import java.io.ByteArrayOutputStream;
//import java.io.DataInputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.OutputStream;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.util.HashMap;
//import java.util.Map;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import weblogic.security.utils.SecurityUtils;
//
///**
// * 中华人民共和国结婚证 520112198812303234
//中华人民共和国离婚证 520203199005120873
//中华人民共和国居民身份证 522731197111272761
//居民户口簿 52212819940813005X
//营业执照 92520198MAAKB2DL3U
//
//"Accountld":"B5636E2121684E2E812DA19916B739DD"
//,"AccessToken":"6EEA5949171646E1AD779A715F54BD92"",
// * @author panhaopeng
// *
// */
//public class TestApi {
//
//	public TestApi() {}
//
//	//用户：块数据开发
//	private static String appkey="9c5c3c3c19af453a";//管理员分配的appkey，用于对数据进行加解密
//	private static String apiUrl = "http://59.215.11.129/api/public/api/GYSZWFWZXGYSZZKML_GXYY_ZWZX/jyzzcyztdmxzfw.json";//接口地址
//	private static String appid = "b5e9768dbbb44876aedf7892c8e1e3a4";//接口的appid 1c455cf4ec3a49b4b26d12f36d04be38 c265f6b072512418737daa087c0519ac
//	private static String sendId = "1000000011";//请求方标识，10位
//	private static String transportKey = "" ;//真实的传输密钥（用于加密） dfffe6be021c86aeacf209cef231b660
//	private static String verifyKey = "" ;//真实的验证密钥（用于验证）5c379dd90ad839b02a94476f4302fc52
//
//	public static void main(String[] args) {
////		TestApi.doPost() ;
//
//
//	}
//	/*
//	 * transportKey=dfffe6be021c86aeacf209cef231b660
//		verifyKey=5c379dd90ad839b02a94476f4302fc52
//	 */
//	public static void doPost() {
//		try {
//			TestApi testApi = new TestApi();
//			//组装请求参数
//			Map paramMap = new HashMap();
//			//paramMap.put("GMSFHM", "5201***5");
//			paramMap.put("UseFor","办理业务");
//			paramMap.put("CertificateNumber","");
//			paramMap.put("CertificateType","中华人民共和国结婚证");
//			paramMap.put("CertificateHolderType","");
//			paramMap.put("CertificateHolderCode","520112198812303234");
//			paramMap.put("AccessToken","6EEA5949171646E1AD779A715F54BD92");
//			paramMap.put("AccountId","B5636E2121684E2E812DA19916B739DD");
//
//
//			//组装请求消息体
//			Map bodyMap = new HashMap();
//			bodyMap.put("body", paramMap);
//			ObjectMapper mapper = new ObjectMapper();
//			String jsonBody =mapper.writeValueAsString(bodyMap);
//			System.out.println("加密前的body消息体："+jsonBody);
//
//			//获取用于加密body消息的传输密钥和验证密钥
//			//TestApi.transportKey = KeyOP.getRealTransportKey(KeyOP.getTransportTempKey_new(), TestApi.appkey) ;
//			//TestApi.verifyKey = KeyOP.getRealVerifyKey(KeyOP.getVerifyTempKey_new(), TestApi.appkey) ;
//
//			//加密body消息体
//			//String encryptBody = SecurityUtils.encrypt(TestApi.appkey, jsonBody) ;//静态密钥加密
//			String encryptBody = SecurityUtils.encrypt(jsonBody,TestApi.transportKey, TestApi.verifyKey) ;//动态密钥加密
//			System.out.println("加密后的body消息体："+encryptBody);
//
//			//组装请求数据
//			String jsonStr = testApi.packRequestData(encryptBody);
//			System.out.println("提交的查询报文："+jsonStr);
//
//			//请求接口
//			String result = testApi.post(jsonStr, apiUrl);
//			System.out.println("服务器返回的加密报文："+result);
//
//			//获取body消息体（密文）
//			Map resultRep = mapper.readValue(result, Map.class);
//			Map appResMap = (Map)resultRep.get("appRes");
//			System.out.println("解密前的body消息体:"+(String)appResMap.get("body"));
//
//			//解密body消息体
//			//String bodyStr = SecurityUtils.decrypt(TestApi.appkey,(String)appResMap.get("body")) ;//静态密钥解密
//			String bodyStr = SecurityUtils.decrypt((String)appResMap.get("body"),TestApi.transportKey, TestApi.verifyKey) ;//动态密钥解密
//			System.out.println("解密后的body消息体:"+bodyStr);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
//
//	/****
//	 * 组装请求数据
//	 * @return
//	 */
//	public String packRequestData(String body){
//		String jsonStr="";
//		try {
//			ObjectMapper mapper = new ObjectMapper();
//			//组装请求头
//			Map headMap = new HashMap();
//			headMap.put("sendId", sendId);
//			headMap.put("sendOrder", String.valueOf(System.currentTimeMillis()));
//			headMap.put("timeStamp", String.valueOf(System.currentTimeMillis()));
//			headMap.put("appid", appid);
//			//组装请求消息
//			Map appReqMap = new HashMap();
//			appReqMap.put("head", headMap);
//			appReqMap.put("body", body);
//			Map requestMap = new HashMap();
//			requestMap.put("appReq", appReqMap);
//			jsonStr =mapper.writeValueAsString(requestMap);
//		}catch(Exception e){
//			e.printStackTrace();
//		}
//		return jsonStr;
//	}
//	/**
//	 * 调用http接口
//	 * @param jObject
//	 * @param url
//	 * @return
//	 */
//	public String post(String jsonStr,String url){
//		InputStream in = null;
//		ByteArrayOutputStream barray = null;
//		try{
//			HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
//			conn.setRequestProperty("Content-type", "application/x-java-serialized-object");
//			//conn.setRequestProperty("Content-type", "application/json");
//			//http请求连接起时时间（单位：毫秒）
//			conn.setConnectTimeout(10*1000);
//			//数据读取超时时间（单位：毫秒）
//			conn.setReadTimeout(10*1000);
//			//设置允许输出
//			conn.setDoInput(true);
//			conn.setDoOutput(true);
//			//不用缓存
//            conn.setUseCaches(false);
//			conn.setRequestMethod("POST");
//			byte[] dataReq = jsonStr.getBytes();
//			// 设置文件长度
//            conn.setRequestProperty("Content-Length", String.valueOf(dataReq.length));
//			 // 开始连接请求
//            conn.connect();
//            OutputStream  out = conn.getOutputStream();
//            // 写入请求的字符串
//            out.write(dataReq);
//            out.flush();
//            out.close();
//            // 接收返回信息
// 			in = new DataInputStream(conn.getInputStream());
// 			byte[] array = new byte[4096];
// 			int count = -ChickenRabbit.java;
// 			barray = new ByteArrayOutputStream();
// 			while (-ChickenRabbit.java != (count = in.read(array))) {
// 				barray.write(array, 0, count);
// 			}
// 			byte[] dataResult = barray.toByteArray();
// 			barray.close();
// 			String ret = new String(dataResult, "utf-8");
//			return ret;
//		}catch (Exception e) {
//			e.printStackTrace();
//		}finally{
//			if(in != null){
//				try {
//					in.close();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//			}
//			if(barray != null){
//				try {
//					barray.close();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//			}
//		}
//		return null;
//	}
//}
