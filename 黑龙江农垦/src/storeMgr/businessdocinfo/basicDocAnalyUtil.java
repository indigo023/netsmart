//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package storeMgr.businessdocinfo;

import basic.BasicClass;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBSqlParse;
import database.cnfConnection.cnfDBExecuteTranMgr;
import org.apache.log4j.Logger;
import xmlTemplate.ReadTemplate;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public class basicDocAnalyUtil extends BasicClass {
    static final Logger logger = Logger.getLogger("storeMgr.businessdocinfo.basicDocAnalyUtil");
    public String ajType;

    public basicDocAnalyUtil() {
    }

    public String getClassName() {
        return "storeMgr.businessdocinfo.basicDocAnalyUtil";
    }

    public Map getBusinessDataMap(String syscode, String ywlxcode, String sqbh, String accnum, String sfzh) {
        Map businessDataMap = null;
        String ywcode = syscode + ywlxcode;
        String funAjType = null;
        String funSelSql = null;
        new TreeMap();
        ReadTemplate rtObj = new ReadTemplate();
        if (rtObj.getFieldName(syscode, ywlxcode)) {
            funAjType = rtObj.ajType;
            funSelSql = rtObj.checkValue;
            Map fieldMatchMap = rtObj.fieldMap;
            if (BasicStringUtil.isNotNullString(funSelSql)) {
                DBSqlParse sqlUtil = new DBSqlParse(funSelSql);
                String fieldDbName = null;
                String fieldDbAsName = null;
                String mapKey = null;
                String mapValue = null;
                StringBuffer sqlBuffer = new StringBuffer("");
                Iterator iterator = fieldMatchMap.entrySet().iterator();
                System.out.println("fieldMatchMap:" + fieldMatchMap.toString());

                while (true) {
                    while (iterator.hasNext()) {
                        Entry tmpEntry = (Entry) iterator.next();
                        mapKey = (String) tmpEntry.getKey();
                        mapValue = (String) tmpEntry.getValue();
                        if ("zqda050001a".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050001b".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda0500023".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050024".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050019".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050002".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050025".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050004".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050005".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050015".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050015c".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050015d".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050020".equals(ywcode) && BasicStringUtil.isNullString(accnum)) {
                            if ("AJ_NAME".equals(mapValue)) {
                                mapKey = "'批量提取-'||UNITACCNAME";
                            }

                            if ("FIELD03".equals(mapValue)) {
                                mapKey = "INSTANCE";
                            }

                            if ("IS_SHARE_ID".equals(mapValue)) {
                                mapKey = "";
                            }

                            sqlBuffer.append(" ").append(mapKey).append(" AS ").append(mapValue).append(",");
                        } else if ((!"zqda050101".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"zqda050102".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"zqda050104".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"zqda050103".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"zqda050109".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"zqda050106".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"zqda050111".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"zqda050199".equals(ywcode) || !BasicStringUtil.isNullString(accnum))) {
                            if ((!"zqda150012".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"zqda050500".equals(ywcode) || !BasicStringUtil.isNullString(accnum))) {
                                if ((!"gjda010002".equals(ywcode) || !BasicStringUtil.isNullString(accnum) || !BasicStringUtil.isNullString(sfzh)) && (!"gjda010015".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"gjda010012".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"gjda010016".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"gjda010027".equals(ywcode) || !BasicStringUtil.isNullString(accnum)) && (!"gjda010028".equals(ywcode) || !BasicStringUtil.isNullString(accnum))) {
                                    sqlBuffer.append(" ").append(mapKey).append(" AS ").append(mapValue).append(",");
                                } else {
                                    if ("AJ_NAME".equals(mapValue)) {
                                        mapKey = "'批量-'||UNITACCNAME";
                                    }

                                    if ("FIELD03".equals(mapValue) || "FIELD10".equals(mapValue)) {
                                        mapKey = "INSTANCE";
                                    }

                                    if ("IS_SHARE_ID".equals(mapValue)) {
                                        mapKey = "";
                                    }

                                    sqlBuffer.append(" ").append(mapKey).append(" AS ").append(mapValue).append(",");
                                }
                            } else {
                                if ("AJ_NAME".equals(mapValue)) {
                                    mapKey = "'批量-'||UNITACCNAME";
                                }

                                if ("FIELD03".equals(mapValue)) {
                                    mapKey = "INSTANCE";
                                }

                                if ("IS_SHARE_ID".equals(mapValue)) {
                                    mapKey = "";
                                }

                                sqlBuffer.append(" ").append(mapKey).append(" AS ").append(mapValue).append(",");
                            }
                        } else {
                            if ("AJ_NAME".equals(mapValue)) {
                                mapKey = "'批量提取-'||UNITACCNAME";
                            }

                            if ("FIELD03".equals(mapValue)) {
                                mapKey = "INSTANCE";
                            }

                            if ("IS_SHARE_ID".equals(mapValue)) {
                                mapKey = "";
                            }

                            sqlBuffer.append(" ").append(mapKey).append(" AS ").append(mapValue).append(",");
                        }
                    }

                    if (sqlBuffer.length() > 1) {
                        sqlUtil.setSelectString(sqlBuffer.substring(0, sqlBuffer.length() - 1));
                        sqlUtil.addWhereString(" INSTANCE='" + sqbh + "'");
                        if (BasicStringUtil.isNotNullString(accnum)) {
                            sqlUtil.addWhereString(" ACCNUM='" + accnum + "'");
                        }

                        if ("zqda050001a".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050001b".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda0500023".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050024".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050019".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050002".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050025".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050004".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050005".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050015".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050101".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050102".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050104".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050103".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050109".equals(ywcode) && BasicStringUtil.isNullString(accnum) ||
                                "zqda050106".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050111".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050199".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda150012".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050500".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010015".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010012".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010016".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010027".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010028".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050001c".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050001d".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "zqda050020".equals(ywcode) && BasicStringUtil.isNullString(accnum)) {
                            sqlUtil.addWhereString(" (ACCNUM='' OR ACCNUM IS NULL)");
                        }

                        if ("gjda010027".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010028".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010015".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010012".equals(ywcode) && BasicStringUtil.isNullString(accnum) || "gjda010016".equals(ywcode) && BasicStringUtil.isNullString(accnum)) {
                            sqlUtil.addWhereString(" (ACCNUM='' OR ACCNUM IS NULL)");
                        }

                        if ("gjda010002".equals(ywcode) && BasicStringUtil.isNullString(accnum)) {
                            if (BasicStringUtil.isNullString(sfzh)) {
                                sqlUtil.addWhereString(" (ACCNUM='' OR ACCNUM IS NULL) AND (CERTINUM='' OR CERTINUM IS NULL)");
                            } else {
                                sqlUtil.addWhereString(" (ACCNUM='' OR ACCNUM IS NULL) AND CERTINUM= '" + sfzh + "'");
                            }
                        }

                        System.out.println("basicDocInfoUtil---getBusinessDataMap:" + sqlUtil.sqlBuildString());
                        this.setAjType(funAjType);
                        cnfDBExecuteTranMgr nongkenTran = new cnfDBExecuteTranMgr("storeMgr.businessdocinfo.basicDocAnalyUtil.getBusinessDataMap", "sourceDataBase");
                        String cnfSql = "SELECT " + sqlUtil.sqlBuildString();
                        System.out.println("cnfSql: " + cnfSql);
                        return nongkenTran.getSelectSQLFieldMap(cnfSql);
                    }

                    System.out.println("获取XML中Map的FIELD键值失败!");
                    break;
                }
            } else {
                System.out.println("初始化XML的CHECK查询语句失败!");
            }
        } else {
            System.out.println("解析XML中业务大类" + syscode + "---业务小类" + ywlxcode + "失败!");
        }

        return null;
    }

    public boolean addNewUser(Map fieldMatchMap, String funSelSql, String str3, String str4, String str5, String str6, String sfzh) {
        boolean bRet = false;
        DBSqlParse sqlUtil = new DBSqlParse(funSelSql);
        String yewuBranchCode = null;
        String userCode = null;
        String userName = null;
        String fieldDbName = null;
        String fieldDbAsName = null;
        String mapKey = null;
        String mapValue = null;
        StringBuffer sqlBuffer = new StringBuffer("");
        Iterator iterator = fieldMatchMap.entrySet().iterator();


        System.out.println("addNewUseraddNewUseraddNewUseraddNewUseraddNewUser");

        while (true) {
            do {
                if (!iterator.hasNext()) {
                    if (sqlBuffer.length() > 1) {
                        sqlUtil.setSelectString(sqlBuffer.substring(0, sqlBuffer.length() - 1));
                        sqlUtil.addWhereString(" INSTANCE='" + str5 + "'");
                        if (BasicStringUtil.isNotNullString(str6)) {
                            sqlUtil.addWhereString(" ACCNUM='" + str6 + "'");
                        }

                        if ("zqda050001a".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050001b".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda0500023".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050024".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050019".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050002".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050025".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050004".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050005".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050015".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050101".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050102".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050104".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050103".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050109".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050106".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050111".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050199".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda150012".equals(str3) && BasicStringUtil.isNullString(str6) || "zqda050500".equals(str3) && BasicStringUtil.isNullString(str6) || "gjda010016".equals(str3) && BasicStringUtil.isNotNullString(str6) || "gjdagjda010002".equals(str3) && BasicStringUtil.isNullString(str6) || "gjda010015".equals(str3) && BasicStringUtil.isNotNullString(str6) || "gjda010027".equals(str3) && BasicStringUtil.isNotNullString(str6) || "gjda010028".equals(str3) && BasicStringUtil.isNotNullString(str6) || "gjda010012".equals(str3) && BasicStringUtil.isNotNullString(str6) || "zqda050001c".equals(str3) && BasicStringUtil.isNotNullString(str6) || "zqda050001d".equals(str3) && BasicStringUtil.isNotNullString(str6) || "zqda050020".equals(str3) && BasicStringUtil.isNotNullString(str6)) {
                            sqlUtil.addWhereString(" (ACCNUM='' OR ACCNUM IS NULL)");
                        }

                        if ("gjda010002".equals(str3) && BasicStringUtil.isNullString(str6) && BasicStringUtil.isNullString(sfzh)) {
                            sqlUtil.addWhereString(" (ACCNUM='' OR ACCNUM IS NULL) AND (CERTINUM='' OR CERTINUM IS NULL)");
                        }

                        System.out.println("basicDocInfoUtil---getBusinessDataMap:" + sqlUtil.sqlBuildString());
                        cnfDBExecuteTranMgr nongkenTran = new cnfDBExecuteTranMgr("storeMgr.businessdocinfo.docSysInterfaceAction", "sourceDataBase");
                        Map yewuDataMap = nongkenTran.getSelectSQLFieldMap("SELECT " + sqlUtil.sqlBuildString());
                        if (yewuDataMap != null && yewuDataMap.size() > 0) {
                            yewuBranchCode = (String) yewuDataMap.get("FIELD04");
                            userName = (String) yewuDataMap.get("FIELD05");
                            userCode = (String) yewuDataMap.get("FIELD06");
                            if (BasicStringUtil.isNotNullString(yewuBranchCode)) {
                                Map basicBranchMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT ID AS BRANCH_ID,CODE AS BRANCH_CODE FROM BASIC_BRANCH_INFO WHERE YW_BRANCH_CODE='" + yewuBranchCode + "'");
                                if (basicBranchMap.size() > 0) {
                                    Map userMap = new HashMap();
                                    userMap.put("YW_BRANCH_CODE", yewuBranchCode);
                                    userMap.put("USERNAME", userName);
                                    userMap.put("NAME", userCode);
                                    if (basicDocInfoUtil.existUser(userCode)) {
                                        userMap.put("NAME", str4);
                                        userMap.put("USERNAME", str4);
                                    }
                                    if (basicDocInfoUtil.addUser(userMap, basicBranchMap)) {
                                        bRet = true;
                                    } else {
                                        System.out.println("在档案系统中新增用户【" + str4 + "】失败!");
                                    }
                                } else {
                                    System.out.println("获取业务系统实例号【" + str5 + "】的档案机构为空!");
                                }
                            } else {
                                System.out.println("获取业务系统实例号【" + str5 + "】的业务机构为空!");
                            }
                        } else {
                            System.out.println("获取业务系统实例号【" + str5 + "】的数据失败!");
                        }
                    } else {
                        System.out.println("初始化XML的CHECK查询语句失败!");
                    }

                    return bRet;
                }

                Entry tmpEntry = (Entry) iterator.next();
                mapKey = (String) tmpEntry.getKey();
                mapValue = (String) tmpEntry.getValue();
            } while (!"FIELD04".equals(mapValue) && !"FIELD05".equals(mapValue) && !"FIELD06".equals(mapValue));

            sqlBuffer.append(" ").append(mapKey).append(" AS ").append(mapValue).append(",");
        }
    }

    public String getAjType() {
        return this.ajType;
    }

    public void setAjType(String ajType) {
        this.ajType = ajType;
    }
}
