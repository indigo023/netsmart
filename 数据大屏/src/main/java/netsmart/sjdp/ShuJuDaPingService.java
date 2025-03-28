package netsmart.sjdp;

import basic.BasicDbUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.DBconnectionMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.docServerConfig;

import java.io.File;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class ShuJuDaPingService {

    public static void main(String[] args) {

        //数据库类型
        BasicDbUtil.setDbType("ORACLE"); // SQLSERVER或SYBASE或ORACLE或DB2

//oracle示例
        DBconnectionMgr.setUserName("guanbiao");
        DBconnectionMgr.setPassword("guanbiao");
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");

        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");
//初始化连接数
        DBconnectionMgr.setConnectionNumber(1);
//最大空闲数
        DBconnectionMgr.setMaxIdelNumber(10);

        if (DBconnectionMgr.initConnection())
            System.out.println("连接数据库 success");
        else
            System.out.println("连接数据库 error");
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
//        System.out.println(tranMgr.ExecuteSelectAllSQL2List("select aj_scanman name,count(1) count from loan_main_ajxx group by aj_scanman"));

//        List<Map> list = tranMgr.ExecuteSelectAllSQL2List("select id,code,name from SHU_JU_DA_PING order by ID");
//        String id;
//        String code;
//        String name;
//        for (Map<String, String> map : list
//        ) {
//            id = map.get("ID");
//            code = map.get("CODE");
//            name = map.get("NAME");
//
//            System.out.println("开始" + name);
//            String res = BasicInterfaceUtil.RunMethodReturnString(ShuJuDaPingService.class.getName(), code, null);
//            if (BasicStringUtil.isNotNullString(res)) {
//                if (tranMgr.ExecuteUpdateOnlyoneSQL("update SHU_JU_DA_PING set value ='" + res + "' where id ='" + id + "' and code='" + code + "'")) {
//                    System.out.println("success！");
//                }
//            }
//            System.out.println(res);
//        }
        System.out.println(getTiQuCunChu());
        //System.out.println(getFolderSize(new File("H:\\安装文件"))/1024/1024/1024+"G");

    }

    /**
     * 获取归集下缴存，启封，封存，单位开户业务类型档案数量
     *
     * @return
     */
    public static String getGuiJiXiaoLei() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        List<Map> list = tranMgr.ExecuteSelectAllSQL2List("select b.name, a.count" +
                "  from (select aj_type, count(1) count from loan_main_ajxx group by aj_type) a," +
                "       basic_doc_info b" +
                " where a.aj_type = b.code" +
                "   and (b.name like '%缴存%' or b.name like '%封存%' or b.name like '%启封%' or" +
                "       b.name like '%单位开户%')");
        String name;
        int JCcount = 0;
        int FCcount = 0;
        int QFcount = 0;
        int DWKHcount = 0;
        Map resMap = new HashMap();
        for (Map<String, String> map :
                list) {
            name = map.get("NAME");// 类型代码
            if (name.contains("缴存")) {
                JCcount += Integer.parseInt(map.get("COUNT"));
            }
            if (name.contains("封存")) {
                FCcount += Integer.parseInt(map.get("COUNT"));
            }
            if (name.contains("启封")) {
                QFcount += Integer.parseInt(map.get("COUNT"));
            }
            if (name.contains("单位开户")) {
                DWKHcount += Integer.parseInt(map.get("COUNT"));
            }
        }
        resMap.put("缴存", JCcount);
        resMap.put("封存", FCcount);
        resMap.put("启封", QFcount);
        resMap.put("单位开户", DWKHcount);

        return String.valueOf(resMap);
    }

    /**
     * 档案大类档案数量统计，需要在basic_doc_info表中针对每个业务类别配置DOC_MEMO,DOC_DESC两个字段，如贷款类型，DOC_MEMO='DK',DOC_DESC='贷款';
     *
     * @return
     */
    public static String getDaLeiAj() {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
        List<Map> sqlList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT DOC_MEMO,DOC_DESC FROM BASIC_DOC_INFO WHERE DOC_DESC IS NOT NULL ORDER BY DOC_MEMO");
        Map resMap = new HashMap();
        String docMemo = "";
        String docDesc = "";
        String count = "";
        for (Map map : sqlList) {
            docMemo = (String) map.get("DOC_MEMO");// 类型代码
            docDesc = (String) map.get("DOC_DESC");// 类型描述
            count = dbTranMgr.getFirstSQLFieldValue("SELECT COUNT(1) COUNT FROM LOAN_MAIN_AJXX WHERE AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE DOC_MEMO='" + docMemo + "') ");
            if (BasicStringUtil.isNullString(count)) {
                count = "0";
            }
            resMap.put(docDesc, count);
        }
        return String.valueOf(resMap);
    }

    /**
     * 获取网厅档案数量按管理部区分
     *
     * @return
     */
    public String getWtGuanLiBuAj() {
        cnfDBExecuteTranMgr tranMgr = new cnfDBExecuteTranMgr("wt");
        Map map = tranMgr.ExecuteSelectAllSQL("select b.name,a.count from(select aj_branch,count(1) count from loan_main_ajxx  group by aj_branch) a, basic_branch_info b where a.aj_branch=b.code");
        Map<String, Integer> resMap = new HashMap<>();
        for (int i = 1; i < map.size(); i++) {
            Map<String, String> tmpMap;
            tmpMap = (Map<String, String>) map.get(String.valueOf(i));
            resMap.put(tmpMap.get("NAME"), Integer.valueOf(tmpMap.get("COUNT")));
        }
        return String.valueOf(resMap);
    }

    /**
     * 获取数字化加工档案数量
     *
     * @return
     */
    public static String getShuZiHua() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int count = tranMgr.getRowCount("select count(1) from loan_main_ajxx where aj_scanman='批量导入'");
        if (count < 0) {
            count = 0;
        }
        return String.valueOf(count);
    }

    /**
     * 获取剩余存储空间大小，单位为GB
     *
     * @return
     */
    public static String getShengYuCunChu() {
        String batchPath = "";
        batchPath = docServerConfig.getConfigString("destPath");
        long freeSpace = 0;
        if (BasicFileUtil.isExistFolder(batchPath)) {
            File folder = new File(batchPath);
            freeSpace = folder.getFreeSpace();
            System.out.println("Folder size: " + freeSpace + " bytes");
        } else {
            System.out.println("1000-batch文件路径不存在！");
        }
        return freeSpace / 1024L / 1024L / 1024L + "G";
    }

    /**
     * 获取提取档案占用存储空间大小，单位为GB
     *
     * @return
     */
    public static String getTiQuCunChu() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(tranMgr);
        String ajxxJnxxPath;
        long guiJi = 0;
        String selSql = "SELECT AJ_CODE,JNXX_NO FROM  WHERE AJ_TYPE IN(select CODE from basic_doc_info where doc_memo='TQ')";
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(tranMgr, ShuJuDaPingService.class.getName());
        Map<String, String> map;
        long size = 0;

        int i = 0;
        if (dbFileUtil.loadDbData(selSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                map = dbFileUtil.next();
                //这个可以获取到目录所在的位置。
                ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(map.get("AJ_CODE"), map.get("JNXX_NO"));
                if (BasicFileUtil.isExistFolder(ajxxJnxxPath)) {
                    File folder = new File(ajxxJnxxPath);
                    size = getFolderSize(folder);
                    guiJi += size;

                }
            }

        }

        return guiJi / 1024L / 1024L / 1024L + "G";
    }

    /**
     * 获取归集档案占用存储空间大小，单位为GB
     *
     * @return
     */
    public static String getGuiJiCunChu() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(tranMgr);
        String ajxxJnxxPath;
        long guiJi = 0;
        String selSql = "SELECT AJ_CODE,JNXX_NO FROM  WHERE AJ_TYPE IN(select CODE from basic_doc_info where doc_memo='GJ')";
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(tranMgr, ShuJuDaPingService.class.getName());
        Map<String, String> map;
        long size = 0;

        int i = 0;
        if (dbFileUtil.loadDbData(selSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                map = dbFileUtil.next();
                //这个可以获取到目录所在的位置。
                ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(map.get("AJ_CODE"), map.get("JNXX_NO"));
                if (BasicFileUtil.isExistFolder(ajxxJnxxPath)) {
                    File folder = new File(ajxxJnxxPath);
                    size = getFolderSize(folder);
                    guiJi += size;

                }
            }

        }
        return guiJi / 1024L / 1024L / 1024L + "G";
    }

    /**
     * 获取存储空间大小，单位为GB,排除了存储盘下其他文件大小，即batch路径已使用空间加磁盘剩余空间
     *
     * @return
     */
    public static String getCunChu() {
        Map spaceMap = new HashMap();
        String batchPath = "";
        batchPath = docServerConfig.getConfigString("destPath");
        long size = 0;
        long freeSpace = 0;
        long totalSpace = 0;
        long usedSpace = 0;
        if (BasicFileUtil.isExistFolder(batchPath)) {
            File folder = new File(batchPath);
            size = getFolderSize(folder);
            freeSpace = folder.getFreeSpace();
            totalSpace = size + folder.getFreeSpace();
            usedSpace = size;
            System.out.println("Folder size: " + size + " bytes");
            //存储路径下所有文件大小
            spaceMap.put("SPACE_TOTAL", totalSpace / 1024L / 1024L / 1024L + "G");
            spaceMap.put("SPACE_FREE", freeSpace / 1024L / 1024L / 1024L + "G");
            spaceMap.put("SPACE_USED", usedSpace / 1024L / 1024L / 1024L + "G");
            spaceMap.put("SPACE_PATH", batchPath);
        } else {
            System.out.println("1000-batch文件路径不存在！");
        }
        return totalSpace / 1024L / 1024L / 1024L + "G";
    }

    /**
     * 递归地遍历文件夹中的文件和子文件夹，并计算它们的大小。
     * 如果遍历到的是文件夹，则递归调用getFolderSize()方法；如果遍历到的是文件，则直接获取文件大小。
     * 最后，getFolderSize()方法返回文件夹的总大小。
     *
     * @param folder
     * @return
     */
    public static long getFolderSize(File folder) {
        long size = 0;
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    size += getFolderSize(file);
                }
            }
        } else {
            size = folder.length();
        }
        return size;
    }

    /**
     * 获取档案借阅次数
     *
     * @return
     */
    public static String getAjJieYue() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        List<Map> list = tranMgr.ExecuteSelectAllSQL2List("select AJ_CODE,count(1) count from DOC_BORROW_AJXX  group by AJ_CODE");
        String ajCode;
        String count;
        Map resMap = new HashMap();
        for (Map<String, String> map :
                list) {
            ajCode = map.get("AJ_CODE");
            count = map.get("COUNT");
            resMap.put(ajCode, count);
        }
        return String.valueOf(resMap);
    }

    /**
     * 纸质归档档案数量
     *
     * @return
     */
    public static String getZhiZhiAj() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int count = tranMgr.getRowCount("select count(1) from loan_main_ajxx where aj_type in(select code from basic_doc_info where IS_HAVE_PAPER='1')");
        if (count < 0) {
            count = 0;
        }
        return String.valueOf(count);
    }

    /**
     * 电子归档档案数量
     *
     * @return
     */
    public static String getDianZiAj() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int count = tranMgr.getRowCount("select count(1) from loan_main_ajxx where aj_type in(select code from basic_doc_info where IS_HAVE_PAPER='0')");
        if (count < 0) {
            count = 0;
        }
        return String.valueOf(count);
    }

    /**
     * 当月每天新增档案数量
     *
     * @return
     */
    public static String getAjByMonthDay() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        List<Map> list = tranMgr.ExecuteSelectAllSQL2List("select to_char(create_time,'YYYYMMDD')day,count(1)count from loan_main_ajxx where to_char(create_time,'YYYYMM') like to_char(sysdate,'YYYYMM') group by to_char(create_time,'YYYYMMDD')");
        String day;
        String count;
        Map resMap = new HashMap();
        for (Map<String, String> map :
                list) {
            day = map.get("DAY");
            count = map.get("COUNT");
            resMap.put(day, count);
        }
        return String.valueOf(resMap);
    }

    /**
     * 获取四性检测档案数量
     *
     * @return
     */
    public static String getSiXing() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int count = tranMgr.getRowCount("select count(1) from loan_main_ajxx where sxjc_flag='1'");
        if (count < 0) {
            count = 0;
        }
        return String.valueOf(count);
    }

    /**
     * 档案大类档案统计，需要在basic_doc_info表中针对每个业务类别配置DOC_MEMO,DOC_DESC两个字段，如贷款类型，DOC_MEMO='DK',DOC_DESC='贷款';
     *
     * @return
     */
    public static String getAjDaLei() {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
        List<Map> sqlList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT DISTINCT DOC_MEMO,DOC_DESC FROM BASIC_DOC_INFO WHERE DOC_DESC IS NOT NULL ORDER BY DOC_MEMO");

        Map resMap = new HashMap();
        String docMemo = "";
        String docDesc = "";
        String count = "";
        double num = 0; // 数值
        double total = 0; // 总数
        DecimalFormat df = new DecimalFormat("0.00%"); // 创建DecimalFormat对象，保留两位小数
        for (Map map : sqlList) {
            docMemo = (String) map.get("DOC_MEMO");// 类型代码
            count = dbTranMgr.getFirstSQLFieldValue("SELECT COUNT(1) COUNT FROM LOAN_MAIN_AJXX WHERE AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE DOC_MEMO='" + docMemo + "') ");
            if (BasicStringUtil.isNullString(count)) {
                count = "0";
            }
            total = total + Double.parseDouble(count);
        }
        for (Map map : sqlList) {
            docMemo = (String) map.get("DOC_MEMO");// 类型代码
            docDesc = (String) map.get("DOC_DESC");// 类型描述

            count = dbTranMgr.getFirstSQLFieldValue("SELECT COUNT(1) COUNT FROM LOAN_MAIN_AJXX WHERE AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE DOC_MEMO='" + docMemo + "') ");
            if (BasicStringUtil.isNullString(count)) {
                count = "0";
            }
            num = Double.parseDouble(count);
            double percent = num / total; // 计算百分比
            resMap.put(docDesc, df.format(percent));

        }
        return String.valueOf(resMap);

    }

    /**
     * 按业务小类统计档案数量，计算百分比
     *
     * @return
     */
    public static String getAjXiaoLei() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        List<Map> list = tranMgr.ExecuteSelectAllSQL2List("select b.name,a.count from (select aj_type,count(1) count from loan_main_ajxx group by aj_type)a , basic_doc_info b where a.aj_type=b.code");
        double num = 0; // 数值
        double total = 0; // 总数
        DecimalFormat df = new DecimalFormat("0.00%"); // 创建DecimalFormat对象，保留两位小数
        String name;
        Map resMap = new HashMap();
        for (Map<String, String> map :
                list) {
            num = Double.parseDouble(map.get("COUNT"));
            total = total + num;
        }
        for (Map<String, String> map :
                list) {
            name = map.get("NAME");
            num = Double.parseDouble(map.get("COUNT"));
            double percent = num / total; // 计算百分比
            resMap.put(name, df.format(percent));

        }
        return String.valueOf(resMap);
    }

    /**
     * 获取存量数字化档案占所有档案比例,存量档案aj_scanman为“批量导入”
     *
     * @return
     */
    public static String getCunLiangBaiFenBi() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        List<Map> list = tranMgr.ExecuteSelectAllSQL2List("select aj_scanman name,count(1) count from loan_main_ajxx group by aj_scanman");
        double num = 0; // 数值
        double total = 0; // 总数
        String name;
        String count;
        for (Map<String, String> map :
                list) {
            name = map.get("NAME");
            count = map.get("COUNT");
            if ("批量导入".equals(name)) {
                num = Double.parseDouble(count);
            }
            total = total + Double.parseDouble(count);

        }
        double percent = num / total; // 计算百分比
        DecimalFormat df = new DecimalFormat("0.00%"); // 创建DecimalFormat对象，保留两位小数
        return df.format(percent);
    }

    /**
     * 获取柜面当天档案数量按管理部区分
     *
     * @return
     */
    public static String getGuiMianDangTian() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        Map map = tranMgr.ExecuteSelectAllSQL("select b.name,a.count from(select aj_branch,count(1) count from loan_main_ajxx where TO_CHAR(CREATE_TIME, 'YYYYMMDD') = TO_CHAR(SYSDATE, 'YYYYMMDD')  and aj_scanman not in ('wt','wx','app') group by aj_branch) a, basic_branch_info b where a.aj_branch=b.code");
        Map<String, Integer> resMap = new HashMap<>();
        for (int i = 1; i < map.size(); i++) {
            Map<String, String> tmpMap;
            tmpMap = (Map<String, String>) map.get(String.valueOf(i));
            resMap.put(tmpMap.get("NAME"), Integer.valueOf(tmpMap.get("COUNT")));
        }
        return String.valueOf(resMap);
    }


    /**
     * 获取网厅档案当天实时增长数量，将网厅数据库作为配置数据库查询
     *
     * @return
     */
    public static String getWangTingDangTian() {
        cnfDBExecuteTranMgr tranMgr = new cnfDBExecuteTranMgr("wt");
        int count = tranMgr.getRowCount("select count(1) from loan_main_ajxx where TO_CHAR(CREATE_TIME, 'YYYYMMDD') = TO_CHAR(SYSDATE, 'YYYYMMDD') ");
        if (count < 0) {
            count = 0;
        }
        return String.valueOf(count);
    }

    /**
     * 获取已入库档案数量
     *
     * @return
     */
    public static String getRuKu() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int count = tranMgr.getRowCount("select count(1) from loan_main_ajxx where flag<=(select id from LOAN_MAIN_FLOWNODE where name ='档案装盒')");
        if (count < 0) {
            count = 0;
        }
        return String.valueOf(count);
    }


    /**
     * 获取待移交档案数量
     *
     * @return
     */
    public static String getDaiYiJiao() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int count = tranMgr.getRowCount("select count(1) from loan_main_ajxx where aj_type in (select code from basic_doc_info where IS_HAVE_PAPER='1') and flag>=0 and flag<(select id from LOAN_MAIN_FLOWNODE where name ='档案装盒')");
        if (count < 0) {
            count = 0;
        }
        return String.valueOf(count);
    }

    /**
     * 获取用户数量
     *
     * @return
     */
    public static String getUserNum() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int userCount = tranMgr.getRowCount("SELECT count(1) FROM USERS");
        if (userCount < 0) {
            userCount = 0;
        }
        return String.valueOf(userCount);
    }

    /**
     * 获取库房档案室和档案架的数量
     *
     * @return
     */
    public static String getDASDAJNum() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int dasCount = tranMgr.getRowCount("SELECT count(1) FROM BASIC_ROOM_INFO WHERE LEVELS='1'");
        if (dasCount < 0) {
            dasCount = 0;
        }
        int dajCount = tranMgr.getRowCount("SELECT count(1) FROM BASIC_ROOM_INFO WHERE LEVELS='2'");
        if (dajCount < 0) {
            dajCount = 0;
        }
        Map tmpMap = new HashMap();
        tmpMap.put("档案室", dasCount);
        tmpMap.put("档案架", dajCount);

        return String.valueOf(tmpMap);
    }

    /**
     * 获取档案总量
     *
     * @return
     */
    public static String getAjxxNum() {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        int ajxxCount = tranMgr.getRowCount("SELECT count(1) FROM LOAN_MAIN_AJXX");
        if (ajxxCount < 0) {
            ajxxCount = 0;
        }
        return String.valueOf(ajxxCount);
    }

    public static int daysBetween(Date start, Date end) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            start = sdf.parse(sdf.format(start));
            end = sdf.parse(sdf.format(end));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(start);
        long startTime = cal.getTimeInMillis();
        cal.setTime(end);
        long endTime = cal.getTimeInMillis();
        long betweenDays = (endTime - startTime) / (1000 * 3600 * 24);
        return Integer.parseInt(String.valueOf(betweenDays));
    }
}
