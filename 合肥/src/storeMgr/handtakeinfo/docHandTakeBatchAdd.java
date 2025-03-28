package storeMgr.handtakeinfo;

import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.util.Map;

public class docHandTakeBatchAdd
        implements customBasicSqlRunInterface
{
    private RSMemoryMgr rsMgr;
    private String actionMessage;

    public int sqlExecute(RSMemoryMgr rsMgr, String rsDesc)
    {
        if (rsMgr != null)
        {
            this.rsMgr = rsMgr;

            String docType = rsMgr.getRowChangeSqlParseValue("req", "DOC_TYPE");
            String ajScanMan = rsMgr.getRowChangeSqlParseValue("req", "AJ_SCANMAN");
            String startDate = rsMgr.getRowChangeSqlParseValue("req", "START_DATE");
            String endDate = rsMgr.getRowChangeSqlParseValue("req", "END_DATE");

            String handMan = rsMgr.getRowChangeSqlParseValue("def", "UP_HAND_MAN");

            System.out.println("handMan:"+handMan+",docType:"+docType+",ajScanMan:"+ajScanMan+",startDate:"+startDate+",startDate:"+startDate);

            if (BasicStringUtil.isNotNullString(handMan, docType, ajScanMan, startDate, endDate))
            {
                if (handMan.equals(ajScanMan))
                {
                    if (handBatchAdd(rsMgr, rsMgr.dbExecTran))
                    {
                        return 1;
                    }

                    rsMgr.actionMessage(this.actionMessage);
                }
                else {
                    rsMgr.actionMessage("交接单【{:def.UP_WKBL}】的创建人为" + handMan + "!");
                }
            }
            else rsMgr.actionMessage("参数为空!");
        }

        return 0;
    }

    private boolean handBatchAdd(RSMemoryMgr rsMgr, DBExecuteTranInterface dbTran)
    {
        boolean bRet = false;

        String judgeSql = "SELECT 1 FROM DUAL WHERE '{:req.DOC_TYPE}' = '{:uprs.DOC_TYPE}'";
        String getAjCodeSql1 = "SELECT COUNT(AJ_CODE) AS SUCC_COUNT FROM LOAN_MAIN_AJXX WHERE FLAG in (2,5) AND AJ_SCANMAN='{:req.AJ_SCANMAN}' AND AJ_TYPE IN (SELECT DOCTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE = '{:req.DOC_TYPE}') AND AJ_DATE>='{:req.START_DATE}' AND AJ_DATE<='{:req.END_DATE}' AND (PAPER_FLAG =0 OR PAPER_FLAG IS NULL)";
        String getAjCodeSql2 = "SELECT COUNT(AJ_CODE) AS FAIL_COUNT FROM LOAN_MAIN_AJXX WHERE FLAG = 0 AND AJ_SCANMAN='{:req.AJ_SCANMAN}' AND AJ_TYPE IN (SELECT DOCTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE = '{:req.DOC_TYPE}') AND AJ_DATE>='{:req.START_DATE}' AND AJ_DATE<='{:req.END_DATE}' AND (PAPER_FLAG =0 OR PAPER_FLAG IS NULL)";
        String updAjCodeSql1 = "UPDATE LOAN_MAIN_AJXX SET FLAG = 10,HANDTAKE_WKBL = '{:def.UP_WKBL}',HANDTAKE_CHILD_ID={:HANDTAKE_CHILD_ID} WHERE AJ_CODE='{:AJ_CODE}'";
        String updAjCodeSql2 = "UPDATE DOC_HANDTAKE_WKBL SET HAND_COUNT = HAND_COUNT+1,HANDTAKE_CHILD_ID = HANDTAKE_CHILD_ID+1 WHERE ID = '{:def.UP_WKBL}'";

        String selSql1 = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FLAG in (2,5) AND AJ_SCANMAN='{:req.AJ_SCANMAN}' AND AJ_TYPE IN (SELECT DOCTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE = '{:req.DOC_TYPE}') AND AJ_DATE>='{:req.START_DATE}' AND AJ_DATE<='{:req.END_DATE}' AND (PAPER_FLAG =0 OR PAPER_FLAG IS NULL) ORDER BY CREATE_TIME ASC";
        String selSql2 = "SELECT HANDTAKE_CHILD_ID+1 AS HANDTAKE_CHILD_ID FROM DOC_HANDTAKE_WKBL WHERE ID = '{:def.UP_WKBL}'";

        if (dbTran.isExistsData(rsMgr.rowChangeSqlParse(judgeSql)))
        {
            Map succMap = dbTran.getSelectSQLFieldMap(rsMgr.rowChangeSqlParse(getAjCodeSql1));

            if (succMap.size() > 0)
            {
                String succCount = (String)succMap.get("SUCC_COUNT");

                if (BasicNumberUtil.getNumber(succCount) > 0)
                {
                    String failCount = dbTran.getFirstSQLFieldValue(rsMgr.rowChangeSqlParse(getAjCodeSql2));

                    System.out.println("selSql1:"+rsMgr.rowChangeSqlParse(selSql1));
                    Map ajxxMap = dbTran.ExecuteSelectAllSQL(rsMgr.rowChangeSqlParse(selSql1));

                    Map tmpAjxxMap = null;
                    String tmpHandTakeId = null;

                    for (int iNum = 1; iNum < ajxxMap.size(); iNum++)
                    {
                        tmpAjxxMap = (Map)ajxxMap.get(String.valueOf(iNum));
                        tmpHandTakeId = dbTran.getFirstSQLFieldValue(rsMgr.rowChangeSqlParse(selSql2));

                        if (BasicStringUtil.isNotNullString(tmpHandTakeId))
                        {
                            tmpAjxxMap.put("HANDTAKE_CHILD_ID", tmpHandTakeId);

                            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(rsMgr.rowChangeSqlParse(updAjCodeSql1), tmpAjxxMap)))
                            {
                                if (dbTran.ExecuteUpdateOnlyoneSQL(rsMgr.rowChangeSqlParse(updAjCodeSql2)))
                                {
                                    bRet = true;
                                }
                                else
                                {
                                    bRet = false;
                                    this.actionMessage = rsMgr.rowChangeSqlParse("更新交接单【{:def.UP_WKBL}】已交档数量失败!");
                                    break;
                                }
                            }
                            else
                            {
                                bRet = false;
                                this.actionMessage = BasicParamString.getParseString("更新档案条码【{:AJ_CODE}】的状态失败!", tmpAjxxMap);
                                break;
                            }
                        }
                        else
                        {
                            bRet = false;
                            this.actionMessage = rsMgr.rowChangeSqlParse("获取交接单【{:def.UP_WKBL}】当前交档顺序号失败!");
                            break;
                        }
                    }

                    if (bRet)
                    {
                        rsMgr.tmpValueMap.put("SUCC_COUNT", succCount);
                        rsMgr.tmpValueMap.put("FAIL_COUNT", failCount);
                    }
                }
                else {
                    this.actionMessage = "不存在符合条件的已复核档案!";
                }
            } else {
                this.actionMessage = "获取已经复核的数据失败!";
            }
        } else {
            this.actionMessage = rsMgr.rowChangeSqlParse("选择类型与交接单【{:def.UP_WKBL}】指定类型不符,添加失败!");
        }
        return bRet;
    }
}