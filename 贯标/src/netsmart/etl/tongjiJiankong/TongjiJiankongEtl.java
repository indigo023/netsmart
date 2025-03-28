package netsmart.etl.tongjiJiankong;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import calendarconversion.ToDoSelectFunction;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TongjiJiankongEtl

        implements EtlCustomRunInterface {

    private final Logger logger = Logger.getLogger(TongjiJiankongEtl.class.getName());

    public static String getTotalBusPerDay = "";

    public static String getTotalBusPerMonth = "";

    public static String getTotalBusPerYear = "";

    public static String rankManInfoData = "";

    public static String getAjFlagCountData = "";

    public static String getTotalDocInfoData = "";

    public static String getAjTotalCount = "";

    public static String getAjRoomInfoData = "";

    public static String getNormalBusData = "";

    public static String getOnlineBusData = "";
    public static Map<String,String> ownStringMap= new HashMap();

    //此方法用于数据大屏各类业务统计查询,根据各大业务类ownString查询
    public static Map getOwnStringMap() {
        return ownStringMap;
    }

    public void setOwnStringMap(Map map) {
        this.ownStringMap = map;
    }

    public int etlRun(EtlField arg0) {
        this.logger.info("进入监控页统计程序---开始！");
        String desc= arg0.etlRunDesc;

        System.out.println("备注信息:" + desc);
        System.out.println("备注信息格式为:{\"GJownString\":\"1780-1781-\",\"TQownString\":\"1780-1781-\",\"DKownString\":\"2487-2553-\",\"CWownString\":\"1780-1781-\",\"WSownString\":\"1780-1781-\"}");
        net.sf.json.JSONObject jb = net.sf.json.JSONObject.fromObject(desc);

        Map map= jb;
        setOwnStringMap(map);

        System.out.println("业务大类map------"+map);
        long start01 = System.currentTimeMillis();


        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

        this.logger.info("1. 档案创建/登记/接收/装盒排名！");
        getRankManInfo(dbTran);

        this.logger.info("2. 各类业务量所占百分比排名！");
        getTotalBusPer(dbTran);

        this.logger.info("3. 档案归档情况！");
        getAjFlagDayMonthYearData(dbTran);

        this.logger.info("4. 存储情况监控");
        getTotalDocInfoData(dbTran);

        this.logger.info("5. 档案数据统计");
        getAjTotalCount(dbTran);

        this.logger.info("6. 库房档案室情况");
        getAjRoomInfoData(dbTran);

        this.logger.info("7. 线下类型业务增量");
        getNormalBusData(dbTran);

        this.logger.info("8. 线上类型业务增量");
        getOnlineBusData(dbTran);

        long start02 = System.currentTimeMillis();
        this.logger.info("大屏监控完成，全部耗时：" + (start02 - start01));
        this.logger.info("进入监控页统计程序---结束！");

        return 1;
    }

    private void getOnlineBusData(DBExecuteTranMgr dbTran) {
        Map retMap = new HashMap();

        getOnlineBusDay(dbTran, retMap);

        getOnlineBusMonth(dbTran, retMap);

        getOnlineBusYear(dbTran, retMap);

        Map dataMap = new HashMap();
        dataMap.put("code", "200");
        dataMap.put("success", "获取数据成功");
        dataMap.put("data", retMap);

        getOnlineBusData = JSONObject.fromObject(dataMap).toString();
    }

    private void getOnlineBusYear(DBExecuteTranMgr dbTran, Map retMap) {
        Map onlineMap = new HashMap();
        Map yearMap = new HashMap();

        //String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='year'");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='year'");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataAllMap.get(String.valueOf(i));

                allTempList.add(tempMap);
            }
        }*/

        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql, null, "", "");
        if (tempList.size() > 0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i + 1));
                allTempList.add(tempMap);
            }
        }
        yearMap.put("mxdata", allTempList);
        yearMap.put("time", "今年");

        Map oldYearMap = new HashMap();
        //String selOldSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='old_year'");
        String selOldSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='old_year'");

        //Map dataOldAllMap = dbTran.ExecuteSelectAllSQL(selOldSql);
        List allOldTempList = new ArrayList();
        /*if (dataOldAllMap.size() > 1)
        {
            for (int i = 1; i < dataOldAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataOldAllMap.get(String.valueOf(i));

                allOldTempList.add(tempMap);
            }
        }*/
        //类里面处理，返回一个List
        tempList = toDoSelect.getDataList(selOldSql, null, "", "");
        if (tempList.size() > 0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i + 1));
                allOldTempList.add(tempMap);
            }
        }
        oldYearMap.put("mxdata", allOldTempList);
        oldYearMap.put("time", "去年");

        List dayDataList = new ArrayList();
        dayDataList.add(yearMap);
        dayDataList.add(oldYearMap);
        onlineMap.put("yeardata", dayDataList);

        retMap.putAll(onlineMap);
    }

    private void getOnlineBusMonth(DBExecuteTranMgr dbTran, Map retMap) {
        Map onlineMap = new HashMap();
        Map monthMap = new HashMap();

        //String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='month'");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='month'");
        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));

                allTempList.add(tempMap);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql, null, "", "");
        if (tempList.size() > 0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i + 1));
                allTempList.add(tempMap);
            }
        }

        monthMap.put("mxdata", allTempList);
        monthMap.put("time", "本月");

        Map oldMonthMap = new HashMap();
        //String selOldSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='old_month'");
        String selOldSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='old_month'");
        //Map dataOldAllMap = dbTran.ExecuteSelectAllSQL(selOldSql);
        List allOldTempList = new ArrayList();
        /*if (dataOldAllMap.size() > 1)
        {
            for (int i = 1; i < dataOldAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataOldAllMap.get(String.valueOf(i));

                allOldTempList.add(tempMap);
            }
        }*/
        //类里面处理，返回一个List
        tempList = toDoSelect.getDataList(selOldSql, null, "", "");
        if (tempList.size() > 0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i + 1));
                allOldTempList.add(tempMap);
            }
        }
        oldMonthMap.put("mxdata", allOldTempList);
        oldMonthMap.put("time", "上月");

        List dayDataList = new ArrayList();
        dayDataList.add(monthMap);
        dayDataList.add(oldMonthMap);
        onlineMap.put("monthdata", dayDataList);

        retMap.putAll(onlineMap);
    }

    private void getOnlineBusDay(DBExecuteTranMgr dbTran, Map retMap) {
        Map onlineMap = new HashMap();
        Map todayMap = new HashMap();

        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='day'");

        //String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='day'");
        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataAllMap.get(String.valueOf(i));

                allTempList.add(tempMap);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql, null, "", "");
        if (tempList.size() > 0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i + 1));
                allTempList.add(tempMap);
            }
        }
        todayMap.put("mxdata", allTempList);
        todayMap.put("time", "今天");

        Map oldTodayMap = new HashMap();

