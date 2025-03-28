package hdwt;

import UserMgr.LoginUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import util.DocumentUtil;
import util.FileToBase64;
import util.HttpRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class GetJczmPdfFileAction implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(GetJczmPdfFileAction.class.getName());

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        boolean flag = false;
        logger.info("进入GetJczmPdfFileAction接口成功!");
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String FIELD03 = request.getParameter("FIELD03");
        String FIELD01 = request.getParameter("FIELD01");
        String VNAME = request.getParameter("VNAME");
        String pdfFilenName = "";
        Map<String, Object> data = new HashMap<>();
        LoginUtil util = new LoginUtil();
        util.AutoLogin(request, "libo", true);
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(GetJczmPdfFileAction.class.getName());
        logger.info("----------");
        logger.info("请求参数中BUSINESS_CODE:" + FIELD03 + "--FIELD01:" + FIELD01 + "VNAME--:" + VNAME);
        logger.info("----------");
        if (BasicStringUtil.isNotNullString(FIELD03) && BasicStringUtil.isNotNullString(FIELD01) && BasicStringUtil.isNotNullString(VNAME)) {
            String ajtype = getAjTypeByBusiness(dbTranMgr, FIELD03);
            if (BasicStringUtil.isNotNullString(ajtype)) {
                String ajcode = getAjcode(dbTranMgr, FIELD01, ajtype);
                if (BasicStringUtil.isNotNullString(ajcode)) {
                    String jnxxno = getJnxxNo(dbTranMgr, ajtype, VNAME);
                    if (BasicStringUtil.isNotNullString(jnxxno)) {
                        String url = "http://192.168.10.22:8080/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=DownloadPdfFielAction&vailduserlogin=false&ajcode=" + ajcode + "&jnxxno=" + jnxxno;
                        logger.info("----url------");
                        logger.info("----------" + url);
                        String result = HttpRequest.sendPost(url, JSONObject.fromObject(data).toString());
                        logger.info("----------");
                        JSONObject jSONObject = JSONObject.fromObject(result);
                        String code = (String)jSONObject.get("code");
                        String file = (String)jSONObject.get("data");
                        logger.info("----------");
                        if (result != null) {
                            logger.info("--code---code----code-----" + code);
                            pdfFilenName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
                            String filePath = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", pdfFilenName);
                            logger.info("--filePath---filePath----filePath-----" + filePath);
                            try {
                                FileToBase64.decoderBase64File(file, filePath);
                                logger.info("base64转文件成功！");
                                logger.info("内网文件获取成功！");
                                flag = true;
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            flag = false;
                            logger.info("result为空！执行失败！");
                        }
                    } else {
                        flag = false;
                        logger.info("jnxxno为空！执行失败！");
                    }
                } else {
                    flag = false;
                    logger.info("ajcode为空！执行失败！");
                }
            } else {
                flag = false;
                logger.info("ajtype为空！执行失败！");
            }
        } else {
            flag = false;
            logger.info("参数为空！执行失败！");
        }
        return actionItem.setAjaxReturnUrl("http://116.132.30.30:3366/temp/" + pdfFilenName);
    }

    private String getJnxxNo(DBExecuteTranMgr dbTranMgr, String ajtype, String vname) {
        String getJnxxSql = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE= '" + ajtype + "' AND VNAME = '" + vname + "'";
        return dbTranMgr.getFirstSQLFieldValue(getJnxxSql);
    }

    private String getAjcode(DBExecuteTranMgr dbTranMgr, String field01, String ajtype) {
        String ajcodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajtype + "' AND FIELD01='" + field01 + "'";
        return dbTranMgr.getFirstSQLFieldValue(ajcodesql);
    }

    private String getAjTypeByBusiness(DBExecuteTranMgr dbTranMgr, String FIELD03) {
        String ajtypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + FIELD03 + "')";
        return dbTranMgr.getFirstSQLFieldValue(ajtypeSql);
    }
}
