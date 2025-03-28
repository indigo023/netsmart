package storeMgr.doccreate;

import basic.*;
import basic.basicData.BasicNameValue;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.sqlrun.TreeInsertSqlRun;
import systemconfig.systemConfigMgr;

import java.util.Map;
import java.util.TreeMap;

public class synUserBranchUtil extends BasicClass {
    public static Logger logger = Logger.getLogger(synUserBranchUtil.class);

    private DBExecuteTranMgr _$1;

    private cnfDBExecuteTranMgr _$2;

    public synUserBranchUtil() {
        this._$1 = new DBExecuteTranMgr("SynchBranchService");
        this._$2 = new cnfDBExecuteTranMgr("SynchBranchService", systemConfigMgr.getConfigString("synuserbranch.syndbconn"));
        this._$2.setReadOnly(true);
    }

    public String getClassName() {
        return "SynchBranchService";
    }

    private boolean _$1(String paramString) {
        return this._$1.isExistsData("SELECT * FROM USERS WHERE NAME='" + paramString + "'");
    }

    private boolean _$2(String paramString) {
        String str = "SELECT BRANCH_CODE FROM BASIC_BRANCH_INFO WHERE BRANCH_CODE='" + paramString + "'";
        return this._$1.isExistsData(str);
    }

    private String _$3(String paramString) {
        String str = "SELECT CODE FROM BASIC_BRANCH_INFO WHERE BRANCH_CODE='" + paramString + "'";
        return this._$1.getFirstSQLFieldValue(str);
    }

    private String _$4(String paramString) {
        String str = "SELECT ID FROM BASIC_BRANCH_INFO WHERE BRANCH_CODE='" + paramString + "'";
        return this._$1.getFirstSQLFieldValue(str);
    }

    private String _$5(String paramString) {
        String str = systemConfigMgr.getConfigString("synuserbranch.synbranchsql");
        TreeMap treeMap;
        (treeMap = new TreeMap()).put("BRANCH_CODE", paramString);
        treeMap.put("AJ_BRANCH", paramString);
        treeMap.put("AJ_SCANBRANCH", paramString);
        str = BasicParamString.getParseString(str, treeMap);
        return this._$2.getSelectSQLFieldValue(str, "BRANCH_CODE");
    }

    private String _$6(String paramString) {
        String str = systemConfigMgr.getConfigString("synuserbranch.synbranchsql");
        TreeMap treeMap;
        (treeMap = new TreeMap()).put("BRANCH_CODE", paramString);
        treeMap.put("AJ_BRANCH", paramString);
        treeMap.put("AJ_SCANBRANCH", paramString);
        str = BasicParamString.getParseString(str, treeMap);
        return this._$2.getSelectSQLFieldValue(str, "PARENT_BRANCH_CODE");
    }

    private Map _$7(String paramString) {
        String str = systemConfigMgr.getConfigString("synuserbranch.synbranchsql");
        TreeMap treeMap;
        (treeMap = new TreeMap()).put("BRANCH_CODE", paramString);
        treeMap.put("AJ_BRANCH", paramString);
        treeMap.put("AJ_SCANBRANCH", paramString);
        str = BasicParamString.getParseString(str, treeMap);
        return this._$2.getSelectSQLFieldMap(str);
    }

    private Map _$8(String paramString) {
        String str = BasicParamString.getParseString(str = systemConfigMgr.getConfigString("synuserbranch.synusersql"), "user", paramString);
        Map map;
        return map = this._$2.getSelectSQLFieldMap(str);
    }

    private boolean _$9(String paramString) {
        boolean bool = false;
        Map map;
        if ((map = _$8(paramString)) != null) {
            String str = (String)map.get("BRANCH_CODE");
            if (_$2(str)) {
                String str1;
                if (BasicStringUtil.isNotNullString(str1 = _$3(str))) {
                    map.put("BRANCH_CODE", str1);
                    if (_$1(map))
                        bool = true;
                }
            } else if (_$10(str)) {
                String str1;
                if (BasicStringUtil.isNotNullString(str1 = _$3(str))) {
                    map.put("BRANCH_CODE", str1);
                    if (_$1(map))
                        bool = true;
                }
            } else {
                logger.info(getMessage());
            }
        } else {
            actionMessage("远程数据库连接出错,请检查!");
            logger.error("远程数据库连接出错,请检查!");
        }
        return bool;
    }

