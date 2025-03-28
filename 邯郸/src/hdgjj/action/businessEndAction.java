package hdgjj.action;

import UserMgr.LoginUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class businessEndAction implements AjaxJsonInterface {
    //log4j 日志打印
    private static final Logger logger = Logger.getLogger(businessEndAction.class.getName());

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest httpServletRequest, RSMemoryMgr rsMemoryMgr) {
        //跨域请求需要添加
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        //获取访问请求链接
        String queryString = httpServletRequest.getQueryString();
        //连接数据库
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr(businessEndAction.class.getName());
        //设置返回的resultMap
        Map resultMap = new HashMap();
        //根据 & 将链接转为 Map
        Map parseMapString = BasicStringUtil.getParseMapString(queryString, "&");
        String businessCode = getValueByUpperKey(parseMapString, "BUSINESS_CODE");
        logger.info(businessCode);
        String field01 = getValueByUpperKey(parseMapString, "FIELD01");
        logger.info(field01);
        String user = getValueByUpperKey(parseMapString, "user");
        logger.info(user);
        //设置返回boolean
        boolean flag = false;
        String update="";
        if (BasicStringUtil.isNotNullString(businessCode, field01, user)) {
            LoginUtil util = new LoginUtil();
            if (util.AutoLogin(httpServletRequest, user, true)) {
                String ajCode = getAjCode(field01, businessCode, dbExecuteTranMgr);
                if (BasicStringUtil.isNotNullString(ajCode)) {
                         update = "UPDATE LOAN_MAIN_AJXX SET FLAG='5' WHERE AJ_CODE='" + ajCode + "'";//flag=5(业务归档状态标识)
                    if (dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(update)) {
                        flag = true;
                        resultMap.put("code", "1");
                        resultMap.put("message", "该案卷办结完结成功！");
                        logger.info("操作成功！");
                    } else {
                        resultMap.put("code", "0");
                        resultMap.put("message", "更新失败！");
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
        String ajType1 = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')";
        String ajType = dbExecuteTranMgr.getFirstSQLFieldValue(ajType1);
        if (BasicStringUtil.isNotNullString(ajType)) {
            String ajCode1 = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "' AND FIELD01 ='" + field01 + "'";
            logger.info("找到ajCode" + ajCode1);

            if (updateAjxx(field01,dbExecuteTranMgr)){
                System.out.println("案卷更新成功");
            }else {
                System.out.println("案卷更新失败");
            }
            return dbExecuteTranMgr.getFirstSQLFieldValue(ajCode1);
        } else {
            logger.info("找不到对应的ajType");
            return null;
        }
    }
    //更新案卷表
    public static boolean updateAjxx(String field01, DBExecuteTranMgr dbExecuteTranMgr) {

        boolean Rebt=false;
         //配置数据库
        cnfDBExecuteTranMgr cnfDbTran = new cnfDBExecuteTranMgr("hdgjj.action.businessEndAction", "ntgjj");
        String selectVnameSql = "SELECT V_NAME FROM V_VIEW_BUSINESS WHERE FIELD01 ='" + field01 + "'";
        String vName = cnfDbTran.getFirstSQLFieldValue(selectVnameSql);
        logger.info("对应的视图名" + vName);

        if (vName.equals("D")) {

            String selectSql1 = "SELECT FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM V_DANGAN_DK WHERE FIELD01='" + field01 + "'";
            Map selectMap = cnfDbTran.getSelectSQLFieldMap(selectSql1);

            String updateSql="UPDATE LOAN_MAIN_AJXX SET FIELD02='{:FIELD02}',FIELD03='{:FIELD03}',FIELD04='{:FIELD04}'," +
                    "FIELD05='{:FIELD05}',FIELD06='{:FIELD06}',FIELD07='{:FIELD07}',FIELD08='{:FIELD08}',FIELD09='{:FIELD09}' WHERE  FIELD01='" + field01 + "'";
            Rebt = dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL ( BasicParamString.getParseString(updateSql,selectMap));

        } else if (vName.equals("T")) {

            String selectSql2 = "SELECT FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08 FROM V_DANGAN_TQ  WHERE FIELD01='" + field01 + "'";
            Map selectMap = cnfDbTran.getSelectSQLFieldMap(selectSql2);
            String updateSql="UPDATE LOAN_MAIN_AJXX SET FIELD02='{:FIELD02}',FIELD03='{:FIELD03}',FIELD04='{:FIELD04}'," +
                    "FIELD05='{:FIELD05}',FIELD06='{:FIELD06}',FIELD07='{:FIELD07}',FIELD08='{:FIELD08}' WHERE  FIELD01='" + field01 + "'";
            Rebt = dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL (BasicParamString.getParseString(updateSql,selectMap));

        } else if (vName.equals("G")) {

            String selectSql3 = "SELECT FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08 FROM V_DANGAN_GJ WHERE FIELD01='" + field01 + "'";
            Map selectMap = cnfDbTran.getSelectSQLFieldMap(selectSql3);
            String updateSql="UPDATE LOAN_MAIN_AJXX SET FIELD02='{:FIELD02}',FIELD03='{:FIELD03}',FIELD04='{:FIELD04}'," +
                    "FIELD05='{:FIELD05}',FIELD06='{:FIELD06}',FIELD07='{:FIELD07}',FIELD08='{:FIELD08}' WHERE  FIELD01='" + field01 + "'";
            Rebt = dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL (BasicParamString.getParseString(updateSql,selectMap));

        } else {
            System.out.println("视图名不存在");
        }

        return Rebt;
    }
}
