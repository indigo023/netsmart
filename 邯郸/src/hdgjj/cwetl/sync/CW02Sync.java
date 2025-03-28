package hdgjj.cwetl.sync;

import basic.BasicParamString;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import org.apache.log4j.Logger;

import java.util.Map;

/**
 * 业务流水对照表数据获取
 *
 * @author panhaopeng
 */
public class CW02Sync implements CWSync {

    private static Logger logger = Logger.getLogger("hdgjj.cwetl.sync.CW02Sync");

    @Override
    public boolean syncSheetFloatData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate) {
        boolean syncFlag = true;
        //String selectSql = "SELECT BM FROM BS_CW02_FLOAT WHERE FLAG='0'  ORDER BY BM ";

        String selectSql = "SELECT BM FROM BS_CW02_FLOAT WHERE FLAG='0' AND HJ_JEHJ IS NULL ORDER BY BM ";
//		BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(dbTran, CW02Sync.class.getName());
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(dbTran, CW02Sync.class.getName());
        Map tempMap = null;
        if (dbFileUtil.loadDbData(selectSql, 1000)) {
            String bm = null;
            while (dbFileUtil.hasNext()) {
                if (dbTran.beginTran()) {

                    int i = dbFileUtil.getRow();
                    tempMap = dbFileUtil.next();
                    bm = (String) tempMap.get("BM");// 凭证编码
                    logger.info("========================第:" + i + "条数据！" + bm);


                    if (!syncTjywrjdDaySheetGridData(dbTran, cnfDbTran, doDate, tempMap, bm)) {
                        syncFlag = false;
                        logger.info("表格区数据获取失败，表格区关联信息为：tempMap:" + tempMap);
                    }
                    if (syncFlag) {
                        String liuShuiSql = "SELECT SUM(TO_NUMBER(TRANSAMT)) HJ_JEHJ  FROM DANGAN.MXXXB WHERE BM='" + bm + "' ";
                        String hjfse = cnfDbTran.getFirstSQLFieldValue(liuShuiSql);
                        String UpdateSql = "UPDATE BS_CW02_FLOAT SET HJ_JEHJ='" + hjfse + "' WHERE BM='" + bm + "'";
                        syncFlag = dbTran.ExecuteUpdateOnlyoneSQL(UpdateSql);
                        System.out.println("流水对照表合计核算完成");
                    }

                }

                if (syncFlag) {
                    System.out.println("事务提交"+bm);
                    dbTran.commitTran();
                } else {
                    dbTran.roolbackTran();
                }

            }
        }

        return syncFlag;
    }

    // 获取表格区数据
    private boolean syncTjywrjdDaySheetGridData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate,
                                                Map dataMap, String bm) {
        boolean syncFlag = true;
        String selectSql = "SELECT BM,JZRQ,SEQ,JZPZH,ENTRYNAME,PUBACCNUM,PUBACCNAME,TRANSAMT,LSH,INPUTOP  FROM MXXXB WHERE BM='"
                + bm + "'  ORDER BY SEQ";
        selectSql = BasicParamString.getParseString(selectSql, dataMap);
        Map tempMap = null;
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfDbTran, CW02Sync.class.getName());
//		BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(cnfDbTran,CW02Sync.class.getName());
        if (dbFileUtil.loadDbData(selectSql, 10000)) {
            while (dbFileUtil.hasNext()) {
                int i = dbFileUtil.getRow();
                tempMap = dbFileUtil.next();
                if (!isExistGridData(dbTran, tempMap)) {
                    if (insertSheetGridData(dbTran, tempMap)) {
                        logger.info("迁移表格区第" + i + "条数据成功！" + bm);
                    } else {
                        syncFlag = false;
                        logger.info("迁移表格区第" + i + "条数据失败了！");
                        break;
                    }
                } else {
                    logger.info("表格区第" + i + "数据已迁移，dataMap=" + tempMap);
                }
            }
        }
        return syncFlag;
    }

    @Override
    public boolean syncSheetGridData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate) {
        return true;
    }

    @Override
    public boolean isExistGridData(DBExecuteTranMgr dbTran, Map tmpMap) {
        String selectSql = "SELECT BM FROM BS_CW02_GRID WHERE BM='{:BM}' AND SEQ = '{:SEQ}'";
        boolean isExist = dbTran.isExistsData(BasicParamString.getParseString(selectSql, tmpMap));
        return isExist;
    }

    @Override
    public boolean isExistFloatData(DBExecuteTranMgr dbTran, Map tempMap) {
        String selectSql = "SELECT BM FROM BS_CW02_FLOAT WHERE BM='{:BM}' ";
        boolean isExist = dbTran.isExistsData(BasicParamString.getParseString(selectSql, tempMap));
        return isExist;
    }

    @Override
    public boolean insertSheetGridData(DBExecuteTranMgr dbTran, Map tempMap) {
        String id = dbTran.getSequence("S_BS_CW02_GRID");
        tempMap.put("ID", id);
        String insertSql = "INSERT INTO BS_CW02_GRID (ID,BM,JZRQ,SEQ,JZPZH,ENTRYNAME,PUBACCNUM,PUBACCNAME,TRANSAMT,LSH,INPUTOP) VALUES ('{:ID}','{:BM}','{:JZRQ}','{:SEQ}','{:JZPZH}','{:ENTRYNAME}','{:PUBACCNUM}','{:PUBACCNAME}','{:TRANSAMT}','{:LSH}','{:INPUTOP}')";
        return dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tempMap));
    }

    @Override
    public boolean insertSheetFloatData(DBExecuteTranMgr dbTran, Map tempMap) {
        String id = dbTran.getSequence("S_BS_CW02_FLOAT");
        tempMap.put("ID", id);
        String insertSql = "INSERT INTO BS_CW01_FLOAT (ID,BM,JZRQ,JZPZH,FJDJS,AGENTOP,CHKOP,INPUTOP) VALUES ('{:ID}','{:BM}','{:JZRQ}','{:JZPZH}','{:FJDJS}','{:AGENTOP}','{:CHKOP}','{:INPUTOP}')";
        return dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tempMap));
    }
}
