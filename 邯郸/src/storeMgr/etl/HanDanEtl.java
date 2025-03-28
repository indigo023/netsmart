package storeMgr.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import org.json.JSONObject;
import util.BusinessUtil;
import util.FileToBase64;

import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Map;

public class HanDanEtl implements EtlCustomRunInterface {
    private static final Logger log = Logger.getLogger(HanDanEtl.class.getName());

    @Override
    public int etlRun(EtlField field) {
        System.out.println("ETL开始执行---");

        //获取etl执行备注信息
        String desc = field.etlRunDesc;
        System.out.println("备注信息:" + desc);
        net.sf.json.JSONObject jb = net.sf.json.JSONObject.fromObject(desc);

        Map<String, Object> descMap = (Map<String, Object>) jb;
        String bank01 = (String) descMap.get("bank01");
        String bank03 = (String) descMap.get("bank03");
        String bank04 = (String) descMap.get("bank04");
        String bank05 = (String) descMap.get("bank05");
        String url = (String) descMap.get("url");


        JSONObject json = new JSONObject();
        json.put("bank01", bank01);
        json.put("bank03", bank03);
        json.put("bank04", bank04);
        json.put("bank05", bank05);

        //String password = "handangjj123";
        //加密
        String content = json.toString();
        System.out.println("---请求报文---" + content);

        /*byte[] encode = bankAESUtils.encrypt(content, password);
        // 传输过程,不转成16进制的字符串，程序容易崩溃
        String code = bankAESUtils.parseByte2HexStr(encode);
        System.out.println("密文字符串：" + code);
        System.out.println("length：" + code.length());*/

        String resStr = interfaceUtilHttp(url, content);

        System.out.println("---返回报文---" + resStr);


        try {

            net.sf.json.JSONObject resjb = net.sf.json.JSONObject.fromObject(resStr);

            Map<String, String> Map = (Map<String, String>) resjb;

            System.out.println("Map.size():"+Map.size());
            String base = Map.get("filebase");
            System.out.println("base.length:-----------------" + base.length());

            String path = BasicFileUtil.getMakeStandardFilePath(BusinessUtil.getRootPath(), "temp", BasicDateUtil.getCurrentDateString());
            String fileName = BasicStringUtil.getRandomTimeString(4) + ".zip";
            String fullPath = BasicFileUtil.getMakeStandardFilePath(path, fileName);
            System.out.println(path);
            if (BasicStringUtil.isNotNullString(base)) {
                try {
                    BasicFileUtil.makeDirectory(path);
                    FileToBase64.decoderBase64File(base, fullPath);
                    System.out.println("zip路径:" + fullPath);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

//            String base64Code = encodeBase64File("E:\\捕获.PNG");
            //System.out.println(base64Code);

            //toFile(base64Code, "D:\\Test\\经办人人像.jpg");
        } catch (Exception e) {
            e.printStackTrace();
        }
        /*// 解密
        byte[] decode = bankAESUtils.parseHexStr2Byte(resStr);
        byte[] decryptResult = bankAESUtils.decrypt(decode, password);
        String base = "";
        String path = BasicFileUtil.getMakeStandardFilePath(BusinessUtil.getRootPath(), "temp", BasicDateUtil.getCurrentDateString());
        String fileName=BasicStringUtil.getRandomTimeString(4)+".zip";
        String fullPath  = BasicFileUtil.getMakeStandardFilePath(path,fileName);
        System.out.println(path);
        try {
            base=new String(decryptResult, "UTF-8");
            System.out.println("base.length:-----------------"+base.length());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        if (BasicStringUtil.isNotNullString(base)) {
            try {
                BasicFileUtil.makeDirectory(path);
                FileToBase64.decoderBase64File(base,fullPath);
                System.out.println("zip路径:"+path);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }*/


        return 1;
    }

    public static void main(String[] args) {
        String a=interfaceUtilHttp("http://127.0.0.1:8080/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=UploadPicAction","{\n" +
                "\"YWLXDM\":\"021204\",\n" +
                "\"YWLSH\":\"023040401_0004068936\",\n" +
                "\"WJXX\":[\n" +
                "{\n" +
                "\"attachBody\":\"11111111111111111\",\n" +
                "\"attachType\":\"jpg\",\n" +
                "\"clmc\":\"1111\",\n" +
                "\"mlbh\":\"1111\"\n" +
                "}\n" +
                "]\n" +
                "}");
        System.out.println(a);
    }
    private static String interfaceUtilHttp(String urlPath, String code) {
        HttpURLConnection conn;
        InputStream is = null;
        BufferedReader br = null;

        try {
            System.out.println("调用的类型为----------------:" + urlPath);
            URL url = new URL(urlPath);
            // 打开和url之间的连接
            conn = (HttpURLConnection) url.openConnection();
            PrintWriter out = null;
            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");

            conn.setRequestProperty("Content-Type", "application/json;chartset=UTF-8");

            conn.setDoOutput(true);
            conn.setDoInput(true);

            conn.setRequestMethod("POST");

            out = new PrintWriter(conn.getOutputStream());
            out.print(code);
            out.flush();

            is = conn.getInputStream();
            br = new BufferedReader(new InputStreamReader(is, "UTF-8"));  //从源头就设置编码。
            String str = "";
            String retStr = "";


            while ((str = br.readLine()) != null) {
                retStr = retStr + str;
            }
            is.close();
            conn.disconnect();
            return retStr;


        } catch (Exception e) {
            e.printStackTrace();
            log.error("1050-调用接口时001，失败了", e);
            return null;
        } finally {
            try {
                if (is != null) {
                    is.close();
                }
                if (br != null) {
                    br.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }


    }

    public static String parseByte2HexStr(byte buf[]) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < buf.length; i++) {
            String hex = Integer.toHexString(buf[i] & 0xFF);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            sb.append(hex.toUpperCase());
        }
        return sb.toString();
    }


    public static byte[] encrypt2(String jsonStr, String password) {
        try {
            SecretKeySpec key = new SecretKeySpec(password.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
            byte[] byteContent = jsonStr.getBytes("utf-8");
            cipher.init(Cipher.ENCRYPT_MODE, key);// 初始化
            byte[] result = cipher.doFinal(byteContent);
            return result; // 加密
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (NoSuchPaddingException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IllegalBlockSizeException e) {
            e.printStackTrace();
        } catch (BadPaddingException e) {
            e.printStackTrace();
        }
        return null;
    }


    public static byte[] encrypt(String jsonStr, String password) {
        try {


            KeyGenerator kgen = KeyGenerator.getInstance("AES");
            kgen.init(128, new SecureRandom(password.getBytes()));
            SecretKey secretKey = kgen.generateKey();
            byte[] enCodeFormat = secretKey.getEncoded();
            SecretKeySpec key = new SecretKeySpec(enCodeFormat, "AES");
            Cipher cipher = Cipher.getInstance("AES");// 创建密码器
            byte[] byteContent = jsonStr.getBytes("utf-8");
            cipher.init(Cipher.ENCRYPT_MODE, key);// 初始化
            byte[] result = cipher.doFinal(byteContent);
            return result; // 加密


        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (NoSuchPaddingException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IllegalBlockSizeException e) {
            e.printStackTrace();
        } catch (BadPaddingException e) {
            e.printStackTrace();
        }
        return null;
    }
}
