package cwetl.sync;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;

import java.util.HashMap;
import java.util.Map;

public class CWJZPZ {
    public boolean syncSheetFloatData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate) {
        boolean flag = false;
        String jzpzSql = "";
        if (BasicStringUtil.isNullString(doDate)) {
            doDate = BasicDateUtil.getBeforeDateString();

            jzpzSql = "select PZID ,TO_CHAR(JZRQ,'yyyymmdd') AS JZRQ from HNYYGJJ.CW_PZ_ML where TO_CHAR(JZRQ,'yyyymmdd') = '" + doDate + "' ORDER BY PZID ";

        } else if ("全部日期".equals(doDate)) {
            jzpzSql = "select PZID ,TO_CHAR(JZRQ,'yyyymmdd') AS JZRQ from HNYYGJJ.CW_PZ_ML ORDER BY JZRQ,PZID";

        } else {

            if (doDate.length() == 6) {
                jzpzSql = "select PZID ,TO_CHAR(JZRQ,'yyyymmdd') AS JZRQ from HNYYGJJ.CW_PZ_ML where TO_CHAR(JZRQ,'yyyymmdd') like '%" + doDate + "%' ORDER BY PZID ";
            } else if (doDate.length() == 8) {
                jzpzSql = "select PZID ,TO_CHAR(JZRQ,'yyyymmdd') AS JZRQ from HNYYGJJ.CW_PZ_ML where TO_CHAR(JZRQ,'yyyymmdd') = '" + doDate + "' ORDER BY PZID ";
            } else {
                System.out.println("日期格式有误,仅支持月份或日期,YYYYMM或YYYYMMDD,当前备注为:" + doDate);
            }


        }
        Map result = cnfDbTran.ExecuteSelectAllSQL(jzpzSql);
        Map map = new HashMap();
        if (result.size() > 1) {
            for (int i = 1; i < result.size(); i++) {
                map = (Map) result.get(String.valueOf(i));
                String jzpzID = (String) map.get("PZID");
                String jzrq = (String) map.get("JZRQ");

                if (getYW(jzpzID, jzrq, cnfDbTran, doDate, dbTran)) {
                    System.out.println("插入数据成功" + i);
                    flag = true;
                } else {
                    System.out.println("插入数据失败");
                    break;
                }
            }
        } else {
            System.out.println("中间表没有查到数据");
        }
        return flag;

    }

    private boolean getYW(String jzpzID, String jzrq, cnfDBExecuteTranMgr cnfDbTran, String doDate, DBExecuteTranMgr dbTran) {
        boolean flag = false;
        String jzpzYWSQL = "SELECT A.ID,A.PZID,TO_CHAR(A.JZRQ,'yyyymmdd') AS JZRQ,A.JZPZH,A.ZHAIYAO,A.KMMC,A.JFFSE,A.DFFSE,B.PZZDMC,B.PZFHMC,B.CWZG,B.PZJZMC " +
                "FROM HNYYGJJ.CW_PZ_FL A ,HNYYGJJ.CW_PZ_ML B WHERE A.PZID = B.PZID AND A.PZID='" + jzpzID + "'";
        Map YWMap = cnfDbTran.ExecuteSelectAllSQL(jzpzYWSQL);
        Map map1 = new HashMap();
        if (YWMap.size() > 1) {
            for (int i = 1; i < YWMap.size(); i++) {
                map1 = (Map) YWMap.get(String.valueOf(i));
                String field01 = (String) map1.get("ID");
                String jzpzh = (String) map1.get("JZPZH");
                String ZHAIYAO = (String) map1.get("ZHAIYAO");
                String KMMC = (String) map1.get("KMMC");
                String JFFSE = (String) map1.get("JFFSE");
                String DFFSE = (String) map1.get("DFFSE");
                String PZZDMC = (String) map1.get("PZZDMC");
                String PZFHMC = (String) map1.get("PZFHMC");
                String CWZG = (String) map1.get("CWZG");
                String PZJZMC = (String) map1.get("PZJZMC");
                String upSql = "select (a.kmbh || '/' || decode(b.kmbh,'41101', b.kmmc,b.kmmc)) AS kmmc from HNYYGJJ.cw_pz_fl a inner join HNYYGJJ.cw_pz_ml ml on a.pzid=ml.pzid left join HNYYGJJ.cw_kmbh b on ml.ztbh=b.ztbh and ml.nd=b.nd and a.kmbh=b.kmbh where a.pzid='" + jzpzID + "' AND a.ID ='" + field01 + "' order by a.flxh";
                KMMC = dbTran.getFirstSQLFieldValue(upSql);
                String seleJZPZSQL = "select * from BS_JZPZ01_FLOAT where pzid='" + jzpzID + "' and jzrq = '" + jzrq + "'";

                if (!dbTran.isExistsData(seleJZPZSQL)) {
                    String insJZPZSQL = "insert into BS_JZPZ01_FLOAT (pzid,jzrq,jzpzh,PZZDMC,PZFHMC,CWZG,PZJZMC) VALUES " +
                            "('" + jzpzID + "','" + jzrq + "','" + jzpzh + "','" + PZZDMC + "','" + PZFHMC + "','" + CWZG + "','" + PZJZMC + "')";
                    if (dbTran.ExecuteUpdateOnlyoneSQL(insJZPZSQL)) {
                        flag = true;
                    } else {
                        System.out.println("插入记账凭证浮动区数据失败！记账凭证ID=" + jzpzID);
                        flag = false;
                    }
                } else {
                    flag = true;
                }

                if (flag) {

                    String jiefang = (String) map1.get("JFFSE");
                    String daifang = (String) map1.get("DFFSE");
                    String seSql = "select * from BS_JZPZ01_FORM WHERE field01 ='" + field01 + "' and pzid='" + jzpzID + "'";
                    if (dbTran.isExistsData(seSql)) {
                        flag = true;
                    } else {
                        String insJZPZGRIDSQL = "insert into BS_JZPZ01_FORM (pzid,zhaiyao,KMMC,JFFSE,DFFSE,field01) VALUES " +
                                "('" + jzpzID + "','" + ZHAIYAO + "','" + KMMC + "','" + JFFSE + "','" + DFFSE + "','"
                                + field01 + "')";
                        if (dbTran.ExecuteUpdateOnlyoneSQL(insJZPZGRIDSQL)) {
//                        if (cnfDbTran.ExecuteUpdateOnlyoneSQL("update bspdev.DZDA_BANK_INFO set ACCVOUCODE='" + accvoucode + "' where " +
//                                "id='" + jzpzID + "' and field02 = '" + jzrq + "'")) {
                            flag = true;
//                        } else {
//                            System.out.println("增加ACCVOUCODE到bank中间表中失败---");
//                            flag = false;
//                        }
                        } else {
                            System.out.println("插入记账凭证表格区数据失败！记账凭证ID=" + jzpzID);
                            flag = false;
                        }
                    }

                }
            }
        } else {
            System.out.println("获取业务数据记账凭证浮动区为空，记账凭证ID=" + jzpzID);
        }

        return flag;

    }


}
