package custom;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import rsmemory.comparerun.CompareCustomInterface;

public class yewuCompareCustom implements CompareCustomInterface {
    @Override
    public int compareExecute(String s, String s1) {
        DBExecuteTranMgr dbtran = new DBExecuteTranMgr(yewuCompareCustom.class.getName());
        String []temp =s.split(",");
        int i = 0;
        for (String field29:temp
             ) {
            String ajCode=dbtran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD29='"+field29+"' AND AJ_TYPE NOT LIKE '%_bak'");
            if (BasicStringUtil.isNotNullString(ajCode)) {
                i++;
                if (dbtran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD30 ='"+s+"' WHERE AJ_CODE='"+ajCode+"'")){
                    System.out.println("关联业务档案成功");
                }else {
                    System.out.println("关联业务档案失败,sql:"+"UPDATE LOAN_MAIN_AJXX SET FIELD30 ='"+s+"' WHERE AJ_CODE='"+ajCode+"'");
                }

            }
            System.out.println("无相关业务档案"+i);
        }
        if (i==0){
            return 0;
        }

        return 1;
    }
}
