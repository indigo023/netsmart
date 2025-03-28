import java.util.HashMap;
import java.util.Map;

public class DoubleTest {
    public static void main(String[] args) {
        double a = 20.6665;
        String c=null;
        Map map = new HashMap<>();
        map.put("a",a);
        map.put("c",c);
        String b= "";
        b= String.valueOf(map.get("c"));
        System.out.println(b);
    }
}
