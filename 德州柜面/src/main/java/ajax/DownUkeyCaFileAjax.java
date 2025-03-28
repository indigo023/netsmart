package ajax;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import httpvardefine.ApplicationDefine;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import util.GetBusiUtil;
import util.ImageUtil;
import util.StrCutUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class DownUkeyCaFileAjax implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(DownUkeyCaFileAjax.class.getName());

    private String code = "1";

    private String message = "";

    private String baseStr = "";

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        arg0.response.setHeader("Content-type", "text/html;charset=UTF-8");
        logger.info("---ACCESS DownUkeyCaFileAjax---");
        String ywlsh = arg1.getParameter("ywlsh");
        String ywlxdm = arg1.getParameter("ywlxdm");
        String pdfType = arg1.getParameter("pdfType");
        String yhdm = arg1.getParameter("yhdm");
        String opxh = arg1.getParameter("opxh");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DownUkeyCaFileAjax.class.getName());
        logger.info("ywlsh:" + ywlsh + "-ywlxdm:" + ywlxdm + "-pdfType:" + pdfType + "-yhdm:" + yhdm + "-opxh:" + opxh);
        if (BasicStringUtil.isNotNullString(opxh, ywlsh, ywlxdm, pdfType, yhdm)) {
            String ajType = GetBusiUtil.getAjType(dbTran, ywlxdm);
            if (BasicStringUtil.isNotNullString(ajType)) {
                String ajCode = GetBusiUtil.getAjCode(dbTran, ywlsh, ajType);
                if (BasicStringUtil.isNotNullString(ajCode)) {
                    String jnxxNo = GetBusiUtil.getAjJnxxNo(dbTran, ajCode, ajType, pdfType);
                    String ajScanman = GetBusiUtil.getAjscanman(dbTran, ajCode);
                    if (BasicStringUtil.isNullString(jnxxNo)) {
                        jnxxNo = "22121401";
                        logger.info("进入网厅银行签批");
                    } else {
                        logger.info("进入柜台银行签批");
                        jnxxNo = GetBusiUtil.getJnxxNo(dbTran, ajType, pdfType);
                    }
                    logger.info("ajCode==>" + ajCode + "----ajScan==>" + ajScanman + "----jnxxNo" + jnxxNo);
                    if (BasicStringUtil.isNotNullString(jnxxNo)) {
                        logger.info("ajCode:" + ajCode + "--jnxxNo:" + jnxxNo);
                        String filePath = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(arg1, "temp"), ywlsh + BasicStringUtil.getRandomTimeString(4));
                        logger.info("filePath:" + filePath);
                        String baseString = getBase(dbTran, ajCode, jnxxNo, filePath);
                        if (BasicStringUtil.isNotNullString(baseString)) {
                            this.code = "1";
                            this.message = "操作成功！";
                            this.baseStr = baseString;
                            logger.info("操作成功！");
                        }
                    } else {
                        logger.info("1003-该笔档案未配置签字目录:" + ajCode);
                        this.message = "1003-该笔档案未配置签字目录:" + ajCode;
                    }
                } else {
                    logger.info("1002-档案系统中没有找到这笔档案:" + ywlsh);
                    this.message = "1002-档案系统中没有找到这笔档案:" + ywlsh;
                }
            } else {
                logger.info("1001-档案系统中该业务类型未进行定义!:" + ywlxdm);
                this.message = "1001-档案系统中该业务类型未进行定义!:" + ywlxdm;
            }
        } else {
            logger.info("1000-签批页面发的请求中参数存在空值!");
            this.message = "1000-签批页面发的请求中参数存在空值!";
        }
        Map<Object, Object> returnMap = new HashMap<>();
        returnMap.put("code", this.code);
        returnMap.put("message", this.message);
        returnMap.put("baseStr", this.baseStr);
        arg0.response.setCharacterEncoding("UTF-8");
        arg0.setAjaxReturnMap(returnMap);
        return true;
    }

    private String getBase(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String filePath) {
        StrCutUtil cutUtil = new StrCutUtil();
        docClient client = StrCutUtil.getDocClient();
        if (client != null) {
            String selFileSql = "SELECT FILE_NAME,PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo;
            Map fileMap = dbTran.getSelectSQLFieldMap(selFileSql);
            String fileName = (String)fileMap.get("FILE_NAME");
            String pageNo = (String)fileMap.get("PAGE_NO");
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                if (!BasicFileUtil.isExistFolder(filePath))
                    BasicFileUtil.makeDirectory(filePath);
                client.setLocalDirectory(filePath);
                if (client.loadFile(Integer.parseInt(pageNo), fileName)) {
                    logger.info("下载成功！");
                    return ImageUtil.getFileStr(BasicFileUtil.getMakeFilePath(filePath, fileName));
                }
                logger.info("1006-下载文件失败" + ajCode + "--" + jnxxNo);
                client.closeDocument();
            } else {
                logger.info("1005-打开案卷目录失败" + ajCode + "--" + jnxxNo);
            }
            client.disConnectServer();
        } else {
            logger.info("1004-链接文档服务器失败");
        }
        return null;
    }
}
