package calendarconversion;

import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 接口实现类
 * @author Administrator
 */
public class CalendarToDoSelectTest implements ToDoSelectInterface
{
	@Override
	public Map getDataList(Map paramMap, String paramString1, String paramString2)
	{
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();

		// 执行逻辑
		String aa ="SELECT FLAG,  DANG_HAO_FLAG, AJ_DATE FROM LOAN_MAIN_AJXX WHERE  AJ_DATE>='20210319' AND AJ_DATE<='20210408'";
		
		List<Map<String,Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(aa);
		
		Map<String, Map<String, Object>> res = new HashMap<>();

		for(Map<String,Object> map : sqlList) {
			
			Map<String, Object> temp = null;
			String ajDate = (String)map.get("AJ_DATE");
			if (!res.containsKey(ajDate)) {
				temp = new HashMap<String, Object>();
				temp.put("AJ_DATE", ajDate);
				temp.put("TOTAL", 0);
				temp.put("COMPLETE", 0);
				res.put(ajDate, temp);
			}
			temp = res.get(ajDate);
			
			int total = Integer.valueOf(temp.get("TOTAL")+"");
			int complate = Integer.valueOf(temp.get("COMPLETE")+"");

			if ("0".equals(map.get("FLAG")) || "1".equals(map.get("DANG_HAO_FLAG"))) {
				total ++;
			}

			if (!"0".equals(map.get("FLAG")) && "1".equals(map.get("DANG_HAO_FLAG"))) {
				complate ++;
			}

			temp.put("TOTAL", total);
			temp.put("COMPLETE", complate);
			res.put(ajDate, temp);	
		}
		System.out.println(res);
		return	res;

	}

	@Override
	public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
		return null;
	}
}