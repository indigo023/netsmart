package tangshan.webservice;

import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.Map;

/**
 * @author Administrator
 */
public class GuiDangToVerifyBusinessCode {
    private Logger logger = Logger.getLogger(GuiDangToVerifyBusinessCode.class.getName());
    private String dbconn = systemConfigMgr.getConfigString("dbconfigs.dbconn");
    private String codes = systemConfigMgr.getConfigString("dbconfigs.code");
    private String currentSchema = systemConfigMgr.getConfigString("dbconfigs.currentSchema");

    public boolean verifyBusinessCode(String ywlxdm) {
        String insertSql = "";
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfdbTran = new cnfDBExecuteTranMgr(dbconn);
        boolean existsData = dbTran.isExistsData("select business_code from basic_doc_business where business_code = '" + ywlxdm + "'");
        if (!existsData) {
            Map fieldMap = cnfdbTran.getSelectSQLFieldMap("select ID,PARENT_ID,YWLXDM,YWLXMC from "+ currentSchema + ".view_ywlxdm where YWLXDM = '" + ywlxdm + "'");
            String parentId = (String)fieldMap.get("PARENT_ID");
            existsData = dbTran.isExistsData("select ywdldm from basic_doc_info where ywdldm = '" + parentId + "'");
            if (!existsData) {
                logger.info("======当前业务类型代码的业务大类不存在，进行业务代码创建=====");
                Map sqlFieldMap = cnfdbTran.getSelectSQLFieldMap("select ID,PARENT_ID,YWLXDM,YWLXMC from " + currentSchema + ".view_ywlxdm where id ='" + parentId + "'");

                Map docMap = dbTran.getSelectSQLFieldMap(" select id,ownstring,LEVELS,PARENT_ID from basic_doc_info where  id  = '"+ codes + "'");
                String newId = dbTran.getSequence("S_BASIC_DOC_INFO");
                insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME,LEVELS,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE,YWDLDM,YWDLMC,BUSINESS_CODE)" + "VALUES " + "( '" + newId + "','" + docMap.get("ID") + "','" + docMap.get("OWNSTRING") + newId + "-','" + newId + "','" + sqlFieldMap.get("YWLXMC")
                        + "',  '2',  'YW','02',2,0,'" + parentId + "','" + sqlFieldMap.get("YWLXMC") + "','"  + sqlFieldMap.get("YWLXDM") + "')";

                if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                    logger.info("同步业务大类成功！");
                } else {
                    logger.info("同步业务大类失败！" + insertSql);
                    return false;
                }
            }
            //进行业务类型代码添加

            // 判断业务小类是否存在
            if (!dbTran.isExistsData("select business_code from basic_doc_business where business_code = '" + ywlxdm + "' and doc_id in (select id from basic_doc_info) ")) {
                // 如果该业务小类并不存在，那么我们就先清理掉可能存在的废数据，然后开始添加。
                dbTran.ExecuteUpdateSQL("delete from basic_doc_business where business_code = '" + ywlxdm + "'");

                if (makeBusinessCode(ywlxdm,(String) fieldMap.get("YWLXMC"),dbTran,parentId)) {
                    logger.info("业务小类同步成功！");
                } else {
                    logger.error("同步业务类失败了！businessCode:" + ywlxdm + ";businessName:" + (String) fieldMap.get("YWLXMC") + ";ywdldm:" + parentId + ";ywdlmc:" + (String) fieldMap.get("YWLXMC"));
                    return false;
                }
            }

        }

