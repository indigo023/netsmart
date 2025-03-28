package netsmart.shanghai.etl;

import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import net.sf.json.JSONObject;
import netsmart.shanghai.util.HttpPostUtil;
import netsmart.sixingjiance.service.SixingCheckService;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自动四性检测
 */
public class AutoSxjcEtl implements EtlCustomRunInterface {

    public static final Logger log = Logger.getLogger(AutoSxjcEtl.class.getName());

    public static String checkAjxxData(String ajCode) {
        Map<Object, Object> resMap = new HashMap<>();
        String userCode = "system";
        log.info("自动归档四性检测-ajCode:" + ajCode);
        String jianceHuanjie = "GD";
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String interceptFlag = "false";
        Map ajMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where aj_code ='" + ajCode + "' ");
        SixingCheckService sixing = new SixingCheckService();
        Map resultMap = sixing.excute(ajMap, interceptFlag, jianceHuanjie, null);
        if ("1".equals(resultMap.get("code"))) {
            String insertSql = null;
            if (jianceHuanjie.equals("GD")) {
                insertSql = "INSERT INTO LOAN_MAIN_MARK_LOG (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME,DO_DESC) select aj_code,'" + userCode + "',aj_name,'100',sysdate,'系统进行四性检测' from loan_main_ajxx where aj_code = '" + ajCode + "' ";
            } else if (jianceHuanjie.equals("BC")) {
                insertSql = "INSERT INTO LOAN_MAIN_MARK_LOG (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME,DO_DESC) select aj_code,'" + userCode + "',aj_name,'100',sysdate,'系统进行四性检测' from loan_main_ajxx where aj_code = '" + ajCode + "' ";
            }
            dbTran.ExecuteUpdateOnlyoneSQL(insertSql);
            List pdfList = new ArrayList();
            if (sixing.sixingJianceMakePdfAndAppend(ajCode, dbTran, jianceHuanjie, pdfList)) {
                if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET SIXING_CHECK_NUMBER= SIXING_CHECK_NUMBER + 1 WHERE AJ_CODE = '" + ajCode + "'"))
                    System.out.println("四性检测次数添加成功！！");
                resMap.put("code", "1");
                resMap.put("message", "获取固化信息数据成功！ajCode：" + ajCode);
            } else {
                System.out.println("四性检测固化失败了！ajCode：" + ajCode);
                resMap.put("code", "0");
                resMap.put("message", "四性检测固化失败了！ajCode：" + ajCode);
            }
        } else {
            resMap.put("code", "0");
            resMap.put("message", "四性检测，操作失败了！");
        }
        String retStr = JSONObject.fromObject(resMap).toString();
        return retStr;
    }

    @Override
    public int etlRun(EtlField etlField) {

        log.info("自动四性检测etl启动...");

        String etlDesc = etlField.getEtlRunDesc();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, AutoSxjcEtl.class.getName());
        String sql;
        String ywlsh = "";
        String ajCode = "";
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("自动四性检测etletl运行备注信息===" + etlDesc);

            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);

            if (!ObjectUtils.isEmpty(paramMap)) {
                ywlsh = paramMap.get("ywlsh");
            } else {
                log.error("自动四性检测etl运行备注信息转换Map失败===" + etlDesc);
            }

            log.info("备注获取结构化数据  = " + paramMap);

        }

        if (BasicStringUtil.isNotNullString(ywlsh)) {
            sql = "SELECT ID,AJBH FROM YEWU_DETAIL WHERE FLAG = 1 AND SIXING_FLAG=0 AND AJBH IS NOT NULL AND YWDL!='HSGL' AND YWLSH='" + ywlsh + "' ORDER BY YWRQ,ID";
        } else {
            sql = "SELECT ID,AJBH FROM YEWU_DETAIL WHERE FLAG = 1 AND SIXING_FLAG=0 AND AJBH IS NOT NULL AND YWDL!='HSGL' ORDER BY YWRQ,ID";
        }

        log.info("sql:{}" + sql);
        if (util.loadDbData(sql)) {
            Map<String, String> nextMap;
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======自动四性检测etl——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }

                String detaiId = nextMap.get("ID");
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL SET SIXING_FLAG = 5 WHERE SIXING_FLAG = 0 AND ID='" + detaiId + "'")) {
                    log.info("该笔数据已被其他进程任务处理,ID： " + detaiId);
                    continue;
                }

                ajCode = String.valueOf(nextMap.get("AJBH"));
                log.info("准备开始四性检测。。。。ajCode:" + ajCode);
                String sxjc = checkAjxxData(ajCode);
                if (BasicStringUtil.isNotNullString(sxjc)) {
                    String SOURCE_CHECK_FLAG = dbTran.getFirstSQLFieldValue("SELECT SOURCE_CHECK_FLAG FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                    if ("10".equals(SOURCE_CHECK_FLAG)) {
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL SET SIXING_FLAG='1' WHERE ID='" + detaiId + "'");
                    } else if ("20".equals(SOURCE_CHECK_FLAG)) {
                        log.error("该笔档案四性检测未通过，档案编号： " + ajCode);
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL SET SIXING_FLAG='2' WHERE ID='" + detaiId + "'");
                    }
                } else {
                    log.error("档案" + ajCode + "四性检测请求异常！返回结果：   " + sxjc);
                }
                log.info("ajCode:" + ajCode+"，四性检测完成。");
            }
        }
        return 1;
    }


}
