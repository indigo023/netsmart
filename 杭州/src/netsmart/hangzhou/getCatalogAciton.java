package netsmart.hangzhou;

import basic.BasicJsonUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//
//@Controller
//@RequestMapping(value = "/netsmart/hangzhou")
public class getCatalogAciton implements AjaxJsonInterface {
    Logger logger = Logger.getLogger(getCatalogAciton.class);
    static DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();

//    @RequestMapping(value = "/getCatalogId", produces = "application/json;charset=UTF-8")
//    @ResponseBody
//    public String getCatalogId(HttpServletRequest httpServletRequest) {
//
//    }

    /**
     * 根据业务码(ywlxdm)查询对应的CODE值。
     *
     * @param dbTranMgr 数据库事务管理器，用于执行SQL查询。
     * @param ywlxdm    业务码，用于指定查询的特定业务。
     * @return 返回查询到的第一个CODE值，如果没有匹配的记录则返回null。
     */
    public String getAjType(DBExecuteTranMgr dbTranMgr, String ywlxdm) {
        // 构造SQL语句，通过业务码查询BASIC_DOC_INFO表中的CODE值
        return dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
    }


    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest httpServletRequest, RSMemoryMgr rsMemoryMgr) {
        logger.info("进入getCatalogAciton接口成功!");
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String ywlsh;
        String ywlxdm;
        String ajCode;
        String ajType;
        String code = "0";
        String message = "";
        List<Map<String, String>> jnList = new ArrayList();
        Map<String, Object> resMap = new HashMap();
        ywlsh = httpServletRequest.getParameter("ywlsh");
        ywlxdm = httpServletRequest.getParameter("ywlxdm");
        logger.info("ywlsh:   " + ywlsh);
        logger.info("ywlxdm:   " + ywlxdm);

        if (ywlsh == null || ywlxdm == null) {
            code = "0";
            message = "参数为空,ywlsh:  " + ywlsh + "  ,ywlxdm:  " + ywlxdm;
        } else {
            ajType = getAjType(tranMgr, ywlxdm);
            if (ajType != null) {
                ajCode = tranMgr.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01='" + ywlsh + "' and aj_type='" + ajType + "'");
                if (ajCode != null) {
                    jnList = tranMgr.ExecuteSelectAllSQL2List("select jnxx_no,JNXX_TITLE,AJ_TYPE from loan_main_jnxx where aj_code='" + ajCode + "' and FILE_NUM>0");
                    if (jnList.size() > 0) {
                        code = "1";
                        message = "查询成功";
                        resMap.put("code", code);
                        resMap.put("message", message);

                    } else {
                        code = "0";
                        message = "此流水号档案未扫描文件:  " + ywlsh;
                    }
                } else {
                    code = "0";
                    message = "档案系统无流水号档案:  " + ywlsh;
                }
            } else {
                code = "0";
                message = "档案系统无此业务类型:  " + ywlxdm;
            }
        }
        logger.info("code:" + code);
        logger.info("message:" + message);
        resMap.put("code", code);
        resMap.put("message", message);
        resMap.put("jnList", jnList);
        ajaxJsonActionItem.setAjaxReturnString(BasicJsonUtil.getJsonFromMap(resMap));
        return true;
    }
}
