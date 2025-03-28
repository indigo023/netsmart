package hdgjj.custom;

import basic.BasicStringUtil;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import weblogic.entitlement.util.Logger;

public class CheckBorrowDay implements customBasicSqlRunInterface {
    private Logger logger = Logger.getLogger(CheckBorrowDay.class.getName());


    @Override
    public int sqlExecute(RSMemoryMgr rsMemoryMgr, String s) {
        System.out.println("进入借出时间" + s);
        String res = rsMemoryMgr.dbExecTran.getFirstSQLFieldValue("select 1 as ABC  from dual where  regexp_like('" + s + "','^(([0-9]+)([.]([0-9]+))?|([.]([0-9]+))?)$')");

        if (BasicStringUtil.isNullString(res)) {
            System.out.println("借出时间格式不对");

            return 0;
        } else {
            System.out.println("借出时间格式正确");

            return 1;

        }
    }
}
