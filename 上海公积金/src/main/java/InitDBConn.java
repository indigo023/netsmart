import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DBconnectionMgr;
import netsmart.shanghai.etl.ArchivesPushEtl;
import org.apache.commons.io.FilenameUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class InitDBConn {
    public static boolean init() {
        DBconnectionMgr.setUserName("shanghai");//用户名
        DBconnectionMgr.setPassword("shanghai");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }


    public static boolean Dameng() {
        DBconnectionMgr.setUserName("wz");//用户名
        DBconnectionMgr.setPassword("A123456789");//密码
        DBconnectionMgr.setJDBCName("jdbc:dm://101.102.37.193:32141/DMSERVER");//jdbc
        DBconnectionMgr.setClassName("dm.jdbc.driver.DmDriver");//驱动
        DBconnectionMgr.setDbType("DAMENG");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }

    public static boolean DamengPro() {
        DBconnectionMgr.setUserName("DZDA");//用户名
        DBconnectionMgr.setPassword("DZDAgjj$123");//密码
        DBconnectionMgr.setJDBCName("jdbc:dm://101.102.63.11:32141/DMSERVER,101.102.63.12:32142/DMSERVER");//jdbc
        DBconnectionMgr.setClassName("dm.jdbc.driver.DmDriver");//驱动
        DBconnectionMgr.setDbType("DAMENG");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }

    public static void main(String[] args) {
        init();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(InitDBConn.class.getName());







        List<Map<String, String>> list = dbTran.ExecuteSelectAllSQL2List("select * from loan_main_file where aj_code='2019000248900058'");
        Iterator<Map<String, String>> iterator = list.iterator();
        while (iterator.hasNext()) {
            Map<String, String> fileMap = iterator.next();

            // 判断是否为最后一个元素
            if (!iterator.hasNext()) {
                // 处理最后一个元素的逻辑
                System.out.println("这是最后一个元素：" + fileMap);
            } else {
                // 处理其他元素的逻辑
                System.out.println("这不是最后一个元素：" + fileMap);
            }
        }
        String fileName = "20190912155128256.jpg";

        System.out.println(BasicStringUtil.cutRightString(fileName, 4));
        // 方法1: 使用 lastIndexOf 和 substring
        int lastIndex = fileName.lastIndexOf('.');
        String fileSuffix = (lastIndex == -1) ? "" : fileName.substring(lastIndex);
        System.out.println("File suffix: " + fileSuffix);

        // 方法2: 使用 FilenameUtils.getExtension (需导入 netsmart.commons-io 库)
        fileSuffix = FilenameUtils.getExtension(fileName);
        System.out.println("File suffix: ." + fileSuffix);
        System.out.println(ArchivesPushEtl.convertFileSize(Long.parseLong("0")));
        String No = BasicStringUtil.fillLeftString("12", 6, "0");

        System.out.println(No);


        List<Map<String, String>> lsit = dbTran.ExecuteSelectAllSQL2List("SELECT CODE FROM BASIC_BRANCH_INFO WHERE PARENT_ID = (SELECT ID FROM BASIC_BRANCH_INFO WHERE NAME ='公积金中心') OR NAME  ='公积金中心'");
        System.out.println("lsit = " + lsit);

        List<String> codeLsit = new ArrayList<>();
        for (Map<String, String> map : lsit){
            codeLsit.add(map.get("CODE"));
        }
        System.out.println("codeLsit = " + codeLsit);


        System.out.println(codeLsit.contains("123131"));
        //        File file = new File("");
//        System.out.println(computeFileSize(file));
//        list.forEach(System.out::println);

//        sqlMap=db.ExecuteSelectAllSQL("select * from users");
//        System.out.println(sqlMap.size());
//        System.out.println(sqlMap);
        /*for (int i = ChickenRabbit.java; i < sqlMap.size(); i++) {
            tmpMap= (Map) sqlMap.get(String.valueOf(i));
            finalMap.put(String.valueOf(i),tmpMap.get("CODE"));
            code= (String) finalMap.get(String.valueOf(i));
        }
        System.out.println(finalMap);
        System.out.println(finalMap.size());*/
    }
}
