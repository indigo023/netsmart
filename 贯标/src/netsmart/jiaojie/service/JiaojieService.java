package netsmart.jiaojie.service;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import org.jfree.util.Log;
import storeMgr.boxinfo.roomStackField;
import storeMgr.boxinfo.stackBoxDbTranUtil;

import java.util.HashMap;
import java.util.Map;

public class JiaojieService {

    public static Map<String, Object> allReceive(String startDate, String endDate, String userCode, String userBranchCode)
    {
        DBExecuteTranInterface dbTranMgr = new DBExecuteTranMgr(JiaojieService.class.getName());
        Map<String, Object> reslut = new HashMap<String, Object>();

        boolean beginTran = dbTranMgr.beginTran("allReceive");

        if (!beginTran)
        {
            reslut.put("flag", false);
            return reslut;
        }

        String user_id = dbTranMgr.getFirstSQLFieldValue("SELECT ID FROM USERS WHERE NAME='" + userCode + "'");

        int num1 = dbTranMgr.ExecuteUpdateSQL(" UPDATE LOAN_MAIN_AJXX SET FLAG=20 WHERE HANDTAKE_WKBL IN (SELECT ID FROM NEW_DOC_HANDTAKE_WKBL WHERE OPER_FLAG=10 AND HAND_DATE >= '" + startDate + "' AND HAND_DATE <= '" + endDate + "'"  +" AND (AJ_BRANCH = '" + userBranchCode + "' OR AJ_BRANCH IN(SELECT CODE FROM BASIC_BRANCH_INFO WHERE ID IN(SELECT BRANCH_ID FROM USERS_BRANCHS  WHERE USER_ID = '"+user_id+ "'))))");

        int num2 = dbTranMgr.ExecuteUpdateSQL(" UPDATE NEW_DOC_HANDTAKE_WKBL SET OPER_FLAG=20, RECV_COUNT=HAND_COUNT, RECV_CHILD_ID=HAND_COUNT, TAKE_DATE=SYSDATE, TAKE_MAN='" + userCode + "', TAKE_BRANCHCODE='" + userBranchCode + "' WHERE OPER_FLAG=10 AND HAND_DATE >= '" +
                startDate + "' AND HAND_DATE <= '" + endDate + "'" + " AND (HAND_BRANCHCODE= '"+userBranchCode + "' OR DOC_BRANCHCODE IN(SELECT CODE FROM BASIC_BRANCH_INFO WHERE ID IN(SELECT BRANCH_ID FROM USERS_BRANCHS  WHERE USER_ID = '"+user_id+ "')))");

        //20210805添加档案全周期记录
        String inssql = "insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) "
                + "select aj_code,'"+userCode+"',aj_name,'40',sysdate from loan_main_ajxx where HANDTAKE_WKBL IN (SELECT ID FROM NEW_DOC_HANDTAKE_WKBL WHERE OPER_FLAG=10 AND HAND_DATE >= '" + startDate + "' AND HAND_DATE <= '" + endDate + "')";
        if(!dbTranMgr.ExecuteUpdateOnlyoneSQL(inssql))
        {
            Log.error("操作日志插入案卷交接信息成功！");
        }



        if (num1 > 0 && num2 > 0)
        {
            dbTranMgr.commitTran();

            reslut.put("flag", true);
            return reslut;
        }

        dbTranMgr.rollbackTran();

        reslut.put("flag", false);
        return reslut;
    }

