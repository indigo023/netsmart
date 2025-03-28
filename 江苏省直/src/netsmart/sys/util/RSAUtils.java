package netsmart.sys.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.bouncycastle.asn1.ASN1Primitive;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.util.io.pem.PemObject;
import org.bouncycastle.util.io.pem.PemWriter;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;

/**
 * RSA加解密工具(含PKCS1)
 *
 * @author LiuXin
 * RSAUtils
 * 2018年03月04日
 */
public class RSAUtils {

    private static final String CHARSET = "UTF-8";

    private static final String KEY_ALGORITHM = "RSA";

    /**
     * 生成RSA秘钥对
     *
     * @param isPkcs1 是否PKCS1
     * @return {"publicKey":"...", "privateKey":"..."}
     */
    public static Map<String, String> createKeys(boolean isPkcs1) {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance(KEY_ALGORITHM);
            // 至少64字节，即512位
            kpg.initialize(512);
            KeyPair keyPair = kpg.generateKeyPair();
            String publicKeyStr = Base64.encodeBase64URLSafeString(keyPair.getPublic().getEncoded());
            String privateKeyStr = Base64.encodeBase64URLSafeString(keyPair.getPrivate().getEncoded());
            Map<String, String> keyMap = new HashMap<String, String>();

            if (isPkcs1) {
                keyMap.put("publicKey", formatForPkcs1(publicKeyStr));
                keyMap.put("privateKey", priKeyPem(privateKeyStr));
            } else {
                // java默认采用PKCS8
                keyMap.put("publicKey", publicKeyStr);
                keyMap.put("privateKey", privateKeyStr);
            }

            return keyMap;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("No such algorithm-->[" + KEY_ALGORITHM + "]");
        }
    }

    public static String formatForPkcs1(String publicKey) {
        // 给 PKCS1用的东西(不仅仅key)，需要替换_为/,替换-为+
        return publicKey.replaceAll("_", "/").replaceAll("-", "+");
    }

    private static String priKeyPem(String privateKey) {
        if (StringUtils.isNotBlank(privateKey)) {
            try {
                // 将PKCS8私钥转为PKCS1私钥
                byte[] privBytes = Base64.decodeBase64(privateKey);
                PrivateKeyInfo pkInfo = PrivateKeyInfo.getInstance(privBytes);
                ASN1Primitive primitive = pkInfo.parsePrivateKey().toASN1Primitive();
                byte[] privateKeyPKCS1 = primitive.getEncoded();
                PemObject pemObject = new PemObject("RSA PRIVATE KEY", privateKeyPKCS1);
                StringWriter stringWriter = new StringWriter();
                PemWriter pemWriter = new PemWriter(stringWriter);
                pemWriter.writeObject(pemObject);
                pemWriter.flush();
                pemWriter.close();
                String pem = stringWriter.toString();
                if (pem.indexOf("KEY-----") > 0) {
                    pem = pem.substring(pem.indexOf("KEY-----") + "KEY-----".length());
                }
                if (pem.indexOf("-----END") > 0) {
                    pem = pem.substring(0, pem.indexOf("-----END"));
                }
                return pem.replaceAll("\r\n", "");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    private static RSAPublicKey getPublicKey(String publicKey) throws Exception {
        // 通过X509编码的Key指令获得公钥对象
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(Base64.decodeBase64(publicKey));
        RSAPublicKey key = (RSAPublicKey) keyFactory.generatePublic(x509KeySpec);
        return key;
    }

    private static RSAPrivateKey getPrivateKey(String privateKey) throws Exception {
        // 通过PKCS#8编码的Key指令获得私钥对象
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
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
    public static String publicEncrypt(String data, String publicKey) {
        try {
            RSAPublicKey pubKey = getPublicKey(publicKey);
            Cipher cipher = Cipher.getInstance(KEY_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, pubKey);
            return Base64.encodeBase64URLSafeString(rsaSplitCodec(cipher, Cipher.ENCRYPT_MODE, data.getBytes(CHARSET), pubKey.getModulus().bitLength()));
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
    public static String privateDecrypt(String data, String privateKey) {
        try {
            RSAPrivateKey priKey = getPrivateKey(privateKey);
            Cipher cipher = Cipher.getInstance(KEY_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, priKey);
            return new String(rsaSplitCodec(cipher, Cipher.DECRYPT_MODE, Base64.decodeBase64(data), priKey.getModulus().bitLength()), CHARSET);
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

    public static void main(String[] args) {

//		Map<String, String> keys = createKeys();
//		for (String key : keys.keySet())
//		{
//			System.out.println(key);
//			System.out.println(keys.get(key));
//			System.out.println();
//		}

        String publicKey = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAJoXFpXYuh7RMrF6MZGPkgMFrGloDp1JGyv9OhQdLfnetWZRfJmXnlbf5gGFSV0CO1iaTdNKf7v0aDgFwYxhURcCAwEAAQ";
        String privateKey = "MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEAmhcWldi6HtEysXoxkY-SAwWsaWgOnUkbK_06FB0t-d61ZlF8mZeeVt_mAYVJXQI7WJpN00p_u_RoOAXBjGFRFwIDAQABAkAZ0-7kNQyVZ8lQeEPguyjlOsk4bcmtUXiteeeHQZDYRdpX4F0MYjymrbFTZU5z5peNfnPqYnOyrIGqvLWQSa0ZAiEA2Qpo6ag8v-xZILdpWSSIWPh3Nhv5yXIl7hKcbyYLsY0CIQC1v_AyQh8pb2-JNVp3xzEd9pFKRHBVmFCOENkbSN86MwIgXt4j-W3mD-XZF2nUDHjheDIyuV4FEr5oQeW0pwi0N8kCIBfsuz6ya421yJXkOxN3WiTal0eSeMMbuMbqutmXnyL3AiBLWH1KUuG_Kr2PbrwVaUA4dZ8bHpe7qtVUfJ0RCDraFQ";
        String mi = publicEncrypt(AESUtils.createKeyIv(), publicKey);
        System.out.println(formatForPkcs1(mi));

        mi = "E4EXdbv8F5HfzH1yj6xSvgvwV/jcuHqcEWIv22RBOuruX3ghRDrD+xVT7jXQyLc3aJyPQH7pkq8M7VBY2nJduw==";
        System.out.println(privateDecrypt(mi, privateKey));


    }

}