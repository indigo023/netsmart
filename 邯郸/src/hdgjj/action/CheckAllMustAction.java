package hdgjj.action;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class CheckAllMustAction implements AjaxJsonInterface {

    private final Logger logger=Logger.getLogger(CheckAllMustAction.class.getName());
    private Map result=new HashMap();




    @Override
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {

       //处理跨域请求
       actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
       //获取请求连接
        String queryString=request.getQueryString();
        //通过&分割链接，获取连接中的参数放入Map中
        Map paramMap = BasicStringUtil.getParseMapString(queryString, "&");
        //获取业务代码
        String businessCode= getValueByUpperKey(paramMap,"BUSINESS_CODE");
        //获取流水号
        String field01=getValueByUpperKey(paramMap,"FIELD01");
        //查询信息是否完整
        Map resultMap = queryUserElecInfo(field01, businessCode);
        actionItem.setAjaxContentType("text/html;charset=utf-8");
        actionItem.setAjaxReturnMap(resultMap);
        return false;
    }

    /**
     * 查询案卷已扫资料是否完整
     * @param field01   流水号
     * @param businessCode 业务代码
     * @return
     */
    private Map queryUserElecInfo(String field01, String businessCode) {

        String ajcodeSql="SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='"+field01+"' " +
                "AND AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE " +
                "ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+businessCode+"'))";
        String ajCode= DBExecuteMgr.getFirstSQLFieldValue(ajcodeSql);
        logger.info("aj_code:"+"-------------"+ajCode);
        logger.info("ajcodeSql:"+"-------------"+ajcodeSql);
        if (BasicStringUtil.isNotNullString(ajCode)){

            String ajType=DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='"+ajCode+"'");

            String nullInfoSql="SELECT a.NAME,a.IS_NEED,a.DEFAULT_NUMBER,b.FILE_NUM " +
                    "FROM (SELECT * FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='"+ajType+"') a LEFT JOIN " +
                    "(SELECT * FROM  WHERE AJ_CODE='"+ajCode+"') b ON (a.ID=b.JNXX_NO) WHERE b.FILE_NUM = 0 and a.IS_NEED>0" ;
            logger.info("nullInfosql:"+nullInfoSql);
            Map nullInfoMap = DBExecuteMgr.ExecuteSelectAllSQL(nullInfoSql);
            logger.info(nullInfoMap.size()+"k");
            if (nullInfoMap.size() ==1)
            {
                logger.info("信息完整");
                result.put("code", "1");
                result.put("message", "success");
            }
            else
            {
                logger.info("信息缺失");
                Map tempMap=null;
                String name="";
                for (int i = 1; i < nullInfoMap.size(); i++)
                {
                    tempMap = (Map) nullInfoMap.get(String.valueOf(i));
                    name = (String) tempMap.get("NAME");
                    result.put("code", "0");
                    result.put("message", name + "Incomplete information");
                }
            }
        }
        else
        {
            logger.info("案卷数据不存在!");
            result.put("code", "0");
            result.put("message", "当前用户没有办理案卷");
        }

        return result;

    }

    private String getValueByUpperKey(Map paramMap, String paramString) {

        String str=null;

        if (paramMap!=null&&BasicStringUtil.isNotNullString(paramString)){

            if (BasicStringUtil.isNullString(str= (String) paramMap.get(paramString))){
                str= (String) paramMap.get(paramString.toUpperCase());
            }
        }
        return str;
    }
}
