package hdgjj.ETL;

import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;

import java.util.Map;
import java.util.logging.Logger;

public class GetabolishEtl implements EtlCustomRunInterface {


    private static final Logger logger = Logger.getLogger(GetabolishEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {

        logger.info("ETL开始执行！");
        System.out.println("ETL开始执行！");
        Map ajxxTempMap = null;
        boolean flag = false;

        String ajxxsql = "SELECT FIELD01,BUSINESS_CODE FROM V_VIEW_BUSINESS WHERE FLAG='a' ORDER BY AJ_DATE";

        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr(GetabolishEtl.class.getName());
        cnfDBExecuteTranMgr cnfDBExecuteTranMgr = new cnfDBExecuteTranMgr("hdgjj.ETL.GetabolishEtl", "ntgjj");

        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(cnfDBExecuteTranMgr, GetabolishEtl.class.getName());
        if (dbFileUtil.loadDbData(ajxxsql, 100)) {
            while (dbFileUtil.hasNext()) {
                ajxxTempMap = dbFileUtil.next();
//                int hourInt = BasicDateUtil.getCurrentHour();
//                if (hourInt == 18) {
//                    flag = true;
//                    logger.info("当前是下午6点，开始执行废除数据更新");
//                } else {
//                    flag = false;
//                    break;
//                }
                System.out.println("ajxxTempMap---------" + ajxxTempMap);
                if (abolishAjxx(dbExecuteTranMgr, ajxxTempMap)) {
                    String updateAjxxSql = " UPDATE V_VIEW_BUSINESS SET FLAG='b' WHERE FIELD01='" + (String) ajxxTempMap.get("FIELD01")+"' AND BUSINESS_CODE='"+ ajxxTempMap.get("BUSINESS_CODE") + "'";
                    System.out.println("updateAjxxSql:"+updateAjxxSql);
                    flag = cnfDBExecuteTranMgr.ExecuteUpdateOnlyoneSQL(updateAjxxSql);
                    System.out.println("同步作废成功");
                    logger.info("同步作废成功");

                } else {
                    flag = false;
                    System.out.println("同步作废失败");
                }
            }
        } else {
            flag = true;
            System.out.println("无作废数据");
            logger.info("无作废数据");
        }
        if (flag = true) {
            return 1;
        } else {
            return 0;
        }
    }

    /**
     * @param dbExecuteTranMgr 数据库
     * @param ajxxTempMap      map
     * @return
     */
    private boolean abolishAjxx(DBExecuteTranMgr dbExecuteTranMgr, Map ajxxTempMap) {

        boolean flag = false;

        String SelectAjType = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ajxxTempMap.get("BUSINESS_CODE") + "')";

        System.out.println("SelectAjType:" + SelectAjType);
        String ajType = dbExecuteTranMgr.getFirstSQLFieldValue(SelectAjType);
        if (BasicStringUtil.isNotNullString(ajType)) {
            String ajCodeSQl = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "' AND FIELD01 ='" + ajxxTempMap.get("FIELD01") + "'";
            System.out.println("ajCodeSQl:" + ajCodeSQl);

            String ajCode = dbExecuteTranMgr.getFirstSQLFieldValue(ajCodeSQl);
            if (BasicStringUtil.isNotNullString(ajCode)) {
                //修改数据
                String updatesql = " UPDATE LOAN_MAIN_AJXX SET FIELD01='" + (String) ajxxTempMap.get("FIELD01") + ".bak" + "',FLAG=0 WHERE AJ_CODE='" + ajCode + "'";
                System.out.println("updatesql:" + updatesql);
                if (dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(updatesql)) {
                    flag = true;
                    System.out.println("案卷" + ajCode + "同步作废成功");
                    logger.info("案卷" + ajCode + "同步作废成功");
                } else {
                    flag = false;
                    System.out.println("案卷" + ajCode + "同步作废失败");
                    logger.info("案卷" + ajCode + "同步作废失败");
                }
            } else {
                flag = false;
                System.out.println("该笔数据未办理业务，无法作废");
            }
        } else {
            flag = false;
            System.out.println("未配置该业务类型");
            logger.info("未配置该业务类型");
        }

        return flag;
    }
}
