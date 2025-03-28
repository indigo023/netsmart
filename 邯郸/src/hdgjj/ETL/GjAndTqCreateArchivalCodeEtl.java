package hdgjj.ETL;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.Map;

public class GjAndTqCreateArchivalCodeEtl implements EtlCustomRunInterface {
    //记录日志
    private static final Logger logger = Logger.getLogger(GjAndTqCreateArchivalCodeEtl.class.getName());
    //设置全局变量
    private String dataTable = null;

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("进入生成档号ETL");
        //获取etl执行备注信息
        String etlRunDesc = etlField.etlRunDesc;
        System.out.println("需生成档号大类为"+etlRunDesc);

        String ajTypeSql="SELECT CODE FROM BASIC_DOC_INFO WHERE PARENT_ID IN ("+etlRunDesc+")";
        //连接我们自己的数据库
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        //连接业务系统的数据库
        if (tranMgr.isExistsData(ajTypeSql)){
            if (getCnfTranDate(tranMgr,ajTypeSql)) {

                logger.info("etl完成");
                return 1;

            }else {
                logger.info("etl失败");
                return 0;
            }
        }else {
            logger.info("业务类型有误!sql-"+ajTypeSql);
            return 0;
        }

    }

    private boolean getCnfTranDate(DBExecuteTranMgr tranMgr, String ajTypeSql) {
        boolean flag = false;
        //获取中间表贷款完结已放款的数据
        String cnfSelectSql = "SELECT * FROM LOAN_MAIN_AJXX WHERE FLAG=5 AND AJ_TYPE IN ("+ajTypeSql+") AND DANGHAO IS NULL ORDER BY UPDATE_TIME DESC";
        Map tempMap = null;
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(tranMgr, GjAndTqCreateArchivalCodeEtl.class.getName());
        //对获取的数据进行分页查询
        if (dbFileUtil.loadDbData(cnfSelectSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                tempMap = dbFileUtil.next();
                //开启事务
                if (tranMgr.beginTran()) {
                    if (createDanghaoData(tranMgr, tempMap)) {
                        logger.info("档号生成成功");
                        flag = true;
                    } else {
                        logger.info("AJ_CODE为：" + tempMap.get("AJ_CODE") + "案卷档号生成失败");
                        flag = false;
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

    private boolean createDanghaoData(DBExecuteTranMgr tranMgr,  Map tempMap) {
        boolean flag = false;
        //获取档案编码规则
        String SelectSql = "SELECT REGU_DESC FROM FILE_NUMBER WHERE AJ_TYPE='" + tempMap.get("AJ_TYPE") + "'";
        //获取档案规则里面的所有配置信息
        String reguDesc = tranMgr.getFirstSQLFieldValue(SelectSql);//{:QUANZHONGHAO}-DK.{:AJ_YEAR}-{:AJ_SAVETIME}-{:AJ_BRANCH}-
        if (BasicStringUtil.isNullString(reguDesc)) {
            logger.info("该类型档号未配置");
            return false;
        }
        String danghao = "";//档号
        //获取全综号      表FILE_NUMBER中获取
        tempMap.put("QUANZHONGHAO", "0216");
        //获取档案类型  AJ_TYPE  AJ_YEAR 档案门类代码.年度   表FILE_NUMBER中获取

        //获取保管期限的代码  SELECT RE_PERIOD FROM CNF_DOC_SAVETIME WHERE CODE='{:AJ_SAVETIME}'
        String reriod = tranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT RE_PERIOD FROM CNF_DOC_SAVETIME WHERE CODE='{:AJ_SAVETIME}' ", tempMap));
        if (BasicStringUtil.isNullString(reriod)) {
            logger.info("未查询到此类案卷保存期限,设置默认保存类型为短期:D10");
            reriod = "D10";
        }
        tempMap.put("AJ_SAVETIME", reriod);

        //机构   SELECT SZM FROM BASIC_BRANCH_INFO
        String ajBranch = tranMgr.getFirstSQLFieldValue("SELECT SZM FROM BASIC_BRANCH_INFO  WHERE CODE='" + tempMap.get("AJ_BRANCH") + "'");
        tempMap.put("AJ_BRANCH", ajBranch);


        //查询档案号后面的自增数
        String FIDESC = BasicParamString.getParseString(reguDesc, tempMap);
        String number = database.databaseIDMgr.getFieldNextValue(tranMgr, "FILE_NUMBER", "danghao", "year", FIDESC);
        System.out.println("number:" + number);
        String rs_field = BasicStringUtil.fillLeftString(String.valueOf(number), 4, "0");
        danghao = FIDESC + rs_field;
        System.out.println("档号生成成功：" + danghao);

        //序号
        String xuhao = danghao.substring(danghao.length() - 4);
        //设置档号进入ajxx表
        String updateSel = "UPDATE LOAN_MAIN_AJXX SET DANGHAO ='" + danghao + "' ,FIELD29='" + xuhao + "',FIELD28='" + BasicParamString.getParseString(reguDesc, tempMap) + "'  WHERE AJ_CODE='" + tempMap.get("AJ_CODE") + "'";
        boolean updatesql = tranMgr.ExecuteUpdateOnlyoneSQL(updateSel);
        if (updatesql) {
            System.out.println("档案号插入成功：" + updateSel);
            flag = true;
        } else {
            System.out.println("档案号插入失败：" + updateSel);
            flag = false;
        }

        return flag;
    }
}
