package ajaxdzda.hfgjj;

import database.DBExecuteTranMgr;
import hfgjj.webservice.util.BusinessUtil;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import storeMgr.util.LifeCycleUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class dzdaDelAction
        implements AjaxJsonInterface {
    private static Logger logger = Logger.getLogger("ajaxdzda.hfgjj.dzdaDelAction");
    private final String flag = "130";

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        logger.info("欢迎进入网智接口---数据作废接口-----");

        Map resultMap = new HashMap();

        String initJSONBody = null;
        try {
            initJSONBody = initJSONBody(request);
        } catch (IOException e) {
            e.printStackTrace();
        }
        logger.info("------获取到的参数为：" + initJSONBody);
        try {
            LifeCycleUtil lifeCycleUtil = new LifeCycleUtil();
            Map jsonDataMap = JSONObject.fromObject(initJSONBody);

            String field01 = (String) jsonDataMap.get("field01");
            String business_code = (String) jsonDataMap.get("business_code");
            String userCode = (String) jsonDataMap.get("user_code");
            String ajBranch = (String) jsonDataMap.get("aj_branch");

            String ajType = BusinessUtil.getAjTypeByBusiness(business_code);// ----基类

            String ajCode = BusinessUtil.getAjCode(ajType, field01, ajBranch);//----基类
            logger.info("ajtype：" + ajType + "----field01:" + field01 + "-----ajcode:" + ajCode);
            if (zuofeiAj(ajCode)) {
                lifeCycleUtil.lifeCycle(userCode, ajCode, flag);
                resultMap.put("code", "1");
                resultMap.put("message", ajCode + ";作废业务成功");
                logger.info("作废业务成功/ajcode为：" + ajCode);
            } else {
                resultMap.put("code", "0");
                resultMap.put("message", ajCode + ";作废业务失败");
                logger.info("作废业务失败/ajcode为：" + ajCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("未知异常002---", e);
        }
        actionItem.response.setHeader("Content-type", "text/html;charset=utf-8");
        actionItem.response.setCharacterEncoding("utf-8");
        actionItem.setAjaxReturnMap(resultMap);
        return true;
    }

    private String initJSONBody(HttpServletRequest request) throws IOException//---增加finally 再次进行关流
    {
        StringBuilder sb = null;
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(request.getInputStream(), "UTF-8"));

            String line = null;
            sb = new StringBuilder();
            while ((line = br.readLine()) != null) {
                sb.append(line);
                sb.append("\r\n");
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            br.close();

        }

        return sb.toString();
    }

    /*public static String getAjTypeByBusiness(String business_code) // -----基类
    {
        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + business_code + "')";
        String ajType = DBExecuteMgr.getFirstSQLFieldValue(getAjTypeSql);
        if (BasicStringUtil.isNotNullString(ajType))
        {
            logger.info(ajType);
            return ajType;
        }
        return null;
    }*/

    /*public static String getAjCode(String ajType, String field01, String ajBranch)  ----基类
    {
        String getAjCodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'AND AJ_TYPE = '" + ajType + "' and aj_branch = '" + ajBranch + "'";
        String ajCode = DBExecuteMgr.getFirstSQLFieldValue(getAjCodeSql);
        if (BasicStringUtil.isNotNullString(ajCode))
        {
            logger.info(ajCode);
            return ajCode;
        }
        return null;
    }*/

    public boolean zuofeiAj(String aj_code)     //------DBExecuteMgr 不带事物，不要用于更新操作。
    {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        boolean isSuccess = false;
        String sql = "UPDATE LOAN_MAIN_AJXX SET DZDA_CUNYI_FLAG = '1' WHERE AJ_CODE = '" + aj_code + "'";
        isSuccess = tranMgr.ExecuteUpdateOnlyoneSQL(sql);
        return isSuccess;
    }
}