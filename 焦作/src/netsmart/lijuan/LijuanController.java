package netsmart.lijuan;

import basic.BasicDateUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.*;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import netsmart.lijuan.service.LijuanService;
import netsmart.zhuanghe.docBoxController;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import storeMgr.boxinfo.roomStackField;
import storeMgr.boxinfo.stackBoxDbTranUtil;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;

@Controller
@RequestMapping({"/netsmart/lijuan/lijuanController"})
public class LijuanController {
    private final Logger logger = Logger.getLogger(LijuanController.class.getName());

    @RequestMapping(value = {"/liJuan"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String lijuan(HttpServletRequest request) {
        try {
            Map<Object, Object> resultMap = new HashMap<>();
            String ajCodeData = request.getParameter("ajCodeData");
            String ljid = request.getParameter("LJID");
            return JSONObject.fromObject(LijuanService.getLijuanData(ajCodeData, ljid)).toString();
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("接收参数处理异常", e);
            return null;
        }
    }

    @RequestMapping(value = {"/fengJuan"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String fengJuan(HttpServletRequest request) {
        try {
            Map<Object, Object> resultMap = new HashMap<>();
            String ljid = request.getParameter("LJID");
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            if (dbTran.isExistsData("select dang_hao from loan_main_ajxx where dang_hao ='" + ljid + "' ")) {
                if (dbTran.ExecuteUpdateOnlyoneSQL("update loan_lj_info set LJ_FLAG ='10' where lj_id ='" + ljid + "' and lj_flag='0' ")) {
                    resultMap.put("flag", "true");
                    resultMap.put("message", "封卷成功！");
                    this.logger.info("封卷操作成功！");
                } else {
                    resultMap.put("flag", "false");
                    resultMap.put("message", "封卷操作失败，只能操作未封装的卷！");
                    this.logger.error("封卷操作失败了！");
                }
            } else {
                resultMap.put("flag", "false");
                resultMap.put("message", "该卷中未装入档案，不允许封卷！");
                this.logger.error("该卷中未装入档案，不允许封卷！");
            }
            return JSONObject.fromObject(resultMap).toString();
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("接收参数处理异常", e);
            return null;
        }
    }

    @RequestMapping(value = {"/jieFengJuan"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String jieFengJuan(HttpServletRequest request) {
        try {
            Map<Object, Object> resultMap = new HashMap<>();
            String ljid = request.getParameter("LJID");
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            if (dbTran.ExecuteUpdateOnlyoneSQL("update loan_lj_info set LJ_FLAG ='0' where lj_id ='" + ljid + "' and lj_flag ='10' ")) {
                resultMap.put("flag", "true");
                resultMap.put("message", "解封卷成功！");
                this.logger.info("解封卷操作成功！");
            } else {
                resultMap.put("flag", "false");
                resultMap.put("message", "该卷可能已装盒，解封卷操作失败！");
                this.logger.error("该卷可能已装盒，解封卷操作失败！");
            }
            return JSONObject.fromObject(resultMap).toString();
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("接收参数处理异常", e);
            return null;
        }
    }

    @RequestMapping(value = {"/juanHaoZHuangHe"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String juanghaoZhuanghe(HttpServletRequest request) {
        try {
            Map<Object, Object> resultMap = new HashMap<>();
            String ljidData = request.getParameter("ljidData");
            String boxId = request.getParameter("BOX_ID");
            LijuanService ls = new LijuanService();
            return JSONObject.fromObject(ls.lijuanZhuangheData(ljidData, boxId)).toString();
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("接收参数处理异常", e);
            return null;
        }
    }

    @RequestMapping(value = {"/createWebJuanHaoRule"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String createWebJuanHaoRule(HttpServletRequest request) {
        try {
            String userCode = (String)request.getSession().getAttribute("SessionUserCode");
            String juanType = request.getParameter("juan_type");
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            Map<Object, Object> juanhaoRuleMap = new HashMap<>();
            String quanzong = dbTran.getFirstSQLFieldValue("select regu_desc from archive_regulation where aj_type='" + juanType + "' and name ='QUAN_ZONG' ");
            String branchCode = dbTran.getFirstSQLFieldValue("select branch_code from users where name ='" + userCode + "'");
            String saveTime = dbTran.getFirstSQLFieldValue("select WS_TYPE from basic_box_type where BOXTYPE_CODE = '" + juanType + "'");
            String bcsj = dbTran.getFirstSQLFieldValue("select SAVE_CODE FROM cnf_doc_savetime WHERE CODE='" + saveTime + "'");
            String juanType1103 = dbTran.getFirstSQLFieldValue("SELECT TYPE_CODE FROM basic_box_type WHERE BOXTYPE_CODE= '" + juanType + "'");
            juanhaoRuleMap.put("QUAN_ZONG", quanzong);
            juanhaoRuleMap.put("DAML", juanType1103);
            juanhaoRuleMap.put("DA_YEAR", BasicDateUtil.getCurrentYearString());
            juanhaoRuleMap.put("SAVE_TIME", bcsj);
            juanhaoRuleMap.put("BRANCH_CODE", branchCode);
            Map<Object, Object> resultMap = new HashMap<>();
            List<Map<Object, Object>> list = new ArrayList();
            String selSql = "select item_order,text,name from archive_regulation where aj_type = '" + juanType + "' and  regu_type is null order by item_order";
            Map allMap = dbTran.ExecuteSelectAllSQL(selSql);
            if (allMap.size() > 1) {
                for (int i = 1; i < allMap.size(); i++) {
                    Map<Object, Object> tempMap = new HashMap<>();
                    tempMap = (Map<Object, Object>)allMap.get(String.valueOf(i));
                    String value = (String)juanhaoRuleMap.get(tempMap.get("NAME"));
                    tempMap.put("value", value);
                    list.add(tempMap);
                }
            } else {
                this.logger.error("未配置卷号生成规则！");
            }
            JSONArray jso = JSONArray.fromObject(list);
            return jso.toString();
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("程序处理未知异常", e);
            return null;
        }
    }

    @RequestMapping(value = {"/createWebJuanHaoRuleG"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String createWebJuanHaoRuleG(HttpServletRequest request) {
        try {
            String userCode = (String)request.getSession().getAttribute("SessionUserCode");
            String juanType = request.getParameter("juan_type");
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            Map<Object, Object> juanhaoRuleMap = new HashMap<>();
            String quanzong = dbTran.getFirstSQLFieldValue("select regu_desc from archive_regulation where aj_type='" + juanType + "' and name ='QUAN_ZONG' ");
            String branchCode = dbTran.getFirstSQLFieldValue("select branch_code from users where name ='" + userCode + "'");
            String saveTime = dbTran.getFirstSQLFieldValue("select WS_TYPE from basic_box_type where BOXTYPE_CODE = '" + juanType + "'");
            String bcsj = dbTran.getFirstSQLFieldValue("select SAVE_CODE FROM cnf_doc_savetime WHERE CODE='" + saveTime + "'");
            String juanType1103 = dbTran.getFirstSQLFieldValue("SELECT TYPE_CODE FROM basic_box_type WHERE BOXTYPE_CODE= '" + juanType + "'");
            juanhaoRuleMap.put("QUAN_ZONG", quanzong);
            juanhaoRuleMap.put("DAML", juanType1103);
            juanhaoRuleMap.put("DA_YEAR", BasicDateUtil.getCurrentYearString());
            juanhaoRuleMap.put("SAVE_TIME", bcsj);
            juanhaoRuleMap.put("BRANCH_CODE", branchCode);
            Map<Object, Object> resultMap = new HashMap<>();
            List<Map<Object, Object>> list = new ArrayList();
            String selSql = "select item_order,text,name from archive_regulation where aj_type = '" + juanType + "' and  regu_type is null order by item_order";
            Map allMap = dbTran.ExecuteSelectAllSQL(selSql);
            if (allMap.size() > 1) {
                for (int i = 1; i < allMap.size(); i++) {
                    Map<Object, Object> tempMap = new HashMap<>();
                    tempMap = (Map<Object, Object>)allMap.get(String.valueOf(i));
                    String value = (String)juanhaoRuleMap.get(tempMap.get("NAME"));
                    tempMap.put("value", value);
                    list.add(tempMap);
                }
            } else {
                this.logger.error("未配置卷号生成规则！");
            }
            JSONArray jso = JSONArray.fromObject(list);
            return jso.toString();
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("程序处理未知异常", e);
            return null;
        }
    }

    @RequestMapping(value = {"/createJuanHaoH"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String createJuanHaoH(HttpServletRequest request) {
        try {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            String userCode = (String)request.getSession().getAttribute("SessionUserCode");
            String branchcode = (String)request.getSession().getAttribute("SessionUserBranchCode");
            String daml = request.getParameter("DAML");
            String daYear = request.getParameter("DA_YEAR");
            String saveTime = request.getParameter("SAVE_TIME");
            String ljDesc = request.getParameter("LJ_DESC");
            String quanZong = request.getParameter("QUAN_ZONG");
            String gdHao = request.getParameter("GD_HAO");
            String ajHao = request.getParameter("AJ_HAO");
            String message="";
            Map<Object, Object> resultMap = new HashMap<>();

            String existAjHaoSql="select 1 from doc_box_wkbl where BRANCH_CODE='"+branchcode+"' and AJ_HAO='"+ajHao+"'";
            System.out.println("existAjHaoSql---"+existAjHaoSql);
            if (dbTran.isExistsData(existAjHaoSql)){
                message="该管理部下已存在案卷号为"+ajHao+"的档案盒,请重新输入案卷号.";
                this.logger.error(message);
                resultMap.put("message", message);
                resultMap.put("flag", "false");
                return JSONObject.fromObject(resultMap).toString();
            }
            String daml2 = dbTran.getFirstSQLFieldValue("select boxtype_code from basic_box_type where type_code ='" + daml + "'");
            Map<Object, Object> dataMap = new HashMap<>();
            dataMap.put("doc_type", daml2);
            dataMap.put("DAML", daml);
            dataMap.put("AJ_BRANCH", branchcode);
            dataMap.put("AJ_YEAR", daYear);
            dataMap.put("AJ_SAVETIME", saveTime);

            Map lijuanMap = lijuanCreateJuanHao(dataMap, dbTran);
            String lijuanJuanhao = (String)lijuanMap.get("danghao");
            addBox(request, daml2, ljDesc, branchcode, lijuanJuanhao, gdHao, ajHao, userCode);
            resultMap.put("boxId", lijuanJuanhao);
            resultMap.put("QUAN_ZONG", quanZong);
            resultMap.put("DAML", daml2);
            resultMap.put("DA_YEAR", daYear);
            resultMap.put("SAVE_TIME", saveTime);
            resultMap.put("BRANCHCODE", branchcode);
            resultMap.put("CREATE_MAN", userCode);
            resultMap.put("LJ_DESC", ljDesc);
            resultMap.put("boxid", lijuanJuanhao);
            resultMap.put("GD_HAO", gdHao);
            resultMap.put("AJ_HAO", ajHao);

            if (resultMap != null) {
                resultMap.put("flag", "true");
            }
            return JSONObject.fromObject(resultMap).toString();
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("接收参数处理异常", e);
            return null;
        }
    }

    public String addBox(HttpServletRequest request, String daml2, String ljDesc, String branchcode, String lijuanJuanhao, String gdHao, String ajHao, String userCode) {
        boolean flag = false;
        String message = "";
        System.out.println(lijuanJuanhao);
        Date dateS = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat dateY = new SimpleDateFormat("yyyy");
        String saveTime = dateFormat.format(dateS);
        String boxYear = dateY.format(dateS);
        System.out.println("保管时间和年度" + saveTime + "---" + boxYear);
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docBoxController.class.getName());
        if (dbTran.beginTran()) {
            String date = BasicDateUtil.getCurrentDateString();
            ljDesc = BasicStringUtil.isNullString(ljDesc) ? "常规档案" : ljDesc;
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("DOC_BOX_WKBL");
            dbField.addInsertField(new DbField("BOX_ID", lijuanJuanhao));
            dbField.addInsertField(new DbField("BOX_DATE", date));
            dbField.addInsertField(new DbField("BOX_YEAR", boxYear));
            dbField.addInsertField(new DbField("DOC_TYPE", daml2));
            dbField.addInsertField(new DbField("DOC_COUNT", "0", "NUMBER"));
            dbField.addInsertField(new DbField("BRANCH_CODE", branchcode));
            dbField.addInsertField(new DbField("BOX_DESC", ljDesc));
            dbField.addInsertField(new DbField("BOX_FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("MAX_COUNT", "0", "NUMBER"));
            dbField.addInsertField(new DbField("GD_HAO", gdHao));
            dbField.addInsertField(new DbField("AJ_HAO", ajHao));
            dbField.addInsertField(new DbField("CREATEMAN", userCode));
            Map<Object, Object> boxDataMap = new HashMap<>();
            boxDataMap.put("DOC_TYPE", daml2);
            boxDataMap.put("BOX_YEAR", boxYear);
            boxDataMap.put("BRANCH_CODE", branchcode);
            if ("0".equals(dbTran.getFirstSQLFieldValue("select guidang_type from basic_box_type where boxtype_code = '" + daml2 + "' "))) {
                stackBoxDbTranUtil localstackBoxUtil = new stackBoxDbTranUtil((DBExecuteTranInterface)dbTran);
                roomStackField localroomStackField = localstackBoxUtil.getBoxStackInfo(branchcode, daml2);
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
                        this.logger.error("添加档案盒失败!" + dbField.getInsertSql());
                        message = "添加档案盒失败!";
                    }
                } else {
                    message = "获取档案架位置失败!";
                    this.logger.error("获取档案架位置失败!");
                }
            } else if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                flag = true;
            } else {
                this.logger.error("添加档案盒失败!002" + dbField.getInsertSql());
                message = "添加档案盒失败002!";
            }
            boolean meFlag = setLately(lijuanJuanhao, request, dbTran).booleanValue();
            message = meFlag ? "添加档案盒成功" : "加入最近操作失败002";
        } else {
            this.logger.error("开启数据库事物失败了！");
        }
        if (flag) {
            dbTran.commitTran();
        } else {
            dbTran.roolbackTran();
        }
        this.logger.info("message:" + message);
        return "";
    }

    public Boolean setLately(String lijuanJuanhao, HttpServletRequest request, DBExecuteTranMgr dbTran) {
        Boolean flag = Boolean.valueOf(false);
        if (BasicStringUtil.isNotNullString(lijuanJuanhao)) {
            String userCode = (String)request.getSession().getAttribute("SessionUserCode");
            StringBuffer sb = new StringBuffer();
            sb.append("UPDATE DOC_BOX_WKBL ");
            sb.append("SET IS_LATELY=1,LATELY_SCANMAN=");
            sb.append("'" + userCode + "',LATELY_TIME=");
            Date date = new Date();
            SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String nowTime = sd.format(date);
            sb.append("TO_DATE('" + nowTime + "', 'yyyy-mm-dd hh24:mi:ss')");
            sb.append(" WHERE BOX_ID='");
            sb.append(lijuanJuanhao);
            sb.append("'");
            System.out.println("--------------------------------------");
            System.out.println(sb.toString());
            if (dbTran.ExecuteUpdateOnlyoneSQL(sb.toString())) {
                flag = Boolean.valueOf(true);
                System.out.println(sb.toString());
            }
        }
        return flag;
    }

    private String getDangHaoPart(Map boxMap, DBExecuteTranMgr dbTran) {
        this.logger.info("获取档号相关配置信息！");
        String dangPart = "";
        Map dataAllMap = dbTran.ExecuteSelectAllSQL("select * from archive_regulation where aj_type ='" + boxMap.get("DOC_TYPE") + "' and regu_type is null order by item_order");
        if (dataAllMap.size() > 1) {
            Map<Object, Object> tempMap = new HashMap<>();
            for (int i = 1; i < dataAllMap.size(); i++) {
                tempMap = (Map<Object, Object>)dataAllMap.get(String.valueOf(i));
                dangPart = dangPart + (String)tempMap.get("REGU_DESC");
            }
            Map<Object, Object> dataMap = new HashMap<>();
            String damlCode = dbTran.getFirstSQLFieldValue("select type_code from basic_box_type where boxtype_code ='" + boxMap.get("DOC_TYPE") + "'");
            String saveTime = dbTran.getFirstSQLFieldValue("select SAVE_CODE from CNF_DOC_SAVETIME where code = (select ws_type from basic_box_type where boxtype_code = '" + boxMap.get("DOC_TYPE") + "' )  ");
            dataMap.put("DAML", damlCode);
            dataMap.put("AJ_BRANCH", boxMap.get("BRANCH_CODE"));
            dataMap.put("AJ_YEAR", boxMap.get("BOX_YEAR"));
            dataMap.put("AJ_SAVETIME", saveTime);
            dangPart = BasicParamString.getParseString(dangPart, dataMap);
        }
        this.logger.info("获取档号相关配置信息！dangPart：" + dangPart);
        return dangPart;
    }

    @RequestMapping(value = {"/createJuanHao"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String createJuanHao(HttpServletRequest request) {
        try {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            String user = (String)request.getSession().getAttribute("SessionUserCode");
            String quanZong = request.getParameter("QUAN_ZONG");
            String daml = request.getParameter("DAML");
            String daYear = request.getParameter("DA_YEAR");
            String saveTime = request.getParameter("SAVE_TIME");
            String branchCode = request.getParameter("BRANCH_CODE");
            String ajtm = request.getParameter("AJTM");
            String zrz = request.getParameter("ZRZ");
            String wh = request.getParameter("WH");
            String wjrq = request.getParameter("WJRQ");
            String daml2 = dbTran.getFirstSQLFieldValue("select boxtype_code from basic_box_type where type_code ='" + daml + "'");
            Map<Object, Object> dataMap = new HashMap<>();
            dataMap.put("doc_type", daml2);
            dataMap.put("DAML", daml);
            dataMap.put("AJ_BRANCH", branchCode);
            dataMap.put("AJ_YEAR", daYear);
            dataMap.put("AJ_SAVETIME", saveTime);
            Map lijuanMap = lijuanCreateJuanHao(dataMap, dbTran);
            String lijuanJuanhao = (String)lijuanMap.get("danghao");
            String fieldNameOrder = (String)lijuanMap.get("field_name_order");
            String anjuanHao = (String)lijuanMap.get("anjuan_hao");
            String desc = request.getParameter("LJ_DESC");
            String bookData = request.getParameter("bookData");
            this.logger.info("册信息为：" + bookData);
            Object[] bookDatas = null;
            if (BasicStringUtil.isNotNullString(bookData)) {
                JSONArray jsonArray = JSONArray.fromObject(bookData);
                bookDatas = jsonArray.toArray();
            }
            Map<String, String> resultMap = null;
            LijuanService ls = new LijuanService();
            resultMap = ls.createLijuan(quanZong, daml2, daYear, saveTime, user, branchCode, desc, bookDatas, lijuanJuanhao, fieldNameOrder, anjuanHao, ajtm, zrz, wh, wjrq);
            if (resultMap != null) {
                resultMap.put("flag", "true");
            } else {
                resultMap.put("flag", "false");
            }
            return JSONObject.fromObject(resultMap).toString();
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("接收参数处理异常", e);
            return null;
        }
    }

    private Map lijuanCreateJuanHao(Map dataMap, DBExecuteTranMgr dbTran) {
        Map datamsg = dbTran.ExecuteSelectAllSQL("select regu_desc,regu_class,class_desc,regu_type,name from archive_regulation where aj_type = '" + dataMap.get("doc_type") + "' order by item_order");
        this.logger.info("获取到的datamsg为：" + datamsg);
        String danghao = "";
        String fieldNameOrder = "";
        String anjuanCode = "";
        if (dbTran.beginTran()) {
            boolean dbFlag = false;
            Map regFieldMap = null;
            if (datamsg.size() > 1) {
                for (int i = 1; i < datamsg.size(); i++) {
                    regFieldMap = (Map)datamsg.get(String.valueOf(i));
                    this.logger.info("regFieldMap:" + regFieldMap);
                    String regField = (String)regFieldMap.get("REGU_DESC");
                    this.logger.info("获取到的第" + i + "个字段为：" + regField);
                    if (BasicStringUtil.isNotNullString(fieldNameOrder)) {
                        fieldNameOrder = fieldNameOrder + "||" + regFieldMap.get("NAME");
                    } else {
                        fieldNameOrder = (String)regFieldMap.get("NAME");
                    }
                    String reguType = (String)regFieldMap.get("REGU_TYPE");
                    if ("1".equals(reguType)) {
                        danghao = BasicParamString.getParseString(danghao, dataMap);
                        String selsql = "select fieldid from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' order by fieldid";
                        this.logger.info("查询语句为：" + selsql);
                        String fieldid = dbTran.getFirstSQLFieldValue(selsql);
                        this.logger.info("获取到的fielddesc为：" + fieldid);
                        if (BasicStringUtil.isNotNullString(fieldid)) {
                            if (dbTran.ExecuteUpdateOnlyoneSQL("delete from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' and fieldid ='" + fieldid + "' ")) {
                                this.logger.info("数据处理成功！");
                                anjuanCode = fieldid;
                                danghao = danghao + fieldid;
                                this.logger.info("网页端生成的档号为：" + danghao);
                            } else {
                                this.logger.error("删除临时档号存储表的数据失败了！delete from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' and fieldid ='" + fieldid + "' ");
                                dbFlag = false;
                                break;
                            }
                        } else {
                            String classDesc = (String)regFieldMap.get("CLASS_DESC");
                            String nextValue = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface)dbTran, "LOAN_MAIN_AJXX", "DANG_HAO", "always", danghao);
                            anjuanCode = BasicStringUtil.fillLeftString(nextValue, Integer.valueOf(classDesc).intValue(), "0");
                            danghao = danghao + anjuanCode;
                            this.logger.info("自增档号为：" + danghao);
                            dbFlag = true;
                        }
                    } else {
                        danghao = danghao + regField;
                    }
                }
                if (dbFlag) {
                    this.logger.info("档号生成结束了，数据库提交！");
                    dbTran.commitTran();
                } else {
                    this.logger.info("档号生成失败了，数据库回滚！");
                    dbTran.roolbackTran();
                }
            } else {
                this.logger.error("查询到archive_regulation表中没有配置该业务类型，请先进行配置！");
            }
        } else {
            this.logger.error("开启数据库事物是变了！");
        }
        this.logger.info("通过档号生成函数，创建的档号为：" + danghao);
        Map<Object, Object> retMap = new HashMap<>();
        retMap.put("danghao", danghao);
        retMap.put("field_name_order", fieldNameOrder);
        retMap.put("anjuan_hao", anjuanCode);
        return retMap;
    }
}
