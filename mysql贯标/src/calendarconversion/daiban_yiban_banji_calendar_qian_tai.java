package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class daiban_yiban_banji_calendar_qian_tai implements ToDoSelectInterface{
    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        return null;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*String sb="select c.hand_date, c.COMPLETE, c.total, d.chushi\n" +
                "  FROM (SELECT A.AJ_DATE AS HAND_DATE, B.COMPLETE, A.TOTAL\n" +
                "          FROM (SELECT AJ_DATE, SUM(DATA_COUNT) TOTAL\n" +
                "                  FROM BASIC_HOME_CALENDAR\n" +
                "                 WHERE AJ_DATE >= '{:START_DATE}'\n" +
                "                   AND AJ_DATE <= '{:END_DATE}'\n" +
                "                   AND FLAG >= 0\n" +
                "                   AND AJ_SCANBRANCH IN\n" +
                "                       (SELECT CODE\n" +
                "                          FROM USERS_BRANCHS, BASIC_BRANCH_INFO\n" +
                "                         WHERE USER_ID =\n" +
                "                               (select id\n" +
                "                                  from users\n" +
                "                                 where name = '{:USER_CODE}')\n" +
                "                           AND USERS_BRANCHS.BRANCH_ID = BASIC_BRANCH_INFO.ID)\n" +
                "                 GROUP BY AJ_DATE) A\n" +
                "          LEFT JOIN (SELECT AJ_DATE, SUM(DATA_COUNT) COMPLETE\n" +
                "                      FROM BASIC_HOME_CALENDAR\n" +
                "                     WHERE FLAG >= 10\n" +
                "                       AND AJ_DATE >= '{:START_DATE}'\n" +
                "                       AND AJ_DATE <= '{:END_DATE}'\n" +
                "                       AND AJ_SCANBRANCH IN\n" +
                "                           (SELECT CODE\n" +
                "                              FROM USERS_BRANCHS, BASIC_BRANCH_INFO\n" +
                "                             WHERE USER_ID =\n" +
                "                                   (select id\n" +
                "                                      from users\n" +
                "                                     where name = '{:USER_CODE}')\n" +
                "                               AND USERS_BRANCHS.BRANCH_ID =\n" +
                "                                   BASIC_BRANCH_INFO.ID)\n" +
                "                     GROUP BY AJ_DATE) B\n" +
                "            ON A.AJ_DATE = B.AJ_DATE) c\n" +
                "  LEFT JOIN (SELECT AJ_DATE, SUM(DATA_COUNT) CHUSHI\n" +
                "               FROM BASIC_HOME_CALENDAR\n" +
                "              WHERE FLAG = 0\n" +
                "                AND AJ_DATE >= '{:START_DATE}'\n" +
                "                AND AJ_DATE <= '{:END_DATE}'\n" +
                "                AND AJ_SCANBRANCH IN\n" +
                "                    (SELECT CODE\n" +
                "                       FROM USERS_BRANCHS, BASIC_BRANCH_INFO\n" +
                "                      WHERE USER_ID =\n" +
                "                            (select id from users where name = '{:USER_CODE}')\n" +
                "                        AND USERS_BRANCHS.BRANCH_ID = BASIC_BRANCH_INFO.ID)\n" +
                "              GROUP BY AJ_DATE) d\n" +
                "    ON C.hand_date = D.AJ_DATE\n";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);*/


        List<Map<String,Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString("SELECT CODE FROM  USERS_BRANCHS,BASIC_BRANCH_INFO  WHERE USER_ID=(select id from users where name ='{:USER_CODE}') AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID",paramMap));
        String code="";
        System.out.println("codeList.size:"+codeList.size());
        if (codeList.size()>0){
            for (Map<String,Object> map :codeList){
                code+=map.get("CODE")+",";
            }
            code=code.substring(0,code.length()-1);
        }




        // 执行逻辑
        String allSql ="SELECT FLAG,AJ_DATE, DATA_COUNT \n" +
                "               FROM BASIC_HOME_CALENDAR\n" +
                "              WHERE AJ_DATE >= '{:START_DATE}'\n" +
                "                AND AJ_DATE <= '{:END_DATE}'\n" +
                "                AND AJ_SCANBRANCH IN\n" +
                "                    ("+code+")";
        /*String allSql ="SELECT FLAG,AJ_DATE, DATA_COUNT \n" +
                "               FROM BASIC_HOME_CALENDAR\n" +
                "              WHERE AJ_DATE >= '20200101'\n" +
                "                AND AJ_DATE <= '20220101'";*/

        List<Map<String,Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql,paramMap));

        Map<String, Map<String, Object>> res = new HashMap<>();

        for(Map<String,Object> map : sqlList) {

            Map<String, Object> temp;
            String ajDate = (String)map.get("AJ_DATE");
            int DATA_COUNT = Integer.parseInt((String)map.get("DATA_COUNT"));

            if (!res.containsKey(ajDate)) {
                temp = new HashMap<>();
                temp.put("HAND_DATE", ajDate);
                temp.put("TOTAL", 0);
                temp.put("COMPLETE", 0);
                temp.put("CHUSHI", 0);
                res.put(ajDate, temp);
            }
            temp = res.get(ajDate);

            int total = Integer.valueOf(temp.get("TOTAL")+"");
            int complate = Integer.valueOf(temp.get("COMPLETE")+"");
            int chushi = Integer.valueOf(temp.get("CHUSHI")+"");



            if (0<=(Integer.parseInt((String) map.get("FLAG")))) {
                total =total+DATA_COUNT;
            }

            if (10<=(Integer.parseInt((String) map.get("FLAG")))) {
                complate = complate+DATA_COUNT;
            }
            if (0==(Integer.parseInt((String) map.get("FLAG")))) {
                chushi = chushi+DATA_COUNT;
            }

            temp.put("TOTAL", total);
            temp.put("COMPLETE", complate);
            temp.put("CHUSHI", chushi);
            temp.put("HAND_DATE", ajDate);
            res.put(ajDate, temp);
        }
        System.out.println("res"+res);
        return	res;
    }
}
