package netsmart.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import net.sf.json.JSONObject;
import netsmart.datamonitor.DataMonitorController;
import org.apache.log4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author yuzq
 * @Description TODO
 * @Date 2021/4/20 18:05
 * @Version 1.0
 */
public class DataMonitorUtil {

    private static final Logger logger = Logger.getLogger(DataMonitorUtil.class.getName());

    public static void GetStoreData(DBExecuteTranMgr dbTranMgr) {
        String selSql = "SELECT DEVICE_PATH FROM DOC_SVRDEVICE WHERE DEVICE_FLAG in (0,2)";
        String batchPath = "";
        batchPath = dbTranMgr.getFirstSQLFieldValue(selSql);
        if (BasicStringUtil.isNullString(batchPath) && !BasicFileUtil.isExistFolder(batchPath)) {
            batchPath = docServerConfig.getConfigString("destPath");
        }

        if (BasicFileUtil.isExistFolder(batchPath)) {
            File file = new File(batchPath);
            long totalSpace = file.getTotalSpace();
            long freeSpace = file.getFreeSpace();
            long usedSpace = totalSpace - freeSpace;
            DataMonitorController.SYS_STORE_MAP.put("SPACE_TOTAL", totalSpace / 1024 / 1024 / 1024 + "G");
            DataMonitorController.SYS_STORE_MAP.put("SPACE_FREE", freeSpace / 1024 / 1024 / 1024 + "G");
            DataMonitorController.SYS_STORE_MAP.put("SPACE_USED", usedSpace / 1024 / 1024 / 1024 + "G");
            DataMonitorController.SYS_STORE_MAP.put("SPACE_PATH", batchPath);
            DataMonitorController.SYS_STORE_MAP.put("MONITOR_DATE", BasicDateUtil.getCurrentDateString());
            String inSql = "INSERT INTO MONITOR_SPACE_INFO(ID,MONITOR_DATE,SPACE_TOTAL,SPACE_FREE,SPACE_USED,SPACE_PATH)" +
                    "VALUES((SELECT MAX(ID)+1 FROM MONITOR_SPACE_INFO A),'{:MONITOR_DATE}','{:SPACE_TOTAL}','{:SPACE_FREE}','{:SPACE_USED}','{:SPACE_PATH}')";
            if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSql, DataMonitorController.SYS_STORE_MAP))) {
                logger.info("1001-更新存储情况出错！" + BasicParamString.getParseString(inSql, DataMonitorController.SYS_STORE_MAP));
            }
        } else {
            logger.info("1000-batch文件路径不存在！");
        }


    }

    public static void GetTotalDocData(DBExecuteTranMgr dbTranMgr, String docParentId) {
        String selSql = "with temp as(     \n" +
                "  select t1.ID, t1.PARENT_ID parent,LEVELS levs,name,t2.AJ_NUM,t2.FILE_NUM\n" +
                "    from BASIC_DOC_INFO t1     \n" +
                "    left join (select AJ_TYPE, count(AJ_CODE) AJ_NUM, SUM(AJ_FILE) FILE_NUM  \n" +
                "                 from LOAN_MAIN_AJXX t     \n" +
                "                group by AJ_TYPE) t2 on to_char(t1.ID) = to_char(t2.AJ_TYPE)     \n" +
                "   start with t1.PARENT_ID IN(" + docParentId + ")  \n" +
                "  connect by prior t1.ID = t1.PARENT_ID)     \n" +
                "  \n" +
                "    select lpad(' ', 4 * levs, ' ')||id as id,lpad(' ', 4 * levs, ' ')||name DOC_NAME,     \n" +
                "           (select nvl(AJ_NUM, 0) from temp where id = t.id) +     \n" +
                "           (select nvl(sum(AJ_NUM), 0)     \n" +
                "              from temp    \n" +
                "            connect by parent = prior id     \n" +
                "             start with parent = t.id) AJ_NUM,\n" +
                "              \n" +
                "           (select nvl(FILE_NUM, 0) from temp where id = t.id) +     \n" +
                "           (select nvl(sum(FILE_NUM), 0)     \n" +
                "              from temp    \n" +
                "            connect by parent = prior id     \n" +
                "             start with parent = t.id) FILE_NUM\n" +
                "      from temp t  where parent IN(" + docParentId + ") ";
        Map busMap = dbTranMgr.ExecuteSelectAllSQL(selSql);
        //{1={FILE_NUM=2, DOC_NAME=归集, rownumber=1, AJ_NUM=1, ID=12},
        // 2={FILE_NUM=2, DOC_NAME=提取, rownumber=2, AJ_NUM=1, ID=14},
        // 3={FILE_NUM=171, DOC_NAME=贷款业务, rownumber=3, AJ_NUM=74, ID=2553},
        // 4={FILE_NUM=205, DOC_NAME=汇缴业务, rownumber=4, AJ_NUM=113, ID=2488},
        // 5={FILE_NUM=0, DOC_NAME=财务业务, rownumber=5, AJ_NUM=5, ID=2564},
        // 6={FILE_NUM=85, DOC_NAME=提取业务, rownumber=6, AJ_NUM=40, ID=2520},
        // 0={FILE_NUM=2, DOC_NAME=12, EndRowCount=6, AJ_NUM=2, FieldNameVector=[ID, DOC_NAME, AJ_NUM, FILE_NUM], ID=12, BeginRowCount=1}}
        Map busMapCell = null;
        List resultList = new ArrayList();
        for (int i = 1; i < busMap.size(); i++) {
            busMapCell = (Map) busMap.get(String.valueOf(i));
            JSONObject resultJson = new JSONObject();
            resultJson.put("value", busMapCell.get("AJ_NUM"));
            resultJson.put("name", busMapCell.get("DOC_NAME"));
            resultList.add(resultJson);
        }
        if (busMap.size() > 1) {
            Map reqMap = new HashMap();
            reqMap.put("DOC_DATA", resultList.toString());
            reqMap.put("DOC_SOURCE", "counter");
            reqMap.put("DOC_PARENT", docParentId);
            reqMap.put("MONITOR_DATE", BasicDateUtil.getCurrentDateString());
            String inSql = "INSERT INTO MONITOR_DOC_INFO(ID,MONITOR_DATE,DOC_DATA,DOC_SOURCE,DOC_PARENT)" +
                    "VALUES((SELECT MAX(ID)+1 FROM MONITOR_DOC_INFO A),'{:MONITOR_DATE}','{:DOC_DATA}','{:DOC_SOURCE}','{:DOC_PARENT}')";
            if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSql, reqMap))) {
                logger.info("1001-更新汇总情况出错！" + BasicParamString.getParseString(inSql, reqMap));
            }
        } else {
            logger.info("1000-查询业务汇总数据情况出错！");
        }
    }
}
