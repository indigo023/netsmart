package calendarconversion;

import basic.BasicInterfaceUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ToDoSelectFunction {
    /**
     * 饼状图
     *
     * @param className  实现类路径
     * @param whereMap   传参
     * @param userCode   传参
     * @param branchCode 传参
     * @return
     */
    public Map getDataMap(String className, Map whereMap, String userCode, String branchCode) {
        // 调用接口
        Object[] methodArgs = {whereMap, userCode, branchCode};

        Map map = BasicInterfaceUtil.RunMethodReturnMap(className, "getDataMap", methodArgs);
        System.out.println("---map---:" + map);
        return map;
    }


    /**
     * 日历
     *
     * @param className  实现类路径
     * @param whereMap   传参
     * @param userCode   传参
     * @param branchCode 传参
     * @return
     */
    public List getDataList(String className, Map whereMap, String userCode, String branchCode)
	/*{
		// 调用接口
		Object[] methodArgs = { whereMap, userCode, branchCode };
	
		Map temp =BasicInterfaceUtil.RunMethodReturnMap(className, "getDataList", methodArgs);

		List lista=new ArrayList();
		Map tempList =new HashedMap();
		for (int i=0;i<temp.size();i++) {
			System.out.println(temp.get(String.valueOf(i)));
			tempList=(Map) temp.get(String.valueOf(i));
			lista.add(tempList);
		}
		System.out.println("lista======================"+lista);
		return  lista;
	}*/ {
        // 调用接口
        Object[] methodArgs = {whereMap, userCode, branchCode};

        Map temp = BasicInterfaceUtil.RunMethodReturnMap(className, "getDataList", methodArgs);

        System.out.println("className = " + className);
        System.out.println("temp = " + temp);
        List resList = new ArrayList();
        Iterator it = temp.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry entry1 = (Map.Entry) it.next();
            resList.add(entry1.getValue());
        }
        System.out.println("---resList---:" + resList);
        return resList;

    }


}