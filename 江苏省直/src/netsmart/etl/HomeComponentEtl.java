package netsmart.etl;

import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import net.sf.json.JSONObject;
import netsmart.layim.WebSocket;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeComponentEtl implements EtlCustomRunInterface {
    protected static Map<String, WebSocket> clients = WebSocket.getClients();
    protected static Map<String, Object> chartsData = new HashMap<String, Object>();
    protected static Map<String, List<String>> clientsChartIds = new HashMap<String, List<String>>();

    private Logger logger = Logger.getLogger(HomeComponentEtl.class.getName());

    public static Object getChartsDataById(String id) {
        return chartsData.get(id);
    }

    public static void putClientCompIds(String userid, List<String> chartIds) {
        clientsChartIds.put(userid, chartIds);
    }

    @Override
    public int etlRun(EtlField etlField) {
        int num = 1;
        if (systemConfigMgr.getConfigString("runHomeComponentEtl") == "false") {
            return num;
        }
        System.out.println("---HomeComponentEtl start---");
        List charts = DBExecuteMgr.ExecuteSelectAllSQL2List("select ID, SQL from HOME_CHARTS");
        for (int i = 0; i < charts.size(); i++) {
            Map<String, String> item = (Map<String, String>) charts.get(i);
            chartsData.put(item.get("ID"), DBExecuteMgr.ExecuteSelectAllSQL2List(item.get("SQL")));
        }

        for (String key : clients.keySet()) {
            List<String> clientChartIds = clientsChartIds.get(key);
            System.out.println("key-----------------" + key);
            System.out.println("clientChartIds-----------------" + clientChartIds);
            if (clientChartIds != null) {
                Map<String, Object> msg = new HashMap<String, Object>();
                Map<String, Object> data = new HashMap<String, Object>();
                for (int i = 0; i < clientChartIds.size(); i++) {
                    String id = clientChartIds.get(i);
                    data.put(id, chartsData.get(id));
                }
                msg.put("type", "home");
                msg.put("data", data);
                System.out.println("send-----------------" + JSONObject.fromObject(data).toString());
                clients.get(key).send(JSONObject.fromObject(msg).toString());
            }
        }

        //统计首页日历的数据来源。
        getHomeCalendarData();

        //统计首页日历对应的待办已办办结的数据。
        getDaibanYibanBanjieData();

        System.out.println("---HomeComponentEtl end---");
        return num;
    }

    //新建表： Basic_Home_Calendar
    private boolean getHomeCalendarData() {
        boolean flag = false;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

        dbTran.ExecuteUpdateSQL("delete from BASIC_HOME_CALENDAR ");
//    	String insertSql = "insert into BASIC_HOME_CALENDAR (AJ_SCANBRANCH,AJ_DATE,FLAG,DATA_COUNT)  select aj_scanbranch,aj_date,flag,count(1) data_count  from loan_main_ajxx where aj_scanbranch is not null group by aj_scanbranch,aj_date,flag ";

        String insertSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type = 'daiban_yiban_banji_etl' and condition_type ='qiantai_kufang_calendar' ");
        if (dbTran.ExecuteUpdateSQL(insertSql) > 0) {
            flag = true;
            logger.info("统计首页待办、已办、办结的日历信息成功！");
        }

        return flag;
    }

    //新建表： BASIC_DAIBAN_YIBAN_BANJIE
    private boolean getDaibanYibanBanjieData() {
        boolean flag = false;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

        dbTran.ExecuteUpdateSQL("delete from BASIC_DAIBAN_YIBAN_BANJIE ");

//    	String insertSql = "insert into BASIC_DAIBAN_YIBAN_BANJIE (AJ_SCANBRANCH,FLAG,AJ_DATE,OWNSTR,COUNT_NUM,NAME)  select c.aj_scanbranch,c.flag,c.aj_date,c.ownstr,c.count_num,d.name from  ( select a.aj_scanbranch,a.flag,a.aj_date,b.ownstr,count(1) count_num  from loan_main_ajxx a, ( select code,ownstring,substr(ownstring,1,INSTR(ownstring,'-',1,2)) ownstr from basic_doc_info where ownstring like '2487-%' or ownstring like '2980-2981-%') b  where a.aj_type = b.code  group by a.aj_scanbranch,a.flag,a.aj_date,b.ownstr ) c ,basic_doc_info d where c.ownstr = d.ownstring ";

        String insertSql = dbTran.getFirstSQLFieldValue("select sel_sql from basic_sql_info where source_type = 'daiban_yiban_banji_etl' and condition_type ='qiantai_kufang_data' ");

        if (dbTran.ExecuteUpdateSQL(insertSql) > 0) {
            flag = true;
            logger.info("统计首页待办、已办、办结的数据成功！");
        }

        return flag;
    }
}
