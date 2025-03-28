package liaonin.ajax;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;

public class ywwanjieAction implements AjaxJsonInterface {
    private final Logger logger = Logger.getLogger(getClass());

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        actionItem.response.setContentType("text/html;charset=UTF-8");
        this.logger.info("========》进入档案完结接口《==========");
        HashMap objectHashMap = new HashMap();
        String code = "0";
        String message = "档案完结失败，请联系管理员";

        String postData = getPostData(request);
        JSONObject jsonObject = JSONObject.fromObject(postData);
        String ywlsh = String.valueOf(jsonObject.get("YWLSH"));
        String ywlxdm = String.valueOf(jsonObject.get("YWLXDM"));
        String ywhjbh = String.valueOf(jsonObject.get("YWHJBH"));

        if (BasicStringUtil.isNotNullString(ywlsh, ywlxdm)) {
            if (BasicStringUtil.isNotNullString(ywhjbh)) {
                ywlxdm = ywlxdm + ywhjbh;
            }

            DBExecuteTranMgr tranMgr = new DBExecuteTranMgr(ywwanjieAction.class.getName());

            if ("GJ02060".equalsIgnoreCase(ywlxdm) || "GJ02080".equalsIgnoreCase(ywlxdm) || "GJ01011".equalsIgnoreCase(ywlxdm) || "GJ02033".equalsIgnoreCase(ywlxdm)) {
                String tqyyfwbm = tranMgr.getFirstSQLFieldValue("SELECT TQYYFWBM FROM TQYW_FC WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "' AND YWHJBH='" + ywhjbh + "'");
                logger.info("SELECT TQYYFWBM FROM TQYW_FC WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "' AND YWHJBH='" + ywhjbh + "'      " + tqyyfwbm);
                if (BasicStringUtil.isNotNullString(tqyyfwbm)) {
                    ywlxdm = ywlxdm + tqyyfwbm;
                }
            }

            logger.info("ywlxdm:" + ywlxdm);
            String sql = "UPDATE LOAN_MAIN_AJXX SET OVER_FLAG=1 WHERE AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + ywlxdm + "')) AND FIELD01 = '" + ywlsh + "'";
            if (tranMgr.ExecuteUpdateOnlyoneSQL(sql)) {
                code = "1";
                message = "执行成功";
            } else {
                this.logger.info("sql执行失败：" + sql);
            }
        } else {
            message = "业务流水号或者业务代码为空，清检查参数";
        }
        this.logger.info("================>ywlsh:" + ywlsh + "=============>ywlxdm:" + ywlxdm + "================>" + ywhjbh);
        objectHashMap.put("code", code);
        objectHashMap.put("message", message);
        JSONObject object = JSONObject.fromObject(objectHashMap);
        actionItem.setAjaxReturnXml(object.toString());
        return true;
    }

    public String getPostData(HttpServletRequest request) {
        StringBuilder data = new StringBuilder();
        try {
            BufferedReader reader = request.getReader();
            String line;
            while (null != (line = reader.readLine())) {
                data.append(line);
            }
        } catch (IOException e) {
            return null;
        }

        return data.toString();
    }
}