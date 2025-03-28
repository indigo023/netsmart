package storeMgr.boxinfo;

import basic.BasicStringUtil;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.util.Map;

public class boxInsertDataCustom implements customBasicSqlRunInterface {
    private Logger logger = Logger.getLogger(boxInsertDataCustom.class.getName());

    public int sqlExecute(RSMemoryMgr rsmgr, String arg1) {
        this.logger.info("进入触发器！----");
        String boxId = rsmgr.getRowChangeSqlParseValue("def", "UP_BOX_ID");
        String ajCode = rsmgr.getRowChangeSqlParseValue("row", "AJ_CODE");
        String archiveCode = rsmgr.dbExecTran.getFirstSQLFieldValue("select archive_min_code from doc_box_wkbl where box_id ='" + boxId + "'");
        Map boxMap = rsmgr.dbExecTran.getSelectSQLFieldMap("select max(dang_hao) max_dh,min(dang_hao) min_dh from loan_main_ajxx where box_wkbl ='" + boxId + "' and aj_code != '" + ajCode + "'");
        if (boxMap != null && boxMap.size() > 1 && BasicStringUtil.isNotNullString((String) boxMap.get("MIN_DH"), (String) boxMap.get("MAX_DH"))) {
            this.logger.info("boxMap-------------------:" + boxMap);
            this.logger.info("boxId-------------------:" + boxId);
            this.logger.info("ajCode-------------------:" + ajCode);
            String minDh = (String) boxMap.get("MIN_DH");
            String maxDh = (String) boxMap.get("MAX_DH");
            if (BasicStringUtil.isNotNullString(archiveCode)) {
                archiveCode = archiveCode.substring(0, archiveCode.lastIndexOf("-") + 1);
                minDh = String.valueOf(archiveCode) + minDh;
                maxDh = String.valueOf(archiveCode) + maxDh;
                if (rsmgr.dbExecTran.ExecuteUpdateOnlyoneSQL("update doc_box_wkbl set archive_min_code ='" + minDh + "' ,archive_max_code ='" + maxDh + "' where box_id = '" + boxId + "'")) {
                    this.logger.info("更新成功！");
                    return 1;
                }
                this.logger.error("更新档案盒的最小最大档号失败了！sql:update doc_box_wkbl set archive_min_code ='" + minDh + "' ,archive_max_code ='" + maxDh + "' where box_id = '" + boxId + "'");
                return 0;
            }
            this.logger.info("该档案盒从未生成果档号，box_id:" + boxId);
            return 1;
        }
        if (rsmgr.dbExecTran.ExecuteUpdateOnlyoneSQL("update doc_box_wkbl set archive_min_code ='',archive_max_code ='' where box_id = '" + boxId + "'  ")) {
            this.logger.info("更新盒子的最大最小档号为空");
            return 1;
        }
        this.logger.error("更新档案盒的最小最大档号失败了！sql:update doc_box_wkbl set archive_min_code ='',archive_max_code ='' where box_id = '" + boxId + "'  ");
        rsmgr.actionMessage("更新档案盒的档号区间失败了！盒号 = " + boxId);
        return 0;
    }
}
