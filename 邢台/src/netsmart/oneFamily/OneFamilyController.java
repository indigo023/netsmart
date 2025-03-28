package netsmart.oneFamily;

import database.DBExecuteMgr;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping({"/netsmart/oneFamily/OneFamilyController"})
public class OneFamilyController {
    @RequestMapping(value = {"/getTree"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String getTreeByIdentity(HttpServletRequest request) {
        String id = request.getParameter("id");
        String type = request.getParameter("type");
        String filedName = "";
        String ajName = "";


        if ("identity".equals(type)) {//身份证号码
            filedName = "field04";
            ajName = DBExecuteMgr.getFirstSQLFieldValue("select aj_name from loan_main_ajxx where " + filedName + "='" + id + "' order by create_time desc");
        } else if ("accumulation".equals(type)) {//个人公积金账号
            filedName = "field06";
            ajName = DBExecuteMgr.getFirstSQLFieldValue("select aj_name from loan_main_ajxx where " + filedName + "='" + id + "' order by create_time desc");
        } else if ("company".equals(type)) {//单位账号字段
            filedName = "field05";
            ajName = DBExecuteMgr.getFirstSQLFieldValue("select field08 from loan_main_ajxx where " + filedName + "='" + id + "' order by create_time desc");

        } else if ("developer".equals(type)) {//开发商编号
            filedName = "field20";
            ajName = DBExecuteMgr.getFirstSQLFieldValue("select FIELD21 from loan_main_ajxx where " + filedName + "='" + id + "' order by create_time desc");

        } else if ("project".equals(type)) {//项目编号
            filedName = "field18";
            ajName = DBExecuteMgr.getFirstSQLFieldValue("select FIELD19 from loan_main_ajxx where " + filedName + "='" + id + "' order by create_time desc");

        } else if ("building".equals(type)) {//楼盘编号
            filedName = "field16";
            ajName = DBExecuteMgr.getFirstSQLFieldValue("select FIELD17 from loan_main_ajxx where " + filedName + "='" + id + "' order by create_time desc");

        }
        List data = DBExecuteMgr.ExecuteSelectAllSQL2List("select AJ_CODE, AJ_NAME, AJ_DATE, AJ_TYPE from loan_main_ajxx where " + filedName + "='" + id + "'");
        Map<String, Object> result = new HashMap<>();
        result.put("name", ajName);
        result.put("data", data);
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = {"/getType"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String getType(HttpServletRequest request) {
        List data = DBExecuteMgr.ExecuteSelectAllSQL2List("select CODE, NAME from BASIC_DOC_INFO");
        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        return JSONObject.fromObject(result).toString();
    }
}
