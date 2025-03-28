package storeMgr;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AesUtil {
    private static final String KEY = "ihaierForTodoKey";

    private static final String IV = "ihaierForTodo_Iv";

    private static final String ALGORITHMSTR = "AES/CBC/PKCS5Padding";

    private static final String token = "+uHAN8bq81S4Yf4G8Bsagw==";

    public static byte[] base64Decode(String base64Code) throws Exception {
        return StringUtils.isEmpty(base64Code) ? null : Base64.decodeBase64((new String(base64Code)).getBytes());
    }

    public static String aesDecryptByBytes(byte[] encryptBytes) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte[] temp = "ihaierForTodo_Iv".getBytes("UTF-8");
        IvParameterSpec iv = new IvParameterSpec(temp);
        cipher.init(2, new SecretKeySpec("ihaierForTodoKey".getBytes(), "AES"), iv);
        byte[] decryptBytes = cipher.doFinal(encryptBytes);
        return new String(decryptBytes);
    }

    public static String aesDecrypt(String encryptStr) throws Exception {
        return StringUtils.isEmpty(encryptStr) ? null : aesDecryptByBytes(base64Decode(encryptStr));
    }

    public static void main(String[] args) throws Exception {
        String aesDecrypt = aesDecrypt("+uHAN8bq81S4Yf4G8Bsagw==");
        System.out.println(aesDecrypt);
    }
}
