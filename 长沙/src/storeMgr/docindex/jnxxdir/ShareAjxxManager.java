package storeMgr.docindex.jnxxdir;

import basic.BasicClass;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import storeMgr.LoanMainAjxxName;
import systemconfig.systemConfigMgr;

import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

public class ShareAjxxManager extends BasicClass {
    private static String _$1 = systemConfigMgr.getConfigString("shareajxxtype");

    private static String _$2 = "共享文件";

    private static String _$3 = systemConfigMgr.getConfigString("shareajxxbranch");

    private String _$4;

    private String _$5;

    private AjxxInfoField _$6;

    private AjxxInfoField _$7;

    public String shareAjCode;

    public String shareJnxxNo;

    public String ajShareId;

    public String shareFileNum;

    private DBExecuteTranMgr _$8;

    private boolean _$9;

    public ShareAjxxManager(DBExecuteTranMgr paramDBExecuteTranMgr, String paramString) {
        this._$4 = paramString;
        if (paramDBExecuteTranMgr != null) {
            this._$9 = false;
            this._$8 = paramDBExecuteTranMgr;
        } else {
            this._$9 = true;
            this._$8 = new DBExecuteTranMgr("storeMgr.docindex.jnxxdir.ShareAjxxManager");
        }
        this._$5 = null;
        this.shareJnxxNo = null;
        this.shareFileNum = null;
        this.shareAjCode = null;
        this.ajShareId = null;
        this._$6 = null;
        this._$7 = null;
    }

    private String _$1() {
        String str = "SELECT Name FROM LOAN_MAIN_SHARE_AJXXNAME WHERE HAS_CHILD=0 AND IS_SHARE=1 AND ID=" + this.shareJnxxNo;
        System.out.println("==================str===================" + str);
        return this._$8.getFirstSQLFieldValue(str);
    }

    private boolean _$1(Map paramMap) {
        boolean bool = false;
        if (paramMap != null) {
            String str1 = null;
            DbFieldSqlUtil localDbFieldSqlUtil = new DbFieldSqlUtil("LOAN_MAIN_SHARE", null);
            String str2 = "SELECT SHARE_KEYWORD FROM LOAN_MAIN_SHARE WHERE SHARE_KEYWORD='" + this.ajShareId + "' and SHARE_ID=" + paramMap.get("SHARE_ID");
            if (this._$8.isExistsData(str2)) {
                localDbFieldSqlUtil.addUpdateField(new DbField("SHARE_AJ_CODE", "{:SHARE_AJ_CODE}", "STRING"));
                localDbFieldSqlUtil.addUpdateField(new DbField("SHARE_JNXX_NO", "{:SHARE_JNXX_NO}", "NUMBER"));
                localDbFieldSqlUtil.addUpdateField(new DbField("SHARE_FILE_NUM", "{:SHARE_FILE_NUM}", "NUMBER"));
                localDbFieldSqlUtil.addWhereField(new DbField("SHARE_KEYWORD", "{:SHARE_KEYWORD}", "STRING"));
                localDbFieldSqlUtil.addWhereField(new DbField("SHARE_ID", "{:SHARE_ID}", "NUMBER"));
                str1 = localDbFieldSqlUtil.getUpdateSql();
            } else {
                localDbFieldSqlUtil.addInsertField(new DbField("SHARE_KEYWORD", "{:SHARE_KEYWORD}", "STRING"));
                localDbFieldSqlUtil.addInsertField(new DbField("SHARE_ID", "{:SHARE_ID}", "NUMBER"));
                localDbFieldSqlUtil.addInsertField(new DbField("SHARE_AJ_CODE", "{:SHARE_AJ_CODE}", "STRING"));
                localDbFieldSqlUtil.addInsertField(new DbField("SHARE_JNXX_NO", "{:SHARE_JNXX_NO}", "NUMBER"));
                localDbFieldSqlUtil.addInsertField(new DbField("SHARE_FILE_NUM", "{:SHARE_FILE_NUM}", "NUMBER"));
                str1 = localDbFieldSqlUtil.getInsertSql();
            }
            str1 = BasicParamString.getParseString(str1, paramMap);
            bool = this._$8.ExecuteUpdateOnlyoneSQL(str1);
        }
        return bool;
    }

