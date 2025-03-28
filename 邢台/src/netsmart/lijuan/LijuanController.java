package netsmart.lijuan;

import basic.BasicDateUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import netsmart.lijuan.service.LijuanService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
            LijuanService ls = new LijuanService();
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
            String userCode = (String) request.getSession().getAttribute("SessionUserCode");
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
                    tempMap = (Map<Object, Object>) allMap.get(String.valueOf(i));
                    String value = (String) juanhaoRuleMap.get(tempMap.get("NAME"));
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

    /**
     * 档号机构代码字段-需新建basic_branch_type表
     * 字段
     * branch_name 机构缩写
     * branch_code 机构代码
     */

    @RequestMapping(value = {"/createJuanHao"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String createJuanHao(HttpServletRequest request) {
        try {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            String user = (String) request.getSession().getAttribute("SessionUserCode");
            String quanZong = request.getParameter("QUAN_ZONG");
            String daml = request.getParameter("DAML");
            String daYear = request.getParameter("DA_YEAR");
            String saveTime = request.getParameter("SAVE_TIME");
            String branchCode = request.getParameter("BRANCH_CODE");
            String branchName = dbTran.getFirstSQLFieldValue("select branch_name from basic_branch_type where branch_code ='" + branchCode + "'");
            String branchSmallName = dbTran.getFirstSQLFieldValue("select branch_small_name from basic_branch_type where branch_code ='" + branchCode + "'");
            String ajtm = request.getParameter("AJTM");
            String zrz = request.getParameter("ZRZ");
            String wh = request.getParameter("WH");
            String wjrq = request.getParameter("WJRQ");
            String daml2 = dbTran.getFirstSQLFieldValue("select boxtype_code from basic_box_type where type_code ='" + daml + "'");
            Map<Object, Object> dataMap = new HashMap<>();
            dataMap.put("doc_type", daml2);
            dataMap.put("DAML", daml);

            if (BasicStringUtil.isNotNullString(branchSmallName)) {
                dataMap.put("AJ_BRANCH", branchSmallName);
            } else {
                logger.info("此管理部BASIC_BRANCH_TYPE表中未配置机构缩写,机构为:" + branchName+",机构代码:"+branchCode);
                dataMap.put("AJ_BRANCH", branchCode);
            }
            dataMap.put("AJ_YEAR", daYear);
            dataMap.put("AJ_SAVETIME", saveTime);
            Map lijuanMap = lijuanCreateJuanHao(dataMap, dbTran);
            String lijuanJuanhao = (String) lijuanMap.get("danghao");
            String fieldNameOrder = (String) lijuanMap.get("field_name_order");
            String anjuanHao = (String) lijuanMap.get("anjuan_hao");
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
                    regFieldMap = (Map) datamsg.get(String.valueOf(i));
                    this.logger.info("regFieldMap:" + regFieldMap);
                    String regField = (String) regFieldMap.get("REGU_DESC");
                    this.logger.info("获取到的第" + i + "个字段为：" + regField);
                    if (BasicStringUtil.isNotNullString(fieldNameOrder)) {
                        fieldNameOrder = String.valueOf(fieldNameOrder) + "||" + regFieldMap.get("NAME");
                    } else {
                        fieldNameOrder = (String) regFieldMap.get("NAME");
                    }
                    String reguType = (String) regFieldMap.get("REGU_TYPE");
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
                                danghao = String.valueOf(danghao) + fieldid;
                                this.logger.info("网页端生成的档号为：" + danghao);
                            } else {
                                this.logger.error("删除临时档号存储表的数据失败了！delete from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' and fieldid ='" + fieldid + "' ");
                                dbFlag = false;
                                break;
                            }
                        } else {
                            String classDesc = (String) regFieldMap.get("CLASS_DESC");
                            String nextValue = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "DANG_HAO", "always", danghao);
                            anjuanCode = BasicStringUtil.fillLeftString(nextValue, Integer.valueOf(classDesc).intValue(), "0");
                            danghao = String.valueOf(danghao) + anjuanCode;
                            this.logger.info("自增档号为：" + danghao);
                            dbFlag = true;
                        }
                    } else {
                        danghao = String.valueOf(danghao) + regField;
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

