package netsmart.shanghai.etl;

import basic.BasicDateUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import com.google.gson.JsonObject;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.util.HttpPostUtil;
import netsmart.shanghai.util.SM4Utils;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.Map;

public class yewuDemo implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(yewuDemo.class.getName());

    public static void main(String[] args) {
        JsonObject jb1 = new JsonObject();
        String ywrq = BasicDateUtil.getCurrentDateString();
        System.out.println("ywrq = " + ywrq);

        jb1.addProperty("ywrq", "2024-04-16");
        System.out.println("查询归档数据清单");
        String data1 = SM4Utils.encrypt(jb1.toString(), "1234567890abcdef");
        System.out.println("data1 = " + data1);
        String a = "priKey=1234567890abcdef,\n" +
                "urlList=http://101.102.37.133:7003/tqgl2023/api/archive/getList,\n" +
                "urDetail=http://101.102.37.133:7003/tqgl2023/api/archive/getDetail,\n" +
                "ywrq=2024-04-15,\n" +
                "ywlsh=123456,\n" +
                "ywlxdm=123456";
        Map map = getMapFromString(a);
        System.out.println("map = " + map.size());
    }

    @Override
    public int etlRun(EtlField etlField) {
        log.info("=======业务对接测试——————启动!=======");

        String priKey = "1234567890abcdef";
        String urlList = "http://101.102.37.133:7003/tqgl2023/api/archive/getList";
        String urDetail = "http://101.102.37.133:7003/tqgl2023/api/archive/getDetail";
        String ywrq = BasicDateUtil.getCurrentDateString();
        String ywlsh = "123456";
        String ywlxdm = "123456";

        String etlDesc = etlField.getEtlRunDesc();
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("业务对接测试etl运行备注信息===" + etlDesc);

            Map<String, String> paramMap = getMapFromString(etlDesc);

            if (!ObjectUtils.isEmpty(paramMap)) {
                priKey = paramMap.get("priKey");
                urlList = paramMap.get("urlList");
                urDetail = paramMap.get("urDetail");
                ywrq = paramMap.get("ywrq");
                ywlsh = paramMap.get("ywlsh");
                ywlxdm = paramMap.get("ywlxdm");
            } else {
                log.error("业务归档etl运行备注信息转换Map失败===" + etlDesc);
            }
            System.out.println("备注获取结构化数据  = " + paramMap);
            System.out.println("——————查询归档数据清单——————");
            Map<String, String> map1 = new HashMap<>();
            map1.put("ywrq", ywrq);
            String data1 = BasicJsonUtil.getJsonFromMap(map1);
            System.out.println("请求参数 = " + data1);
            data1 = SM4Utils.encrypt(data1, priKey);
            System.out.println("加密后请求参数 = " + data1);
            String req1 = HttpPostUtil.sendPost(urlList, data1);
            System.out.println("查询归档文件数据结果 = " + req1);
            Map reqMap1 = BasicJsonUtil.getMapFromJson(req1);
            if ("200".equals(reqMap1.get("code"))) {
                req1 = SM4Utils.decrypt(String.valueOf(reqMap1.get("data")), priKey);
                System.out.println("解密后data = " + req1);
            } else {
                System.out.println("请求失败，错误信息 = " + reqMap1.get("message"));
            }


            System.out.println("——————查询归档文件数据——————");
            Map<String, String> map2 = new HashMap<>();
            map2.put("ywlsh", ywlsh);
            map2.put("ywlxdm", ywlxdm);
            String data2 = BasicJsonUtil.getJsonFromMap(map2);
            System.out.println("请求参数 = " + data2);
            data2 = SM4Utils.encrypt(data2, priKey);
            System.out.println("加密后请求参数 = " + data2);
            String req2 = HttpPostUtil.sendPost(urDetail, data2);
            System.out.println("查询归档文件数据结果 = " + req2);

            Map reqMap2 = BasicJsonUtil.getMapFromJson(req2);
            if ("200".equals(reqMap2.get("code"))) {
                req2 = SM4Utils.decrypt(String.valueOf(reqMap2.get("data")), priKey);
                System.out.println("解密后data = " + req2);
            } else {
                System.out.println("请求失败，错误信息 = " + reqMap2.get("message"));
            }

        }

        return 1;
    }

    public static Map<String, String> getMapFromString(String input) {
        Map<String, String> map = null;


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
