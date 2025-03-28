import java.util.HashMap;
import java.util.Map;

public class castTest {
    public static void main(String[] args) {
        int i = 5;
        Map map = new HashMap<>();
        map.put("1", i);
        String a = String.valueOf(map.get("1"));
        System.out.println(a);

    }
}
