package netsmart.shanghai.util;

import com.google.gson.JsonObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class CaUtil {
    /**
     * 组装签章接口入参
     * @param base64Pdf 待盖章PDF文件base64
     * @param businessParam 额外参数
     * @return 盖章后PDF文件base64
     */
    public static String callBgrsjk1(String base64Pdf, Map<String, String> businessParam) {

        // 获取配置文件
        // ResourceBundle properties = ResourceBundle.getBundle("G:\\润乾pdf签章对接\\rqsoft_tq\\rqsoft_tq\\web\\WEB-INF\\classes\\rq.properties");
        String APP_KEY = "shgjj";
        String API_SECRET = "12345678";
        String STAMP_TYPE = "";
        String SEAL_STRATEGY_ID = "1";
        // 获取默认位置
        String position_x = "28000";
        String position_y = "18000";
        // 多页签章 默认为false 不支持，若要开启  加 multiplePages = true
        String multiplePages = "false";
        if (businessParam.containsKey("multiplePages")) {
            multiplePages = businessParam.get("multiplePages");
        }
        //默认透明度
        String alpha = "5";
        // 以下必须参数
        JsonObject jsonobj = new JsonObject();
        //是否有位置参数
        if (businessParam.containsKey("position_x") && businessParam.containsKey("position_y")) {
            position_x = businessParam.get("position_x");
            position_y = businessParam.get("position_y");
        }
        if (businessParam.containsKey("alpha")) {
            alpha = businessParam.get("alpha");
        }
        if (businessParam.containsKey("seal_strategy_id")) {
            SEAL_STRATEGY_ID = businessParam.get("seal_strategy_id");
        }
        // 根据参数类型 选择章的类型 。 #TODO

        // url 地址
        String content = null;

        // 平台分配的API Key
        jsonobj.addProperty("api_key", APP_KEY);
        // 平台分配的API Secret
        jsonobj.addProperty("api_secret", API_SECRET);

        // --签章信息seal
        JsonObject sealJson = new JsonObject();
        sealJson.addProperty("document_no", "1231121218392322322");
        // -- 图片 --   可选--  不可用
        // sealJson.addProperty("picture", base64Convert.ioToBase64("D:\\A_personal\\高清壁纸\\d71108a58f81cd1e884c5db9901d1719.jpg"));
        //sealJson.addProperty("seal_strategy_id","1");
        sealJson.addProperty("seal_strategy_id", SEAL_STRATEGY_ID);
        // Base64编码后的PDF文件数据

        //sealJson.addProperty("pdf", base64Convert.ioToBase64("C:\\Users\\fanbaodan\\Desktop\\12\\TP04266_12 Dinosaurs_Sticker_UKIT(7)2_split.pdf"));
        sealJson.addProperty("pdf", base64Pdf);

        // 盖章位置信息
        sealJson.addProperty("type", "position");

        // ----position
        JsonObject positionJson = new JsonObject();
        positionJson.addProperty("page", "1");
        // 这个坐标的范围是  0-50000
        positionJson.addProperty("x", position_x);
        positionJson.addProperty("y", position_y);
        sealJson.add("position", positionJson);
//
        //--- keyword
        JsonObject keywordJson = new JsonObject();
        keywordJson.addProperty("page", "1");
        //%e4%b8%8a%e6%b5%b7%e5%b8%82%e5%85%ac%e7%a7%af%e9%87%91%e7%ae%a1%e7%90%86%e4%b8%ad%e5%bf%83
        //keywordJson.addProperty("content", new String("公积金管理中心".getBytes("gbk"),"utf-8"));%e7%89%b9%e6%ad%a4%e8%af%81%e6%98%8e
        keywordJson.addProperty("content", "2019");
        sealJson.add("keyword", keywordJson);
        // -- 时间 暂时不用 默认系统当前时间
        SimpleDateFormat smft = new SimpleDateFormat("yyyyMMddHHmmss");
        //String times = smft.format(new Date());
        //System.out.println(times);
        sealJson.addProperty("time", smft.format(new Date()));
        // -- pdf旋转角度
        //sealJson.addProperty("degree", "180");
        // -- 是否骑缝盖章
        //sealJson.addProperty("perforation", "true");
        // --图章透明设置，1-10，透明度依次递减
        sealJson.addProperty("alpha", alpha);
        //  支持多页签章，值：true和false。
        sealJson.addProperty("perpagevisible", multiplePages);
        //System.out.println("111="+sealJson.toString());

        jsonobj.add("seal", sealJson);
        return jsonobj.toString();
    }

}
