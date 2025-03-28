package calendarconversion;

import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class jiankong_tongji_gypm_jjd_hand_day implements ToDoSelectInterface {
    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        return null;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();


        List<Map<String, Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List("select value, name\n" +
                "  from (select A.CJSL value, B.USERNAME NAME\n" +
                "          FROM (select count(1) CJSL, hand_man\n" +
                "                  from new_doc_handtake_wkbl\n" +
                "                 where oper_flag > 0\n" +
                "                   and date_format(CREATETIME, '%Y%m%d') =\n" +
                "                       date_format(now(), '%Y%m%d')\n" +
                "                 group by hand_man) A,\n" +
                "               users B\n" +
                "         WHERE A.hand_man = B.NAME) C\n" +
//                " where rownum <= 10\n" + //oracle数据库适配语句
                " order by value desc" +
                "  LIMIT 0,1\n"); //mysql数据库适配语句
//        " order by value desc fetch first 10 rows only \n"); //db2数据库适配语句


        Map<String, Map<String, Object>> res = new LinkedHashMap<>();

        for (Map<String, Object> map : sqlList) {

            Map<String, Object> temp;
            String name = (String) map.get("NAME");
            if (!res.containsKey(name)) {
                temp = new HashMap<>();
                temp.put("NAME", map.get("NAME"));
                temp.put("VALUE", map.get("VALUE"));
                res.put(name, temp);
            }
            temp = res.get(name);
            res.put(name, temp);

        }

        System.out.println("----" + res);

        return res;

    }
}
