package hdgjj.ETL;

import basic.BasicDateUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.Map;

//定义etl，实现EtlCustomRunInterface接口
public class GetArchivesCoverDataEtl implements EtlCustomRunInterface {
    @SuppressWarnings("rawtypes")
    //接口方法
    private static final Logger logger = Logger.getLogger(GetArchivesCoverDataEtl.class.getName());

    public int etlRun(EtlField field) {
        logger.info("---开始进行贷款封面数据获取---");
        String etlRunDesc = field.etlRunDesc;
        logger.info("执行贷款封面数据获取!" + etlRunDesc);
        String selectSql = "SELECT FIELD01 FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '2785-2851-%')";
        String selectAjcodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '2785-2851-%')";
        String selectAjnameSql = "SELECT AJ_NAME FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '2785-2851-%')";
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(GetArchivesCoverDataEtl.class.getName());
        cnfDBExecuteTranMgr cnfTranMgr = new cnfDBExecuteTranMgr(GetArchivesCoverDataEtl.class.getName(), "ntgjj");
        String dateStr = BasicDateUtil.getBeforeDateString();
        dateStr = BasicDateUtil.getSegmentDateString(dateStr, "-");
        logger.info("开始转移" + dateStr + "贷款数据");
        String selectAllSql = "SELECT FIELD01, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09  FROM V_DANGAN_DKJFM WHERE ROWID IN(SELECT MAX(ROWID) FROM  V_DANGAN_DKJFM GROUP BY FIELD01) AND FIELD08='" + dateStr + "' ORDER BY FIELD01";
        if (BasicStringUtil.isNotNullString(etlRunDesc)){
            selectAllSql = "SELECT FIELD01, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09  FROM V_DANGAN_DKJFM WHERE ROWID IN(SELECT MAX(ROWID) FROM  V_DANGAN_DKJFM GROUP BY FIELD01)  ORDER BY FIELD01";
        }
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfTranMgr, GetArchivesCoverDataEtl.class.getName());
        Map tmpMap = null;
        String FIELD01 = "";
        String ajCode = "";
        String ajName = "";
        if (dbFileUtil.loadDbData(selectAllSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                int i = dbFileUtil.getRow();
                tmpMap = dbFileUtil.next();
                FIELD01 = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString(selectSql, tmpMap));
                logger.info("获取第" + i + "条数据");
                if (BasicStringUtil.isNullString(FIELD01)) {
                    logger.info("FIELD01为"+tmpMap.get("FIELD01")+"贷款档案数据不存在");
                }else {
                    ajCode = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString(selectAjcodeSql, tmpMap));
                    ajName = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString(selectAjnameSql, tmpMap));
                    String instSql = "INSERT INTO DAFMDATA (FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,AJ_NAME,AJ_CODE) values('{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','" + ajName + "','" + ajCode + "')";
                    String updateSql = "UPDATE DAFMDATA SET FIELD01='{:FIELD01}',FIELD02='{:FIELD02}',FIELD03='{:FIELD03}',FIELD04='{:FIELD04}',FIELD05='{:FIELD05}',FIELD06='{:FIELD06}',FIELD07='{:FIELD07}',FIELD08='{:FIELD08}',FIELD09='{:FIELD09}',AJ_CODE='"+ajCode+"',AJ_NAME='"+ajName+"' WHERE FIELD01 = '{:FIELD01}'";
                    String exitSql = "SELECT FIELD01 FROM DAFMDATA WHERE FIELD01='{:FIELD01}'";
                    if (dbTranMgr.isExistsData(BasicParamString.getParseString(exitSql, tmpMap))) {
                        if (dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, tmpMap))) {
                            logger.info("流水号"+FIELD01+"封面数据更新成功");
                        }else {
                            logger.info("更新数据失败了，sql:" + BasicParamString.getParseString(updateSql, tmpMap));
                            return 0;
                        }
                    }else {
                        if (dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(instSql, tmpMap))) {
                            logger.info("流水号"+FIELD01+"封面数据新增成功");
                        }else {
                            logger.info("插入数据失败了，sql:" + BasicParamString.getParseString(instSql, tmpMap));
                            return 0;
                        }
                    }
                }

            }

            logger.info("执行贷款封面数据获取成功!");
            return 1;
        } else {
            logger.info("当日无贷款放款数据");
            return 1;
        }
    }
}