    private boolean _$10() {
        boolean bool1 = false;
        boolean bool2 = false;
        String str1 = null;
        String str2 = null;
        Map<?, String> localMap = null;
        ShareJnxxManager localShareJnxxManager;
        Vector<Map> localVector;
        if ((localVector = (
                localShareJnxxManager =
                        new ShareJnxxManager())
                .getAjxxJnxxNo((DBExecuteTranInterface) this._$8, this._$4)) != null)
            if (!localVector.isEmpty()) {
                for (int i = 0; i < localVector.size(); i++) {
                    bool2 = false;
                    str2 = (localMap =
                            localVector.get(i))
                            .get("JNXX_NO");
                    this._$5 = str2;
                    if (_$13())
                        if (_$6())
                            if (_$14()) {
                                bool1 = true;
                                bool2 = true;
                            }
                    System.out.println("-------------ShareAjxxManager-------------");
                    System.out.println("ajCode:" + str1);
                    System.out.println("jnxxNo:" + this._$5);
                    System.out.println("bFind:" + bool2);
                    System.out.println("-------------ShareAjxxManager-------------");
                    if (!bool2)
                        _$9();
                }
                return bool1;
            }
        bool1 = true;
        return bool1;
    }

    private boolean _$11() {
        String str = "SELECT SHARE_KEYWORD FROM LOAN_MAIN_SHARE WHERE SHARE_KEYWORD='" + this.ajShareId + "' and SHARE_ID=" + this.shareJnxxNo;
        return this._$8.isExistsData(str);
    }

    private Map _$12() {
        String str = "SELECT SHARE_AJ_CODE,SHARE_JNXX_NO,SHARE_FILE_NUM FROM LOAN_MAIN_SHARE WHERE SHARE_KEYWORD='" + this.ajShareId + "' and SHARE_ID=" + this.shareJnxxNo;
        return this._$8.getSelectSQLFieldMap(str);
    }

    private boolean _$13() {
        boolean bool = false;
        TreeMap<Object, Object> localTreeMap = new TreeMap<Object, Object>();
        Object localObject = null;
        this._$6 = null;
        this.shareJnxxNo = null;
        if (_$2()) {
            this._$6 = new AjxxInfoField((DBExecuteTranInterface) this._$8, this._$4);
            if (this._$6.isExistAjxx()) {
                String str;
                if (BasicStringUtil.isNotNullString(str = _$8())) {
                    this.ajShareId = this._$6.getAjShareId(str);
                } else {
                    this.ajShareId = this._$6.getAjShareId();
                }
                if (BasicStringUtil.isNotNullString(this.ajShareId) && !"0".equals(this.ajShareId)) {
                    if (_$11()) {
                        Map localMap = _$12();
                        this.shareAjCode = (String) localMap.get("SHARE_AJ_CODE");
                        this.shareJnxxNo = (String) localMap.get("SHARE_JNXX_NO");
                        bool = true;
                    } else {
                        this.shareAjCode = _$3();
                        if (BasicStringUtil.isNotNullString(this.shareAjCode)) {
                            bool = _$6();
                            actionMessage("共享案卷信息已经存在!");
                        }
                    }
                } else {
                    actionMessage("案卷共享信息代码并不存在!");
                }
            } else {
                actionMessage("案卷信息并不存在!");
            }
        } else {
            actionMessage("无效的共享id!");
        }
        return bool;
    }

    private boolean _$14() {
        boolean bool = false;
        JnxxInfoField localJnxxInfoField1 = new JnxxInfoField((DBExecuteTranInterface) this._$8, this._$4, this._$5);
        JnxxInfoField localJnxxInfoField2 = new JnxxInfoField((DBExecuteTranInterface) this._$8, this.shareAjCode, this.shareJnxxNo);
        if (localJnxxInfoField1.isExistJnxx() && localJnxxInfoField2.isExistJnxx()) {
            if (localJnxxInfoField1.getVolumeId() <= 0) {
                if (localJnxxInfoField2.getFileNum() > 0) {
                    this.shareFileNum = String.valueOf(localJnxxInfoField2.getFileNum());
                    DbFieldSqlUtil localDbFieldSqlUtil1;
                    (localDbFieldSqlUtil1 =
                            new DbFieldSqlUtil("", null))
                            .addUpdateField(new DbField("SHARE_AJ_CODE", this.shareAjCode, "STRING"));
                    localDbFieldSqlUtil1.addUpdateField(new DbField("SHARE_JNXX_NO", this.shareJnxxNo, "NUMBER"));
                    localDbFieldSqlUtil1.addUpdateField(new DbField("SHARE_FILE_NUM", this.shareFileNum, "NUMBER"));
                    localDbFieldSqlUtil1.addWhereField(new DbField("AJ_CODE", this._$4, "STRING"));
                    localDbFieldSqlUtil1.addWhereField(new DbField("JNXX_NO", this._$5, "NUMBER"));
                    String str1 = localDbFieldSqlUtil1.getUpdateSql();
                    if (bool =
                            this._$8.ExecuteUpdateOnlyoneSQL(str1)) {
                        DbFieldSqlUtil localDbFieldSqlUtil2;
                        (localDbFieldSqlUtil2 =
                                new DbFieldSqlUtil("", null))
                                .addUpdateField(new DbField("SHARE_USE_FLAG", "SHARE_USE_FLAG+1", "NUMBER"));
                        localDbFieldSqlUtil2.addWhereField(new DbField("AJ_CODE", this.shareAjCode, "STRING"));
                        localDbFieldSqlUtil2.addWhereField(new DbField("JNXX_NO", this.shareJnxxNo, "NUMBER"));
                        String str2 = localDbFieldSqlUtil2.getUpdateSql();
                        bool = this._$8.ExecuteUpdateOnlyoneSQL(str2);
                    }
                } else {
                    bool = true;
                }
            } else {
                bool = true;
            }
        } else {
            actionMessage("共享案卷目录查询失败！");
        }
        return bool;
    }

