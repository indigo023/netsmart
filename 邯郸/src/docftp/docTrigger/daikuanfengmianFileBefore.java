package docftp.docTrigger;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import weblogic.entitlement.util.Logger;

import java.util.Map;

public class daikuanfengmianFileBefore implements CustomFileTriggerInterface {
    private Logger logger = Logger.getLogger(daikuanfengmianFileBefore.class.getName());
    @Override
    public boolean fileTriggerExecute(FileTriggerField fileTrriger) {
        System.out.println("执行贷款封面数据获取!");
        DBExecuteTranMgr tranMgr = fileTrriger.dbExecTran;
        String ajCode = fileTrriger.env.docId;
        boolean retFlag =false;
        if (BasicStringUtil.isNotNullString(ajCode)) {
            String selectSql = "SELECT FIELD01 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
            String selectNameSql = "SELECT AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(daikuanfengmianFileBefore.class.getName());
            String FIELD01 = dbTran.getFirstSQLFieldValue(selectSql);
            String ajName = dbTran.getFirstSQLFieldValue(selectNameSql);
            System.out.println("FIELD01:" + FIELD01);
            if (BasicStringUtil.isNotNullString(FIELD01)) {
                cnfDBExecuteTranMgr dbTranMgr = new cnfDBExecuteTranMgr(daikuanfengmianFileBefore.class.getName(), "ntgjj");
                Map tmpMap = dbTranMgr.getSelectSQLFieldMap("SELECT * FROM V_DANGAN_DKJFM WHERE FIELD01 = " + FIELD01);
                tmpMap.put("AJ_NAME", ajName);
                tmpMap.put("AJ_CODE", ajCode);
                if (BasicStringUtil.isNotNullString((String)tmpMap.get("FIELD01"))) {
                    if (InsertData(dbTran, tmpMap)) {
                        System.out.println("执行贷款封面数据获取触发器成功完成!");
                        retFlag =true;
                    }
                    else {
                        System.out.println("数据插入失败!");
                    }
                }
                else {
                    System.out.println("tmpMap:" + tmpMap);
                    System.out.println("档案封面数据获取失败!");
                }
            } else {
                System.out.println("获取流水号FIELD01失败!");
            }
        } else {
            System.out.println("获取AJ_CODE失败!");
        }
        return retFlag;
    }

    private boolean InsertData(DBExecuteTranMgr dbTran, Map tmpMap) {
        boolean bRet = false;

        String instsql = "INSERT INTO DAFMDATA (FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,AJ_NAME,AJ_CODE) values('{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','" + tmpMap.get("AJ_NAME") + "','" + tmpMap.get("AJ_CODE") + "')";
        String exitSql = "SELECT * FROM DAFMDATA WHERE FIELD01='{:FIELD01}'";
        String updateSql = "UPDATE DAFMDATA SET FIELD02='{:FIELD02}',FIELD03='{:FIELD03}',FIELD04='{:FIELD04}',FIELD05='{:FIELD05}',FIELD06='{:FIELD06}',FIELD07='{:FIELD07}',FIELD08='{:FIELD08}',FIELD09='{:FIELD09}',AJ_NAME='" + tmpMap.get("AJ_NAME")+ "',AJ_CODE='" + tmpMap.get("AJ_CODE") + "' WHERE FIELD01='{:FIELD01}'";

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
