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

public class GetYwlshCheckPic implements AjaxJsonInterface {
    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest httpServletRequest, RSMemoryMgr rsMemoryMgr) {

        Logger logger = Logger.getLogger(getClass());
        logger.info("进入获取流水号接口。。。");
//        ajaxJsonActionItem.response.setCharacterEncoding("GBK");   //和下一行代码选择一种设置编码
        ajaxJsonActionItem.response.setHeader("Content-type", "text/html;charset=UTF-8");
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");//跨域处理
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr("ajax.GetTransParamsAction");
        String code = "100";
        String message = "处理失败";
        Map<String, String> resultMap = new HashMap<>();
        String businessCode = httpServletRequest.getParameter("business_code");
        String field04 = httpServletRequest.getParameter("field04");
        if (BasicStringUtil.isNullString(businessCode, field04)) {
            businessCode = httpServletRequest.getParameter("BUSINESS_CODE");
            field04 = httpServletRequest.getParameter("FIELD04");
        }
        logger.info("获取到参数为businessCode:" + businessCode + ",field04:" + field04);
        if (BasicStringUtil.isNotNullString(businessCode, field04)) {
//            String selAjSql = "select * from loan_main_ajxx where field04='" + field04 + "' and aj_type =(select code from basic_doc_info where id=(select doc_id from basic_doc_business where business_code='" + businessCode + "')) and field01 not like '%" + businessCode + "%' order by create_time desc";
            String selAjSql = "select * from loan_main_ajxx where field04='" + field04 + "' and aj_type =(select code from basic_doc_info where id=(select doc_id from basic_doc_business where business_code='" + businessCode + "'))  order by create_time desc";

            Map<String, String> map = dbTran.getSelectSQLFieldMap(selAjSql);
            if (map.size() > 0) {
                String aj_code = map.get("AJ_CODE");
                String selJnSql = "select * from  where aj_code='" + aj_code + "' and jnxx_no='2022052'";
                Map<String, String> jnMap = dbTran.getSelectSQLFieldMap(selJnSql);
                if (jnMap.size() > 0) {

                    int fileNum = Integer.parseInt(jnMap.get("FILE_NUM"));
                    int docSize = Integer.parseInt(jnMap.get("DOC_SIZE"));
                    if (fileNum > 0 && docSize > 0) {
                        resultMap.put("code", "0");
                        resultMap.put("ywlsh", map.get("FIELD01"));
                        resultMap.put("message", "档案存在，且已收件");
                    } else {
                        resultMap.put("code", "1");
                        resultMap.put("ywlsh", map.get("FIELD01"));
                        resultMap.put("message", "档案存在，且目录下没有《新市民缴存住房公积金协议书》");
                    }

                } else {
                    resultMap.put("code", "1");
                    resultMap.put("ywlsh", map.get("FIELD01"));
                    resultMap.put("message", "档案存在，且目录下没有《新市民缴存住房公积金协议书》");
                }

            } else {
                resultMap.put("code", "2");
                resultMap.put("message", "档案不存在");
            }
        } else {
            resultMap.put("code", "100");
            resultMap.put("message", "部分参数为空,businessCode：" + businessCode + ",field04:" + field04);
        }
        logger.info("返回map信息:" + resultMap);
//        try {
//            byte[] byteArray = str.getBytes("UTF-8");
//            str = new String(byteArray, "GBK");
//        } catch (UnsupportedEncodingException e) {
//            e.printStackTrace();
//        }
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        return true;
    }
}
