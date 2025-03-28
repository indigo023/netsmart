import basic.BasicJsonUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListMapTest {
    public static void main(String[] args) {
        List list = new ArrayList<>();
        List fileList = new ArrayList<>();
        Map map = new HashMap<>();
        Map map1 = new HashMap<>();
        Map map2 = new HashMap<>();
        Map resMap = new HashMap<>();
        map.put("mlmc", "电子合同");
        map.put("fileUrl", fileList);
        map1.put("mlmc", "面签笔录");
        map1.put("fileUrl", fileList);
        map2.put("mlmc", "贷款申请表");
        map2.put("fileUrl", fileList);
        list.add(map);
        list.add(map1);
        list.add(map2);
        resMap.put("file_base", list);
        System.out.println("file_base=" + list);
        System.out.println(BasicJsonUtil.fromObject(resMap));
    }
}
