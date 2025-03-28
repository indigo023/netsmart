package hdgjj.wt;

import UserMgr.LoginUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import util.linkHelpUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class WtBusinessEndAction implements AjaxJsonInterface {
    //log4j 日志打印
    private static final Logger logger = Logger.getLogger(WtBusinessEndAction.class.getName());

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest httpServletRequest, RSMemoryMgr rsMemoryMgr) {
        //跨域请求需要添加
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        //获取访问请求链接
        String queryString = httpServletRequest.getQueryString();
        //连接数据库
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr(WtBusinessEndAction.class.getName());
        //设置返回的resultMap
        Map resultMap = new HashMap();
        //根据 & 将链接转为 Map
        Map parseMapString = BasicStringUtil.getParseMapString(queryString, "&");
        String businessCode = linkHelpUtil.getValueByUpperKey(parseMapString, "business_code");
        logger.info(businessCode);
        String field01 = linkHelpUtil.getValueByUpperKey(parseMapString, "field01");
        logger.info(field01);
        String newfield01 = linkHelpUtil.getValueByUpperKey(parseMapString, "new_field01");
        logger.info(newfield01);
        String user = linkHelpUtil.getValueByUpperKey(parseMapString, "user");
        logger.info(user);

        //设置返回boolean
        boolean flag = false;
        String update="";
        String updateSql2;

        if (BasicStringUtil.isNotNullString(businessCode, field01,newfield01,user)) {
            LoginUtil util = new LoginUtil();
            if (util.AutoLogin(httpServletRequest, user, true)) {
                String ajCode = getAjCode(field01,newfield01,businessCode, dbExecuteTranMgr);
                if (BasicStringUtil.isNotNullString(ajCode)) {
                    update = "UPDATE LOAN_MAIN_AJXX SET FIELD01='"+newfield01+"' ,FIELD27='"+field01+"' WHERE AJ_CODE='" + ajCode + "'";
                    updateSql2="UPDATE COMBINE_DKSQB_DATE SET NEW_FIELD01='"+newfield01+"' WHERE FIELD01='" + field01 + "'";
                    if (dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(update)) {
                        flag = true;
                        dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(updateSql2);

                        resultMap.put("code", "1");
                        resultMap.put("message", "同步成功！");
                        logger.info("操作成功！");
                    } else {
                        resultMap.put("code", "0");
                        resultMap.put("message", "案卷更新失败！");
                        logger.info("更新失败！");
                    }
                } else {
                    resultMap.put("code", "0");
                    resultMap.put("message", "找不到对应的案卷！");
                    logger.info("找不到对应的案卷！");
                }
            } else {
                resultMap.put("code", "0");
                resultMap.put("message", "登陆验证失败！");
                logger.info("登陆验证失败！");
            }
        } else {
            resultMap.put("code", "0");
            resultMap.put("message", "传入参数有空！");
            logger.info("传入参数有空！");
        }
        ajaxJsonActionItem.response.setCharacterEncoding("UTF-8");
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        return flag;
    }


      public  String getAjCode(String field01, String newfield01, String businessCode, DBExecuteTranMgr dbExecuteTranMgr) {

        String selectsql="";
        String ajCode="";
        String ajType1 = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')";
        String ajType = dbExecuteTranMgr.getFirstSQLFieldValue(ajType1);
        if (BasicStringUtil.isNotNullString(ajType)) {
            selectsql= "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "' AND FIELD01 ='" + newfield01 + "'";
            String ajCodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "' AND FIELD01 ='" + field01 + "'";
            logger.info("找到ajCode" + ajCodeSql);
            if (dbExecuteTranMgr.isNotExistsData(selectsql)){
               ajCode=dbExecuteTranMgr.getFirstSQLFieldValue(ajCodeSql);
            }else {
                ajCode=dbExecuteTranMgr.getFirstSQLFieldValue(selectsql);
            }
            return ajCode;
        } else {
            logger.info("找不到对应的ajType");
            return null;
        }
    }

}
