package write;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.*;
import docftp.javaclient.docClient;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class CopyAjxxJnxx {
    public static String getOldAjcode(){
        String ajCode = "2019000200100001";//档案A
        return ajCode;
    }//需要复制的档案

    public static void main(String[] args) {
        String ajCode = CopyAjxxJnxx.getOldAjcode();
        String ajCode2 =null;//档案B
        String ajNo2 ;//档案B
        boolean tran = false;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        //复制案卷信息
       // if (CopyAjxxJnxx.init()) {//连接数据库
            ajNo2 = CopyAjxxJnxx.getNewAjNo();//获取水号
            String yearStr = BasicDateUtil.getCurrentYearString();//AJ_YEAR
            Map sqlMap = dbTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            System.out.println(sqlMap);
            String ajType = (String) sqlMap.get("AJ_TYPE");//AJ_TYPE
            ajCode2 = yearStr + "000" + ajType + ajNo2;//新生成AJ_CODE
            sqlMap.remove("UPDATE_TIME");//这两个字段自动生成,将其从sqlMap中删除以便编写sql语句
            sqlMap.remove("CREATE_TIME");
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX", "AJ_CODE");
            dbField.addInsertField(new DbField("AJ_CODE", ajCode2));
            dbField.addInsertField(new DbField("AJ_NO", ajNo2));
            dbField.addInsertField(new DbField("AJ_FILE", "0"));
            Iterator<String> iterator = sqlMap.keySet().iterator();
            while (iterator.hasNext()) {
                String a = iterator.next();
                String b = (String) sqlMap.get(a);
                dbField.addInsertField(new DbField(a, b));
            }
            String sql = dbField.getInsertSql();
            System.out.println(sql);//新建档案的sql语句

            if (dbTran.beginTran()) {//开启事务
                if (dbTran.ExecuteUpdateOnlyoneSQL(sql)) {//复制档案A
                    if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET AJ_NAME ='档案B' WHERE AJ_CODE='" + ajCode2 + "'")) {
                        //将新复制的档案A名字改为档案B
                        //复制卷内信息
                        Map jnMap = dbTran.ExecuteSelectAllSQL("SELECT * FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "'");
                        Map temMap;
                        for (int iNum = 1; iNum < jnMap.size(); iNum++) {
                            temMap = (Map) jnMap.get(String.valueOf(iNum));
                            temMap.remove("rownumber");
                            temMap.remove("MODIFY_TIME");
                            DbFieldSqlUtil dbField1 = new DbFieldSqlUtil("LOAN_MAIN_JNXX", "AJ_CODE");
                            dbField1.addInsertField(new DbField("AJ_CODE", ajCode2));
                            dbField1.addInsertField(new DbField("FILE_NUM", "0"));
                            dbField1.addInsertField(new DbField("DOC_SIZE", "0"));
                            Iterator<String> iterator1 = temMap.keySet().iterator();
                            while (iterator1.hasNext()) {
                                String a = iterator1.next();
                                String b = (String) temMap.get(a);
                                dbField1.addInsertField(new DbField(a, b));
                            }
                            String sql1 = dbField1.getInsertSql();
                            if (dbTran.ExecuteUpdateOnlyoneSQL(sql1)) {//复制卷内信息
                                System.out.println("卷内信息添加成功!");
                                tran = true;
                            } else {
                                System.out.println("卷内信息添加失败!");
                                tran = false;
                                break;
                            }
                        }
                   // }
                }
            }
            System.out.println(tran);
            if (tran) {
                dbTran.commitTran();
            } else {
                dbTran.rollbackTran();
            }
        }



        String ip = "127.0.0.1";//文档服务IP
        int port = 2131;//文档服务端口，默认2131
        String name = "libo";//用户名，默认libo
        String passwd = "888888";//密码。默认888888
        docClient client = new docClient();
        if (CopyAjxxJnxx.init()) {//连接数据库
            String jnxxNo;
            String path = BasicFileUtil.getMakeFilePath("F:\\apache-tomcat-8.5.45\\webapps\\ROOT\\temp", ajCode);
            client.setLocalDirectory(path);
            Map jnxxNoMap = DBExecuteMgr.ExecuteSelectAllSQL("SELECT JNXX_NO FROM LOAN_MAIN_JNXX  WHERE AJ_CODE='" + ajCode + "'");
            Map temMap;
            if (client.connectServer(ip, port, name, passwd)) {
                System.out.println("文档服务连接成功！");
                List fileNameList = new ArrayList();
                for (int iNum = 1; iNum < jnxxNoMap.size(); iNum++) {
                    temMap = (Map) jnxxNoMap.get(String.valueOf(iNum));
                    jnxxNo = (String) temMap.get("JNXX_NO");
                    System.out.println(jnxxNo);
                    path = BasicFileUtil.getMakeFilePath("F:\\apache-tomcat-8.5.45\\webapps\\ROOT\\temp", ajCode, jnxxNo);
                    client.setLocalDirectory(path);
                    int fileNum = DBExecuteMgr.getRowCount("SELECT PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "'");
                    int mode = docClient.DOC_WRITE_MODE;//读写模式，默认docClient.DOC_WRITE_MODE 或 1
                    if (client.openDocument(ajCode, jnxxNo, mode)) {
                        for (int i = 1; i <= fileNum; i++) {
                            String fileName = client.loadFile(i);
                            fileNameList.add(fileName);
                            System.out.println(fileName + "下载成功");
                        }
                        client.closeDocument();//关闭案卷
                    } else {
                        System.out.println("打开文档失败");
                    }
                    for (int i1=0;i1<fileNameList.size();i1++) {
                        if (client.openDocument(ajCode2, jnxxNo, mode)) {
                            boolean a = client.appendFile((String) fileNameList.get(i1));
                            System.out.println(a);
                            client.closeDocument();//关闭案卷
                        }else {
                            System.out.println("打开新案卷失败!"+client.getMessage());
                        }
                    }
                    fileNameList.clear();
                }
                client.disConnectServer();//断开文档服务连接
            }

        } else {
            System.out.println("文档服务连接失败！" + client.getMessage());


        }
    }

    public static boolean init() {
        DBconnectionMgr DBconn = new DBconnectionMgr();
        DBconn.setUserName("hdgjjwt");//用户名
        DBconn.setPassword("hdgjjwt");//密码
        DBconn.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconn.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconn.setDbType("ORACLE");//数据库类型
        DBconn.setConnectionNumber(10);//连接数
        DBconn.setMaxIdelNumber(10);//最大空闲数
        return DBconn.initConnection();
    }


    public static String getNewAjNo() {//生成水号
        String ajCode=CopyAjxxJnxx.getOldAjcode();
        String ajNo2 = "";
        if (CopyAjxxJnxx.init()) {
            String yearStr = BasicDateUtil.getCurrentYearString();//AJ_YEAR
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            Map sqlMap1 = dbTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            System.out.println(sqlMap1);
            String ajType = (String) sqlMap1.get("AJ_TYPE");//AJ_TYPE
            String desc = yearStr + "-000-" + ajType;
            String batchNum = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always", desc);
            ajNo2 = BasicStringUtil.fillLeftString(batchNum, 5, "0");//生成档案B的AJ_No
            System.out.println("ajNo2:" + ajNo2);
        }
        return ajNo2;
    }

}
