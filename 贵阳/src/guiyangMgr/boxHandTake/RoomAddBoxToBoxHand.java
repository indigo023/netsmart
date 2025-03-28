package guiyangMgr.boxHandTake;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class RoomAddBoxToBoxHand implements customBasicSqlRunInterface {
    private RSMemoryMgr rsMgr;

    private String actionMessage;

    public int sqlExecute(RSMemoryMgr rsMgr, String rsDesc) {
        if (rsMgr != null) {
            this.rsMgr = rsMgr;
            boolean flag=true;
            String boxId = rsMgr.getRowChangeSqlParseValue("req", "DOC_ID");
            String handWkbl = rsMgr.getRowChangeSqlParseValue("def", "UP_WKBL");
            String userId = rsMgr.getRowChangeSqlParseValue("log", "iduser");
            String boxYear = rsMgr.getRowChangeSqlParseValue("uprs", "BOX_YEAR");
            String boxType = rsMgr.getRowChangeSqlParseValue("uprs", "BOX_TYPE");
            String branchCode = rsMgr.getRowChangeSqlParseValue("log", "docmanagerbranchcode");
            if (BasicStringUtil.isNotNullString(handWkbl, boxId, userId)) {
                //判断输入的是否是4位数的档案盒年度
                if (boxId.length() == 4 && boxId.matches("^[0-9]*$")) {
                    System.out.println("输入档案盒年度为" + boxId);
                    if(!boxId.equals(boxYear)){
                        rsMgr.actionMessage("移交单年度为："+boxYear+"，只允许登记此年度档案盒！");
                        return 0;
                    }
                    Map<Object, Object> paraMap = new TreeMap<Object, Object>();
                    Map boxIdMap = new HashMap();
                    if ("000".equals(boxType)) {
                        boxIdMap = rsMgr.dbExecTran.ExecuteSelectAllSQL("SELECT BOX_ID FROM DOC_BOX_WKBL WHERE SUBSTR(BOX_DATE,1,4) = '" + boxId + "' AND ROOM_ID IN ('1400','1142') AND FLAG='0' AND DOC_TYPE !='001' AND DOC_TYPE !='020'");
                    } else {
                        boxIdMap = rsMgr.dbExecTran.ExecuteSelectAllSQL("SELECT BOX_ID FROM DOC_BOX_WKBL WHERE SUBSTR(BOX_DATE,1,4) = '" + boxId + "' AND ROOM_ID IN ('1400','1142') AND FLAG='0' AND DOC_TYPE ='" + boxType + "'");
                    }
                    if (boxIdMap.size() > 1) {
                        Map tempMap = new HashMap();
                        for (int i = 1; i < boxIdMap.size(); i++) {
                            tempMap = (Map) boxIdMap.get(String.valueOf(i));
                            boxId = (String) tempMap.get("BOX_ID");
                            paraMap.put("HANDTAKE_ID", handWkbl);
                            paraMap.put("BOX_ID", boxId);
                            paraMap.put("ID_USER", userId);
                            paraMap.put("BOX_YEAR", boxYear);
                            paraMap.put("BOX_TYPE", boxType);
                            paraMap.put("BRANCH_CODE", branchCode);
                            if (addYearBoxInfoHandTake(rsMgr.dbExecTran, paraMap)) {
                                System.out.println("档案盒号："+boxId+"登记成功!");
                            } else {
                                rsMgr.actionMessage(this.actionMessage);
                                flag=false;
                                break;
                            }
                        }

                        if (flag){
                            return 1;
                        }
                    }else {
                        rsMgr.actionMessage("此年度不存在未移库档案盒!");
                    }

                    } else {
                    Map<Object, Object> paraMap = new TreeMap<Object, Object>();
                    paraMap.put("HANDTAKE_ID", handWkbl);
                    paraMap.put("BOX_ID", boxId);
                    paraMap.put("ID_USER", userId);
                    paraMap.put("BOX_YEAR", boxYear);
                    paraMap.put("BOX_TYPE", boxType);
                    paraMap.put("BRANCH_CODE", branchCode);
                    if (addBoxInfoHandTake(rsMgr.dbExecTran, paraMap))
                        return 1;
                    rsMgr.actionMessage(this.actionMessage);
                }
            } else {
                rsMgr.actionMessage("参数为空!");
            }
        }
        return 0;
    }

    private boolean addYearBoxInfoHandTake(DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String boxType = (String) paraMap.get("BOX_TYPE");
        String getDocSql = "SELECT BOX_DATE AJ_DATE from DOC_BOX_WKBL WHERE BOX_ID='{:BOX_ID}' and SUBSTR(BOX_DATE,1,4) = '{:BOX_YEAR}'";
        String insSql = "INSERT INTO BOX_HANDTAKE_DESC(HANDTAKE_ID,BOX_ID,ADD_NO,BOX_DATE,BOX_YEAR,DOC_TYPE,DOC_COUNT,MAX_COUNT,BRANCH_CODE,OLD_ROOM_ID,OLD_STACK_ID,OLD_STACK_BACK,OLD_STACK_ROW,OLD_STACK_COL,OLD_BOX_POS,BOX_DESC,BOX_FLAG,FLAG) ";
        insSql = String.valueOf(insSql) + "VALUES('{:HANDTAKE_ID}','{:BOX_ID}',{:ADD_NO},'{:BOX_DATE}','{:BOX_YEAR}','{:DOC_TYPE}',{:DOC_COUNT},{:MAX_COUNT},'{:BRANCH_CODE}',{:ROOM_ID},{:STACK_ID},{:STACK_BACK},{:STACK_ROW},{:STACK_COL},{:BOX_POS},'{:BOX_DESC}',{:BOX_FLAG},0)";
        String updSql = "UPDATE BOX_HANDTAKE_WKBL SET ADD_NO=ADD_NO+1,BOX_COUNT=BOX_COUNT+1,HAND_COUNT=HAND_COUNT+1 WHERE ID='{:HANDTAKE_ID}' and oper_flag=0";
        String getAddnoSql = "SELECT ADD_NO FROM BOX_HANDTAKE_WKBL WHERE ID='{:HANDTAKE_ID}' and oper_flag=0";
        String updboxSql = "UPDATE DOC_BOX_WKBL SET BUSINESS_DATE={:AJ_DATE},FLAG=10 WHERE BOX_ID='{:BOX_ID}' and FLAG=0";
        String selSql = "SELECT BOX_ID,BOX_DATE,DOC_TYPE,DOC_COUNT,MAX_COUNT,BRANCH_CODE,ROOM_ID,STACK_ID,STACK_BACK,STACK_ROW,STACK_COL,BOX_POS,BOX_DESC,BOX_FLAG,FLAG FROM DOC_BOX_WKBL ";
        selSql = String.valueOf(selSql) + "WHERE BOX_ID='{:BOX_ID}'";
            Map docMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getDocSql, paraMap));
            Map tmpMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(selSql, paraMap));
            if (docMap.size() > 0 && tmpMap.size() > 0) {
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


        return bRet;
    }


    private boolean addBoxInfoHandTake(DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String boxType = (String) paraMap.get("BOX_TYPE");
        //String getDocSql = "SELECT AJ_DATE,BOX_WKBL from LOAN_MAIN_AJXX WHERE BOX_WKBL='{:BOX_ID}' and SUBSTR(AJ_DATE,1,4) = '{:BOX_YEAR}' ORDER BY AJ_DATE";
        String getDocSql = "SELECT BOX_DATE AJ_DATE from DOC_BOX_WKBL WHERE BOX_ID='{:BOX_ID}' and SUBSTR(BOX_DATE,1,4) = '{:BOX_YEAR}'";
        String insSql = "INSERT INTO BOX_HANDTAKE_DESC(HANDTAKE_ID,BOX_ID,ADD_NO,BOX_DATE,BOX_YEAR,DOC_TYPE,DOC_COUNT,MAX_COUNT,BRANCH_CODE,OLD_ROOM_ID,OLD_STACK_ID,OLD_STACK_BACK,OLD_STACK_ROW,OLD_STACK_COL,OLD_BOX_POS,BOX_DESC,BOX_FLAG,FLAG) ";
        insSql = String.valueOf(insSql) + "VALUES('{:HANDTAKE_ID}','{:BOX_ID}',{:ADD_NO},'{:BOX_DATE}','{:BOX_YEAR}','{:DOC_TYPE}',{:DOC_COUNT},{:MAX_COUNT},'{:BRANCH_CODE}',{:ROOM_ID},{:STACK_ID},{:STACK_BACK},{:STACK_ROW},{:STACK_COL},{:BOX_POS},'{:BOX_DESC}',{:BOX_FLAG},0)";
        String updSql = "UPDATE BOX_HANDTAKE_WKBL SET ADD_NO=ADD_NO+1,BOX_COUNT=BOX_COUNT+1,HAND_COUNT=HAND_COUNT+1 WHERE ID='{:HANDTAKE_ID}' and oper_flag=0";
        String getAddnoSql = "SELECT ADD_NO FROM BOX_HANDTAKE_WKBL WHERE ID='{:HANDTAKE_ID}' and oper_flag=0";
        String updboxSql = "UPDATE DOC_BOX_WKBL SET BUSINESS_DATE={:AJ_DATE},FLAG=10 WHERE BOX_ID='{:BOX_ID}' and FLAG=0";
        String selSql = "SELECT BOX_ID,BOX_DATE,DOC_TYPE,DOC_COUNT,MAX_COUNT,BRANCH_CODE,ROOM_ID,STACK_ID,STACK_BACK,STACK_ROW,STACK_COL,BOX_POS,BOX_DESC,BOX_FLAG,FLAG FROM DOC_BOX_WKBL ";
        selSql = String.valueOf(selSql) + "WHERE BOX_ID='{:BOX_ID}'";
        String existSql = "SELECT BOX_FLAG FROM DOC_BOX_WKBL WHERE FLAG=0 AND DOC_TYPE in ('{:BOX_TYPE}') AND BRANCH_CODE='{:BRANCH_CODE}' and BOX_ID='{:BOX_ID}'";
        if ("000".equals(boxType))
            existSql = "SELECT BOX_FLAG FROM DOC_BOX_WKBL WHERE FLAG=0 AND DOC_TYPE not in ('001','020') AND BRANCH_CODE='{:BRANCH_CODE}' and BOX_ID='{:BOX_ID}'";
        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, paraMap))) {
            if (dbTran.getRowCount(BasicParamString.getParseString(getDocSql, paraMap)) > 0) {
                Map docMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getDocSql, paraMap));
                Map tmpMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(selSql, paraMap));
                if (docMap.size() > 0 && tmpMap.size() > 0) {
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
                this.actionMessage = BasicParamString.getParseString("本档案盒不是{:BOX_YEAR}年度的档案信息!", paraMap);
                bRet = false;
            }
        } else {
            boolean ErrFlag = false;
            String findSql = "SELECT FLAG,BOX_DATE,DOC_TYPE,BRANCH_CODE FROM DOC_BOX_WKBL WHERE BOX_ID='{:BOX_ID}'";
            Map tempMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(findSql, paraMap));
            if (tempMap != null && tempMap.size() > 0) {
                String FLAG = (String) tempMap.get("FLAG");
                String BOX_DATE = (String) tempMap.get("BOX_DATE");
                String DOC_TYPE = (String) tempMap.get("DOC_TYPE");
                String BRANCH_CODE = (String) tempMap.get("BRANCH_CODE");
                if (!"0".equals(FLAG)) {
                    ErrFlag = true;
                    this.actionMessage = BasicParamString.getParseString("本档案盒正在交接处理中!", paraMap);
                }
                if (!ErrFlag) {
                    if (boxType.equals("001") && !boxType.equals(DOC_TYPE)) {
                        ErrFlag = true;
                        this.actionMessage = BasicParamString.getParseString("本档案盒与移库单类型不一致!", paraMap);
                    }
                    if (boxType.equals("000") && "001".equals(DOC_TYPE)) {
                        ErrFlag = true;
                        this.actionMessage = BasicParamString.getParseString("本档案盒与移库单类型不一致!", paraMap);
                    }
                    if (boxType.equals("020") && !boxType.equals(DOC_TYPE)) {
                        ErrFlag = true;
                        this.actionMessage = BasicParamString.getParseString("本档案盒与移库单类型不一致!", paraMap);
                    }
                    if (boxType.equals("000") && "020".equals(DOC_TYPE)) {
                        ErrFlag = true;
                        this.actionMessage = BasicParamString.getParseString("本档案盒与移库单类型不一致!", paraMap);
                    }

                }
                if (!ErrFlag) {
                    ErrFlag = true;
                    this.actionMessage = BasicParamString.getParseString("本档案盒不属于你的管辖机构!", paraMap);
                }
            } else {
                this.actionMessage = BasicParamString.getParseString("本档案盒条码并不存在!", paraMap);
            }
            bRet = false;
        }
        return bRet;
    }
}