    public static Map<String, Object> ScanCodeReceive(String id, String userCode, String userBranchCode) {
//		DBExecuteTranInterface dbTranMgr = new DBExecuteTranMgr(JiaojieService.class.getName());
//		Map<String, Object> reslut = new HashMap<String, Object>();
//
//		boolean beginTran = dbTranMgr.beginTran("ScanCodeReceive");
//
//		if (!beginTran) {
//			reslut.put("flag", false);
//			return reslut;
//		}
//
//		StringBuffer ScanCodeReceiveSQL = new StringBuffer();
//		ScanCodeReceiveSQL.append("UPDATE DOC_BOX_WKBL ");
//		ScanCodeReceiveSQL.append("SET BOX_FLAG = 4, ");
//		ScanCodeReceiveSQL.append("RECV_CHILD_ID = RECV_CHILD_ID + 1 ");
//		ScanCodeReceiveSQL.append("WHERE BOX_FLAG = 3 ");
//		ScanCodeReceiveSQL.append("AND HANDTAKE_WKBL ");
//		ScanCodeReceiveSQL.append("IN (SELECT ID ");
//		ScanCodeReceiveSQL.append("FROM NEW_DOC_HANDTAKE_WKBL ");
//		ScanCodeReceiveSQL.append("WHERE OPER_FLAG = 10 ");
//		ScanCodeReceiveSQL.append("AND ID = '" + id + "') ");
//		int num1 = dbTranMgr.ExecuteUpdateSQL(ScanCodeReceiveSQL.toString());
//
//		ScanCodeReceiveSQL = new StringBuffer();
//		ScanCodeReceiveSQL.append("UPDATE NEW_DOC_HANDTAKE_WKBL ");
//		ScanCodeReceiveSQL.append("SET OPER_FLAG = 20, ");
//		ScanCodeReceiveSQL.append("RECV_COUNT = RECV_COUNT + 1, ");
//		ScanCodeReceiveSQL.append("RECV_CHILD_ID = RECV_CHILD_ID + 1, ");
//		ScanCodeReceiveSQL.append("TAKE_DATE = SYSDATE, ");
//		ScanCodeReceiveSQL.append("TAKE_MAN = '" + userCode + "', ");
//		ScanCodeReceiveSQL.append("TAKE_BRANCHCODE = '" + userBranchCode + "' ");
//		ScanCodeReceiveSQL.append("WHERE OPER_FLAG = 10 ");
//		ScanCodeReceiveSQL.append("AND ID = '" + id + "' ");
//		int num2 = dbTranMgr.ExecuteUpdateSQL(ScanCodeReceiveSQL.toString());
//
////		ScanCodeReceiveSQL = new StringBuffer();
////		ScanCodeReceiveSQL.append("UPDATE LOAN_MAIN_AJXX ");
////		ScanCodeReceiveSQL.append("SET FLAG = 30 ");
////		ScanCodeReceiveSQL.append("WHERE FLAG = 20 ");
////		ScanCodeReceiveSQL.append("AND BOX_WKBL IN ( ");
////		ScanCodeReceiveSQL.append("SELECT BOX_ID FROM DOC_BOX_WKBL ");
////		ScanCodeReceiveSQL.append("WHERE BOX_FLAG = 4 ");
////		ScanCodeReceiveSQL.append("AND HANDTAKE_WKBL ");
////		ScanCodeReceiveSQL.append("IN (SELECT ID ");
////		ScanCodeReceiveSQL.append("FROM NEW_DOC_HANDTAKE_WKBL ");
////		ScanCodeReceiveSQL.append("WHERE OPER_FLAG = 20 ");
////		ScanCodeReceiveSQL.append("AND ID = '" + id + "'))");
//
//		ScanCodeReceiveSQL = new StringBuffer();
//		ScanCodeReceiveSQL.append("SELECT BOX_ID FROM DOC_BOX_WKBL ");
//		ScanCodeReceiveSQL.append("WHERE BOX_FLAG = 4 ");
//		ScanCodeReceiveSQL.append("AND HANDTAKE_WKBL ");
//		ScanCodeReceiveSQL.append("IN (SELECT ID ");
//		ScanCodeReceiveSQL.append("FROM NEW_DOC_HANDTAKE_WKBL ");
//		ScanCodeReceiveSQL.append("WHERE OPER_FLAG = 20 ");
//		ScanCodeReceiveSQL.append("AND ID = '" + id + "')");
//
//		String selectSQLFieldManyValue = dbTranMgr.getSelectSQLFieldManyValue(ScanCodeReceiveSQL.toString(), "BOX_ID");
//
//		String[] arr = selectSQLFieldManyValue.split("\r\n");
//		boolean autoPut = false;
//		for (int i = 0; i < arr.length; i++) {
//			autoPut = autoPut(arr[i], userCode, userBranchCode, dbTranMgr);
//		}
//		if (num1 > 0 && num2 > 0 && autoPut) {
//
//			dbTranMgr.commitTran();
//			reslut.put("flag", true);
//			return reslut;
//		}
//
//		dbTranMgr.rollbackTran();
//		reslut.put("flag", false);
//
//		return reslut;



        DBExecuteTranInterface dbTranMgr = new DBExecuteTranMgr(JiaojieService.class.getName());
        Map<String, Object> reslut = new HashMap<String, Object>();

        boolean beginTran = dbTranMgr.beginTran("allReceive");

        if (!beginTran)
        {
            reslut.put("flag", false);
            return reslut;
        }

        int num1 = dbTranMgr.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET FLAG=20 WHERE HANDTAKE_WKBL IN (SELECT ID FROM NEW_DOC_HANDTAKE_WKBL WHERE OPER_FLAG=10 AND ID = '" + id + "')");

        String ajCount  = dbTranMgr.getFirstSQLFieldValue("select count(1) from loan_main_ajxx where handtake_wkbl = '"+id+"'");

        int num2 = dbTranMgr.ExecuteUpdateSQL("UPDATE NEW_DOC_HANDTAKE_WKBL SET OPER_FLAG=20, RECV_COUNT="+ajCount+", RECV_CHILD_ID="+ajCount+", TAKE_DATE=SYSDATE, TAKE_MAN='" + userCode + "', TAKE_BRANCHCODE='" + userBranchCode + "' WHERE OPER_FLAG=10 AND ID = '"
                + id + "'");

        if (num1 > 0 && num2 > 0)
        {
            dbTranMgr.commitTran();

            reslut.put("flag", true);
            return reslut;
        }

        dbTranMgr.rollbackTran();

        reslut.put("flag", false);
        return reslut;
    }

