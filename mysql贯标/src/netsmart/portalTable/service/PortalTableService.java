package netsmart.portalTable.service;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.*;
import net.sf.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class PortalTableService {
    public static Map<String, Object> AJXX_FLAGS = new HashMap();

    public static String post(String url, String jsonParams) {
        InputStream ins = null;
        BufferedReader reader = null;

        String var10;
        try {
            URL url1 = new URL(url);
            HttpURLConnection conne = (HttpURLConnection)url1.openConnection();
            conne.setDoOutput(true);
            conne.setUseCaches(false);
            conne.setRequestMethod("POST");
            conne.setConnectTimeout(30000);
            conne.setReadTimeout(50000);
            conne.setRequestProperty("Charset", "GBK");
            if (BasicStringUtil.isNotNullString(jsonParams)) {
                byte[] bytes = jsonParams.getBytes();
                conne.setRequestProperty("Content-Length", String.valueOf(bytes.length));
                OutputStream out = conne.getOutputStream();
                out.write(bytes);
                out.flush();
                out.close();
            }

            int code = conne.getResponseCode();
            if (code != 200) {
                System.out.println("请求响应错误！" + code);
                return null;
            }

            ins = conne.getInputStream();
            reader = new BufferedReader(new InputStreamReader(ins));
            String text = "";
            String line;
            if (BasicStringUtil.isNotNullString(line = reader.readLine())) {
                text = text + line;
            }

            var10 = text;
        } catch (MalformedURLException var21) {
            var21.printStackTrace();
            return null;
        } catch (IOException var22) {
            var22.printStackTrace();
            return null;
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }

                if (ins != null) {
                    ins.close();
                }
            } catch (IOException var20) {
                var20.printStackTrace();
            }

        }

        return var10;
    }
    static {
        AJXX_FLAGS.put("0", "新建");
        AJXX_FLAGS.put("12", "审核通过");
        AJXX_FLAGS.put("11", "审核未通过");
        AJXX_FLAGS.put("22", "复核通过");
        AJXX_FLAGS.put("21", "复核未通过");
        AJXX_FLAGS.put("32", "中心审核通过");
        AJXX_FLAGS.put("31", "中心审核未通过");
        AJXX_FLAGS.put("42", "同意银行放款");
        AJXX_FLAGS.put("41", "未同意银行放款");
    }

    public static void initAjxx() {
        String sql = "SELECT AJ_CODE, AJ_TYPE, AJ_NAME, AJ_SCANDATE, AJ_SCANBRANCH, FLAG FROM LOAN_MAIN_AJXX";
        Map<String, Object> all = DBExecuteMgr.ExecuteSelectSQL(sql, 0, 100000);
        if (all.size() > 1) {
            for(int i = 1; i < all.size(); ++i) {
                Map<String, Object> temp = (Map)all.get(String.valueOf(i));
                if (DBExecuteMgr.isNotExistsData("SELECT ID FROM AJXX_QUEUE WHERE AJ_CODE = '" + temp.get("AJ_CODE") + "'")) {
                    String insertSql = "INSERT INTO AJXX_QUEUE (ID, AJ_CODE, AJ_TYPE, AJ_NAME, AJ_SCANDATE, AJ_SCANBRANCH, FLAG, TYPE) VALUES (S_AJXX_QUEUE.NEXTVAL, '{:AJ_CODE}','{:AJ_TYPE}','{:AJ_NAME}','{:AJ_SCANDATE}','{:AJ_SCANBRANCH}','{:FLAG}',1)";
                    insertSql = BasicParamString.getParseString(insertSql, temp);
                    if (!DBExecuteMgr.ExecuteUpdateOnlyoneSQL(insertSql)) {
                        System.out.println("插入失败：" + insertSql);
                        break;
                    }
                }
            }
        }

    }

    public static void main(String[] args) {
        DBconnectionMgr.setDbType("oracle");
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@localhost:1521:orcl");
        DBconnectionMgr.setUserName("zjgjj");
        DBconnectionMgr.setPassword("zjgjj");
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");
        DBconnectionMgr.setConnectionNumber(10);
        DBconnectionMgr.setMaxIdelNumber(10);
        if (DBconnectionMgr.initConnection()) {
            String selectSql = "select t.aj_code, t.jnxx_no, t.jnxx_title from  t where aj_code=2015000164003626";
            Map map = DBExecuteMgr.ExecuteSelectAllSQL(selectSql);

            for(int i = 1; i < map.size(); ++i) {
                System.out.println(map.get(String.valueOf(i)));
            }

            System.out.println(map);
        } else {
            System.out.println("失败");
        }

    }

    private static void THINGS_PROFILE(List<Map<String, String>> list, DBExecuteTranInterface dbTran) {
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            Map<String, String> item = (Map)var3.next();
            if (!dbTran.isExistsData("SELECT PK_MARK FROM THINGS_PROFILE WHERE PK_MARK='" + (String)item.get("PK_MARK") + "'")) {
                DbFieldSqlUtil util = new DbFieldSqlUtil("THINGS_PROFILE");
                util.addInsertField(new DbField("ID", (String)item.get("ID"), "NUMBER"));
                util.addInsertField(new DbField("CATEGORY", (String)item.get("CATEGORY"), "NUMBER"));
                util.addInsertField(new DbField("ALLOW_RANGE", (String)item.get("ALLOW_RANGE"), "NUMBER"));
                util.addInsertField(new DbField("PK_MARK", (String)item.get("PK_MARK")));
                util.addInsertField(new DbField("NAME", (String)item.get("NAME")));
                util.addInsertField(new DbField("FLAG", (String)item.get("FLAG")));
                util.addInsertField(new DbField("CREATOR", (String)item.get("CREATOR")));
                util.addInsertField(new DbField("CREATE_TIME", "to_date('" + (String)item.get("CREATE_TIME") + "','yyyy-mm-dd hh24:mi:ss')", "NUMBER"));
                util.addInsertField(new DbField("THINGS_TYPE", (String)item.get("THINGS_TYPE")));
                util.addInsertField(new DbField("SOURCE", "2"));
                util.addInsertField(new DbField("IS_SYNC", "1"));
                dbTran.ExecuteUpdateOnlyoneSQL(util.getInsertSql());
            }
        }

    }

    private static void THINGS_DETAILS(List<Map<String, Object>> list, DBExecuteTranInterface dbTran) {
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            Map<String, Object> item = (Map)var3.next();
            DbFieldSqlUtil util = new DbFieldSqlUtil("THINGS_DETAILS");
            util.addInsertField(new DbField("ID", (String)item.get("ID"), "NUMBER"));
            util.addInsertField(new DbField("THING_ID", (String)item.get("THING_ID"), "NUMBER"));
            util.addInsertField(new DbField("ACTION_DATE", "to_date('" + item.get("ACTION_DATE") + "','yyyy-mm-dd hh24:mi:ss')", "NUMBER"));
            util.addInsertField(new DbField("ACTION_NAME", (String)item.get("ACTION_NAME")));
            util.addInsertField(new DbField("FLAG", (String)item.get("FLAG")));
            dbTran.ExecuteUpdateOnlyoneSQL(util.getInsertSql());
        }

    }

    public static void syncBacklog(DBExecuteTranInterface dbTran, String userCode) {
        System.out.println("网厅同步中。。。");
        String url = "https://scan.netsmart.cn/SendController.do?action=getNewData";
        if (BasicStringUtil.isNotNullString(userCode)) {
            url = url + "&userCode=" + userCode;
        }

        String text = post(url, (String)null);
        if (BasicStringUtil.isNotNullString(text)) {
            Map<String, Object> map = (Map) JSONObject.fromObject(text).get("INSERT");
            List<Map<String, String>> THINGS_PROFILE = (List)map.get("THINGS_PROFILE");
            List<Map<String, Object>> THINGS_DETAILS = (List)map.get("THINGS_DETAILS");
            System.out.println(map);
            THINGS_PROFILE(THINGS_PROFILE, dbTran);
            THINGS_DETAILS(THINGS_DETAILS, dbTran);
        }

    }
}
