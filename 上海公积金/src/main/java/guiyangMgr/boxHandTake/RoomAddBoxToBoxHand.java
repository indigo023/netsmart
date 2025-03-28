package guiyangMgr.boxHandTake;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.util.Map;
import java.util.TreeMap;

public class RoomAddBoxToBoxHand implements customBasicSqlRunInterface {
    private RSMemoryMgr rsMgr;

    private String actionMessage;

    public int sqlExecute(RSMemoryMgr rsMgr, String rsDesc) {
        if (rsMgr != null) {
            this.rsMgr = rsMgr;
            String boxId = rsMgr.getRowChangeSqlParseValue("req", "DOC_ID");
            String handWkbl = rsMgr.getRowChangeSqlParseValue("def", "UP_WKBL");
            String userId = rsMgr.getRowChangeSqlParseValue("log", "iduser");
            String boxYear = rsMgr.getRowChangeSqlParseValue("uprs", "BOX_YEAR");
            String boxType = rsMgr.getRowChangeSqlParseValue("uprs", "BOX_TYPE");
            System.out.println("boxType:" + boxType);
            String branchCode = rsMgr.getRowChangeSqlParseValue("log", "docmanagerbranchcode");
            if (BasicStringUtil.isNotNullString(handWkbl, boxId, userId)) {
                Map<Object, Object> paraMap = new TreeMap<>();
                paraMap.put("HANDTAKE_ID", handWkbl);
                paraMap.put("BOX_ID", boxId);
                paraMap.put("ID_USER", userId);
                paraMap.put("BOX_YEAR", boxYear);
                paraMap.put("BOX_TYPE", boxType);
                paraMap.put("BRANCH_CODE", branchCode);
                if (addBoxInfoHandTake(rsMgr, rsMgr.dbExecTran, paraMap))
                    return 1;
                rsMgr.actionMessage(this.actionMessage);
            } else {
                rsMgr.actionMessage("参数为空!");
            }
        }
        return 0;
    }

    private boolean addBoxInfoHandTake(RSMemoryMgr rsMgr, DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String boxType = (String) paraMap.get("BOX_TYPE");
        String getDocSql = "SELECT AJ_DATE,BOX_WKBL from LOAN_MAIN_AJXX WHERE BOX_WKBL='{:BOX_ID}'  ORDER BY AJ_DATE";
        String insSql = "INSERT INTO BOX_HANDTAKE_DESC(HANDTAKE_ID,BOX_ID,ADD_NO,BOX_DATE,BOX_YEAR,DOC_TYPE,DOC_COUNT,MAX_COUNT,BRANCH_CODE,BOX_DESC,BOX_FLAG,FLAG) ";
        insSql = insSql + "VALUES('{:HANDTAKE_ID}','{:BOX_ID}',{:ADD_NO},'{:BOX_DATE}','{:BOX_YEAR}','{:DOC_TYPE}',{:DOC_COUNT},{:MAX_COUNT},'{:BRANCH_CODE}','{:BOX_DESC}',{:BOX_FLAG},0)";
        String updSql = "UPDATE BOX_HANDTAKE_WKBL SET ADD_NO=ADD_NO+1,BOX_COUNT=BOX_COUNT+1,HAND_COUNT=HAND_COUNT+1 WHERE ID='{:HANDTAKE_ID}' and oper_flag=0";
        String getAddnoSql = "SELECT ADD_NO FROM BOX_HANDTAKE_WKBL WHERE ID='{:HANDTAKE_ID}' and oper_flag=0";
        String updboxSql = "UPDATE DOC_BOX_WKBL SET BUSINESS_DATE='{:AJ_DATE}',FLAG=10 WHERE BOX_ID='{:BOX_ID}' and FLAG=0";
        String selSql = "SELECT BOX_ID,BOX_DATE,DOC_TYPE,DOC_COUNT,MAX_COUNT,BRANCH_CODE,ROOM_ID,STACK_ID,STACK_BACK,STACK_ROW,STACK_COL,BOX_POS,BOX_DESC,BOX_FLAG,FLAG FROM DOC_BOX_WKBL ";
        selSql = selSql + "WHERE BOX_ID='{:BOX_ID}'";
        String existSql = "SELECT DOC_TYPE FROM DOC_BOX_WKBL WHERE DOC_TYPE='{:BOX_TYPE}' AND BRANCH_CODE='{:BRANCH_CODE}' and BOX_ID='{:BOX_ID}'";
        String boxStatusSql = "SELECT BOX_FLAG FROM DOC_BOX_WKBL WHERE BOX_FLAG=4 AND DOC_TYPE='{:BOX_TYPE}' AND BRANCH_CODE='{:BRANCH_CODE}' and BOX_ID='{:BOX_ID}'";
        System.out.println("existSql:" + BasicParamString.getParseString(existSql, paraMap));
        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, paraMap))) {
//            if (dbTran.isExistsData(BasicParamString.getParseString(boxStatusSql, paraMap))) {
                if (dbTran.getRowCount(BasicParamString.getParseString(getDocSql, paraMap)) > 0) {
                    Map docMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getDocSql, paraMap));
                    Map tmpMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(selSql, paraMap));
                    if (docMap.size() > 1 && tmpMap.size() > 1) {
                        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql, paraMap))) {
                            Map boxwkblMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getAddnoSql, paraMap));
                            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, paraMap, tmpMap, boxwkblMap))) {
                                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updboxSql, paraMap, tmpMap, docMap))) {
                                    bRet = true;
                                } else {
                                    bRet = false;
                                    this.actionMessage = BasicParamString.getParseString("增加档案盒【{:BOX_ID}】的更新档案盒状态失败!", tmpMap);
                                }
                            } else {
                                bRet = false;
                                this.actionMessage = BasicParamString.getParseString("增加档案盒【{:BOX_ID}】的数据信息失败!", tmpMap);
                            }
                        } else {
                            this.actionMessage = BasicParamString.getParseString("更新交接单【{:HANDTAKE_ID}】的数据内容失败!", paraMap);
                        }
                    } else {
                        this.actionMessage = BasicParamString.getParseString("【年度{:BOX_YEAR}】、【档案盒类型{:BOX_TYPE}】下的档案盒不存在!", paraMap);
                    }
                } else {
                    this.actionMessage = BasicParamString.getParseString("档案盒下的档案信息ajxx案卷表记录不存在!", paraMap);
                    bRet = false;
                }
//            } else {
//                this.actionMessage = BasicParamString.getParseString("档案盒【{:BOX_ID}】未完成接收!", paraMap);
//                bRet = false;
//            }
        } else {
            this.actionMessage = BasicParamString.getParseString("档案盒【{:BOX_ID}】不属于档案盒类型{:BOX_TYPE}!", paraMap);
            bRet = false;
        }
        return bRet;
    }
}
