package storeMgr.docindex.jnxxdir;

import basic.BasicLoadExcelFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import rsmemory.sqlrun.TreeInsertSqlRun;
import storeMgr.doccreate.docCloneParamUtil;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

public class docYwxtJnxxLoadExcel {
    private String _$1;

    private String _$2;

    private String _$3;

    private String _$4;

    private String _$5;

    private String _$6;

    private String _$7;

    private String _$8;

    private String _$9;

    private String _$10;

    private String _$11;

    private String _$12;

    private String _$13;

    private String _$14;

    private String _$15;

    private DBExecuteTranMgr _$16;

    private docYwxtJnxxLoadLog _$17;

    public boolean loadExcelFile(String paramString) {
        byte b = 1;
        this._$16 = new DBExecuteTranMgr("docYwxtJnxxLoadExcel");
        this._$17 = new docYwxtJnxxLoadLog(this._$16);
        BasicLoadExcelFileUtil basicLoadExcelFileUtil;
        if ((basicLoadExcelFileUtil = new BasicLoadExcelFileUtil()).loadExcelFile(paramString, 1, 9))
            if (this._$16.beginTran("loadExcelFile")) {
                this._$17.insertLoadFileLog(paramString);
                while (basicLoadExcelFileUtil.hasNext()) {
                    Map map;
                    if ((map = basicLoadExcelFileUtil.next()) != null) {
                        this._$1 = BasicStringUtil.nvl((String)map.get("COL01"), this._$1);
                        this._$2 = BasicStringUtil.nvl((String)map.get("COL02"), this._$2);
                        this._$3 = BasicStringUtil.nvl((String)map.get("COL03"), this._$3);
                        this._$4 = BasicStringUtil.nvl((String)map.get("COL04"), this._$4);
                        this._$6 = (String)map.get("COL05");
                        this._$5 = (String)map.get("COL06");
                        this._$10 = (String)map.get("COL07");
                        this._$11 = (String)map.get("COL08");
                        this._$12 = BasicStringUtil.nvl((String)map.get("COL09"), this._$12);
                        System.out.println("begin excel row:" + ++b + "=" + this._$1);
                        if (BasicStringUtil.isNotNullString(this._$2) && !this._$2.equals(this._$7)) {
                            this._$7 = this._$2;
                            if (BasicStringUtil.isNullString((String)map.get("COL03")))
                                this._$3 = this._$2;
                        }
                        if (BasicStringUtil.isNullString(this._$5))
                            this._$5 = "";
                        if (!BasicNumberUtil.isNumberString(this._$6))
                            if (BasicStringUtil.isNullString(this._$3)) {
                                this._$6 = "1";
                            } else if (BasicStringUtil.isNotNullString(this._$3) && !this._$3.equals(this._$8)) {
                                this._$6 = "1";
                            } else if (BasicNumberUtil.isNumberString(this._$9)) {
                                this._$6 = String.valueOf(BasicNumberUtil.getNumber(this._$9) + 1);
                            } else {
                                this._$6 = "1";
                            }
                        this._$8 = this._$3;
                        this._$9 = this._$6;
                        if (!BasicNumberUtil.isNumberString(this._$11))
                            this._$11 = "1";
                        if (BasicStringUtil.isNotNullString(this._$10)) {
                            this._$13 = null;
                            _$1();
                            _$2();
                            _$3();
                            _$4();
                        }
                    }
                }
                this._$17.updateLoadDoccount();
                this._$16.commitTran();
            } else {
                this._$16.roolbackTran();
            }
        return true;
    }

    private boolean _$1() {
        System.out.println(String.valueOf(this._$1) + "-" + this._$2 + "-" + this._$3 + "-" + this._$4 + "-" + this._$6 + "-" + this._$5 + "-" + this._$10 + "-" + this._$11);
        String str = _$2(this._$1);
        boolean bool1 = false;
        boolean bool2 = false;
        boolean bool3 = false;
        if ("0".equals(str)) {
            if (_$1(str, this._$1, false)) {
                str = _$1(str, this._$1);
                bool1 = true;
            }
        } else {
            bool1 = true;
        }
        if (_$3(str, this._$2)) {
            str = _$2(str, this._$2);
            bool2 = true;
        } else if (_$1(str, this._$2, false)) {
            str = _$1(str, this._$2);
            bool2 = true;
        }
        if (bool2)
            if (BasicStringUtil.isNotNullString(this._$2, this._$3) && this._$2.equals(this._$3)) {
                _$1(str);
                _$3(str);
                bool3 = true;
            } else if (_$3(str, this._$3)) {
                str = _$2(str, this._$3);
                _$3(str);
                bool3 = true;
            } else if (_$2(str, this._$3, true)) {
                str = _$2(str, this._$3);
                _$3(str);
                bool3 = true;
            }
        return !(!bool1 || !bool2 || !bool3);
    }