    private boolean _$10(String paramString) {
        boolean bool = false;
        String str = _$6(paramString);
        if (!_$2(str))
            if (BasicStringUtil.isNotNullString(str)) {
                if (_$10(str))
                    bool = true;
            } else {
                bool = true;
            }
        return bool = _$11(paramString);
    }

    public boolean synUser(String paramString) {
        boolean bool = false;
        if (this._$1.beginTran("synUser"))
            if (BasicStringUtil.isNotNullString(paramString))
                if (_$1(paramString)) {
                    bool = true;
                } else if (_$9(paramString)) {
                    bool = true;
                }
        if (bool) {
            this._$1.commitTran();
            BasicNameValue.reRefrshNameValue("BASIC_BRANCH_INFO");
            BasicNameValue.reRefrshNameValue("USERS");
        } else {
            this._$1.roolbackTran();
        }
        return bool;
    }

    public boolean synBranch(String paramString) {
        boolean bool = false;
        if (this._$1.beginTran("synBranch"))
            if (!_$2(paramString)) {
                if (!(bool = _$10(paramString)))
                    logger.info(getMessage());
            } else {
                bool = true;
            }
        if (bool) {
            this._$1.commitTran();
            BasicNameValue.reRefrshNameValue("BASIC_BRANCH_INFO");
        } else {
            this._$1.roolbackTran();
        }
        return bool;
    }

    private boolean _$1(Map paramMap) {
        boolean bool = false;
        String str = databaseIDMgr.getSequence((DBExecuteTranInterface)this._$1, "S_USERS");
        if (paramMap != null) {
            String str1 = (String)paramMap.get("NAME");
            if (!_$1(str1)) {
                String str2 = "";
                try {
                    str2 = BasicHmacMd5.HMAC_MD5(str, "gjj@1234");
                } catch (Exception exception2) {
                    Exception exception1;
                    (exception1 = null).printStackTrace();
                }
                DbFieldSqlUtil dbFieldSqlUtil;
                (dbFieldSqlUtil = new DbFieldSqlUtil("USERS", "")).addInsertField(new DbField("ID", str, "NUMBER"));
                dbFieldSqlUtil.addInsertField(new DbField("NAME", (String)paramMap.get("CODE")));
                dbFieldSqlUtil.addInsertField(new DbField("USERNAME", (String)paramMap.get("NAME")));
                dbFieldSqlUtil.addInsertField(new DbField("BRANCH_CODE", (String)paramMap.get("BRANCH_CODE")));
                dbFieldSqlUtil.addInsertField(new DbField("PASSWORD", str2));
                dbFieldSqlUtil.addInsertField(new DbField("MEMO", "SYNC"));
                if (this._$1.ExecuteUpdateOnlyoneSQL(dbFieldSqlUtil.getInsertSql())) {
                    bool = true;
                } else {
                    actionMessage("插入用户信息失败");
                }
            } else {
                bool = true;
            }
        } else {
            actionMessage("远程数据库连接出错,请检查!");
            logger.error("远程数据库连接出错,请检查!");
        }
        return bool;
    }

