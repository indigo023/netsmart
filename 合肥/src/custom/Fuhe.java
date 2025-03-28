package custom;

import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

public class Fuhe implements customBasicSqlRunInterface {
    private static Logger logger = Logger.getLogger(Fuhe.class.getName());

    @Override
    public int sqlExecute(RSMemoryMgr rsMemoryMgr, String s) {
        int flag = Integer.parseInt(s);
        String ajCode = rsMemoryMgr.getRowChangeSqlParseValue("row", "AJ_CODE");
        String sql = "UPDATE LOAN_MAIN_AJXX SET FLAG = 5 WHERE AJ_CODE = '" + ajCode + "'";
        if (5 >= flag) {
            if (rsMemoryMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(sql)) {
                System.out.println("档案状态小于5,可更改");
                return 1;
            }

        }
        if (5 < flag) {
            System.out.println("档案状态大于5,无需更改");

            return 1;
        }
        return 0;
    }
}
