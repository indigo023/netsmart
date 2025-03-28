package ajax;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import storeMgr.doccreate.AppendTransFileOther;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class GetShareDataAction implements AjaxJsonInterface {
    static final Logger logger = Logger.getLogger("ajax.GetShareDataAction");

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr("ajax.GetShareDataAction");
        String ajSFZ = arg1.getParameter("ajSFZ");
        String ajDate = arg1.getParameter("ajDate");
        String ajCode = arg1.getParameter("ajCode");
        String transCode = arg1.getParameter("transCode");
        System.out.println("待处理身份证信息：" + ajSFZ);
        System.out.println("待处理日期信息：" + ajDate);
        System.out.println("待处理案卷信息：" + ajCode);
        System.out.println("待处理大数据文件类型：" + transCode);
        if (BasicStringUtil.isNullString(transCode))
            transCode = "ALL";
        Map<Object, Object> resultMap = new HashMap<Object, Object>();
        if (dbTran.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "' AND FIELD04 = '" + ajSFZ + "'")) {
            System.out.println("处理本人信息");
            AppendTransFileOther transFileUtil = new AppendTransFileOther();
            if (transFileUtil.appendFileOper(ajCode, "", ajSFZ, ajDate, transCode)) {
                resultMap.put("code", "1");
                resultMap.put("message", "处理本人共享数据成功");
            } else {
                resultMap.put("code", "0");
                resultMap.put("message", "处理本人共享数据失败");
            }
        } else {
            System.out.println("添加他人信息");
            if (dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_DATE = '" + ajDate + "' AND FIELD04 = '" + ajSFZ + "' AND FIELD03 = 'TRANS_BUS'")) {
                String shareAjCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_DATE = '" + ajDate + "' AND FIELD04 = '" + ajSFZ + "' AND FIELD03 = 'TRANS_BUS'");
                AppendTransFileOther transFileUtil = new AppendTransFileOther();
                if (transFileUtil.appendFileOper(ajCode, shareAjCode, ajSFZ, ajDate, transCode)) {
                    resultMap.put("code", "1");
                    resultMap.put("message", "处理他人共享数据成功");
                } else {
                    resultMap.put("code", "0");
                    resultMap.put("message", "处理他人共享数据失败");
                }
            } else {
                resultMap.put("code", "0");
                resultMap.put("message", "该身份证号" + ajSFZ + "在日期为" + ajDate + "没有共享数据存在，请检查！");
            }
        }
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }
}
