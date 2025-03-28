package calendarconversion;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class jiankong_tongji_get_aj_room_data implements ToDoSelectInterface {
    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        return null;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();

        List<Map<String, Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List("select id\n" +
                "                                              from basic_room_info\n" +
                "                                             where parent_id !=0");
        String id = "";
        if (codeList.size() > 0) {
            for (Map<String, Object> map : codeList) {
                id += map.get("ID") + ",";
            }
            id = id.substring(0, id.length() - 1);
        }
        if (BasicStringUtil.isNullString(id)){
            id="''";
        }


        List<Map<String, Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(" select zong_all_count,\n" +
                "        use_all_count,\n" +
                "        case\n" +
                "          when (round(use_all_count / zong_all_count * 100, 3) || '%') like '.%' then\n" +
                "           ('0' || round(use_all_count / zong_all_count * 100, 3) || '%')\n" +
                "          else\n" +
                "           (round(use_all_count / zong_all_count * 100, 3) || '%')\n" +
                "        end shi_yong_lv,\n" +
                "        e.name\n" +
                "   from (select parent_id,\n" +
                "                sum(zong_count) zong_all_count,\n" +
                "                sum(use_count) use_all_count\n" +
                "           from (select a.*, b.id, b.parent_id, b.name\n" +
                "                   from (select room_id,\n" +
                "                                sum(stack_box) zong_count,\n" +
                "                                sum(box_place) use_count\n" +
                "                           from basic_room_stackinfo\n" +
                "                          where room_id in (" + id + ")\n" +
                "                          group by room_id) a,\n" +
                "                        basic_room_info b\n" +
                "                  where b.id = a.room_id) c\n" +
                "          group by parent_id) d,\n" +
                "        basic_room_info e\n" +
                "  where d.parent_id = e.id\n");


        Map<String, Map<String, Object>> res = new LinkedHashMap<>();

        for (Map<String, Object> map : sqlList) {

            Map<String, Object> temp;
            String name = (String) map.get("NAME");
            if (!res.containsKey(name)) {
                temp = new HashMap<>();
                temp.put("NAME", map.get("NAME"));
                temp.put("SHI_YONG_LV", map.get("SHI_YONG_LV"));
                temp.put("USE_ALL_COUNT", map.get("USE_ALL_COUNT"));
                temp.put("ZONG_ALL_COUNT", map.get("ZONG_ALL_COUNT"));
                res.put(name, temp);
            }

            temp = res.get(name);
            res.put(name, temp);

        }

        System.out.println("----res" + res);

        return res;

    }
}
