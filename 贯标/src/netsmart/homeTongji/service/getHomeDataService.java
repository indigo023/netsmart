package netsmart.homeTongji.service;

import UserMgr.OracleUserSessionMgrProcedure;
import basic.BasicStringUtil;
import calendarconversion.ToDoSelectFunction;
import database.DBExecuteTranMgr;
import net.sf.json.JSONArray;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class getHomeDataService {
    private final Logger logger = Logger.getLogger(getHomeDataService.class.getName());

    public String getHomeData(String userCode, String beginDate, String endDate, HttpSession session) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

        String groupType = "";
        if (OracleUserSessionMgrProcedure.UserHaveInGroupProcedure(session, "用户管理员")) {
            this.logger.info(userCode + "是用户管理员！");
            groupType = "QT";
        } else if (OracleUserSessionMgrProcedure.UserHaveInGroupProcedure(session, "库房操作员")) {
            this.logger.info(userCode + "是库房操作员！");
            groupType = "KF";
        } else if (OracleUserSessionMgrProcedure.UserHaveInGroupProcedure(session, "前台操作员")) {
            this.logger.info(userCode + "是前台人员！");
            groupType = "QT";
        }

        this.logger.info("---首页统计---time:" + System.currentTimeMillis() + ";groupType:" + groupType);
        if ((BasicStringUtil.isNullString(beginDate)) && (BasicStringUtil.isNullString(endDate))) {
            this.logger.error("---传递的日期为空！");
            return null;
        }

        if (BasicStringUtil.isNullString(beginDate)) {
            beginDate = endDate;
        }

        if (BasicStringUtil.isNullString(endDate)) {
            endDate = beginDate;
        }

        List list = new ArrayList();

        Map reqMap = new HashMap();
        reqMap.put("USER_CODE", userCode);
        reqMap.put("BEGIN_DATE", beginDate);
        reqMap.put("END_DATE", endDate);

        if ("KF".equals(groupType)) {
            Map otherMap = new HashMap();

            List dataDaiBanList = new ArrayList();
            Map retDaibanMap = new HashMap();

//            String getSql = "SELECT SEL_SQL FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_daiban' AND CONDITION_TYPE='ku_fang'  ";
//            getSql = BasicParamString.getParseString(getSql, reqMap);

            String getSql = "SELECT CLASS_DESC FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_daiban' AND CONDITION_TYPE='ku_fang'  ";
            getSql = dbTran.getFirstSQLFieldValue(getSql);

            //类里面处理，返回一个List
            ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
            List tempList = toDoSelect.getDataList(getSql, reqMap, "", "");

//            dataDaiBanList = getDataList(getSql, dbTran, dataDaiBanList, otherMap);
            dataDaiBanList = getDataList(tempList, dbTran, dataDaiBanList, otherMap);

            int daibanCount = Integer.valueOf(String.valueOf(otherMap.get("other_count"))).intValue();


            retDaibanMap.put("data_list", dataDaiBanList);
            retDaibanMap.put("name", "待办");
            retDaibanMap.put("count", Integer.valueOf(daibanCount));
            if (daibanCount > 0) {
                retDaibanMap.put("url", "/netsmart/jiaojie/notReceive.html");
                retDaibanMap.put("title", "未接收交接单");
            } else {
                retDaibanMap.put("url", "");
            }

            List dataYiBanList = new ArrayList();
            Map retYibanMap = new HashMap();

//            String getYibanSql = " SELECT SEL_SQL FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_yiban' AND CONDITION_TYPE='ku_fang'  ";
            String getYibanSql = " SELECT CLASS_DESC FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_yiban' AND CONDITION_TYPE='ku_fang'  ";

            getYibanSql = dbTran.getFirstSQLFieldValue(getYibanSql);
//            getYibanSql = BasicParamString.getParseString(getYibanSql, reqMap);


            //类里面处理，返回一个List
            toDoSelect = new ToDoSelectFunction();
            tempList = toDoSelect.getDataList(getYibanSql, reqMap, "", "");
            dataYiBanList = getDataList(tempList, dbTran, dataYiBanList, otherMap);
            int yibanCount = Integer.valueOf(String.valueOf(otherMap.get("other_count"))).intValue();

            retYibanMap.put("data_list", dataYiBanList);
            retYibanMap.put("name", "已办");
            retYibanMap.put("count", Integer.valueOf(yibanCount));
            if (yibanCount > 0) {
                retYibanMap.put("url", "/netsmart/zhuanghe/zhuanghe.html");
                retYibanMap.put("title", "未装档案盒");
            } else {
                retYibanMap.put("url", "");
            }

            List dataBanJieList = new ArrayList();
            Map retBanJieMap = new HashMap();

//            String getBanjieSql = "SELECT SEL_SQL FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_banjie' AND CONDITION_TYPE='ku_fang'  ";
            String getBanjieSql = "SELECT CLASS_DESC FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_banjie' AND CONDITION_TYPE='ku_fang'  ";


            getBanjieSql = dbTran.getFirstSQLFieldValue(getBanjieSql);
//            getBanjieSql = BasicParamString.getParseString(getBanjieSql, reqMap);


            //类里面处理，返回一个List
            toDoSelect = new ToDoSelectFunction();
            tempList = toDoSelect.getDataList(getBanjieSql, reqMap, "", "");
            dataBanJieList = getDataList(tempList, dbTran, dataBanJieList, otherMap);
            retBanJieMap.put("data_list", dataBanJieList);
            retBanJieMap.put("name", "办结");
            retBanJieMap.put("count", Integer.valueOf(String.valueOf(otherMap.get("other_count"))));
            retBanJieMap.put("url", "");

            list.add(retDaibanMap);
            list.add(retYibanMap);
            list.add(retBanJieMap);
        } else if ("QT".equals(groupType)) {
            Map otherMap = new HashMap();

            List dataDaiBanList = new ArrayList();
            Map retDaibanMap = new HashMap();

//            String getSql = "SELECT SEL_SQL FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_daiban' AND CONDITION_TYPE='qian_tai'  ";
            String getSql = "SELECT CLASS_DESC FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_daiban' AND CONDITION_TYPE='qian_tai'  ";

            getSql = dbTran.getFirstSQLFieldValue(getSql);
//            getSql = BasicParamString.getParseString(getSql, reqMap);


            //类里面处理，返回一个List
            ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
            List tempList = toDoSelect.getDataList(getSql, reqMap, "", "");
            dataDaiBanList = getDataList(tempList, dbTran, dataDaiBanList, otherMap);
            int daibanCount = Integer.valueOf(String.valueOf(otherMap.get("other_count"))).intValue();

            retDaibanMap.put("data_list", dataDaiBanList);
            retDaibanMap.put("name", "待办");
            retDaibanMap.put("count", Integer.valueOf(daibanCount));
            if (daibanCount > 0) {
                retDaibanMap.put("url", "/netsmart/yjdj/yjdj.html");
                retDaibanMap.put("title", "档案交接登记");
            } else {
                retDaibanMap.put("url", "");
            }

            List dataYiBanList = new ArrayList();
            Map retYibanMap = new HashMap();

//            String getYibanSql = "SELECT SEL_SQL FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_yiban' AND CONDITION_TYPE='qian_tai'  ";
            String getYibanSql = "SELECT CLASS_DESC FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_yiban' AND CONDITION_TYPE='qian_tai'  ";

            getYibanSql = dbTran.getFirstSQLFieldValue(getYibanSql);
//            getYibanSql = BasicParamString.getParseString(getYibanSql, reqMap);


            //类里面处理，返回一个List
            toDoSelect = new ToDoSelectFunction();
            tempList = toDoSelect.getDataList(getYibanSql, reqMap, "", "");

            dataYiBanList = getDataList(tempList, dbTran, dataYiBanList, otherMap);

            retYibanMap.put("data_list", dataYiBanList);
            retYibanMap.put("name", "已办");
            retYibanMap.put("count", Integer.valueOf(String.valueOf(otherMap.get("other_count"))));
            retYibanMap.put("url", "");

            List dataBanJieList = new ArrayList();
            Map retBanJieMap = new HashMap();
            reqMap.put("FLAG", "10");

//            String getBanjieSql = "SELECT SEL_SQL FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_banjie' AND CONDITION_TYPE='qian_tai'  ";
            String getBanjieSql = "SELECT CLASS_DESC FROM basic_sql_info WHERE SOURCE_TYPE ='daiban_yiban_banji_banjie' AND CONDITION_TYPE='qian_tai'  ";


            getBanjieSql = dbTran.getFirstSQLFieldValue(getBanjieSql);
//            getBanjieSql = BasicParamString.getParseString(getBanjieSql, reqMap);


            //类里面处理，返回一个List
            toDoSelect = new ToDoSelectFunction();
            tempList = toDoSelect.getDataList(getBanjieSql, reqMap, "", "");

            dataBanJieList = getDataList(tempList, dbTran, dataBanJieList, otherMap);

            retBanJieMap.put("data_list", dataBanJieList);
            retBanJieMap.put("name", "办结");
            retBanJieMap.put("count", Integer.valueOf(String.valueOf(otherMap.get("other_count"))));
            retBanJieMap.put("url", "");

            list.add(retDaibanMap);
            list.add(retYibanMap);
            list.add(retBanJieMap);
        }

        return JSONArray.fromObject(list).toString();
    }

    /*private List getDataList(String getSql, DBExecuteTranMgr dbTran, List dataList, Map otherMap)
    {
        Map mapMap = dbTran.ExecuteSelectSQL2Map(getSql, 0, 7);
        this.logger.info("-------------------------------------------查询结果为：" + mapMap);

        mapMap.put("汇缴业务", mapMap.get("汇缴业务") != null ? mapMap.get("汇缴业务") : Integer.valueOf(0));
        mapMap.put("提取业务", mapMap.get("提取业务") != null ? mapMap.get("提取业务") : Integer.valueOf(0));
        mapMap.put("贷款业务", mapMap.get("贷款业务") != null ? mapMap.get("贷款业务") : Integer.valueOf(0));
        mapMap.put("财务业务", mapMap.get("财务业务") != null ? mapMap.get("财务业务") : Integer.valueOf(0));
        mapMap.put("文书类", mapMap.get("文书类") != null ? mapMap.get("文书类") : Integer.valueOf(0));

        Map huijiaoMap = new HashMap();
        huijiaoMap.put("data_name", "汇缴业务");
        huijiaoMap.put("data_count", mapMap.get("汇缴业务"));
        dataList.add(huijiaoMap);
        Map tiquMap = new HashMap();
        tiquMap.put("data_name", "提取业务");
        tiquMap.put("data_count", mapMap.get("提取业务"));
        dataList.add(tiquMap);
        Map daikuanMap = new HashMap();
        daikuanMap.put("data_name", "贷款业务");
        daikuanMap.put("data_count", mapMap.get("贷款业务"));
        dataList.add(daikuanMap);
        Map caiwuMap = new HashMap();
        caiwuMap.put("data_name", "财务业务");
        caiwuMap.put("data_count", mapMap.get("财务业务"));
        dataList.add(caiwuMap);
        Map wenshuMap = new HashMap();
        wenshuMap.put("data_name", "文书类");
        wenshuMap.put("data_count", mapMap.get("文书类"));
        dataList.add(wenshuMap);

        int dataCount = Integer.valueOf(String.valueOf(mapMap.get("汇缴业务"))).intValue() + Integer.valueOf(String.valueOf(mapMap.get("提取业务"))).intValue() +
                Integer.valueOf(String.valueOf(mapMap.get("贷款业务"))).intValue() + Integer.valueOf(String.valueOf(mapMap.get("财务业务"))).intValue() + Integer.valueOf(String.valueOf(mapMap.get("文书类"))).intValue();

        otherMap.put("other_count", Integer.valueOf(dataCount));
        return dataList;
    }*/
    private List getDataList(List tempList, DBExecuteTranMgr dbTran, List dataList, Map otherMap) {
        this.logger.info("-------------------------------------------查询结果为：" + tempList);

        String data_name = "";
        String data_count = "";
        Map mapMap = new HashMap();
        Map temp =new HashMap();
        for (int i = 0; i < tempList.size(); i++) {
            temp = (Map) tempList.get(i);
            data_name = (String) temp.get("data_name");
            data_count = String.valueOf(temp.get("data_count"));
            mapMap.put(data_name, data_count);
        }

        mapMap.put("汇缴业务", mapMap.get("汇缴业务") != null ? mapMap.get("汇缴业务") : Integer.valueOf(0));
        mapMap.put("提取业务", mapMap.get("提取业务") != null ? mapMap.get("提取业务") : Integer.valueOf(0));
        mapMap.put("贷款业务", mapMap.get("贷款业务") != null ? mapMap.get("贷款业务") : Integer.valueOf(0));
        mapMap.put("财务业务", mapMap.get("财务业务") != null ? mapMap.get("财务业务") : Integer.valueOf(0));
        mapMap.put("文书类", mapMap.get("文书类") != null ? mapMap.get("文书类") : Integer.valueOf(0));


        Map huijiaoMap = new HashMap();
        huijiaoMap.put("data_name", "汇缴业务");
        huijiaoMap.put("data_count", mapMap.get("汇缴业务"));
        dataList.add(huijiaoMap);
        Map tiquMap = new HashMap();
        tiquMap.put("data_name", "提取业务");
        tiquMap.put("data_count", mapMap.get("提取业务"));
        dataList.add(tiquMap);
        Map daikuanMap = new HashMap();
        daikuanMap.put("data_name", "贷款业务");
        daikuanMap.put("data_count", mapMap.get("贷款业务"));
        dataList.add(daikuanMap);
        Map caiwuMap = new HashMap();
        caiwuMap.put("data_name", "财务业务");
        caiwuMap.put("data_count", mapMap.get("财务业务"));
        dataList.add(caiwuMap);
        Map wenshuMap = new HashMap();
        wenshuMap.put("data_name", "文书类");
        wenshuMap.put("data_count", mapMap.get("文书类"));
        dataList.add(wenshuMap);

        int dataCount = Integer.valueOf(String.valueOf(mapMap.get("汇缴业务"))).intValue() + Integer.valueOf(String.valueOf(mapMap.get("提取业务"))).intValue() +
                Integer.valueOf(String.valueOf(mapMap.get("贷款业务"))).intValue() + Integer.valueOf(String.valueOf(mapMap.get("财务业务"))).intValue() + Integer.valueOf(String.valueOf(mapMap.get("文书类"))).intValue();

        otherMap.put("other_count", Integer.valueOf(dataCount));
        return dataList;
    }
}