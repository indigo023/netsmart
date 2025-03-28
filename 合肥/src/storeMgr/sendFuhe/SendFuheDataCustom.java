package storeMgr.sendFuhe;

import basic.BasicDateUtil;
import basic.BasicParamString;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.util.Map;

public class SendFuheDataCustom
        implements customBasicSqlRunInterface
{
    static final Logger log = Logger.getLogger("storeMgr.sendFuhe.SendFuheDataCustom");

    public int sqlExecute(RSMemoryMgr rsMgr, String arg1)
    {
        String currentday = BasicDateUtil.getCurrentDateString();
        String afterday = BasicDateUtil.getDateAfterDayDateString(currentday, 1);

        String branchcode = rsMgr.getRowChangeSqlParseValue("req", "branchcode");
        String sendtype = rsMgr.getRowChangeSqlParseValue("req", "sendtype");
//        String gmORwt = rsMgr.getRowChangeSqlParseValue("req", "gmORwt");

        System.out.println("---branchcode---" + branchcode);
        System.out.println("---arg1---" + arg1);
        System.out.println("---sendtype---" + sendtype);


        int bftqsuccnum = 0;
        int bftqfailnum = 0;
        int xhtqsuccnum = 0;
        int xhtqfailnum = 0;
        int pltqsuccnum = 0;
        int pltqfailnum = 0;

        String bftqsql = "SELECT AJ_CODE,FIELD01,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE RECHECK_FLAG=1  AND AJ_BRANCH='" +
                branchcode + "' AND AJ_TYPE= '1236' ";
        String xhtqsql = "SELECT AJ_CODE,FIELD01,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE RECHECK_FLAG=1  AND AJ_BRANCH='" +
                branchcode + "' AND AJ_TYPE= '1237' ";
        String pltqsql = "SELECT AJ_CODE,FIELD01,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE RECHECK_FLAG=1  AND AJ_BRANCH='" +
                branchcode + "' AND AJ_TYPE= '1254' ";

        if("GM".equals(arg1)){
            log.info("柜面业务--发送提取人联名卡");
            bftqsql = bftqsql + " AND AJ_SCANMAN!='wt_operid'";
            xhtqsql = xhtqsql + " AND AJ_SCANMAN!='wt_operid'";
            pltqsql = pltqsql + " AND AJ_SCANMAN!='wt_operid'";
        }
        else if ("WT".equals(arg1)){
            log.info("网厅业务--发送提取人联名卡");
            bftqsql = bftqsql + " AND AJ_SCANMAN='wt_operid'";
            xhtqsql = xhtqsql + " AND AJ_SCANMAN='wt_operid'";
            pltqsql = pltqsql + " AND AJ_SCANMAN='wt_operid'";
        }

        if ("gr".equals(sendtype))
        {
            log.info("发送提取人联名卡");
            bftqsql = bftqsql + " AND FIELD09='1' ";
            xhtqsql = xhtqsql + " AND FIELD09='1' ";
            pltqsql = pltqsql + " AND FIELD05='1' ";
        }
        else if ("dw".equals(sendtype))
        {
            log.info("发送单位基本户、第三方账户");
            bftqsql = bftqsql + " AND FIELD09 in ('2','3') ";
            xhtqsql = xhtqsql + " AND FIELD09 in ('2','3') ";
            pltqsql = pltqsql + " AND FIELD05 in ('2','3') ";
        }
        else
        {
            log.info("发送审核通过数据");
        }
        String generalsql = "INSERT INTO TEMP_RECHECK_AJXX (AJ_CODE,YWLSH,RECHECK_FLAG,RECHECK_DATE,AJ_BRANCH) VALUES ('{:AJ_CODE}','{:FIELD01}',1,'" + currentday + "','"+branchcode+"')";

        System.out.println("generalsql:"+generalsql);

        System.out.println("bftqsql:"+bftqsql);
        Map bftqmap = rsMgr.dbExecTran.ExecuteSelectAllSQL(bftqsql);

        for (int i = 1; i < bftqmap.size(); i++)
        {
            Map tmp = (Map)bftqmap.get(String.valueOf(i));

            System.out.println("SQL:"+"SELECT * FROM TEMP_RECHECK_AJXX WHERE AJ_CODE='" + tmp.get("AJ_CODE") + "' AND YWLSH='" + tmp.get("FIELD01") + "'");
            if (!rsMgr.dbExecTran.isExistsData("SELECT * FROM TEMP_RECHECK_AJXX WHERE AJ_CODE='" + tmp.get("AJ_CODE") + "' AND YWLSH='" + tmp.get("FIELD01") + "'"))
            {
                System.out.println("-------" + BasicParamString.getParseString(generalsql, tmp));

                log.info("---" + BasicParamString.getParseString(generalsql, tmp));
                if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(generalsql, tmp)))
                {
                    int flag = rsMgr.dbExecTran.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET RECHECK_FLAG = 2 WHERE AJ_CODE='" + tmp.get("AJ_CODE") + "'");
                    System.out.println("flag:"+flag+"---------------");
                    System.out.println("SQL:"+"UPDATE LOAN_MAIN_AJXX SET RECHECK_FLAG = 2 WHERE AJ_CODE='" + tmp.get("AJ_CODE") + "'");
                    bftqsuccnum++;
                }
                else
                {
                    bftqfailnum++;
                }
            }
        }
        System.out.println("xhtqsql:"+xhtqsql);

        Map xhtqmap = rsMgr.dbExecTran.ExecuteSelectAllSQL(xhtqsql);
        for (int i = 1; i < xhtqmap.size(); i++)
        {
            Map tmp = (Map)xhtqmap.get(String.valueOf(i));
            if (!rsMgr.dbExecTran.isExistsData("SELECT * FROM TEMP_RECHECK_AJXX WHERE AJ_CODE='" + tmp.get("AJ_CODE") + "' AND YWLSH='" + tmp.get("FIELD01") + "'"))
            {
                log.info("---" + BasicParamString.getParseString(generalsql, tmp));
                if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(generalsql, tmp)))
                {
                    rsMgr.dbExecTran.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET RECHECK_FLAG = 2 WHERE AJ_CODE='" + tmp.get("AJ_CODE") + "'");

                    xhtqsuccnum++;
                }
                else
                {
                    xhtqfailnum++;
                }
            }
        }
        Map pltqmap = rsMgr.dbExecTran.ExecuteSelectAllSQL(pltqsql);
        for (int i = 1; i < pltqmap.size(); i++)
        {
            Map tmp = (Map)pltqmap.get(String.valueOf(i));
            if (!rsMgr.dbExecTran.isExistsData("SELECT * FROM TEMP_RECHECK_AJXX WHERE AJ_CODE='" + tmp.get("AJ_CODE") + "' AND YWLSH='" + tmp.get("FIELD01") + "'"))
            {
                System.out.println("-------" + BasicParamString.getParseString(generalsql, tmp));

                log.info("---" + BasicParamString.getParseString(generalsql, tmp));
                if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(generalsql, tmp)))
                {
                    rsMgr.dbExecTran.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET RECHECK_FLAG = 2 WHERE AJ_CODE='" + tmp.get("AJ_CODE") + "'");

                    pltqsuccnum++;
                }
                else
                {
                    pltqfailnum++;
                }
            }
        }
        rsMgr.tmpValueMap.put("BFTQSUCC", String.valueOf(bftqsuccnum));
        rsMgr.tmpValueMap.put("BFTQFAIL", String.valueOf(bftqfailnum));
        rsMgr.tmpValueMap.put("XHTQSUCC", String.valueOf(xhtqsuccnum));
        rsMgr.tmpValueMap.put("XHTQFAIL", String.valueOf(xhtqfailnum));
        rsMgr.tmpValueMap.put("PLTQSUCC", String.valueOf(pltqsuccnum));
        rsMgr.tmpValueMap.put("PLTQFAIL", String.valueOf(pltqfailnum));

        System.out.println("--rsMgr.tmpValueMap--" + rsMgr.tmpValueMap);

        return 1;
    }
}
