package netsmart.controller;

import basic.BasicStringUtil;
import com.alibaba.fastjson.JSON;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Controller
@CrossOrigin
@RequestMapping({"/netsmart/controller"})
public class AjxxJnxxCreateAction {
    Logger logger = Logger.getLogger(AjxxJnxxCreateAction.class.getName());

    @RequestMapping(value = {"/AjxxJnxxCreateAction"}, method = {org.springframework.web.bind.annotation.RequestMethod.POST, org.springframework.web.bind.annotation.RequestMethod.GET}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String AjxxJnxxCreate(HttpServletRequest request) {
        this.logger.info("欢迎进入网智接口---档案采集/查看接口");
        Map resultMap = new HashMap();

        Map jsonDataMap = getParameters(request);
        this.logger.info("获取业务系统传递过来的json数据为-----------------------:" + jsonDataMap);

        if (jsonDataMap == null) {
            resultMap.put("code", "1004");
            resultMap.put("msg", "获取接口参数失败！");
            resultMap.put("url", "");

            return String.valueOf(JSONObject.fromObject(resultMap));
        }

        String ywrq = (String) jsonDataMap.get("ywrq");
        if (BasicStringUtil.isNotNullString(ywrq)) {
            jsonDataMap.put("ywrq", ywrq.replaceAll("-", ""));
        }

        String busidate = (String) jsonDataMap.get("busidate");
        if (BasicStringUtil.isNotNullString(busidate)) {
            jsonDataMap.put("busidate", busidate.replaceAll("-", ""));
        }

        this.logger.info("获取业务系统传递过来的json数据解析Map为-----------------------:" + jsonDataMap);
        String ywlsh = (String) jsonDataMap.get("ywlsh");

        this.logger.info("解析ywlsh-----------------------:" + ywlsh);

        String jklx01 = (String) jsonDataMap.get("jklx");
        String jklx = null;
        if ("cj".equalsIgnoreCase(jklx01)) {
            jklx = "scan";
        } else if (("cx".equalsIgnoreCase(jklx01)) || ("fh".equalsIgnoreCase(jklx01))) {
            jklx = "query";
        }

        if (BasicStringUtil.isNotNullString(jklx, (String) jsonDataMap.get("ywlxdm"), (String) jsonDataMap.get("ywhjbh"))) {
            jsonDataMap.put("userid", jsonDataMap.get("czgyzh"));
            DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(AjxxJnxxCreateAction.class.getName());

            String businessCode = (String) jsonDataMap.get("ywlxdm") + (String) jsonDataMap.get("ywhjbh");

            if ("GJ02060".equalsIgnoreCase(businessCode) || "GJ02080".equalsIgnoreCase(businessCode) || "GJ01011".equalsIgnoreCase(businessCode) || "GJ02033".equalsIgnoreCase(businessCode)) {
                String tqyyfwbm = dbTranMgr.getFirstSQLFieldValue("SELECT TQYYFWBM FROM TQYW_FC WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + jsonDataMap.get("ywlxdm") + "' AND YWHJBH='" + jsonDataMap.get("ywhjbh") + "'");
                if (BasicStringUtil.isNotNullString(tqyyfwbm)) {
                    businessCode = businessCode + tqyyfwbm;
                }
            }

            this.logger.info("建行深开 拼接ywlxdm+ywhjbh+tqyyfwbm为businessCode-----------------------:" + businessCode);
            jsonDataMap.put("BUSINESS_CODE", businessCode);

            String ajxxField = "";
            String value = "";
            HashMap stringStringHashMap = new HashMap();
            for (Iterator localIterator = jsonDataMap.keySet().iterator(); localIterator.hasNext(); ) {
                Object reqField = localIterator.next();
                value = String.valueOf(jsonDataMap.get(String.valueOf(reqField)));
                ajxxField = dbTranMgr.getFirstSQLFieldValue("SELECT AJXX_FIELD FROM BASIC_FIELD_INFO WHERE REQ_FIELD='" + String.valueOf(reqField).toUpperCase() + "'");
                if (BasicStringUtil.isNotNullString(ajxxField)) {
                    stringStringHashMap.put(ajxxField, value);
                }
            }

            jsonDataMap.putAll(stringStringHashMap);

            String configString = systemConfigMgr.getConfigString("checkBusi");
            if ("false".equalsIgnoreCase(configString)) {
                logger.info("---开始反查业务代码---");
                String ajType = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + jsonDataMap.get("FIELD01") + "' OR SZ_FIELD01='" + jsonDataMap.get("busiflowno") + "'");
                if (BasicStringUtil.isNotNullString(ajType)) {
                    businessCode = dbTranMgr.getFirstSQLFieldValue("SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID=(SELECT ID FROM BASIC_DOC_INFO WHERE CODE='" + ajType + "')");
                    jsonDataMap.put("BUSINESS_CODE", businessCode);
                }
            }

            this.logger.info("jsonDataMap1:" + jsonDataMap);

            docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
            boolean flag = false;
            boolean oldFlag = false;
            if (jklx == "scan") {
                String paperFlag = getAjxxPaperFlag(businessCode);
                jsonDataMap.put("PAPER_FLAG", paperFlag);

                flag = ajxxJnxx.createDocument(businessCode, jsonDataMap, null);

                if (flag) {
                    this.logger.info("档案创建成功，对应流水号为：" + (String) jsonDataMap.get("ywlsh"));
                } else {
                    resultMap.put("code", "3000");
                    resultMap.put("msg", "档案创建失败：" + ajxxJnxx.getMessage());
                    resultMap.put("url", "");
                    return String.valueOf(JSONObject.fromObject(resultMap));
                }
            } else {
                businessCode = (String) jsonDataMap.get("BUSINESS_CODE");
                logger.info("businessCode:" + businessCode);
                if (ajxxJnxx.queryDocument(businessCode, jsonDataMap, null)) {
                    this.logger.info("档案查询成功，对应流水号为：" + jsonDataMap.get("ywlsh"));
                } else {
                    this.logger.info("查询档案失败，再通过sz_filed01查询: " + jsonDataMap.get("busiflowno"));
                    jsonDataMap.put("FIELD01", jsonDataMap.get("busiflowno"));
                    if (ajxxJnxx.queryDocument(businessCode, jsonDataMap, null)) {
                        this.logger.info("档案查询成功，对应sz_流水号为：" + jsonDataMap.get("busiflowno"));
                        oldFlag = true;
                    } else {

                        this.logger.info("查询档案失败，错误信息为：" + ajxxJnxx.getMessage());
                        resultMap.put("code", "3000");
                        resultMap.put("msg", "档案查询失败：" + ajxxJnxx.getMessage());
                        resultMap.put("url", "");
                        return String.valueOf(JSONObject.fromObject(resultMap));
                    }

                }
            }

            String ajFlagSql = "SELECT FLAG FROM LOAN_MAIN_AJXX WHERE FIELD01='" + jsonDataMap.get("ywlsh") + "' AND AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "'))  ";

            String ajFlag = DBExecuteMgr.getFirstSQLFieldValue(ajFlagSql);

            if ((BasicStringUtil.isNotNullString(ajFlag)) && (Integer.parseInt(ajFlag) > 20)) {
                jklx = "query";
            }

            String urlPort = "http://" + systemConfigMgr.getConfigString("jiekou.jkIp") + ":" + systemConfigMgr.getConfigString("jiekou.jkPort");

            String urlNoMd5 = "/docAjxxJnxxCreateAction.do?mode=" + jklx + "&BUSINESS_CODE=" + businessCode + "&FIELD01=" + jsonDataMap.get("ywlsh") + "&ywlsh=" + jsonDataMap.get("ywlsh") + "&user=" + jsonDataMap.get("czgyzh") + "&AJ_BRANCH="
                    + jsonDataMap.get("ywcsjgdm") + "&AJ_SCANBRANCH=" + jsonDataMap.get("ywbljgdm") + "&Date=" + getDate() + "&time=" + new Date().getTime();

            if (oldFlag) {
                urlNoMd5 = "/docAjxxJnxxCreateAction.do?mode=" + jklx + "&BUSINESS_CODE=" + businessCode + "&FIELD01=" + jsonDataMap.get("busiflowno") + "&ywlsh=" + jsonDataMap.get("ywlsh") + "&user=" + jsonDataMap.get("czgyzh") + "&AJ_BRANCH="
                        + jsonDataMap.get("ywcsjgdm") + "&AJ_SCANBRANCH=" + jsonDataMap.get("ywbljgdm") + "&Date=" + getDate() + "&time=" + new Date().getTime();
            }
            String url = urlPort + urlNoMd5;

            this.logger.info("url！！！url：" + url);

            this.logger.info("操作成功！！！");

            resultMap.put("code", "1000");
            resultMap.put("msg", "成功");
            resultMap.put("url", url);
            return String.valueOf(JSONObject.fromObject(resultMap));
        }

        resultMap.put("code", "1004");
        resultMap.put("msg", "业务系统中jklx/ywhjbh/ywlxdm某一参数传值为空");
        resultMap.put("url", "");

        return String.valueOf(JSONObject.fromObject(resultMap));
    }

    public String getAjxxPaperFlag(String businessCode) {
        return DBExecuteMgr.getFirstSQLFieldValue("SELECT IS_HAVE_PAPER FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
    }

    public String getDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        this.logger.info("当前时间：" + sdf.format(now));
        return sdf.format(now);
    }

    public Map getParameters(HttpServletRequest request) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), "utf-8"));
            StringBuffer sb = new StringBuffer("");
            String temp;
            while ((temp = br.readLine()) != null) {
                sb.append(temp);
            }
            br.close();

            String acceptjson = sb.toString();
            System.out.println("接受的json信息为" + acceptjson);
            Map dataMap = new HashMap();
            if (acceptjson != "") {
                System.out.println("进来了");
                dataMap = (Map) JSON.parse(acceptjson);
                System.out.println("转化后的json信息" + dataMap);
            }

            return dataMap;
        } catch (UnsupportedEncodingException e) {
            logger.error(e);
            e.printStackTrace();
        } catch (IOException e) {
            logger.error(e);
            e.printStackTrace();
        }

        return null;
    }
}