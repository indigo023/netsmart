package UserMgr;

import basic.BasicDateUtil;
import basic.BasicHmacMd5;
import basic.BasicListMap;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBconnectionMgr;
import database.DbObjectUtil;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.TreeMap;

public class UserMgrProcedure {
    static final Logger _$1 = Logger.getLogger("UserMgr.UserMgrProcedure");

    public static final Map userRightMap = new TreeMap();

    public static final Map userGroupRightMap = new TreeMap();

    private static String _$1(String paramString1, String paramString2) {
        String str = null;
        Map map = null;
        if (!BasicStringUtil.isNullString(paramString1) && !BasicStringUtil.isNullString(paramString2))
            if ((map = (Map)userRightMap.get(paramString1)) != null)
                str = (String)map.get(paramString2);
        return str;
    }

    private static void _$1(String paramString1, String paramString2, boolean paramBoolean) {
        Object object = null;
        Map map = null;
        if (!BasicStringUtil.isNullString(paramString1) && !BasicStringUtil.isNullString(paramString2)) {
            if ((map = (Map)userRightMap.get(paramString1)) == null)
                map = new TreeMap();
            if (paramBoolean) {
                map.put(paramString2, "true");
            } else {
                map.put(paramString2, "false");
            }
            userRightMap.put(paramString1, map);
        }
    }