    private boolean _$2() {
        boolean bool = false;
        String str = "SELECT SHARE_ID FROM " + LoanMainAjxxName.getLoanMainAjxxName() + "  WHERE IS_SHARE=1 AND ID=" + this._$5;
        this.shareJnxxNo = this._$8.getFirstSQLFieldValue(str);
        if (BasicStringUtil.isNotNullString(this.shareJnxxNo) && !"0".equals(this.shareJnxxNo)) {
            str = "SELECT ID FROM LOAN_MAIN_SHARE_AJXXNAME WHERE HAS_CHILD=0 AND IS_SHARE=1 AND ID=" + this.shareJnxxNo;
            bool = this._$8.isExistsData(str);
        }
        return bool;
    }

    private String _$3() {
        String str = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + _$1 + "' and AJ_SHARE_ID='" + this.ajShareId + "'";
        return this._$8.getFirstSQLFieldValue(str);
    }

    private boolean _$4() {
        String str = "SELECT AJ_CODE FROM  WHERE AJ_CODE='" + this.shareAjCode + "' and JNXX_NO=" + this.shareJnxxNo;
        return this._$8.isExistsData(str);
    }

    private boolean _$5() {
        boolean bool = false;
        TreeMap<Object, Object> localTreeMap = new TreeMap<Object, Object>();
        Object localObject = null;
        this._$6 = null;
        this.shareJnxxNo = null;
        if (_$2()) {
            this._$6 = new AjxxInfoField((DBExecuteTranInterface) this._$8, this._$4);
            if (this._$6.isExistAjxx()) {
                String str;
                if (BasicStringUtil.isNotNullString(str = _$8())) {
                    this.ajShareId = this._$6.getAjShareId(str);
                } else {
                    this.ajShareId = this._$6.getAjShareId();
                }
                if (BasicStringUtil.isNotNullString(this.ajShareId) && !"0".equals(this.ajShareId)) {
                    this.shareAjCode = _$3();
                    if (BasicStringUtil.isNotNullString(this.shareAjCode)) {
                        bool = true;
                        actionMessage("共享案卷信息已经存在!");
                    }
                } else {
                    actionMessage("案卷共享信息代码并不存在!");
                }
            } else {
                actionMessage("案卷信息并不存在!");
            }
        } else {
            actionMessage("无效的共享id!");
        }
        return bool;
    }

    private boolean _$6() {
        boolean bool = false;
        Object localObject = null;
        TreeMap<Object, Object> localTreeMap = new TreeMap<Object, Object>();
        if (BasicStringUtil.isNotNullString(this.shareAjCode, this.ajShareId, this.shareJnxxNo)) {
            this._$7 = new AjxxInfoField((DBExecuteTranInterface) this._$8, this.shareAjCode);
            if (this._$7.isExistAjxx()) {
                if (_$4())
                    bool = true;
            } else {
                actionMessage("共享案卷信息查询失败!");
            }
        } else {
            actionMessage("共享案卷并不存在!");
        }
        return bool;
    }

