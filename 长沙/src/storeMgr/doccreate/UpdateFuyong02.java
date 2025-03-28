package storeMgr.doccreate;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;

import java.util.Map;

public class UpdateFuyong02 implements docAjxxCreateInterface {
    static final Logger logger = Logger.getLogger(UpdateFuyong02.class.getName());

    public Map paramExecute(docAjxxJnxxCreateField field) {
        String ajCode = field.ajxxCode;
        logger.info("aj_code: " + ajCode);
        DBExecuteTranMgr DbTranMgr = new DBExecuteTranMgr(UpdateFuyong02.class.getName());

        //cnfDBExecuteTranMgr cnfDbTranMgr = new cnfDBExecuteTranMgr("CSHFDB");

        String filed04Sql = "SELECT FIELD04 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
        String filed04 = field.dbTran.getFirstSQLFieldValue(filed04Sql);
        logger.info("办理人身份证号:  " + filed04);
        String FUYONG02 = "";
        String sql = "SELECT FUYONG02 FROM  cshf.v_da_tqxt WHERE SFZ = '" + filed04 + "'";
        FUYONG02 = DbTranMgr.getFirstSQLFieldValue(sql);
        logger.info("中间表查询sql:  " + sql);

        if (BasicStringUtil.isNullString(FUYONG02)) {
            String sql1 = "SELECT FUYONG02 FROM cshf.V_DA_DKYW WHERE SFZH='" + filed04 + "'";
            logger.info("中间表查询sql1:  " + sql1);
            FUYONG02 = DbTranMgr.getFirstSQLFieldValue(sql1);
        }

        logger.info("档案编号:" + ajCode + "-------办理人配偶身份证号: " + FUYONG02);
        String updateAjxx = "";
        if (BasicStringUtil.isNotNullString(FUYONG02)) {
            String sql2 = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD04='" + FUYONG02 + "' order by aj_date desc";
            String ajcode = field.dbTran.getFirstSQLFieldValue(sql2);
            if (BasicStringUtil.isNotNullString(ajcode)){
                updateAjxx = "UPDATE LOAN_MAIN_AJXX SET FUYONG02 = '" + FUYONG02 + "' WHERE AJ_CODE = '" + ajCode + "'";
            }else {
                updateAjxx = "UPDATE LOAN_MAIN_AJXX SET FUYONG02 = '" + filed04 + "' WHERE AJ_CODE = '" + ajCode + "'";
            }
        } else {
            updateAjxx = "UPDATE LOAN_MAIN_AJXX SET FUYONG02 = '" + filed04 + "' WHERE AJ_CODE = '" + ajCode + "'";
        }
        if (field.dbTran.ExecuteUpdateOnlyoneSQL(updateAjxx)) {
            logger.info("复用配偶信息添加成功" + updateAjxx);
        } else {
            logger.error("复用配偶信息添加失败" + updateAjxx);
        }
        return field.reqMap;
    }
}
