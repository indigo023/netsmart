package calendarconversion;

import basic.BasicInterfaceUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ToDoSelectFunction {
    public Map getDataMap(String className, Map whereMap, String userCode, String branchCode) {
        Object[] methodArgs = { whereMap, userCode, branchCode };
        Map map = BasicInterfaceUtil.RunMethodReturnMap(className, "getDataMap", methodArgs);
        System.out.println("---map---:" + map);
        return map;
    }

    public List getDataList(String className, Map whereMap, String userCode, String branchCode) {
        Object[] methodArgs = { whereMap, userCode, branchCode };
        Map temp = BasicInterfaceUtil.RunMethodReturnMap(className, "getDataList", methodArgs);
        List resList = new ArrayList();
        Iterator<Map.Entry> it = temp.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry entry1 = it.next();
            resList.add(entry1.getValue());
        }
        System.out.println("---resList---:" + resList);
        return resList;
    }
}