//        String selOldSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='old_day'");
        String selOldSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_online_bus'  and addWhere ='old_day'");

        //Map dataOldAllMap = dbTran.ExecuteSelectAllSQL(selOldSql);
        List allOldTempList = new ArrayList();
        /*if (dataOldAllMap.size() > 1)
        {
            for (int i = 1; i < dataOldAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataOldAllMap.get(String.valueOf(i));

                allOldTempList.add(tempMap);
            }
        }*/
        //类里面处理，返回一个List
        tempList = toDoSelect.getDataList(selOldSql, null, "", "");
        if (tempList.size() > 0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i + 1));
                allOldTempList.add(tempMap);
            }
        }
        oldTodayMap.put("mxdata", allOldTempList);
        oldTodayMap.put("time", "昨天");

        List dayDataList = new ArrayList();
        dayDataList.add(todayMap);
        dayDataList.add(oldTodayMap);
        onlineMap.put("daydata", dayDataList);

        retMap.putAll(onlineMap);
    }

    private void getNormalBusData(DBExecuteTranMgr dbTran) {
        Map retMap = new HashMap();

        getNormalBusDay(dbTran, retMap);

        getNormalBusMonth(dbTran, retMap);

        getNormalBusYear(dbTran, retMap);

        Map dataMap = new HashMap();
        dataMap.put("code", "200");
        dataMap.put("success", "获取数据成功");
        dataMap.put("data", retMap);

        getNormalBusData = JSONObject.fromObject(dataMap).toString();
    }

    private void getNormalBusYear(DBExecuteTranMgr dbTran, Map retMap) {
        Map normalMap = new HashMap();
        Map yearMap = new HashMap();

//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='year'");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='year'");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);


        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataAllMap.get(String.valueOf(i));

                allTempList.add(tempMap);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql, null, "", "");
        if (tempList.size() > 0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i + 1));
                allTempList.add(tempMap);
            }
        }

        yearMap.put("mxdata", allTempList);
        yearMap.put("time", "今年");

        Map oldYearMap = new HashMap();
