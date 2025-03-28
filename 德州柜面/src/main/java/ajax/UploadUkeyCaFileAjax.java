package ajax;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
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

public class UploadUkeyCaFileAjax implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(UploadUkeyCaFileAjax.class.getName());

    private String code = "";

    private String message = "";

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        arg0.response.setHeader("Content-type", "text/html;charset=UTF-8");
        logger.info("---ACCESS UploadUkeyCaFileAjax---");
        String ywlsh = arg1.getParameter("ywlsh");
        String ywlxdm = arg1.getParameter("ywlxdm");
        String pdfType = arg1.getParameter("pdfType");
        String baseStr = arg1.getParameter("baseStr");
        String opxh = arg1.getParameter("opxh");
        logger.info("ywlsh:" + ywlsh + "-ywlxdm:" + ywlxdm + "-pdfType:" + pdfType + "-opxh:" + opxh);
        if (BasicStringUtil.isNotNullString(baseStr, ywlsh, ywlxdm, pdfType)) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(UploadUkeyCaFileAjax.class.getName());
            cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr(UploadUkeyCaFileAjax.class.getName(), "dzgjj");
            String filePath = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(arg1, "temp"), ywlsh + BasicStringUtil.getRandomTimeString(4));
            if (!BasicFileUtil.isExistFolder(filePath))
                BasicFileUtil.makeDirectory(filePath);
            String targetPath = BasicFileUtil.getMakeFilePath(filePath, ywlsh + BasicStringUtil.getRandomTimeString(5) + ".pdf");
            ImageUtil.base64ToFile(baseStr, targetPath);
            if (BasicFileUtil.isExistFile(targetPath)) {
                String ajType = GetBusiUtil.getAjType(dbTran, ywlxdm);
                if (BasicStringUtil.isNotNullString(ajType)) {
                    String ajCode = GetBusiUtil.getAjCode(dbTran, ywlsh, ajType);
                    if (BasicStringUtil.isNotNullString(ajCode)) {
                        String jnxxNo = GetBusiUtil.getAjJnxxNo(dbTran, ajCode, ajType, pdfType);
                        logger.info("ajCode:" + ajCode + "--jnxxNo:" + jnxxNo);
                        String ajScanman = GetBusiUtil.getAjscanman(dbTran, ajCode);
                        String ajBranch = GetBusiUtil.getAjbranch(dbTran, ajCode);
                        String ajScanBranch = GetBusiUtil.getAjScanBranch(dbTran, ajCode);
                        if (BasicStringUtil.isNullString(jnxxNo)) {
                            jnxxNo = "22121401";
                            logger.info("进入网厅银行签批");
                        } else {
                            logger.info("进入柜台银行签批");
                            jnxxNo = GetBusiUtil.getJnxxNo(dbTran, ajType, pdfType);
                        }
                        if (appendFile(dbTran, ajCode, jnxxNo, targetPath)) {
                            this.code = "1";
                            this.message = "上传签批文件成功！";
                            if (cnfTran.isExistsData("SELECT ID FROM GJJ_DANGAN_QZBS WHERE ID='" + ywlsh + "'")) {
                                logger.info("1111:" + opxh);
                                if ("1".equals(opxh)) {
                                    logger.info("222:" + opxh);
                                    cnfTran.ExecuteUpdateOnlyoneSQL("UPDATE GJJ_DANGAN_QZBS SET SFQZ=1 WHERE ID='" + ywlsh + "'");
                                }
                                if ("2".equals(opxh)) {
                                    logger.info("3333:" + opxh);
                                    cnfTran.ExecuteUpdateOnlyoneSQL("UPDATE GJJ_DANGAN_QZBS SET SFGZ=1 WHERE ID='" + ywlsh + "'");
                                }
                                logger.info("444:" + opxh);
                            } else {
                                cnfTran.ExecuteUpdateOnlyoneSQL("INSERT  INTO GJJ_DANGAN_QZBS (ID,SFQZ,SFGZ) VALUES ('" + ywlsh + "',1,0)");
                                System.out.println("插入GJJ_DANGAN_QZBS表成功！");
                            }
                            BasicFileUtil.deleteFolder(filePath);
                        } else {
                            logger.info("1005-签批页面调用上传接口-上传文件失败:" + ajCode);
                            this.message = "1005-签批页面调用上传接口-上传文件失败:" + ajCode;
                        }
                    } else {
                        logger.info("1003-签批页面调用上传接口-档案系统中没有找到这笔档案:" + ywlsh);
                        this.message = "1003-签批页面调用上传接口-档案系统中没有找到这笔档案:" + ywlsh;
                    }
                } else {
                    logger.info("1002-签批页面调用上传接口-档案系统中该业务类型未进行定义!:" + ywlxdm);
                    this.message = "1002-签批页面调用上传接口-档案系统中该业务类型未进行定义!:" + ywlxdm;
                }
            } else {
                logger.info("1001-签批页面调用上传接口时base转换文件失败！" + ywlsh);
                this.message = "1001-签批页面调用上传接口时base转换文件失败！";
            }
        } else {
            logger.info("1000-签批页面调用上传接口时传参中存在空值！" + ywlsh);
            this.message = "1000-签批页面调用上传接口时传参中存在空值！";
        }
        Map<Object, Object> returnMap = new HashMap<>();
        returnMap.put("code", this.code);
        returnMap.put("message", this.message);
        arg0.response.setCharacterEncoding("UTF-8");
        arg0.setAjaxReturnMap(returnMap);
        return false;
    }

    private boolean appendFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String targetPath) {
        boolean bRet = false;
        docClient client = StrCutUtil.getDocClient();
        if (client != null) {
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                client.setFileDesc("Ukey");
                if (client.replaceFile(1, targetPath)) {
                    logger.info("上传文件成功！");
                    bRet = true;
                } else {
                    logger.info("1007-签批页面调用上传接口-上传文件失败" + client.getMessage());
                    this.message = "1007-签批页面调用上传接口-上传文件失败";
                }
                client.closeDocument();
            } else {
                logger.info("1006-签批页面调用上传接口-打开案卷目录失败" + client.getMessage());
                this.message = "1006-签批页面调用上传接口-打开案卷目录失败";
            }
            client.disConnectServer();
        } else {
            logger.info("1005-签批页面调用上传接口-链接文档服务器失败" + client.getMessage());
            this.message = "1005-签批页面调用上传接口-链接文档服务器失败";
        }
        return bRet;
    }
}
