package storeMgr.custom;

import rsmemory.comparerun.CompareCustomInterface;

public class tremCompare implements CompareCustomInterface {
    @Override
    public int compareExecute(String createTime, String semester) {
        System.out.println("createTime"+createTime);
        String month = createTime.substring(5,7);
        int m;
        if (month.startsWith("0")){
            m = Integer.parseInt(month.substring(1,2));
        }else {
            m = Integer.parseInt(month);
        }
        System.out.println("月份为："+m);
        System.out.println("学期为："+semester);
        if (m>=7&&m<=12){
            if ("1".equals(semester)){
                System.out.println("第一学期");
                return 1;
            }else {
                return 0;
            }
        }else if (m>=1&&m<=6){
            if ("2".equals(semester)){
                System.out.println("第二学期");
                return 1;
            }else {
                return 0;
            }
        }

        return 0;
    }
}
