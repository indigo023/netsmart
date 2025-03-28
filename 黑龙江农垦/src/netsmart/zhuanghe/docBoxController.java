
package netsmart.zhuanghe;

//import java.sql.Date;

import basic.BasicDateUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.*;
import httpvardefine.SessionDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import storeMgr.boxinfo.roomStackField;
import storeMgr.boxinfo.stackBoxDbTranUtil;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/zhuanghe/docBoxController")
public class docBoxController {

    private Logger logger = Logger.getLogger(docBoxController.class.getName());

    /**
     * 添加档案盒数据
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/addBox", produces = "application/json;charset=UTF-8")
    @ResponseBody
    // public Map<String, Object> addBox(HttpServletRequest request) {
    public String addBox(HttpServletRequest request) {
        boolean flag = false;
        String message = "";


        String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
        String branchcode = (String) request.getSession().getAttribute(SessionDefine.UserBranchCode);

        String minDocType = request.getParameter("DOC_TYPE");
        String boxDesc = request.getParameter("BOX_DESC");
        String saveTime = request.getParameter("SAVE_TIME");
        String boxYear = request.getParameter("BOX_YEAR");// 年度
        String boxId = "";
        System.out.println("保管时间和年度" + saveTime + "---" + boxYear);

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docBoxController.class.getName());

        if (dbTran.beginTran()) {
//			String boxType = dbTran.getFirstSQLFieldValue("SELECT BOXTYPE_DESC FROM BASIC_BOX_TYPE WHERE BOXTYPE_CODE='" + docType + "'");// 档案门类代码
//			String saveCode = dbTran.getFirstSQLFieldValue("SELECT SAVE_CODE FROM CNF_DOC_SAVETIME WHERE CODE='" + saveTime + "'");// 保管期限
//			Map branchMap = dbTran.getSelectSQLFieldMap("SELECT BRANCH_VOLUMN,SHORTNAME FROM BASIC_BRANCH_INFO WHERE CODE='" + branchcode + "'");// 全宗号、机构代码
//			String fieldNextValue = databaseIDMgr.getFieldNextValue(dbTran, "DOC_BOX_WKBL", "ARCHIVE_CODE", "always", branchMap.get("BRANCH_VOLUMN") + "-" + boxType + "·" + boxYear + "-" + saveCode + "-" + branchMap.get("SHORTNAME"));
//			String archiveCode = branchMap.get("BRANCH_VOLUMN") + "-" + boxType + "·" + boxYear + "-" + saveCode + "-" + branchMap.get("SHORTNAME") + "-" + BasicStringUtil.fillLeftString(fieldNextValue, 4, "0");
//			System.out.println(archiveCode);

            String docType = dbTran.getFirstSQLFieldValue("SELECT BOXTYPE_CODE FROM BASIC_BOX_TYPE_CNF WHERE BOXTYPE_MINBOX_CODE='" + minDocType + "'");// 档案盒类别代码

//			System.out.println("2222222222222");
            String date = BasicDateUtil.getCurrentDateString();
            String nextValue = databaseIDMgr.getFieldNextValue(dbTran, "DOC_BOX_WKBL", "BOX_ID", "day", date);

            boxId = "203" + date + BasicStringUtil.fillLeftString(nextValue, 3, "0");

            boxDesc = BasicStringUtil.isNullString(boxDesc) ? "常规档案" : boxDesc;

            DbFieldSqlUtil dbField = new DbFieldSqlUtil("DOC_BOX_WKBL");
            dbField.addInsertField(new DbField("BOX_ID", boxId));
            dbField.addInsertField(new DbField("BOX_DATE", date));
            dbField.addInsertField(new DbField("BOX_YEAR", boxYear));
            dbField.addInsertField(new DbField("DOC_TYPE", docType));
            dbField.addInsertField(new DbField("DOC_COUNT", "0", "NUMBER"));
            dbField.addInsertField(new DbField("BRANCH_CODE", branchcode));
            dbField.addInsertField(new DbField("BOX_DESC", boxDesc));
            dbField.addInsertField(new DbField("BOX_FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("MAX_COUNT", "0", "NUMBER"));
            dbField.addInsertField(new DbField("CREATEMAN", userCode));
            dbField.addInsertField(new DbField("MINBOX_TYPE", minDocType));

//			System.out.println("3333333333333333333333");

            String archiveCode = "";
            // 自动立卷的业务，生成档号的前半部分。
            Map boxDataMap = new HashMap();
            boxDataMap.put("DOC_TYPE", docType);
            boxDataMap.put("BOX_YEAR", boxYear);
            boxDataMap.put("BRANCH_CODE", branchcode);
            String danghaoPart = getDangHaoPart(boxDataMap, dbTran);
            if (BasicStringUtil.isNotNullString(danghaoPart)) {
                String fieldNextValue = databaseIDMgr.getFieldNextValue(dbTran, "DOC_BOX_WKBL", "ARCHIVE_CODE", "always", danghaoPart);
                archiveCode = danghaoPart + BasicStringUtil.fillLeftString(fieldNextValue, 4, "0");
            } else {
                flag = false;
                message = "该档案盒类型，未在archive_regulation表中注册档案号生成规则，请联系管理员！";
            }

            logger.info("创建档案时，盒子档号为：" + archiveCode);
            dbField.addInsertField(new DbField("ARCHIVE_CODE", archiveCode));


            // 如果是序时归档，那么就不需要进行按库房具体位置上架操作。
            if ("0".equals(dbTran.getFirstSQLFieldValue("select guidang_type from basic_box_type where boxtype_code = '" + docType + "' "))) {
                //这个是自动上架。
                stackBoxDbTranUtil localstackBoxUtil = new stackBoxDbTranUtil(dbTran);
                System.out.println("branchcode:" + branchcode + ",minDocType:" + minDocType);
                roomStackField localroomStackField = localstackBoxUtil.getBoxStackInfo(branchcode, minDocType);
                System.out.println(localstackBoxUtil.getMessage());
                if (localroomStackField != null) {
                    dbField.addInsertField(new DbField("ROOM_ID", localroomStackField.getRoomId()));
                    dbField.addInsertField(new DbField("STACK_ID", localroomStackField.getStackId()));
                    dbField.addInsertField(new DbField("STACK_BACK", localroomStackField.getStackBack()));
                    dbField.addInsertField(new DbField("STACK_ROW", localroomStackField.getStackRow()));
                    dbField.addInsertField(new DbField("STACK_COL", localroomStackField.getStackCol()));
                    dbField.addInsertField(new DbField("BOX_POS", localroomStackField.stackBoxPlace));
                    if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                        flag = true;
                    } else {
                        logger.error("添加档案盒失败!" + dbField.getInsertSql());
                        message = "添加档案盒失败!";
                    }
                } else {
                    message = "获取档案架位置失败!";
                    logger.error("获取档案架位置失败!");
                }
            } else {
                //这个不是自动上架。
                if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    flag = true;
                } else {
                    logger.error("添加档案盒失败!002" + dbField.getInsertSql());
                    message = "添加档案盒失败002!";
                }
            }

            boolean meFlag = setLately(boxId, request, dbTran);
            message = meFlag ? "添加档案盒成功" : "加入最近操作失败002";
        } else {
            logger.error("开启数据库事物失败了！");
        }

        if (flag) {
            dbTran.commitTran();
        } else {
            dbTran.roolbackTran();
        }


        Map<String, Object> result = new HashMap<String, Object>();
        logger.info("message:" + message);
        result.put("boxid", boxId);
        result.put("message", message);
        result.put("flag", flag);
        return JSONObject.fromObject(result).toString();
    }

    /**
     * 档案装盒
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/addDocToBox", produces = "application/json;charset=UTF-8")
    @ResponseBody
    // public Map<String, Object> addDocToBox(HttpServletRequest request) {
    public String addDocToBox(HttpServletRequest request) {
        String boxId = request.getParameter("boxId");
        String ajxxData = request.getParameter("ajxxData");

        boolean flag = true;
        String message = "";

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docBoxController.class.getName());

        if (dbTran.isExistsData("SELECT BOX_FLAG FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "' AND BOX_FLAG IN (0,1)")) {
//			String boxType = dbTran.getFirstSQLFieldValue("SELECT DOC_TYPE FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'");
            Map boxMap = dbTran.getSelectSQLFieldMap("SELECT * FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'");
            String boxType = (String) boxMap.get("DOC_TYPE");
            String docType = "";
            String[] split = ajxxData.split(",");

            for (int i = 0; i < split.length; i++) {
                docType = dbTran.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + split[i] + "' and flag =20 ");

                if (BasicStringUtil.isNotNullString(docType)) {
                    // 类型判断
                    if (dbTran.isExistsData("SELECT BOXTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE='" + boxType + "' AND DOCTYPE_CODE='" + docType + "'")) {
                        // 类型判断成功后，继续判断该类型是否是 手动立卷，如果该类型档案是手动立卷，那么就不允许
                        // 批量装盒和扫码装盒。只能以卷装盒了。 --auto_archive_flag=1 就是需要自动立卷生成档号。
                        if (dbTran.isExistsData("select code from basic_doc_info where code ='" + docType + "' and auto_archive_flag =0 ")) {
                            flag = false;
                            message = "该笔档案'" + split[i] + "'类型为手动立卷类型(auto_archive_flag=0)，只能以卷(册)装盒！";
                            break;
                        }
                    } else {
                        flag = false;
                        message = "档案盒【" + boxId + "】不能装该" + split[i] + "类型档案，请重新选择！";
                        break;
                    }
                } else {
                    flag = false;
                    message = "该档案" + split[i] + "状态不对，请核实该笔案卷是否已经装盒！";
                    break;
                }


            }

            /// ----------------------------------------------------------------------------------
            // 需求又有变动。在装盒的时候，任何类型包括贷款类型，都不需要生成档号。
            // 原来搞这一段代码，是因为现场要求 贷款档案在装盒时，生成档号。现在又不需要了。
            /*
             * for (int i = 0; i < split.length; i++) { docType = dbTran.
             * getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='"
             * + split[i] + "'");
             *
             * CreateDangHaoUtil cdh = new CreateDangHaoUtil(); String danghao =
             * cdh.getDangHaoData(split[i], dbTran);
             *
             * if (BasicStringUtil.isNotNullString(danghao)) { flag = true; }
             * else { logger.info("创建档号失败了！"); message = "档案【" + split[i] +
             * "】档号创建失败了！"; flag = false; break; } }
             */
            /// ----------------------------------------------------------------------------------

