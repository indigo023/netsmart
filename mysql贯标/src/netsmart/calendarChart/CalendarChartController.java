package netsmart.calendarChart;

import basic.BasicDateUtil;
import calendarconversion.ToDoSelectFunction;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import httpvardefine.SessionDefine;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 归档页面日历
 * @author panhaopeng
 *
 */
@Controller
@RequestMapping({"/netsmart/calendarChart/calendarChartController"})
public class CalendarChartController
{
    @RequestMapping(value={"/getTotal"}, produces={"application/json;charset=UTF-8"})
    @ResponseBody
    public String getTotal(HttpServletRequest request)
    {
        String sourceType = request.getParameter("sourceType");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        String checkYear = request.getParameter("year");
        String conditionType = request.getParameter("conditionType");
        String addWhereType = request.getParameter("addWhereType");

        HttpSession session = request.getSession();
        String userCode = (String)session.getAttribute(SessionDefine.UserCode);
        String userId = DBExecuteMgr.getFirstSQLFieldValue("SELECT ID FROM USERS WHERE NAME ='"+userCode+"'");

        Map addWhereMap = new HashMap();
        addWhereMap.put("START_DATE", startDate);
        addWhereMap.put("END_DATE", endDate);
        addWhereMap.put("CHECK_YEAR", checkYear);
        addWhereMap.put("USER_ID",userId);
        addWhereMap.put("SCANMAN", userCode);

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(CalendarChartController.class.getName());
//      String selChartDataSql = dbTran.getFirstSQLFieldValue("SELECT SEL_SQL FROM BASIC_SQL_INFO WHERE SOURCE_TYPE ='" + sourceType + "' AND CONDITION_TYPE = '" + conditionType + "' AND ADDWHERE ='" + addWhereType + "'");
        String selChartDataSql = dbTran.getFirstSQLFieldValue("SELECT CLASS_DESC FROM BASIC_SQL_INFO WHERE SOURCE_TYPE ='" + sourceType + "' AND CONDITION_TYPE = '" + conditionType + "' AND ADDWHERE ='" + addWhereType + "'");
        //类里面处理，返回Map
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        
        Map chartMap = toDoSelect.getDataMap(selChartDataSql,addWhereMap,"", "");
        
//        System.out.println("----------------------------------------");
//        System.out.println("~~~~~~~~~1饼图sql:"+selChartDataSql);
//        selChartDataSql = BasicParamString.getParseString(selChartDataSql, addWhereMap);
//        System.out.println("~~~~~~~~~2饼图sql:"+selChartDataSql);
//        System.out.println("----------------------------------------");
//        Map chartMap = dbTran.getSelectSQLFieldMap(selChartDataSql);
        Map<String, Object> result = new HashMap();
        result.put("flag", Boolean.valueOf(true));
        result.put("data", chartMap);

        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value={"/getCalendar"}, produces={"application/json;charset=UTF-8"})
    @ResponseBody
    public String getCalendar(HttpServletRequest request)
    {
        String sourceType = request.getParameter("sourceType");
        String startDate = request.getParameter("startDate");
        String conditionType = request.getParameter("conditionType");
        String addWhereType = request.getParameter("addWhereType");
        String scanMan = (String)request.getSession().getAttribute("SessionUserCode");
        String endDate = BasicDateUtil.getDateAfterDayDateString(startDate, 41);

        Map addWhereMap = new HashMap();
        addWhereMap.put("START_DATE", startDate);
        addWhereMap.put("SCANMAN", scanMan);
        addWhereMap.put("END_DATE", endDate);
        

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(CalendarChartController.class.getName());
        Map<String, Object> result = new HashMap();

//      String selDataSql = dbTran.getFirstSQLFieldValue("SELECT SEL_SQL FROM BASIC_SQL_INFO WHERE SOURCE_TYPE ='" + sourceType + "' AND CONDITION_TYPE = '" + conditionType + "' AND ADDWHERE = '" + addWhereType + "'");
        String selDataSql = dbTran.getFirstSQLFieldValue("SELECT CLASS_DESC FROM BASIC_SQL_INFO WHERE SOURCE_TYPE ='" + sourceType + "' AND CONDITION_TYPE = '" + conditionType + "' AND ADDWHERE = '" + addWhereType + "'");
   
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        
        List calendar = toDoSelect.getDataList(selDataSql,addWhereMap, "", "");
//        
//        System.out.println("----------------------------------------");
//        System.out.println("~~~~~~~~~1日历sql:"+selDataSql);
//        selDataSql = BasicParamString.getParseString(selDataSql, addWhereMap);
//        System.out.println("~~~~~~~~~2日历sql:"+selDataSql);
//        System.out.println("----------------------------------------");
//        List calendar = dbTran.ExecuteSelectAllSQL2List(selDataSql);
        result.put("calendar", calendar);
        result.put("flag", Boolean.valueOf(true));

        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value={"/updData"}, produces={"application/json;charset=UTF-8"})
    @ResponseBody
    public boolean updData(HttpServletRequest request)
    {
        boolean flag = true;

        String id = request.getParameter("ID");
        String addWhere = request.getParameter("ADDWHERE");
        String conditionType = request.getParameter("CONDITION_TYPE");
        String name = request.getParameter("NAME");
        String selSql = request.getParameter("SEL_SQL").replaceAll("'", "''");
        String sourceType = request.getParameter("SOURCE_TYPE");
        String sqlDesc = request.getParameter("SQL_DESC");

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(CalendarChartController.class.getName());
        if (dbTran.beginTran(CalendarChartController.class.getName()))
        {
            StringBuffer sb = new StringBuffer();
            sb.append("UPDATE BASIC_SQL_INFO SET ADDWHERE='");
            sb.append(addWhere);
            sb.append("',CONDITION_TYPE='");
            sb.append(conditionType);
            sb.append("',NAME='");
            sb.append(name);
            sb.append("',SEL_SQL='");
            sb.append(selSql);
            sb.append("',SOURCE_TYPE='");
            sb.append(sourceType);
            sb.append("',SQL_DESC='");
            sb.append(sqlDesc);
            sb.append("' WHERE ID=");
            sb.append(id);
            System.out.println(sb.toString());
            if (!dbTran.ExecuteUpdateOnlyoneSQL(sb.toString())) {
                flag = false;
            }
        }
        else
        {
            flag = false;
        }
        if (flag) {
            dbTran.commitTran();
        } else {
            dbTran.rollbackTran();
        }
        return flag;
    }
    
//    private boolean syncSheetGridData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate,
//			String fileType) {
//		String localClassName = "hdgjj.cwetl.sync." + fileType + "Sync";
//		boolean bool = false;
//		int i = 0;
//		try {
//			if (BasicStringUtil.isNotNullString(fileType)) {
//				Class localClass;
//				Object localObject = (localClass = Class.forName(localClassName)).newInstance();
//				i = 1;
//				Object[] arrayOfObject = { dbTran, cnfDbTran, doDate };
//				Method localMethod = BasicClassUtil.getClassMethd(localClass, "syncSheetGridData");
//				i = 2;
//				bool = ((Boolean) localMethod.invoke(localObject, arrayOfObject)).booleanValue();
//			} else {
//				System.out.println("syncSheetGridData customClass 不能为空！" + fileType);
//			}
//		} catch (Exception localException) {
//			if (i == 0) {
//				System.out.println("调用自定义syncSheetGridData方法【" + fileType + "】错误,执行类并不存在！");
//				localException.printStackTrace();
//			} else if (i == 1) {
//				System.out.println("调用自定义syncSheetGridData方法【" + fileType + "】错误,自定义类方法错误！");
//				localException.printStackTrace();
//			} else if (i == 2) {
//				System.out.println("调用自定义syncSheetGridData方法【" + fileType + "】错误,自定义方法执行失败！");
//				localException.printStackTrace();
//			} else {
//				System.out.println("调用自定义syncSheetGridData方法【" + fileType + "】错误,自定义其他错误！");
//				localException.printStackTrace();
//			}
//		}
//
//		return bool;
//	}
}
