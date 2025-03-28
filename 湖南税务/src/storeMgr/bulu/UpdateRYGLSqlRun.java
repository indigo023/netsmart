package storeMgr.bulu;

import basic.BasicSplitStringUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.DbField;
import database.DbFieldSqlUtil;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

public class UpdateRYGLSqlRun implements customBasicSqlRunInterface {
    private RSMemoryMgr rsMgr;

    private String lcslid = null;

    private String swjg_dm = null;

    private String swry_dm = null;

    private String MANAGERBRANCH = null;

    private String aj_code = null;

    private String aj_type = null;

    private String aj_name = null;

    private String ajOneEvent = null;

    private static final String className = UpdateRYGLSqlRun.class.getName();

    private static final Logger LOGGER = LogManager.getLogger(className);

    public int sqlExecute(RSMemoryMgr rsMgr, String rsDesc) {
        int ret = 0;
        try {
            DBExecuteTranInterface dbTran = rsMgr.dbExecTran;
            String swry_dm = rsMgr.getRowChangeSqlParseValue("new", "NAME");
            String SWRYXM = rsMgr.getRowChangeSqlParseValue("new", "USERNAME");
            String branch_code = rsMgr.getRowChangeSqlParseValue("new", "BRANCH_CODE");
            String ownStringSql = "SELECT OWNSTRING FROM BASIC_BRANCH_INFO WHERE CODE='" + branch_code + "'";
            String ownstring = dbTran.getFirstSQLFieldValue(ownStringSql);
            String rigthstr = null;
            String rigttype = null;
            if (BasicStringUtil.isNotNullString(ownstring)) {
                BasicSplitStringUtil split = new BasicSplitStringUtil();
                split.splitString(ownstring, "-");
                if (split.vcSplit.size() <= 1) {
                    rigthstr = ownstring;
                    rigttype = "1";
                } else if (split.vcSplit.size() == 2) {
                    rigthstr = String.valueOf(split.getSplit1()) + "-" + split.getSplit2() + "-";
                    rigttype = "2";
                } else if(split.vcSplit.size() == 3){
                    rigthstr = String.valueOf(split.getSplit1()) + "-" + split.getSplit2() + "-" + split.getSplit3() + "-";
                    rigttype = "3";
                }else {
                    rigthstr = String.valueOf(split.getSplit1()) + "-" + split.getSplit2() + "-" + split.getSplit3() + "-"+ split.getSplit4() + "-";
                    rigttype = "4";
                }
            }
            String sql = "SELECT * FROM basic_rygl_info WHERE swry_dm='" + swry_dm + "'";
            if (dbTran.isExistsData(sql)) {
                String update = "UPDATE basic_rygl_info SET SWJG_DM='" + branch_code + "',RIGHTSTR='" + rigthstr + "',RIGHTTYPE=" + rigttype + " ,SWRYXM='" + SWRYXM + "' WHERE swry_dm='" + swry_dm + "'";
                if (dbTran.ExecuteUpdateOnlyoneSQL(update)) {
                    ret = 1;
                } else {
                    rsMgr.actionMessage("用户代码重复");
                }
            } else {
                DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_RYGL_INFO", "SWRY_DM");
                dbField.addInsertField(new DbField("SWJG_DM", branch_code));
                dbField.addInsertField(new DbField("RIGHTSTR", rigthstr));
                dbField.addInsertField(new DbField("RIGHTTYPE", rigttype, "NUMBER"));
                dbField.addInsertField(new DbField("SWRYXM", SWRYXM));
                dbField.addInsertField(new DbField("SWRY_DM", swry_dm));
                String insert = dbField.getInsertSql();
                if (dbTran.ExecuteUpdateOnlyoneSQL(insert)) {
                    ret = 1;
                } else {
                    rsMgr.actionMessage("用户代码重复");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ret;
    }
}
