package nkgjj.ajax.action;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import nkgjj.ajax.util.BusinessUtil;
import nkgjj.ajax.util.OperatorLog;
import nkgjj.ajax.util.baowenLog;
import nkgjj.ajax.util.keyinfoLog;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataOverAction implements AjaxJsonInterface {
    private static Logger logger = Logger.getLogger(DataOverAction.class.getName());
    DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DataOverAction.class.getName());

    String operloggerJnxxNo = "50000";
    String operloggerJnxxTitle = "操作记录留痕文件";

    String keyinfoJnxxNo = "60000";
    String keyinfoJnxxTitle = "第三方关键信息留痕文件";

    String baowenJnxxNo = "70000";
    String baowenJnxxTitle = "报文原文文件";

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        actionItem.response.setHeader("Content-type", "text/html;charset=utf-8");
        actionItem.response.setCharacterEncoding("utf-8");

        Map resultMap = new HashMap();
        String initJSONBody = null;
        try {
            initJSONBody = initJSONBody(request);
        } catch (IOException e) {
            e.printStackTrace();
        }
        logger.info("------获取到的参数为：" + initJSONBody);
        //解密链接参数

        Map retMap = new HashMap();
        if (BasicStringUtil.isNotNullString(initJSONBody)) {

            Map jsonDataMap = JSONObject.fromObject(initJSONBody);

            String ywlsh = (String) jsonDataMap.get("ywlsh");
            String ywlxdm = (String) jsonDataMap.get("ywlxdm");
            String czgyzh = (String) jsonDataMap.get("czgyzh");
            String xmlBase = (String) jsonDataMap.get("czjl");

            String ajType = BusinessUtil.getAjTypeByBusiness(ywlxdm);
            String ajCode = BusinessUtil.getAjCode(ajType, ywlsh);
            if (BasicStringUtil.isNotNullString(ywlsh, ywlxdm, xmlBase, ajType, ajCode)) {
                if (checkDateOver(ajCode, ywlsh, ywlxdm, xmlBase, ajType)) {
                    resultMap.put("code", "1");
                    resultMap.put("message", ajCode + ";完结业务成功");
                    logger.info("完结业务成功/ajcode为：" + ajCode);
                } else {
                    resultMap.put("code", "0");
                    resultMap.put("message", ajCode + ";完结业务失败");
                    logger.error("完结业务失败/ajcode为：" + ajCode);
                }
            } else {
                retMap.put("code", "0");
                retMap.put("message", "部分参数为空，ywlsh：" + ywlsh + "，ywlxdm：" + ywlxdm + "，czjl：" + xmlBase + "，ajType：" + ajType + "，ajCode：" + ajCode);
                logger.error("部分参数为空，ywlsh：" + ywlsh + "，ywlxdm：" + ywlxdm + "，czjl：" + xmlBase + "，ajType：" + ajType + "，ajCode：" + ajCode);
            }

        } else {
            retMap.put("code", "0");
            retMap.put("message", "10016---接收到的信息为空！");
            logger.error("10016---接收到的信息为空！");
        }
        actionItem.setAjaxReturnMap(resultMap);
        return true;
    }

    private boolean checkDateOver(String ajCode, String ywlsh, String ywlxdm, String xmlBase, String ajType) {
        boolean flag = false;

        if (BasicStringUtil.isNullString(dbTran.getFirstSQLFieldValue("select field01 from BS_DZDA_OVER_INFO where field01 ='" + ywlsh + "' and business_code = '" + ywlxdm + "' "))) {
            String insql = "insert into BS_DZDA_OVER_INFO (field01,business_code) values('" + ywlsh + "','" + ywlxdm + "')";
            if (dbTran.ExecuteUpdateOnlyoneSQL(insql)) {
                logger.info("插入数据完结表成功！");
            } else {
                logger.info("插入数据完结表失败！");
            }
        } else {
            logger.info("完结表已存在该条数据！");
        }

        //档案进行完结
        String updatesql = "update loan_main_ajxx set over_flag = 1 where aj_Code = '" + ajCode + "'";
        if (dbTran.ExecuteUpdateOnlyoneSQL(updatesql)) {
            flag = true;
            logger.info("更新档案完结状态成功，ajCode：" + ajCode);
        } else {
            flag = false;
            logger.error("###更新档案完结状态失败###，sql：" + updatesql + "");
        }


        /*//纸质档案标记
        Map paperjnxxMap = dbTran.ExecuteSelectAllSQL("select id from loan_main_ajxxname where is_have_paper = '1' and aj_type = " + ajType);
        Map paperjnxx = null;
        if (paperjnxxMap.size() > 1) {
            for (int k = 1; k < paperjnxxMap.size(); k++) {
                paperjnxx = (Map) paperjnxxMap.get(String.valueOf(k));
                String jnxxNo = (String) paperjnxx.get("ID");
                String fileNum = dbTran.getFirstSQLFieldValue("select file_num from  where aj_code = '" + ajCode + "' and jnxx_no = " + jnxxNo + " and file_num > 0");
                if (BasicStringUtil.isNotNullString(fileNum)) {
                    String updatesql = "update loan_main_ajxx set paper_flag = '1' where aj_code = '" + ajCode + "' ";
                    if (dbTran.ExecuteUpdateOnlyoneSQL(updatesql)) {
                        logger.info("标记该笔档案有纸质收件成功！");
                    } else {
                        logger.error("标记该笔档案有纸质收件失败！！sql:" + updatesql);
                    }
                } else {
                    logger.info("该档案无纸质收件！");
                }
            }
        } else {
            logger.info("该类型文件无纸质收件！");
        }*/

        //处理完结三个类型文件
        String seloversql = "SELECT OPERATORlogger_FLAG,KEYINFOlogger_FLAG,BAOWENlogger_FLAG FROM BS_DZDA_OVER_INFO where field01 ='" + ywlsh + "' and business_code = '" + ywlxdm + "'";
        Map flagMap = dbTran.getSelectSQLFieldMap(seloversql);
        System.out.println("seloversql----------------"+seloversql);

        System.out.println("flagMap----------------"+flagMap);
        //操作记录留痕
        if ("0".equals(flagMap.get("OPERATORLOGGER_FLAG"))) {
            String seljnxxNo = dbTran.getFirstSQLFieldValue("select jnxx_no from  where aj_code = '" + ajCode + "' and jnxx_no = '" + operloggerJnxxNo + "' ");
            if (BasicStringUtil.isNullString(seljnxxNo)) {
                if (createJnxx(ajCode, operloggerJnxxNo, operloggerJnxxTitle, dbTran)) {
                    logger.info("创建操作留痕目录成功！");
                } else {
                    logger.info("创建操作留痕目录失败！ajCode：" + ajCode + ",keyinfoJnxxNo:" + operloggerJnxxNo);
                    return false;
                }
            } else {
                logger.info("操作留痕目录已创建！");
            }
            //pdf文件生成并签章
            OperatorLog operlogger = new OperatorLog();
            boolean czflag = operlogger.RecordsOperatorLog(ajCode, ywlsh, ywlxdm, operloggerJnxxNo, xmlBase);
            if (czflag) {
                //操作留痕成功，下面进行第三方关键信息归档
                logger.info("---操作留痕成功---");
                String updsql = "update BS_DZDA_OVER_INFO set OPERATORlogger_FLAG = '1' where field01 = '" + ywlsh + "' and business_code = '" + ywlxdm + "'";
                if (dbTran.ExecuteUpdateOnlyoneSQL(updsql)) {
                    flag = true;
                    logger.info("---完结接口，更新档案操作留痕成功---");
                } else {
                    logger.error("---更新OPERATORlogger_FLAG失败！---");
                }
            } else {
                logger.error("###操作留痕失败###");
            }

        }

        //报文原文留痕
        List uuidList = null;
        if ("0".equals(flagMap.get("BAOWENLOGGER_FLAG"))||"0".equals(flagMap.get("KEYINFOLOGGER_FLAG"))) {
            String seljnxxNo = dbTran.getFirstSQLFieldValue("select jnxx_no from  where aj_code = '" + ajCode + "' and jnxx_no = '" + baowenJnxxNo + "' ");
            if (BasicStringUtil.isNullString(seljnxxNo)) {
                if (createJnxx(ajCode, baowenJnxxNo, baowenJnxxTitle, dbTran)) {
                    logger.info("创建原始报文留目录成功！");
                } else {
                    logger.info("原始报文留目录失败！ajCode：" + ajCode + ",keyinfoJnxxNo:" + baowenJnxxNo);
                    return false;
                }
            } else {
                logger.info("原始报文留目录已创建！");
            }

            baowenLog baowenlogger = new baowenLog();
            uuidList = baowenlogger.RecordsOperatorLog(ajCode, ywlsh, ywlxdm, baowenJnxxNo);
            if (uuidList.size() > 0 && uuidList != null) {
                logger.info("---原始报文留痕成功---");
                String updsql = "update BS_DZDA_OVER_INFO set BAOWENlogger_FLAG = '1' where field01 = '" + ywlsh + "' and business_code = '" + ywlxdm + "'";
                if (dbTran.ExecuteUpdateOnlyoneSQL(updsql)) {
                    flag = true;
                    logger.info("---完结接口，更新档案原始报文留痕成功---");
                } else {
                    logger.error("---更新BAOWENlogger_FLAG失败！---");
                }

                //关键信息留痕
                if ("0".equals(flagMap.get("KEYINFOLOGGER_FLAG"))) {
                    seljnxxNo = dbTran.getFirstSQLFieldValue("select jnxx_no from  where aj_code = '" + ajCode + "' and jnxx_no = '" + keyinfoJnxxNo + "' ");
                    if (BasicStringUtil.isNullString(seljnxxNo)) {
                        if (createJnxx(ajCode, keyinfoJnxxNo, keyinfoJnxxTitle, dbTran)) {
                            logger.info("创建第三方关键信息留痕目录成功！");
                        } else {
                            logger.error("创建第三方关键信息留痕目录失败！ajCode：" + ajCode + ",keyinfoJnxxNo:" + keyinfoJnxxNo);
                            return false;
                        }
                    } else {
                        logger.info("第三方关键信息留痕目录已创建！");
                    }

                    keyinfoLog keylogger = new keyinfoLog();
                    if (keylogger.RecordsOperatorLog(ajCode, ywlsh, ywlxdm, keyinfoJnxxNo, uuidList)) {
                        logger.info("---第三方关键信息留痕成功---");
                        updsql = "update BS_DZDA_OVER_INFO set KEYINFOlogger_FLAG = '1' where field01 = '" + ywlsh + "' and business_code = '" + ywlxdm + "'";
                        if (dbTran.ExecuteUpdateOnlyoneSQL(updsql)) {
                            flag = true;
                            logger.info("---完结接口，更新档案第三方留痕成功---");
                        } else {
                            logger.error("---更新KEYINFOlogger_FLAG失败！---");
                        }
                    } else {
                        logger.error("---第三方关键信息留痕失败---");
                    }
                }

            } else {
                logger.info("---原始报文留痕失败---");
            }
        }


        return flag;
    }


    //创建目录（操作留痕）
    public boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;

        if (!dbTran.isExistsData("select aj_code from  where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + "")) {
            Map ajxxMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_year,aj_branch,aj_type from loan_main_ajxx where aj_code ='" + ajCode + "'");
            Map jnxxMap = new HashMap();

            jnxxMap.put("JNXX_DATE", ajxxMap.get("AJ_DATE"));
            jnxxMap.put("JNXX_TITLE", jnxxTitle);
            jnxxMap.put("JNXX_NO", jnxxNo);
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT (NVL(MAX(ITEM_ORDER),0)+1) FROM  WHERE AJ_CODE='" + ajCode + "'");
            jnxxMap.put("ITEM_ORDER", itemOrder);
            String insertSql = "insert into  (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}','{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
            insertSql = BasicParamString.getParseString(insertSql, ajxxMap, jnxxMap);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                retFlag = true;
            } else {
                logger.info("-创建目录失败了，insertSql :" + insertSql);
            }
        } else {
            logger.info("案卷：" + ajCode + "目录jnxx_no" + jnxxNo + "已存在，无需创建");
            retFlag = true;
        }

        return retFlag;
    }


    /*public boolean endAj(String aj_code) {
        boolean isSuccess = false;
        String sql = "UPDATE LOAN_MAIN_AJXX SET OVER_FLAG = '1' WHERE AJ_CODE = '" + aj_code + "'";

        isSuccess = DBExecuteMgr.ExecuteUpdateOnlyoneSQL(sql);
        return isSuccess;
    }*/

    private String initJSONBody(HttpServletRequest request) throws IOException//---增加finally 再次进行关流
    {
        StringBuilder sb = null;
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(request.getInputStream(), "UTF-8"));

            String line = null;
            sb = new StringBuilder();
            while ((line = br.readLine()) != null) {
                sb.append(line);
                sb.append("\r\n");
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            br.close();

        }

        return sb.toString();
    }

