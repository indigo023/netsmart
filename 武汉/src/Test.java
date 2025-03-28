
import basic.BasicDateUtil;
import database.DBExecuteTranMgr;
import database.DBconnectionMgr;

public class Test {

    public static boolean init()
    {
        DBconnectionMgr.setUserName("hfgjj");//用户名
        DBconnectionMgr.setPassword("123456");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }
    public static void main(String[] args) {


        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        init();
//        //类里面处理，返回一个List
//        ToDoSelectFunction toDoSelect = new ToDoSelectFunction();
//        Map addWhereMap =new HashedMap();
//        List aa = toDoSelect.getDataList("calendarconversion.daiban_yiban_banji_calendar_qian_tai",addWhereMap,"", "");
//        System.out.println("aa=============="+aa);

        System.out.println(BasicDateUtil.getCurrentDateString());




    }





}
