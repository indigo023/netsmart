package netsmart.controller;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import com.alibaba.fastjson.JSON;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.*;

@Controller
@CrossOrigin
@RequestMapping({"/netsmart/controller"})
public class GetImageAjxxAction {
    public static Map getParameters(HttpServletRequest request) throws UnsupportedEncodingException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), "utf-8"));
        StringBuffer sb = new StringBuffer("");
        String temp;
        while ((temp = br.readLine()) != null) {
            sb.append(temp);
        }

        br.close();
        String acceptjson = sb.toString();
        System.out.println("接受的json信息为" + acceptjson);
        Map a = new HashMap();
        if (acceptjson != "") {
            System.out.println("进来了");
            a = (Map) JSON.parse(acceptjson);
            System.out.println("转化后的json信息" + a);
        }

        return a;
    }

    public static void main(String[] args) {
        String a = "{'centno':'2101000000','codedeptid':'2101000001','mode':'','sysid':'GJ','busino':'GJ0206','businame':'部分提取','busifuncno':'0','busifuncname':'部分提取','busiflowno':'ZQ2016020113410496000065','busidate':'2016-02-01','corpid':'2101000001','corpname':'公司零九九九九九','corpacctno':'10496','custid':'01500103198612200628','paperid':'433235276820033806','custname':'敖七','persacctno':'10496000065','contractno':'','projname':'','FUHE':'0','zjflowno':'','imageid':'ZQ2016020113410496000065','zxbh':'2101000000','imagedate':'2024-01-26','ajtm':'部分提取 敖七[ZQ2016020113410496000065]','ywlsh':'ZQ2016020113410496000065','ywcsjgdm':'2101000000','ywbljgdm':'2101000001','jklx':'','ywlxdm':'GJ0206','ywlxmc':'部分提取','ywhjbh':'0','ywrq':'2016-02-01','czgyzh':'WR','dwzh':'2101000001','dwmc':'公司零九九九九九','grzh':'10496000065','zjhm':'433235276820033806','grxm':'敖七','dkhtbh':'','xmmc':'','busiattres':[{'影像案卷ID':'ZQ2016020113410496000065','管理部编号':'2101000000','部门号':'2101000001','系统编号':'GJ','业务场景编码':'GJ0206','业务场景名称':'部分提取','业务环节编号':'0','业务环节名称':'部分提取','业务流水号':'ZQ2016020113410496000065','业务发生日期':'2016-02-01','单位名称':'公司零九九九九九','单位账号':'10496','姓名':'敖七','证件号码':'433235276820033806','个人账号':'10496000065','合同编号':'','合作项目名称':'','机构号':'2101000001'}],'AuthBit':'100','operid':'WR'}";

        Map b = (Map) JSON.parse(a);
        System.out.println(b);
        System.out.println(b.get("czgyzh"));
    }

    Logger logger = Logger.getLogger(GetImageAjxxAction.class.getName());

    @RequestMapping(value = {"/GetImageAjxxAction"}, method = {org.springframework.web.bind.annotation.RequestMethod.POST}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String getAjxxJnxx(HttpServletRequest request) {
        this.logger.info("欢迎进入网智接口---返回档案目录信息");
        Map jsonDataMap = null;
        try {
            jsonDataMap = getParameters(request);
            this.logger.info("获取业务系统传递过来的json数据为-----------------------:" + jsonDataMap);
        } catch (IOException e) {
            e.printStackTrace();
        }

        this.logger.info("解析-----------------------:" + jsonDataMap.get("imageid"));
        String field01 = (String) jsonDataMap.get("imageid");
        String ywlxdm = (String) jsonDataMap.get("ywlxdm");
        String ywhjbh = (String) jsonDataMap.get("ywhjbh");
        String tqyyfwbm = (String) jsonDataMap.get("TQYYFWBM");
        String sz_field01 = (String) jsonDataMap.get("busiflowno");
        String businessCode = ywlxdm + ywhjbh;

        DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(GetImageAjxxAction.class.getName());

        if ("GJ02060".equalsIgnoreCase(businessCode) || "GJ0208".equalsIgnoreCase(businessCode) || "GJ02080".equalsIgnoreCase(businessCode) || "GJ01011".equalsIgnoreCase(businessCode) || "GJ02033".equalsIgnoreCase(businessCode)) {
            if (BasicStringUtil.isNotNullString(tqyyfwbm)) {
                businessCode = businessCode + tqyyfwbm;
            } else {
                tqyyfwbm = dbExecute.getFirstSQLFieldValue("SELECT TQYYFWBM FROM TQYW_FC WHERE YWLSH='" + field01 + "' AND YWLXDM='" + ywlxdm + "' AND YWHJBH='" + ywhjbh + "'");
                if (BasicStringUtil.isNotNullString(tqyyfwbm)) {
                    businessCode = businessCode + tqyyfwbm;
                }
            }
        }

        this.logger.info("--------------" + businessCode);
        String selSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE=(SELECT CODE AS AJ_TYPE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + businessCode + "'))";
        this.logger.info(selSql);
        String ajCode = dbExecute.getFirstSQLFieldValue(selSql);

        if (BasicStringUtil.isNullString(ajCode)) {
            logger.info("通过业务代码查询档案不存在！");
            selSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' or sz_field01='" + sz_field01 + "'";
            ajCode = dbExecute.getFirstSQLFieldValue(selSql);
            logger.info("selSql：" + selSql + "   ajCode:" + ajCode);
            if (BasicStringUtil.isNotNullString(ajCode)) {
                String busi = dbExecute.getFirstSQLFieldValue("SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID=(SELECT ID FROM BASIC_DOC_INFO WHERE CODE=(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'))");
                System.out.println("busi:" + busi);
                tqyyfwbm = busi.replaceAll(businessCode, "");
                logger.info("tqyyfwbm:" + tqyyfwbm);
            }
        }

        if (dbExecute.isExistsData("SELECT YWLSH FROM TQYW_FC WHERE YWLSH='" + field01 + "' AND YWLXDM='" + ywlxdm + "' AND YWHJBH='" + ywhjbh + "'")) {
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("TQYW_FC");
            dbField.addUpdateField(new DbField("TQRLBBM", (String) jsonDataMap.get("TQRLBBM")));// 提取人类别编码
            dbField.addUpdateField(new DbField("TQYYXLBM", (String) jsonDataMap.get("TQYYXLBM")));// 提取原因小类编码
            dbField.addUpdateField(new DbField("TQYYFWBM", tqyyfwbm));// 提取原因范围编码
            dbField.addUpdateField(new DbField("TQLXBM", (String) jsonDataMap.get("TQLXBM")));// 提取类型编码
            dbField.addUpdateField(new DbField("QDH", (String) jsonDataMap.get("QDH")));// 渠道号
            dbField.addUpdateField(new DbField("TQYYBM", (String) jsonDataMap.get("TQYYBM")));// 提取原因编码
            dbField.addUpdateField(new DbField("GFLX", (String) jsonDataMap.get("GFLX")));// 购房类型
            dbField.addUpdateField(new DbField("HYZK", (String) jsonDataMap.get("HYZK")));// 婚姻状况

            dbField.addWhereField(new DbField("YWLSH", field01));// 业务流水号
            dbField.addWhereField(new DbField("YWLXDM", ywlxdm));// 业务环节编号
            dbField.addWhereField(new DbField("YWHJBH", ywhjbh));// 业务场景编码

            dbExecute.ExecuteUpdateOnlyoneSQL(dbField.getUpdateSql());
        } else {
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("TQYW_FC");
            dbField.addInsertField(new DbField("YWLSH", field01));// 业务流水号
            dbField.addInsertField(new DbField("YWLXDM", ywlxdm));// 业务环节编号
            dbField.addInsertField(new DbField("YWHJBH", ywhjbh));// 业务场景编码
            dbField.addInsertField(new DbField("TQRLBBM", (String) jsonDataMap.get("TQRLBBM")));// 提取人类别编码
            dbField.addInsertField(new DbField("TQYYXLBM", (String) jsonDataMap.get("TQYYXLBM")));// 提取原因小类编码
            dbField.addInsertField(new DbField("TQYYFWBM", tqyyfwbm));// 提取原因范围编码
            dbField.addInsertField(new DbField("TQLXBM", (String) jsonDataMap.get("TQLXBM")));// 提取类型编码
            dbField.addInsertField(new DbField("QDH", (String) jsonDataMap.get("QDH")));// 渠道号
            dbField.addInsertField(new DbField("TQYYBM", (String) jsonDataMap.get("TQYYBM")));// 提取原因编码
            dbField.addInsertField(new DbField("GFLX", (String) jsonDataMap.get("GFLX")));// 购房类型
            dbField.addInsertField(new DbField("HYZK", (String) jsonDataMap.get("HYZK")));// 婚姻状况

            dbExecute.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
        }

        Map resultMap = new HashMap();
        Map listCellMap = new HashMap();
        List cellList = new ArrayList();

        if (BasicStringUtil.isNotNullString(ajCode)) {
            String jnxxSql = "SELECT * FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' ORDER BY ITEM_ORDER";
            Map jnxxMap = dbExecute.ExecuteSelectAllSQL(jnxxSql);
            Map cellMap = null;
            for (int i = 1; i < jnxxMap.size(); i++) {
                cellMap = (Map) jnxxMap.get(String.valueOf(i));
                this.logger.info(cellMap);
                listCellMap.put("listno", String.valueOf(i));
                listCellMap.put("gatherdate", cellMap.get("JNXX_DATE"));
                listCellMap.put("doctypeno", dbExecute.getFirstSQLFieldValue("SELECT FILE_CODE FROM LOAN_MAIN_AJXXNAME WHERE ID=" + cellMap.get("JNXX_NO")));
                listCellMap.put("doctypename", cellMap.get("JNXX_TITLE"));
                listCellMap.put("docpages", cellMap.get("JNXX_PAPER"));
                listCellMap.put("gatherpages", cellMap.get("FILE_NUM"));
                listCellMap.put("gatherlistno", cellMap.get("ITEM_ORDER"));
                cellList.add(listCellMap);
                listCellMap = new HashMap();
            }

            resultMap.put("imageid", field01);
            resultMap.put("DOCS", cellList);
            resultMap.put("code", "1000");
            resultMap.put("msg", "成功");
        } else {
            String qdh = (String) jsonDataMap.get("QDH");

            String jnxxSqlNoAj = "SELECT ID,FILE_CODE,NAME,DEFAULT_NUMBER,ITEM_ORDER,(CASE WHEN IS_NEED=0 THEN 0 ELSE 1 END)IS_NEED FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE ID =(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE ='" + businessCode + "'))";
            if ("1001".equalsIgnoreCase(qdh) || "1002".equalsIgnoreCase(qdh) || "1003".equalsIgnoreCase(qdh)) {
                jnxxSqlNoAj = "SELECT ID,FILE_CODE,NAME,DEFAULT_NUMBER,ITEM_ORDER,(CASE WHEN WT_IS_NEED=0 THEN 0 ELSE 1 END) IS_NEED FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE ID =(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE ='" + businessCode + "'))";
            }

            Map jnxxNoajMap = dbExecute.ExecuteSelectAllSQL(jnxxSqlNoAj);
            logger.info("jnxxSqlNoAj:" + jnxxSqlNoAj + "   " + jnxxNoajMap.size());
            Map cellMap = null;
            for (int i = 1; i < jnxxNoajMap.size(); i++) {
                cellMap = (Map) jnxxNoajMap.get(String.valueOf(i));
                this.logger.info(cellMap);

                if ("1001".equalsIgnoreCase(qdh) || "1002".equalsIgnoreCase(qdh) || "1003".equalsIgnoreCase(qdh)) {
                    listCellMap.put("listno", String.valueOf(i));
                    listCellMap.put("gatherdate", BasicDateUtil.getCurrentDateString());
                    listCellMap.put("doctypeno", cellMap.get("FILE_CODE"));
                    listCellMap.put("doctypename", cellMap.get("NAME"));
                    listCellMap.put("docpages", cellMap.get("DEFAULT_NUMBER"));
                    listCellMap.put("gatherpages", "0");
                    listCellMap.put("gatherlistno", cellMap.get("ITEM_ORDER"));
                    listCellMap.put("isgather", cellMap.get("IS_NEED"));
                    cellList.add(listCellMap);
                    listCellMap = new HashMap();
                } else if (jnxxIn(jsonDataMap, businessCode, (String) cellMap.get("ID"))) {
                    listCellMap.put("listno", String.valueOf(i));
                    listCellMap.put("gatherdate", BasicDateUtil.getCurrentDateString());
                    listCellMap.put("doctypeno", cellMap.get("FILE_CODE"));
                    listCellMap.put("doctypename", cellMap.get("NAME"));
                    listCellMap.put("docpages", cellMap.get("DEFAULT_NUMBER"));
                    listCellMap.put("gatherpages", "0");
                    listCellMap.put("gatherlistno", cellMap.get("ITEM_ORDER"));
                    listCellMap.put("isgather", cellMap.get("IS_NEED"));
                    cellList.add(listCellMap);
                    listCellMap = new HashMap();
                }
            }

            resultMap.put("imageid", field01);
            resultMap.put("DOCS", cellList);
            resultMap.put("code", "1000");
            resultMap.put("msg", "成功");
        }

        System.out.println("回传的信息" + String.valueOf(JSONObject.fromObject(resultMap)));
        return String.valueOf(JSONObject.fromObject(resultMap));
    }

    public boolean jnxxIn(Map jsonDataMap, String businessCode, String jnxxNo) {
        Map fieldMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT CUSTOM_CLASS,CUSTOM_DESC FROM BASIC_DOC_PROCESS_AJXXNAME WHERE BUSINESS_ID=(SELECT BUSINESS_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "') AND AJXXNAME_ID=" + jnxxNo);
        if (BasicStringUtil.isNullString((String) fieldMap.get("CUSTOM_CLASS"))) {
            return true;
        }

        String customDesc = (String) fieldMap.get("CUSTOM_DESC");

        boolean bRet = false;

        if (BasicStringUtil.isNotNullString(customDesc)) {
            String[] allField = customDesc.split(";");
            String[] split = null;
            String key = "";
            String desVal = "";
            String reqVal = "";
            for (int i = 0; i < allField.length; i++) {
                split = allField[i].split("=");
                key = split[0];
                desVal = split[1];

                logger.info(key + ":" + desVal);

                reqVal = (String) jsonDataMap.get(key);
                logger.info(key + ":" + reqVal);

                String[] split2 = desVal.split(",");
                if (Arrays.asList(split2).contains(reqVal)) {
                    bRet = true;
                } else {
                    bRet = false;
                    break;
                }
            }
        }

        return bRet;
    }
}