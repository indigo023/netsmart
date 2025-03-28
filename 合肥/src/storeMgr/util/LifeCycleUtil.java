package storeMgr.util;

import database.DBExecuteTranMgr;

public class LifeCycleUtil
{
    public void lifeCycle(String userCode, String ajCode, String flag)
    {
        DBExecuteTranMgr tranMgr =new DBExecuteTranMgr();
        String sql01 = "insert into mark (aj_code,user_code,flag) values ('" + ajCode + "','" + userCode + "','" + flag + "')";
        tranMgr.ExecuteUpdateOnlyoneSQL(sql01);  // ---------无dbTran事物，不要进行更新操作。
    }
}