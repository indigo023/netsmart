package danganjia;

import basic.BasicParamString;
import database.DBExecuteTranInterface;
import net.sf.json.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.ParseException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import systemconfig.systemConfigMgr;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SoldoutAjxx implements customBasicSqlRunInterface {
    @Override
    public int sqlExecute(RSMemoryMgr rsMemoryMgr, String s) {

        System.out.println("执行下架");
        Map resultMap = new HashMap();

        String ajCode = rsMemoryMgr.getRowChangeSqlParseValue("row", "AJ_CODE");
        System.out.println("AJ_CODE:" + ajCode);

        if (GetroomID(rsMemoryMgr.dbExecTran, ajCode, resultMap)) {
            rsMemoryMgr.actionMessage("打开档案架，开始下架");
            return 1;
        } else {
            rsMemoryMgr.actionMessage((String) resultMap.get("message"));
            return 0;
        }
    }


    public static boolean GetroomID(DBExecuteTranInterface dbExecTran, String ajCode, Map resultMap) {
        boolean flag = false;
        Map postMap=new HashMap();

        String boxIdSql = "SELECT BOX_WKBl FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";

        String selectSql = "SELECT b.NAME,a.STACK_ROW,a.STACK_COL,a.STACK_BACK FROM DOC_BOX_WKBL a,BASIC_ROOM_INFO b WHERE a.STACK_ID=b.ID and a.BOX_ID='{:BOX_WKBL}'";
        Map boxMap  =dbExecTran.getSelectSQLFieldMap(boxIdSql);

        Map fieldMap = dbExecTran.getSelectSQLFieldMap(BasicParamString.getParseString(selectSql,boxMap));
        System.out.println("fieldMapsql:"+BasicParamString.getParseString(selectSql,boxMap));

        String ajroomStr = (String) fieldMap.get("NAME");
        System.out.println(ajroomStr);

        String QuNo = ajroomStr.substring(0, ajroomStr.indexOf("区"));
        String ColNo = ajroomStr.substring(ajroomStr.indexOf("区") + 1, ajroomStr.indexOf("号"));
        int LeNo = Integer.parseInt((String) fieldMap.get("STACK_COL"));
        int DivNo = Integer.parseInt((String) fieldMap.get("STACK_ROW"));
        int zyNoCode = Integer.parseInt((String) fieldMap.get("STACK_BACK"));
        int ZyNo = 0;
        if (zyNoCode == 0) {
            ZyNo = 1;
        } else {
            ZyNo = 2;
        }
        postMap.put("QuNo", Integer.parseInt(QuNo));//区号
        postMap.put("ColNo", Integer.parseInt(ColNo));//列号
        postMap.put("LeNo", LeNo);//节号
        postMap.put("DivNo", DivNo);//层号
        postMap.put("ZyNo", ZyNo);//（左2右）
        System.out.println("==================");
        System.out.println("postMap:" + postMap);

        if (CallDangAnJia(postMap,resultMap)) {
            flag = true;
        } else {
            flag = false;
        }


        return flag;
    }

    private static boolean CallDangAnJia(Map postMap,Map resultMap) {
        boolean flag = false;

        String url = "";

        int quNo = (Integer) postMap.get("QuNo");
        if (quNo == 1) {
            url = systemConfigMgr.getConfigString("MiJiJiaUrl.NO1") + "OpenCol";
        } else if (quNo == 2) {
            url = systemConfigMgr.getConfigString("MiJiJiaUrl.NO2") + "OpenCol";
        } else if (quNo == 3) {
            url = systemConfigMgr.getConfigString("MiJiJiaUrl.NO3") + "OpenCol";
        }
        JSONObject jsonObject = JSONObject.fromObject(postMap);
        System.out.println("调用链接：" + url);
        System.out.println("请求json数据:" + jsonObject);

        String result = doPostForJson(url, jsonObject,resultMap);
        System.out.println(result);
        JSONObject json = JSONObject.fromObject(result);
        Map<String, Object> map = json;
        String messageFlag = (String) map.get("success");

        if ("0".equals(messageFlag)) {
            flag = true;
            System.out.println("调用档案架！");
        } else if ("1".equals(messageFlag)) {
            flag = false;
            System.out.println("调用档案架失败！");
        }
        return flag;
    }

    //调用链接并传递参数json   post请求
    public static String doPostForJson(String url, JSONObject jsonParams,Map resultMap) {
        // 获得Http客户端
        CloseableHttpClient closeableHttpClient = HttpClients.createDefault();

        // 创建Post请求
        HttpPost httpPost = new HttpPost(url);

        httpPost.setHeader("Content-Type", "application/json");

        // 响应模型
        CloseableHttpResponse closeableHttpResponse = null;
        try {
            StringEntity entity = new StringEntity(jsonParams.toString(), "utf-8");
            entity.setContentEncoding("utf-8");
            entity.setContentType("application/json");
            //post请求是将参数放在请求体里面传过去的;这里将entity放入post请求体中
            httpPost.setEntity(entity);

            //执行post请求
            closeableHttpResponse = closeableHttpClient.execute(httpPost);
            String strRequest = "";
            if (null != closeableHttpResponse && !"".equals(closeableHttpResponse)) {
                if (closeableHttpResponse.getStatusLine().getStatusCode() == 200) {
                    //获取响应实体
                    HttpEntity httpEntity = closeableHttpResponse.getEntity();
                    strRequest = EntityUtils.toString(httpEntity);
                } else {
                    resultMap.put("success", "1");
                    resultMap.put("message", "请求失败");
                    strRequest = JSONObject.fromObject(resultMap).toString();
                }
            }
            return strRequest;

        } catch (ClientProtocolException e) {
            e.printStackTrace();
            resultMap.put("success", "1");
            resultMap.put("message", "协议异常");
            return JSONObject.fromObject(resultMap).toString();
        } catch (ParseException e) {
            e.printStackTrace();
            resultMap.put("success", "1");
            resultMap.put("message", "参数解析异常");
            return JSONObject.fromObject(resultMap).toString();
        } catch (IOException e) {
            e.printStackTrace();
            resultMap.put("success", "1");
            resultMap.put("message", "网络传输异常");
            return JSONObject.fromObject(resultMap).toString();
        } finally {
            try {
                if (closeableHttpClient != null) {
                    closeableHttpClient.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
