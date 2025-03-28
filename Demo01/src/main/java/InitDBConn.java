import basic.BasicFileUtil;
import database.DBExecuteTranMgr;
import database.DBconnectionMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.javaclient.docClient;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class InitDBConn {
    public static boolean init() {
        DBconnectionMgr.setUserName("lnszgjj");//用户名
        DBconnectionMgr.setPassword("lnszgjj");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();

//        DBconnectionMgr.setDbType("MYSQL");
//        DBconnectionMgr.setJDBCName("jdbc:mysql://127.0.0.1:3306/archives_db_2.2");
////        jdbc:mysql://${DB_HOST:192.168.60.70}:${DB_PORT:3307}/${das.dataBase}
////        DBconnectionMgr.setJDBCName("jdbc:mysql://127.0.0.1:3306/archives_db_2.2");
//
//        DBconnectionMgr.setUserName("root");
//        DBconnectionMgr.setPassword("123456");
//        DBconnectionMgr.setClassName("com.mysql.cj.jdbc.Driver");
//
//        // 初始化连接数
//        DBconnectionMgr.setConnectionNumber(1);
//        // 最大空闲数
//        DBconnectionMgr.setMaxIdelNumber(10);
//
//        if (DBconnectionMgr.initConnection())
//            System.out.println("initConnection success");
//        else
//            System.out.println("initConnection error");
//        return DBconnectionMgr.initConnection();
    }


//    public static boolean init()
//    {
//        DBconnectionMgr.setUserName("SZDA@szda_dev");//用户名
//        DBconnectionMgr.setPassword("szda@123.");//密码
//        DBconnectionMgr.setJDBCName("jdbc:oceanbase://10.100.4.69:2883/SZDA?characterEncoding=UTF-8");//jdbc
//        DBconnectionMgr.setClassName("com.alipay.oceanbase.jdbc.Driver");//驱动
//        DBconnectionMgr.setDbType("oceanbase");//数据库类型
//        DBconnectionMgr.setConnectionNumber(10);//连接数
//        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
//        return DBconnectionMgr.initConnection();
//    }

//    public static void main(String[] args) {
//        init();
//        DBExecuteTranMgr db = new DBExecuteTranMgr(InitDBConn.class.getName());
//        DBTableField tableField = new DBTableField(db,"TABLE1");
//        Map map =new LinkedHashMap();
////        map.put("FIELD01","1");
//        map=BasicStringUtil.getParseMapString("FIELD02=2");
//        System.out.println(map);
//
//        tableField.setShowMessageFlag(true);
//        System.out.println(tableField.delete(map));
//
////        System.out.println(tableField.selectAll(map));
//        String sql = tableField.getRunSql();
//        System.out.println(sql);
//        DBTableField tableField2 = new DBTableField(db,"TABLE2");
//
//        String cnfSelectSql = "SELECT * FROM TABLE1 WHERE FLAG='0' ORDER BY FIELD01 ";
//        Map sqlMap;
//        Map finalMap= new LinkedHashMap();
//        String code;
//        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(db, "");
//        Map dataMap = null;
//        //对获取的数据进行分页查询
//
//        Map fieldMap = new HashMap();
//        fieldMap.put("FIELD01","FIELD04");
//        fieldMap.put("FIELD02","FIELD05");
//        fieldMap.put("FIELD03","FIELD06");
//        if (dbFileUtil.loadDbData(cnfSelectSql)) {
//            while (dbFileUtil.hasNext()) {
//                dataMap = dbFileUtil.next();
//
//                Map sourceMap=new HashMap();
//
//                sourceMap.putAll(dataMap);
//
//                System.out.println("dataMap:"+dataMap);
////                String field01= String.valueOf(dataMap.get("FIELD01"));
//                System.out.println(BasicMapUtil.transferMap(dataMap,fieldMap));
//
//                System.out.println(dataMap);
//
//                if (tableField2.insert(dataMap)){
//                    sourceMap.put("FLAG","1");
//                    sourceMap.put("FIELD01",sourceMap.get("FIELD01"));
//                    System.out.println(sourceMap);
//                    System.out.println(tableField.update(sourceMap));
//                }
//
//            }
//        }
////        sqlMap=db.ExecuteSelectAllSQL("select * from users");
////        System.out.println(sqlMap.size());
////        System.out.println(sqlMap);
//        /*for (int i = ChickenRabbit.java; i < sqlMap.size(); i++) {
//            tmpMap= (Map) sqlMap.get(String.valueOf(i));
//            finalMap.put(String.valueOf(i),tmpMap.get("CODE"));
//            code= (String) finalMap.get(String.valueOf(i));
//        }
//        System.out.println(finalMap);
//        System.out.println(finalMap.size());*/
//    }

    public static void main(String[] args) throws UnsupportedEncodingException {
        InitDBConn.init();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(InitDBConn.class.getName());


        List<Map<String, String>> list = dbTran.ExecuteSelectAllSQL2List("select AJ_CODE,JNXX_NO,PAGE_NO,FILE_SIZE,FILE_NAME from loan_main_file where aj_code='2024000358500005' order by aj_code,jnxx_no,PAGE_NO");
        Map<String, String> md5Map = new HashMap<>();

        for (Map<String, String> tempMap : list) {
            String ajCode = String.valueOf(tempMap.get("AJ_CODE"));

            String jnxxNo = String.valueOf(tempMap.get("JNXX_NO"));
            String fileName = String.valueOf(tempMap.get("FILE_NAME"));
            String pageNo = String.valueOf(tempMap.get("PAGE_NO"));
            String fileSize = String.valueOf(tempMap.get("FILE_SIZE"));
            String filePathName = getAjxxJnxxPath(dbTran, ajCode, jnxxNo, fileName);

            filePathName = BasicFileUtil.getMakeFilePath("H:\\project\\lngzgjj\\hardcdl\\batch",filePathName);
            System.out.println("filePathName = " + filePathName);

            //filePathName = BasicFileUtil.getMakeFilePath((String) map.get("DEVICE_PATH"), filePathName);
            if (BasicFileUtil.isExistFile(filePathName) && BasicFileUtil.getFileSize(filePathName) > 0) {
                String md5 = getFileMD5Checksum(new File(filePathName));
                md5Map.put(fileName, md5);
            }
        }
        Set<String> sets = findDuplicatesAfterFirst(md5Map);
        System.out.println("重复文件列表sets = " + sets);
        docClient client = new docClient();
        if (client.connectServer("127.0.0.1", 2133, "libo", "888888")) {
            System.out.println("链接文档成功");
            /*for (String s : sets) {
                Map<String, String> map = dbTran.getSelectSQLFieldMap("select aj_code,jnxx_no,page_no from loan_main_file where file_name='" + s + "'");
                System.out.println("map = " + map);
                if (client.openDocument(map.get("AJ_CODE"), map.get("JNXX_NO"), 0)) {
                    System.out.println("打开文档成功");

                    int i = Integer.parseInt(map.get("PAGE_NO"));
                    System.out.println("i = " + i);
                    if (client.deleteFile(i)) {
                        System.out.println("删除文档成功");
                    } else {
                        System.out.println(new String(client.getMessage().getBytes(), "utf-8"));
                    }
                    client.closeDocument();
                }


            }*/
            if (client.openDocument("2024000358500005","8806", 0)) {
                System.out.println("打开文档成功");

                if (client.deleteFile(1)) {
                    System.out.println("删除文档成功");
                } else {
                    System.out.println(new String(client.getMessage().getBytes(), "utf-8"));
                }
                client.closeDocument();
            }
            client.disConnectServer();
        }


//
//        System.out.println("db.getFirstSQLFieldValue(\"select * from users\") = " + db.getFirstSQLFieldValue("select * from users"));
//
//
//        String passWd = BasicHmacMd5.HMAC_MD5(String.valueOf(1300), "888888");
//
//
//        System.out.println("passWd = " + passWd);
//
//
//
//        System.out.println(BasicHmacMd5.byteArrayToHexString("F8873D7F4756F72EA933B1804F13279C".getBytes(StandardCharsets.UTF_8)));

    }

    /**
     * @param dbTran   数据库链接
     * @param ajCode   档案编号
     * @param jnxxNo   目录编号
     * @param fileName 文件名
     * @return 档案目录下实际文件路径
     */
    public static String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        return BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
    }

    /**
     * 校验文件MD5值
     *
     * @param file 文件file对象
     * @return 文件MD5值
     */
    public static String getFileMD5Checksum(File file) {
        StringBuilder sb = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }

            fis.close();
            byte[] md5Bytes = md.digest();
            sb = new StringBuilder();
            for (byte md5Byte : md5Bytes) {
                sb.append(Integer.toString((md5Byte & 0xff) + 0x100, 16).substring(1));
            }
        } catch (NoSuchAlgorithmException | IOException e) {
            System.out.println("校验文件MD5值出错：    " + e);
        }

        if (sb != null) {
            return sb.toString();
        }
        return null;
    }


    /**
     * 找到Map中除第一个值出现外的所有重复值对应的键
     *
     * @param map 输入的Map
     * @return 重复值对应的非首次出现的键集合
     */
    public static Set<String> findDuplicatesAfterFirst(Map<String, String> map) {
        Map<String, String> firstOccurrence = new HashMap<>();
        Set<String> duplicates = new HashSet<>();

        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (firstOccurrence.containsKey(value)) {
                // 如果值已经存在，说明是重复的，并且不是第一次出现
                duplicates.add(key);
            } else {
                // 第一次出现，记录下来
                firstOccurrence.put(value, key);
            }
        }

        return duplicates;
    }

}
