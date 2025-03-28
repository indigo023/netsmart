package guiyangMgr.boxHandTake;

import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBExecuteTranInterface;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import storeMgr.boxinfo.roomStackField;
import storeMgr.boxinfo.stackBoxUtil;

import java.util.Map;
import java.util.TreeMap;

public class RoomRecvBoxFromHandTake implements customBasicSqlRunInterface {
    private RSMemoryMgr rsMgr;

    private String actionMessage;
    private Logger logger = Logger.getLogger(getClass());

    public int sqlExecute(RSMemoryMgr rsMgr, String rsDesc) {
        if (rsMgr != null) {
            this.rsMgr = rsMgr;
            String boxId = rsMgr.getRowChangeSqlParseValue("req", "DOC_ID");
            String handWkbl = rsMgr.getRowChangeSqlParseValue("def", "UP_WKBL");
            String recvBranchCode = rsMgr.getRowChangeSqlParseValue("uprs", "DOC_BRANCHCODE");
            String handBranchCode = rsMgr.getRowChangeSqlParseValue("log", "branchcode");
            String recvBoxYear = rsMgr.getRowChangeSqlParseValue("uprs", "BOX_YEAR");
            String uprsBoxType = rsMgr.getRowChangeSqlParseValue("uprs", "BOX_TYPE");
            String userCode = rsMgr.getRowChangeSqlParseValue("log", "user");
            System.out.println("uprsBoxType:" + uprsBoxType);
            if (BasicStringUtil.isNotNullString(handWkbl, boxId, recvBranchCode, userCode, uprsBoxType)) {
                Map<Object, Object> paraMap = new TreeMap<Object, Object>();
                paraMap.put("HANDTAKE_ID", handWkbl);
                paraMap.put("BOX_ID", boxId);
                paraMap.put("RECV_BRANCHCODE", recvBranchCode);
                paraMap.put("HAND_BRANCHCODE", handBranchCode);
                paraMap.put("USER_CODE", userCode);
                paraMap.put("BOX_TYPE", uprsBoxType);
                paraMap.put("BOX_YEAR", recvBoxYear);

//                String selSql0 = "SELECT BRANCH_CODE FROM doc_box_wkbl WHERE BOX_ID='{:BOX_ID}'";
//                Map<?, ?> boxMap = rsMgr.dbExecTran.getSelectSQLFieldMap(BasicParamString.getParseString(selSql0, paraMap));
//                if (boxMap != null)
//                    paraMap.putAll(boxMap);
                if (RecvBoxFromHandWkbl(rsMgr, rsMgr.dbExecTran, paraMap, recvBranchCode, uprsBoxType))
                    return 1;
                logger.error(this.actionMessage);
                rsMgr.actionMessage(this.actionMessage);
            } else {
                rsMgr.actionMessage("参数为空!");
            }
        }
        return 0;
    }

    private boolean RecvBoxFromHandWkbl(RSMemoryMgr rsMgr, DBExecuteTranInterface dbTran, Map paraMap, String recvBranchCode, String uprsBoxType) {
        boolean bRet = false;
        String getRecvnoSql = "SELECT RECV_NO FROM BOX_HANDTAKE_WKBL WHERE ID='{:HANDTAKE_ID}' and oper_flag=15";
        String updSql1 = " UPDATE BOX_HANDTAKE_DESC SET FLAG=20,RECV_NO={:RECV_NO} WHERE FLAG=10 AND HANDTAKE_ID='{:HANDTAKE_ID}' AND BOX_ID = '{:BOX_ID}'";
        String updSql2 = " UPDATE DOC_BOX_WKBL SET FLAG=30 WHERE BOX_ID='{:BOX_ID}' AND FLAG=20";
        Map boxwkblMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getRecvnoSql, paraMap));
        //if (isRecvPlanNumber(dbTran, paraMap)) {
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql1, paraMap, boxwkblMap))) {
                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql2, paraMap))) {
                    if (updateOldRoomStackInfo(dbTran, paraMap)) {
                        if (createNewBox(rsMgr, dbTran, paraMap, recvBranchCode, uprsBoxType))
                            if (judgeBoxId(rsMgr, dbTran, paraMap))
                                //if (updateRecvPlanCount(dbTran, paraMap)) {
                                    if (updateWkbl(rsMgr, dbTran, paraMap))
                                        //if (updateRecvPlanFinish(dbTran, paraMap)) {
                                            bRet = true;
//                                        } else {
//                                            this.actionMessage = "更新移库计划中档案信息的完成状态失败!";
//                                        }
//                                } else {
//                                    this.actionMessage = "更新移库计划中档案信息的状态失败!";
//                                }
                    } else {
                        this.actionMessage = "更新老档案盒中档案信息的状态失败!";
                    }
                } else {
                    this.actionMessage = "更新档案盒状态信息失败!";
                }
            } else {
                this.actionMessage = "更新移库单档案盒明细的状态失败!";
            }