    private boolean _$1(String paramString1, String paramString2, boolean paramBoolean) {
        Vector vector;
        if ((vector = BasicStringUtil.getSplitStringVector(paramString2, "/", "\\")) != null && vector.size() > 1) {
            for (byte b = 0; b < vector.size(); b++) {
                String str1 = null;
                String str2;
                if (BasicStringUtil.isNotNullString(str2 = String.valueOf(vector.get(b)))) {
                    if (BasicStringUtil.isNullString(paramString1) || "0".equals(paramString1)) {
                        str1 = _$2(str2);
                    } else {
                        str1 = _$2(paramString1, str2);
                    }
                    if (BasicStringUtil.isNullString(str1) || "0".equals(str1)) {
                        if (_$2(paramString1, str2, false))
                            paramString1 = _$2(paramString1, str2);
                    } else {
                        paramString1 = str1;
                    }
                }
            }
            if (BasicNumberUtil.getLongNumber(paramString1) > 0L)
                return true;
        } else {
            return _$2(paramString1, paramString2, paramBoolean);
        }
        return false;
    }

    private boolean _$2(String paramString1, String paramString2, boolean paramBoolean) {
        boolean bool = true;
        if (!_$3(paramString1, paramString2)) {
            String str1 = "select DOC_ID from BASIC_DOC_BUSINESS where BUSINESS_CODE='" + this._$12 + "'";
            String str2 = this._$16.getFirstSQLFieldValue(str1);
            Map map = this._$16.getSelectSQLFieldMap("select * from BASIC_DOC_INFO where id=" + str2);
            System.out.println("copyDocId:" + str2);
            System.out.println("copyDocMap:" + map);
            String str3 = "insert into basic_doc_info(id,parent_id,code,name,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)values({:ID},{:PARENT_ID},'{:CODE}','{:NAME}','{:DOC_CLASS}','{:DOC_TYPE}',{:DOC_TIME},{:DOC_SAVE})";
            String str4 = this._$16.getSequence("S_BASIC_DOC_INFO");
            if (!_$4("BASIC_DOC_INFO", str4)) {
                String str = BasicStringUtil.fillLeftStringNotruncate(str4, 4, "0");
                TreeMap treeMap = new TreeMap();
                if (map != null && map.size() > 1) {
                    treeMap.putAll(map);
                    str3 = "insert into basic_doc_info(id,parent_id,code,name,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE,DOC_IMAGE,DOC_REC,DOC_FILEINDEX,DOC_SHARE)values({:ID},{:PARENT_ID},'{:CODE}','{:NAME}','{:DOC_CLASS}','{:DOC_TYPE}',{:DOC_TIME},{:DOC_SAVE},{:DOC_IMAGE},{:DOC_REC},{:DOC_FILEINDEX},{:DOC_SHARE})";
                } else {
                    treeMap.put("DOC_TYPE", "02");
                    treeMap.put("DOC_TIME", "8");
                    treeMap.put("DOC_SAVE", "0");
                }
                treeMap.put("ID", str4);
                treeMap.put("PARENT_ID", paramString1);
                treeMap.put("CODE", str);
                treeMap.put("DOC_CLASS", str);
                treeMap.put("NAME", paramString2);
                str3 = BasicParamString.getParseString(str3, treeMap);
                if (bool = this._$16.ExecuteUpdateOnlyoneSQL(str3)) {
                    TreeInsertSqlRun treeInsertSqlRun;
                    (treeInsertSqlRun = new TreeInsertSqlRun()).insertTreeChange((DBExecuteTranInterface)this._$16, "BASIC_DOC_INFO", str4, paramString1);
                    if (paramBoolean)
                        _$1(str4);
                    if (this._$17 != null)
                        this._$17.insertLoadDocinfo(str4);
                }
                System.out.println(str3);
                System.out.println(bool);
            }
        }
        return bool;
    }

