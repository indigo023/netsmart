package storeMgr.ajax;

import basic.BasicEndecrypt;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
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
import java.util.Map;

public class AjxxJnxxCreateAction implements AjaxJsonInterface {
    Logger logger = Logger.getLogger(getClass());

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {

        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");

        System.out.println("欢迎进入网智接口---档案采集/查看接口");
        Map resultMap = new HashMap();

        JSONObject jsondata = null;
        try {
            jsondata = getParameters(request);
            logger.info("获取业务系统传递过来的json数据为-----------------------:" + jsondata);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        Map jsonDataMap = JSONObject.fromObject(jsondata);
        logger.info("获取业务系统传递过来的json数据解析Map为-----------------------:" + jsonDataMap);
        String ywlsh = (String) jsonDataMap.get("ywlsh");

        System.out.println("解析ywlsh-----------------------:" + ywlsh);

        String businessCode = (String) jsonDataMap.get("ywlxdm") + "-" + (String) jsonDataMap.get("ywhjbh");
        String jklx = null;
        if ("cj".equals((String) jsonDataMap.get("jklx"))) {
            jklx = "scan";
        } else if (("cx".equals((String) jsonDataMap.get("jklx"))) || ("fh".equals((String) jsonDataMap.get("jklx")))) {
            jklx = "query";
        }


        if (BasicStringUtil.isNotNullString(jklx, (String) jsonDataMap.get("ywlxdm"), (String) jsonDataMap.get("ywhjbh"))) {
            jsonDataMap.put("userid", (String) jsonDataMap.get("czgyzh"));

            String ajxxField = "";
            String value = "";
            DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(AjxxJnxxCreateAction.class.getName());
            for (Object reqField : jsonDataMap.keySet()) {
                value = String.valueOf(jsonDataMap.get(String.valueOf(reqField)));
                ajxxField = dbTranMgr.getFirstSQLFieldValue("SELECT AJXX_FIELD FROM BASIC_FIELD_INFO WHERE REQ_FIELD='" + reqField + "'");
                if (BasicStringUtil.isNotNullString(ajxxField)) {
                    jsonDataMap.put(ajxxField, value);

                }
            }
            System.out.println("jsonDataMap:" + jsonDataMap);

            docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
            boolean flag = false;
            if (jklx == "scan") {
                flag = ajxxJnxx.createDocument(businessCode, jsonDataMap, null);

                if (flag) {
                    System.out.println("档案创建成功，对应流水号为：" + (String) jsonDataMap.get("ywlsh"));
                } else {
                    resultMap.put("code", "3000");
                    resultMap.put("msg", "档案创建失败：" + ajxxJnxx.getMessage());
                    resultMap.put("url", "");
                    actionItem.setAjaxReturnMap(resultMap);
                    return true;
                }
            } else {
                flag = ajxxJnxx.queryDocument(businessCode, jsonDataMap, null);

                if (flag) {
                    System.out.println("档案查询成功，对应流水号为：" + jsonDataMap.get("ywlsh"));
                } else {
                    System.out.println("查询档案失败，错误信息为：" + ajxxJnxx.getMessage());
                    resultMap.put("code", "3000");
                    resultMap.put("msg", "档案查询失败：" + ajxxJnxx.getMessage());
                    resultMap.put("url", "");
                    actionItem.setAjaxReturnMap(resultMap);
                    return true;
                }

            }

            String ajFlagSql = "select flag from loan_main_ajxx where field01='" + jsonDataMap.get("ywlsh") + "'  and aj_type = (select code from basic_doc_info where id = (select doc_id from basic_doc_business where business_code='" + businessCode + "'))  ";

            String ajFlag = DBExecuteMgr.getFirstSQLFieldValue(ajFlagSql);

            if (BasicStringUtil.isNotNullString(ajFlag)) {
                if (Integer.parseInt(ajFlag) > 20) {
                    jklx = "query";
                }

            }

            String urlPort = "http://" + systemConfigMgr.getConfigString("jiekou.jkIp") + ":" + systemConfigMgr.getConfigString("jiekou.jkPort");
            String urlNoMd5 = "/docAjxxJnxxCreateAction.do?mode=" + jklx + "&BUSINESS_CODE=" + businessCode + "&FIELD01=" + (String) jsonDataMap.get("ywlsh") + "&ywlsh=" + (String) jsonDataMap.get("ywlsh") + "&user=" + (String) jsonDataMap.get("czgyzh") +
                    "&AJ_BRANCH=" + (String) jsonDataMap.get("ywcsjgdm") + "&Date=" + getDate() + "&time=" + new Date().getTime();
            String md5 = BasicEndecrypt.md5(urlNoMd5);
            String url = urlPort + urlNoMd5 + "&md5=" + md5;

            System.out.println("操作成功！！！");

            resultMap.put("code", "1000");
            resultMap.put("msg", "成功");
            resultMap.put("url", url);
            actionItem.setAjaxReturnMap(resultMap);
            return true;
        }

        resultMap.put("code", "1004");
        resultMap.put("msg", "业务系统中jklx/ywhjbh/ywlxdm某一参数传值为空");
        resultMap.put("url", "");
        actionItem.setAjaxReturnMap(resultMap);


        return true;
    }


    public static JSONObject getParameters(HttpServletRequest request) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(
                request.getInputStream(), "utf-8"));
        StringBuffer sb = new StringBuffer("");
        String temp;
        while ((temp = br.readLine()) != null) {
//      String temp;
            System.out.println(temp);
            sb.append(temp);
        }
        br.close();
        String acceptjson = sb.toString();
        System.out.println("acceptjson:" + acceptjson);
        JSONObject jo = null;
        if (acceptjson != "") {
            jo = JSONObject.fromObject(acceptjson);
        }
        return jo;
    }

    public String getDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        System.out.println("当前时间：" + sdf.format(now));
        return sdf.format(now);
    }
}
