import database.DBExecuteMgr;
import database.DbField;
import database.DbFieldSqlUtil;

public class DbFieldSqlUtilTest {
    public static void main(String[] args) {
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("MYTABLE","CODE");

        dbField.addInsertField(new DbField("CODE","13","NUMBER"));
        dbField.addInsertField(new DbField("NAME","龙眼"));
        dbField.addInsertField(new DbField("COLOR","黄色"));

        String sql=dbField. getInsertSql ();
        System.out.println (sql);

        String ajType = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX ");
        System.out.println(ajType);

    }
}
