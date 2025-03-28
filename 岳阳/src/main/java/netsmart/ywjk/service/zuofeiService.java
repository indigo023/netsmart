package netsmart.ywjk.service;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class zuofeiService {
    private Logger logger = Logger.getLogger(jieqingService.class.getName());

    public Map zuofeiData(Map dataMap) {
        Map resultMap = new HashMap<>();
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr(jieqingService.class.getName());
        String field01 = (String)dataMap.get("ywlsh");
        String businessCode = (String)dataMap.get("ywlxdm");
        String czgyzh = (String)dataMap.get("czgyzh");
        if (BasicStringUtil.isNotNullString(field01, businessCode, czgyzh))
            if (getAjCode(dbExecuteTranMgr, field01, businessCode, dataMap, resultMap))
                if (updateBakAjxx(dbExecuteTranMgr, czgyzh, dataMap, resultMap)) {
                    System.out.println("案卷作废成功");
                    resultMap.put("code", String.valueOf(1));
                    resultMap.put("message", "案卷作废成功");
                } else {
                    this.logger.info("案卷作废失败");
                    System.out.println("案卷作废失败");
                }
        return resultMap;
    }

    private boolean updateBakAjxx(DBExecuteTranMgr dbExecuteTranMgr, String czgyzh, Map dataMap, Map resultMap) {
        boolean flag = false;
        this.logger.info("进入作废接口zuofeiService------");
        String updateSql = "UPDATE LOAN_MAIN_AJXX SET FIELD01= FIELD01 || '_bak', AJ_NAME= AJ_NAME || '_作废接口作废' ,AJ_TYPE= AJ_TYPE || '_bak',AJ_BRANCH= AJ_BRANCH || '_bak',AJ_SCANBRANCH= AJ_SCANBRANCH || '_bak',DEL_MAN = '" + czgyzh + "',flag = '4000'   WHERE AJ_CODE='" + (String)dataMap.get("AJ_CODE") + "'";
        flag = dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(updateSql);
        return flag;
    }

    private boolean getAjCode(DBExecuteTranMgr dbExecuteTranMgr, String field01, String businessCode, Map<String, String> dataMap, Map<String, String> resultMap) {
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
