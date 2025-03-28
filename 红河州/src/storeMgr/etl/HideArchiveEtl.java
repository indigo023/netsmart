package storeMgr.etl;

import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class HideArchiveEtl implements EtlCustomRunInterface {
    private final Logger logger = Logger.getLogger(HideArchiveEtl.class.getName());
    @Override
    public int etlRun(EtlField etlField) {
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfDBTranMgr = new cnfDBExecuteTranMgr("huaxin");
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil((DBExecuteTranInterface)cnfDBTranMgr, HideArchiveEtl.class.getName());
        //查询中心表注释档案
        List<Map<String, String>> mapList = selectaV021(dbFileUtil);
        //根据中心表数据，修改档案数据
        if(mapList.size() > 0){
            forUpateArchives(tranMgr,mapList);
        }
        logger.info("根据中心表更新档案结束，本次查询中心表数据"+mapList.size()+"条");
        return 0;
    }

    /**
     * 查询中心表需要隐藏的档案
     * @param dbFileUtil
     * @return 返回中心表隐藏档案
     */
    public List<Map<String,String>> selectaV021(BasicLoadDbDynamicFileUtil dbFileUtil){
        String sql = "SELECT INSTANCE,BUSTYPE FROM av021 WHERE FREEUSE1='193'";
        ArrayList<Map<String, String>> objects = new ArrayList<>();
        if(dbFileUtil.loadDbData(sql,500)){
            while (dbFileUtil.hasNext()) {
                objects.add(dbFileUtil.next());
            }
        }
        return objects;
    }

    public void forUpateArchives(DBExecuteTranMgr tranMgr,List<Map<String, String>> mapList){
            for (int i = 0; i < mapList.size(); i++) {
                String selectSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01 = "+mapList.get(i).get("INSTANCE")+" AND FIELD03 = "+mapList.get(i).get("BUSTYPE")+"";
                String value = tranMgr.getFirstSQLFieldValue(selectSql);
                if(BasicStringUtil.isNotNullString(value)){
                    String sql = "UPDATE LOAN_MAIN_AJXX SET AJ_NAME = AJ_NAME||'_BAK',AJ_SCANBRANCH=AJ_SCANBRANCH||'_BAK',AJ_SCANMAN=AJ_SCANMAN||'_BAK',FIELD01=FIELD01||'_BAK',FIELD04=FIELD04||'_BAK',FLAG=-10 WHERE FIELD01 = "+mapList.get(i).get("INSTANCE")+" AND FIELD03 = "+mapList.get(i).get("BUSTYPE")+"";
                    if (!tranMgr.ExecuteUpdateOnlyoneSQL(sql)){
                        logger.error("警告：修改出现错误，当前AJ_CODE:"+value);
                    }
                }

                //logger.info("当前为第"+i+"条====》AJ_CODE:"+mapList.get(i).get("AJ_CODE")+"======>AJ_NAME:"+mapList.get(i).get("AJ_NAME"));
            }
    }


}