    private boolean _$1(String paramString) {
        boolean bool = true;
        if (BasicStringUtil.isNotNullString(paramString, this._$4, this._$12)) {
            String str1 = "select DOC_ID from BASIC_DOC_BUSINESS where BUSINESS_CODE='" + this._$12 + "'";
            String str2 = this._$16.getFirstSQLFieldValue(str1);
            System.out.println("copyDocId:" + str2);
            if (BasicStringUtil.isNotNullString(str2)) {
                String str = "SELECT DOC_ID from basic_doc_index_cnf where DOC_ID='" + paramString + "'";
                if (!this._$16.isExistsData(str)) {
                    String str3 = "select * from basic_doc_index_cnf where DOC_ID='" + str2 + "' order by ITEM_ORDER";
                    Map map;
                    if ((map = this._$16.ExecuteSelectAllSQL(str3)) != null && !map.isEmpty()) {
                        String str4 = "INSERT INTO BASIC_DOC_INDEX_CNF(ID,DOC_ID,ITEM_ORDER,ITEM_SHOW_NAME,ITEM_DB_CODE,ITEM_DB_TYPE,ITEM_DB_LEN,ITEM_EDIT_TYPE,ITEM_EDIT_LEN)VALUES({:ID},{:DOC_ID},{:ITEM_ORDER},'{:ITEM_SHOW_NAME}','{:ITEM_DB_CODE}','{:ITEM_DB_TYPE}',{:ITEM_DB_LEN},'{:ITEM_EDIT_TYPE}',{:ITEM_EDIT_LEN})";
                        for (byte b = 1; b < map.size(); b++) {
                            Map map1;
                            (map1 = (Map)map.get(String.valueOf(b))).put("DOC_ID", paramString);
                            String str5 = this._$16.getSequence("S_BASIC_DOC_INDEX_CNF");
                            map1.put("ID", str5);
                            if (!_$4("BASIC_DOC_INDEX_CNF", str5)) {
                                String str6 = BasicParamString.getParseString(str4, map1);
                                bool = this._$16.ExecuteUpdateOnlyoneSQL(str6);
                            }
                        }
                    }
                }
            }
        }
        return bool;
    }

    private String _$2(String paramString) {
        String str1 = "select id from basic_doc_info where name='" + paramString + "'";
        String str2;
        if (BasicStringUtil.isNullString(str2 = this._$16.getFirstSQLFieldValue(str1)))
            str2 = "0";
        System.out.println("id:" + str2);
        return str2;
    }

    private String _$1(String paramString1, String paramString2) {
        Vector vector;
        if ((vector = BasicStringUtil.getSplitStringVector(paramString2, "/", "\\")) != null && vector.size() > 1) {
            for (byte b = 0; b < vector.size(); b++) {
                String str;
                if (BasicStringUtil.isNotNullString(str = String.valueOf(vector.get(b))))
                    if (BasicStringUtil.isNullString(paramString1) || "0".equals(paramString1)) {
                        paramString1 = _$2(str);
                    } else {
                        paramString1 = _$2(paramString1, str);
                    }
            }
        } else {
            return _$2(paramString1, paramString2);
        }
        return paramString1;
    }

    private String _$2(String paramString1, String paramString2) {
        String str1 = "select id from basic_doc_info where parent_id=" + paramString1 + " and name='" + paramString2 + "'";
        String str2;
        return str2 = this._$16.getFirstSQLFieldValue(str1);
    }

    private boolean _$3(String paramString1, String paramString2) {
        String str = "select id from basic_doc_info where parent_id=" + paramString1 + " and name='" + paramString2 + "'";
        boolean bool;
        return bool = this._$16.isExistsData(str);
    }

    private boolean _$2() {
        boolean bool = true;
        String str = "select ID from loan_main_ajxxname where AJ_TYPE='" + this._$13 + "' and NAME='" + this._$10 + "'";
        System.out.println("existSql:" + str);
        this._$15 = null;
        if (!this._$16.isExistsData(str)) {
            String str1 = "insert into loan_main_ajxxname(ID,IS_AJXX_NAME,AJ_TYPE,AJ_DESC,ITEM_ORDER,DEFAULT_NUMBER,NAME)values({:ID},{:IS_AJXX_NAME},'{:AJ_TYPE}','{:AJ_DESC}',{:ITEM_ORDER},{:DEFAULT_NUMBER},'{:NAME}')";
            String str2 = this._$16.getSequence("S_LOAN_MAIN_AJXXNAME");
            if (!_$4("LOAN_MAIN_AJXXNAME", str2)) {
                String str3 = BasicStringUtil.fillLeftStringNotruncate(str2, 4, "0");
                TreeMap treeMap;
                (treeMap = new TreeMap()).put("ID", str2);
                treeMap.put("NAME", this._$10);
                treeMap.put("IS_AJXX_NAME", "1");
                treeMap.put("AJ_TYPE", this._$13);
                treeMap.put("AJ_DESC", this._$5);
                treeMap.put("ITEM_ORDER", this._$6);
                treeMap.put("DEFAULT_NUMBER", this._$11);
                str1 = BasicParamString.getParseString(str1, treeMap);
                if (bool = this._$16.ExecuteUpdateOnlyoneSQL(str1))
                    this._$15 = str2;
                System.out.println(str1);
                System.out.println(bool);
            }
        }
        return bool;
    }