    public static int AddUserProcedure(User paramUser) {
        Connection connection = null;
        CallableStatement callableStatement = null;
        try {
            if ((connection = DBconnectionMgr.getConnection()) == null)
                return 101;
            (callableStatement = connection.prepareCall("{? = call PRO_ADD_USER(?,?,?,?,?,?)}")).registerOutParameter(1, 4);
            callableStatement.registerOutParameter(7, 4);
            callableStatement.setString(2, paramUser.strUserName);
            callableStatement.setString(3, paramUser.strUserBranchNo);
            callableStatement.setString(4, paramUser.strUserComment);
            callableStatement.setString(5, paramUser.strUserPassword);
            callableStatement.setTimestamp(6, BasicDateUtil.getSqlTimestampFromString(paramUser.strUserExpireDate));
            callableStatement.execute();
            if (!connection.getAutoCommit()) {
                connection.commit();
                connection.setAutoCommit(true);
            }
            int i = callableStatement.getInt(7);
            callableStatement.close();
            callableStatement = null;
            return i;
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
            } catch (Exception exception1) {
                _$1.error("数据库回滚异常！" + exception1.getMessage());
            }
            return 100;
        } finally {
            if (connection != null) {
                DBconnectionMgr.returnValidConnect(connection);
                connection = null;
            }
            DbObjectUtil.close(callableStatement);
            callableStatement = null;
        }
    }

    public static int ResetUserPasswordProcedure(String paramString1, String paramString2) {
        Connection connection = null;
        CallableStatement callableStatement = null;
        try {
            if ((connection = DBconnectionMgr.getConnection()) == null)
                return 101;
            (callableStatement = connection.prepareCall("{? = call PRO_CHANGE_PASSWORD2(?,?,?)}")).registerOutParameter(1, 4);
            callableStatement.registerOutParameter(4, 4);
            callableStatement.setString(2, paramString1);
            callableStatement.setString(3, paramString2);
            callableStatement.execute();
            if (!connection.getAutoCommit()) {
                connection.commit();
                connection.setAutoCommit(true);
            }
            int i = callableStatement.getInt(4);
            callableStatement.close();
            callableStatement = null;
            return i;
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
            } catch (Exception exception1) {
                _$1.error("数据库回滚异常！" + exception1.getMessage());
            }
            return 100;
        } finally {
            if (connection != null) {
                DBconnectionMgr.returnValidConnect(connection);
                connection = null;
            }
            DbObjectUtil.close(callableStatement);
            callableStatement = null;
        }
    }

    public static int AddUserToGroupProcedure(String paramString1, String paramString2) {
        Connection connection = null;
        CallableStatement callableStatement = null;
        try {
            if ((connection = DBconnectionMgr.getConnection()) == null)
                return 101;
            (callableStatement = connection.prepareCall("{? = call PRO_ADD_USER_TO_GROUP(?,?,?)}")).registerOutParameter(1, 4);
            callableStatement.registerOutParameter(4, 4);
            callableStatement.setString(2, paramString1);
            callableStatement.setString(3, paramString2);
            callableStatement.execute();
            if (!connection.getAutoCommit()) {
                connection.commit();
                connection.setAutoCommit(true);
            }
            int i = callableStatement.getInt(4);
            callableStatement.close();
            callableStatement = null;
            return i;
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
            } catch (Exception exception1) {
                _$1.error("数据库回滚异常！" + exception1.getMessage());
            }
            return 100;
        } finally {
            if (connection != null) {
                DBconnectionMgr.returnValidConnect(connection);
                connection = null;
            }
            DbObjectUtil.close(callableStatement);
            callableStatement = null;
        }
    }

    public static boolean UserHaveRightProcedure(String paramString1, String paramString2) {
        Connection connection = null;
        CallableStatement callableStatement = null;
        if (BasicStringUtil.isNullString(paramString2))
            return true;
        if (UserLoginRight.isUserHaveRight(paramString1, paramString2))
            return UserLoginRight.getUserRight(paramString1, paramString2);
        try {
            if ((connection = DBconnectionMgr.getConnection()) == null)
                return false;
            (callableStatement = connection.prepareCall("{? = call PRO_VERIFY_USER_RIGHT(?,?,?,?)}")).registerOutParameter(1, 4);
            callableStatement.registerOutParameter(5, 4);
            callableStatement.setString(2, paramString2);
            callableStatement.setString(3, paramString1);
            callableStatement.setInt(4, 1);
            callableStatement.execute();
            if (!connection.getAutoCommit()) {
                connection.commit();
                connection.setAutoCommit(true);
            }
            int i = callableStatement.getInt(5);
            callableStatement.close();
            callableStatement = null;
            UserLoginRight.putHaveRight(paramString1, paramString2, (i == 0));
            return (i == 0);
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
            } catch (Exception exception1) {
                _$1.error("数据库回滚异常！" + exception1.getMessage());
            }
            return false;
        } finally {
            if (connection != null) {
                DBconnectionMgr.returnValidConnect(connection);
                connection = null;
            }
            DbObjectUtil.close(callableStatement);
            callableStatement = null;
        }
    }

    public static boolean UserHaveManyRightProcedure(String paramString1, String paramString2) {
        boolean bool = false;
        String str = null;
        if (BasicStringUtil.isNullString(paramString2))
            return true;
        StringTokenizer stringTokenizer = new StringTokenizer(paramString2, "|");
        while (stringTokenizer.hasMoreTokens()) {
            str = stringTokenizer.nextToken();
            bool = (!bool && !UserHaveRightProcedure(paramString1, str)) ? false : true;
        }
        return bool;
    }

    public static boolean UserHaveInGroupProcedure(String paramString1, String paramString2) {
        String str1 = null;
        String str2;
        if (BasicStringUtil.isNotNullString(str2 = systemConfigMgr.getConfigString("mysql_groups"))) {
            str1 = "Select GROUPS.NAME GroupName from GROUPS_USERS," + str2 + ",USERS where USERS.NAME = '" + paramString1;
            str1 = String.valueOf(str1) + "' and USERS.ID = GROUPS_USERS.USER_ID and GROUPS_USERS.GROUP_ID = " + str2 + ".ID";
            str1 = String.valueOf(str1) + " and " + str2 + ".NAME='" + paramString2 + "'";
        } else {
            str1 = "Select GROUPS.NAME GroupName from GROUPS_USERS,GROUPS,USERS where USERS.NAME = '" + paramString1;
            str1 = String.valueOf(str1) + "' and USERS.ID = GROUPS_USERS.USER_ID and GROUPS_USERS.GROUP_ID = GROUPS.ID";
            str1 = String.valueOf(str1) + " and GROUPS.NAME='" + paramString2 + "'";
        }
        if (DBExecuteMgr.getRowCount(str1) == 1)
            return true;
        return false;
    }

    public static boolean GroupHaveResourceProcedure(String paramString1, String paramString2) {
        String str1 = null;
        String str2;
        if (BasicStringUtil.isNotNullString(str2 = systemConfigMgr.getConfigString("mysql_groups"))) {
            str1 = "Select RESOURCES.NAME from RESOURCES,RESOURCES_GROUPS," + str2 + " WHERE RESOURCES_GROUPS.GROUP_ID = " + str2 + ".ID AND RESOURCES_GROUPS.RESOURCE_ID = RESOURCES.ID AND " + str2 + ".NAME = '" + paramString1;
            str1 = String.valueOf(str1) + "' and RESOURCES.NAME='" + paramString2 + "'";
        } else {
            str1 = "Select RESOURCES.NAME from RESOURCES,RESOURCES_GROUPS,GROUPS WHERE RESOURCES_GROUPS.GROUP_ID = GROUPS.ID AND RESOURCES_GROUPS.RESOURCE_ID = RESOURCES.ID AND GROUPS.NAME = '" + paramString1;
            str1 = String.valueOf(str1) + "' and RESOURCES.NAME='" + paramString2 + "'";
        }
        if (DBExecuteMgr.getRowCount(str1) == 1)
            return true;
        return false;
    }

    public static int AddResourceToGroupProcedure(String paramString1, String paramString2) {
        String str = null;
        byte b = 101;
        try {
            if (BasicStringUtil.isNotNullString(paramString1, paramString2)) {
                b = 102;
                if (BasicStringUtil.isNotNullString(paramString2, paramString1))
                    if (DBExecuteMgr.ExecuteUpdateSQL(str = "INSERT INTO RESOURCES_GROUPS VALUES('" + paramString2 + "','" + paramString1 + "',1)") == 1)
                        return b = 0;
            }
            return b;
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            return 100;
        }
    }

    public static String GetResourceCodeProcedure(String paramString) {
        String str1 = null;
        String str2 = null;
        return str2 = DBExecuteMgr.getSelectSQLFieldValue(str1 = "Select CODE FROM RESOURCES WHERE NAME='" + paramString + "'", "CODE");
    }

    public static int LoginProcedure(String paramString1, String paramString2, String paramString3) {
        Connection connection = null;
        CallableStatement callableStatement = null;
        try {
            if ((connection = DBconnectionMgr.getConnection()) == null)
                return 101;
            (callableStatement = connection.prepareCall("{? = call PRO_LOGIN(?,?,?,?)}")).registerOutParameter(1, 4);
            callableStatement.registerOutParameter(5, 4);
            callableStatement.setString(2, paramString1);
            callableStatement.setString(3, paramString2);
            callableStatement.setString(4, paramString3);
            callableStatement.execute();
            if (!connection.getAutoCommit()) {
                connection.commit();
                connection.setAutoCommit(true);
            }
            int i = callableStatement.getInt(5);
            callableStatement.close();
            callableStatement = null;
            return i;
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
            } catch (Exception exception1) {
                _$1.error("数据库回滚异常！" + exception1.getMessage());
            }
            return 100;
        } finally {
            if (connection != null) {
                DBconnectionMgr.returnValidConnect(connection);
                connection = null;
            }
            DbObjectUtil.close(callableStatement);
            callableStatement = null;
        }
    }

    public static int LogoutProcedure(String paramString) {
        String str = null;
        byte b = 101;
        try {
            if (!DBExecuteMgr.isExistsData(str = "SELECT ID FROM USERS WHERE NAME='" + paramString + "'"))
                return b = 1;
            DBExecuteMgr.ExecuteUpdateSQL(str = "UPDATE USERS SET LOGIN_TIME=NULL,LOGIN_COMPUTER_NAME=NULL WHERE NAME='" + paramString + "'");
            return b = 0;
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            return 100;
        }
    }

    public static int VerifyProcedure(String paramString1, String paramString2) {
        Connection connection = null;
        CallableStatement callableStatement = null;
        ResultSet resultSet = null;
        try {
            if ((connection = DBconnectionMgr.getConnection()) == null)
                return 101;
            (callableStatement = connection.prepareCall("{? = call PRO_VERIFY_USER_RIGHT(?,?,?,?)}")).registerOutParameter(1, 4);
            callableStatement.registerOutParameter(5, 4);
            callableStatement.setString(2, paramString2);
            callableStatement.setString(3, paramString1);
            callableStatement.setInt(4, 1);
            callableStatement.execute();
            if (!connection.getAutoCommit()) {
                connection.commit();
                connection.setAutoCommit(true);
            }
            int i = callableStatement.getInt(5);
            callableStatement.close();
            callableStatement = null;
            return i;
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
            } catch (Exception exception1) {
                _$1.error("数据库回滚异常！" + exception1.getMessage());
            }
            return 100;
        } finally {
            if (connection != null) {
                DBconnectionMgr.returnValidConnect(connection);
                connection = null;
            }
            DbObjectUtil.close(resultSet);
            resultSet = null;
            DbObjectUtil.close(callableStatement);
            callableStatement = null;
        }
    }

    public static int ChangePasswordProcedure(String paramString1, String paramString2, String paramString3) {
        String str1 = null;
        String str2 = null;
        String str3 = null;
        byte b = 101;
        try {
            BasicHmacMd5 basicHmacMd5 = new BasicHmacMd5();
            if (!DBExecuteMgr.isExistsData(str3 = "SELECT ID FROM USERS WHERE NAME='" + paramString1 + "'"))
                return b = 1;
            str2 = BasicHmacMd5.HMAC_MD5(str1 = UserUtil.getUserId(paramString1), paramString2);
            if (!DBExecuteMgr.isExistsData(str3 = "SELECT ID FROM USERS WHERE NAME='" + paramString1 + "' and PASSWORD='" + str2 + "'"))
                return b = 2;
            str2 = BasicHmacMd5.HMAC_MD5(str1, paramString3);
            if (DBExecuteMgr.ExecuteUpdateSQL(str3 = "UPDATE USERS SET PASSWORD='" + str2 + "' WHERE NAME='" + paramString1 + "'") == 1)
                return b = 0;
            return b;
        } catch (Exception exception) {
            _$1.error("数据库异常！" + exception.getMessage());
            return 100;
        }
    }

    public static BasicListMap GetResourceCode() {
        BasicListMap basicListMap = new BasicListMap();
        Map map1 = DBExecuteMgr.ExecuteSelectSQL("SELECT ID,NAME FROM RESOURCES ORDER BY ID", 0, -1);
        Map map2 = null;
        for (byte b = 1; b < map1.size(); b++) {
            map2 = (Map)map1.get(String.valueOf(b));
            basicListMap.put(map2.get("ID"), map2.get("NAME"));
        }
        return basicListMap;
    }

    public static BasicListMap GetUserCode() {
        BasicListMap basicListMap = new BasicListMap();
        Map map1 = DBExecuteMgr.ExecuteSelectSQL("SELECT ID,NAME FROM USERS ORDER BY NAME", 0, -1);
        Map map2 = null;
        for (byte b = 1; b < map1.size(); b++) {
            map2 = (Map)map1.get(String.valueOf(b));
            basicListMap.put(map2.get("ID"), map2.get("NAME"));
        }
        return basicListMap;
    }

    public static BasicListMap GetGroupCode() {
        BasicListMap basicListMap = new BasicListMap();
        Map map1 = null;
        String str;
        if (BasicStringUtil.isNotNullString(str = systemConfigMgr.getConfigString("mysql_groups"))) {
            map1 = DBExecuteMgr.ExecuteSelectSQL("SELECT ID,NAME FROM " + str + " ORDER BY ID", 0, -1);
        } else {
            map1 = DBExecuteMgr.ExecuteSelectSQL("SELECT ID,NAME FROM GROUPS ORDER BY ID", 0, -1);
        }
        Map map2 = null;
        for (byte b = 1; b < map1.size(); b++) {
            map2 = (Map)map1.get(String.valueOf(b));
            basicListMap.put(map2.get("ID"), map2.get("NAME"));
        }
        return basicListMap;
    }

    public static boolean UserHaveInUserMgrProcedure(String paramString1, String paramString2) {
        String str = null;
        str = "Select USERCODE from USERMGR_USERS where USERMGRCODE = '" + paramString2;
        if (DBExecuteMgr.getRowCount(str = String.valueOf(str) + "' and USERCODE = '" + paramString1 + "'") == 1)
            return true;
        return false;
    }

    public static boolean AddUserToUserMgrProcedure(String paramString1, String paramString2) {
        String str = null;
        if (DBExecuteMgr.ExecuteUpdateSQL(str = "Insert into USERMGR_USERS(USERMGRCODE,USERCODE)values('" + paramString2 + "','" + paramString1 + "')") == 1)
            return true;
        return false;
    }
}
