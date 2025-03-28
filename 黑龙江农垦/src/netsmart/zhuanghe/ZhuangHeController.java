package netsmart.zhuanghe;

import basic.BasicJsonUtil;
import database.DBExecuteMgr;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/ZhuangHeController")
public class ZhuangHeController extends HttpServlet {
    Logger logger = Logger.getLogger(getClass());
    String message = "";
    String code = "";


    @RequestMapping(value = "/addNewBox", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String addNewBox(HttpServletRequest request, HttpServletResponse response) {
        logger.info("进入新建盒子接口");




        List resList = new ArrayList<>();

        Map boxtypemap = DBExecuteMgr.ExecuteSelectAllSQL("SELECT BOXTYPE_CODE,BOXTYPE_NAME FROM BASIC_BOX_TYPE order by BOXTYPE_NAME");


        for (int i = 1; i < boxtypemap.size(); i++) {
            Map tmp = (Map) boxtypemap.get(String.valueOf(i));

            String boxtype = (String) tmp.get("BOXTYPE_CODE");
            String boxtypename = (String) tmp.get("BOXTYPE_NAME");

            Map pMap = new HashMap();
            pMap.put("id",boxtype);
            pMap.put("text",boxtypename);

            Map minboxmap = DBExecuteMgr.ExecuteSelectAllSQL("SELECT BOXTYPE_MINBOX_CODE,BOXTYPE_NAME,BOXTYPE_CODE FROM BASIC_BOX_TYPE_CNF WHERE BOXTYPE_CODE='" + boxtype + "' ORDER BY BOXTYPE_NAME");
            resList.add(pMap);

            for (int j = 1; j < minboxmap.size(); j++) {

                Map tmp2 = (Map) minboxmap.get(String.valueOf(j));
                String minboxcode = (String) tmp2.get("BOXTYPE_MINBOX_CODE");
                String minboxname = (String) tmp2.get("BOXTYPE_NAME");
                String boxcode = (String) tmp2.get("BOXTYPE_CODE");

                Map cMap = new HashMap();
                cMap.put("id",minboxcode);
                cMap.put("text",minboxname);
                cMap.put("pid",boxcode);
                resList.add(cMap);
            }

        }



        System.out.println(resList);
        return BasicJsonUtil.getJsonFromList(resList);

    }

    /*public static void main(String[] args) {




        if (connect()) {
            List resList = new ArrayList<>();

            Map boxtypemap = DBExecuteMgr.ExecuteSelectAllSQL("SELECT BOXTYPE_CODE,BOXTYPE_NAME FROM BASIC_BOX_TYPE order by BOXTYPE_NAME");


            for (int i = 1; i < boxtypemap.size(); i++) {
                Map tmp = (Map) boxtypemap.get(String.valueOf(i));

                String boxtype = (String) tmp.get("BOXTYPE_CODE");
                String boxtypename = (String) tmp.get("BOXTYPE_NAME");

                Map pMap = new HashMap();
                pMap.put("id",boxtype);
                pMap.put("text",boxtypename);

                Map minboxmap = DBExecuteMgr.ExecuteSelectAllSQL("SELECT BOXTYPE_MINBOX_CODE,BOXTYPE_NAME,BOXTYPE_CODE FROM BASIC_BOX_TYPE_CNF WHERE BOXTYPE_CODE='" + boxtype + "' ORDER BY BOXTYPE_NAME");
                resList.add(pMap);

                for (int j = 1; j < minboxmap.size(); j++) {

                    Map tmp2 = (Map) minboxmap.get(String.valueOf(j));
                    String minboxcode = (String) tmp2.get("BOXTYPE_MINBOX_CODE");
                    String minboxname = (String) tmp2.get("BOXTYPE_NAME");
                    String boxcode = (String) tmp2.get("BOXTYPE_CODE");

                    Map cMap = new HashMap();
                    cMap.put("id",minboxcode);
                    cMap.put("text",minboxname);
                    cMap.put("pid",boxcode);


                    resList.add(cMap);

                }


            }



            System.out.println(resList);
        }
    }
    public static boolean connect()
    {
        DBconnectionMgr.setUserName("nkgjj");//用户名
        DBconnectionMgr.setPassword("nkgjj");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }*/


}
