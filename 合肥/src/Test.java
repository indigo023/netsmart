import net.sf.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

public class Test {
    public static void main(String[] args) {
        Map map = new HashMap<String,Object>();
        Map map1 = new HashMap<String,String>();
        map1.put("id","123");
        map1.put("dsa","123");
        map1.put("sad","123");

        map.put("param",map1);
        JSONObject j = new JSONObject();
        j.putAll(map);


        org.json.JSONObject json = new org.json.JSONObject();
        json.put("bank01", "bank01");
        json.put("bank03", "bank03");
        json.put("bank04", "bank04");
        json.put("bank05", "bank05");

        //String password = "handangjj123";
        //加密
        String content = json.toString();
        System.out.println("---请求报文---" + content);
        System.out.println(j);


        SimpleDateFormat sdf= new SimpleDateFormat("HHmmss");

        int time = Integer.parseInt(sdf.format(System.currentTimeMillis()));
        System.out.println(time);
        if(time > 70000 || time < 190000){
            System.out.println("11111");
        }

    }
}
