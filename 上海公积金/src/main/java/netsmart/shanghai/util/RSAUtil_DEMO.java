package netsmart.shanghai.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.ArrayUtils;

import javax.crypto.Cipher;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;


/**
 * 非对称加密算法RSA算法
 */
public class RSAUtil_DEMO {
    /**
     * 公积金银行对接流程测试案例
     *
     * @param args
     * @throws Exception
     */


    //非对称密钥算法
    public static final String KEY_ALGORITHM = "RSA";

    //公钥
    public static final String PUBLIC_KEY = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBALEeCMpS/od07tU8AFTLcv2qIzHlUIfWA6mBBK/8+FkUvIudhi0Wl+HhpzntvUX2+OnElt9ovDhiQ4ZVydhdTa0CAwEAAQ==";

    //私钥
    public static final String PRIVATE_KEY = "MIIBVAIBADANBgkqhkiG9w0BAQEFAASCAT4wggE6AgEAAkEAsR4IylL+h3Tu1TwAVMty/aojMeVQh9YDqYEEr/z4WRS8i52GLRaX4eGnOe29Rfb46cSW32i8OGJDhlXJ2F1NrQIDAQABAkASk83kOtRLrO4oG4UFX9mN1byfTSgnN0FnFAtD0krSPPeQ/fL4P+9FMCZRkYq74EwfGFGGQjM9G043NMr2l2eZAiEA8Jn2+4KZGAMFe0ziZXUoRG9MgkRn5J2trBzRUV2zdqcCIQC8c/C6jS88MpnmS1h/KiY5J//XSLWO3BTshx/WRuI3iwIgZiubfBZrWIz/6OovQZJMtTLmNHNEAwsKUwoxwPGfYgUCIBKzzug0qsNmoi9gut+j5zc06QcMiDgtT0ZKArbZQgoRAiEAzf4brMH6ghDJfck5TMWfl7Y60CbYbeCMZ2YVBT2AYEM=";

    public static void main(String[] args) throws Exception {
        //1.公积金中心使用公钥加密入参
        Map<String, Object> requetMap = new HashMap<String, Object>();
        requetMap.put("idCardType", "01A");
        requetMap.put("idCardNum", "3422524211242424242");
        requetMap.put("mainName", "测试");
        requetMap.put("debtAccount", "12121212");
        requetMap.put("debtType", "CS");
        requetMap.put("sqTip", "授权告知");
        String osbReq = object2Json(requetMap);
        System.out.println("公积金中心加密前入参：" + osbReq);
        //公钥加密
        byte[] dataByte = encryptByPublicKey(osbReq.getBytes(), Base64.decodeBase64(PUBLIC_KEY.getBytes()));
        String osbReqRSA = Base64.encodeBase64String(dataByte);
        //调用银行最终入参
        Map<String, Object> secReqMap = new HashMap<>();
        secReqMap.put("data", osbReqRSA);
        String requestStr = object2Json(secReqMap);
        System.out.println("公积金中心加密后入参：" + requestStr);
        System.out.println("----------------公积金中心加密结束开始调用银行-----------------");

        //2.银行接收公积金中心加密入参，使用私钥解密
        String responseStrSec = secReqMap.get("data").toString();
        byte[] decode2 = decryptByPrivateKey(Base64.decodeBase64(responseStrSec.getBytes()), Base64.decodeBase64(PRIVATE_KEY.getBytes()));
        System.out.println("银行通过私钥解密请求参数数据：" + new String(decode2));
        System.out.println("----------------银行获取到公积金入参，开始查询贷款信息，并加密返回-----------------");
        //3.银行贷款信息加密返回
        Map<String, Object> bankInfoMap = new HashMap<String, Object>();
        bankInfoMap.put("orgCode", "机构编码");
        bankInfoMap.put("debtOpenDate", "商贷发放日");
        bankInfoMap.put("debtAmount", "商贷金额");
        bankInfoMap.put("debtAccount", "商贷账号");
        bankInfoMap.put("address", "房屋地址");

        Map<String, Object> resultBankMap = new HashMap<String, Object>();
        resultBankMap.put("retcode", "00000");
        resultBankMap.put("errormsg", "错误信息");
        resultBankMap.put("data", bankInfoMap);
        String resultStr = object2Json(resultBankMap);
        System.out.println("银行贷款信息加密前数据：" + resultStr);
        //返回信息使用私钥加密
        byte[] dataByte1 = encryptByPrivateKey(resultStr.getBytes(), Base64.decodeBase64(PRIVATE_KEY.getBytes()));
        String osbReqRSA1 = Base64.encodeBase64String(dataByte1);

        //最终返回信息
        Map<String, Object> finResultMap = new HashMap<String, Object>();
        finResultMap.put("data", osbReqRSA1);
        String finResultStr = object2Json(finResultMap);
        System.out.println("银行贷款信息加密后返回数据：" + finResultStr);
        System.out.println("----------------银行开始返回加密数据-----------------");

        //4.公积金中心接收银行加密数据，使用公钥解密
        String bankSecStr = finResultMap.get("data").toString();
        byte[] decode3 = decryptByPublicKey(Base64.decodeBase64(bankSecStr.getBytes()), Base64.decodeBase64(PUBLIC_KEY.getBytes()));
        System.out.println("公钥解密后的数据：" + new String(decode3));

        System.out.println("----------------公积金中心接收银行加密返回，并成功解密-----------------");
    }