    private boolean _$11(String paramString) {
        boolean bool = false;
        String str1 = databaseIDMgr.getSequence((DBExecuteTranInterface)this._$1, "S_BASIC_BRANCH_INFO");
        String str2 = _$6(paramString);
        Map map = _$7(paramString);
        if (!_$2(paramString)) {
            if (BasicStringUtil.isNotNullString(str2) && map != null) {
                String str;
                if (BasicStringUtil.isNotNullString(str = _$4(str2))) {
                    DbFieldSqlUtil dbFieldSqlUtil;
                    (dbFieldSqlUtil = new DbFieldSqlUtil("BASIC_BRANCH_INFO", "")).addInsertField(new DbField("ID", str1, "NUMBER"));
                    dbFieldSqlUtil.addInsertField(new DbField("PARENT_ID", str, "NUMBER"));
                    dbFieldSqlUtil.addInsertField(new DbField("CODE", paramString));
                    dbFieldSqlUtil.addInsertField(new DbField("NAME", (String)map.get("NAME")));
                    dbFieldSqlUtil.addInsertField(new DbField("SHORTNAME", BasicStringUtil.nvl((String)map.get("SHORTNAME"), (String)map.get("NAME"))));
                    dbFieldSqlUtil.addInsertField(new DbField("TYPE", BasicStringUtil.nvl((String)map.get("T_TYPE"), "01")));
                    dbFieldSqlUtil.addInsertField(new DbField("BRANCH_FLAG", "0", "NUMBER"));
                    dbFieldSqlUtil.addInsertField(new DbField("DEL_FLAG", "0", "NUMBER"));
                    dbFieldSqlUtil.addInsertField(new DbField("BRANCH_CODE", paramString));
                    dbFieldSqlUtil.addInsertField(new DbField("PARENT_CODE", str2));
                    dbFieldSqlUtil.addInsertField(new DbField("BRANCH_MAN", "SYNC"));
                    if (this._$1.ExecuteUpdateOnlyoneSQL(dbFieldSqlUtil.getInsertSql())) {
                        String str3 = "SELECT COUNT(*) PARENT_CHILD_COUNT from BASIC_BRANCH_INFO where PARENT_ID=" + str;
                        String str4;
                        if (BasicStringUtil.isNotNullString(str4 = this._$1.getFirstSQLFieldValue(str3))) {
                            if (BasicNumberUtil.getNumber(str) == 0) {
                                str3 = "UPDATE BASIC_BRANCH_INFO SET LEVELS=1,OWNSTRING='" + str1 + "-' where  ID=" + str1;
                            } else {
                                str3 = "UPDATE BASIC_BRANCH_INFO SET HAS_CHILD=" + str4 + " where  ID=" + str;
                            }
                            if (this._$1.ExecuteUpdateOnlyoneSQL(str3)) {
                                str3 = "SELECT LEVELS PARENT_LEVEL,OWNSTRING PARENT_OWNSTRING FROM BASIC_BRANCH_INFO where  ID=" + str;
                                Map map1 = this._$1.getSelectSQLFieldMap(str3);
                                if (BasicNumberUtil.getNumber(str) > 0) {
                                    str3 = "UPDATE BASIC_BRANCH_INFO SET LEVELS=" + map1.get("PARENT_LEVEL") + "+1,OWNSTRING='" + map1.get("PARENT_OWNSTRING") + str1 + "-' where  ID=" + str1;
                                    if (this._$1.ExecuteUpdateOnlyoneSQL(str3))
                                        bool = true;
                                }
                            }
                        }
                    }
                } else {
                    actionMessage("机构代码:[" + paramString + "]在系统中没有找到父结点!");
                }
            } else {
                actionMessage("远程数据库连接出错,请检查!");
                logger.error("远程数据库连接出错,请检查!");
            }
        } else {
            bool = true;
        }
        return bool;
    }

    public boolean checkSynUserName(String paramString) {
        boolean bool = true;
        Map map;
        String str = String.valueOf((map = _$8(paramString)).get("CODE"));
        if (_$1(str)) {
            String str1 = String.valueOf(map.get("BRANCH_CODE"));
            String str2 = _$3(str1);
            map.put("BRANCH_CODE", str2);
            DbFieldSqlUtil dbFieldSqlUtil;
            (dbFieldSqlUtil = new DbFieldSqlUtil("USERS", "")).addUpdateField(new DbField("USERNAME", (String) map.get("NAME")));
            dbFieldSqlUtil.addUpdateField(new DbField("BRANCH_CODE", (String) map.get("BRANCH_CODE")));
            dbFieldSqlUtil.addWhereField(new DbField("NAME", (String) map.get("CODE")));
            bool = this._$1.ExecuteUpdateOnlyoneSQL(dbFieldSqlUtil.getUpdateSql());
        }
        return bool;
    }

    public boolean checkSynBranchName(String paramString) {
        boolean bool = true;
        Map map = _$7(paramString);
        if (_$2(paramString)) {
            String str1 = (String)map.get("PARENT_BRANCH_CODE");
            String str2 = _$4(paramString);
            String str3 = _$4(str1);
            if (BasicStringUtil.isNotNullString(str2, str3)) {
                DbFieldSqlUtil dbFieldSqlUtil;
                (dbFieldSqlUtil = new DbFieldSqlUtil("BASIC_BRANCH_INFO", "")).addUpdateField(new DbField("PARENT_ID", str3, "NUMBER"));
                dbFieldSqlUtil.addUpdateField(new DbField("NAME", (String)map.get("NAME")));
                dbFieldSqlUtil.addWhereField(new DbField("ID", str2, "NUMBER"));
                if (bool = this._$1.ExecuteUpdateOnlyoneSQL(dbFieldSqlUtil.getUpdateSql())) {
                    TreeInsertSqlRun treeInsertSqlRun;
                    (treeInsertSqlRun = new TreeInsertSqlRun()).insertTreeChange((DBExecuteTranInterface)this._$1, "BASIC_BRANCH_INFO", str2, str3);
                }
            }
        }
        return bool;
    }
}
