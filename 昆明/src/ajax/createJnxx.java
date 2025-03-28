package ajax;

import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class createJnxx implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(createJnxx.class.getName());

    private String message = "";


    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        logger.info("进入createJnxx接口成功!");
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String ajCode = request.getParameter("AJ_CODE");
        Map<Object, Object> resultMap = null;
        ArrayList<Object> jnxxList = new ArrayList();
        if (BasicStringUtil.isNotNullString(ajCode)) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(createJnxx.class.getName());
            String selSql = "select id,name from loan_main_ajxxname where aj_type=(select aj_type from loan_main_ajxx where aj_code='" + ajCode + "') AND id NOT IN (SELECT JNXX_NO FROM  WHERE AJ_CODE='" + ajCode + "')";
            System.out.println("selSql:" + selSql);
            Map jnxxMap = dbTran.ExecuteSelectAllSQL(selSql);
            String jnxxNo = "";
            String jnxxTitle = "";
            for (int i = 1; i < jnxxMap.size(); i++) {
                resultMap = new HashMap<Object, Object>();
                jnxxNo = (String) ((Map) jnxxMap.get(String.valueOf(i))).get("ID");
                jnxxTitle = (String) ((Map) jnxxMap.get(String.valueOf(i))).get("NAME");
                resultMap.put("JNXX_NO", jnxxNo);
                resultMap.put("jnxxTitle", jnxxTitle);
                jnxxList.add(resultMap);
            }


        } else {
            this.message = "请求中AJ_CODE为空！";
        }
        System.out.println("jnxxList" + jnxxList);
        ajaxJsonActionItem.setAjaxContentType("text/html;charset=utf-8");
        ajaxJsonActionItem.setAjaxReturnString(BasicJsonUtil.getJsonFromList(jnxxList));
        return true;
    }


}
