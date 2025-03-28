package netsmart.sjdp;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/sjdp/ShuJuDaPingController")
public class ShuJuDaPingController {
    private Logger logger = Logger.getLogger(ShuJuDaPingController.class.getName());


    @RequestMapping(value = "/getData", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String getData(HttpServletRequest request) {
        String code = "";
        String message = "";
        String value = "";
        Map<String, String> resMap = new HashMap<>();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(ShuJuDaPingController.class.getName());
        String id = request.getParameter("id");
        String func = request.getParameter("func");
        logger.info("进入数据大屏，入参为：id：" + id + ",func:" + func);

        if (BasicStringUtil.isNotNullString(id, func)) {

            value = dbTran.getFirstSQLFieldValue("SELECT VALUE FROM SHU_JU_DA_PING WHERE ID = '" + id + "' AND CODE = '" + func + "'");
            if (BasicStringUtil.isNotNullString(value)) {
                code = "1";
                message = "获取成功";
            } else {
                code = "0";
                message = "获取失败";
            }


        } else {
            code = "0";
            message = "部分参数为空id：" + id + ",func:" + func;
        }
        resMap.put("code",code);
        resMap.put("message",message);
        resMap.put("value",value);
        return JSONObject.fromObject(resMap).toString();

    }


}