//    public boolean bisaoOver(String ajCode) {
//        boolean isOver = false;
//        if (BasicStringUtil.isNotNullString(ajCode)) {
//            String selSql = "SELECT JNXX_NO,FILE_NUM FROM  WHERE AJ_CODE = '" + ajCode + "'";
//
//            Map tempMap = null;
//            Map ywTempMap = DBExecuteMgr.ExecuteSelectAllSQL(selSql);
//            for (int i = 1; i < ywTempMap.size(); i++) {
//                String jnxxNo = (String) ((Map) ywTempMap.get(String.valueOf(i))).get("JNXX_NO");
//                String fileNum = (String) ((Map) ywTempMap.get(String.valueOf(i))).get("FILE_NUM");
//
//                tempMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT IS_NEED,DEFAULT_NUMBER FROM LOAN_MAIN_AJXXNAME WHERE ID = " + jnxxNo);
//                if (BasicStringUtil.isNotNullString((String) tempMap.get("IS_NEED"))) {
//                    if (Integer.parseInt((String) tempMap.get("IS_NEED")) >= 1) {
//                        if (Integer.parseInt(fileNum) >= 1)
//                            isOver = true;
//                        else {
//                            return false;
//                        }
//                    } else {
//                        isOver = true;
//                    }
//                } else {
//                    isOver = true;
//                }
//            }
//        } else {
//            isOver = false;
//        }
//        return isOver;
//    }
}