package wt.EnterpriseToCa;

import org.springframework.util.Assert;
import org.springframework.util.Base64Utils;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * 签名算法工具类
 *
 * @author modificial
 * @since 2020/3/26
 */

public class SignUtils {

    /**
     * 签名算法 先将字符串做HmacSHA256签名，密钥key为appsecret，然后将字符串做MD5摘要，最后全部转为大写，得到最终签名值
     *
     * @param json    the json string
     * @param signKey the sign key
     * @return the string
     */
    public static String createSign(String json, String signKey) {
        Assert.hasText(json, "待签名字符串不能为空");
        Assert.hasText(signKey, "签名秘钥不能为空");
        Assert.hasText(json, "签名类型不能为空");
        json = StringUtils.trimAllWhitespace(json);
        String hmacSha256Sign = createHmacSha256Sign(json, signKey);
        if (StringUtils.isEmpty(hmacSha256Sign)) {
            throw new IllegalStateException("生成签名失败");
        }
        return DigestUtils.md5DigestAsHex(hmacSha256Sign.getBytes(StandardCharsets.UTF_8)).toUpperCase();
    }

    /**
     * 校验签名是否正确.
     *
     * @param params  需要校验的参数 string
     * @param signKey 校验的签名Key appsecret
     * @return true - 签名校验成功，false - 签名校验失败
     */
    public static boolean checkSign(String params, String signKey, String currentSign) {
        String sign = createSign(params, signKey);
        return sign.equalsIgnoreCase(currentSign);
    }

    /**
     * HmacSHA256签名
     *
     * @param message
     * @param key
     * @return
     */
    public static String createHmacSha256Sign(String message, String key) {
        try {
            Mac sha256 = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256.init(secretKeySpec);
            byte[] bytes = sha256.doFinal(message.getBytes(StandardCharsets.UTF_8));
            return Base64Utils.encodeToString(bytes);
        } catch (InvalidKeyException | NoSuchAlgorithmException var5) {

            return null;
        }
    }

    /**
     * sign 过程
     *
     * @param args
     */
    public static void main(String[] args) {
        System.out.println("规则如下：" +
                "\n先将字符串去除空格、回车、tab，然后依据appsecret进行HMAC_256加密并BASE64,\n最后再进行MD5摘要并转为大写\n示例如下：");
        String requestBody = "{\"user_id\":\"101020329966019694592\"}";
//        String requestBody = "{}";
//        String appsecret = "67ca7ded05ef4b7eaa34d1648f56d55d";
        String appsecret = "blMMnsBTggnVWRogRv";
        System.out.println("1.进行签名的appsecret：" + appsecret);
        System.out.println("2.需要进行sign的字符串:\n" + requestBody);
        String trimBody = StringUtils.trimAllWhitespace(requestBody);
        System.out.println("3.去除空格、回车、tab后：\n" + trimBody);
//        SignUtils.createSign()
        String hmacSha256Sign = SignUtils.createHmacSha256Sign(trimBody, appsecret);
        System.out.println("4.进行HMAC_256加密并BASE64后字符串：\n" + hmacSha256Sign);
        String md5 = DigestUtils.md5DigestAsHex(hmacSha256Sign.getBytes(StandardCharsets.UTF_8)).toUpperCase();
        System.out.println("5.进行MD5摘要及转换为大写后：\n" + md5);
    }

}