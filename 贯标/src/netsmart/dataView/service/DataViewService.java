package netsmart.dataView.service;

import UserMgr.OracleUserSessionMgrProcedure;
import basic.BasicDateUtil;
import basic.BasicStringUtil;
import calendarconversion.ToDoSelectFunction;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataViewService
{
    private static Logger logger = Logger.getLogger(DataViewService.class.getName());

    public static Map<String, Object> getCalendar(String startDate, String userCode, HttpSession session)
    {
        HashMap result = new HashMap();

        DBExecuteTranInterface dbTranMgr = new DBExecuteTranMgr(DataViewService.class.getName());

        String groupType = "";
        if (OracleUserSessionMgrProcedure.UserHaveInGroupProcedure(session, "用户管理员"))
        {
            logger.info("是用户管理员！");
            groupType = "QT";
        }
        else if (OracleUserSessionMgrProcedure.UserHaveInGroupProcedure(session, "库房操作员"))
        {
            logger.info("库房操作员！");
            groupType = "KF";
        }
        else if (OracleUserSessionMgrProcedure.UserHaveInGroupProcedure(session, "前台操作员"))
        {
            logger.info("前台人员！");
            groupType = "QT";
        }

        logger.info("---首页统计---time:" + System.currentTimeMillis() + ";groupType:" + groupType);

        String endDate = BasicDateUtil.getDateAfterDayDateString(startDate, 41);

        Map whereMap = new HashMap();
        whereMap.put("START_DATE", startDate);
        whereMap.put("END_DATE", endDate);
        whereMap.put("USER_CODE", userCode);

        logger.info("时间记录001-------------------------");

        String sql = "";
        if ("QT".equals(groupType))
        {
//            sql = dbTranMgr.getFirstSQLFieldValue("SELECT SEL_SQL FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_calendar' AND CONDITION_TYPE='qian_tai' ");
            sql = dbTranMgr.getFirstSQLFieldValue("SELECT CLASS_DESC FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_calendar' AND CONDITION_TYPE='qian_tai' ");


//            sql = BasicParamString.getParseString(sql, whereMap);


        }
        else if ("KF".equals(groupType))
        {
//            sql = dbTranMgr.getFirstSQLFieldValue("SELECT SEL_SQL FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_calendar' AND CONDITION_TYPE='ku_fang' ");
            sql = dbTranMgr.getFirstSQLFieldValue("SELECT CLASS_DESC FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_calendar' AND CONDITION_TYPE='ku_fang' ");

//            sql = BasicParamString.getParseString(sql, whereMap);
        }

        logger.info("时间记录002-------------------------");

        //类里面处理，返回一个List

        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List calendar = toDoSelect.getDataList(sql,whereMap, "", "");

//        List calendar = dbTranMgr.ExecuteSelectAllSQL2List(sql);
        logger.info("时间记录003-------------------------");
        List resultList = new ArrayList();
        if (calendar.size() > 0)
        {
            for (int i = 0; i < calendar.size(); i++)
            {
                Map resultMap = new HashMap();
                Map tempMap = (Map)calendar.get(i);
                String total = String.valueOf(tempMap.get("TOTAL"));
                String complate = String.valueOf(tempMap.get("COMPLETE"));
                String chushi = String.valueOf(tempMap.get("CHUSHI"));

                if (BasicStringUtil.isNotNullString(total))
                {
                    if (total.equals(chushi))
                    {
                        tempMap.put("colour", "red");
                    }
                    else if (total.equals(complate))
                    {
                        tempMap.put("colour", "green");
                    }
                    else
                    {
                        tempMap.put("colour", "yellow");
                    }
                }

                resultList.add(tempMap);
            }
            logger.info("时间记录004-------------------------");

            calendar = resultList;
        }

        result.put("calendar", calendar);
        result.put("flag", Boolean.valueOf(true));
        logger.info("时间记录005-------------------------");

        return result;
    }
}