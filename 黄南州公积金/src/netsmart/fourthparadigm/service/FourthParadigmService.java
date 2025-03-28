package netsmart.fourthparadigm.service;

import net.sf.json.JSONObject;
import netsmart.sys.util.HttpUtils;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FourthParadigmService {
    public static String fulltextDiscern(File file) throws IOException {
        String base64 = Base64.encodeBase64String(FileUtils.readFileToByteArray(file));
        return fulltextDiscern(base64);
    }

    public static String fulltextDiscern(String base64) {
        String addrPost = systemConfigMgr.getConfigString("OCR");
        String addr = String.valueOf(addrPost) + "/lab/ocr/predict/general";
        Map<Object, Object> data = new HashMap<>();
        data.put("scene", "chinese_print");
        data.put("image", base64);
        Map<Object, Object> parameters = new HashMap<>();
        parameters.put("det", "mrcnn-v5-faster");
        parameters.put("rotateupright", Boolean.valueOf(false));
        parameters.put("recog", "transformer-v2.8-gamma-faster");
        parameters.put("vis_flag", Boolean.valueOf(false));
        data.put("parameters", parameters);
        String result = HttpUtils.sendPostString(addr, JSONObject.fromObject(data).toString());
        try {
            JSONObject res = JSONObject.fromObject(result);
            if ("success".contentEquals(res.getString("status")))
                return res.getJSONObject("data").getJSONArray("result").getJSONObject(0).toString();
        } catch (Exception e) {
            System.out.println("----------------数据不全，无法解析成JSON对象------------------");
            System.out.println(result);
        }
        return result;
    }

    public static void main(String[] args) throws IOException {
        String result = FileUtils.readFileToString(new File("E:\\workspace_python\\ROOTServer\\ROOT\\test2.json"));
        JSONObject res = JSONObject.fromObject(result);
        if ("success".contentEquals(res.getString("status"))) {
            JSONObject json = new JSONObject();
            System.out.println("OCR响应成功");
            json.put("data", res.getJSONObject("data").getJSONArray("result").getJSONObject(0).get("data"));
            json.put("boxes", res.getJSONObject("data").getJSONObject("json").getJSONObject("raw_result").get("boxes"));
            String ocrDiscern = json.toString();
            JSONObject json22 = JSONObject.fromObject(ocrDiscern);
            if (json22 != null) {
                System.out.println(">>>>>>>>>>>>>>>>>>>>>>>>>>>>初步结果>>>>>>>>>>>>>>>>>>>>");
                List dataList = (List)json22.get("data");
                System.out.println(dataList);
                List posList = (List)json22.get("boxes");
                System.out.println(posList);
            }
        }
    }

    public static String ocrClassify(File file, String sceneCode) throws IOException {
        String base64 = Base64.encodeBase64String(FileUtils.readFileToByteArray(file));
        return ocrClassify(base64, sceneCode);
    }

    public static String ocrClassify(String base64, String classify) {
        String addrPost = systemConfigMgr.getConfigString("OCR");
        String addr = String.valueOf(addrPost) + "/lab/ocr/predict/ticket";
        Map<Object, Object> data = new HashMap<>();
        data.put("scene", classify);
        data.put("image", base64);
        Map<Object, Object> parameters = new HashMap<>();
        parameters.put("vis_flag", Boolean.valueOf(false));
        parameters.put("edge_size", Integer.valueOf(1056));
        data.put("parameters", parameters);
        String result = HttpUtils.sendPostString(addr, JSONObject.fromObject(data).toString());
        result = result.replaceAll("class", "php");
        try {
            JSONObject res = JSONObject.fromObject(result);
            if ("success".contentEquals(res.getString("status")))
                return res.getJSONObject("data").get("php").toString();
        } catch (Exception e) {
            System.out.println("----------------数据不全，无法解析成JSON对象------------------");
            System.out.println(result);
        }
        return result;
    }

    public static String ocrClassify2(String base64, String sceneCode) {
        return ocrClassify(base64, sceneCode);
    }

    public static String ocrDiscern(File file, String sceneCode) throws IOException {
        String base64 = Base64.encodeBase64String(FileUtils.readFileToByteArray(file));
        return ocrDiscern(base64, sceneCode);
    }

    public static String ocrDiscern(String base64, String sceneCode) {
        String addrPost = systemConfigMgr.getConfigString("OCR");
        String addr = String.valueOf(addrPost) + "/lab/ocr/predict/ticket";
        Map<Object, Object> data = new HashMap<>();
        data.put("scene", sceneCode);
        data.put("image", base64);
        Map<Object, Object> parameters = new HashMap<>();
        parameters.put("vis_flag", Boolean.valueOf(false));
        data.put("parameters", parameters);
        String result = HttpUtils.sendPostString(addr, JSONObject.fromObject(data).toString());
        try {
            JSONObject res = JSONObject.fromObject(result);
            if ("success".contentEquals(res.getString("status"))) {
                res.getJSONObject("data").getJSONObject("json").getJSONObject("raw_result").getJSONArray("boxes").toString();
                return res.getJSONObject("data").getJSONArray("result").getJSONObject(0).toString();
            }
        } catch (Exception e) {
            System.out.println("----------------数据不全，无法解析成JSON对象------------------");
            System.out.println(result);
        }
        return result;
    }

    public static String ocrDiscern_base64(String base64, String sceneCode) {
        return ocrDiscern2(base64, sceneCode);
    }

    public static String ocrDiscern2(String base64, String sceneCode) {
        String addrPost = systemConfigMgr.getConfigString("OCR");
        String addr = String.valueOf(addrPost) + "/lab/ocr/predict/ticket";
        Map<Object, Object> data = new HashMap<>();
        data.put("scene", sceneCode);
        data.put("image", base64);
        Map<Object, Object> parameters = new HashMap<>();
        parameters.put("vis_flag", Boolean.valueOf(false));
        data.put("parameters", parameters);
        String result = HttpUtils.sendPostString(addr, JSONObject.fromObject(data).toString());
        System.out.println("OCR响应数据================================>>>>>>>>>");
        System.out.println(result);
        System.out.println("数据如上================================>>>>>>>>>");
        try {
            JSONObject res = JSONObject.fromObject(result);
            if ("success".contentEquals(res.getString("status"))) {
                JSONObject json = new JSONObject();
                json.put("data", res.getJSONObject("data").getJSONArray("result").getJSONObject(0).get("data"));
                json.put("boxes", res.getJSONObject("data").getJSONObject("json").getJSONObject("raw_result").get("boxes"));
                json.put("rotate_angle", res.getJSONObject("data").getJSONObject("json").getJSONObject("general_ocr_res").get("rotate_angle"));
                return json.toString();
            }
        } catch (Exception e) {
            System.out.println("----------------数据不全，无法解析成JSON对象------------------");
            System.out.println(result);
        }
        return null;
    }
}
