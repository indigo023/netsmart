package custom;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import rsmemory.comparerun.CompareCustomInterface;

import java.util.HashMap;
import java.util.Map;

public class caiwuCompareCustom implements CompareCustomInterface {
    @Override
    public int compareExecute(String s, String s1) {
        DBExecuteTranMgr dbtran = new DBExecuteTranMgr(caiwuCompareCustom.class.getName());
        Map ajTypeMap = dbtran.ExecuteSelectAllSQL("SELECT code FROM basic_doc_info WHERE OWNSTRING LIKE '9999-0-4-%'");
        Map tempMap = new HashMap();

        for (int i = 1; i < ajTypeMap.size(); i++) {
            tempMap = (Map) ajTypeMap.get(String.valueOf(i));
            String ajType= String.valueOf(tempMap.get("CODE"));
            if (BasicStringUtil.isEqualInString(s,ajType)){
                System.out.println("此类档案为财务  不显示按钮");
                return 0;
            }
        }
        return 1;
    }
}
