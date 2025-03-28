import basic.BasicFileUtil;
import database.DBExecuteTranMgr;
import database.DBconnectionMgr;
import database.DbField;
import database.DbFieldSqlUtil;

import java.util.HashMap;
import java.util.Map;

public class test {
    public static void main(String[] args) {


        init();
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr(test.class.getName());

        System.out.println(tranMgr.getFirstSQLFieldValue("select username from users"));
        String businessCode = "021105";
        Map<String,String> dataMap = new HashMap();
        dataMap.put("FIELD01","23333333333333");
        dataMap.put("FIELD02","123123132");
        dataMap.put("FIELD03","123123132");
        dataMap.put("FIELD04","123123132");
        dataMap.put("FIELD05","123123132");
        dataMap.put("FIELD06","123123132");
        dataMap.put("FIELD07","123123132");
        dataMap.put("FIELD08","123123132");
        dataMap.put("FIELD09","123123132");
        dataMap.put("FIELD10","123123132");


        dataMap.put("AJ_NAME","23333333333333");
        dataMap.put("AJ_DATE","20230504");
        dataMap.put("AJ_YEAR","2023");
        dataMap.put("AJ_BRANCH","233");
        dataMap.put("AJ_SCANMAN","233");
        dataMap.put("AJ_NO","233");
        dataMap.forEach((e, a) -> System.out.println("key=" + e + ",value=" + a));
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX", "AJ_CODE");

        for(String key:dataMap.keySet()){
            String value = dataMap.get(key).toString();
            System.out.println("key="+key+", vlaue="+value);
            dbField.addUpdateField(new DbField(key, value));
        }
        System.out.println("语句");
        dbField.addWhereField(new DbField("field01","123"));
        System.out.println(dbField.getUpdateSql());

        Map<String ,String> map2= new HashMap();
        Map<String ,String> map3= dataMap;

        map2.putAll(dataMap);
        dataMap.put("dadssaafsf","daadsadsad");
        dataMap.put("dadssssafsf","daadsadsad");
        dataMap.put("dadssasfsf","daadsadsad");
        dataMap.put("dasdssaafsf","daadsadsad");
        dataMap.put("dadassqafsf","daadsadsad");
        System.out.println("map2map2map2map2map2"+map2);
        System.out.println("map3"+map3);

        System.out.println(dataMap.containsKey("AJNAME"));


        for (String key : dataMap.keySet()) {
            if (map2.containsKey(key)){
                String value = dataMap.get(key);
                dbField.addUpdateField(new DbField(key, value));
            }

        }
        dbField.addWhereField(new DbField("AJ_CODE","123"));
        System.out.println(dbField.getUpdateSql());

        /*System.out.println(dataMap);
        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);
        boolean syncFlag = createUtil.createDocument(businessCode, dataMap, null);

        System.out.println(syncFlag);*/



        String asa="http://bb5.yygjj.com.cn:26443/group1/gongjijin/2019112815165241/C43060/51156651565.jepg";
        if (asa.contains("jepg")){
            asa=asa.replace(".jepg","");
            System.out.println(asa);
        }
        System.out.println(asa.contains("http://bb5.yygjj.com.cn:26443/group1/gongjijin/2019112815165241/C43060"));


        System.out.println(BasicFileUtil.getFileSize("G:\\图片\\123465.jpg"));


    }

    public static boolean init() {
        DBconnectionMgr.setUserName("jiaozuo");//用户名
        DBconnectionMgr.setPassword("jiaozuo");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }
}
