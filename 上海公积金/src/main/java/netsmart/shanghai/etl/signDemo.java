package netsmart.shanghai.etl;

import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class signDemo implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(signDemo.class.getName());

    final String URL = "http://101.102.72.1:5000";

    public static String base64ToString(String base64Encoded) {
        // 获取Base64的Decoder实例
        Base64.Decoder decoder = Base64.getDecoder();

        // 对Base64编码的字符串进行解码
        byte[] decodedBytes = decoder.decode(base64Encoded);

        // 返回解码后的字符串
        return new String(decodedBytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    public static String stringToBase64(String input) {
        // 获取Base64的Encoder实例
        Base64.Encoder encoder = Base64.getEncoder();

        // 将字符串转换成字节数组
        byte[] inputBytes = input.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        // 对字节数组进行Base64编码
        byte[] encodedBytes = encoder.encode(inputBytes);

        // 返回编码后的字符串
        return new String(encodedBytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
       /* String originalString = "Hello, World!";
        String encodedString = stringToBase64(originalString);
        System.out.println("Original: " + originalString);
        System.out.println("Encoded : " + encodedString);
        String decodedString = base64ToString("MTIz");
        System.out.println("Decoded : " + decodedString);*/


        String a="signUrl=http://101.102.72.1:5000/svs/api/signData,\n" +
                "verifySignUrl=http://101.102.72.1:5000/svs/api/verifySignedData,\n" +
                "certAlias=101.102.72.1,\n" +
                "b64OriginData=123456,\n" +
                "dataFormat=default";

        signDemo signDemo = new signDemo();
        EtlField etlField = new EtlField();
        etlField.setEtlRunDesc(a);
        signDemo.etlRun(etlField);

    }

    @Override
    public int etlRun(EtlField etlField) {
        log.info("=======数据签名测试——————启动!=======");

        String signUrl = URL + "/svs/api/signData";
        String verifySignUrl = URL + "/svs/api/verifySignedData";
        String certAlias = "101.102.37.198";
        String b64OriginData = "cesces";
        String dataFormat = "text";

        String etlDesc = etlField.getEtlRunDesc();
        Map<String, String> paramMap;

        if (BasicStringUtil.isNotNullString(etlDesc)) {
            paramMap = getMapFromString(etlDesc);
            log.info("数据签名测试etl运行备注信息===" + etlDesc);
            if (!ObjectUtils.isEmpty(paramMap)) {
                signUrl = paramMap.get("signUrl");
                verifySignUrl = paramMap.get("verifySignUrl");
                certAlias = paramMap.get("certAlias");
                b64OriginData = paramMap.get("b64OriginData");
                dataFormat = paramMap.get("dataFormat");
            } else {
                log.error("数据签名etl运行备注信息转换Map失败===" + etlDesc);
            }
            System.out.println("备注结构化数据  = " + paramMap);

        }
        System.out.println("b64OriginData   1 = " + b64OriginData);

        b64OriginData = stringToBase64(b64OriginData);

        System.out.println("b64OriginData   2 = " + b64OriginData);
        System.out.println("—————数据签名——————");
        Map<String, String> headerMap = new HashMap<>();
        headerMap.put("content-type", "application/json;charset=utf-8");
        headerMap.put("dataFormat", dataFormat);

        Map<String, String> reqMap = new HashMap<>();
        reqMap.put("b64OriginData", b64OriginData);
        reqMap.put("certAlias", certAlias);
        System.out.println("数据签名请求参数 = " + reqMap);
        String resJson = HttpPostUtil.sendPost(signUrl, BasicJsonUtil.getJsonFromMap(reqMap));

        System.out.println("数据签名返回结果 = " + resJson);
        Map resMap = BasicJsonUtil.getMapFromJson(resJson);

        if ("0".equals(resMap.get("errorCode"))) {
            System.out.println("签名成功");
            System.out.println("数据签名结构化数据 = " + resMap);
            System.out.println("—————数据签名验证——————");

            reqMap.clear();
            reqMap.put("b64OriginData", b64OriginData);
            reqMap.put("certAlias", certAlias);
            reqMap.put("serviceName", "default");
            reqMap.put("b64SignedData", String.valueOf(resMap.get("b64SignedData")));

            System.out.println("数据验签请求参数 = " + reqMap);

            resJson = HttpPostUtil.sendPost(verifySignUrl, BasicJsonUtil.getJsonFromMap(reqMap));

            resMap = BasicJsonUtil.getMapFromJson(resJson);
            if ("0".equals(resMap.get("errorCode"))) {
                System.out.println("验签成功");
                System.out.println("数据验签结构化数据 = " + resMap);
            } else {
                System.out.println("请求失败，错误信息 = " + resMap.get("message"));
            }

        } else {
            System.out.println("请求失败，错误信息 = " + resMap.get("message"));
        }


        return 1;
    }

    public static Map<String, String> getMapFromString(String input) {
        Map<String, String> map;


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