    private boolean _$7() {
        boolean bool = false;
        JnxxInfoField localJnxxInfoField1 = new JnxxInfoField((DBExecuteTranInterface) this._$8, this._$4, this._$5);
        JnxxInfoField localJnxxInfoField2 = new JnxxInfoField((DBExecuteTranInterface) this._$8, this.shareAjCode, this.shareJnxxNo);
        if (localJnxxInfoField1.isExistJnxx() && localJnxxInfoField2.isExistJnxx()) {
            if (localJnxxInfoField1.getVolumeId() <= 0) {
                if (localJnxxInfoField2.getFileNum() > 0) {
                    ShareFileManager localShareFileManager;
                    (localShareFileManager =
                            new ShareFileManager())
                            .setDocServerIp(systemConfigMgr.getConfigString("docsvrconfig.docsvraddr"));
                    localShareFileManager.setAjxxCode(this._$4);
                    localShareFileManager.setJnxxNo(this._$5);
                    localShareFileManager.setShareAjxxCode(this.shareAjCode);
                    localShareFileManager.setShareJnxxNo(this.shareJnxxNo);
                    bool = localShareFileManager.insertShareFile();
                } else {
                    bool = true;
                }
            } else {
                bool = true;
            }
        } else {
            actionMessage("共享案卷目录查询失败！");
        }
        return bool;
    }

    private String _$8() {
        String str = "SELECT SHARE_FIELD FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE IS_SHARE=1 AND ID=" + this._$5;
        return this._$8.getFirstSQLFieldValue(str);
    }

    private boolean _$9() {
        boolean bool = false;
        if (this._$6 != null && this._$6.isExistAjxx()) {
            String str = "select * from LOAN_MAIN_AJXXNAME_CONFIG where del_flag=0 and PARENT_ID=" + this._$5 + " order by ITEM_ORDER";
            Map localMap1;
            if ((localMap1 =
                    this._$8.ExecuteSelectAllSQL(str)) != null)
                for (int i = 1; i < localMap1.size(); i++) {
                    Map localMap2 = (Map) localMap1.get(String.valueOf(i));
                    ShareAjxxConfig localShareAjxxConfig;
                    if ((localShareAjxxConfig =
                            new ShareAjxxConfig((DBExecuteTranInterface) this._$8, this._$6, localMap2))
                            .findAjxxShareField()) {
                        this._$7 = localShareAjxxConfig.ajxxShareField;
                        this.shareAjCode = localShareAjxxConfig.shareAjCode;
                        this.shareJnxxNo = localShareAjxxConfig.shareJnxxNo;
                        if (_$14()) {
                            bool = true;
                            break;
                        }
                    }
                }
        }
        return bool;
    }

    public String getClassName() {
        return getClassName();
    }

    public boolean mangerShareAjxx() {
        boolean bool1 = false;
        boolean bool2 = false;
        Map localMap = null;
        String str1 = null;
        ShareJnxxManager localShareJnxxManager;
        Vector<Map> localVector;
        if ((localVector = (
                localShareJnxxManager =
                        new ShareJnxxManager())
                .getShareAjxxJnxxNo((DBExecuteTranInterface) this._$8, this._$4)) != null)
            if (!localVector.isEmpty()) {
                for (int i = 0; i < localVector.size(); i++) {
                    bool2 = false;
                    localMap = localVector.get(i);
                    this._$5 = (String) localMap.get("JNXX_NO");
                    str1 = (String) localMap.get("SHARE_ID");
                    if (_$13())
                        if (_$14()) {
                            bool1 = true;
                            bool2 = true;
                        }
                    System.out.println("-------------ShareAjxxManager-------------");
                    System.out.println("ajCode:" + this._$4);
                    System.out.println("jnxxNo:" + this._$5);
                    System.out.println("bFind:" + bool2);
                    System.out.println("-------------ShareAjxxManager-------------");
                    if (!bool2)
                        if ((bool2 =
                                _$9()) &&
                                this._$6 != null && BasicStringUtil.isNotNullString(str1, this.shareAjCode, this.shareJnxxNo)) {
                            String str2;
                            if (BasicStringUtil.isNotNullString(str2 = _$8())) {
                                this.ajShareId = this._$6.getAjShareId(str2);
                            } else {
                                this.ajShareId = this._$6.getAjShareId();
                            }
                            if (BasicStringUtil.isNotNullString(this.ajShareId) && !"0".equals(this.ajShareId)) {
                                TreeMap<Object, Object> localTreeMap;
                                (localTreeMap =
                                        new TreeMap<Object, Object>())
                                        .put("SHARE_KEYWORD", this.ajShareId);
                                localTreeMap.put("SHARE_ID", str1);
                                localTreeMap.put("SHARE_AJ_CODE", this.shareAjCode);
                                localTreeMap.put("SHARE_JNXX_NO", this.shareJnxxNo);
                                localTreeMap.put("SHARE_FILE_NUM", this.shareFileNum);
                                bool2 = _$1(localTreeMap);
                            }
                        }
                }
                return bool1;
            }
        bool1 = true;
        return bool1;
    }
}
