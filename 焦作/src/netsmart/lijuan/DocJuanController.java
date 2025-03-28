package netsmart.lijuan;

import basic.BasicDateUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.*;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.*;

@Controller
@RequestMapping({"/netsmart/lijuan/DocJuanController"})
public class DocJuanController {
    private Logger logger = Logger.getLogger(DocJuanController.class.getName());

    @RequestMapping(value = {"/addDocToJuan"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String addDocToJuan(HttpServletRequest request) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DocJuanController.class.getName());
        Calendar time = Calendar.getInstance();
        String ajxxData = request.getParameter("ajxxData");
        String ljType = request.getParameter("lj_type");
        String branchcode = (String)request.getSession().getAttribute("SessionUserBranchCode");
        String userId = (String)request.getSession().getAttribute("SessionUserCode");
        //String ljYear = String.valueOf(time.get(1));
        String docType = "";
        String ljCode = "";
        boolean flag = true;
        String message = "";
        String[] split = ajxxData.split(",");
        String juanType = dbTran.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + split[0] + "'");
        String ljYear = dbTran.getFirstSQLFieldValue("SELECT AJ_YEAR FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + split[0] + "'");

        for (int i = 0; i < split.length; i++) {
            docType = dbTran.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + split[i] + "' AND FLAG=0");
            if (juanType.equals(dbTran.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + split[i] + "'"))) {
                if (!BasicStringUtil.isNotNullString(docType)) {
                    flag = false;
                    message = "该档案" + split[i] + "状态不对，请核实该笔案卷是否已经组卷！";
                    break;
                }
            } else {
                flag = false;
                message = "档案组卷失败，勾选的档案类型不一致！";
                this.logger.error("档案组卷失败，勾选的档案类型不一致！");
                break;
            }
        }



        String date = BasicDateUtil.getCurrentDateString();
        Map ajMap=dbTran.getSelectSQLFieldMap("SELECT GD_HAO+1 GD_HAO,AJ_HAO+1 AJ_HAO FROM DOC_BOX_WKBL WHERE AJ_HAO IS NOT NULL AND DOC_TYPE='"+ljType+"' AND BOX_YEAR = '"+ljYear+"' AND BRANCH_CODE = '"+branchcode+"' ORDER BY AJ_HAO DESC");
        String nextValue = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface)dbTran, "LOAN_LJG_INFO", "LJ_CODE", "day", date + "-" + docType);
        System.out.println("-----案卷类型：" + docType + "立卷类型" + ljType);
        Map<String, String> dataMap = new HashMap<>();
        if (createWebJuanHaoRule(userId, ljType, dataMap))
            ljCode = createJuanHao(dataMap);
        System.out.println("生成的卷号：" + ljCode);
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_LJG_INFO");
        dbField.addInsertField(new DbField("LJ_CODE", ljCode));
        dbField.addInsertField(new DbField("LJ_DATE", date));
        dbField.addInsertField(new DbField("LJ_YEAR", ljYear));
        dbField.addInsertField(new DbField("LJ_TYPE", ljType));
        dbField.addInsertField(new DbField("DOC_COUNT", "0", "NUMBER"));
        dbField.addInsertField(new DbField("LJ_BRANCH", branchcode));
        dbField.addInsertField(new DbField("LJ_SCANMAN", userId));
        dbField.addInsertField(new DbField("QUAN_ZONG", (String)dataMap.get("QUAN_ZONG")));
        dbField.addInsertField(new DbField("DAML", (String)dataMap.get("DAML")));
        dbField.addInsertField(new DbField("SAVE_TIME", (String)dataMap.get("SAVE_TIME")));
        dbField.addInsertField(new DbField("GD_HAO", (String) ajMap.get("GD_HAO")));
        dbField.addInsertField(new DbField("AJ_HAO", (String)ajMap.get("AJ_HAO")));

        if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            flag = true;
        } else {
            this.logger.error("添加档案卷失败!002" + dbField.getInsertSql());
            message = "添加档案卷失败!";
        }
        if (flag) {
            if (dbTran.beginTran(DocJuanController.class.getName()))
                for (int j = 0; j < split.length; j++) {
                    if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FLAG=10,ZJ_WKBL='" + ljCode + "' WHERE AJ_CODE='" + split[j] + "'")) {
                        if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_LJG_INFO SET DOC_COUNT=DOC_COUNT+1,LJ_FLAG=1 WHERE LJ_CODE='" + ljCode + "'")) {
                            String userCode = dbTran.getFirstSQLFieldValue("select createman from DOC_BOX_WKBL where box_id = '" + ljCode + "'");
                            String insql = "INSERT INTO LOAN_MAIN_MARK_LOG (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) SELECT AJ_CODE,'" + userCode + "',AJ_NAME,'5',SYSDATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + split[j] + "'";
                            if (!dbTran.ExecuteUpdateOnlyoneSQL(insql))
                                this.logger.info("操作日志插入案卷组卷信息失败！");
                            flag = true;
                        } else {
                            flag = false;
                            message = "组卷失败，更改档案卷内档案数量失败！";
                            this.logger.error("组卷失败，更改档案卷内档案数量失败！");
                            break;
                        }
                    } else {
                        flag = false;
                        message = "档案组卷失败，修改档案组卷和卷号执行失败！";
                        this.logger.error("档案组卷失败，修改档案组卷和卷号执行失败！");
                        break;
                    }
                }
            if (flag) {
                dbTran.commitTran();
            } else {
                dbTran.rollbackTran();
                message = "档案组卷失败！";
            }
        } else if (BasicStringUtil.isNullString(message)) {
            message = "档案组卷失败！";
        }
        Map<Object, Object> result = new HashMap<>();
        result.put("flag", Boolean.valueOf(flag));
        result.put("LJ_CODE", ljCode);
        result.put("LJ_TYPE", docType);
        result.put("message", message);
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = {"/addJuan"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String addJuan(HttpServletRequest request) {
        boolean flag = false;
        String message = "";
        String userCode = (String)request.getSession().getAttribute("SessionUserCode");
        String branchcode = (String)request.getSession().getAttribute("SessionUserBranchCode");
        String docType = request.getParameter("DOC_TYPE");
        String ljDesc = request.getParameter("LJ_DESC");
        String saveTime = request.getParameter("SAVE_TIME");
        String ljYear = request.getParameter("LJ_YEAR");
        String ljCode = "";
        System.out.println("保管时间和年度" + saveTime + "---" + ljYear);
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DocJuanController.class.getName());
        if (dbTran.beginTran()) {
            String date = BasicDateUtil.getCurrentDateString();
            String nextValue = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface)dbTran, "LOAN_LJG_INFO", "LJ_CODE", "day", date + "-" + docType);
            ljCode = date + docType + BasicStringUtil.fillLeftString(nextValue, 3, "0");
            ljDesc = BasicStringUtil.isNullString(ljDesc) ? "常规档案" : ljDesc;
            Map ajMap=dbTran.getSelectSQLFieldMap("SELECT GD_HAO+1 GD_HAO,AJ_HAO+1 AJ_HAO FROM DOC_BOX_WKBL WHERE  AJ_HAO IS NOT NULL AND  DOC_TYPE='"+docType+"' AND BOX_YEAR = '"+ljYear+"' AND BRANCH_CODE = '"+branchcode+"' ORDER BY AJ_HAO DESC");
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_LJG_INFO");
            dbField.addInsertField(new DbField("LJ_CODE", ljCode));
            dbField.addInsertField(new DbField("LJ_DATE", date));
            dbField.addInsertField(new DbField("LJ_YEAR", ljYear));
            dbField.addInsertField(new DbField("LJ_TYPE", docType));
            dbField.addInsertField(new DbField("DOC_COUNT", "0", "NUMBER"));
            dbField.addInsertField(new DbField("LJ_BRANCH", branchcode));
            dbField.addInsertField(new DbField("LJ_TITLE", ljDesc));
            dbField.addInsertField(new DbField("LJ_SCANMAN", userCode));
            dbField.addInsertField(new DbField("GD_HAO", (String) ajMap.get("GD_HAO")));
            dbField.addInsertField(new DbField("AJ_HAO", (String)ajMap.get("AJ_HAO")));
            if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                flag = true;
            } else {
                this.logger.error("添加档案卷失败!002" + dbField.getInsertSql());
                message = "添加档案卷失败!";
            }
        } else {
            this.logger.error("开启数据库事物失败了！");
        }
        if (flag) {
            dbTran.commitTran();
        } else {
            dbTran.roolbackTran();
        }
        Map<Object, Object> result = new HashMap<>();
        this.logger.info("message:" + message);
        result.put("juanId", ljCode);
        result.put("message", message);
        result.put("flag", Boolean.valueOf(flag));
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = {"/delLately"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public Boolean delLately(HttpServletRequest request) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DocJuanController.class.getName());
        Boolean flag = Boolean.valueOf(false);
        String boxId = request.getParameter("boxId");
        if (BasicStringUtil.isNullString(boxId) && !dbTran.beginTran())
            return flag;
        String userCode = (String)request.getSession().getAttribute("SessionUserCode");
        String[] boxIdArr = boxId.split(",");
        System.out.println(boxIdArr);
        int i = 0;
        for (int l = boxIdArr.length; i < l; i++) {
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
                flag = Boolean.valueOf(true);
            } else {
                flag = Boolean.valueOf(false);
                break;
            }
        }
        if (flag.booleanValue()) {
            dbTran.commitTran();
        } else {
            dbTran.roolbackTran();
        }
        return flag;
    }

    @RequestMapping(value = {"/getJuanInfo"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String getJuanInfo(HttpServletRequest request, Model model) {
        String juanId = request.getParameter("juanId");
        Map<Object, Object> result = new HashMap<>();
        Map<?, ?> fieldMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT LJ_CODE,(SELECT BOXTYPE_NAME FROM BASIC_BOX_TYPE WHERE BOXTYPE_CODE= TRIM(T.LJ_TYPE )) AS LJ_TYPE,DOC_COUNT,LJ_FLAG,GD_HAO,AJ_HAO FROM LOAN_LJG_INFO T WHERE LJ_CODE='" + juanId + "'");
        String boxFlag = (String)fieldMap.get("LJ_FLAG");
        String box = "";
        if ("0".equals(boxFlag)) {
            box = "空卷";
        } else if ("1".equals(boxFlag)) {
            box = "未提交";
        } else if ("2".equals(boxFlag)) {
            box = "已提交";
        }
        if (fieldMap != null && fieldMap.size() > 0) {
            result.putAll(fieldMap);
            result.put("flag", Boolean.valueOf(true));
            result.put("JUAN_FLAG_DESC", box);
        } else {
            result.put("flag", Boolean.valueOf(false));
        }
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = {"/lijuanUserStyle"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String lijuanUserStyle(HttpServletRequest request) throws IOException {
        String userCode = BasicStringUtil.isNull(request.getParameter("name"), (String)request.getSession().getAttribute("SessionUserCode"));
        String styleNumber = request.getParameter("styleNumber");
        String content = request.getParameter("content");
        String lean = request.getParameter("lean");
        Map<String, Object> res = lijuanUserStyle(userCode, styleNumber, content);
        if ("true".equals(lean) && res.containsKey("data"))
            return (String)((Map)res.get("data")).get("CONTENT");
        return JSONObject.fromObject(res).toString();
    }

    public Map<String, Object> lijuanUserStyle(String userCode, String styleNumber, String content) {
        Map<Object, Object> res = new HashMap<>();
        res.put("excuteAction", Boolean.valueOf(false));
        res.put("message", "样式编号参数缺失");
        String sql = null;
        if (BasicStringUtil.isNotNullString(content)) {
            sql = "SELECT * FROM USER_STYLE WHERE NAME='" + userCode + "' AND STYLE_NUMBER = '" + styleNumber + "'";
            ClobField colbfield = new ClobField();
            colbfield.setClobString(content);
            if (DBExecuteMgr.isExistsData(sql)) {
                sql = "UPDATE USER_STYLE SET CONTENT = ? WHERE NAME='" + userCode + "' AND STYLE_NUMBER = '" + styleNumber + "'";
            } else {
                sql = "INSERT INTO USER_STYLE (NAME, STYLE_NUMBER, CONTENT) VALUES ('" + userCode + "', '" + styleNumber + "', ?)";
            }
            if (DBExecuteMgr.UpdateClobField(sql, colbfield) == 1) {
                res.put("excuteAction", Boolean.valueOf(true));
                res.put("message", "样式更新成功");
            } else {
                res.put("message", "样式更新失败：" + sql);
            }
        } else {
            sql = "SELECT * FROM USER_STYLE WHERE NAME='" + userCode + "' AND STYLE_NUMBER = '" + styleNumber + "' ";
            Map data = DBExecuteMgr.getSelectSQLFieldMap(sql);
            if (data.size() == 0) {
                sql = "SELECT * FROM USER_STYLE WHERE STYLE_NUMBER = '" + styleNumber + "' ORDER BY CREATE_TIME DESC";
                data = DBExecuteMgr.getSelectSQLFieldMap(sql);
            }
            res.put("data", data);
            res.put("excuteAction", Boolean.valueOf(true));
            res.put("message", "样式获取完毕");
        }
        return (Map)res;
    }

    @RequestMapping(value = {"/subJuan"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String subJuan(HttpServletRequest request) {
        boolean flag = false;
        String juanId = request.getParameter("juanId");
        String AJ_HAO = request.getParameter("AJ_HAO");
        String GD_HAO = request.getParameter("GD_HAO");

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DocJuanController.class.getName());
        Map<Object, Object> result = new HashMap<>();
        String DOC_COUNT = dbTran.getFirstSQLFieldValue("SELECT DOC_COUNT FROM LOAN_LJG_INFO WHERE LJ_CODE='" + juanId + "'");
        int count = Integer.parseInt(DOC_COUNT);
        if (count == 0) {
            result.put("flag", Boolean.valueOf(false));
            result.put("msg", "档案卷中没有档案，不能提交！");
            return JSONObject.fromObject(result).toString();
        }
        if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_LJG_INFO SET LJ_FLAG=2,AJ_HAO='"+AJ_HAO+"',GD_HAO='"+GD_HAO+"' WHERE LJ_CODE='" + juanId + "'")) {
            flag = true;
            result.put("msg", "提交成功！");
        }
        result.put("flag", Boolean.valueOf(flag));
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = {"/updateAjxx"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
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
        } else {
            message = "案卷不存在，请确认条码是否正确！";
        }
        Map<Object, Object> result = new HashMap<>();
        result.put("flag", Boolean.valueOf(flag));
        result.put("message", message);
        return JSONObject.fromObject(result).toString();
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
                            String nextValue = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface)dbTran, "LOAN_MAIN_AJXX", "ZJ_WKBL", "always", danghao);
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

    public boolean createWebJuanHaoRule(String userCode, String juanType, Map<String, String> juanhaoRuleMap) {
        boolean flag = false;
        try {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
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
                    String value = juanhaoRuleMap.get(tempMap.get("NAME"));
                    tempMap.put("value", value);
                    list.add(tempMap);
                }
                flag = true;
            } else {
                this.logger.error("未配置卷号生成规则！");
            }
            JSONArray jso = JSONArray.fromObject(list);
            return flag;
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("程序处理未知异常", e);
            return flag;
        }
    }

    public String createJuanHao(Map<String, String> dataMap) {
        try {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            String quanZong = (String)dataMap.get("QUAN_ZONG");
            String daml = (String)dataMap.get("DAML");
            String daYear = (String)dataMap.get("DA_YEAR");
            String saveTime = (String)dataMap.get("SAVE_TIME");
            String branchCode = (String)dataMap.get("BRANCH_CODE");
            String daml2 = dbTran.getFirstSQLFieldValue("select boxtype_code from basic_box_type where type_code ='" + daml + "'");
            dataMap.put("doc_type", daml2);
            dataMap.put("DAML", daml);
            dataMap.put("AJ_BRANCH", branchCode);
            dataMap.put("AJ_YEAR", daYear);
            dataMap.put("AJ_SAVETIME", saveTime);
            Map lijuanMap = lijuanCreateJuanHao(dataMap, dbTran);
            System.out.println("生成的卷号map" + lijuanMap);
            String lijuanJuanhao = (String)lijuanMap.get("danghao");
            return lijuanJuanhao;
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("接收参数处理异常", e);
            return null;
        }
    }
}
