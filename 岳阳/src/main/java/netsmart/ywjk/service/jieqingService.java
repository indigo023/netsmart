package netsmart.ywjk.service;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class jieqingService {
    private Logger logger = Logger.getLogger(netsmart.ywjk.service.jieqingService.class.getName());

    public Map jieqingService(Map dataMap) {
        Map  resultMap = new HashMap<>();
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr(netsmart.ywjk.service.jieqingService.class.getName());
        String field01 = (String)dataMap.get("ywlsh");
        String business_code = (String)dataMap.get("ywlxdm");
        String htbh = (String)dataMap.get("htbh");
        String jqrq = (String)dataMap.get("jqrq");
        if (getAjCode(dbExecuteTranMgr, field01, business_code, dataMap, resultMap))
            if (updateAjxx(dbExecuteTranMgr, htbh, jqrq, dataMap, resultMap)) {
                System.out.println("案卷更新成功");
                resultMap.put("code", String.valueOf(1));
                resultMap.put("message", "案卷更新成功");
            } else {
                this.logger.info("案卷更新失败");
                System.out.println("案卷更新失败");
            }
        return resultMap;
    }

    private boolean updateAjxx(DBExecuteTranMgr dbExecuteTranMgr, String htbh, String jqrq, Map dataMap, Map<String, String> resultMap) {
        boolean flag = false;
        String updateSql = "UPDATE LOAN_MAIN_AJXX SET FIELD09='" + htbh + "',FIELD21='" + jqrq + "' WHERE AJ_CODE='" + (String)dataMap.get("AJ_CODE") + "'";
        if (BasicStringUtil.isNotNullString(htbh, jqrq)) {
            flag = dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(updateSql);
        } else {
            flag = false;
            this.logger.info("数据传输错误");
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "数据传输错误");
        }
        return flag;
    }

    public boolean getAjCode(DBExecuteTranMgr dbExecuteTranMgr, String field01, String businessCode, Map<String, String> dataMap, Map<String, String> resultMap) {
        boolean flag = false;
        String ajCode = "";
        String selectSql1 = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')";
        String ajType = dbExecuteTranMgr.getFirstSQLFieldValue(selectSql1);
        if (BasicStringUtil.isNotNullString(ajType)) {
            String selectSql2 = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "' AND FIELD01 ='" + field01 + "'";
            ajCode = dbExecuteTranMgr.getFirstSQLFieldValue(selectSql2);
            if (BasicStringUtil.isNotNullString(ajCode)) {
                flag = true;
                dataMap.put("AJ_CODE", ajCode);
            } else {
                flag = false;
                this.logger.info("该笔业务未创建，sql:" + selectSql2);
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "该笔业务未创建");
            }
        } else {
            flag = false;
            this.logger.info("该业务类型未配置,sql:" + selectSql1);
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "该业务类型未配置");
        }
        return flag;
    }
}