            if (flag) {
                String docCount = "";
                if (dbTran.beginTran(docBoxController.class.getName())) {
                    Map ajxxMap = null;
                    Map boxDataMap = null;
                    String ROOM_ID = null;
                    String STACK_ID = null;
                    String STACK_BACK = null;
                    String STACK_ROW = null;
                    String STACK_COL = null;
                    String BOX_POS = null;
					String AJ_ROOM = null;
					String STACK_SIDE = null;
					for (int i = 0; i < split.length; i++) {
//						Map boxMap = dbTran.getSelectSQLFieldMap("select * from doc_box_wkbl where box_id = '"+boxId+"' ");
//						docCount = (String) boxMap.get("DOC_COUNT");
                        boxDataMap = dbTran.getSelectSQLFieldMap("SELECT DOC_COUNT,ARCHIVE_MIN_CODE,ARCHIVE_MAX_CODE,BOX_ID,ROOM_ID,STACK_ID,STACK_BACK,STACK_ROW,STACK_COL,BOX_POS FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'");
                        docCount = (String) boxDataMap.get("DOC_COUNT");
                        ROOM_ID = (String) boxDataMap.get("ROOM_ID");
						STACK_ID = (String) boxDataMap.get("STACK_ID");
						STACK_BACK = (String) boxDataMap.get("STACK_BACK");
						STACK_ROW = (String) boxDataMap.get("STACK_ROW");
						STACK_COL = (String) boxDataMap.get("STACK_COL");
						BOX_POS = (String) boxDataMap.get("BOX_POS");

                        int number = BasicNumberUtil.getNumber(docCount) + 1;
						AJ_ROOM = dbTran.getFirstSQLFieldValue("SELECT NAME ROOM_NAME FROM BASIC_ROOM_INFO WHERE ID='" + ROOM_ID + "'");
						STACK_SIDE = dbTran.getFirstSQLFieldValue("SELECT '['||NAME||']'||(SELECT (case "+STACK_BACK+" when 0 then 'A面' when 1 then 'B面'  end) from dual) STACK_SIDE FROM BASIC_ROOM_INFO WHERE ID='"+STACK_ID+"'");
						AJ_ROOM=AJ_ROOM+STACK_SIDE+STACK_ROW+"行"+STACK_COL+"列"+BOX_POS+"号";

						System.out.println("库房位置为:"+AJ_ROOM);
                        if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FLAG=30,AJ_ROOM='"+AJ_ROOM+"',BOX_WKBL='" + boxId + "',BOX_DOC_POS= " + number + " WHERE AJ_CODE='" + split[i] + "'")) {
                            if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_BOX_WKBL SET DOC_COUNT=DOC_COUNT+1,BOX_FLAG=1 WHERE BOX_ID='" + boxId + "'")) {
                                // 获取当前案卷的档号。然后判断当前档号与盒子上的档号比大小。更新最小和最大值。
                                ajxxMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_no,dang_hao from loan_main_ajxx where aj_code ='" + split[i] + "'");
                                String dangHao = (String) ajxxMap.get("DANG_HAO");
                                if (setMinMaxArchive(boxDataMap, dangHao, dbTran)) {
                                    // 20210806添加档案全周期记录
                                    String userCode = dbTran.getFirstSQLFieldValue("select createman from DOC_BOX_WKBL where box_id = '" + boxId + "'");
                                    String insql = "insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) " + "select aj_code,'" + userCode + "',aj_name,'60',sysdate from loan_main_ajxx where AJ_CODE='" + split[i] + "'";
                                    if (!dbTran.ExecuteUpdateOnlyoneSQL(insql)) {
                                        logger.info("操作日志插入案卷装盒信息失败！");
                                    }
                                    flag = true;
                                } else {
                                    flag = false;
                                    message = "更新档案盒的最大和最小档号失败了！";
                                    logger.error("更新档案盒的最大和最小档号失败了！");
                                    break;
                                }

                            } else {
                                flag = false;
                                message = "装盒失败，更改档案盒内档案数量失败！";
                                logger.error("装盒失败，更改档案盒内档案数量失败！");
                                break;
                            }
                        } else {
                            flag = false;
                            message = "档案装盒失败，修改档案装盒和盒号执行失败！";
                            logger.error("档案装盒失败，修改档案装盒和盒号执行失败！");
                            break;
                        }
                    }
                }

                if (flag) {
                    dbTran.commitTran();
                } else {
                    dbTran.rollbackTran();
                    message = "档案装盒失败！";
                }

            } else {
                if (BasicStringUtil.isNullString(message)) {
                    message = "档案盒【" + boxId + "】装盒失败！";
                }
            }


            if (flag) {
                flag = setLately(boxId, request, dbTran);
                message = flag ? "" : "加入最近操作失败";
            }
        } else {
            flag = false;
            message = "该档案盒为已封装档案盒，请先解封！";
        }

        Map<String, Object> result = new HashMap<String, Object>();

        result.put("flag", flag);
        result.put("message", message);

        return JSONObject.fromObject(result).toString();
    }


    //天天变、天天改，根据盒子内的档案，自动更新盒内档号操作，又舍弃了！
    private void tiantianbian(Map boxMap, DBExecuteTranMgr dbTran, String[] split, String boxId, boolean flag, String message) {

//		// 自动立卷的业务，生成档号的前半部分。
//		String danghaoPart = getDangHaoPart(boxMap, dbTran);
//		if (BasicStringUtil.isNotNullString(danghaoPart))
//		{

//		} else
//		{
//			flag = false;
//			message = "该档案盒类型，未在archive_regulation表中注册档案号生成规则，请联系管理员！";
//		}


    }

    private boolean setMinMaxArchive(Map boxDataMap, String dangHao, DBExecuteTranMgr dbTran) {
        String minArchive = (String) boxDataMap.get("ARCHIVE_MIN_CODE");
        String maxArchive = (String) boxDataMap.get("ARCHIVE_MAX_CODE");
        if (BasicStringUtil.isNotNullString(minArchive, maxArchive)) {

            if (BasicStringUtil.isNullString(dangHao)) {
                dangHao = minArchive;
            }

            if (dangHao.compareTo(maxArchive) > 0) {
                maxArchive = dangHao;
            }

            if (dangHao.compareTo(minArchive) < 0) {
                minArchive = dangHao;
            }
        } else {
            minArchive = dangHao;
            maxArchive = dangHao;
        }

        if (dbTran.ExecuteUpdateOnlyoneSQL("update doc_box_wkbl set ARCHIVE_MIN_CODE='" + minArchive + "' , ARCHIVE_MAX_CODE='" + maxArchive + "' where box_id ='" + boxDataMap.get("BOX_ID") + "'")) {
            return true;
        } else {
            logger.error("更新档案盒的最大和最小档号失败了！" + "update doc_box_wkbl set ARCHIVE_MIN_CODE='" + minArchive + "' , ARCHIVE_MAX_CODE='" + maxArchive + "' where box_id ='" + boxDataMap.get("BOX_ID") + "'");
            return false;
        }

    }

    private String getDangHaoPart(Map boxMap, DBExecuteTranMgr dbTran) {
        logger.info("获取档号相关配置信息！");
        String dangPart = "";
        // 档案盒信息
        Map dataAllMap = dbTran.ExecuteSelectAllSQL("select * from archive_regulation where aj_type ='" + boxMap.get("DOC_TYPE") + "' and regu_type is null order by item_order");
        if (dataAllMap.size() > 1) {
            Map tempMap = new HashMap();
            for (int i = 1; i < dataAllMap.size(); i++) {
                tempMap = (Map) dataAllMap.get(String.valueOf(i));
                dangPart = dangPart + (String) tempMap.get("REGU_DESC");
            }

            Map dataMap = new HashMap();
            String damlCode = dbTran.getFirstSQLFieldValue("select type_code from basic_box_type where boxtype_code ='" + boxMap.get("DOC_TYPE") + "'");
//			String saveTime = dbTran.getFirstSQLFieldValue("select ws_type from basic_box_type where boxtype_code = '"+boxMap.get("DOC_TYPE")+"' ");
            String saveTime = dbTran.getFirstSQLFieldValue("select SAVE_CODE from CNF_DOC_SAVETIME where code = (select ws_type from basic_box_type where boxtype_code = '" + boxMap.get("DOC_TYPE") + "' )  ");

            dataMap.put("DAML", damlCode);
            dataMap.put("AJ_BRANCH", boxMap.get("BRANCH_CODE"));
            dataMap.put("AJ_YEAR", boxMap.get("BOX_YEAR"));
            dataMap.put("AJ_SAVETIME", saveTime);

            dangPart = BasicParamString.getParseString(dangPart, dataMap);
        }
        logger.info("获取档号相关配置信息！dangPart：" + dangPart);
        return dangPart;
    }

    @SuppressWarnings({"unchecked"})
    @RequestMapping(value = "/getBoxInfo", produces = "application/json;charset=UTF-8")
    @ResponseBody
    // public Map getBoxInfo(HttpServletRequest request, Model model) {
    public String getBoxInfo(HttpServletRequest request, Model model) {
        String boxId = request.getParameter("boxId");

        Map result = new HashMap();
        Map fieldMap = DBExecuteMgr
                .getSelectSQLFieldMap("SELECT BOX_ID,(SELECT BOXTYPE_NAME FROM BASIC_BOX_TYPE WHERE BOXTYPE_CODE=TRIM(T.DOC_TYPE)) AS BOX_TYPE,ARCHIVE_CODE,DOC_COUNT,BOX_DESC,BOX_FLAG,ROOM_ID,STACK_ID,STACK_BACK,STACK_ROW,STACK_COL,BOX_POS FROM DOC_BOX_WKBL T WHERE BOX_ID='" + boxId + "'");

        String ajRoom = DBExecuteMgr.getFirstSQLFieldValue(BasicParamString.getParseString(
                "SELECT (SELECT NAME FROM BASIC_ROOM_INFO WHERE ID='{:ROOM_ID}')||(SELECT NAME FROM BASIC_ROOM_INFO WHERE ID='{:STACK_ID}')||(SELECT (CASE {:STACK_BACK} WHEN 0 THEN 'A面' WHEN 1 THEN 'B面' END) FROM DUAL) || '{:STACK_COL}列' || '{:STACK_ROW}行' || '{:BOX_POS}号' BOX_LOCATION FROM DOC_BOX_WKBL WHERE BOX_ID='"
                        + boxId + "'",
                fieldMap));

        String boxFlag = (String) fieldMap.get("BOX_FLAG");
        String box = "";
        if ("0".equals(boxFlag)) {
            box = "空盒";
        } else if ("1".equals(boxFlag)) {
            box = "未满";
        } else if ("2".equals(boxFlag)) {
            box = "已满";
        }

        if (fieldMap != null && fieldMap.size() > 0) {
            result.putAll(fieldMap);
            result.put("flag", true);
            result.put("BOX_PLACE", ajRoom);
            result.put("BOX_FLAG_DESC", box);
        } else {
            result.put("flag", false);
        }

        // return result;
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = "/rolBox", produces = "application/json;charset=UTF-8")
    @ResponseBody
    // public Map<String, Object> rolBox(HttpServletRequest request) {
    public String rolBox(HttpServletRequest request) {
        boolean flag = false;

        String boxId = request.getParameter("boxId");

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docBoxController.class.getName());

        Map<String, Object> result = new HashMap<String, Object>();

        if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_BOX_WKBL SET BOX_FLAG=1 WHERE BOX_ID='" + boxId + "'")) {
            flag = setLately(boxId, request, dbTran);
            result.put("msg", flag ? "" : "加入最近操作失败");
        }

        result.put("flag", flag);

        // return result;
        return JSONObject.fromObject(result).toString();
    }

    /**
     * 封装档案盒
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/subBox", produces = "application/json;charset=UTF-8")
    @ResponseBody
    // public Map<String, Object> subBox(HttpServletRequest request) {
    public String subBox(HttpServletRequest request) {
        boolean flag = false;

        String boxId = request.getParameter("boxId");

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docBoxController.class.getName());
        Map<String, Object> result = new HashMap<String, Object>();
        String DOC_COUNT = dbTran.getSelectSQLFieldValue("SELECT DOC_COUNT FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'", "DOC_COUNT");
        int count = Integer.parseInt(DOC_COUNT);

        if (count == 0) {
            result.put("flag", false);
            result.put("msg", "档案盒没有装入档案，不能封盒");
//            return result;
            return JSONObject.fromObject(result).toString();
        }

        if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_BOX_WKBL SET BOX_FLAG=2 WHERE BOX_ID='" + boxId + "'")) {
            flag = setLately(boxId, request, dbTran);
            result.put("msg", flag ? "" : "加入最近操作失败");
        }

        result.put("flag", flag);

        // return result;
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = "/updateAjxx", produces = "application/json;charset=UTF-8")
    @ResponseBody
    // public Map updateAjxx(HttpServletRequest request, Model model) {
    public String updateAjxx(HttpServletRequest request, Model model) {
        String ajCode = request.getParameter("AJ_CODE");
        String message = "";
        boolean flag = false;

        if (DBExecuteMgr.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'")) {
            if (!DBExecuteMgr.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "' AND FLAG=30")) {
                if (DBExecuteMgr.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "' AND FLAG=20")) {
                    if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET VER_STRING=2 WHERE AJ_CODE='" + ajCode + "'")) {
                        flag = true;
                    } else {
                        message = "加入待装盒失败！";
                    }
                } else {
                    message = "该档案不是已接收状态！";
                }
            } else {
                message = "该档案已装盒！";
            }
        } else if (DBExecuteMgr.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE HANDTAKE_WKBL='" + ajCode + "'")) {
            if (!DBExecuteMgr.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE HANDTAKE_WKBL='" + ajCode + "' AND FLAG=30")) {
                if (DBExecuteMgr.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE HANDTAKE_WKBL='" + ajCode + "' AND FLAG=20")) {
                    if (DBExecuteMgr.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET VER_STRING=2 WHERE HANDTAKE_WKBL='" + ajCode + "'") > 0) {
                        flag = true;
                    } else {
                        message = "加入待装盒失败！";
                    }
                } else {
                    message = "该交接单不是已接收状态！";
                }
            } else {
                message = "该交接单下档案已装盒！";
            }
        } else {
            message = "该交接单条码或档案条码不存在，请确认条码是否正确！";
        }

        Map<String, Object> result = new HashMap<String, Object>();

        result.put("flag", flag);
        result.put("message", message);

        // return result;
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = "/delLately", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public Boolean delLately(HttpServletRequest request) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docBoxController.class.getName());
        Boolean flag = false;
        String boxId = request.getParameter("boxId");
        if (BasicStringUtil.isNullString(boxId) && !dbTran.beginTran()) {
            return flag;
        }
        String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
        String[] boxIdArr = boxId.split(",");
        System.out.println(boxIdArr);
        for (int i = 0, l = boxIdArr.length; i < l; i++) {
            boxId = boxIdArr[i];
            StringBuffer sb = new StringBuffer();
            sb.append("UPDATE DOC_BOX_WKBL ");
            sb.append("SET LATELY_TIME=NULL,IS_LATELY=0,LATELY_SCANMAN='");
            sb.append("' WHERE BOX_ID='");
            sb.append(boxId);
            sb.append("' AND LATELY_SCANMAN='");
            sb.append(userCode);
            sb.append("' AND IS_LATELY=1");
            System.out.println("------------" + sb.toString());
            if (dbTran.ExecuteUpdateOnlyoneSQL(sb.toString())) {
                flag = true;
            } else {
                flag = false;
                break;
            }
        }
        if (flag) {
            dbTran.commitTran();
        } else {
            dbTran.roolbackTran();
        }
        return flag;
    }

    public Boolean setLately(String boxId, HttpServletRequest request, DBExecuteTranMgr dbTran) {
        Boolean flag = false;
        if (BasicStringUtil.isNotNullString(boxId)) {
            String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
            StringBuffer sb = new StringBuffer();
            sb.append("UPDATE DOC_BOX_WKBL ");
            sb.append("SET IS_LATELY=1,LATELY_SCANMAN=");
            sb.append("'" + userCode + "',LATELY_TIME=");

            java.util.Date date = new java.util.Date();
            SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String nowTime = sd.format(date);

            sb.append("TO_DATE('" + nowTime + "', 'yyyy-mm-dd hh24:mi:ss')");
            sb.append(" WHERE BOX_ID='");
            sb.append(boxId);
            sb.append("'");
            System.out.println("--------------------------------------");
            System.out.println(sb.toString());
            if (dbTran.ExecuteUpdateOnlyoneSQL(sb.toString())) {
                flag = true;
                System.out.println(sb.toString());
            }
        }
        return flag;
    }
}