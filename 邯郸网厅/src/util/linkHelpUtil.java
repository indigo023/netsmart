package util;

import basic.BasicSplitStringUtil;
import basic.BasicStringUtil;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class linkHelpUtil {
    public static Map<String, String> toUpperKey(Map<String, String> map) {
        Map<String, String> resultMap = new HashMap<>();
        Set<String> sets = map.keySet();
        for (String key : sets)
            resultMap.put(key.toUpperCase(), map.get(key));
        return resultMap;
    }

    public static String getValueByUpperKey(Map paramMap, String paramString) {
        String str = null;
        if (paramMap != null && BasicStringUtil.isNotNullString(paramString))
            if (BasicStringUtil.isNullString(str = (String)paramMap.get(paramString)))
                str = (String)paramMap.get(paramString.toUpperCase());
        return str;
    }

    public static JSONObject postJson(String address, JSONObject json) {
        PrintWriter out = null;
        try {
            URL url = new URL(address);
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setRequestMethod("POST");
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.connect();
            OutputStreamWriter outWriter = new OutputStreamWriter(connection.getOutputStream(), "utf-8");
            out = new PrintWriter(outWriter);
            out.print(json.toString());
            out.flush();
            out.close();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuffer sb = new StringBuffer("");
            String lines;
            while ((lines = reader.readLine()) != null) {
                lines = new String(lines.getBytes(), "utf-8");
                sb.append(lines);
            }
            JSONObject resultJson = JSONObject.fromObject(sb.toString());
            reader.close();
            connection.disconnect();
            return resultJson;
        } catch (MalformedURLException var10) {
            var10.printStackTrace();
        } catch (UnsupportedEncodingException var11) {
            var11.printStackTrace();
        } catch (IOException var12) {
            var12.printStackTrace();
        }
        return null;
    }

    public static JSONObject GetJson(String address) {
        try {
            URL url = new URL(address);
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setRequestMethod("GET");
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.connect();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuffer sb = new StringBuffer("");
            String lines;
            while ((lines = reader.readLine()) != null) {
                lines = new String(lines.getBytes(), "utf-8");
                sb.append(lines);
            }
            JSONObject resultJson = JSONObject.fromObject(sb.toString());
            reader.close();
            connection.disconnect();
            return resultJson;
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static JSONObject getParameters(HttpServletRequest request) throws UnsupportedEncodingException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader((InputStream)request.getInputStream(), "utf-8"));
        StringBuffer sb = new StringBuffer("");
        String temp;
        while ((temp = br.readLine()) != null)
            sb.append(temp);
        br.close();
        String acceptjson = sb.toString();
        JSONObject jo = null;
        if (BasicStringUtil.isNotNullString(acceptjson))
            jo = JSONObject.fromObject(acceptjson);
        return jo;
    }

    public static Map parseMapByEncodeData(String encodeData, HttpServletRequest request) throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeySpecException {
        JSONObject jSONObject = null;
        Map<Object, Object> parseMap = new HashMap<>();
        if (BasicStringUtil.isNullString(encodeData)) {
            try {
                String privateKey = URLDecoder.decode(request.getQueryString(), "UTF-8");
                parseMap = BasicStringUtil.getParseMapString(privateKey, "&");
            } catch (UnsupportedEncodingException var12) {
                var12.printStackTrace();
            }
        } else {
            String privateKey = systemConfigMgr.getConfigString("RSA.privateKey");
            String decodeData = "";
            try {
                decodeData = RSAUtils.privateDecrypt(encodeData, RSAUtils.getPrivateKey(privateKey));
            } catch (RuntimeException var13) {
                decodeData = RSAUtils.privateDecryptWX(encodeData, RSAUtils.getPrivateKey(privateKey));
                char[] ch = decodeData.toCharArray();
                StringBuffer newDecodeData = new StringBuffer();
                char[] newCH = new char[decodeData.length()];
                for (int i = 0; i < ch.length; i++) {
                    int iTmp = ch[i];
                    if (iTmp != 0)
                        newDecodeData.append(ch[i]);
                }
                decodeData = new String(newDecodeData);
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
            } catch (InvalidKeySpecException e) {
                e.printStackTrace();
            }
            decodeData = decodeData.replace("%25", "%");
            System.out.println("decodeData3:" + decodeData);
            parseMap = BasicStringUtil.getParseMapString(decodeData, "&");
            if (decode(URLDecoder.decode(decodeData, "GBK"), parseMap, "GBK", "UTF-8")) {
                System.out.println("GBK1解析成功");
            } else if (decode(URLDecoder.decode(decodeData, "GBK"), parseMap, "GB2312", "GBK")) {
                System.out.println("GBK2解析成功");
            } else if (decode(URLDecoder.decode(decodeData, "UTF-8"), parseMap, "GB2312", "GBK")) {
                System.out.println("UTF81解析成功");
            } else if (decode(URLDecoder.decode(decodeData, "UTF-8"), parseMap, "ISO8859-1", "GBK")) {
                System.out.println("UTF82解析成功");
            } else {
                System.out.println("中文解析失败");
                jSONObject = JSONObject.fromObject(decodeData);
            }
        }
        return (Map)jSONObject;
    }

    private static boolean decode(String decodeData, Map<Object, Object> resultMap, String char1, String char2) throws UnsupportedEncodingException {
        boolean bRet = false;
        try {
            if (decodeData.startsWith("&")) {
                String[] strArr = decodeData.split("&");
                BasicSplitStringUtil split = new BasicSplitStringUtil();
                Map<Object, Object> parseMapString = new HashMap<>();
                for (int i = 1; i < strArr.length; i++) {
                    if (split.splitString(strArr[i], "="))
                        parseMapString.put(split.getSplit1(), split.getSplit2());
                }
                resultMap.putAll(parseMapString);
                bRet = true;
            } else if (decodeData.startsWith("{")) {
                String str = new String(decodeData.getBytes(char1), char2);
                JSONObject reqJson = JSONObject.fromObject(str);
                String ajName = (String)reqJson.get("DATA02");
                if (BasicStringUtil.isNotNullString(ajName) && isChinese(ajName)) {
                    resultMap.putAll((Map<?, ?>)reqJson);
                    bRet = true;
                }
            }
        } catch (JSONException var9) {
            System.out.println("json解析失败");
        }
        return bRet;
    }

    private static boolean isChinese(String str) {
        String regEx = "[一-龥]+";
        return str.matches(regEx);
    }
}
