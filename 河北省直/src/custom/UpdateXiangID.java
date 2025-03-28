package custom;

import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

public class UpdateXiangID implements customBasicSqlRunInterface {
    private static Logger logger = Logger.getLogger(UpdateXiangID.class.getName());

    @Override
    public int sqlExecute(RSMemoryMgr rsMemoryMgr, String s) {
        String id = rsMemoryMgr.getRowChangeSqlParseValue("new", "ID");
        logger.info(id);
        logger.info(s);
        String sql = rsMemoryMgr.dbExecTran.getFirstSQLFieldValue("select MAX(XIANG_ID)+1 FROM LOAN_main_xiang WHERE COMPANY_NAME = '" + s + "'");
        String updateSql = "UPDATE LOAN_main_xiang  set XIANG_ID='" + sql + "' WHERE ID = '" + id + "'";

        if (rsMemoryMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
            System.out.println("更新箱号成功。");
            return 1;
        }

        return 0;
    }
}
