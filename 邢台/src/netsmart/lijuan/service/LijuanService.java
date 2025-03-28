package netsmart.lijuan.service;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class LijuanService {
    private final Logger logger = Logger.getLogger(LijuanService.class.getName());

    public Map createLijuan(String quanZong, String daml, String daYear, String saveTime, String user, String jgdm, String desc, Object[] bookDatas, String lijuanJuanhao, String fieldNameOrder, String anjuanHao, String ajtm, String zrz, String wh, String wjrq) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String ljid = lijuanJuanhao;
        String updateSql = "";
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String day = dateFormat.format(date);
        String year = day.substring(0, 4);
        System.out.println("DAY---" + day + "----YEAR---" + year);
        if (bookDatas != null) {
            updateSql = "INSERT INTO LOAN_LJ_INFO (LJ_ID,QUAN_ZONG,DAML,DA_YEAR,SAVE_TIME,BRANCHCODE,CREATE_MAN,LJ_DESC,HAS_BOOK,FIELD_NAME_ORDER,ANJUAN_CODE,ajtm, zrz, wh, wjrq,CREATE_DATE) VALUES ('" + ljid + "','" + quanZong + "','" + daml + "','" + daYear + "','" + saveTime + "','" + jgdm + "','" + user + "','" + desc + "'," + ((bookDatas.length > 0) ? 1 : 0) + ",'" + fieldNameOrder + "','" + anjuanHao + "','" + ajtm + "','" + zrz + "','" + wh + "','" + wjrq + "','" + day + "') ";
        } else {
            updateSql = "INSERT INTO LOAN_LJ_INFO (LJ_ID,QUAN_ZONG,DAML,DA_YEAR,SAVE_TIME,BRANCHCODE,CREATE_MAN,LJ_DESC,HAS_BOOK,FIELD_NAME_ORDER,ANJUAN_CODE,ajtm, zrz, wh, wjrq,CREATE_DATE) VALUES ('" + ljid + "','" + quanZong + "','" + daml + "','" + daYear + "','" + saveTime + "','" + jgdm + "','" + user + "','" + desc + "'," + '\001' + ",'" + fieldNameOrder + "','" + anjuanHao + "','" + ajtm + "','" + zrz + "','" + wh + "','" + wjrq + "','" + day + "') ";
        }
        if (!dbTran.beginTran())
            return null;
        if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
            Map<Object, Object> resultMap = new HashMap<>();
            resultMap.put("LJID", ljid);
            resultMap.put("QUAN_ZONG", quanZong);
            resultMap.put("DAML", daml);
            resultMap.put("DA_YEAR", daYear);
            resultMap.put("SAVE_TIME", saveTime);
            resultMap.put("BRANCHCODE", jgdm);
            resultMap.put("CREATE_MAN", user);
            resultMap.put("LJ_DESC", desc);
            System.out.println(bookDatas);
            System.out.println("--------------------------------------");
            int i = 0;
            if (bookDatas != null && bookDatas.length > 0) {
                for (int l = bookDatas.length; i < l; i++) {
                    Map bookData = (Map)bookDatas[i];
                    System.out.println("--------------------------------------");
                    System.out.println(bookData);
                    String insertSql = "INSERT INTO LOAN_BOOK_INFO(BOOK_ID, BOOK_CODE, JUAN_ID, BOOK_SCANMAN, BOOK_TYPE,CREATE_TIME,YEAR) VALUES('";
                    insertSql = insertSql + ljid + "-" + (i + 1);
                    insertSql = insertSql + "','";
                    insertSql = insertSql + bookData.get("bookCode");
                    insertSql = insertSql + "','";
                    insertSql = insertSql + ljid;
                    insertSql = insertSql + "','";
                    insertSql = insertSql + user;
                    insertSql = insertSql + "','";
                    insertSql = insertSql + daml;
                    insertSql = insertSql + "','";
                    insertSql = insertSql + day;
                    insertSql = insertSql + "','";
                    insertSql = insertSql + year;
                    insertSql = insertSql + "')";
                    System.out.println(insertSql);
                    if (!dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                        dbTran.rollbackTran();
                        this.logger.error("新建册失败了！insertSql:" + insertSql);
                        return null;
                    }
                }
            } else {
                String insertSql = "INSERT INTO LOAN_BOOK_INFO(BOOK_ID, BOOK_CODE, JUAN_ID, BOOK_SCANMAN, BOOK_TYPE,CREATE_TIME,YEAR) VALUES('" + ljid + "-" + '\001' + "','" + ljid + "-" + '\001' + "','" + ljid + "','" + user + "','" + daml + "','" + day + "','" + year + "' )";
                if (!dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                    dbTran.rollbackTran();
                    this.logger.error("新建独立册失败了！insertSql:" + insertSql);
                    return null;
                }
            }
            dbTran.commitTran();
            return resultMap;
        }
        this.logger.error("创建立卷数据失败了，updateSql:" + updateSql);
        return null;
    }

    public static Map getLijuanData(String ajCodeData, String ljid) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String[] split = ajCodeData.split(",");
        boolean flag = false;
        Map<Object, Object> res = new HashMap<>();
        String message = "操作成功";
        if (dbTran.beginTran()) {
            String juanType = dbTran.getFirstSQLFieldValue("SELECT DAML FROM LOAN_LJ_INFO WHERE LJ_ID='" + ljid + "'");
            int i;
            for (i = 0; i < split.length; i++) {
                String docType = dbTran.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + split[i] + "'");
                if (!dbTran.isExistsData("SELECT * FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE='" + juanType + "' AND DOCTYPE_CODE='" + docType + "'")) {
                    res.put("flag", Boolean.valueOf(false));
                    res.put("message", "该档案" + split[i] + "类型与卷类型不匹配，请重新选择！");
                    return res;
                }
                if (dbTran.isExistsData("select code from basic_doc_info where code ='" + docType + "' and auto_archive_flag = 1 ")) {
                    res.put("flag", Boolean.valueOf(false));
                    res.put("message", "该档案" + split[i] + "所属类型为自动立卷，不允许手动立卷，请重新选择其他案卷操作！或者直接对该笔档案进行装盒！");
                    return res;
                }
            }
            for (i = 0; i < split.length; i++) {
                if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET DANG_HAO='" + ljid + "',DANG_HAO_FLAG=1,LJ_TYPE_FLAG=2  WHERE AJ_CODE='" + split[i] + "'")) {
                    flag = true;
                } else {
                    flag = false;
                    message = "操作失败";
                    System.out.println("立卷sql执行失败了：UPDATE LOAN_MAIN_AJXX SET DANG_HAO='" + ljid + "',DANG_HAO_FLAG=1 WHERE AJ_CODE='" + split[i] + "'");
                    break;
                }
            }
            if (flag) {
                String ajCount = dbTran.getSelectSQLFieldValue("SELECT COUNT(1) AJ_COUNT FROM LOAN_MAIN_AJXX WHERE DANG_HAO='" + ljid + "'", "AJ_COUNT");
                int count = Integer.parseInt(ajCount);
                StringBuffer sb = new StringBuffer();
                sb.append("UPDATE LOAN_LJ_INFO SET AJ_COUNT=");
                sb.append(count);
                sb.append(" WHERE LJ_ID='");
                sb.append(ljid);
                sb.append("'");
                System.out.println(sb.toString());
                if (dbTran.ExecuteUpdateOnlyoneSQL(sb.toString())) {
                    flag = true;
                } else {
                    flag = false;
                    message = "操作失败";
                    System.out.println("更新卷内案卷数失败");
                }
            }
        }
        if (flag) {
            dbTran.commitTran();
        } else {
            dbTran.rollbackTran();
        }
        res.put("flag", Boolean.valueOf(flag));
        res.put("message", message);
        return res;
    }

    public Map lijuanZhuangheData(String ljidData, String boxId) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String[] split = ljidData.split(",");
        boolean flag = false;
        HashMap<Object, Object> res = new HashMap<>();
        res.put("flag", Boolean.valueOf(false));
        if (dbTran.beginTran()) {
            String ljid = "";
            String DOC_FLAG = dbTran.getSelectSQLFieldValue("SELECT FLAG FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'", "FLAG");
            String boxType = dbTran.getSelectSQLFieldValue("SELECT DOC_TYPE FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'", "DOC_TYPE");
            int docFLag = Integer.parseInt(DOC_FLAG);
            int counts = 0;
            if (docFLag == 2 || docFLag == 3 || docFLag == 4)
                return res;
            for (int i = 0; i < split.length; i++) {
                ljid = split[i];
                String juanType = dbTran.getSelectSQLFieldValue("SELECT DAML FROM LOAN_LJ_INFO WHERE LJ_ID='" + ljid + "'", "DAML");
                if (!boxType.equals(juanType)) {
                    flag = false;
                    res.put("message", "卷类型和盒类型不一致");
                    break;
                }
                counts += Integer.parseInt(dbTran.getSelectSQLFieldValue("SELECT AJ_COUNT FROM LOAN_LJ_INFO WHERE LJ_ID='" + ljid + "'", "AJ_COUNT"));
                if (dbTran.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET BOX_WKBL='" + boxId + "',FLAG=30 WHERE DANG_HAO='" + ljid + "'") > 0) {
                    if (dbTran.ExecuteUpdateOnlyoneSQL("update loan_lj_info set  LJ_FLAG ='20' where lj_id ='" + ljid + "'")) {
                        flag = true;
                    } else {
                        flag = false;
                        this.logger.error("立卷sql执行失败了002：update loan_lj_info set  LJ_FLAG ='20' where lj_id ='" + ljid + "'");
                        break;
                    }
                } else {
                    flag = false;
                    this.logger.error("立卷sql执行失败了001：UPDATE LOAN_MAIN_AJXX SET BOX_WKBL='" + boxId + "',FLAG=30 WHERE DANG_HAO='" + ljid + "'");
                    break;
                }
            }
            if (flag && !dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_BOX_WKBL SET DOC_COUNT=DOC_COUNT+" + counts + ",BOX_FLAG=1 WHERE BOX_ID='" + boxId + "'")) {
                flag = false;
                this.logger.error("立卷sql执行失败了001：UPDATE DOC_BOX_WKBL SET DOC_COUNT=DOC_COUNT+" + counts + ",BOX_FLAG=1 WHERE BOX_ID='" + boxId + "'");
            }
        }
        if (flag) {
            res.put("message", "以卷装盒操作成功");
            dbTran.commitTran();
        } else {
            if (!BasicStringUtil.isNotNullString(res.get("message").toString()))
                res.put("message", "以卷装盒操作失败了!");
            dbTran.rollbackTran();
        }
        res.put("flag", Boolean.valueOf(flag));
        return res;
    }
}

