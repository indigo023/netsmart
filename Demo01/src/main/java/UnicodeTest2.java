import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class UnicodeTest2 {
    public static void main(String[] args) throws JSONException {
        //创建JSONObject对象
        JSONObject json = new JSONObject();
        //向json中添加数据
        json.put("username", "wanglihong");
        json.put("height", 12.5);
        json.put("age", 24);
        //创建JSONArray数组，并将json添加到数组
        JSONArray array = new JSONArray();
        array.put(json);

        //转换为字符串
        String jsonStr = array.toString();
        System.out.println(jsonStr);
    }
}


