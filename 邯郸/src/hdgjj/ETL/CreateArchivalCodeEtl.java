package hdgjj.ETL;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.Map;

public class CreateArchivalCodeEtl implements EtlCustomRunInterface {
    //记录日志
    private static final Logger logger = Logger.getLogger(CreateArchivalCodeEtl.class.getName());
    //设置全局变量
    private String dataTable = null;

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("进入生成档号ETL");
        //获取备注信息
        //获取etl执行备注信息
        /*Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);
        dataTable = (String) descMap.get("dataTable");
        if (BasicStringUtil.isNullString(dataTable)) {
            logger.info("备注信息表名为空!");
            return 0;
        }*/
        //连接我们自己的数据库
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        //连接业务系统的数据库
        cnfDBExecuteTranMgr cnfTranMgr = new cnfDBExecuteTranMgr("ntgjj");
        if (getCnfTranDate(tranMgr, cnfTranMgr)) {

            logger.info("etl完成");
            return 1;

        }else {
            logger.info("etl失败");
            return 0;
        }
    }

    private boolean getCnfTranDate(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr) {
        boolean flag = false;
        //获取中间表贷款完结已放款的数据
        String cnfSelectSql = "SELECT FIELD01, BUSICODEDES, STATE, TIMESTAMP, FKRQ FROM DKFFB WHERE STATE IS NULL ORDER BY TIMESTAMP";
        Map ywTempMap = null;
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(cnfTranMgr, CreateArchivalCodeEtl.class.getName());
        //对获取的数据进行分页查询
        if (dbFileUtil.loadDbData(cnfSelectSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                ywTempMap = dbFileUtil.next();
                //开启事务
                if (tranMgr.beginTran()) {
                    if (createDanghaoData(tranMgr, cnfTranMgr, ywTempMap)) {
                        logger.info("档号生成成功");
                        if (signCnfTableData(cnfTranMgr, ywTempMap)) {
                            flag = true;
                            logger.info("同步中间表状态成功");
                        } else {
                            logger.info("同步中间表状态失败");
                            flag = false;
                        }

                    } else {
                        flag = false;
                        logger.info("流水号为：" + ywTempMap.get("FIELD01") + "档号生成失败");
                    }
                }
                if (flag) {
                    tranMgr.commitTran();
                } else {
                    tranMgr.rollbackTran();
                }
            }
        } else {
            logger.info("今日无新增数据");
            flag = true;
        }
        return flag;
    }

    //将中间表生成过档号的数据状态修改
    private boolean signCnfTableData(cnfDBExecuteTranMgr cnfTranMgr, Map ywTempMap) {
        boolean signFlag = false;
        String updateSql = "UPDATE DKFFB SET STATE = '1' WHERE FIELD01='" + ywTempMap.get("FIELD01") + "'";
        if (cnfTranMgr.ExecuteUpdateOnlyoneSQL(updateSql)) {
            signFlag = true;
        } else {
            logger.info("更新失败,sql" + updateSql);
        }

        return signFlag;
    }

    private boolean createDanghaoData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map ywTempMap) {
        boolean flag = false;
        String field01 = (String) ywTempMap.get("FIELD01");
        String businessCode = (String) ywTempMap.get("BUSICODEDES");
        if (BasicStringUtil.isNotNullString(field01, businessCode)) {
            ywTempMap.put("BUSINESS_CODE", businessCode);
            if (getAjTypeByBusiness(ywTempMap)) {
                String ajCodeSelectSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01 ='" + field01 + "' AND AJ_TYPE = '" + ywTempMap.get("AJ_TYPE") + "'";
                String ajCode = tranMgr.getFirstSQLFieldValue(ajCodeSelectSql);
                if (BasicStringUtil.isNotNullString(ajCode)) {
                    logger.info("档案编号-" + ajCode);
                    String danflag = tranMgr.getFirstSQLFieldValue("SELECT DANGHAO FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "' ");
                    if (BasicStringUtil.isNotNullString(danflag)) {
                        logger.info("此案卷已有档号");
                        return true;
                    }
                    //根据配置里面的字段去获取对应字段的值来作为档号的一部分
                    Map temMap = tranMgr.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                    //获取档案编码规则
                    String SelectSql = "SELECT REGU_DESC FROM FILE_NUMBER WHERE AJ_TYPE='" + temMap.get("AJ_TYPE") + "'";
                    //获取档案规则里面的所有配置信息
                    String reguDesc = tranMgr.getFirstSQLFieldValue(SelectSql);//{:QUANZHONGHAO}-DK.{:AJ_YEAR}-{:AJ_SAVETIME}-{:AJ_BRANCH}-
                    if (BasicStringUtil.isNullString(reguDesc)) {
                        logger.info("该类型档号未配置");
                        return false;
                    }
                    String danghao = "";//档号
                    //获取全综号      表FILE_NUMBER中获取
                    temMap.put("QUANZHONGHAO", "0216");
                    //获取档案类型  AJ_TYPE  AJ_YEAR 档案门类代码.年度   表FILE_NUMBER中获取

                    //获取保管期限的代码  SELECT RE_PERIOD FROM CNF_DOC_SAVETIME WHERE CODE='{:AJ_SAVETIME}'
                    String reriod = tranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT RE_PERIOD FROM CNF_DOC_SAVETIME WHERE CODE='{:AJ_SAVETIME}' ", temMap));
                    if (BasicStringUtil.isNullString(reriod)) {
                        logger.info("未查询到此类案卷保存期限,设置默认保存类型为短期:D10");
                        reriod = "D10";
                    }
                    temMap.put("AJ_SAVETIME", reriod);

                    //机构   SELECT SZM FROM BASIC_BRANCH_INFO
                    String ajBranch = tranMgr.getFirstSQLFieldValue("SELECT SZM FROM BASIC_BRANCH_INFO  WHERE CODE='" + temMap.get("AJ_BRANCH") + "'");
                    temMap.put("AJ_BRANCH", ajBranch);


                    //查询档案号后面的自增数
                    String FIDESC = BasicParamString.getParseString(reguDesc, temMap);
                    String number = database.databaseIDMgr.getFieldNextValue(tranMgr, "FILE_NUMBER", "danghao", "year", FIDESC);
                    System.out.println("number:" + number);
                    String rs_field = BasicStringUtil.fillLeftString(String.valueOf(number), 4, "0");
                    danghao = FIDESC + rs_field;
                    System.out.println("档号生成成功：" + danghao);

                    //序号
                    String xuhao = danghao.substring(danghao.length() - 4);
                    //设置档号进入ajxx表
                    String updateSel = "UPDATE LOAN_MAIN_AJXX SET DANGHAO ='" + danghao + "' ,FIELD29='" + xuhao + "',FIELD28='" + BasicParamString.getParseString(reguDesc, temMap) + "'  WHERE AJ_CODE='" + ajCode + "'";
                    boolean updatesql = tranMgr.ExecuteUpdateOnlyoneSQL(updateSel);
                    if (updatesql) {
                        System.out.println("档案号插入成功：" + updateSel);
                        flag = true;
                    } else {
                        System.out.println("档案号插入失败：" + updateSel);
                        flag = false;
                    }
                } else {
                    logger.info("AJ_CODE为空");
                }
            } else {
                logger.info("此业务代码未配置---" + ywTempMap.get("BUSINESS_CODE"));
            }
        } else {
            logger.info("FIELD01或BUSICODEDES为空");
        }

        return flag;
    }

    private boolean getAjTypeByBusiness(Map ywTempMap) {
        boolean bRet = false;

        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}')";
        String ajType = DBExecuteMgr.getFirstSQLFieldValue(BasicParamString.getParseString(getAjTypeSql, ywTempMap));
        if (BasicStringUtil.isNotNullString(ajType)) {
            System.out.println(ajType);
            ywTempMap.put("AJ_TYPE", ajType);
            bRet = true;
        }

        return bRet;
    }
}