    /**
     * 私钥加密
     *
     * @param data 待加密数据
     * @param key  密钥
     * @return byte[] 加密数据
     */
    public static byte[] encryptByPrivateKey(byte[] data, byte[] key) throws Exception {

        //取得私钥
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(key);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        //生成私钥
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //数据加密
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
        // 解密时超过64字节就报错。为此采用分段解密的办法来解密  
        byte[] enBytes = null;
        for (int i = 0; i < data.length; i += 52) {
            byte[] doFinal = cipher.doFinal(ArrayUtils.subarray(data, i, i + 52));
            enBytes = ArrayUtils.addAll(enBytes, doFinal);
        }

        return enBytes;
    }

    /**
     * 公钥加密
     *
     * @param data 待加密数据
     * @param key  密钥
     * @return byte[] 加密数据
     */
    public static byte[] encryptByPublicKey(byte[] data, byte[] key) throws Exception {

        //实例化密钥工厂
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        //初始化公钥
        //密钥材料转换
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(key);
        //产生公钥
        PublicKey pubKey = keyFactory.generatePublic(x509KeySpec);

        //数据加密
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        cipher.init(Cipher.ENCRYPT_MODE, pubKey);
        // 加密时超过53字节就报错。为此采用分段加密的办法来加密   
        byte[] enBytes = null;
        for (int i = 0; i < data.length; i += 52) {
            // 注意要使用2的倍数，否则会出现加密后的内容再解密时为乱码
            byte[] doFinal = cipher.doFinal(ArrayUtils.subarray(data, i, i + 52));
            enBytes = ArrayUtils.addAll(enBytes, doFinal);
        }
        return enBytes;
    }


    /**
     * 私钥解密
     *
     * @param data 待解密数据
     * @param key  密钥
     * @return byte[] 解密数据
     */
    public static byte[] decryptByPrivateKey(byte[] data, byte[] key) throws Exception {
        //取得私钥
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(key);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        //生成私钥
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //数据解密
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        // 解密时超过64字节就报错。为此采用分段解密的办法来解密  
        byte[] enBytes = null;
        for (int i = 0; i < data.length; i += 64) {
            byte[] doFinal = cipher.doFinal(ArrayUtils.subarray(data, i, i + 64));
            enBytes = ArrayUtils.addAll(enBytes, doFinal);
        }

        return enBytes;
    }

    /**
     * 公钥解密
     *
     * @param data 待解密数据
     * @param key  密钥
     * @return byte[] 解密数据
     */
    public static byte[] decryptByPublicKey(byte[] data, byte[] key) throws Exception {

        //实例化密钥工厂
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        //初始化公钥
        //密钥材料转换
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(key);
        //产生公钥
        PublicKey pubKey = keyFactory.generatePublic(x509KeySpec);
        //数据解密
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        cipher.init(Cipher.DECRYPT_MODE, pubKey);
        // 解密时超过64字节就报错。为此采用分段解密的办法来解密  
        byte[] enBytes = null;
        for (int i = 0; i < data.length; i += 64) {
            byte[] doFinal = cipher.doFinal(ArrayUtils.subarray(data, i, i + 64));
            enBytes = ArrayUtils.addAll(enBytes, doFinal);
        }

        return enBytes;
    }


    //base64 解码
    public static String decode(byte[] bytes) {
        return new String(Base64.decodeBase64(bytes));
    }

    //base64 编码
    public static String encode(byte[] bytes) {
        return new String(Base64.encodeBase64(bytes));
    }

    public static String object2Json(Object o) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return o == null ? "" : mapper.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return "";
        }
    }

}