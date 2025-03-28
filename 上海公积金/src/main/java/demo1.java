import basic.BasicEndecryptString;

public class demo1 {
    public static void main(String[] args) {

        String pw = "DZDAgjj$123";

        BasicEndecryptString end = new BasicEndecryptString();

        pw = end.EncodeString(pw);
        System.out.println("pw = " + pw);
        pw = end.DecodeString(pw);
        System.out.println("pw = " + pw);
    }
}
