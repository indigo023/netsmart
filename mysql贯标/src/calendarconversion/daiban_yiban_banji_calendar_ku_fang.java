package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class daiban_yiban_banji_calendar_ku_fang implements ToDoSelectInterface{
    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        return null;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();

        List<Map<String,Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString("SELECT CODE FROM  USERS_BRANCHS,BASIC_BRANCH_INFO  WHERE USER_ID=(select id from users where name ='{:USER_CODE}') AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID",paramMap));
        String code="";
        if (codeList.size()>0){
            for (Map<String,Object> map :codeList){
                code+=map.get("CODE")+",";
            }
            code=code.substring(0,code.length()-1);
        }
        System.out.println("code:"+code);



        // 执行逻辑
        String allSql ="SELECT FLAG,AJ_DATE FROM LOAN_MAIN_AJXX" +
                "                     WHERE AJ_DATE >= '{:START_DATE}'" +
                "                       AND AJ_DATE <= '{:END_DATE}'" +
                "                       AND AJ_SCANBRANCH IN ("+code+")";

        List<Map<String,Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql,paramMap));

        Map<String, Map<String, Object>> res = new HashMap<>();

        for(Map<String,Object> map : sqlList) {

            Map<String, Object> temp;
            String ajDate = (String)map.get("AJ_DATE");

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



            if (10<=(Integer.parseInt((String) map.get("FLAG")))) {
                total++;
            }
            if (30<=(Integer.parseInt((String) map.get("FLAG")))) {
                complate++;
            }
            if (10==(Integer.parseInt((String) map.get("FLAG")))) {
                chushi++;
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
