import java.nio.charset.Charset;

public class charTest {
    public static void main(String[] args) {

        String a= "b0b2d5d9c5f32cc1f5b7bcb7bc";
        System.out.println(unsignedCharStringToByteArrayToString(a));
    }

    /**
     * 将经过C语言中unsigned char类型转换后的字符串转换回来
     * @param hexString unsigned char类型字符串
     * @return
     */
    public static String unsignedCharStringToByteArrayToString(String hexString) {
        byte[] bytes = new byte[hexString.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int index = i * 2;
            bytes[i] = (byte) ((Character.digit(hexString.charAt(index), 16) << 4)
                    + Character.digit(hexString.charAt(index + 1), 16));
        }
        return new String(bytes, Charset.forName("GBK"));
    }



}
