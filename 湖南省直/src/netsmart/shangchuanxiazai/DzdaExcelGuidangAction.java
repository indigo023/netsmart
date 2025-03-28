package netsmart.shangchuanxiazai;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import httpvardefine.UploadFileField;
import netsmart.shangchuanxiazai.util.ExcelDataGuidangUtil;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class DzdaExcelGuidangAction
        implements AjaxJsonInterface
{
    private static Logger logger = Logger.getLogger(DzdaExcelGuidangAction.class.getName());

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr)
    {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");

        boolean flag = false;
        Map resultMap = new HashMap();
        System.out.println("欢迎进入网智接口---影像文件上传服务");
        try
        {
            logger.info("001-进入文件接收程序------");
            String excelFilePath = getFilePath(request);
            String userCode = request.getParameter("USER_CODE");
            String ajType = request.getParameter("AJ_TYPE");
            System.out.println("--------------------------ajType:" + ajType);

            String excelCode = request.getParameter("EXCEL_CODE");
            if (BasicStringUtil.isNullString(excelCode))
            {
                excelCode = "dzda";
            }

            logger.info("002-文件接收完成--------获取文件的路径为：" + excelFilePath);
            if (BasicStringUtil.isNotNullString(excelFilePath))
            {
                DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

                String branchCode = dbTran.getFirstSQLFieldValue("select branch_code from users where name = '" + userCode + "'");
                String userName = dbTran.getFirstSQLFieldValue("select USERNAME from users where name = '" + userCode + "'");
                Map dzdaDataMap = new HashMap();
                dzdaDataMap.put("AJ_BRANCH", branchCode);
                dzdaDataMap.put("AJ_SCANBRANCH", branchCode);
                dzdaDataMap.put("AJ_TYPE", ajType);
                dzdaDataMap.put("AJ_SCANMAN", userCode);
                dzdaDataMap.put("USERNAME", userName);

                ExcelDataGuidangUtil edgu = new ExcelDataGuidangUtil();
                if (edgu.guidangExcel(excelFilePath, excelCode, dbTran, dzdaDataMap, resultMap))
                {
                    logger.info("excel数据归档导入成功！");
                    flag = true;
                }
                else
                {
                    logger.error("excel数据导入失败，原因：" + resultMap.get("message"));
                }
            }
            else
            {
                logger.error("文件接收失败了！");
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            logger.error("系统特殊异常！", e);
            resultMap.put("message", "归档处理异常！");
        }

        if (flag)
        {
            resultMap.put("code", "1");
            resultMap.put("message", "归档上传成功！");
        }
        else
        {
            resultMap.put("code", "0");
            if (BasicStringUtil.isNullString((String)resultMap.get("message")))
            {
                resultMap.put("message", "归档上传操作失败！");
            }
        }

        actionItem.setAjaxReturnMap(resultMap);
        return true;
    }

    public String getFilePath(HttpServletRequest request)
    {
        Vector vcFile = RequestDefine.getUploadFile(request);
        if (vcFile.size() > 0)
        {
            UploadFileField field = (UploadFileField)vcFile.get(0);
            return field.getUploadFilePath();
        }
        return null;
    }
}