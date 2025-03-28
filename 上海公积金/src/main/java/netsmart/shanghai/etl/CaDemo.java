package netsmart.shanghai.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import com.google.gson.JsonObject;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.util.FileBase64Utils;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CaDemo implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(CaDemo.class.getName());

    public static void main(String[] args) {
        String filePath = "E:\\桌面\\20240828-CA.txt"; // 替换为实际文件路径
        StringBuilder sb = new StringBuilder();

        try {
            // 逐行读取文件内容
            List<String> lines = Files.lines(Paths.get(filePath))
                    .collect(Collectors.toList());

            // 输出每一行的内容
            for (String line : lines) {
                sb.append(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        Map<String, String> param = BasicJsonUtil.getMapFromJson(sb.toString());
        if ("0".equals(param.get("ret_code"))) {
            String pdfparam = param.get("pdf").replace("\n","");
            String outFilePath = "E:\\桌面\\20240828-CA" + BasicStringUtil.getRandomTimeString(4) + ".pdf";
            FileBase64Utils.base64ToFile(pdfparam, outFilePath);
            System.out.println("File saved to: " + outFilePath);
        } else {
            log.error("签章失败！msg:    " + param.get("ret_msg"));
        }

    }

    @Override
    public int etlRun(EtlField etlField) {
        log.info("=======CA签章测试——————启动!=======");

        String caUrl = "http://192.168.3.60:80/seal/serverSign";
        String etlDesc = etlField.getEtlRunDesc();
        Map<String, String> paramMap = new HashMap<>();
        String filePath = "path/to/your/file.pdf";

        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("业务对接测试etl运行备注信息===" + etlDesc);
            paramMap.putAll(getMapFromString(etlDesc));

            if (!ObjectUtils.isEmpty(paramMap)) {
                filePath = paramMap.get("filePath");
            } else {
                log.error("业务归档etl运行备注信息转换Map失败===" + etlDesc);
            }
        }

        String base64Str = FileBase64Utils.fileToBase64(filePath);
        System.out.println("Base64 String: " + base64Str.length());
        String paramjson = callBgrsjk1(base64Str, paramMap);
        HttpPostUtil.writeTxt(paramjson, BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString() + "-CA-send.txt"));

        String content = HttpPostUtil.sendPost(caUrl, paramjson);

        HttpPostUtil.writeTxt(content, BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString() + "-CA-ret.txt"));
        Map<String, String> param = BasicJsonUtil.getMapFromJson(content);
        if ("0".equals(param.get("ret_code"))) {
            String pdfparam = param.get("pdf");
            String outFilePath = "/home/gjjadmin/" + BasicStringUtil.getRandomTimeString(4) + ".pdf";
            FileBase64Utils.base64ToFile(pdfparam, outFilePath);
            System.out.println("File saved to: " + outFilePath);
        } else {
            log.error("签章失败！msg:    " + param.get("ret_msg"));
            return 0;
        }


        return 1;
    }

    public String callBgrsjk1(String base64Pdf, Map<String, String> businessParam) {

        // 获取配置文件
        // ResourceBundle properties = ResourceBundle.getBundle("G:\\润乾pdf签章对接\\rqsoft_tq\\rqsoft_tq\\web\\WEB-INF\\classes\\rq.properties");
        String APP_KEY = "shgjj";
        String API_SECRET = "12345678";
        String STAMP_TYPE = "";
        String SEAL_STRATEGY_ID = "1";
        // 获取默认位置
        String position_x = "33000";
        String position_y = "23000";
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

    public static Map<String, String> getMapFromString(String input) {
        Map<String, String> map = new HashMap<>();


        try {
            // 去除字符串中的花括号和空格
            String cleanedInput = input.replace("{", "").replace("}", "").replace(" ", "").replace("\n", "");

            // 按逗号分割字符串
            String[] keyValuePairs = cleanedInput.split(",");

            // 创建一个HashMap来存储键值对
            map = new HashMap<>();

            // 遍历键值对数组，将每个键值对添加到map中
            for (String pair : keyValuePairs) {
                // 按等号分割键值对
                String[] entry = pair.split("=");

                // 检查数组长度，处理空值情况
                if (entry.length == 2) {
                    // 将键值对添加到map中
                    map.put(entry[0], entry[1]);
                } else if (entry.length == 1) {
                    // 将没有值的键值对添加到map中，值为空字符串
                    map.put(entry[0], "");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return map;
    }
}
