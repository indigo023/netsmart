package calendarconversion;

import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class jiankong_tongji_get_aj_flag_day implements ToDoSelectInterface {
    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        return null;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();


        Map chartMap = new LinkedHashMap();
        String DDJ_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1)\n" +
                "  from loan_main_ajxx\n" +
                " where flag = 0\n" +
                "   and date_format(create_time, '%Y%m%d') = date_format(now(), '%Y%m%d')");
        String DJS_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1)\n" +
                "  from loan_main_ajxx\n" +
                " where flag = 10\n" +
                "   and date_format(create_time, '%Y%m%d') = date_format(now(), '%Y%m%d')");
        String DZH_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1)\n" +
                "  from loan_main_ajxx\n" +
                " where flag = 20\n" +
                "   and date_format(create_time, '%Y%m%d') = date_format(now(), '%Y%m%d')");
        String JY_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1)\n" +
                "  from loan_main_ajxx\n" +
                " where flag = 40\n" +
                "   and date_format(create_time, '%Y%m%d') = date_format(now(), '%Y%m%d')");

        chartMap.put("待登记档案", DDJ_COUNT);
        chartMap.put("待接收档案", DJS_COUNT);
        chartMap.put("待装盒档案", DZH_COUNT);
        chartMap.put("借阅档案", JY_COUNT);


        Map tempMap;
        Map resMap = new LinkedHashMap();


        Iterator it = chartMap.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry entry1 = (Map.Entry) it.next();

            tempMap = new HashMap<>();
            tempMap.put("NAME",entry1.getKey());
            tempMap.put("VALUE",entry1.getValue());
            resMap.put(entry1.getKey(), tempMap);

        }
        System.out.println("----" + resMap);

        return resMap;

    }
}