    public static boolean autoPut(String str1, String str2, String str3, DBExecuteTranInterface dbTranMgr) {

        System.out.println("boxid:" + str1);

        String str4 = dbTranMgr.getFirstSQLFieldValue("SELECT DOC_TYPE FROM DOC_BOX_WKBL WHERE BOX_ID='" + str1 + "'");
        String str5;
        if (BasicStringUtil.isNullString(str5 = dbTranMgr.getFirstSQLFieldValue(
                "SELECT to_char(BOX_BEGINTIME,'yyyy') YEARSTR FROM DOC_BOX_WKBL WHERE BOX_ID='" + str1 + "'"))) {
            str5 = BasicDateUtil.getCurrentYearString();
        }

        String str6 = dbTranMgr.getFirstSQLFieldValue("SELECT DOC_TYPE FROM DOC_BOX_WKBL WHERE BOX_ID='" + str1 + "'");

        String str7 = databaseIDMgr.getFieldNextValue(dbTranMgr, "DOC_BOX_WKBL", "BOX_YEAR_SERIAL", "always",
                str5 + "-" + str6);

        System.out.println("boxYearSerial:" + str7);

        if (BasicStringUtil.isNotNullString(str7)) {
            str7 = str5 + "-" + str6 + "-" + BasicStringUtil.fillLeftStringNotruncate(str7, 5, "0");
            roomStackField localroomStackField;
            if ((localroomStackField = (new stackBoxDbTranUtil(dbTranMgr))
                    .getBoxStackInfo(str3, str4)) != null) {
                String str8 = localroomStackField.getRoomId();
                String str9 = localroomStackField.getStackId();
                String str10 = localroomStackField.getStackBack();
                String str11 = localroomStackField.getStackRow();
                String str12 = localroomStackField.getStackCol();
                String str13 = String.valueOf(BasicUtil.getNumber(localroomStackField.stackBoxPlace) + 1);

                String str14 = "UPDATE DOC_BOX_WKBL SET BOX_YEAR_SERIAL='" + str7 + "',ROOM_ID=" + str8 + ",STACK_ID="
                        + str9 + " ,STACK_BACK=" + str10 + " ,STACK_ROW=" + str11 + " ,STACK_COL=" + str12
                        + " , BOX_POS=" + str13 + " WHERE BOX_ID='" + str1 + "'";

                System.out.println("-----upboxsql----" + str14);

                if (dbTranMgr.ExecuteUpdateOnlyoneSQL(str14)) {
                    Map<?, ?> localMap1 = dbTranMgr
                            .ExecuteSelectAllSQL("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE BOX_WKBL='" + str1 + "'");

                    String str15 = dbTranMgr.getFirstSQLFieldValue("SELECT NAME FROM BASIC_ROOM_INFO WHERE ID=" + str8);
                    String str16 = dbTranMgr.getFirstSQLFieldValue("SELECT NAME FROM BASIC_ROOM_INFO WHERE ID=" + str9);

                    String str17 = "库房:" + str15 + "->档案架:" + str16 + "->架面:" + ("0".equals(str10) ? "A面" : "B面")
                            + "->行:" + str11 + "->列:" + str12 + "->档案盒序号:" + str13;

                    for (int i = 1; i < localMap1.size(); i++) {
                        String str18 = (String) ((Map<?, ?>) localMap1.get(String.valueOf(i))).get("AJ_CODE");
                        String str19 = str17 + dbTranMgr.getFirstSQLFieldValue(
                                new StringBuffer("SELECT BOX_DOC_POS FROM LOAN_MAIN_AJXX WHERE AJ_CODE='").append(str18)
                                        .append("'").toString());

                        dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FLAG=30,AJ_ROOM='" + str19
                                + "' WHERE AJ_CODE='" + str18 + "'");
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
