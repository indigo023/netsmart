import database.DBExecuteTranMgr;
import database.DBconnectionMgr;

import java.util.LinkedHashMap;
import java.util.Map;

public class InitDBConn {
    public static boolean init()
    {
        DBconnectionMgr.setUserName("SJ");//用户名
        DBconnectionMgr.setPassword("123456");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }

    public static void main(String[] args) {
        init();
        DBExecuteTranMgr db = new DBExecuteTranMgr(InitDBConn.class.getName());
        Map sqlMap;
        Map tmpMap=null;
        Map finalMap= new LinkedHashMap();
        String code;
        sqlMap=db.ExecuteSelectAllSQL("select * from student");
        System.out.println(sqlMap.size());
        System.out.println(sqlMap);
        /*for (int i = 1; i < sqlMap.size(); i++) {
            tmpMap= (Map) sqlMap.get(String.valueOf(i));
            finalMap.put(String.valueOf(i),tmpMap.get("CODE"));
            code= (String) finalMap.get(String.valueOf(i));
        }
        System.out.println(finalMap);
        System.out.println(finalMap.size());*/
    }
}
