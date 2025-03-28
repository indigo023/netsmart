//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package wt.dzgjj.spmq;

import basic.BasicFileUtil;
import basic.BasicSplitStringUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import util.CommonUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class AppendFaceFileAction implements AjaxJsonInterface {
    private final Logger logger = Logger.getLogger(AppendFaceFileAction.class.getName());
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
    private String rootPath = "";
    private String tempPath = "";
    private String code = "0";
    private String message = "操作失败";

    public static void main(String[] args) {
        BasicSplitStringUtil splitUtil = new BasicSplitStringUtil();
        String str = "123123";
        System.out.println(splitUtil.splitString(str, ","));
    }

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        this.rootPath = this.getClass().getResource("").getPath();
        this.rootPath = this.rootPath.substring(0, this.rootPath.indexOf("WEB-INF"));
        this.tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        JSONObject reqJson = null;

        try {
            reqJson = CommonUtil.getParameters(arg1);
        } catch (UnsupportedEncodingException var16) {
            var16.printStackTrace();
        } catch (IOException var17) {
            var17.printStackTrace();
        }

        Map reqMap = JSONObject.fromObject(reqJson);
        String field01 = (String) reqMap.get("FIELD01");
        String businessCode = (String) reqMap.get("BUSINESS_CODE");
        String fileBase = (String) reqMap.get("FILE_BASE");
        String dirName = (String) reqMap.get("DIR_NAME");
        Map resultMap = new HashMap();

        if (BasicStringUtil.isNullString(dirName)) {
            dirName = "刷脸图片";
        }
        if (BasicStringUtil.isNotNullString(field01, businessCode, fileBase)) {
            String selSql = "SELECT AJ_CODE FROM  LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + businessCode + "'))  ";
            if (this.dbTran.isExistsData(selSql)) {
                String ajCode = this.dbTran.getFirstSQLFieldValue(selSql);
                String jnxxNo = "200012";
                String type = this.getAjTypeByBusiness(this.dbTran, businessCode);
                boolean existsData = this.dbTran.isExistsData("select * from LOAN_MAIN_AJXXNAME where aj_type = '" + type + "' and name = '" + dirName + "'");
                if (existsData) {
                    jnxxNo = this.dbTran.getFirstSQLFieldValue("select id from LOAN_MAIN_AJXXNAME where aj_type = '" + type + "' and name = '" + dirName + "'");
                }

                if (this.base64ToFile(fileBase, reqMap)) {
                    if (CommonUtil.appendFile(ajCode, jnxxNo, dirName, (String) reqMap.get("FILE_NAME"), this.tempPath)) {
                        this.code = "1";
                        this.message = "文件添加成功";
                    } else {
                        this.message = "1002-文件添加失败";
                    }
                } else {
                    this.message = "1001-创建目录失败";
                }
            } else {
                this.message = "1001-该档案不存在";
            }
        } else {
            this.message = "1003-部分参数为空";
        }

        resultMap.put("code", this.code);
        resultMap.put("message", this.message);
        System.out.println(resultMap);
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }

    private String getAjTypeByBusiness(DBExecuteTranMgr dbTran, String business_code) {
        String ajtypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + business_code + "')";
        return dbTran.getFirstSQLFieldValue(ajtypeSql);
    }

    private boolean base64ToFile(String fileBase, Map reqMap) {
        String fileName = "";
        String outFilePath = "";
        BasicSplitStringUtil splitUtil = new BasicSplitStringUtil();
        if (splitUtil.splitString(fileBase, ",") && fileBase.contains(",")) {
            String dataSplitStr = splitUtil.getSplit2();
            String fileType = fileBase.split(";")[0].split("/")[1];
            fileName = BasicFileUtil.getSingleFileName("." + fileType);
            outFilePath = BasicFileUtil.getMakeFilePath(this.tempPath, fileName);
            reqMap.put("FILE_NAME", fileName);
            return CommonUtil.base64ToFile(dataSplitStr, outFilePath);
        } else {
            fileName = BasicFileUtil.getSingleFileName(".jpg");
            outFilePath = BasicFileUtil.getMakeFilePath(this.tempPath, fileName);
            reqMap.put("FILE_NAME", fileName);
            return CommonUtil.base64ToFile(fileBase, outFilePath);
        }
    }
}
