package hdgjj.action;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class businessNouseAction implements AjaxJsonInterface {
    //log4j 日志打印
    private static final Logger logger = Logger.getLogger(businessNouseAction.class.getName());

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest httpServletRequest, RSMemoryMgr rsMemoryMgr) {
        //跨域请求需要添加
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        //获取访问请求链接
        String queryString = httpServletRequest.getQueryString();
        //连接数据库
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr(businessNouseAction.class.getName());
        //设置返回resultMap
        Map resultMap = new HashMap();
        //根据 & 将链接转为 Map
        Map parseMapString = BasicStringUtil.getParseMapString(queryString, "&");
        String field01 = getValueByUpperKey(parseMapString, "FIELD01");
        logger.info(field01);
        //String field02 = getValueByUpperKey(parseMapString, "FIELD02");
        //logger.info(field02);
        String businessCode = getValueByUpperKey(parseMapString, "BUSINESS_CODE");
        logger.info(businessCode);
        String user = getValueByUpperKey(parseMapString, "user");
        logger.info(user);
        if (BasicStringUtil.isNotNullString(field01,businessCode, user)) {
            String ajCode = getAjCode(field01, businessCode, dbExecuteTranMgr);
            System.out.println(ajCode);
            if (BasicStringUtil.isNotNullString(ajCode)) {
                if (ZuoFeiAjCode(ajCode, field01,businessCode,dbExecuteTranMgr)) {
                    resultMap.put("code", "1");
                    resultMap.put("message", "作废成功！");
                    logger.info("作废成功！");
                } else {
                    resultMap.put("code", "0");
                    resultMap.put("message", "作废失败！");
                    logger.info("作废失败！");
                }
            } else {
                resultMap.put("code", "2");
                resultMap.put("message", "找不到对应的案卷！");
                logger.info("找不到对应的案卷！");
            }

        } else {
            resultMap.put("code", "0");
            resultMap.put("message", "传入参数值为空！");
            logger.info("传入参数值为空！");
        }
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        return false;
    }

    public static String getValueByUpperKey(Map paramMap, String paramString) {
        String str = null;
        if ((paramMap != null) && (BasicStringUtil.isNotNullString(paramString))) {

            if (BasicStringUtil.isNullString(str = (String) paramMap.get(paramString))) {
                //可能链接上都是小写的，但是业务系统里面都是大写的，就需要转换一下
                str = (String) ((String) paramMap.get(paramString)).toUpperCase();
            }
        }
        return str;
    }

    public static String getAjCode(String field01, String businessCode, DBExecuteTranMgr dbExecuteTranMgr) {
        String SelectAjType = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')";
        String ajType = dbExecuteTranMgr.getFirstSQLFieldValue(SelectAjType);
        if (BasicStringUtil.isNotNullString(ajType)) {
            String ajCode = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "' AND FIELD01 ='" + field01 + "'";
            return dbExecuteTranMgr.getFirstSQLFieldValue(ajCode);
        } else {
            return null;
        }

    }

    //作废数据表
    public static boolean ZuoFeiAjCode(String ajCode, String field01,String businessCode,DBExecuteTranMgr dbExecuteTranMgr) {

        boolean flag=false;
        //修改数据
        String ajType = dbExecuteTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
        String field02=dbExecuteTranMgr.getFirstSQLFieldValue("SELECT FIELD02 FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "' AND FIELD01 ='" + field01 + "'");
        String updatesql = " UPDATE LOAN_MAIN_AJXX SET FIELD01='" + field01 + ".bak',FIELD02='"+field02+".bak',FLAG=0 WHERE AJ_CODE='" + ajCode + "'";
        if (ZuoFeiShareAjCode(ajCode,dbExecuteTranMgr)){
            flag= dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(updatesql);
        }else {
            logger.info("复用信息删除失败");
            flag=false;
        }
        return flag;
    }

    //删除共享表，避免废除档案可以复用
    public static boolean ZuoFeiShareAjCode(String ajCode, DBExecuteTranMgr dbExecuteTranMgr) {

        boolean flag = false;
        String SelectSql = "SELECT * FROM LOAN_MAIN_SHARE WHERE SHARE_AJ_CODE='" + ajCode + "'";
        String delteSql = "DELETE FROM LOAN_MAIN_SHARE WHERE SHARE_AJ_CODE='" + ajCode + "'";
        if (dbExecuteTranMgr.isExistsData(SelectSql)) {
            logger.info("档案共享表存在该笔数据，删除该笔数据");
            flag = dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(delteSql);
        } else {
            flag = true;
        }

        return flag;
    }
}
