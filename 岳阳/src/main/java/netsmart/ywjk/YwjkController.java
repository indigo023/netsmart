package netsmart.ywjk;

import net.sf.json.JSONObject;
import netsmart.ywjk.service.guidangService;
import netsmart.ywjk.service.jieqingService;
import netsmart.ywjk.service.zuofeiService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLDecoder;
import java.util.Map;

@Controller
@RequestMapping({"/netsmart/ywjk/YwjkController"})
public class YwjkController {
    private final Logger logger = Logger.getLogger(netsmart.ywjk.YwjkController.class.getName());

    @RequestMapping(value = {"/guidang"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String guidangData(HttpServletRequest request) {
        Map resultMap = null;
        String jsonStr = null;
        JSONObject jsonData = getParameters(request);
        this.logger.info("业务数据转json后的结果为：" + jsonData);
        try {
            JSONObject jSONObject1 = JSONObject.fromObject(jsonData);
            this.logger.info("进入作废接口YwjkController-------");
            guidangService gds = new guidangService();
            resultMap = gds.dzdaGuiDang((Map)jSONObject1);
            JSONObject jsonObject = JSONObject.fromObject(resultMap);
            jsonStr = jsonObject.toString();
        } catch (Exception e) {
            this.logger.error("接口调用异常001！", e);
        }
        return jsonStr;
    }

    @RequestMapping(value = {"/jieqing"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String jieqingData(HttpServletRequest request, HttpServletResponse response) {
        Map resultMap = null;
        JSONObject jsonData = getParameters(request);
        this.logger.info("业务数据转json后的结果为：" + jsonData);
        JSONObject jSONObject1 = JSONObject.fromObject(jsonData);
        jieqingService jqs = new jieqingService();
        resultMap = jqs.jieqingService((Map)jSONObject1);
        JSONObject jsonObject = JSONObject.fromObject(resultMap);
        String jsonStr = jsonObject.toString();
        return jsonStr;
    }

    @RequestMapping(value = {"/zuofei"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String zuofeiData(HttpServletRequest request, HttpServletResponse response) {
        Map resultMap = null;
        JSONObject jsonData = getParameters(request);
        this.logger.info("业务数据转json后的结果为：" + jsonData);
        JSONObject jSONObject1 = JSONObject.fromObject(jsonData);
        zuofeiService zuofei = new zuofeiService();
        resultMap = zuofei.zuofeiData((Map)jSONObject1);
        JSONObject jsonObject = JSONObject.fromObject(resultMap);
        String jsonStr = jsonObject.toString();
        return jsonStr;
    }

    public JSONObject getParameters(HttpServletRequest request) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader((InputStream)request.getInputStream(), "UTF-8"));
            StringBuffer sb = new StringBuffer("");
            String temp = null;
            while ((temp = br.readLine()) != null)
                sb.append(temp);
            br.close();
            String acceptjson = sb.toString();
            this.logger.info("接收到业务系统的原始数据为：" + acceptjson);
            acceptjson = URLDecoder.decode(acceptjson, "UTF-8");
            this.logger.info("utf-8 转码后的数据为：" + acceptjson);
            JSONObject jso = null;
            return JSONObject.fromObject(acceptjson);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            this.logger.info("接收业务系统传递过来的参数，失败了001！", e);
        } catch (IOException e) {
            this.logger.info("接收业务系统传递过来的参数失败了002", e);
            e.printStackTrace();
        }
        return null;
    }
}
