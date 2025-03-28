package netsmart.sixingjiance.service.impl.jiancefunction;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import netsmart.sixingjiance.service.DzdaSxjc;
import netsmart.sixingjiance.service.util.SixingJianceUtil;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FUNCTION_WENJIAN_BISAO implements DzdaSxjc {
    private final Logger logger = Logger.getLogger(FUNCTION_WENJIAN_BISAO.class.getName());

    public boolean sxjc(DBExecuteTranMgr dbTran, Map ajMap, Map messageMap, HttpServletRequest request) {
        String ajCode = (String) ajMap.get("AJ_CODE");
        this.logger.info("附件数据完整性检测ajCode:" + ajCode);
        String checkfileSql = "select CHECK_ERROR_DESC from check_fangan_jdmx_config where fa_jdmx_id =" + messageMap.get("FANGAN_MX_ID") + " AND CHECK_CODE = '" + messageMap.get("FUNCTION_CODE") + "'  ";
        String checkErrorDesc = dbTran.getFirstSQLFieldValue(checkfileSql);
        boolean flag = false;
        String ajType = dbTran.getFirstSQLFieldValue("select aj_type from loan_main_ajxx where aj_code ='" + ajCode + "'");
        List<Map<String, String>> list = dbTran.ExecuteSelectAllSQL2List("select distinct JIANCE_FENZU from loan_main_ajxxname where JIANCE_FENZU is not null and aj_type='" + ajType + "'");
        this.logger.info("目录分组必扫项检测···");
        StringBuilder fenZuErrMessage = new StringBuilder();
        if (list != null && list.size() > 0) {
            boolean exitFlag = false;
            for (Map<String, String> tmpMap : list) {
                exitFlag = false;
                String jiCeFenZu = tmpMap.get("JIANCE_FENZU");
                List<Map<String, String>> ajxxNameList = dbTran.ExecuteSelectAllSQL2List("select id,name from loan_main_ajxxname where JIANCE_FENZU='" + jiCeFenZu + "' and aj_type='" + ajType + "'");
                for (Map<String, String> tmpMap2 : ajxxNameList) {
                    String jnxxNo = tmpMap2.get("ID");
                    String jnxxName = tmpMap2.get("NAME");
                    logger.info("正在检测目录：" + jnxxName);
                    String sql = "select 1 from loan_main_file where aj_code='" + ajCode + "' and jnxx_no='" + jnxxNo + "'";
                    if (dbTran.isExistsData(sql)) {
                        exitFlag = true;
                        logger.info("目录分组" + jiCeFenZu + "下" + jnxxName + "有文件！此分组通过！");
                        break;
                    } else {
                        logger.info("目录分组" + jiCeFenZu + "下" + jnxxName + "无文件！");
                        exitFlag = false;
                    }
                }

                if (!exitFlag) {
                    fenZuErrMessage.append(jiCeFenZu).append(",");
                }
            }
        }

        String jnxxSql = "select JNXX_NO,JNXX_TITLE from loan_main_jnxx where aj_code ='" + ajCode + "'  and jnxx_no in (select id from loan_main_ajxxname where is_need=1 and aj_type='" + ajType + "') ";
        Map alljnxxMap = dbTran.ExecuteSelectAllSQL(jnxxSql);
        if (alljnxxMap.size() > 1) {
            String errMessage = "";
            Map<Object, Object> tempMap = new HashMap<>();
            for (int i = 1; i < alljnxxMap.size(); i++) {
                tempMap = (Map<Object, Object>) alljnxxMap.get(String.valueOf(i));
                String jnxxNo = (String) tempMap.get("JNXX_NO");
                String JNXX_TITLE = (String) tempMap.get("JNXX_TITLE");
                if (!dbTran.isExistsData("select aj_code from loan_main_file where aj_code='" + ajCode + "' and jnxx_no=" + jnxxNo)) {
                    errMessage = "必扫目录" + JNXX_TITLE + "下无文件！";
                    logger.error(errMessage);
                    fenZuErrMessage.append("必扫项：").append(JNXX_TITLE).append(",");
                }
            }
        } else {
            logger.info("该笔档案中，无必扫目录。");
        }

        if (fenZuErrMessage.length() > 0) {
            fenZuErrMessage.deleteCharAt(fenZuErrMessage.length() - 1);
            logger.error("目录分组" + fenZuErrMessage + "下无文件！");
            messageMap.put("CHECK_CODE", "0");
            messageMap.put("CHECK_MESSAGE", "目录分组" + fenZuErrMessage + "下无文件！");
        } else {
            messageMap.put("CHECK_CODE", "1");
            messageMap.put("CHECK_MESSAGE", "验证通过！");
        }
        logger.info("messageMap = " + messageMap);

        return true;
    }

    private boolean checkFileHeGui(DBExecuteTranMgr dbTran, Map tempMap, int i) {
        boolean flag = false;
        docClient client = SixingJianceUtil.getDocClient();
        if (client != null) {
            String fileTempPath = BasicFileUtil.getMakeFilePath(SixingJianceUtil.getRootPath(), "temp", (String) tempMap.get("AJ_CODE"));
            BasicFileUtil.makeDirectory(fileTempPath);
            client.setLocalDirectory(fileTempPath);
            if (client.openDocument((String) tempMap.get("AJ_CODE"), (String) tempMap.get("JNXX_NO"), 1)) {
                String loadFile = client.loadFile(Integer.valueOf((String) tempMap.get("PAGE_NO")).intValue());
                if (BasicStringUtil.isNotNullString(loadFile))
                    flag = true;
                client.closeDocument();
            }
            client.disConnectServer();
        }
        return flag;
    }
}
