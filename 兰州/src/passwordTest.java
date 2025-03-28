import basic.BasicHmacMd5;
import storeMgr.AESUtils;
import storeMgr.CheckPasswordUtil;

public class passwordTest {
    public static void main(String[] args) {
         String keyIvStr = "['1234123412ABCDEF','ABCDEF1234123412']";

        String str4 = "888888";
        String username = "cBnUqt9OdVIUs28dK+kkqg==";
        String password = "F8873D7F4756F72EA933B1804F13279C";
        String a = BasicHmacMd5.HMAC_MD5("1300", str4);
        System.out.println(a);
        String b= AESUtils.decrypt(password,keyIvStr.trim());
        System.out.println(b);

        if (CheckPasswordUtil.checkPasswordLength(str4, "8", "12")) {
            if (CheckPasswordUtil.isSpecialChar(str4)) {
                if (CheckPasswordUtil.HasDigit(str4)) {
                    System.out.println(true);
                } else {
                    System.out.println("66666666666666666");

                }
            } else {
                System.out.println("555555555555");

            }
        } else {
            System.out.println("444444444444444");

        }
    }
}
