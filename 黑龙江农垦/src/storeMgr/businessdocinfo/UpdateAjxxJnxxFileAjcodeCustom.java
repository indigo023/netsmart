package storeMgr.businessdocinfo;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.Map;
import java.util.Vector;

public class UpdateAjxxJnxxFileAjcodeCustom implements customBasicSqlRunInterface {
    private String path = "";

    static final Logger log = Logger.getLogger("storeMgr.businessdocinfo.UpdateAjxxJnxxFileAjcodeCustom");

    public int sqlExecute(RSMemoryMgr rsMgr, String arg1) {
        System.out.println("111111111111111111111111111111111");
        this.path = systemConfigMgr.getSystemRunPath();
        this.path = String.valueOf(this.path) + "WEB-INF" + BasicFileUtil.getFileSeparatorChar() + "docmgr-config.xml";
        System.out.println("-----------" + this.path);
        log.info("-----------" + this.path);
        String oldajcode = rsMgr.getRowChangeSqlParseValue("req", "AJ_CODE");
        String newajcode = rsMgr.getRowChangeSqlParseValue("req", "NEW_AJ_CODE");
        Map ajxxmap = null;
        Map<String, String> oneajxxmap = null;
        log.info("-----开始更新条码------" + oldajcode + " 更新成 " + newajcode);
        log.info("------1---验证条码--------------");
        if (BasicStringUtil.isNotNullString(oldajcode, newajcode)) {
            if (oldajcode.equals(newajcode)) {
                rsMgr.actionMessage("条码已经更新！");
                log.info("条码已经更新！");
                return 0;
            }
            if (rsMgr.dbExecTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + newajcode + "'")) {
                rsMgr.actionMessage("条码已经存在！");
                log.info("条码已经存在！");
                return 0;
            }
            log.info("------2---验证新条码是否为数字--------------");
            if (BasicNumberUtil.isNumberString(newajcode)) {
                log.info("------3---查询原档案信息--------------");
                ajxxmap = rsMgr.dbExecTran.ExecuteSelectAllSQL("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + oldajcode + "'");
                if (ajxxmap.size() > 1) {
                    Map ajxxcolmap = (Map)ajxxmap.get("0");
                    String insertajxxsql = getinsertsql("LOAN_MAIN_AJXX", ajxxcolmap);
                    log.info("insertajxxsql:"+insertajxxsql);
                    oneajxxmap = (Map)ajxxmap.get("1");
                    oneajxxmap.put("AJ_CODE", newajcode);
                    String ajxxinsertsql = BasicParamString.getParseString(insertajxxsql, oneajxxmap);
                    log.info("------4---复制新档案信息--------------");
                    if (!rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(ajxxinsertsql)) {
                        rsMgr.actionMessage("插入失败：   " + ajxxinsertsql);
                        log.info("插入失败：   " + ajxxinsertsql);
                        return 0;
                    }
                    log.info("------5---循环复制目录--------------");
                    Map jnxxvolumemap = rsMgr.dbExecTran.ExecuteSelectAllSQL("SELECT DISTINCT VOLUME_ID FROM  WHERE AJ_CODE='" + oldajcode +
                            "'");
                    for (int jv = 1; jv < jnxxvolumemap.size(); jv++) {
                        Map volumeidmap = (Map)jnxxvolumemap.get(String.valueOf(jv));
                        String volumeid = (String)volumeidmap.get("VOLUME_ID");
                        Map jnxxmap = rsMgr.dbExecTran.ExecuteSelectAllSQL("SELECT * FROM  WHERE AJ_CODE='" + oldajcode + "' AND VOLUME_ID=" + volumeid);
                        for (int jm = 1; jm < jnxxmap.size(); jm++) {
                            Map jnxxcolmap = (Map)jnxxmap.get("0");
                            String insertjnxxsql = getinsertsql("", jnxxcolmap);
                            Map<String, String> tmp = (Map)jnxxmap.get(String.valueOf(jm));
                            String jnxxno = (String)tmp.get("JNXX_NO");
                            log.info("------6---复制已有扫描件--------------");
                            if (!BasicStringUtil.isEqualString("0", volumeid) && !copyFile(oldajcode, newajcode, tmp)) {
                                rsMgr.actionMessage(" 拷贝文件失败！   ");
                                log.info(" 拷贝文件失败！   ");
                                return 0;
                            }
                            log.info("------7---复制目录--------------");
                            tmp.put("AJ_CODE", newajcode);
                            String jnxxinsertsql = BasicParamString.getParseString(insertjnxxsql, tmp);
                            if (!rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(jnxxinsertsql)) {
                                rsMgr.actionMessage("插入失败：   " + jnxxinsertsql);
                                log.info("插入失败：   " + jnxxinsertsql);
                                return 0;
                            }
                            Map filemap = rsMgr.dbExecTran.ExecuteSelectAllSQL("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + oldajcode + "' AND JNXX_NO = " + jnxxno);
                            log.info("------8---复制文件信息-----filemap--" + filemap);
                            if (filemap.size() > 1) {
                                Map filecolmap = (Map)filemap.get("0");
                                String insertfilesql = getinsertsql("LOAN_MAIN_FILE", filecolmap);
                                log.info("------8.1---复制文件信息-------insertfilesql--" + insertfilesql);
                                for (int i = 1; i < filemap.size(); i++) {
                                    Map<String, String> filetmp = (Map)filemap.get(String.valueOf(i));
                                    filetmp.put("AJ_CODE", newajcode);
                                    String fileinsertsql = BasicParamString.getParseString(insertfilesql, filetmp);
                                    log.info("------8.2---复制文件信息-------fileinsertsql--" + fileinsertsql);
                                    if (!rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(fileinsertsql)) {
                                        rsMgr.actionMessage("插入失败：   " + fileinsertsql);
                                        log.info("插入失败：   " + fileinsertsql);
                                        return 0;
                                    }
                                }
                            }
                        }
                    }
                    if (rsMgr.dbExecTran.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + newajcode + "'")) {
                        log.info("------9---备份原案卷信息---------");
                        rsMgr.dbExecTran.ExecuteUpdateSQL("INSERT INTO LOAN_AJXX_BAK2022 SELECT  * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + oldajcode +
                                "'");
                        rsMgr.dbExecTran.ExecuteUpdateSQL("INSERT INTO LOAN_JNXX_BAK2022 SELECT  * FROM  WHERE AJ_CODE='" + oldajcode +
                                "'");
                        rsMgr.dbExecTran.ExecuteUpdateSQL("INSERT INTO LOAN_FILE_BAK2022 SELECT  * FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + oldajcode +
                                "'");
                        log.info("------9---记录新案卷编号---------");
                        rsMgr.dbExecTran.ExecuteUpdateSQL("UPDATE LOAN_AJXX_BAK2022 SET FIELD30='" + newajcode + "' WHERE AJ_CODE='" + oldajcode + "'");
                        log.info("------10---删除原案卷信息---------");
                        rsMgr.dbExecTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + oldajcode + "'");
                        rsMgr.dbExecTran.ExecuteUpdateSQL("DELETE FROM  WHERE AJ_CODE='" + oldajcode + "'");
                        rsMgr.dbExecTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + oldajcode + "'");
                    } else {
                        rsMgr.actionMessage("更新档案条码失败！ ");
                        log.info("更新档案条码失败！ ");
                        return 0;
                    }
                } else {
                    rsMgr.actionMessage("查询档案" + oldajcode + "信息失败！");
                    log.info("查询档案" + oldajcode + "信息失败！");
                    return 0;
                }
            } else {
                rsMgr.actionMessage("新条码(" + newajcode + ")必须由数字组成!");
                log.info("新条码(" + newajcode + ")必须由数字组成!");
                return 0;
            }
        } else {
            rsMgr.actionMessage("参数错误：原始条码：（" + oldajcode + "）,新条码：（" + newajcode + "）");
            return 0;
        }
        rsMgr.setRsmemoryOtherValue("UP_DOC_IMAGE", rsMgr.getRsmemoryOtherValue("UP_DOC_IMAGE"));
        rsMgr.setRsmemoryOtherValue("AJ_CODE", newajcode);
        rsMgr.setRsmemoryOtherValue("FLAG", oneajxxmap.get("FLAG"));
        rsMgr.setRsmemoryOtherValue("AJ_SCANMAN", oneajxxmap.get("AJ_SCANMAN"));
        rsMgr.setRsmemoryOtherValue("rsmemoryname", rsMgr.getRowChangeSqlParseValue("uprs", "rsmemoryname"));
        rsMgr.setRsmemoryOtherValue("rownumber", rsMgr.getRowChangeSqlParseValue("uprs", "rownumber"));
        rsMgr.setRsmemoryOtherValue("AJ_TYPE", oneajxxmap.get("AJ_TYPE"));
        rsMgr.setRsmemoryOtherValue("AJ_YEAR", oneajxxmap.get("AJ_YEAR"));
        rsMgr.setRsmemoryOtherValue("AJ_BRANCH", oneajxxmap.get("AJ_BRANCH"));
        rsMgr.setRsmemoryOtherValue("AJ_NAME", oneajxxmap.get("AJ_NAME"));
        rsMgr.setRsmemoryOtherValue("backrsmemoryname", rsMgr.getRowChangeSqlParseValue("uprs", "rsmemoryname"));
        System.out.println("-----rsMgr.reqValueMap-----" + rsMgr.reqValueMap);
        log.info("-----rsMgr.reqValueMap-----" + rsMgr.reqValueMap);
        return 1;
    }

    private boolean copyFile(String oldajcode, String newajcode, Map jnxxmap) {
        boolean bret = false;
        String svrcode = (String)jnxxmap.get("SVR_CODE");
        String volumeid = (String)jnxxmap.get("VOLUME_ID");
        String volumepath = DBExecuteMgr.getFirstSQLFieldValue("SELECT NAME FROM DOC_SVRVOLUME WHERE VOLUME_ID='" + volumeid + "'");
        String filepath = XMLUtil.readXMLBySingleNode(this.path, "destPath");
        filepath = BasicFileUtil.getMakeFilePath(filepath, "00" + svrcode);
        filepath = BasicFileUtil.getMakeFilePath(filepath, volumepath);
        System.out.println("filepath-------" + filepath);
        String filepath1 = BasicFileUtil.getMakeFilePath(filepath, oldajcode);
        System.out.println("filepath1-------" + filepath1);
        String filepath2 = BasicFileUtil.getMakeFilePath(filepath, newajcode);
        System.out.println("filepath2-------" + filepath2);
        if (BasicFileUtil.isExistFolder(filepath1))
            bret = copyFoldFiles(filepath1, filepath2);
        return bret;
    }

    public boolean copyFoldFiles(String srcpath, String destpath) {
        File file = new File(srcpath);
        File[] files = file.listFiles();
        for (int i = 0; i < files.length; i++) {
            File f = files[i];
            String filename = f.getName();
            BasicFileUtil.CopyFile(BasicFileUtil.getMakeFilePath(srcpath, filename), BasicFileUtil.getMakeFilePath(destpath, filename));
        }
        return true;
    }

    private String getinsertsql(String tablename, Map colmap) {
        String colfield = "";
        String valuefield = "";
        Vector<String> cols = (Vector)colmap.get("FieldNameVector");
        for (int i = 0; i < cols.size(); i++) {
            String tmpcol = cols.get(i);
            int coltype = ((Integer)colmap.get(tmpcol)).intValue();
            if (i != 0) {
                colfield = String.valueOf(colfield) + ",";
                valuefield = String.valueOf(valuefield) + ",";
            }
            colfield = String.valueOf(colfield) + tmpcol;
//            if (91 == coltype) { 原本老系统为91,升级贯标后增加日志发现为93
            if (93 == coltype) {

                valuefield = String.valueOf(valuefield) + "to_date('{:" + tmpcol + "}','yyyy/MM/dd HH24:mi:ss')";
            } else {
                valuefield = String.valueOf(valuefield) + "'{:" + tmpcol + "}'";
            }
        }
        String sql = "INSERT INTO " + tablename + "(" + colfield + ") VALUES (" + valuefield + ")";
        return sql;
    }
}
