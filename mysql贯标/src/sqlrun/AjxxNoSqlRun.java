package sqlrun;

import basic.BasicClass;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBDatabaseMetaUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.DBTableField;
import rsmemory.RSMemoryDataOperator;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class AjxxNoSqlRun extends BasicClass implements customBasicSqlRunInterface {
    private static String _$1 = "LOCKAJXXAJNO";

    private String _$2;

    static {
        String str;
        if (BasicUtil.getBoolean(str = systemConfigMgr.getConfigString("identifyajxxno"))) {
            String str1 = null;
            DBDatabaseMetaUtil dBDatabaseMetaUtil = new DBDatabaseMetaUtil();
            DBExecuteTranMgr dBExecuteTranMgr = new DBExecuteTranMgr("rsmemory.sqlrun.AjxxNoSqlRun");
            if (!dBDatabaseMetaUtil.isExistTable((DBExecuteTranInterface)dBExecuteTranMgr, "LOAN_MAIN_AJXX_AJNO"))
                if (dBExecuteTranMgr.getDbType() == 90) {
                    str1 = "create table LOAN_MAIN_AJXX_AJNO";
                    str1 = String.valueOf(str1) + "(";
                    str1 = String.valueOf(str1) + "AJXX_NO_CONFIG \tVARCHAR2(128) not null,";
                    str1 = String.valueOf(str1) + "AJXX_NO    \t\tINTEGER not null";
                    str1 = String.valueOf(str1) + ")";
                    dBExecuteTranMgr.ExecuteUpdateSQL(str1);
                    str1 = "alter table LOAN_MAIN_AJXX_AJNO ";
                    str1 = String.valueOf(str1) + "add constraint PK_LOAN_MAIN_AJXX_AJNO primary key (AJXX_NO_CONFIG,AJXX_NO)";
                    dBExecuteTranMgr.ExecuteUpdateSQL(str1);
                }
        }
    }

    public String getClassName() {
        return getClass().getName();
    }

    public int sqlExecute(RSMemoryMgr paramRSMemoryMgr, String paramString) {
        System.out.println("paramString"+paramString);
        boolean bool = false;
        this._$2 = null;
        String str = systemConfigMgr.getConfigString("identifyajxxno");
        System.out.println("system.identifyajxxno:" + str);
        if (BasicUtil.getBoolean(str)) {
            if (paramRSMemoryMgr != null) {
                DBExecuteTranInterface dBExecuteTranInterface = ((RSMemoryDataOperator)paramRSMemoryMgr).dbExecTran;
                String str1 = (String)((RSMemoryDataOperator)paramRSMemoryMgr).tmpValueMap.get("rowChangeType");
                boolean bool1 = false;
                System.out.println("str1"+str1);
                if ("INSERT".equalsIgnoreCase(str1)) {
                    bool1 = insertAjxxno(paramRSMemoryMgr, paramString);
                } else if ("UPDATE".equalsIgnoreCase(str1)) {
                    bool1 = updateAjxxno(paramRSMemoryMgr, paramString);
                } else if ("DELETE".equalsIgnoreCase(str1)) {
                    bool1 = deleteAjxxno(paramRSMemoryMgr, paramString);
                }
                if (bool1)
                    bool = true;
            }
        } else {
            bool = true;
        }
        if (bool){
            return 1;
        }
        return 0;
    }

    private String _$1(Map paramMap) {
        String str1 = (String)paramMap.get("AJ_YEAR");
        String str2 = (String)paramMap.get("AJ_BRANCH");
        String str3 = (String)paramMap.get("AJ_TYPE");
        String str4 = (String)paramMap.get("AJ_SAVETIME");
        String str5;
        return str5 = "AJXXNO_" + str1 + "_" + str2 + "_" + str3 + "_" + str4;
    }

    private String _$1(RSMemoryMgr paramRSMemoryMgr) {
        String str1 = paramRSMemoryMgr.getRowChangeSqlParseValue("new", "AJ_YEAR");
        String str2 = paramRSMemoryMgr.getRowChangeSqlParseValue("new", "AJ_BRANCH");
        String str3 = paramRSMemoryMgr.getRowChangeSqlParseValue("new", "AJ_TYPE");
        String str4 = paramRSMemoryMgr.getRowChangeSqlParseValue("new", "AJ_SAVETIME");
        String str5;
        return str5 = "AJXXNO_" + str1 + "_" + str2 + "_" + str3 + "_" + str4;
    }

    private String _$2(RSMemoryMgr paramRSMemoryMgr) {
        String str1 = paramRSMemoryMgr.getRowChangeSqlParseValue("old", "AJ_YEAR");
        String str2 = paramRSMemoryMgr.getRowChangeSqlParseValue("old", "AJ_BRANCH");
        String str3 = paramRSMemoryMgr.getRowChangeSqlParseValue("old", "AJ_TYPE");
        String str4 = paramRSMemoryMgr.getRowChangeSqlParseValue("old", "AJ_SAVETIME");
        String str5;
        return str5 = "AJXXNO_" + str1 + "_" + str2 + "_" + str3 + "_" + str4;
    }

    private boolean _$1(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString1, String paramString2) {
        boolean bool = false;
        if (paramDBExecuteTranInterface != null && BasicStringUtil.isNotNullString(paramString1, paramString2)) {
            paramString2 = BasicStringUtil.fillLeftStringNotruncate(paramString2, 5, "0");
            HashMap hashMap;
            (hashMap = new HashMap()).put("AJ_CODE", paramString1);
            System.out.println("paramString1~~~"+paramString1);

            hashMap.put("AJ_NO", paramString2);
            System.out.println("paramString2~~~"+paramString2);
            DBTableField dBTableField;
            bool = (dBTableField = new DBTableField(paramDBExecuteTranInterface, "LOAN_MAIN_AJXX")).update(hashMap);
            System.out.println("bool~~~"+bool);
            this._$2 = paramString2;
        }
        return bool;
    }

    private boolean _$1(RSMemoryMgr paramRSMemoryMgr, String paramString) {
        boolean bool = false;
        if (paramRSMemoryMgr != null && BasicStringUtil.isNotNullString(paramString)) {
            DBExecuteTranInterface dBExecuteTranInterface = ((RSMemoryDataOperator)paramRSMemoryMgr).dbExecTran;
            String str = paramRSMemoryMgr.getRowChangeSqlParseValue("new", "AJ_CODE");
            if ((bool = _$1(dBExecuteTranInterface, str, paramString)) && BasicStringUtil.isNotNullString(this._$2)) {
                paramRSMemoryMgr.rowChangeMemorySpace("new", "AJ_NO", this._$2);
                paramRSMemoryMgr.rowChangeMemorySpace("row", "AJ_NO", this._$2);
                paramRSMemoryMgr.rowChangeMemorySpace("req", "AJ_NO", this._$2);
            }
        }
        return bool;
    }

    public boolean insertAjxxno(RSMemoryMgr paramRSMemoryMgr, String paramString) {
        boolean bool = false;
        DBExecuteTranInterface dBExecuteTranInterface = ((RSMemoryDataOperator)paramRSMemoryMgr).dbExecTran;
        String str;
        if (BasicStringUtil.isNotNullString(str = getAjxxAjno(dBExecuteTranInterface, _$1(paramRSMemoryMgr))))
            bool = _$1(paramRSMemoryMgr, str);
        return bool;
    }

    public boolean deleteAjxxno(RSMemoryMgr paramRSMemoryMgr, String paramString) {
        boolean bool = false;
        DBExecuteTranInterface dBExecuteTranInterface = ((RSMemoryDataOperator)paramRSMemoryMgr).dbExecTran;
        String str = paramRSMemoryMgr.getRowChangeSqlParseValue("old", "AJ_NO");
        return bool = _$2(dBExecuteTranInterface, _$2(paramRSMemoryMgr), str);
    }

    public boolean updateAjxxno(RSMemoryMgr paramRSMemoryMgr, String paramString) {
        boolean bool = false;
        DBExecuteTranInterface dBExecuteTranInterface = ((RSMemoryDataOperator)paramRSMemoryMgr).dbExecTran;
        String str1 = paramRSMemoryMgr.getRowChangeSqlParseValue("old", "AJ_NO");
        boolean bool1 = false;
        String str2 = _$1(paramRSMemoryMgr);
        String str3 = _$2(paramRSMemoryMgr);
        if (BasicStringUtil.isNotNullString(str2, str3) && !str2.equals(str3))
            bool1 = true;
        if (bool1) {
            boolean bool2;
            if (bool2 = _$2(dBExecuteTranInterface, str3, str1)) {
                String str;
                if (BasicStringUtil.isNotNullString(str = getAjxxAjno(dBExecuteTranInterface, str2)))
                    bool = _$1(paramRSMemoryMgr, str);
            }
        } else {
            bool = true;
        }
        return bool;
    }

    private boolean _$1(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        HashMap hashMap;
        (hashMap = new HashMap()).put("AJXX_NO_CONFIG", paramString);
        DBTableField dBTableField;
        return (dBTableField = new DBTableField(paramDBExecuteTranInterface, "LOAN_MAIN_AJXX_AJNO")).existInMap(hashMap);
    }

    private String _$2(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        String str = "select AJXX_NO from LOAN_MAIN_AJXX_AJNO where AJXX_NO_CONFIG='" + paramString + "' order by AJXX_NO";
        return paramDBExecuteTranInterface.getFirstSQLFieldValue(str);
    }

    private boolean _$2(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString1, String paramString2) {
        HashMap hashMap;
        (hashMap = new HashMap()).put("AJXX_NO_CONFIG", paramString1);
        hashMap.put("AJXX_NO", String.valueOf(BasicNumberUtil.getLongNumber(paramString2)));
        DBTableField dBTableField;
        return (dBTableField = new DBTableField(paramDBExecuteTranInterface, "LOAN_MAIN_AJXX_AJNO")).insert(hashMap);
    }

    private boolean _$3(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString1, String paramString2) {
        HashMap hashMap;
        (hashMap = new HashMap()).put("AJXX_NO_CONFIG", paramString1);
        hashMap.put("AJXX_NO", String.valueOf(BasicNumberUtil.getLongNumber(paramString2)));
        DBTableField dBTableField;
        return (dBTableField = new DBTableField(paramDBExecuteTranInterface, "LOAN_MAIN_AJXX_AJNO")).delete(hashMap);
    }

    public String getAjxxAjno(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        String str = null;
        synchronized (_$1) {
            str = _$2(paramDBExecuteTranInterface, paramString);
            System.out.println("getAjxxAjno:" + paramString + "--" + str);
            if (BasicStringUtil.isNotNullString(str)) {
                boolean bool = _$3(paramDBExecuteTranInterface, paramString, str);
                System.out.println("deleteDbAjxxno:" + paramString + "--" + str);
                if (!bool) {
                    str = null;
                    actionMessage("获取ajno成功，删除ajno失败!");
                }
            } else {
                str = paramDBExecuteTranInterface.getIdentifyValue(paramString);
            }
        }
        System.out.println("getAjxxAjno,str"+str);

        return str;
    }

    public boolean deleteAjxx(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        boolean bool = false;
        String str;
        if (BasicUtil.getBoolean(str = systemConfigMgr.getConfigString("identifyajxxno"))) {
            if (paramDBExecuteTranInterface != null && BasicStringUtil.isNotNullString(paramString)) {
                HashMap hashMap;
                (hashMap = new HashMap()).put("AJ_CODE", paramString);
                DBTableField dBTableField;
                Map map;
                if ((map = (dBTableField = new DBTableField(paramDBExecuteTranInterface, "LOAN_MAIN_AJXX")).selectRow(hashMap)) != null && map.size() > 0) {
                    String str1 = _$1(map);
                    String str2 = (String)map.get("AJ_NO");
                    if (BasicStringUtil.isNotNullString(str1, str2))
                        bool = _$2(paramDBExecuteTranInterface, str1, str2);
                }
            }
        } else {
            bool = true;
        }
        return bool;
    }

    public boolean updateAjxxno(DBExecuteTranInterface paramDBExecuteTranInterface, String paramString) {
        boolean bool = false;
        String str;
        if (BasicUtil.getBoolean(str = systemConfigMgr.getConfigString("identifyajxxno"))) {
            if (paramDBExecuteTranInterface != null && BasicStringUtil.isNotNullString(paramString)) {
                HashMap hashMap;
                (hashMap = new HashMap()).put("AJ_CODE", paramString);
                DBTableField dBTableField;
                Map map;
                if ((map = (dBTableField = new DBTableField(paramDBExecuteTranInterface, "LOAN_MAIN_AJXX")).selectRow(hashMap)) != null && map.size() > 0) {
                    String str1 = _$1(map);
                    String str2;
                    if (BasicStringUtil.isNotNullString(str2 = getAjxxAjno(paramDBExecuteTranInterface, str1)))
                        bool = _$1(paramDBExecuteTranInterface, paramString, str2);
                }
            }
        } else {
            bool = true;
        }
        return bool;
    }
}
