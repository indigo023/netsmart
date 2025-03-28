package storeMgr.getInfo;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class swBranchAndPerAjaxAction implements AjaxJsonInterface {
    static final String staticRightStr = "44779-";

    public boolean ajaxExecute(AjaxJsonActionItem paramAjaxJsonActionItem, HttpServletRequest paramHttpServletRequest, RSMemoryMgr paramRSMemoryMgr) {
        boolean bRet = true;
        String selSql = "";
        String userCode = (String) paramHttpServletRequest.getSession().getAttribute("SessionUserCode");
        System.out.println("userCode:" + userCode);
        List<Map<String, String>> swjuList = new ArrayList<Map<String, String>>();
        List<Map<String, String>> swsuoList = new ArrayList<Map<String, String>>();
        List<Map<String, String>> swyuanList = new ArrayList<Map<String, String>>();
        Map userInfo = DBExecuteMgr.getSelectSQLFieldMap("SELECT SWRY_DM ,SWRYXM ,RIGHTTYPE,RIGHTSTR FROM BASIC_RYGL_INFO WHERE SWRY_DM='" + userCode + "'");
        String rightType = (String) userInfo.get("RIGHTTYPE");
        String rightStr = (String) userInfo.get("RIGHTSTR");
        String swryDm = (String) userInfo.get("SWRY_DM");
        String swryXm = (String) userInfo.get("SWRYXM");
        String firstOwnString = DBExecuteMgr.getFirstSQLFieldValue("SELECT OWNSTRING FROM BASIC_BRANCH_INFO WHERE PARENT_ID=0");
        //全市查询权限
        String getSql3 = "SELECT t1.GROUP_ID FROM groups_users t1,resources_groups t2,resources t3 WHERE ";
        getSql3 = getSql3 + " t1.user_id=(select ID FROM USERS WHERE NAME='" + userCode + "') and t1.group_id=t2.group_id and t2.resource_id=t3.id ";
        getSql3 = getSql3 + " AND (t3.code='MEMU.SELECT.OPER1' or t3.code='MENU.TAB4.GROUP4.SELECT3')";

        //区县
        String getSql2 = "SELECT t1.GROUP_ID from groups_users t1,resources_groups t2,resources t3 where ";
        getSql2 = getSql2 + " t1.user_id=(select ID FROM USERS WHERE NAME='" + userCode + "') and t1.group_id=t2.group_id and t2.resource_id=t3.id ";
        getSql2 = getSql2 + " AND t3.code='MENU.TAB4.GROUP4.SELECT2'";

        //科所
        String getSql1 = "SELECT t1.GROUP_ID FROM groups_users t1,resources_groups t2,resources t3 where ";
        getSql1 = getSql1 + " t1.user_id=(select ID FROM USERS WHERE NAME='" + userCode + "') and t1.group_id=t2.group_id and t2.resource_id=t3.id ";
        getSql1 = getSql1 + " AND t3.code='MENU.TAB4.GROUP4.SELECT1'";

        /*if (DBExecuteMgr.isExistsData(getSql1) && "4".equals(rightType)) {
            System.out.println("层级调整为3");
            rightType = "3";
            rightStr = DBExecuteMgr.getFirstSQLFieldValue("SELECT  nvl(SUBSTR('" + rightStr + "',1,INSTR('" + rightStr + "','-',1,3)),'" + rightStr + "') FROM DUAL");
        }
        if (DBExecuteMgr.isExistsData(getSql2) && ("3".equals(rightType) || "4".equals(rightType))) {
            System.out.println("层级调整为2");
            rightType = "2";
            rightStr = DBExecuteMgr.getFirstSQLFieldValue("SELECT  nvl(SUBSTR('" + rightStr + "',1,INSTR('" + rightStr + "','-',1,2)),'" + rightStr + "') FROM DUAL");
        }
        if (DBExecuteMgr.isExistsData(getSql3)) {
            System.out.println("层级调整为1");
            rightType = "1";
            rightStr = "44779-";
            if (BasicStringUtil.isNotNullString(firstOwnString))
                rightStr = firstOwnString;
        }*/

        if (DBExecuteMgr.isExistsData(getSql1) ) {
            System.out.println("该账号权限只能查询本科所");
        }
        if (DBExecuteMgr.isExistsData(getSql2) && "4".equals(rightType)) {
            System.out.println("层级调整为3，能查询本区县");
            rightType = "3";
            rightStr = DBExecuteMgr.getFirstSQLFieldValue("SELECT  nvl(SUBSTR('" + rightStr + "',1,INSTR('" + rightStr + "','-',1,3)),'" + rightStr + "') FROM DUAL");
        }
        if (DBExecuteMgr.isExistsData(getSql3)&& ("3".equals(rightType) || "4".equals(rightType))) {
            System.out.println("层级调整为2，能查询本市");
            rightType = "2";
            rightStr = DBExecuteMgr.getFirstSQLFieldValue("SELECT  nvl(SUBSTR('" + rightStr + "',1,INSTR('" + rightStr + "','-',1,2)),'" + rightStr + "') FROM DUAL");
        }

        if (DBExecuteMgr.isExistsData(getSql1) && DBExecuteMgr.isExistsData(getSql2) && DBExecuteMgr.isExistsData(getSql3)) {
            System.out.println("层级调整为1，能查询全省");
            rightType = "1";
            rightStr = "44779-";
            if (BasicStringUtil.isNotNullString(firstOwnString))
                rightStr = firstOwnString;
        }

        System.out.println("---------111rightType----------" + rightType + "---" + rightStr);
        if ("1".equals(rightType)) {
            swjuList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT CODE AS ID, NAME AS TEXT,'" + rightType + "' AS RIGHT_TYPE,'" + rightStr + "' AS RIGHT_STR,OWNSTRING FROM BASIC_BRANCH_INFO b WHERE LEVELS=2 AND SUBSTR(NAME, LENGTH(NAME)-2,LENGTH(NAME))='税务局' ORDER BY CODE");

            System.out.println("1-swjuList:" + swjuList.size());
        } else if ("2".equals(rightType)) {
            swjuList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT CODE AS ID, NAME AS TEXT ,'" + rightType + "' AS RIGHT_TYPE,'" + rightStr + "' AS RIGHT_STR,OWNSTRING FROM  BASIC_BRANCH_INFO  WHERE OWNSTRING ='" + rightStr + "'  ORDER BY CODE");
            swsuoList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT CODE AS ID , NAME AS TEXT,'" + rightType + "' AS RIGHT_TYPE,'" + rightStr + "' AS RIGHT_STR,OWNSTRING FROM  BASIC_BRANCH_INFO  WHERE CODE IN (SELECT DISTINCT CODE  FROM  BASIC_BRANCH_INFO  WHERE PARENT_CODE ='" + ((Map) swjuList.get(0)).get("ID") + "' ) order by code");

            System.out.println("CODE:" + ((Map) swjuList.get(0)).get("CODE"));
            System.out.println("2-swjuList:" + swjuList.size());
            System.out.println("2-swsuoList:" + swsuoList.size());
        } else if ("3".equals(rightType)) {

            swjuList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT CODE AS ID, NAME AS TEXT ,'" + rightType + "' AS RIGHT_TYPE,'" + rightStr + "' AS RIGHT_STR,OWNSTRING FROM  BASIC_BRANCH_INFO  WHERE OWNSTRING ='" + rightStr + "'  ORDER BY CODE");
            swsuoList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT CODE AS ID , NAME AS TEXT,'" + rightType + "' AS RIGHT_TYPE,'" + rightStr + "' AS RIGHT_STR,OWNSTRING FROM  BASIC_BRANCH_INFO  WHERE CODE IN (SELECT DISTINCT CODE  FROM  BASIC_BRANCH_INFO  WHERE PARENT_CODE ='" + ((Map) swjuList.get(0)).get("ID") + "' ) order by code");
            swyuanList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT SWRY_DM AS ID, SWRYXM AS TEXT FROM  BASIC_RYGL_INFO  where SWJG_DM = '" + ((Map) swsuoList.get(0)).get("ID") + "'");

            System.out.println("3-swjuList:" + swjuList.size());
            System.out.println("3-swsuoList:" + swsuoList.size());
            System.out.println("3-swyuanList:" + swyuanList.size());
        } else if ("4".equals(rightType)) {

            swyuanList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT SWRY_DM AS ID, SWRYXM AS TEXT,SWJG_DM FROM  BASIC_RYGL_INFO  where SWRY_DM = '" + swryDm + "'");
            swsuoList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT CODE AS ID , NAME AS TEXT,'" + rightType + "' AS RIGHT_TYPE,'" + rightStr + "' AS RIGHT_STR,OWNSTRING  FROM  BASIC_BRANCH_INFO WHERE CODE='" + ((Map) swyuanList.get(0)).get("SWJG_DM") + "'");
            swjuList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT CODE AS ID , NAME AS TEXT,'" + rightType + "' AS RIGHT_TYPE,'" + rightStr + "' AS RIGHT_STR,OWNSTRING  FROM  BASIC_BRANCH_INFO WHERE ID = (select PARENT_ID from basic_branch_info WHERE CODE='" + ((Map) swyuanList.get(0)).get("SWJG_DM") + "')");

            System.out.println("4-swjuList:" + swjuList.size());
            System.out.println("4-swsuoList:" + swsuoList.size());
            System.out.println("4-swyuanList:" + swyuanList.size());

        }
        Map<String, Object> optionMap = new HashMap<String, Object>();
        optionMap.put("righttype", rightType);
        optionMap.put("juData", swjuList);
        optionMap.put("suoData", swsuoList);
        optionMap.put("yuanData", swyuanList);
        if (swjuList.size() == 1)
            optionMap.put("juDefaultValue", ((Map) swjuList.get(0)).get("ID"));
        if (swsuoList.size() == 1)
            optionMap.put("suoDefaultValue", ((Map) swsuoList.get(0)).get("ID"));
        if (swyuanList.size() == 1)
            optionMap.put("yuanDefaultValue", ((Map) swyuanList.get(0)).get("ID"));
        System.out.println("------------optionMap-------------" + optionMap);

        paramAjaxJsonActionItem.setAjaxReturnMap(optionMap);
        return bRet;
    }
}
