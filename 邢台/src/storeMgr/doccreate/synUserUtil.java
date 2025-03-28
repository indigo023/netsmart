package storeMgr.doccreate;

import basic.BasicClass;
import basic.BasicHmacMd5;
import basic.BasicStringUtil;
import basic.basicData.BasicNameValue;
import commonobject.CommonUser;
import database.*;

import java.util.Map;

public class synUserUtil extends BasicClass {
    private DBExecuteTranMgr _$1;

    private boolean _$2;

    public synUserUtil(DBExecuteTranMgr paramDBExecuteTranMgr) {
        if (paramDBExecuteTranMgr != null) {
            this._$2 = false;
            this._$1 = paramDBExecuteTranMgr;
            return;
        }
        this._$2 = true;
        this._$1 = new DBExecuteTranMgr("storeMgr.doccreate.synUserUtil");
    }

    public String getClassName() {
        return getClass().getName();
    }

    private boolean _$1(String paramString) {
        boolean bool = false;
        CommonUser commonUser;
        return bool = (commonUser = new CommonUser((DBExecuteTranInterface)this._$1)).getExistUserByCode(paramString);
    }

    public boolean InsertUserInfo(Map paramMap) {
        boolean bool = false;
        String str1 = null;
        String str2 = null;
        String str3 = null;
        String str4 = null;
        if (paramMap != null) {
            str1 = (String)paramMap.get("TAX_USER");
            str3 = (String)paramMap.get("TAX_GROUP");
            if (BasicStringUtil.isNotNullString(str1)) {
                if (!_$1(str1)) {
                    str2 = databaseIDMgr.getIdentifyValue((DBExecuteTranInterface)this._$1, "S_USERS");
                    str4 = "";
                    try {
                        str4 = BasicHmacMd5.HMAC_MD5(str2, "gjj@1234");
                    } catch (Exception exception2) {
                        Exception exception1;
                        (exception1 = null).printStackTrace();
                    }
                    DbFieldSqlUtil dbFieldSqlUtil;
                    (dbFieldSqlUtil = new DbFieldSqlUtil("USERS", "")).addInsertField(new DbField("ID", str2, "NUMBER"));
                    dbFieldSqlUtil.addInsertField(new DbField("NAME", (String)paramMap.get("TAX_USER")));
                    dbFieldSqlUtil.addInsertField(new DbField("USERNAME", (String)paramMap.get("TAX_USERNAME")));
                    dbFieldSqlUtil.addInsertField(new DbField("BRANCH_CODE", (String)paramMap.get("AJ_BRANCH")));
                    dbFieldSqlUtil.addInsertField(new DbField("PASSWORD", str4));
                    dbFieldSqlUtil.addInsertField(new DbField("MEMO", "SYNC"));
                    String str = dbFieldSqlUtil.getInsertSql();
                    System.out.println("insertUserSql:" + str);
                    if (this._$1.ExecuteUpdateOnlyoneSQL(str)) {
                        BasicNameValue.reRefrshNameValue("USERS");
                        bool = true;
                    } else {
                        actionMessage("插入用户信息失败");
                    }
                } else {
                    bool = true;
                }
                if (bool && BasicStringUtil.isNotNullString(str3)) {
                    synUserGroupUtil synUserGroupUtil;
                    (synUserGroupUtil = new synUserGroupUtil(this._$1)).InsertUserGroupInfo(str2, str3);
                }
            }
        } else {
            actionMessage("远程数据库连接出错,请检查!");
        }
        return bool;
    }
}