//        String selOldSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='old_year'");
        String selOldSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='old_year'");

        //Map dataOldAllMap = dbTran.ExecuteSelectAllSQL(selOldSql);
        List allOldTempList = new ArrayList();
        /*if (dataOldAllMap.size() > 1)
        {
            for (int i = 1; i < dataOldAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataOldAllMap.get(String.valueOf(i));

                allOldTempList.add(tempMap);
            }
        }*/

        //类里面处理，返回一个List
        tempList = toDoSelect.getDataList(selOldSql, null, "", "");
        if (tempList.size() > 0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i + 1));
                allOldTempList.add(tempMap);
            }
        }
        oldYearMap.put("mxdata", allOldTempList);
        oldYearMap.put("time", "去年");

        List dayDataList = new ArrayList();
        dayDataList.add(yearMap);
        dayDataList.add(oldYearMap);
        normalMap.put("yeardata", dayDataList);

        retMap.putAll(normalMap);
    }

    private void getNormalBusMonth(DBExecuteTranMgr dbTran, Map retMap) {
        Map normalMap = new HashMap();
        Map monthMap = new HashMap();

//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='month'");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='month'");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataAllMap.get(String.valueOf(i));

                allTempList.add(tempMap);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i+1));
                allTempList.add(tempMap);
            }
        }

        monthMap.put("mxdata", allTempList);
        monthMap.put("time", "本月");

        Map oldMonthMap = new HashMap();
//        String selOldSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='old_month'");
        String selOldSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='old_month'");

        //Map dataOldAllMap = dbTran.ExecuteSelectAllSQL(selOldSql);
        List allOldTempList = new ArrayList();
        /*if (dataOldAllMap.size() > 1)
        {
            for (int i = 1; i < dataOldAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataOldAllMap.get(String.valueOf(i));

                allOldTempList.add(tempMap);
            }
        }*/
        //类里面处理，返回一个List
        tempList = toDoSelect.getDataList(selOldSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i+1));
                allOldTempList.add(tempMap);
            }
        }
        oldMonthMap.put("mxdata", allOldTempList);
        oldMonthMap.put("time", "上月");

        List dayDataList = new ArrayList();
        dayDataList.add(monthMap);
        dayDataList.add(oldMonthMap);
        normalMap.put("monthdata", dayDataList);

        retMap.putAll(normalMap);
    }

    private void getNormalBusDay(DBExecuteTranMgr dbTran, Map retMap) {
        Map normalMap = new HashMap();
        Map todayMap = new HashMap();

//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='day'");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='day'");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataAllMap.get(String.valueOf(i));

                allTempList.add(tempMap);
            }
        }*/

        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i+1));
                allTempList.add(tempMap);
            }
        }
        todayMap.put("mxdata", allTempList);
        todayMap.put("time", "今天");

        Map oldTodayMap = new HashMap();
