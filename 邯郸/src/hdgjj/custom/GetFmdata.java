package hdgjj.custom;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import weblogic.entitlement.util.Logger;

import java.util.Map;

public class GetFmdata implements customBasicSqlRunInterface {
    private Logger logger = Logger.getLogger("hdgjj.custom.GetFmdata");
    String AJ_NAME;
    String AJ_CODE;


    @Override
    public int sqlExecute(RSMemoryMgr rsMemoryMgr, String s) {
        System.out.println("执行贷款封面数据获取!");

        AJ_CODE = rsMemoryMgr.getRowChangeSqlParseValue("row", "AJ_CODE");
        System.out.println("AJ_CODE:" + AJ_CODE);
        if (BasicStringUtil.isNotNullString(AJ_CODE)){
            String selectSql = "SELECT FIELD01 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + AJ_CODE + "'";
            String selectNameSql = "SELECT AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + AJ_CODE + "'";
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(GetFmdata.class.getName());
            String FIELD01 = dbTran.getFirstSQLFieldValue(selectSql);
            AJ_NAME = dbTran.getFirstSQLFieldValue(selectNameSql);
            System.out.println("FIELD01:" + FIELD01);
            if(BasicStringUtil.isNotNullString(FIELD01)){
                cnfDBExecuteTranMgr dbTranMgr = new cnfDBExecuteTranMgr(GetFmdata.class.getName(),"ntgjj");
                Map tmpMap=dbTranMgr.getSelectSQLFieldMap("SELECT * FROM V_DANGAN_DKJFM WHERE FIELD01 = "+FIELD01);
                if (BasicStringUtil.isNotNullString((String) tmpMap.get("FIELD01"))){
                    if (InsertData(dbTran,tmpMap)){
                        System.out.println("执行贷款封面数据获取触发器成功完成!");
                        return 1;
                    }else {
                        System.out.println("数据插入失败!");
                    }
                }else {
                    System.out.println("tmpMap:"+tmpMap);
                    System.out.println("档案封面数据获取失败!");
                    return 0;
                }
            }else{
                System.out.println("获取流水号FIELD01失败!");
                return 0;
            }
        }else {
            System.out.println("获取AJ_CODE失败!");
            return 0;
        }

        return 0;
    }

    private boolean InsertData(DBExecuteTranMgr dbTran, Map tmpMap) {
        boolean bRet = false;

        String instsql = "INSERT INTO DAFMDATA (FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,AJ_NAME,AJ_CODE) values('{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','"+AJ_NAME+"','"+AJ_CODE+"')";
        String exitSql = "SELECT * FROM DAFMDATA WHERE FIELD01='{:FIELD01}'";
        String updateSql = "UPDATE DAFMDATA SET FIELD02='{:FIELD02}',FIELD03='{:FIELD03}',FIELD04='{:FIELD04}',FIELD05='{:FIELD05}',FIELD06='{:FIELD06}',FIELD07='{:FIELD07}',FIELD08='{:FIELD08}',FIELD09='{:FIELD09}',AJ_NAME='"+AJ_NAME+"',AJ_CODE='"+AJ_CODE+"' WHERE FIELD01='{:FIELD01}'";

        if (dbTran.isExistsData(BasicParamString.getParseString(exitSql, tmpMap))) {
            System.out.println("存在该数据，更新这笔固化数据");
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, tmpMap));
        } else if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(instsql, tmpMap))) {
            bRet = true;
            System.out.println("成功插入一条数据！");
        } else {
            System.out.println("解析链接失败后，插入数据失败了，sql:" + BasicParamString.getParseString(instsql, tmpMap));

            return false;
        }

        return bRet;
    }
}
