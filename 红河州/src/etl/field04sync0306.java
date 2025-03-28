package etl;

import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class field04sync0306 implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(getClass());
    static int count = 0;

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("开始同步柜台还款业务身份证号字段");

        cnfDBExecuteTranMgr cnfDbTran = new cnfDBExecuteTranMgr("huaxin");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(field04sync0306.class.getName());

        Map <String,String> ajxxTepMap = new HashMap();
        Map <String,String> cnfTepMap = new HashMap();
        String field01="";
        BasicLoadDbDynamicFileUtil fileutil = new BasicLoadDbDynamicFileUtil(dbTran, field04sync0306.class.getName());
        String updateSql = "";
        String selectField04SQL="";
        String selectAjxxSQL="SELECT FIELD01 FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='10200' AND FIELD04 IS NULL AND AJ_SCANMAN IS NULL order by FIELD01";
        logger.info("--------selectAjxxSQL-----------:" + selectAjxxSQL);
        if (fileutil.loadDbData(selectAjxxSQL, 200)) {
            while (fileutil.hasNext()) {
                ajxxTepMap = fileutil.next();
                field01=ajxxTepMap.get("FIELD01");
                selectField04SQL= "SELECT FREEUSE3 as FIELD02,BUSTYPE as FIELD03,CERTINUM as FIELD04,OPERID as FIELD05 FROM  AV021 WHERE INSTANCE='"+field01+"' ";
                logger.info("--------selectField04SQL-----------:" + selectField04SQL);
                cnfTepMap=cnfDbTran.getSelectSQLFieldMap(selectField04SQL);
                if (cnfTepMap!=null){
                    updateSql="UPDATE LOAN_MAIN_AJXX SET FIELD02 ='"+cnfTepMap.get("FIELD02")+"',FIELD03 = '"+cnfTepMap.get("FIELD03")+"' ," +
                            "FIELD04='"+cnfTepMap.get("FIELD04")+"',FIELD05='"+cnfTepMap.get("FIELD05")+"' WHERE FIELD01='"+field01+"' ";
                    if (dbTran.ExecuteUpdateSQL(updateSql)>0){
                        count += 1;
                    }
                }else {
                    logger.info("中间表数据库为空,field01:"+ajxxTepMap.get("FIELD01"));
                }
            }
        }

        logger.info("完成数据:" + count+"条.");
        logger.info("完成数据:" + count+"条.");




        return 0;
    }
}
