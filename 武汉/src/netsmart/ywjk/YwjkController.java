package netsmart.ywjk;

import net.sf.json.JSONObject;
import netsmart.ywjk.service.guidangService;
import netsmart.ywjk.service.jieqingService;
import netsmart.ywjk.service.zuofeiService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/ywjk/YwjkController")
public class YwjkController {
    private final Logger logger = Logger.getLogger(YwjkController.class.getName());

    /**
     * 1. 电子档案归档接口
     * @param request
     * @return
     */
    @RequestMapping(value = "/guidang", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String guidangData(HttpServletRequest request) {
        Map resultMap = null;
        String jsonStr = null;

        JSONObject jsonData = getParameters(request);
        this.logger.info("业务数据转json后的结果为：" + jsonData);

        try {
            Map dataMap = JSONObject.fromObject(jsonData);

            guidangService gds = new guidangService();
            resultMap = gds.dzdaGuiDang(dataMap);

            JSONObject jsonObject = JSONObject.fromObject(resultMap);
            jsonStr = jsonObject.toString();
        } catch (Exception e) {
            logger.error("接口调用异常001！", e);
        }


        return jsonStr;
    }


    /**
     * 2. 贷款结清状态同步接口
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/jieqing", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String jieqingData(HttpServletRequest request, HttpServletResponse response) {
        Map resultMap = null;

        JSONObject jsonData = getParameters(request);
        this.logger.info("业务数据转json后的结果为：" + jsonData);

        Map dataMap = JSONObject.fromObject(jsonData);

        jieqingService jqs = new jieqingService();
        resultMap = jqs.jieqingService(dataMap);

        JSONObject jsonObject = JSONObject.fromObject(resultMap);
        String jsonStr = jsonObject.toString();
        return jsonStr;
    }

    /**
     * 作废接口,暂未使用
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/zuofei", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String zuofeiData(HttpServletRequest request, HttpServletResponse response) {
        Map resultMap = null;

        JSONObject jsonData = getParameters(request);
        this.logger.info("业务数据转json后的结果为：" + jsonData);

        Map dataMap = JSONObject.fromObject(jsonData);

        zuofeiService zuofei = new zuofeiService();
        resultMap = zuofei.zuofeiData(dataMap);

        JSONObject jsonObject = JSONObject.fromObject(resultMap);
        String jsonStr = jsonObject.toString();
        return jsonStr;
    }


    /**
     * 3. 影像查看接口
     * @param request
     * @param response
     */
    @RequestMapping(value = "/queryData")
    @ResponseBody
    public void queryData(HttpServletRequest request, HttpServletResponse response) {

        String field01 = (String) request.getParameter("field01");
        String businessCode = (String) request.getParameter("business_code");
        String mode = "query";
        String userCode = (String) request.getParameter("user_code");
        String url = "/docAjxxJnxxCreateAction.do?mode=query&AJ_NAME=query&FLOW_CODE=0&AJ_BRANCH=999&AJ_SCANBRANCH=999&user=" + userCode + "&BUSINESS_CODE=" + businessCode + "&FIELD01=" + field01;

        try {
            request.getRequestDispatcher(url).forward(request, response);
        } catch (ServletException e) {
            e.printStackTrace();
            logger.error("档案查询接口异常001", e);
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("档案查询接口异常002", e);
        }

    }










//	@RequestMapping(value="/handle1")
//	public String handle1 ()
//	{
//		// 跳转到其他域，只能用重定向
//		String nextView = "http://www.baidu.com";
//		return "redirect:" + nextView;
//	}
//	
//	@RequestMapping(value="/handle2")
//	public String handle2 ()
//	{
//		// 跳转到本域其他地址，转发或重定向皆可
//		String nextView = "/docAjxxJnxxCreateAction.do?mode=query&AJ_NAME=query&FLOW_CODE=0&AJ_BRANCH=999&AJ_SCANBRANCH=999&user=libo&BUSINESS_CODE=xxxxxxxxx&FIELD01=xxxxxxxxxxxxxxx";
//		return "redirect:" + nextView;
//		
//	}


    public JSONObject getParameters(HttpServletRequest request) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), "UTF-8"));
            StringBuffer sb = new StringBuffer("");
            String temp = null;
            while ((temp = br.readLine()) != null) {
                sb.append(temp);
            }
            br.close();
            String acceptjson = sb.toString();
            this.logger.info("接收到业务系统的原始数据为：" + acceptjson);

            acceptjson = URLDecoder.decode(acceptjson, "UTF-8");
            logger.info("utf-8 转码后的数据为：" + acceptjson);


            JSONObject jso = null;
            if (acceptjson != "") {
            }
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
