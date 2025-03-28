package ajax;

import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class InsertJnxx implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(InsertJnxx.class.getName());

    private String message = "";
    private String code ="0";


    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        logger.info("进入InsertJnxx接口成功!");
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxTitle = request.getParameter("JNXX_TITLE");
        try {
            jnxxTitle= URLDecoder.decode(jnxxTitle, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String jnxxNo = request.getParameter("JNXX_NO");
        Map<Object, Object> resultMap = new HashMap();
        System.out.println(ajCode+"---"+jnxxTitle);
        if (BasicStringUtil.isNotNullString(ajCode, jnxxTitle)) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(InsertJnxx.class.getName());
            String itemOrder = getItemOrder(dbTran, ajCode);
            if (BasicStringUtil.isNullString(jnxxNo))
                jnxxNo = getJnxxNo(dbTran, ajCode);
            logger.info("itemOrder:" + itemOrder + "jnxxNo:" + jnxxNo);
            if (BasicStringUtil.isNotNullString(itemOrder, jnxxNo)) {
                if (insertJnxx(dbTran, ajCode, jnxxTitle, jnxxNo, itemOrder)) {
                    this.code = "1";
                    this.message = "操作成功！";
                    resultMap.put("JNXX_NO", jnxxNo);
                    resultMap.put("JNXX_TYPE_NAME", jnxxTitle);
                    resultMap.put("SCAN_NEED", "0");
                    resultMap.put("FILE_NEED_NUM", "0");
                    resultMap.put("FILE_NUM", "0");
                    logger.info(message);

                } else {
                    this.message = "后台插入JNXX出错";
                    logger.error(message);
                }
            } else {
                this.message = "后台处理JNXX_NO或ITEM_ORDER出错！";
                logger.error(message);

            }
        } else {
            this.message = "请求中AJ_CODE或者JNXX_TITLE为空！";
            logger.error(message);

        }
        resultMap.put("code", this.code);
        resultMap.put("message", this.message);
        ajaxJsonActionItem.setAjaxContentType("text/html;charset=utf-8");
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        //return JSONObject.fromObject(resultMap).toString();
        return true;
    }

    private boolean insertJnxx(DBExecuteTranMgr dbTran, String ajCode, String jnxxTitle, String jnxxNo, String itemOrder) {
        boolean bRet = false;
        String selJnxxSql = "SELECT AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_DATE JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
        String insertJnxxSql = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:JNXX_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}')";
        Map<String, String> dataMap = dbTran.getSelectSQLFieldMap(selJnxxSql);
        dataMap.put("AJ_CODE", ajCode);
        dataMap.put("JNXX_NO", jnxxNo);
        dataMap.put("ITEM_ORDER", itemOrder);
        dataMap.put("JNXX_TITLE", jnxxTitle);
        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertJnxxSql, dataMap)))
            bRet = true;
        return bRet;
    }

    private String getItemOrder(DBExecuteTranMgr dbTran, String ajCode) {
        String itemOrder = "SELECT ITEM_ORDER FROM  WHERE AJ_CODE='" + ajCode + "' ORDER BY ITEM_ORDER DESC";
        return String.valueOf(BasicNumberUtil.getNumber(itemOrder) + 1);
    }

    private String getJnxxNo(DBExecuteTranMgr dbTran, String ajCode) {
        String jnxxNo = dbTran.getFirstSQLFieldValue("SELECT JNXX_NO FROM  WHERE AJ_CODE = '" + ajCode + "' ORDER BY JNXX_NO DESC");
        dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME ORDER BY ID DESC");
        jnxxNo = String.valueOf(BasicNumberUtil.getNumber(jnxxNo) + 1);
        return jnxxNo;
    }
}
