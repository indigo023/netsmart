package netsmart.shanghai.util;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import org.apache.log4j.Logger;

public class SM4Utils {

    public static final Logger log = Logger.getLogger(SM4Utils.class.getName());

    public static String encrypt(String data, String key) {
        try {
            SymmetricCrypto sm4 = SmUtil.sm4(key.getBytes());
            return sm4.encryptHex(data);
        } catch (Exception e) {
            log.error("加密失败：明文{}" + data);
            log.error(e.getMessage(), e);
            throw new RuntimeException("加密失败");
        }
    }

    public static String decrypt(String encryptHex, String key) {
        try {
            SymmetricCrypto sm4 = SmUtil.sm4(key.getBytes());
            return sm4.decryptStr(encryptHex, CharsetUtil.CHARSET_UTF_8);
        } catch (Exception e) {
            log.error("解密失败：密文{}" + encryptHex);
            log.error(e.getMessage(), e);
            throw new RuntimeException("解密失败");
        }

    }


    public static void main(String[] args) {

        String content = "test中文";
        SymmetricCrypto sm4 = SmUtil.sm4("1234567890abcdef".getBytes());

        String encryptHex = sm4.encryptHex(content);
        log.info("加密密文：" + encryptHex);
        String decryptStr = sm4.decryptStr(encryptHex, CharsetUtil.CHARSET_UTF_8);
        log.info("解密明文：" + decryptStr);
    }
}