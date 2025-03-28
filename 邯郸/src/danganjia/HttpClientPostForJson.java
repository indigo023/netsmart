package danganjia;

import net.sf.json.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.ParseException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


public class HttpClientPostForJson  {

    public static void main(String[] args) {

        Map postMap=new HashMap();
        //打开物证所在方位
//        postMap.put("QuNo",2);//区号
//        postMap.put("ColNo",1);//列号
//        postMap.put("LeNo",3);//节号
//        postMap.put("DivNo",3);//层号
//        postMap.put("ZyNo",2);//（1左2右）
//        String url = "http://192.0.2.193:16000/IntelligentCabinetAPIServer/OpenCol";


        //合架
//         String url ="http://192.0.2.195:16000/IntelligentCabinetAPIServer/Reset";
//         postMap.put("StoreCode","12345678");
//         postMap.put("QuNo",1);
//


//        //获取密集架实时状态
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",3);
//        String url = "http://192.0.2.195:16000/IntelligentCabinetAPIServer/ReportStatus";

        //获取密集架信息
        postMap.put("StoreCode","12345678");
        postMap.put("QuNo",2);
        String url = "http://192.0.2.193:16000/IntelligentCabinetAPIServer/ReportInfo";

        //密集架左移
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",1);
//        postMap.put("ColNo",13);
//        String url = "http://192.0.2.192:16000/IntelligentCabinetAPIServer/MoveLeft";

        //密集架右移
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",1);
//        postMap.put("ColNo",12);
//        String url = "http://192.0.2.192:16000/IntelligentCabinetAPIServer/MoveRight";

        //密集架停止移动
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",1);
//        String url = "http://192.0.2.192:16000/IntelligentCabinetAPIServer/StopMove";

        //锁定密集架
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",1);
//        String url = "http://192.0.2.192:16000/IntelligentCabinetAPIServer/Lock";

        //解锁密集架
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",1);
//        String url = "http://192.0.2.192:16000/IntelligentCabinetAPIServer/unLock";


        //密集架通风
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",1);
//        String url = "http://192.0.2.192:16000/IntelligentCabinetAPIServer/Vent";

        //唤醒密集架
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",1);
//        String url = "http://192.0.2.192:16000/IntelligentCabinetAPIServer/Awake";

        //密集架休眠
//        postMap.put("storeCode","12345678");
//        postMap.put("QuNo",1);
//        String url = "http://192.0.2.192:16000/IntelligentCabinetAPIServer/Sleep";

        //设置密集架参数


        JSONObject jsonObject = JSONObject.fromObject(postMap);
        System.out.println("调用链接："+url);
        System.out.println("请求json数据:"+jsonObject);
        String result = doPostForJson(url,jsonObject);
        System.out.println("result:"+result);

//        //如果返回的对象为json，需将字符串转换为json
//        JSONObject responsejson = JSONObject.fromObject(result);
//        System.out.println(responsejson);
    }


    public static String doPostForJson(String url, JSONObject jsonParams) {
        // 获得Http客户端
        CloseableHttpClient closeableHttpClient = HttpClients.createDefault();

        // 创建Post请求
        HttpPost httpPost = new HttpPost(url);

        httpPost.setHeader("Content-Type", "application/json");

         // 响应模型
        CloseableHttpResponse closeableHttpResponse = null;
        try {
            StringEntity entity = new StringEntity(jsonParams.toString(), "utf-8");
            entity.setContentEncoding("utf-8");
            entity.setContentType("application/json");
            //post请求是将参数放在请求体里面传过去的;这里将entity放入post请求体中
            httpPost.setEntity(entity);

            //执行post请求
            closeableHttpResponse = closeableHttpClient.execute(httpPost);
            String strRequest = "";
            if (null != closeableHttpResponse && !"".equals(closeableHttpResponse)) {
                if (closeableHttpResponse.getStatusLine().getStatusCode() == 200) {
                    //获取响应实体
                    HttpEntity httpEntity = closeableHttpResponse.getEntity();
                    strRequest = EntityUtils.toString(httpEntity);
                } else {
                    strRequest = "Error Response" + closeableHttpResponse.getStatusLine().getStatusCode();
                }
            }
            return strRequest;

        } catch (ClientProtocolException e) {
            e.printStackTrace();
            return "协议异常";
        } catch (ParseException e) {
            e.printStackTrace();
            return "解析异常";
        } catch (IOException e) {
            e.printStackTrace();
            return "传输异常";
        } finally {
            try {
                if (closeableHttpClient != null) {
                    closeableHttpClient.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
