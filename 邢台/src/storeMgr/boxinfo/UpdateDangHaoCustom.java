package storeMgr.boxinfo;

import basic.BasicStringUtil;
import database.databaseIDMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.util.HashMap;
import java.util.Map;

public class UpdateDangHaoCustom implements customBasicSqlRunInterface {
    private final Logger logger = Logger.getLogger(UpdateDangHaoCustom.class.getName());

    @Override
    public int sqlExecute(RSMemoryMgr rsMemoryMgr, String s) {
        String BOX_ID = rsMemoryMgr.getRowChangeSqlParseValue("req", "BOX_ID");
        System.out.println("接收档案盒更新盒内档号---开始：" + BOX_ID);

        String dangHao = rsMemoryMgr.dbExecTran.getFirstSQLFieldValue("select ARCHIVE_CODE from DOC_BOX_WKBL where BOX_ID ='" + BOX_ID + "'");

        if (BasicStringUtil.isNotNullString(dangHao)) {
            dangHao = dangHao.substring(0, dangHao.length() - 4);
        }
        System.out.println("danghao：" + dangHao);
        Map ajxxMap = rsMemoryMgr.dbExecTran.ExecuteSelectAllSQL("select * from loan_main_ajxx where box_wkbl='" + BOX_ID + "'");
        Map tempMap = new HashMap();
        String anjuanCode;
        for (int i = 1; i < ajxxMap.size(); i++) {
            tempMap = (Map) ajxxMap.get(String.valueOf(i));
            String autoDanghaoFlag = rsMemoryMgr.dbExecTran.getFirstSQLFieldValue("SELECT AUTO_ARCHIVE_FLAG FROM basic_doc_info WHERE code=(SELECT aj_type FROM loan_main_ajxx WHERE aj_code ='" + tempMap.get("AJ_CODE") + "')");
            String danghaoFlag = rsMemoryMgr.dbExecTran.getFirstSQLFieldValue("SELECT DANG_HAO_FLAG FROM   loan_main_ajxx WHERE aj_code ='" + tempMap.get("AJ_CODE") + "'");

            System.out.println(autoDanghaoFlag + "," + danghaoFlag);
            if ("1".equals(autoDanghaoFlag) && "0".equals(danghaoFlag)) {
                String nextValue = databaseIDMgr.getFieldNextValue(rsMemoryMgr.dbExecTran, "LOAN_MAIN_AJXX", "DANG_HAO", "always", dangHao);
                anjuanCode = BasicStringUtil.fillLeftString(nextValue, 4, "0");
                String newDangHao = String.valueOf(dangHao) + anjuanCode;
                logger.info("自增档号为：" + newDangHao);
                String updateSql = "UPDATE LOAN_MAIN_AJXX SET DANG_HAO ='" + newDangHao + "',DANG_HAO_FLAG ='1' where aj_code='" + tempMap.get("AJ_CODE") + "' ";
                System.out.println(updateSql);
                if (rsMemoryMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                    logger.info("更新档号成功");
                } else {
                    logger.info("更新档号失败，sql：" + updateSql);
                    return 0;
                }
            }

        }

        System.out.println("接收档案盒更新盒内档号---结束：" + BOX_ID);

        return 1;
    }
}
