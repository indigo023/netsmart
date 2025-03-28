package netsmart.zhuanghe;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping({"/netsmart/zhuanghe/docXiangController"})
public class docXiangController {
    private Logger logger = Logger.getLogger(docXiangController.class.getName());

    @RequestMapping(value = {"/addXiang"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String addXiang(HttpServletRequest request) {
        boolean flag = false;
        String message = "";
        String userCode = (String)request.getSession().getAttribute("SessionUserCode");
        String branchcode = (String)request.getSession().getAttribute("SessionUserBranchCode");
        String xiangId = request.getParameter("XIANG_ID");
        String companyName = request.getParameter("COMPANY_NAME");
        String inDate = request.getParameter("IN_DATE");
        String operator = request.getParameter("OPERATOR");
        String notes = request.getParameter("NOTES");
        System.out.println("xiangId:" + xiangId + ",companyName:" + companyName);
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docXiangController.class.getName());
        if (dbTran.isExistsData("SELECT XIANG_ID FROM LOAN_MAIN_XIANG WHERE XIANG_ID='" + xiangId + "'")) {
            message = "该箱已存在！";
        } else if (BasicStringUtil.isNotNullString(xiangId, companyName, inDate, operator)) {
            String sql = "INSERT INTO LOAN_MAIN_XIANG (ID,XIANG_ID,COMPANY_NAME,IN_DATE,OPERATOR,NOTES,BRANCH_CODE) VALUES (S_LOAN_MAIN_XIANG.NEXTVAL,'" + xiangId + "','" + companyName + "','" + inDate + "','" + operator + "','" + notes + "','" + branchcode + "')";
            System.out.println(sql);
            if (dbTran.ExecuteUpdateOnlyoneSQL(sql)) {
                flag = true;
            } else {
                this.logger.error("添加档案箱失败!");
                message = "添加档案箱失败002!";
            }
        } else {
            this.logger.error("添加档案箱失败!");
            message = "档案箱必填项不可为空!";
        }
        Map<Object, Object> result = new HashMap<>();
        this.logger.info("message:" + message);
        result.put("xiangId", xiangId);
        result.put("message", message);
        result.put("flag", Boolean.valueOf(flag));
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = {"/addBoxToXiang"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String addBoxToXiang(HttpServletRequest request) {
        String xiangId = request.getParameter("xiangId");
        String boxData = request.getParameter("boxData");
        boolean flag = true;
        String message = "档案盒装箱成功！";
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docXiangController.class.getName());
        if (dbTran.isExistsData("SELECT XIANG_ID FROM LOAN_MAIN_XIANG WHERE XIANG_ID='" + xiangId + "'")) {
            String[] split = boxData.split(",");
            if (dbTran.beginTran(docXiangController.class.getName())) {
                int i;
                for (i = 0; i < split.length; i++) {
                    if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_BOX_WKBL SET XIANG_ID = '" + xiangId + "' WHERE BOX_ID='" + split[i] + "'")) {
                        flag = false;
                        message = "档案盒装箱失败！";
                        this.logger.error("档案盒装箱失败！");
                        break;
                    }
                }
                for (i = 0; i < split.length; i++) {
                    if (dbTran.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET XIANG_ID = '" + xiangId + "' WHERE BOX_WKBL='" + split[i] + "'") > 0) {
                        flag = true;
                    } else {
                        flag = false;
                        message = "档案更新箱号装箱失败！";
                        this.logger.error("档案更新箱号装箱失败！");
                        break;
                    }
                }
            }
            if (flag) {
                dbTran.commitTran();
                String getBoxAllCount = "SELECT COUNT(BOX_ID) FROM DOC_BOX_WKBL WHERE XIANG_ID = '" + xiangId + "'";
                System.out.println("BOX_ALL_COUNT:  " + getBoxAllCount);
                String boxCount = dbTran.getFirstSQLFieldValue(getBoxAllCount);
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_XIANG SET COUNT=" + boxCount + " WHERE XIANG_ID = '" + xiangId + "'")) {
                    flag = false;
                    this.logger.error(dbTran.getMessage());
                    message = "档案盒装箱失败！";
                    dbTran.rollbackTran();
                } else {
                    System.out.println("boxCount:  " + boxCount);
                    dbTran.commitTran();
                }
            } else {
                dbTran.rollbackTran();
                message = "档案盒装箱失败！";
            }
        } else {
            flag = false;
            message = "该档案箱不存在！";
        }
        Map<Object, Object> result = new HashMap<>();
        result.put("flag", Boolean.valueOf(flag));
        result.put("message", message);
        return JSONObject.fromObject(result).toString();
    }

    @RequestMapping(value = {"/getXiangInfo"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String getXiangInfo(HttpServletRequest request, Model model) {
        String xiangId = request.getParameter("xiangId");
        System.out.println("xiangId:" + xiangId);
        Map<Object, Object> result = new HashMap<>();
        Map<?, ?> fieldMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT XIANG_ID,COMPANY_NAME,IN_DATE,COUNT,CREATE_TIME,OPERATOR,FLAG,NOTES FROM LOAN_MAIN_XIANG WHERE XIANG_ID='" + xiangId + "'");
        System.out.println(fieldMap.toString());
        if (fieldMap != null && fieldMap.size() > 0) {
            result.putAll(fieldMap);
            result.put("flag", Boolean.valueOf(true));
        } else {
            result.put("flag", Boolean.valueOf(false));
        }
        return JSONObject.fromObject(result).toString();
    }
}
