package danganjia;

import basic.BasicDateUtil;
import basic.BasicParamString;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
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
import systemconfig.systemConfigMgr;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class GetHumAndTempEtl implements EtlCustomRunInterface {

    private final Logger logger = Logger.getLogger(GetHumAndTempEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        Map postMap = new HashMap();
        DBExecuteTranMgr TranMgr = new DBExecuteTranMgr(GetHumAndTempEtl.class.getName());

        if (getHumAndTemp(TranMgr, postMap)) {
            System.out.println("获取温度成功");
            logger.info("获取温湿度成功");
            return 1;
        } else {
            System.out.println("获取温湿度失败");
            logger.info("获取温湿度失败");
        }


        return 0;
    }

    public boolean getHumAndTemp(DBExecuteTranMgr TranMgr, Map postMap) {
        boolean flag = false;
        String url = "";
        Map dataMap = new HashMap();

        String storeCode = systemConfigMgr.getConfigString("StoreCode");
        postMap.put("StoreCode", storeCode);

        for (int i = 1; i <= 3; i++) {
            if (i == 1) {
                url = systemConfigMgr.getConfigString("MiJiJiaUrl.NO1") + "ReportStatus";
                postMap.put("QuNo", i);
                dataMap.put("QuNo", i);
            } else if (i == 2) {
                url = systemConfigMgr.getConfigString("MiJiJiaUrl.NO2") + "ReportStatus";
                postMap.put("QuNo", i);
                dataMap.put("QuNo", i);
            } else if (i == 3) {
                url = systemConfigMgr.getConfigString("MiJiJiaUrl.NO3") + "ReportStatus";
                postMap.put("QuNo", i);
                dataMap.put("QuNo", i);
            }

            JSONObject jsonObject = JSONObject.fromObject(postMap);
            String result = doPostForJson(url, jsonObject);
            System.out.println("*******************"+result);

            JSONObject responsejson = JSONObject.fromObject(result);
            Map<String, Object> data = (Map<String, Object>) responsejson.get("data");

            double Temp = Double.valueOf( data.get("Temp").toString());
            double Hum=Double.valueOf( data.get("Hum").toString());

            logger.info("---温度Temp:" + Temp + "---湿度Hum:" + Hum);
            dataMap.put("Temp", Temp);
            dataMap.put("Hum", Hum);

            if (updateTempAndHum(TranMgr, dataMap)) {
                flag = true;
                System.out.println("更新温湿度表成功");
                logger.info("更新温湿度表成功");
            } else {
                flag = false;
                System.out.println("更新温湿度表失败");
                logger.info("获取温湿度失败");
            }
        }

        return flag;
    }

    private boolean updateTempAndHum(DBExecuteTranMgr tranMgr, Map dataMap) {

        Boolean flag = false;
        Map tempHumMap = null;
        String noteDate = BasicDateUtil.getCurrentDateString();//获取当前日期
        int hourPoint = BasicDateUtil.getCurrentHour();//获取当前整点时间
        String exeitSql = "SELECT * FROM BASIC_ROOM_HUMID1 WHERE NOTE_DATE='" + noteDate + "' AND HOURPOINT =" + hourPoint + " AND QUNO=" + dataMap.get("QuNo") + "";
        String exeitSql2 = "SELECT * FROM BASIC_ROOM_HUMID WHERE NOTE_DATE='" + noteDate + "' AND QUNO=" + dataMap.get("QuNo") + "";
        String insertSql1 = "INSERT INTO BASIC_ROOM_HUMID1 VALUES('" + noteDate + "'," + hourPoint + "," + dataMap.get("Temp") + "," + dataMap.get("Hum") + "," + dataMap.get("QuNo") + ")";
        String selectSql = "SELECT MAX(TEMP) MAXTEMP,MIN(TEMP) MINTEMP,AVG(TEMP) AVGTEMP,MAX(HUM) MAXHUM,MIN(HUM) MINHUM,AVG(HUM) AVGHUM FROM BASIC_ROOM_HUMID1 WHERE QUNO=" + dataMap.get("QuNo") + " AND NOTE_DATE='" + noteDate + "'";
        String insertSql2 = "INSERT INTO BASIC_ROOM_HUMID (NOTE_DATE,MAXTEMP,MINTEMP,AVGTEMP,MAXHUM,MINHUM,AVGHUM,QUNO) VALUES('" + noteDate + "',{:MAXTEMP},{:MINTEMP},{:AVGTEMP},{:MAXHUM},{:MINHUM},{:AVGHUM}," + dataMap.get("QuNo") + ") ";
        String updateSql = "UPDATE  BASIC_ROOM_HUMID SET MAXTEMP='{:MAXTEMP}',MINTEMP='{:MINTEMP}',AVGTEMP='{:AVGTEMP}',MAXHUM='{:MAXHUM}',MINHUM='{:MINHUM}',AVGHUM='{:AVGHUM}' WHERE  QUNO=" + dataMap.get("QuNo") + "AND NOTE_DATE='" + noteDate + "'";

        System.out.println("exeitSql  :" + exeitSql);
        if (tranMgr.isExistsData(exeitSql)) {
            System.out.println("selectSql   :" + selectSql);
            tempHumMap = tranMgr.getSelectSQLFieldMap(selectSql);

            System.out.println("exeitSql2  :" + exeitSql2);
            if (tranMgr.isExistsData(exeitSql2)) {
                //System.out.println("updateSql :" + BasicParamString.getParseString(updateSql, tempHumMap));
                flag = tranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, tempHumMap));
            } else {
                //System.out.println("insertSql2 :" + BasicParamString.getParseString(insertSql2, tempHumMap));
                flag = tranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql2, tempHumMap));
            }

        } else {
            int i = tranMgr.ExecuteUpdateSQL(insertSql1);
            tempHumMap = tranMgr.getSelectSQLFieldMap(selectSql);

            System.out.println("exeitSql2  :" + exeitSql2);
            if (tranMgr.isExistsData(exeitSql2)) {
                //System.out.println("updateSql :" + BasicParamString.getParseString(updateSql, tempHumMap));
                flag = tranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, tempHumMap));
            } else {
                //System.out.println("insertSql2 :" + BasicParamString.getParseString(insertSql2, tempHumMap));
                flag = tranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql2, tempHumMap));
            }
        }


        return flag;
    }

    public static String doPostForJson(String url, JSONObject jsonParams) {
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
                    strRequest = "Error Response" + closeableHttpResponse.getStatusLine().getStatusCode();
                }
            }
            return strRequest;

        } catch (ClientProtocolException e) {
            e.printStackTrace();
            return "协议异常";
        } catch (ParseException e) {
            e.printStackTrace();
            return "解析异常";
        } catch (IOException e) {
            e.printStackTrace();
            return "传输异常";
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
