package calendarconversion;

import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class jiankong_tongji_get_aj_total_flag_day implements ToDoSelectInterface {
    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        return null;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();


        Map chartMap = new LinkedHashMap();
        String AJXX_COUNT = dbTranMgr.getFirstSQLFieldValue(" select count(1)\n" +
                "  from loan_main_ajxx\n" +
                " where date_format(create_time, '%Y%m%d') = date_format(now(), '%Y%m%d')\n");
        String JNXX_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1)\n" +
                "  from \n" +
                " where date_format(modify_time, '%Y%m%d') = date_format(now(), '%Y%m%d')");
        String FILE_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1)\n" +
                "  from loan_main_file\n" +
                " where date_format(create_time, '%Y%m%d') = date_format(now(), '%Y%m%d')");

        chartMap.put("档案创建数量", AJXX_COUNT);
        chartMap.put("档案目录数量", JNXX_COUNT);
        chartMap.put("档案文件数量", FILE_COUNT);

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
