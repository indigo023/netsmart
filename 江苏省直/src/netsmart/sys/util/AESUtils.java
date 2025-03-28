package netsmart.sys.util;

import net.sf.json.JSONArray;
import org.apache.axiom.om.util.Base64;
import org.apache.commons.lang.RandomStringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.List;


/**
 * AES对称加密
 *
 * @author LiuXin
 * AESUtils
 * 2021年1月20日
 */
public class AESUtils {

    public static String createKeyIv() {
        List<String> list = new ArrayList<String>();
        list.add(RandomStringUtils.randomAlphanumeric(16));
        list.add(RandomStringUtils.randomAlphanumeric(16));
        return JSONArray.fromObject(list).toString();
    }

    /**
     * 数据加密
     *
     * @param data
     * @param key
     * @param iv
     * @return
     */
    public static String encrypt(String data, String keyIvStr) {

        JSONArray keyIv = JSONArray.fromObject(keyIvStr);
        String key = keyIv.getString(0);
        String iv = keyIv.getString(1);

        try {
            // 算法名称/加密模式/数据填充方式
            Cipher cipher = Cipher.getInstance("AES/CBC/NOPadding");
            int blockSize = cipher.getBlockSize();

            byte[] dataBytes = data.getBytes();
            int plaintextLength = dataBytes.length;
            if (plaintextLength % blockSize != 0) {
                plaintextLength = plaintextLength + (blockSize - (plaintextLength % blockSize));
            }

            byte[] plaintext = new byte[plaintextLength];
            System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);

            SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());

            cipher.init(Cipher.ENCRYPT_MODE, keyspec, ivspec);
            byte[] encrypted = cipher.doFinal(plaintext);

            return Base64.encode(encrypted);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 数据解密
     *
     * @param data
     * @param key
     * @param iv
     * @return
     */
    public static String decrypt(String data, String keyIvStr) {
        try {

            JSONArray keyIv = JSONArray.fromObject(keyIvStr);
            String key = keyIv.getString(0);
            String iv = keyIv.getString(1);

            byte[] encrypted1 = Base64.decode(data);

            Cipher cipher = Cipher.getInstance("AES/CBC/NOPadding");
            SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());

            cipher.init(Cipher.DECRYPT_MODE, keyspec, ivspec);
            byte[] original = cipher.doFinal(encrypted1);
            String originalString = new String(original);
            return originalString;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}