package calendarconversion;

import java.util.Map;

public interface ToDoSelectInterface {
	/**
	 * 饼状图
	 * 
	 * @param paramMap
	 * @param paramString1
	 * @param paramString2
	 * @return
	 */
	public Map getDataMap(Map paramMap, String paramString1, String paramString2);

	/**
	 * 日历
	 * @param paramMap
	 * @param paramString1
	 * @param paramString2
	 * @return
	 */
	public Map getDataList(Map paramMap, String paramString1, String paramString2);
}