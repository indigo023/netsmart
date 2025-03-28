package wt.dzgjj.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;

public class RSAUtils {

    public static final String CHARSET = "UTF-8";
    public static final String RSA_ALGORITHMWX = "RSA/ECB/NoPadding";
    public static final String RSA_ALGORITHM = "RSA";
    public static final String RSA = "RSA";

    /**
     * 创建秘钥对
     *
     * @param keySize 秘钥长度
     * @return
     */
    public static Map<String, String> createKeys(int keySize) {
        // 为RSA算法创建一个KeyPairGenerator对象
        KeyPairGenerator kpg;
        try {
            kpg = KeyPairGenerator.getInstance(RSA_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("No such algorithm-->[" + RSA_ALGORITHM + "]");
        }

        // 初始化KeyPairGenerator对象,密钥长度
        kpg.initialize(keySize);
        // 生成密匙对
        KeyPair keyPair = kpg.generateKeyPair();
        // 得到公钥
        Key publicKey = keyPair.getPublic();
        String publicKeyStr = Base64.encodeBase64URLSafeString(publicKey.getEncoded());

        // 得到私钥
        Key privateKey = keyPair.getPrivate();
        String privateKeyStr = Base64.encodeBase64URLSafeString(privateKey.getEncoded());
        Map<String, String> keyPairMap = new HashMap<String, String>();
        keyPairMap.put("publicKey", publicKeyStr);
        keyPairMap.put("privateKey", privateKeyStr);

        return keyPairMap;
    }

    /**
     * 得到公钥
     *
     * @param publicKey 密钥字符串（经过base64编码）
     * @throws Exception
     */
    public static RSAPublicKey getPublicKey(String publicKey) throws NoSuchAlgorithmException, InvalidKeySpecException {
        // 通过X509编码的Key指令获得公钥对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA);
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(Base64.decodeBase64(publicKey));
        RSAPublicKey key = (RSAPublicKey) keyFactory.generatePublic(x509KeySpec);
        return key;
    }

    /**
     * 得到私钥
     *
     * @param privateKey 密钥字符串（经过base64编码）
     * @throws Exception
     */
    public static RSAPrivateKey getPrivateKey(String privateKey) throws NoSuchAlgorithmException, InvalidKeySpecException {
        // 通过PKCS#8编码的Key指令获得私钥对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA);
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKey));
        RSAPrivateKey key = (RSAPrivateKey) keyFactory.generatePrivate(pkcs8KeySpec);
        return key;
    }

    /**
     * 公钥加密
     *
     * @param data
     * @param publicKey
     * @return
     */
    public static String publicEncrypt(String data, String publicKeyStr) {
        try {
            RSAPublicKey publicKey = RSAUtils.getPublicKey(publicKeyStr);
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            return Base64.encodeBase64URLSafeString(rsaSplitCodec(cipher, Cipher.ENCRYPT_MODE, data.getBytes(CHARSET), publicKey.getModulus().bitLength()));
        } catch (Exception e) {
            throw new RuntimeException("加密字符串[" + data + "]时遇到异常", e);
        }
    }

    /**
     * 公钥加密
     *
     * @param data
     * @param publicKey
     * @return
     */
    public static String publicEncrypt(String data, RSAPublicKey publicKey) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            return Base64.encodeBase64URLSafeString(rsaSplitCodec(cipher, Cipher.ENCRYPT_MODE, data.getBytes(CHARSET), publicKey.getModulus().bitLength()));
        } catch (Exception e) {
            throw new RuntimeException("加密字符串[" + data + "]时遇到异常", e);
        }
    }

    /**
     * 私钥解密
     *
     * @param data
     * @param privateKey
     * @return
     */

    public static String privateDecryptWX(String data, RSAPrivateKey privateKey) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHMWX);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            return new String(rsaSplitCodec(cipher, Cipher.DECRYPT_MODE, Base64.decodeBase64(data), privateKey.getModulus().bitLength()), CHARSET);
        } catch (Exception e) {
            throw new RuntimeException("解密字符串[" + data + "]时遇到异常", e);
        }
    }

    /**
     * 私钥解密
     *
     * @param data
     * @param privateKey
     * @return
     */

    public static String privateDecrypt(String data, RSAPrivateKey privateKey) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            return new String(rsaSplitCodec(cipher, Cipher.DECRYPT_MODE, Base64.decodeBase64(data), privateKey.getModulus().bitLength()), CHARSET);
        } catch (Exception e) {
            throw new RuntimeException("解密字符串[" + data + "]时遇到异常", e);
        }
    }

    /**
     * 私钥加密
     *
     * @param data
     * @param privateKey
     * @return
     */

    public static String privateEncrypt(String data, RSAPrivateKey privateKey) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, privateKey);
            return Base64.encodeBase64URLSafeString(rsaSplitCodec(cipher, Cipher.ENCRYPT_MODE, data.getBytes(CHARSET), privateKey.getModulus().bitLength()));
        } catch (Exception e) {
            throw new RuntimeException("加密字符串[" + data + "]时遇到异常", e);
        }
    }

    /**
     * 公钥解密
     *
     * @param data
     * @param publicKey
     * @return
     */

    public static String publicDecrypt(String data, RSAPublicKey publicKey) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, publicKey);
            return new String(rsaSplitCodec(cipher, Cipher.DECRYPT_MODE, Base64.decodeBase64(data), publicKey.getModulus().bitLength()), CHARSET);
        } catch (Exception e) {
            throw new RuntimeException("解密字符串[" + data + "]时遇到异常", e);
        }
    }

    private static byte[] rsaSplitCodec(Cipher cipher, int opmode, byte[] datas, int keySize) {
        int maxBlock = 0;
        if (opmode == Cipher.DECRYPT_MODE) {
            maxBlock = keySize / 8;
        } else {
            maxBlock = keySize / 8 - 11;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offSet = 0;
        byte[] buff;
        int i = 0;
        try {
            while (datas.length > offSet) {
                if (datas.length - offSet > maxBlock) {
                    buff = cipher.doFinal(datas, offSet, maxBlock);
                } else {
                    buff = cipher.doFinal(datas, offSet, datas.length - offSet);
                }
                out.write(buff, 0, buff.length);
                i++;
                offSet = i * maxBlock;
            }
        } catch (Exception e) {
            throw new RuntimeException("加解密阀值为[" + maxBlock + "]的数据时发生异常", e);
        }
        byte[] resultDatas = out.toByteArray();
        IOUtils.closeQuietly(out);
        return resultDatas;
    }

    public static void main(String[] args) throws NoSuchAlgorithmException, InvalidKeySpecException {
        String publicKey = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBANpQizjxGkb5ooB1QC1jXwyysUv/66KTYhet2pf+7JEEtjQUDgDA32Jy2ZH/W+axmyxOMVhF50SRVoqLy5ueqe0CAwEAAQ==";
        String privateKey = "MIIBVwIBADANBgkqhkiG9w0BAQEFAASCAUEwggE9AgEAAkEA2lCLOPEaRvmigHVALWNfDLKxS//ropNiF63al/7skQS2NBQOAMDfYnLZkf9b5rGbLE4xWEXnRJFWiovLm56p7QIDAQABAkEA1POSClYskqT43SMCGgP/eExp4z9c4zWujnh4bKEusvi/WGF2aF4V3OMwwbQUHsRx6LSeUIVgF739nlV4efLxxQIhAPBuOaxFr9ri5DhPuXpjycnwtzJX+iCG+ir8O3gcZ6lfAiEA6HOwJ4l63Ym2Z5sE09D7/Ves/jxYgiZeo+VYPW0TlDMCIQCJqzPO1uBI/14aeFwGHpluziy34PRSJ7ebYW5T6j/ZFQIhAMI4V0jRn+0WsWdjqObqSIHnDc3m0fT85jp+1/mK977tAiEAos8ULgyHd4239hbISCencM7YZFzFybvvFbuqXSpA+hE=";

        String str = "{'mode': 'scan','business_code': '04720101','user': 'wt','aj_branch': '100','aj_scanbranch': '100','flow_code': '0','aj_name': '测试','aj_date': '20210928','time': 1630320088193,'field01': '222061601_00117799999999','field02': '20210928','field03': '04720101','field04': '362330199001230254','field05': '20210830001','field06': '20220830002','field07': '于智琦','pdf_type': 'DKSQB','sign_01': '0','sign_02': '1','sign_03': '1','sign_04': '1','sign_05': '1','sign_06': '张三','sign_07': '20210928','sign_08': '张三','sign_09': '身份证','sign_10': '323362199012115421','sign_11': '18652124585','sign_12': '湖北省武汉市武昌区友谊大道','sign_13': '北京网智易通科技有限公司','sign_14': '湖北省武汉市洪山区友谊大道万科金域华府','sign_15': '本科','sign_16': '湖北省武汉市','sign_17': '1','sign_18': '1','sign_19': '1','sign_20': '10000','sign_21': '1','sign_22': '6000','sign_23': '0','sign_24': '1','sign_25': '110.00㎡','sign_26': '张飞','sign_27': '15478521414','sign_28': '父子','sign_29': '李四','sign_30': '身份证','sign_31': '365214199102214522','sign_32': '15487545525','sign_33': '湖北省武汉市武昌区友谊大道','sign_34': '北京网智易通科技有限公司','sign_35': '湖北省武汉市洪山区友谊大道万科金域华府','sign_36': '硕士','sign_37': '湖北省武汉市','sign_38': '0','sign_39': '1','sign_40': '1','sign_41': '1','sign_42': '当代云谷','sign_43': '当代云谷','sign_44': '光谷东佛祖岭','sign_45': '202109280001','sign_46': '111.00㎡','sign_47': '张三','sign_48': '1000000.00','sign_49': '500000.00','sign_50': '李四','sign_51': '8000000.00','sign_52': '2000000.00','sign_53': '10000.00','sign_54': '1','sign_55': '20210928999','sign_56': '1100000.00','sign_57': '2088-09-28','sign_58': '1','sign_59': '中国建设银行','sign_60': '6217545878523698585','sign_61': '王五','sign_62': '1','sign_63': '30','sign_64': '1','sign_65': '500000.00','sign_66': '250000.00','sign_67': '250000.00','sign_68': '中国建设银行','sign_69': '621458745856969','sign_70': '1','sign_71': '1','sign_72': '身份证','sign_73': '362512199011142525','sign_74': '身份证','sign_75': '362363199102211452','sign_76': '20210928'}";
        //String encodedData = RSAUtils.publicEncrypt(str, RSAUtils.getPublicKey(publicKey));
        String encodedData = "jsmoHHwpqgTvBL80CHjaHQToL+iB8ATjP7TKGGxNPDoMkMGkPn6ryYh6rs5FAg5w7mS2SVI/3EnlnjvaK0F4vB7W0H4upYvJo7GcI7u0FgOu2VcETEnUaSsy0BkbwSFc9JHYOTPXIMfaWYs4RGtOXLiT5nYE3sDbLDcfLcCwakk+UlUulP0t/7PovuLpT8kwbeOuCl2CWFk3XWRKAB1lQeaMGFTQyeqoFduzSlznVGVBkelzFVH8+5+R7nD7h6xbmlkys/80FOMeYQY/jU/GK/+kmFi/lIWF4k90jbs/iqkdt8teFLx+FoBA9Q+xw5i9ZtavXg+k20W1FfEpDylWlw==";
        System.out.println("加密后，密文：" + encodedData);
        String decodedData = RSAUtils.privateDecrypt(encodedData, RSAUtils.getPrivateKey(privateKey));
        System.out.println("解密后，明文：" + decodedData);

    }


}