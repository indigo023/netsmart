import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.Map;


public class TbzjbzfEtl implements EtlCustomRunInterface {
    private static Logger logger = Logger.getLogger(TbzjbzfEtl.class.getName());
    @Override
    public int etlRun(EtlField etlField) {
        logger.info("===============进入废数据同步etl================");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();  //档案数据库连接
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr("ywxt"); //中间表数据库连接
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(tranMgr,TbzjbzfEtl.class.getName());
        Tbfsj(dbTran, dbFileUtil,tranMgr);
        return 0;
    }

    public boolean Tbfsj(DBExecuteTranMgr dbTran,BasicLoadDbFileUtil dbFileUtil,DBExecuteTranMgr tranMgr){
        String selectzjb = "select * from yw_wz_dzda where ZFZT = '1' and datbzt = '0'";
        if(dbFileUtil.loadDbData(selectzjb,500)){
            while (dbFileUtil.hasNext()){
                Map next = dbFileUtil.next();
                if(next.size() > 0){
                    String stmc = (String) next.get("STMC");
                    String ywlsh = (String) next.get("YWLSH");
                    //验证视图
                    String stSql = "select * from "+stmc+" where YWLSH = "+ywlsh+"";
                    Map sqlFieldMap = tranMgr.getSelectSQLFieldMap(stSql);
                    if(sqlFieldMap.size() == 0){
                        //同步档案状态
                        if(updateAjxx(dbTran,next)){
                            //修改ajxx表成功，在中心表记录状态
                            String updateZXB = "update yw_wz_dzda set datbzt = '1' where YWLSH = '"+next.get("YWLSH")+"'";
                            if(!tranMgr.ExecuteUpdateOnlyoneSQL(updateZXB)){
                               logger.error("警告：修改中间表状态失败 sql"+updateZXB);
                            }
                        }
                    }else{
                        logger.error("警告：删除状态为1，但是视图中存在数据，请检查"+stSql);
                    }
                }
            }
        }
        return false;
    }

    public boolean updateAjxx(DBExecuteTranMgr dbTran,Map map){
        boolean flag = true;
        String ywlsh = (String) map.get("YWLSH");
        String ywlxdm = (String) map.get("YWLXDM");
        String sql = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '"+ywlxdm+"')) AND FIELD01 = '"+ywlsh+"'  ";
        Map ajxxMap = dbTran.getSelectSQLFieldMap(sql);
        if(BasicStringUtil.isNotNullString(String.valueOf(ajxxMap.get("AJ_CODE")))){
            if(String.valueOf(ajxxMap.get("AJ_NAME")).indexOf("_BAK") == -1){
                String sqlUpdate = "UPDATE LOAN_MAIN_AJXX SET AJ_NAME = AJ_NAME||'_BAK',AJ_SCANBRANCH=AJ_SCANBRANCH||'_BAK',AJ_SCANMAN=AJ_SCANMAN||'_BAK',FIELD01=FIELD01||'_BAK',FIELD04=FIELD04||'_BAK',FLAG=-10 WHERE FIELD01 = '"+ywlsh+"' AND AJ_TYPE = '"+ajxxMap.get("AJ_TYPE")+"' AND AJ_CODE = '"+ajxxMap.get("AJ_CODE")+"'";
                if (!dbTran.ExecuteUpdateOnlyoneSQL(sqlUpdate)){
                    logger.error("警告：修改出现错误,SQL:"+sql);
                    flag = false;
                }
            }
        }else {
            logger.info("找不到对应的案卷信息 sql："+sql);
            flag = false;
        }
        return flag;
    }

}
