package storeMgr.query;

import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

public class branchDocQueryBefore implements customBasicSqlRunInterface {
    private RSMemoryMgr rsMgr;

    private String actionMessage;

    public int sqlExecute(RSMemoryMgr rsMgr, String rsDesc) {
        if (rsMgr != null) {
            this.rsMgr = rsMgr;
            String idUser = rsMgr.getRowChangeSqlParseValue("log", "iduser");
            String suiwuJuBranch = rsMgr.getRowChangeSqlParseValue("req", "AJ_BRANCH1");
            String suiwuSuoBranch = rsMgr.getRowChangeSqlParseValue("req", "AJ_BRANCH2");
            String swryStr = rsMgr.getRowChangeSqlParseValue("req", "AJ_SCANMAN");
            System.out.println("swryStr:" + swryStr + "***suiwuJuBranch:" + suiwuJuBranch + "***suiwuSuoBranch:" + suiwuSuoBranch + "***idUser:" + idUser);
            if (BasicStringUtil.isNotNullString(idUser)) {
                if (convertOwnstringToBranch(rsMgr, rsMgr.dbExecTran, suiwuJuBranch, suiwuSuoBranch, swryStr, idUser))
                    return 1;
            } else {
                rsMgr.actionMessage("传入的机构号为空!");
            }
        }
        return 1;
    }

    public boolean convertOwnstringToBranch(RSMemoryMgr rsMgr, DBExecuteTranInterface dbTran, String suiwuJuBranch, String suiwuSuoBranch, String swryStr, String userId) {
        boolean bRet = false;
        if (BasicStringUtil.isNullString(suiwuSuoBranch) && BasicStringUtil.isNotNullString(suiwuJuBranch))
            suiwuSuoBranch = suiwuJuBranch;
        System.out.println("***suiwuSuoBranch:" + suiwuSuoBranch);
        if (BasicStringUtil.isNotNullString(suiwuSuoBranch)) {
            String selSql = "SELECT OWNSTRING FROM BASIC_BRANCH_INFO WHERE CODE = '" + suiwuSuoBranch + "'";
            String ownString = dbTran.getFirstSQLFieldValue(selSql);
            if (BasicStringUtil.isNotNullString(ownString))
                rsMgr.tmpValueMap.put("addWhereString", "AJ_BRANCH IN (SELECT CODE FROM BASIC_BRANCH_INFO WHERE OWNSTRING LIKE '" + ownString + "%')");
        }
        return true;
    }
}