    private boolean _$3() {
        boolean bool = true;
        String str = "select BUSINESS_CODE from BASIC_DOC_BUSINESS where BUSINESS_CODE='" + this._$4 + "'";
        if (!this._$16.isExistsData(str)) {
            String str1 = "insert into BASIC_DOC_BUSINESS(BUSINESS_CODE,BUSINESS_NAME,DOC_ID,ITEM_ORDER,BUSINESS_ID)values('{:BUSINESS_CODE}','{:BUSINESS_NAME}',{:DOC_ID},{:ITEM_ORDER},{:BUSINESS_ID})";
            String str2 = this._$16.getSequence("S_BASIC_DOC_BUSINESS");
            TreeMap treeMap;
            (treeMap = new TreeMap()).put("BUSINESS_CODE", this._$4);
            treeMap.put("BUSINESS_NAME", this._$3);
            treeMap.put("DOC_ID", this._$14);
            treeMap.put("ITEM_ORDER", "1");
            treeMap.put("BUSINESS_ID", str2);
            str1 = BasicParamString.getParseString(str1, treeMap);
            if ((bool = this._$16.ExecuteUpdateOnlyoneSQL(str1)) && BasicStringUtil.isNotNullString(this._$12)) {
                String str3 = "select BUSINESS_CODE from BASIC_DOC_BUSINESS where BUSINESS_CODE='" + this._$12 + "'";
                if (this._$16.isExistsData(str3)) {
                    docCloneParamUtil docCloneParamUtil;
                    bool = (docCloneParamUtil = new docCloneParamUtil((DBExecuteTranInterface)this._$16)).insertBusinessProcess(str2, this._$12);
                }
            }
            System.out.println(str1);
            System.out.println(bool);
        }
        return bool;
    }

    private boolean _$4() {
        boolean bool = true;
        if (BasicStringUtil.isNotNullString(this._$4, this._$12)) {
            String str = "select DOC_ID,BUSINESS_ID,BUSINESS_CODE from BASIC_DOC_BUSINESS where BUSINESS_CODE='" + this._$4 + "'";
            Map map;
            if ((map = this._$16.getSelectSQLFieldMap(str)) != null && !map.isEmpty()) {
                String str1 = "SELECT PROCESS_ID from basic_doc_business_process where DOC_ID={:DOC_ID} and BUSINESS_ID={:BUSINESS_ID} and PROCESS_CODE='create'";
                String str2;
                if (BasicStringUtil.isNotNullString(str2 = this._$16.getFirstSQLFieldValue(BasicParamString.getParseString(str1, map))) && BasicStringUtil.isNotNullString(this._$15)) {
                    map.put("PROCESS_ID", str2);
                    map.put("AJXXNAME_ID", this._$15);
                    map.put("AJ_DESC", this._$5);
                    map.put("ITEM_ORDER", this._$6);
                    String str3 = BasicParamString.getParseString(str3 = "INSERT INTO BASIC_DOC_PROCESS_AJXXNAME(DOC_ID,BUSINESS_ID,PROCESS_ID,AJXXNAME_ID,AJ_DESC,ITEM_ORDER,READONLY_FLAG)VALUES({:DOC_ID},{:BUSINESS_ID},{:PROCESS_ID},{:AJXXNAME_ID},'{:AJ_DESC}',{:ITEM_ORDER},0)", map);
                    bool = this._$16.ExecuteUpdateOnlyoneSQL(str3);
                }
            }
        }
        return bool;
    }

    private String _$3(String paramString) {
        String str = "select CODE from basic_doc_info where id=" + paramString;
        this._$13 = this._$16.getFirstSQLFieldValue(str);
        this._$14 = paramString;
        return this._$13;
    }

    private boolean _$4(String paramString1, String paramString2) {
        if (BasicStringUtil.isNotNullString(paramString1, paramString2)) {
            String str = "select id from " + paramString1 + " where id=" + paramString2;
            return this._$16.isExistsData(str);
        }
        return false;
    }
}
