package ajax;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class deleteJnxx implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(deleteJnxx.class.getName());

    private String message = "";
    private String code = "0";


    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        logger.info("进入deleteJnxx接口成功!");
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxNo = request.getParameter("JNXX_NO");
        Map<Object, Object> resultMap = new HashMap<Object, Object>();
        logger.info("AJ_CODE:" + ajCode + "--JNXX_NO:" + jnxxNo);
        if (BasicStringUtil.isNotNullString(ajCode, jnxxNo)) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(deleteJnxx.class.getName());
            if (!dbTran.isExistsData("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "'")) {
                if (dbTran.ExecuteUpdateOnlyoneSQL("DELETE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "'")) {
                    this.message = "操作成功！";
                    this.code = "1";
                } else {
                    this.message = "操作失败！";
                }
            } else {
                this.message = "该目录下有文件，不允许删除！";
            }
        } else {
            this.message = "未获取到案卷编号或目录编号！";
        }
        resultMap.put("code", this.code);
        resultMap.put("message", this.message);
        ajaxJsonActionItem.setAjaxContentType("text/html;charset=utf-8");
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        //return JSONObject.fromObject(resultMap).toString();
        return true;
    }


}