        return true;
    }




    private boolean sygnBusinessCodeData(DBExecuteTranMgr dbTran, String docId, String businessCode, String businessName) {
        boolean retFlag = false;
        String existSql = "select business_code from basic_doc_business where business_code ='" + businessCode + "'";
        if (!dbTran.isExistsData(existSql)) {
            String businessId = dbTran.getSequence("S_BASIC_DOC_BUSINESS");
            String insertBusinessSql = "insert into basic_doc_business (DOC_ID,BUSINESS_ID,BUSINESS_CODE,BUSINESS_NAME) values (" + docId + "," + businessId + ",'" + businessCode + "','" + businessName + "'  ) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertBusinessSql)) {
                String processCreateId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
                String insertCreateSql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values (" + docId + "," + businessId + "," + processCreateId + ",'create','创建') ";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertCreateSql)) {
                    String paramCreateId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
                    String createParamDesc = "OVER_DATE,BAR_CODE,SOURCE_TYPE,IS_HAVEPAPER,AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,MULTI_JNXX_FLAG,AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANDATE,AJ_SCANMAN,AJ_SCANBRANCH,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,FIELD31,FIELD32,FIELD33,FIELD34,FIELD35,FIELD36,FIELD37,FIELD38,FIELD39,FIELD40 ";
                    String insertCreateCenterSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE )" + " values (" + paramCreateId + "," + docId + "," + businessId + "," + processCreateId
                            + ", 0 , 'AJXX_SQL_FIELD' ,'" + createParamDesc + "',null,0, 'PROCESS' ) ";
                    if (dbTran.ExecuteUpdateOnlyoneSQL(insertCreateCenterSql)) {
                        String processQueryId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
                        String insertQuerySql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values (" + docId + "," + businessId + "," + processQueryId + ",'query','查看') ";
                        if (dbTran.ExecuteUpdateOnlyoneSQL(insertQuerySql)) {
                            String paramQueryId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
                            String insertQueryBeforeSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE )" + " values (" + paramQueryId + "," + docId + "," + businessId + "," + processQueryId
                                    + ", 0 , 'AJXX_SQL_FIELD' ,'FIELD01',null,0, 'PROCESS' ) ";
                            if (dbTran.ExecuteUpdateOnlyoneSQL(insertQueryBeforeSql)) {
                                logger.info("插入business_code相关数据成功！");
                                retFlag = true;
                            } else {
                                logger.error("插入create数据失败了！insertQueryBeforeSql： " + insertQueryBeforeSql);
                            }
                        } else {
                            logger.error("插入query数据失败了insertQuerySql：" + insertQuerySql);
                        }

                    } else {
                        logger.error("插入create执行中的数据失败了：" + insertCreateCenterSql);
                        return false;
                    }
                } else {
                    logger.error("插入craete数据失败了insertCreateSql：" + insertCreateSql);
                }
            } else {
                logger.error("插入business数据失败了！ssql:" + insertBusinessSql);
            }

        } else {
            logger.error("档案类型代码，在档案系统中已经存在了sql：" + existSql);
        }

        return retFlag;
    }

    private boolean makeBusinessCode(String businessCode, String businessName, DBExecuteTranMgr dbTran, String ywdldm) {
        boolean retFlag = false;

        String newId = dbTran.getSequence("S_BASIC_DOC_INFO");
        Map docMap = dbTran.getSelectSQLFieldMap(" select id,PARENT_ID,ownstring,LEVELS from basic_doc_info where ywdldm = '" + ywdldm + "'");
        if (docMap.size() > 0) {
            if (dbTran.beginTran()) {
                String insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME, LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)" + "VALUES " + "( '" + newId + "','" + docMap.get("ID") + "','" + docMap.get("OWNSTRING") + newId + "-'   ,'" + newId + "','" + businessName
                        + "',  '3',  'YW','02',2,0) ";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                    // 业务类basic_doc_info插入成功以后，我们可以开始处理 对应的业务类型代码等表。
                    if (sygnBusinessCodeData(dbTran, newId, businessCode, businessName)) {
                        logger.info("成功插入一条业务类数据！");
                        retFlag = true;
                    } else {
                        logger.error("同步业务类型代码相关数据失败了！");
                    }
                } else {
                    logger.error("插入数据失败了！sql:" + insertSql);
                }

                if (retFlag) {
                    dbTran.commitTran();

                    // 看看当前业务类，下面总共有多少子集。然后好更新leverl 和 has_child
                    String hasChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where parent_id ='" + docMap.get("ID") + "'");
                    String updateHasChildSql = "update basic_doc_info set has_child ='" + hasChild + "' where id = '" + docMap.get("ID") + "'";

                    String allChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where ownstring like ((select ownstring from basic_doc_info where code = '0' )  || '%')");
                    String updateAllChildSql = "update basic_doc_info set has_child ='" + allChild + "' where id = '0'";

                    if (dbTran.ExecuteUpdateOnlyoneSQL(updateHasChildSql) && dbTran.ExecuteUpdateOnlyoneSQL(updateAllChildSql)) {
                        retFlag = true;
                    } else {
                        logger.error("更新业务类的层级数失败了！" + updateHasChildSql);
                        logger.error("更新业务类的层级数失败了！" + updateAllChildSql);
                        return false;
                    }
                } else {
                    dbTran.roolbackTran();
                }

            } else {
                logger.error("开启事物失败了！");
            }

        } else {

            logger.error("档案系统类型定义名称失败！");
        }

        return retFlag;
    }
}
