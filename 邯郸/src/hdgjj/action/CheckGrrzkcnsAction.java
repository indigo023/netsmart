package hdgjj.action;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import hdgjj.hebca.hebcaDocLoanSignAction;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;
import util.CATools;
import util.linkHelpUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class CheckGrrzkcnsAction implements AjaxJsonInterface {

    private final Logger logger = Logger.getLogger(CheckGrrzkcnsAction.class.getName());
    private Map result = new HashMap();
    String jnxxNo = "10000";

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {

        //处理跨域请求
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        //获取请求连接
        String queryString = request.getQueryString();
        //通过&分割链接，获取连接中的参数放入Map中
        Map paramMap = BasicStringUtil.getParseMapString(queryString, "&");
        //获取业务代码
        String businessCode = linkHelpUtil.getValueByUpperKey(paramMap, "business_code");
        //获取流水号
        String field01 = linkHelpUtil.getValueByUpperKey(paramMap, "field01");
        //获取身份证号
        String field02 = linkHelpUtil.getValueByUpperKey(paramMap, "field02");
        //查询信息是否完整
        Map resultMap = queryGrrzkcnsInfo(field02, businessCode);
        actionItem.setAjaxContentType("text/html;charset=utf-8");
        actionItem.setAjaxReturnMap(resultMap);
        return false;
    }

    private Map queryGrrzkcnsInfo(String field02, String businessCode) {

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(hebcaDocLoanSignAction.class.getName());
        String ajcodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD02='" + field02 + "' " +
                "AND AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE " +
                "ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "'))";
        String ajCode = dbTran.getFirstSQLFieldValue(ajcodeSql);
        logger.info("ajcodeSql:" + "-------------" + ajcodeSql);
        logger.info("aj_code:" + "-------------" + ajCode);

        if (BasicStringUtil.isNotNullString(ajCode)) {

            String nullInfoSql = "SELECT * FROM  WHERE AJ_CODE='" + ajCode + "'AND FILE_NUM>0 AND JNXX_NO=" + jnxxNo + "";
            logger.info("nullInfosql:" + nullInfoSql);
            Map nullInfoMap = DBExecuteMgr.ExecuteSelectAllSQL(nullInfoSql);
            logger.info(nullInfoMap.size() + "k");
            if (nullInfoMap.size() > 1) {
                if (checkIsSign(dbTran,ajCode)){
                    logger.info("信息完整");
                    result.put("code", "1");
                    result.put("message", "信息完整");
                }else {
                    logger.info("承诺书未签字");
                    result.put("code", "0");
                    result.put("message", "承诺书未签字");
                }
            } else {
                result.put("code", "0");
                result.put("message", "承诺书未办理，请办理承诺书签字");
            }
        } else {
            logger.info("案卷数据不存在!");
            result.put("code", "0");
            result.put("message", "当前用户没有办理案卷");
        }

        return result;
    }
    //判断承诺书签字
    private boolean checkIsSign(DBExecuteTranMgr dbTran, String ajcode) {
        boolean flag=false;

        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        String port = systemConfigMgr.getConfigString("docsvrconfig.docsvrport");
        String configString = systemConfigMgr.getConfigString("ca.checkSealNum");
        //获取根路径  /temp地址
        String classPath = CheckGrrzkcnsAction.class.getClassLoader().getResource("/").getPath();
        String filePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath)), "temp");

        docClient client = new docClient();
        if (client.connectServer(ip, Integer.valueOf(port).intValue(), "libo", "888888")) {
            if (client.openDocument(ajcode, jnxxNo, 1)) {
                client.setLocalDirectory(filePath);   //设置下载地址
                String fileName = dbTran.getFirstSQLFieldValue("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajcode + "' AND JNXX_NO=" + jnxxNo);
                if (client.loadFile(1, fileName)) {//加载文件
                    logger.info("文件下载成功");
                }else {
                    logger.info("文件下载失败");
                }
            }
            client.closeDocument();
        }
        client.disConnectServer();

        if ("true".equals(configString)) {
            if (CATools.getPdfSealNum(filePath)>0){
                flag=true;
            }else {
                flag=false;
            }
        }else {
            flag=true;
        }

        return flag;
    }

    private String getValueByUpperKey(Map paramMap, String paramString) {

        String str=null;

        if (paramMap!=null&&BasicStringUtil.isNotNullString(paramString)){

            if (BasicStringUtil.isNullString(str= (String) paramMap.get(paramString))){
                str= (String) paramMap.get(paramString.toUpperCase());
            }
        }
        return str;
    }
}
