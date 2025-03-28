package netsmart.datamonitor;

import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author yuzq
 * @Description TODO
 * @Date 2021/3/3 19:40
 * @Version 1.0
 */

@Controller
@CrossOrigin(origins="*", maxAge=3600l)
@RequestMapping(value="/netsmart/datamonitor/DataMonitorController")
public class DataMonitorController {
    private DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();

    public static Map SYS_STORE_MAP = new HashMap();
    public static Map SYS_ALL_MAP = new HashMap();
    public static Map SYS_NOW_MAP = new HashMap();
    public static Map AJ_FLAG_MAP = new HashMap();
    public static Map RANK_MAM_MAP = new HashMap();
    public static Map AJ_TOTAL_MAP = new HashMap();
    public static Map BUS_TOTAL_PER_MAP = new HashMap();
    public static Map AJ_ROOM_MAP = new HashMap();
    /**
     * 文档服务器存储使用情况
     * @param request
     * @return
     */
    @RequestMapping(value = "/getStoreInfo", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getStoreInfo (HttpServletRequest request)
    {
        JSONObject resultJson = new JSONObject();
        if(SYS_STORE_MAP.size()==0)
        {
            SYS_STORE_MAP = dbTranMgr.getSelectSQLFieldMap("SELECT * FROM (" +
                    "SELECT SPACE_DEVICE,SPACE_USED,SPACE_TOTAL,SPACE_FREE,SPACE_PATH FROM MONITOR_SPACE_INFO ORDER BY CREATE_TIME DESC) WHERE ROWNUM = 1");
        }
        resultJson.put("code","200");
        resultJson.put("success","获取数据成功");
        resultJson.put("data",SYS_STORE_MAP);
        return resultJson.toString();
    }
    /**
     * 文档服务器存储使用情况
     * @param request
     * @return
     */
    @RequestMapping(value = "/getTotalDocInfo", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getTotalDocInfo (HttpServletRequest request)
    {
        JSONObject resultJson = new JSONObject();
        if(AJ_TOTAL_MAP.size()==0)
        {
            AJ_TOTAL_MAP = dbTranMgr.getSelectSQLFieldMap("SELECT * FROM (" +
                    "SELECT DOC_DATA FROM MONITOR_DOC_INFO ORDER BY CREATE_TIME DESC) WHERE ROWNUM = 1");
        }
        resultJson.put("code","200");
        resultJson.put("success","获取数据成功");
        resultJson.put("data",AJ_TOTAL_MAP);
        return resultJson.toString();
    }

    /**
     * 档案室使用情况
     * @param request
     * @return
     */
    @RequestMapping(value = "/getAJRoomInfo", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getAJRoomInfo (HttpServletRequest request)
    {
//        String nowDate = BasicDateUtil.getCurrentDateString();
        JSONObject resultJson = new JSONObject();
        if(BUS_TOTAL_PER_MAP.size()>0)
        {
            resultJson.put("code","200");
            resultJson.put("success","获取数据成功");
            resultJson.put("data",AJ_ROOM_MAP);
        }
        else
        {
            resultJson.put("code","0");
            resultJson.put("success","获取数据失败");
        }
        return resultJson.toString();
    }

    /**
     * 档案业务百分比情况
     * @param request
     * @return
     */
    @RequestMapping(value = "/getTotalBusPerInfo", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getTotalBusPerInfo (HttpServletRequest request)
    {
        JSONObject resultJson = new JSONObject();
        if(BUS_TOTAL_PER_MAP.size()>0)
        {
            resultJson.put("code","200");
            resultJson.put("success","获取数据成功");
            resultJson.put("data",BUS_TOTAL_PER_MAP);
        }
        else
        {
            resultJson.put("code","0");
            resultJson.put("success","获取数据失败");
        }
        return resultJson.toString();
    }

    /**
     * 档案统计情况
     * @param request
     * @return
     */
    @RequestMapping(value = "/getAJTotalCountInfo", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getAJTotalCountInfo (HttpServletRequest request)
    {
//        String nowDate = BasicDateUtil.getCurrentDateString();
        JSONObject resultJson = new JSONObject();
        if(AJ_TOTAL_MAP.size()>0)
        {
            resultJson.put("code","200");
            resultJson.put("success","获取数据成功");
            resultJson.put("data",AJ_TOTAL_MAP);
        }
        else
        {
            resultJson.put("code","0");
            resultJson.put("success","获取数据失败");
        }
        return resultJson.toString();
    }

    @RequestMapping(value = "/getRankManInfo", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getRankManInfo (HttpServletRequest request)
    {
//        String nowDate = BasicDateUtil.getCurrentDateString();
        JSONObject resultJson = new JSONObject();
//        List resList = new ArrayList();
//        resList.add(RANK_MAM_MAP.get(""));
        if(RANK_MAM_MAP.size()>0)
        {
            resultJson.put("code","200");
            resultJson.put("success","获取数据成功");
            resultJson.put("data",RANK_MAM_MAP);
        }
        else
        {
            resultJson.put("code","0");
            resultJson.put("success","获取数据失败");
        }
        return resultJson.toString();
    }
    @RequestMapping(value = "/getAJFlagInfo", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getAJFlagInfo (HttpServletRequest request)
    {
//        String nowDate = BasicDateUtil.getCurrentDateString();
        JSONObject resultJson = new JSONObject();
//        List resList = new ArrayList();
//        resList.add(redisUtil.readRedisHGet("AJ_FLAG_" + nowDate));
        if(AJ_FLAG_MAP.size()>0)
        {
            resultJson.put("code","200");
            resultJson.put("success","获取数据成功");
            resultJson.put("data",AJ_FLAG_MAP);
        }
        else
        {
            resultJson.put("code","0");
            resultJson.put("success","获取数据失败");
        }
        return resultJson.toString();
    }


    @RequestMapping(value = "/getSystemRunInfo/searchAll", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getSystemRunInfoSearchAll (HttpServletRequest request)
    {
        JSONObject resultJson = new JSONObject();
        if(SYS_ALL_MAP.size()>0)
        {
            resultJson.put("code","200");
            resultJson.put("success","获取数据成功");
            resultJson.put("data",SYS_ALL_MAP);
        }
        else
        {
            resultJson.put("code","0");
            resultJson.put("success","获取数据失败");
        }
        return resultJson.toString();
    }
    @RequestMapping(value = "/getSystemRunInfo/searchNow", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String getSystemRunInfoSearchNow (HttpServletRequest request)
    {
        JSONObject resultJson = new JSONObject();
        if(SYS_NOW_MAP.size()>0)
        {
            resultJson.put("code","200");
            resultJson.put("success","获取数据成功");
            resultJson.put("data",SYS_NOW_MAP);
        }
        else
        {
            resultJson.put("code","0");
            resultJson.put("success","获取数据失败");
        }
        return resultJson.toString();
    }
}
