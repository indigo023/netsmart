package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class daiban_yiban_banji_banjie_ku_fang implements ToDoSelectInterface{
    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        return null;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*String sb="select name, SUM(COUNT_NUM) DATA_COUNT\n" +
                "  from BASIC_DAIBAN_YIBAN_BANJIE\n" +
                " where flag >= 30\n" +
                "   AND AJ_SCANBRANCH IN\n" +
                "       (SELECT CODE\n" +
                "          FROM USERS_BRANCHS, BASIC_BRANCH_INFO\n" +
                "         WHERE USER_ID = (select id from users where name = '{:USER_CODE}')\n" +
                "           AND USERS_BRANCHS.BRANCH_ID = BASIC_BRANCH_INFO.ID)\n" +
                "   and AJ_DATE between '{:BEGIN_DATE}' and '{:END_DATE}'\n" +
                " group by name\n";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);*/


        List<Map<String,Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString("SELECT CODE FROM  USERS_BRANCHS,BASIC_BRANCH_INFO  WHERE USER_ID=(select id from users where name ='{:USER_CODE}') AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID",paramMap));
        String code="";
        System.out.println(codeList.size());
        if (codeList.size()>0){
            for (Map<String,Object> map :codeList){
                code+=map.get("CODE")+",";
            }
            code=code.substring(0,code.length()-1);
        }



        // 执行逻辑
        /*String allSql ="select name, SUM(COUNT_NUM) DATA_COUNT\n" +
                "  from BASIC_DAIBAN_YIBAN_BANJIE\n" +
                " where flag >= 30\n" +
                "   AND AJ_SCANBRANCH IN\n" +
                "       ("+code+")\n" +
                "   and AJ_DATE between '{:BEGIN_DATE}' and '{:END_DATE}'\n" +
                " group by name\n";*/

        String allSql ="select name, COUNT_NUM \n" +
                "  from BASIC_DAIBAN_YIBAN_BANJIE\n" +
                " where flag >= 30 " +
                "AND AJ_SCANBRANCH IN\n" +
                "       ("+code+")" +
                "and AJ_DATE between '{:BEGIN_DATE}' and '{:END_DATE}'";

        List<Map<String,Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql,paramMap));

        Map<String, Map<String, Object>> res = new HashMap<>();

        for(Map<String,Object> map : sqlList) {

            Map<String, Object> temp;
            String name = (String)map.get("NAME");
            int count = Integer.parseInt((String)map.get("COUNT_NUM"));

            if (!res.containsKey(name)) {
                temp = new HashMap<>();
                temp.put("data_name", name);
                temp.put("data_count", count);
                res.put(name, temp);
            }else{
                temp = res.get(name);
                int sum = Integer.valueOf(temp.get("data_count")+"");
                sum +=count;

                temp.put("data_count", sum);
                res.put(name, temp);
            }

        }
        System.out.println("res"+res);
        return	res;
    }
}
