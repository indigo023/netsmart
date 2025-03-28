import database.DBExecuteTranMgr;
import database.DBconnectionMgr;

import java.util.List;
import java.util.Map;

public class test {

    public static boolean init() {
        DBconnectionMgr.setUserName("gbxt");//用户名
        DBconnectionMgr.setPassword("gbxt");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@localhost:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }

    public static void main(String[] args) {
        init();
        System.out.println(111);
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr();
        String selSql = "select name,id,username from users";


        List<Map<String,Object>> sqlList = dbExecuteTranMgr.ExecuteSelectAllSQL2List("select c.hand_date, c.COMPLETE, c.total, d.chushi\n" +
                "  FROM (SELECT A.AJ_DATE AS HAND_DATE, B.COMPLETE, A.TOTAL\n" +
                "          FROM (SELECT AJ_DATE, SUM(DATA_COUNT) TOTAL\n" +
                "                  FROM BASIC_HOME_CALENDAR\n" +
                "                 WHERE AJ_DATE >= '20220308'\n" +
                "                   AND AJ_DATE <= '20220406'\n" +
                "                   AND FLAG >= 0\n" +
                "                   AND AJ_SCANBRANCH IN\n" +
                "                       (SELECT CODE\n" +
                "                          FROM USERS_BRANCHS, BASIC_BRANCH_INFO\n" +
                "                         WHERE USER_ID =\n" +
                "                               (select id\n" +
                "                                  from users\n" +
                "                                 where name = 'libo')\n" +
                "                           AND USERS_BRANCHS.BRANCH_ID = BASIC_BRANCH_INFO.ID)\n" +
                "                 GROUP BY AJ_DATE) A\n" +
                "          LEFT JOIN (SELECT AJ_DATE, SUM(DATA_COUNT) COMPLETE\n" +
                "                      FROM BASIC_HOME_CALENDAR\n" +
                "                     WHERE FLAG >= 10\n" +
                "                      AND  AJ_DATE >= '20220308'\n" +
                "                 AND   AJ_DATE <= '20220406'\n" +
                "                       AND AJ_SCANBRANCH IN\n" +
                "                           (SELECT CODE\n" +
                "                              FROM USERS_BRANCHS, BASIC_BRANCH_INFO\n" +
                "                             WHERE USER_ID =\n" +
                "                                   (select id\n" +
                "                                      from users\n" +
                "                                     where name = 'libo')\n" +
                "                               AND USERS_BRANCHS.BRANCH_ID =\n" +
                "                                   BASIC_BRANCH_INFO.ID)\n" +
                "                     GROUP BY AJ_DATE) B\n" +
                "            ON A.AJ_DATE = B.AJ_DATE) c\n" +
                "  LEFT JOIN (SELECT AJ_DATE, SUM(DATA_COUNT) CHUSHI\n" +
                "               FROM BASIC_HOME_CALENDAR\n" +
                "              WHERE FLAG = 0\n" +
                "                AND AJ_DATE >= '20220308'\n" +
                "                   AND AJ_DATE <= '20220406'\n" +
                "                AND AJ_SCANBRANCH IN\n" +
                "                    (SELECT CODE\n" +
                "                       FROM USERS_BRANCHS, BASIC_BRANCH_INFO\n" +
                "                      WHERE USER_ID =\n" +
                "                            (select id from users where name = 'libo')\n" +
                "                        AND USERS_BRANCHS.BRANCH_ID = BASIC_BRANCH_INFO.ID)\n" +
                "              GROUP BY AJ_DATE) d\n" +
                "    ON C.hand_date = D.AJ_DATE\n");
        System.out.println(sqlList);




    }
}