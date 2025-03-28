package util.M4;

import java.io.UnsupportedEncodingException;

public class SM4UtilsTest {

    public static void main(String[] args) throws UnsupportedEncodingException {
        String plainText = "中科软";
        SM4Utils s = new SM4Utils();
        String cipherText = s.encryptData_ECB(plainText);
        System.out.println("ECB模式加密密文: " + cipherText);

        plainText = s.decryptData_ECB(cipherText);
        System.out.println("ECB模式解密明文: " + plainText);

        cipherText = s.encryptData_CBC(plainText);
        System.out.println("CBC模式加密密文: " + cipherText);

        plainText = s.decryptData_CBC(cipherText);
        System.out.println("CBC模式解密明文: " + plainText);

        String a = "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";
        String b = s.decryptData_CBC(a);
        System.out.println(b);
    }
}