//        } else {
//            this.actionMessage = "移库接收单与移库计划顺序不相符!";
//        }
        return bRet;
    }

    private boolean createNewBox(RSMemoryMgr rsMgr, DBExecuteTranInterface dbTran, Map paraMap, String recvBranchCode, String uprsBoxType) {
        boolean bRet = false;
        String selSql = "SELECT DOC_TYPE,BOX_FLAG,DOC_COUNT,MAX_COUNT FROM DOC_BOX_WKBL WHERE BOX_ID='{:BOX_ID}'";
        Map docMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(selSql, paraMap));
        if (docMap.size() > 0) {
            if (!"001".equals(uprsBoxType)&&!"020".equals(uprsBoxType))
                uprsBoxType = "000";
            stackBoxUtil boxUtil = new stackBoxUtil();
            roomStackField field = boxUtil.getAllTypeBoxStackInfo(recvBranchCode, uprsBoxType);
            if (field != null) {
                Map<Object, Object> dataMap = new TreeMap<Object, Object>();
                dataMap.put("DOC_TYPE", docMap.get("DOC_TYPE"));
                dataMap.put("BOX_DATE", BasicUtil.getCurrentDateString());
                dataMap.put("DOC_COUNT", docMap.get("DOC_COUNT"));
                dataMap.put("MAX_COUNT", docMap.get("MAX_COUNT"));
                dataMap.put("BOX_FLAG", docMap.get("BOX_FLAG"));
                dataMap.put("CREATEMAN", paraMap.get("USER_CODE"));
                dataMap.put("NEW_ROOM_ID", field.getRoomId());
                dataMap.put("NEW_STACK_ID", field.getStackId());
                dataMap.put("NEW_STACK_BACK", field.getStackBack());
                dataMap.put("NEW_STACK_ROW", field.getStackRow());
                dataMap.put("NEW_STACK_COL", field.getStackCol());
                dataMap.put("BOX_DESC", "常规档案");
                dataMap.put("NEW_BOX_POS", String.valueOf(BasicUtil.getNumber(field.stackBoxPlace) + 1));
                dataMap.put("FLAG", "20");
                String updBoxSql1 = "UPDATE DOC_BOX_WKBL SET ROOM_ID={:NEW_ROOM_ID},STACK_ID={:NEW_STACK_ID},STACK_BACK={:NEW_STACK_BACK},STACK_ROW={:NEW_STACK_ROW},STACK_COL={:NEW_STACK_COL},BOX_POS={:NEW_BOX_POS} WHERE BOX_ID='{:BOX_ID}'";
                String updBoxSql2 = "UPDATE BOX_HANDTAKE_DESC SET NEW_ROOM_ID={:NEW_ROOM_ID},NEW_STACK_ID={:NEW_STACK_ID},NEW_STACK_BACK={:NEW_STACK_BACK},NEW_STACK_ROW={:NEW_STACK_ROW},NEW_STACK_COL={:NEW_STACK_COL},NEW_BOX_POS={:NEW_BOX_POS} WHERE FLAG=20 AND HANDTAKE_ID='{:HANDTAKE_ID}' AND BOX_ID = '{:BOX_ID}'";
                String updSql1 = "UPDATE BASIC_ROOM_STACKINFO SET BOX_PLACE=BOX_PLACE+1 WHERE ROOM_ID={:NEW_STACK_ID} AND STACK_BACK={:NEW_STACK_BACK} AND STACK_ROW={:NEW_STACK_ROW} AND STACK_COL={:NEW_STACK_COL}";
                String getSql1 = "SELECT STACK_BOX - BOX_PLACE LEAVE_BOX FROM BASIC_ROOM_STACKINFO WHERE ROOM_ID={:NEW_STACK_ID} AND STACK_BACK={:NEW_STACK_BACK} AND STACK_ROW={:NEW_STACK_ROW} AND STACK_COL={:NEW_STACK_COL}";
                String updSql2 = "UPDATE BASIC_ROOM_STACKINFO SET STACK_FLAG=1 WHERE ROOM_ID={:NEW_STACK_ID} AND STACK_BACK={:NEW_STACK_BACK} AND STACK_ROW={:NEW_STACK_ROW} AND STACK_COL={:NEW_STACK_COL}";
                String getSql2 = "SELECT COUNT(STACK_FLAG) LEAVE_STACK FROM BASIC_ROOM_STACKINFO WHERE ROOM_ID={:NEW_STACK_ID} AND STACK_FLAG=0";
                String updSql3 = "UPDATE BASIC_ROOM_INFO SET STACK_FLAG=1 WHERE ID={:NEW_STACK_ID}";
                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(BasicParamString.getParseString(updBoxSql1, dataMap), paraMap))) {
                    if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(BasicParamString.getParseString(updBoxSql2, dataMap), paraMap))) {
                        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql1, dataMap))) {
                            String leaveBox = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getSql1, dataMap));
                            if (BasicNumberUtil.getNumber(leaveBox) <= 0) {
                                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql2, dataMap))) {
                                    String leaveStack = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getSql2, dataMap));
                                    if (BasicNumberUtil.getNumber(leaveStack) <= 0) {
                                        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql3, dataMap))) {
                                            bRet = true;
                                        } else {
                                            bRet = false;
                                            this.actionMessage = "更新档案架【" + (String) dataMap.get("STACK_ID") + "】的架满状态失败!";
                                        }
                                    } else {
                                        bRet = true;
                                    }
                                } else {
                                    bRet = false;
                                    this.actionMessage = "更新档案架【" + (String) dataMap.get("STACK_ID") + "】->架面【" + (String) dataMap.get("STACK_BACK") + "】->第【" + (String) dataMap.get("STACK_ROW") + "】层第【" + (String) dataMap.get("STACK_COL") + "】列的格满状态失败!";
                                }
                            } else {
                                bRet = true;
                            }
                        } else {
                            this.actionMessage = "更新档案架【" + (String) dataMap.get("STACK_ID") + "】->架面【" + (String) dataMap.get("STACK_BACK") + "】->第【" + (String) dataMap.get("STACK_ROW") + "】层第【" + (String) dataMap.get("STACK_COL") + "】列的盒数失败!";
                        }
                    } else {
                        bRet = false;
                        this.actionMessage = "更新打包单下的档案盒明细的新位置信息失败!";
                    }
                } else {
                    bRet = false;
                    this.actionMessage = "更新原档案盒的位置信息失败!";
                }
            } else {
                this.actionMessage = boxUtil.getLastError();
            }
        }
        return bRet;
    }

    private boolean judgeBoxId(RSMemoryMgr rsMgr, DBExecuteTranInterface dbTran, Map<String, String> paraMap) {
        boolean bRet = false;
        String updSql = "UPDATE LOAN_MAIN_AJXX SET  AJ_ROOM='{:ROOM_NAME}[{:STACK_NAME}]{:STACK_BACK}{:STACK_COL}列{:STACK_ROW}行'||TO_CHAR({:BOX_POS})||'号' WHERE BOX_WKBL='{:BOX_ID}'";
        String selSql = "SELECT ROOM_ID,STACK_ID,STACK_BACK,STACK_ROW,STACK_COL,DOC_COUNT,DOC_TYPE,BOX_POS FROM DOC_BOX_WKBL WHERE BOX_ID='{:BOX_ID}'";
        Map boxIdMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(selSql, paraMap));
        if (boxIdMap.size() > 0) {
            paraMap.putAll(boxIdMap);
            String stackBackStr = (String) boxIdMap.get("STACK_BACK");
            String getRoomNameSql = "SELECT NAME ROOM_NAME FROM BASIC_ROOM_INFO WHERE ID={:ROOM_ID}";
            String getStackNameSql = "SELECT NAME STACK_NAME FROM BASIC_ROOM_INFO WHERE ID={:STACK_ID}";
            String roomName = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getRoomNameSql, boxIdMap));
            String stackName = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getStackNameSql, boxIdMap));
            if (BasicStringUtil.isNotNullString(stackBackStr)) {
                if ("0".equals(stackBackStr)) {
                    stackBackStr = "A面";
                } else if ("1".equals(stackBackStr)) {
                    stackBackStr = "B面";
                }
                if (BasicStringUtil.isNotNullString(roomName)) {
                    if (BasicStringUtil.isNotNullString(stackName)) {
                        paraMap.put("ROOM_NAME", roomName);
                        paraMap.put("STACK_NAME", stackName);
                        paraMap.put("STACK_BACK", stackBackStr);
                        if (dbTran.ExecuteUpdateSQL(BasicParamString.getParseString(updSql, paraMap)) > 0) {
                            bRet = true;
                        } else {
                            bRet = true;

                            this.actionMessage = BasicParamString.getParseString("档案盒{:BOX_ID}中没有记录装盒档案信息!", paraMap);
                        }
                    } else {
                        this.actionMessage = "获取文档盒档案架位置信息失败!";
                    }
                } else {
                    this.actionMessage = "获取文档盒库房位置信息失败!";
                }
            } else {
                this.actionMessage = "获取文档盒【STACK_BACK】信息失败!";
            }
        } else {
            this.actionMessage = BasicParamString.getParseString("获取档案盒{:BOX_ID}的新位置信息失败!", paraMap);
        }
        return bRet;
    }

    private boolean updateWkbl(RSMemoryMgr rsMgr, DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String existSql = "SELECT OPER_FLAG,BOX_YEAR,BOX_TYPE AS DOC_TYPE,HAND_BRANCHCODE AS BRANCH_CODE FROM BOX_HANDTAKE_WKBL WHERE OPER_FLAG=15 AND ID='{:HANDTAKE_ID}' AND RECV_COUNT = HAND_COUNT";
        String updSql1 = "UPDATE BOX_HANDTAKE_WKBL SET OPER_FLAG=20 WHERE OPER_FLAG=15 AND ID='{:HANDTAKE_ID}' AND RECV_COUNT = HAND_COUNT";
        String updSql2 = "update DOC_BOX_WKBL set MOVE_COUNT=MOVE_COUNT+1,FLAG=0 WHERE FLAG=30 and BOX_ID in(select BOX_ID from box_handtake_desc t where t.handtake_id='{:HANDTAKE_ID}')";
        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, paraMap))) {
            Map wkblMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(existSql, paraMap));
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql1, paraMap))) {
                if (dbTran.ExecuteUpdateSQL(BasicParamString.getParseString(updSql2, paraMap)) > 0) {
                    bRet = true;
                } else {
                    this.actionMessage = "更新档案盒的移库状态失败!";
                }
            } else {
                this.actionMessage = "更新移库单【{:HANDTAKE_ID}】的状态为[接收完毕]失败!";
            }
        } else {
            bRet = true;
        }
        return bRet;
    }

    private boolean updateOldRoomStackInfo(DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String selSql = "SELECT ROOM_ID,STACK_ID,STACK_BACK,STACK_ROW,STACK_COL,DOC_COUNT,DOC_TYPE,BOX_POS FROM DOC_BOX_WKBL WHERE BOX_ID='{:BOX_ID}'";
        String updSql1 = "UPDATE BASIC_ROOM_STACKINFO SET BOX_PLACE=BOX_PLACE-1 WHERE ROOM_ID={:STACK_ID} AND STACK_BACK={:STACK_BACK} AND STACK_ROW={:STACK_ROW} AND STACK_COL={:STACK_COL}";
        Map boxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(selSql, paraMap));
        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql1, boxMap))) {
            bRet = true;
        } else {
            this.actionMessage = "更新老档案架信息失败!";
        }
        return bRet;
    }

    /*private boolean isRecvPlanNumber(DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String selSql1 = "SELECT BRANCH_CODE,DOC_TYPE BOX_TYPE,BOX_YEAR FROM BOXCOUNT_CHGROOM_DESC WHERE HAND_BRANCHCODE='{:HAND_BRANCHCODE}' and FLAG=10 and BOX_YEAR='{:BOX_YEAR}' order by ITEM_ORDER";
        String selSql2 = "SELECT BRANCH_CODE,DOC_TYPE,BOX_YEAR FROM BOXCOUNT_CHGROOM_DESC WHERE FLAG=10 and RECV_BOX_COUNT>0 and BOX_YEAR='{:BOX_YEAR}' and DOC_TYPE='{:BOX_TYPE}' and BRANCH_CODE='{:BRANCH_CODE}' and HAND_BRANCHCODE='{:HAND_BRANCHCODE}'";
        Map recvMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(selSql1, paraMap));
        System.out.println(BasicParamString.getParseString(selSql1, paraMap));
        System.out.println("recvMap：" + recvMap);
        System.out.println(BasicParamString.getParseString(selSql2, paraMap));
        paraMap.put("BRANCH_CODE", recvMap.get("BRANCH_CODE"));

        if (CompareMapUtil.compareMapValue(paraMap, recvMap, "BRANCH_CODE,BOX_TYPE,BOX_YEAR")) {
            bRet = true;
        } else if (dbTran.isExistsData(BasicParamString.getParseString(selSql2, paraMap))) {
            bRet = true;
        }
        return bRet;
    }

    private boolean updateRecvPlanCount(DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String updateSql1 = "update BOXCOUNT_CHGROOM_DESC set RECV_BOX_COUNT=RECV_BOX_COUNT+1 WHERE FLAG=10 and BOX_YEAR='{:BOX_YEAR}' and BRANCH_CODE='{:BRANCH_CODE}' and HAND_BRANCHCODE='{:HAND_BRANCHCODE}' and DOC_TYPE='{:BOX_TYPE}'";
        bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql1, paraMap));
        return bRet;
    }

    private boolean updateRecvPlanFinish(DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String selSql1 = "SELECT DOC_BRANCHCODE FROM BOX_HANDTAKE_WKBL WHERE DOC_BRANCHCODE='{:HAND_BRANCHCODE}' and HAND_BRANCHCODE='{:BRANCH_CODE}' and OPER_FLAG<20 and BOX_YEAR='{:BOX_YEAR}' and BOX_TYPE='{:BOX_TYPE}'";
        String updateSql1 = "update BOXCOUNT_CHGROOM_DESC set FLAG=20 WHERE FLAG=10 and BOX_YEAR='{:BOX_YEAR}' and BRANCH_CODE='{:BRANCH_CODE}' and HAND_BRANCHCODE='{:HAND_BRANCHCODE}' and DOC_TYPE='{:BOX_TYPE}'";
        if (!dbTran.isExistsData(BasicParamString.getParseString(selSql1, paraMap))) {
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql1, paraMap));
        } else {
            bRet = true;
        }
        return bRet;
    }*/
}
