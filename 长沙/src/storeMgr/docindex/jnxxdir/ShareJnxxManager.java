package storeMgr.docindex.jnxxdir;

import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import storeMgr.LoanMainAjxxName;

import java.util.Map;
import java.util.Vector;

public class ShareJnxxManager {
    private boolean _$1(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        boolean bool = false;
        if (BasicStringUtil.isNotNullString(paramString) && !"0".equals(paramString)) {
            String str = "SELECT ID FROM LOAN_MAIN_SHARE_AJXXNAME WHERE HAS_CHILD=0 AND IS_SHARE=1 AND ID=" + paramString;
            bool = paramDBExecuteTranInterface.isExistsData(str);
        }
        return bool;
    }

    private boolean _$2(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        boolean bool = false;
        String str1 = "SELECT SHARE_ID FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE IS_SHARE=1 AND ID=" + paramString;
        String str2;
        if (BasicStringUtil.isNotNullString(str2 = paramDBExecuteTranInterface.getFirstSQLFieldValue(str1)) &&
                !"0".equals(str2)) {
            str1 = "SELECT ID FROM LOAN_MAIN_SHARE_AJXXNAME WHERE HAS_CHILD=0 AND IS_SHARE=1 AND ID=" + str2;
            bool = paramDBExecuteTranInterface.isExistsData(str1);
        }
        return bool;
    }

    public Vector getAjxxJnxxNo(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        Vector<Map> localVector = new Vector();
        String str1 = null;
        String str2 = null;
        String str3 = "SELECT AJ_CODE,JNXX_NO,FILE_NUM FROM  WHERE AJ_CODE='" + paramString + "'";
        Map localMap1 = paramDBExecuteTranInterface.ExecuteSelectAllSQL(str3);
        Map localMap2 = null;
        for (int i = 1; i < localMap1.size(); i++) {
            if ((localMap2 =
                    (Map) localMap1.get(String.valueOf(i))) != null) {
                str1 = (String) localMap2.get("AJ_CODE");
                str2 = (String) localMap2.get("JNXX_NO");
                if (_$2(paramDBExecuteTranInterface, str2))
                    localVector.add(localMap2);
            }
        }
        return localVector;
    }

    public Vector getSaveAjxxJnxxNo(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        Vector<Map> localVector = new Vector();
        String str1 = null;
        String str2 = null;
        String str3 = "SELECT AJ_CODE,JNXX_NO,FILE_NUM,SHARE_AJ_CODE,SHARE_JNXX_NO,SHARE_FILE_NUM FROM  WHERE AJ_CODE='" + paramString + "' and FILE_NUM>0 and SHARE_FILE_NUM=0";
        Map localMap1 = paramDBExecuteTranInterface.ExecuteSelectAllSQL(str3);
        Map localMap2 = null;
        for (int i = 1; i < localMap1.size(); i++) {
            if ((localMap2 =
                    (Map) localMap1.get(String.valueOf(i))) != null) {
                str1 = (String) localMap2.get("AJ_CODE");
                str2 = (String) localMap2.get("JNXX_NO");
                if (_$2(paramDBExecuteTranInterface, str2))
                    localVector.add(localMap2);
            }
        }
        return localVector;
    }

    public Vector getShareAjxxJnxxNo(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        Vector<Map<String, String>> localVector = new Vector();
        String str1 = null;
        String str2 = null;
        String str3 = "SELECT AJ_CODE,JNXX_NO,FILE_NUM FROM  WHERE AJ_CODE='" + paramString + "' and SHARE_FILE_NUM=0 and FILE_NUM=0";
        Map localMap1 = paramDBExecuteTranInterface.ExecuteSelectAllSQL(str3);
        Map<String, String> localMap2 = null;
        for (int i = 1; i < localMap1.size(); i++) {
            if ((localMap2 =
                    (Map) localMap1.get(String.valueOf(i))) != null) {
                str1 = (String) localMap2.get("AJ_CODE");
                str2 = (String) localMap2.get("JNXX_NO");
                String str4 = "SELECT SHARE_ID FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE IS_SHARE=1 AND ID=" + str2;
                String str5 = paramDBExecuteTranInterface.getFirstSQLFieldValue(str4);
                if (_$1(paramDBExecuteTranInterface, str5)) {
                    localMap2.put("SHARE_ID", str5);
                    localVector.add(localMap2);
                }
            }
        }
        return localVector;
    }
}