//        String selOldSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='old_day'");
        String selOldSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_normal_bus'  and addWhere ='old_day'");

        //Map dataOldAllMap = dbTran.ExecuteSelectAllSQL(selOldSql);
        List allOldTempList = new ArrayList();
        /*if (dataOldAllMap.size() > 1)
        {
            for (int i = 1; i < dataOldAllMap.size(); i++)
            {
                Map tempMap = new HashMap();
                tempMap = (Map)dataOldAllMap.get(String.valueOf(i));

                allOldTempList.add(tempMap);
            }
        }*/

        //类里面处理，返回一个List
        tempList = toDoSelect.getDataList(selOldSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i+1));
                allOldTempList.add(tempMap);
            }
        }
        oldTodayMap.put("mxdata", allOldTempList);
        oldTodayMap.put("time", "昨天");

        List dayDataList = new ArrayList();
        dayDataList.add(todayMap);
        dayDataList.add(oldTodayMap);
        normalMap.put("daydata", dayDataList);

        retMap.putAll(normalMap);
    }

    private void getAjRoomInfoData(DBExecuteTranMgr dbTran) {
        Map dataMap = new HashMap();
        dataMap.put("code", "200");
        dataMap.put("success", "获取数据成功");

        List roomList = new ArrayList();
        getRoomDataList(dbTran, roomList);

        dataMap.put("data", roomList);
        getAjRoomInfoData = JSONObject.fromObject(dataMap).toString();
    }

    private void getRoomDataList(DBExecuteTranMgr dbTran, List roomList) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_room_data' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_room_data' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap);
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i+1));
                List list = new ArrayList();
                list.add(tempMap);
                allTempList.add(list);
            }
        }
        roomList.add(allTempList);
    }

    private void getAjTotalCount(DBExecuteTranMgr dbTran) {
        Map dataMap = new HashMap();
        dataMap.put("code", "200");
        dataMap.put("success", "获取数据成功");

        Map totalMap = new HashMap();

        getAjTotalDay(dbTran, totalMap);

        getAjTotalMonth(dbTran, totalMap);

        getAjTotalYear(dbTran, totalMap);

        dataMap.put("data", totalMap);
        getAjTotalCount = JSONObject.fromObject(dataMap).toString();
    }

    private void getAjTotalYear(DBExecuteTranMgr dbTran, Map totalMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_total_flag' and addWhere ='year' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_total_flag' and addWhere ='year' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        totalMap.put("GET_AJ_TOTAL_YEAR_MAP", allTempList);
    }

    private void getAjTotalMonth(DBExecuteTranMgr dbTran, Map totalMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_total_flag' and addWhere ='month' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_total_flag' and addWhere ='month' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        totalMap.put("GET_AJ_TOTAL_MONTH_MAP", allTempList);

    }

    private void getAjTotalDay(DBExecuteTranMgr dbTran, Map totalMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_total_flag' and addWhere ='day' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_total_flag' and addWhere ='day' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        totalMap.put("GET_AJ_TOTAL_DAY_MAP", allTempList);
    }

    private void getTotalDocInfoData(DBExecuteTranMgr dbTran) {
        Map spaceMap = new HashMap();

        String batchPath = "";
        String selSql = "SELECT DEVICE_PATH FROM DOC_SVRDEVICE WHERE DEVICE_FLAG IN (0,2)";
        batchPath = dbTran.getFirstSQLFieldValue(selSql);
        if ((BasicStringUtil.isNullString(batchPath)) || (!BasicFileUtil.isExistFolder(batchPath))) {
            batchPath = docServerConfig.getConfigString("destPath");
        }

        String everyDayGsize = "";

        everyDayGsize = systemConfigMgr.getConfigString("dzda.cunchu_jiankong.g");
        if (BasicStringUtil.isNullString(everyDayGsize)) {
            String startTime = dbTran.getFirstSQLFieldValue("select sysdate-min(create_time)  from loan_main_ajxx  where create_time is not null order by create_time asc ");
            String sql = "";
            if (startTime.compareTo("60") > 0) {
                sql = " select round((sum(file_size))/1024/1024/1024/60,4) from loan_main_file where (sysdate - create_time) <= 60 ";
                everyDayGsize = dbTran.getFirstSQLFieldValue(sql);
            } else {
                if ("1".compareTo(startTime) > 0) {
                    startTime = "1";
                }
                sql = " select round(((sum(file_size))/1024/1024/1024/" + startTime + "),4) from loan_main_file  ";
                everyDayGsize = dbTran.getFirstSQLFieldValue(sql);
            }

        }

        this.logger.info("查出平均每天产生文件：" + everyDayGsize + "G");

        String yearMonthDay = "";
        if (BasicFileUtil.isExistFolder(batchPath)) {
            File file = new File(batchPath);
            long totalSpace = file.getTotalSpace();
            long freeSpace = file.getFreeSpace();
            long usedSpace = totalSpace - freeSpace;

            double dayNum = 0.0D;
            if (BasicStringUtil.isNotNullString(everyDayGsize)) {
                try {
                    double fm = Double.valueOf(everyDayGsize).doubleValue();
                    dayNum = freeSpace / 1024L / 1024L / 1024L / fm;
                } catch (Exception e) {
                    this.logger.error(" 除数异常！ ", e);
                }

            }

            int dayNumStr = (int) dayNum;

            int yujingDay = Integer.valueOf(systemConfigMgr.getConfigString("dzda.cunchu_jiankong.day")).intValue();
            if (dayNumStr <= yujingDay) {
                spaceMap.put("SPACE_YUJING_FLAG", "true");
                dbTran.ExecuteUpdateSQL("delete from basic_cunchun_yujing ");
                dbTran.ExecuteUpdateSQL("insert into basic_cunchun_yujing (day_num) values (" + dayNumStr + ") ");
            } else {
                spaceMap.put("SPACE_YUJING_FLAG", "false");
                dbTran.ExecuteUpdateSQL("delete from basic_cunchun_yujing ");
            }

            yearMonthDay = getMonthNum(dayNumStr);

            Map beifenMap = getBeiFenData(dbTran);

            spaceMap.put("SPACE_TOTAL", totalSpace / 1024L / 1024L / 1024L + "G");
            spaceMap.put("SPACE_FREE", freeSpace / 1024L / 1024L / 1024L + "G");
            spaceMap.put("SPACE_USED", usedSpace / 1024L / 1024L / 1024L + "G");
            spaceMap.put("SPACE_PATH", batchPath);
            spaceMap.put("SPACE_MONTH", yearMonthDay);
            spaceMap.put("SPACE_PER", everyDayGsize + "G");
            spaceMap.put("key", BasicDateUtil.getCurrentDateString());

            spaceMap.put("BEIFEN_DB_TIME", beifenMap.get("BEIFEN_DB_TIME"));
            spaceMap.put("BEIFEN_DB_PATH", beifenMap.get("BEIFEN_DB_PATH"));

            spaceMap.put("BEIFEN_FILE_TIME", beifenMap.get("BEIFEN_FILE_TIME"));
            spaceMap.put("BEIFEN_FILE_PATH", beifenMap.get("BEIFEN_FILE_PATH"));
        } else {
            this.logger.info("1000-batch文件路径不存在！");
        }

        Map dataMap = new HashMap();
        dataMap.put("code", "200");
        dataMap.put("success", "获取数据成功");
        dataMap.put("data", spaceMap);

        getTotalDocInfoData = JSONObject.fromObject(dataMap).toString();

        System.out.println("----------------------------------:" + getTotalDocInfoData);
    }

    private Map getBeiFenData(DBExecuteTranMgr dbTran) {
        String selDbSql = "select beifen_path BEIFEN_DB_PATH,to_char(create_time,'yyyy/mm/dd HH24:MI:ss') BEIFEN_DB_TIME from BASIC_DB_FILE_BAK_INFO where db_file_flag = 0 order by create_time ASC ";
        Map dbDataMap = dbTran.getSelectSQLFieldMap(selDbSql);

        String selFileSql = "select beifen_path BEIFEN_FILE_PATH,to_char(create_time,'yyyy/mm/dd HH24:MI:ss') BEIFEN_FILE_TIME from BASIC_DB_FILE_BAK_INFO where db_file_flag = 1 order by create_time ASC ";
        Map fileDataMap = dbTran.getSelectSQLFieldMap(selFileSql);

        fileDataMap.putAll(dbDataMap);

        return fileDataMap;
    }

    public static void main(String[] args) {



//        String aa = getMonthNum(127);
//        System.out.println(aa);
//
//        String str = "G:\\hardcdl\\batch";
//
//        boolean existFolder = BasicFileUtil.isExistFolder(str);
//        System.out.println("------------:" + existFolder);
    }

    private static String getMonthNum(int dayNum) {
        String str = null;
        int year = dayNum / 365;
        int month = (dayNum - year * 365) / 30;
        int day = dayNum - year * 365 - month * 30;

        if (dayNum >= 365) {
            str = year + "年";
            if (month > 0) {
                str = str + month + "月";
                if (day > 0) {
                    str = str + day + "天";
                }

            }

            if (month == 0) {
                if (day > 0) {
                    str = str + day + "天";
                }
            }

        } else if (dayNum >= 30) {
            str = month + "月";

            if (day > 0) {
                str = str + day + "天";
            }

        } else if (dayNum < 30) {
            str = day + "天";
        }

        return str;
    }

    private void getAjFlagDayMonthYearData(DBExecuteTranMgr dbTran) {
        Map dataMap = new HashMap();
        dataMap.put("code", "200");
        dataMap.put("success", "获取数据成功");

        Map guidangDataMap = new HashMap();
        this.logger.info("档案归档情况---天！");
        getAjFlagDay(dbTran, guidangDataMap);

        this.logger.info("档案归档情况---月");
        getAjFlagMonth(dbTran, guidangDataMap);

        this.logger.info("档案归档情况---年");
        getAjFlagYear(dbTran, guidangDataMap);

        guidangDataMap.put("key", BasicDateUtil.getCurrentDateString());
        List dataList = new ArrayList();
        dataList.add(guidangDataMap);

        dataMap.put("data", dataList);
        dataMap.put("code", "200");
        dataMap.put("name", "获取数据成功！");
        getAjFlagCountData = JSONObject.fromObject(dataMap).toString();
    }

    private void getAjFlagDay(DBExecuteTranMgr dbTran, Map guidangDataMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_flag' and addWhere ='day' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_flag' and addWhere ='day' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        guidangDataMap.put("AJ_FLAG_DAY_MAP", allTempList);
    }

    private void getAjFlagMonth(DBExecuteTranMgr dbTran, Map guidangDataMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_flag' and addWhere ='month' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_flag' and addWhere ='month' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        guidangDataMap.put("AJ_FLAG_MONTH_MAP", allTempList);
    }

    private void getAjFlagYear(DBExecuteTranMgr dbTran, Map guidangDataMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_flag' and addWhere ='year' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='get_aj_flag' and addWhere ='year' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        guidangDataMap.put("AJ_FLAG_YEAR_MAP", allTempList);
    }

    private void getTotalBusPer(DBExecuteTranMgr dbTran) {
        this.logger.info("各类业务量所占百分比--天");
        getTotalBusPerDay = getTotalBusPerDay(dbTran);

        this.logger.info("各类业务量所占百分比--月");
        getTotalBusPerMonth = getTotalBusPerMonth(dbTran);

        this.logger.info("各类业务量所占百分比--年");
        getTotalBusPerYear = getTotalBusPerYear(dbTran);
    }

    private String getTotalBusPerDay(DBExecuteTranMgr dbTran) {
        this.logger.info("各类业务量所占百分比--天");
        Map map = new HashMap();
        map.put("code", "200");
        map.put("success", "获取数据成功");
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='glywlszbfb' and addWhere ='day'");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='glywlszbfb' and addWhere ='day'");

        //List dataList = dbTran.ExecuteSelectAllSQL2List(selSql);

        //类里面处理，返回一个List
        List dataList = new ArrayList();
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i+1));
                dataList.add(tempMap);
            }
        }


        //dataList.remove(0);
        map.put("data", dataList);
        JSONObject job = JSONObject.fromObject(map);
        String retData = job.toString();
        return retData;
    }

    private String getTotalBusPerMonth(DBExecuteTranMgr dbTran) {
        this.logger.info("各类业务量所占百分比--月");
        Map map = new HashMap();
        map.put("code", "200");
        map.put("success", "获取数据成功");
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='glywlszbfb' and addWhere = 'month' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='glywlszbfb' and addWhere = 'month' ");

        //List dataList = dbTran.ExecuteSelectAllSQL2List(selSql);

        // dataList.remove(0);

        //类里面处理，返回一个List
        List dataList = new ArrayList();
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i+1));
                dataList.add(tempMap);
            }
        }
        map.put("data", dataList);
        JSONObject job = JSONObject.fromObject(map);
        String retData = job.toString();

        return retData;
    }

    private String getTotalBusPerYear(DBExecuteTranMgr dbTran) {
        this.logger.info("各类业务量所占百分比--月");
        Map map = new HashMap();
        map.put("code", "200");
        map.put("success", "获取数据成功");
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='glywlszbfb' and addWhere = 'year' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='glywlszbfb' and addWhere = 'year' ");

        //List dataList = dbTran.ExecuteSelectAllSQL2List(selSql);
        //dataList.remove(0);
        //类里面处理，返回一个List
        List dataList = new ArrayList();
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                tempMap.put("rownumber", String.valueOf(i+1));
                dataList.add(tempMap);
            }
        }
        map.put("data", dataList);
        JSONObject job = JSONObject.fromObject(map);
        String retData = job.toString();

        return retData;
    }

    private void getRankManInfo(DBExecuteTranMgr dbTran) {
        Map dataMap = new HashMap();
        dataMap.put("code", "200");
        dataMap.put("success", "获取数据成功");

        Map orderMap = new HashMap();
        this.logger.info("档案创建------排名！");
        getAjxxCreateOrder(dbTran, orderMap);

        this.logger.info("档案登记------排名");
        getJjdTakeOrder(dbTran, orderMap);

        this.logger.info("档案接收------排名");
        getJjdHandOrder(dbTran, orderMap);

        this.logger.info("档案装盒------排名");
        getBoxCreateOrder(dbTran, orderMap);

        orderMap.put("key", BasicDateUtil.getCurrentDateString());
        List dataList = new ArrayList();
        dataList.add(orderMap);

        dataMap.put("data", dataList);
        dataMap.put("code", "200");
        dataMap.put("name", "获取数据成功！");

        rankManInfoData = JSONObject.fromObject(dataMap).toString();
    }

    private void getAjxxCreateOrder(DBExecuteTranMgr dbTran, Map orderMap) {
        this.logger.info("创建档案排序----天--排名");
        getAjxxCreateOrderDay(dbTran, orderMap);

        this.logger.info("创建档案排序----月--排名");
        getAjxxCreateOrderMonth(dbTran, orderMap);

        this.logger.info("创建档案排序----年--排名");
        getAjxxCreateOrderYear(dbTran, orderMap);
    }

    private void getAjxxCreateOrderYear(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_ajxx_create' and addWhere ='year' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_ajxx_create' and addWhere ='year' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_CREATE_YEAR_MAP", allTempList);
    }

    private void getAjxxCreateOrderMonth(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_ajxx_create' and addWhere ='month' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_ajxx_create' and addWhere ='month' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);

        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_CREATE_MONTH_MAP", allTempList);
    }

    private void getAjxxCreateOrderDay(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_ajxx_create' and addWhere ='day' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_ajxx_create' and addWhere ='day' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_CREATE_DAY_MAP", allTempList);
    }

    private void getJjdTakeOrder(DBExecuteTranMgr dbTran, Map orderMap) {
        this.logger.info("接收交接单排序----天--排名");
        getJjdTakeOrderDay(dbTran, orderMap);

        this.logger.info("接收档案排序----月--排名");
        getJjdTakeOrderMonth(dbTran, orderMap);

        this.logger.info("接收档案排序----年--排名");
        getJjdTakeOrderYear(dbTran, orderMap);
    }

    private void getJjdTakeOrderYear(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_take' and addWhere ='year' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_take' and addWhere ='year' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_TAKE_YEAR_MAP", allTempList);
    }

    private void getJjdTakeOrderMonth(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_take' and addWhere ='month' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_take' and addWhere ='month' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_TAKE_MONTH_MAP", allTempList);
    }

    private void getJjdTakeOrderDay(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_take' and addWhere ='day' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_take' and addWhere ='day' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_TAKE_DAY_MAP", allTempList);
    }

    private void getJjdHandOrder(DBExecuteTranMgr dbTran, Map orderMap) {
        this.logger.info("登记交接单排序----天--排名");
        getJjdHandOrderDay(dbTran, orderMap);

        this.logger.info("登记档案排序----月--排名");
        getJjdHandOrderMonth(dbTran, orderMap);

        this.logger.info("登记档案排序----年--排名");
        getJjdHandOrderYear(dbTran, orderMap);
    }

    private void getJjdHandOrderYear(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_hand' and addWhere ='year' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_hand' and addWhere ='year' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_HAND_YEAR_MAP", allTempList);
    }

    private void getJjdHandOrderMonth(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_hand' and addWhere ='month' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_hand' and addWhere ='month' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_HAND_MONTH_MAP", allTempList);
    }

    private void getJjdHandOrderDay(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_hand' and addWhere ='day' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_jjd_hand' and addWhere ='day' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_HAND_DAY_MAP", allTempList);
    }

    private void getBoxCreateOrder(DBExecuteTranMgr dbTran, Map orderMap) {
        this.logger.info("装盒档案排序----天--排名");
        getBoxCreateOrderDay(dbTran, orderMap);

        this.logger.info("装盒档案排序----月--排名");
        getBoxCreateOrderMonth(dbTran, orderMap);

        this.logger.info("装盒档案排序----年--排名");
        getBoxCreateOrderYear(dbTran, orderMap);
    }

    private void getBoxCreateOrderYear(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_box_create' and addWhere ='year' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_box_create' and addWhere ='year' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_BOX_YEAR_MAP", allTempList);
    }

    private void getBoxCreateOrderMonth(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_box_create' and addWhere ='month' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_box_create' and addWhere ='month' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }
        orderMap.put("RANK_MAN_BOX_MONTH_MAP", allTempList);
    }

    private void getBoxCreateOrderDay(DBExecuteTranMgr dbTran, Map orderMap) {
//        String selSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_box_create' and addWhere ='day' ");
        String selSql = dbTran.getFirstSQLFieldValue("select class_desc from basic_sql_info where source_type ='jiankong_tongji' and condition_type='gypm_box_create' and addWhere ='day' ");

        //Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
        List allTempList = new ArrayList();
        /*if (dataAllMap.size() > 1)
        {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++)
            {
                tempMap = (Map)dataAllMap.get(String.valueOf(i));
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }*/
        //类里面处理，返回一个List
        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
        List tempList = toDoSelect.getDataList(selSql,null, "", "");
        if (tempList.size()>0) {
            for (int i = 0; i < tempList.size(); i++) {
                Map tempMap = (Map) tempList.get(i);
                List list = new ArrayList();
                list.add(tempMap.get("NAME"));
                list.add(tempMap.get("VALUE"));
                allTempList.add(list);
            }
        }

        orderMap.put("RANK_MAN_BOX_DAY_MAP", allTempList);
    }
}