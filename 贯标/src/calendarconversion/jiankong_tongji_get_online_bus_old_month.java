package calendarconversion;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import netsmart.etl.tongjiJiankong.TongjiJiankongEtl;

import java.util.*;

public class jiankong_tongji_get_online_bus_old_month implements ToDoSelectInterface {
    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        return null;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
        List<Map<String, Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List("select name,code,ownstring from basic_doc_info");


        Map<String, Map<String, Object>> res = new HashMap<>();

        for (Map<String, Object> map : sqlList) {

            Map<String, Object> temp;
            String ownstring = (String) map.get("OWNSTRING");
            if (!res.containsKey(ownstring)) {
                temp = new HashMap<>();
                temp.put("NAME", map.get("NAME"));
                temp.put("CODE", map.get("CODE"));
                temp.put("OWNSTRING", map.get("OWNSTRING"));
                res.put(ownstring, temp);
            }
            temp = res.get(ownstring);
            res.put(ownstring, temp);

        }

        String GJYW_CODE = "";
        String DKYW_CODE = "";
        String TQYW_CODE = "";
        String CWYW_CODE = "";
        String WSYW_CODE = "";

        String GJYW_NAME = "";
        String DKYW_NAME = "";
        String TQYW_NAME = "";
        String CWYW_NAME = "";
        String WSYW_NAME = "";

        Map<String,String> ownStringMap= TongjiJiankongEtl.getOwnStringMap();

        for (Map.Entry<String, Map<String, Object>> entry : res.entrySet()) {
            String OWNSTRING = entry.getKey();
            Map OWNSTRINGMAP = entry.getValue();
            if (BasicStringUtil.isNotNullString(OWNSTRING)) {
                //归集
                if (OWNSTRING.startsWith(ownStringMap.get("GJownString"))) {
                    GJYW_CODE += "'" + OWNSTRINGMAP.get("CODE") + "'" + ",";
                    if (OWNSTRING.equals(ownStringMap.get("GJownString"))) {
                        GJYW_NAME = (String) OWNSTRINGMAP.get("NAME");
                    }
                }


                //提取
                if (OWNSTRING.startsWith(ownStringMap.get("TQownString"))) {
                    TQYW_CODE += "'" + OWNSTRINGMAP.get("CODE") + "'" + ",";
                    if (OWNSTRING.equals(ownStringMap.get("TQownString"))) {
                        TQYW_NAME = (String) OWNSTRINGMAP.get("NAME");
                    }
                }

                //贷款
                if (OWNSTRING.startsWith(ownStringMap.get("DKownString"))) {
                    DKYW_CODE += "'" + OWNSTRINGMAP.get("CODE") + "'" + ",";
                    if (OWNSTRING.equals(ownStringMap.get("DKownString"))) {
                        DKYW_NAME = (String) OWNSTRINGMAP.get("NAME");
                    }
                }

                //财务
                if (OWNSTRING.startsWith(ownStringMap.get("CWownString"))) {
                    CWYW_CODE += "'" + OWNSTRINGMAP.get("CODE") + "'" + ",";
                    if (OWNSTRING.equals(ownStringMap.get("CWownString"))) {
                        CWYW_NAME = (String) OWNSTRINGMAP.get("NAME");
                    }
                }

                //文书
                if (OWNSTRING.startsWith(ownStringMap.get("WSownString"))) {
                    WSYW_CODE += "'" + OWNSTRINGMAP.get("CODE") + "'" + ",";
                    if (OWNSTRING.equals(ownStringMap.get("WSownString"))) {
                        WSYW_NAME = (String) OWNSTRINGMAP.get("NAME");
                    }
                }
            }
        }

        System.out.println(sqlList.size());
        if (sqlList.size() > 0) {

            if (BasicStringUtil.isNotNullString(GJYW_CODE)) {
                GJYW_CODE = GJYW_CODE.substring(0, GJYW_CODE.length() - 1);
            } else {
                GJYW_CODE = "''";
            }

            if (BasicStringUtil.isNotNullString(DKYW_CODE)) {
                DKYW_CODE = DKYW_CODE.substring(0, DKYW_CODE.length() - 1);

            } else {
                DKYW_CODE = "''";
            }
            if (BasicStringUtil.isNotNullString(TQYW_CODE)) {
                TQYW_CODE = TQYW_CODE.substring(0, TQYW_CODE.length() - 1);

            } else {
                TQYW_CODE = "''";
            }
            if (BasicStringUtil.isNotNullString(CWYW_CODE)) {
                CWYW_CODE = CWYW_CODE.substring(0, CWYW_CODE.length() - 1);

            } else {
                CWYW_CODE = "''";
            }
            if (BasicStringUtil.isNotNullString(WSYW_CODE)) {
                WSYW_CODE = WSYW_CODE.substring(0, WSYW_CODE.length() - 1);
            } else {
                WSYW_CODE = "''";
            }
        }


        Map chartMap = new LinkedHashMap();
        String GJYW_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1) GJYW\n" +
                "          from loan_main_ajxx\n" +
                "         where aj_type in (" + GJYW_CODE + ")\n" +
                "           and to_char(create_time, 'YYYYMM') =\n" +
                "               to_char(add_months(sysdate, -1), 'yyyymm')\n" +
                "           and source_type != '001'");
        String DKYW_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1) DKYW\n" +
                "          from loan_main_ajxx\n" +
                "         where aj_type in (" + DKYW_CODE + ")\n" +
                "           and to_char(create_time, 'YYYYMM') =\n" +
                "               to_char(add_months(sysdate, -1), 'yyyymm')\n" +
                "           and source_type != '001'");
        String TQYW_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1) TQYW\n" +
                "          from loan_main_ajxx\n" +
                "         where aj_type in (" + TQYW_CODE + ")\n" +
                "           and to_char(create_time, 'YYYYMM') =\n" +
                "               to_char(add_months(sysdate, -1), 'yyyymm')\n" +
                "           and source_type != '001'");
        String CWYW_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1) CWYW\n" +
                "          from loan_main_ajxx\n" +
                "         where aj_type in (" + CWYW_CODE + ")\n" +
                "           and to_char(create_time, 'YYYYMM') =\n" +
                "               to_char(add_months(sysdate, -1), 'yyyymm')\n" +
                "           and source_type != '001'");
        String WSYW_COUNT = dbTranMgr.getFirstSQLFieldValue("select count(1) WSYW\n" +
                "          from loan_main_ajxx\n" +
                "         where aj_type in (" + WSYW_CODE + ")\n" +
                "           and to_char(create_time, 'YYYYMM') =\n" +
                "               to_char(add_months(sysdate, -1), 'yyyymm')\n" +
                "           and source_type != '001'");
        chartMap.put(GJYW_NAME, GJYW_COUNT);
        chartMap.put(TQYW_NAME, TQYW_COUNT);
        chartMap.put(WSYW_NAME, WSYW_COUNT);
        chartMap.put(CWYW_NAME, CWYW_COUNT);
        chartMap.put(DKYW_NAME, DKYW_COUNT);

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
