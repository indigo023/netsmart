package nkgjj.ajax.action;

import basic.BasicStringUtil;
import database.ClobField;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/*
 *  报文获取接口 ： 只获取报文并记表
 */

public class BaowenGuidangAction implements AjaxJsonInterface {
    public static final Logger log = Logger.getLogger(BaowenGuidangAction.class.getName());

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr arg2) {
        log.info("***进入获取报文接口****");
        // 添加跨域请求
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        ajaxJsonActionItem.response.setHeader("Content-type", "text/html;charset=UTF-8");

        String initJSONBody = null;
        try {
            initJSONBody = initJSONBody(request);
        } catch (IOException e) {
            e.printStackTrace();
        }
        log.info("------获取到的参数为：" + initJSONBody);
        //解密链接参数
        //生成uuid之后记表
        String uuid = UUID.randomUUID().toString();
        Map retMap = new HashMap();
        if (BasicStringUtil.isNotNullString(initJSONBody)) {

            Map jsonDataMap = JSONObject.fromObject(initJSONBody);

            String source_type = (String) jsonDataMap.get("source_type");//留痕类型
            String bwyw = (String) jsonDataMap.get("bwyw");//报文原文
            String qqsj = (String) jsonDataMap.get("qqsj");//请求时间
            String qqdw = (String) jsonDataMap.get("qqdw");//请求单位

            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            if (BasicStringUtil.isNotNullString(bwyw)) {
                if (insertMessageData(dbTran, bwyw, uuid, retMap, source_type, qqsj, qqdw)) {
                    retMap.put("code", "1");
                    retMap.put("uuid", uuid);
                    retMap.put("message", "获取到报文数据并记录成功！");
                    log.info("10013---获取到报文数据后，记表成功了！");
                } else {
                    retMap.put("code", "0");
                    log.error("10014---获取到报文数据后，记表失败了！");
                }
            } else {
                retMap.put("code", "0");
                retMap.put("message", "10015---传递的参数bwyw为空！");
                log.error("10015---传递的参数bwyw为空！");
            }
        } else {
            retMap.put("code", "0");
            retMap.put("message", "10016---接收到的信息为空！");
            log.error("10016---接收到的信息为空！");
        }
        ajaxJsonActionItem.response.setCharacterEncoding("UTF-8");
        ajaxJsonActionItem.setAjaxReturnMap(retMap);
        return true;
    }

    private String initJSONBody(HttpServletRequest request) throws IOException
    {
        StringBuilder sb = null;
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(request.getInputStream(), "UTF-8"));

            String line = null;
            sb = new StringBuilder();
            while ((line = br.readLine()) != null) {
                sb.append(line);
                sb.append("\r\n");
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            br.close();

        }

        return sb.toString();
    }


    // 更新表
    private boolean insertMessageData(DBExecuteTranMgr dbTran, String dataMessage, String uuidData, Map retMap, String source_type, String qqsj, String qqdw) {
        // 记录表： BS_BAOWEN_INFO (id,do_Uuid,message_Data,create_time);
        String id = dbTran.getSequence("S_BS_BAOWEN_INFO");
        String insertSql = "INSERT INTO BS_BAOWEN_INFO (ID,do_Uuid,source_type,qqsj,qqdw) VALUES (" + id + ",'" + uuidData + "','" + source_type + "','" + qqsj + "','" + qqdw + "')";
        if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
            ClobField clobfield = new ClobField();
            clobfield.setClobString(dataMessage);
            String updatesql = "UPDATE BS_BAOWEN_INFO SET DATA_MESSAGE=? WHERE ID ='" + id + "' AND do_Uuid='" + uuidData + "'";
            if (DBExecuteMgr.UpdateClobField(updatesql, clobfield) > 0) {
                log.info("记录待处理的报文clob成功，doUuid:" + uuidData);
                retMap.put("message", "记录待处理的报文clob成功，doUuid:" + uuidData);
                return true;
            } else {
                log.info("记录待处理的报文，失败了，doUuid:" + uuidData);
                retMap.put("message", "记录待处理的报文，失败了，doUuid:" + uuidData + ";sql:" + updatesql);
            }
        } else {
            log.info("将错误的报文数据写库，失败了！doUuid:" + uuidData + ";sql:" + insertSql);
            retMap.put("message", "将错误的报文数据写库，失败了！doUuid:" + uuidData + ";sql:" + insertSql);
        }
        return false;
    }
}
