package wt.dzgjj;

import basic.BasicParamString;
import basic.BasicStringUtil;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;
import util.CommonUtil;
import util.ParameterUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class TransDataToNWAction implements AjaxJsonInterface {

    private static final Logger logger = Logger.getLogger("wt.bzgjj.TransDataToNWAction");
    private static String code = "0";
    private static String message = "转移档案失败";
    private String urlstr = systemConfigMgr.getConfigString("nwhostAddr")
            + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode={:ACTION_NAME}&JsFrame=miniui&vailduserlogin=false&field01={:FIELD01}&business_code={:BUSINESS_CODE}";

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        JSONObject reqJson = null;
        Map resultMap = new HashMap();
        try {
            reqJson = ParameterUtil.getParameters(arg1);
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        urlstr = BasicParamString.getParseString(urlstr, reqJson);
        logger.info(urlstr);
        JSONObject jsonText = CommonUtil.getJson(urlstr);
        if ("1".equals(jsonText.get("code").toString())) {
            message = "操作成功";
            code = "1";
            if (BasicStringUtil.isNotNullString((String) jsonText.get("data"))) {
                resultMap.put("data", jsonText.get("data"));
            }
        } else {
            message = "操作失败";
            code = "0";
        }
        resultMap.put("code", code);
        resultMap.put("message", message);
        System.out.println(resultMap);
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }


}
