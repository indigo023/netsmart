package netsmart.sixingjiance.service.util;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.json.miniui.MiniBindEbsUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public class SixingJianceUtil {
    private static Logger logger = Logger.getLogger(SixingJianceUtil.class.getName());

    public static boolean markCheckResult(Map messageMap, DBExecuteTranMgr dbTran, String ajCode) {
        boolean retFlag = false;
        String CHECK_MESSAGE = String.valueOf(messageMap.get("CHECK_MESSAGE"));
        if (BasicStringUtil.isNullString(CHECK_MESSAGE)) {
            CHECK_MESSAGE = "";
        }
        String insertSql = "insert into basic_sixing_mark_data (id,aj_code,JC_JD,SIXING_CODE,CHECK_FLAG,CHECK_DESC) values  (s_basic_sixing_mark_data.nextval,'" + ajCode + "','" + messageMap.get("JC_JD") + "','" + messageMap.get("SIXING_CODE") + "'" + ",'" + messageMap.get("CHECK_CODE") + "','" +
                CHECK_MESSAGE + "' )";
        if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
            retFlag = true;
        } else {
            logger.error("记录检测结果信息失败了！");
        }
        return retFlag;
    }

    public static boolean isNumeric(String str) {
        if (BasicStringUtil.isNotNullString(str)) {
            for (int i = str.length(); --i >= 0; ) {
                if (!Character.isDigit(str.charAt(i)))
                    return false;
            }
            return true;
        }
        return false;
    }

    public static String getFileShowName(HttpServletRequest request, String itemDbCode) {
        String fieldName = "";
        try {
            String rsmemoryName = "DOC_MODEL_QUERY";
            String fieldNameStr = MiniBindEbsUtil.getRSFieldData(request, rsmemoryName, itemDbCode);
            if (BasicStringUtil.isNotNullString(fieldNameStr)) {
                JSONObject jSONObject = JSONObject.fromObject(fieldNameStr);
                fieldName = (String) jSONObject.get("fieldShowName");
            }
        } catch (Exception e) {
            fieldName = itemDbCode;
        }
        if (BasicStringUtil.isNullString(fieldName))
            fieldName = itemDbCode;
        return fieldName;
    }

    public static String getRootPath() {
        String classpath = SixingJianceUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static docClient getDocClient() {
        String ip = docServerConfig.getConfigString("svrAddr");
        String port = docServerConfig.getConfigString("svrPort");
        docClient client = new docClient();
        if (client.connectServer(ip, Integer.valueOf(port).intValue(), "libo", "888888"))
            return client;
        logger.error("文档服务连接失败了！");
        return null;
    }
}
