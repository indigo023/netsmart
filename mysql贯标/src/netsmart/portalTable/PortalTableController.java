package netsmart.portalTable;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import netsmart.portalTable.service.PortalTableService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/portalTable/PortalTableController")
public class PortalTableController {
    @RequestMapping(value = "/init", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String init(HttpServletRequest request){
        String action = request.getParameter("action");
        String page = request.getParameter("page");
        String limit = request.getParameter("limit");
        String id = request.getParameter("id");
        String userCode = (String)request.getSession().getAttribute("SessionUserCode");
        Map<String, Object> data = new HashMap();
        String sql = "SELECT * FROM THINGS_PROFILE";
        if ("getDocIP".equals(action)) {
            data.put("docsvraddr", systemConfigMgr.getConfigString("docsvrconfig.docsvraddr"));
            data.put("docsvrport", systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
            data.put("docsvrcode", systemConfigMgr.getConfigString("docsvrconfig.docsvrcode"));
            return JSONObject.fromObject(data).toString();
        } else if ("getServerIP".equals(action)) {
            data.put("localServerAddress", systemConfigMgr.getConfigString("localServerAddress"));
            data.put("defaultLoginUser", systemConfigMgr.getConfigString("defaultLoginUser"));
            return JSONObject.fromObject(data).toString();
        } else {
            if ("backlog".equals(action)) {
                DBExecuteTranInterface dbTran = new DBExecuteTranMgr("bzgjj.controller.PortalTableController");
                PortalTableService.syncBacklog(dbTran, userCode);
                sql = sql + " WHERE FLAG IN (0)";
            } else if ("havaDone".equals(action)) {
                sql = sql + " WHERE FLAG IN (12,22,32)";
            } else if ("haveClose".equals(action)) {
                sql = sql + " WHERE IS_OVER='1'";
            } else if ("getTotal".equals(action)) {
                String sql1 = "SELECT COUNT(*) FROM THINGS_PROFILE WHERE FLAG IN (0)";
                sql1 = sql1 + " AND CREATOR='" + userCode + "' ";
                String sql2 = "SELECT COUNT(*) FROM THINGS_PROFILE WHERE FLAG IN (12,22,32)";
                sql2 = sql2 + " AND CREATOR='" + userCode + "' ";
                String sql3 = "SELECT COUNT(*) FROM THINGS_PROFILE WHERE IS_OVER='1'";
                sql3 = sql3 + " AND CREATOR='" + userCode + "' ";
                String backlog = DBExecuteMgr.getFirstSQLFieldValue(sql1);
                String havaDone = DBExecuteMgr.getFirstSQLFieldValue(sql2);
                String haveClose = DBExecuteMgr.getFirstSQLFieldValue(sql3);
                data.put("backlog", backlog);
                data.put("havaDone", havaDone);
                data.put("haveClose", haveClose);
                return JSONObject.fromObject(data).toString();
            }

            sql = sql + " AND CREATOR='" + userCode + "' ";
            if (BasicStringUtil.isNotNullString(id)) {
                sql = sql + " AND PK_MARK=" + id + " ";
            }

            sql = sql + " order by ID";
            int count = DBExecuteMgr.getRowCount(sql);
            data.put("code", "0");
            data.put("msg", "");
            data.put("count", count);
            if (BasicStringUtil.isNullString(page)) {
                page = "1";
            }

            int start = (Integer.valueOf(page) - 1) * Integer.valueOf(limit);
            List<Map<String, Object>> list = new ArrayList();
            Map<String, Object> all = DBExecuteMgr.ExecuteSelectSQL(sql, start, Integer.valueOf(limit));

            for(int i = 1; i < all.size(); ++i) {
                Map<String, Object> temp = (Map)all.get(String.valueOf(i + start));
                temp.put("FLAG1", temp.get("FLAG"));
                temp.put("FLAG", PortalTableService.AJXX_FLAGS.get("" + temp.get("FLAG")));
                temp.put("CATEGORY", this.getThingsType("" + temp.get("CATEGORY")));
                if ("1".equals(temp.get("CATEGORY"))) {
                    String aj_code = (String)temp.get("CATEGORY");
                    String type_id = DBExecuteMgr.getFirstSQLFieldValue("SELECT PARENT_ID FROM BASIC_DOC_INFO WHERE CODE=(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + aj_code + "')");
                    temp.put("TYPE_ID", type_id);
                }

                temp.put("NUM", start + i);
                list.add(temp);
            }

            data.put("data", list);
            return JSONObject.fromObject(data).toString();
        }
    }

    private String getThingsType(String type) {
        if ("1".equals(type)) {
            return "案卷";
        } else {
            return "2".equals(type) ? "交接单" : "";
        }
    }

}
