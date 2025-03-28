package storeMgr.doccreate;

import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import org.apache.log4j.Logger;
import storeMgr.util.GetValueFromMap;

import java.util.Map;

public class docAjxxJudgeUrlPara
        implements docAjxxCreateInterface
{
    static final Logger logger = Logger.getLogger("storeMgr.doccreate.docAjxxJudgeUrlPara");

    public Map paramExecute(docAjxxJnxxCreateField field)
    {
        boolean bRet = false;

        long sTime = System.currentTimeMillis();

        String actionMessage = "";
        System.out.println("示例:USER={:USER};AJ_BRANCH={:AJ_BRANCH}");
        Map paramMap = field.reqMap;

        String userCode = GetValueFromMap.getValueByUpperKey(paramMap, "user");
        String mode = GetValueFromMap.getValueByUpperKey(paramMap, "mode");
        String businessCode = GetValueFromMap.getValueByUpperKey(paramMap, "business_code");
        String flowCode = GetValueFromMap.getValueByUpperKey(paramMap, "flow_code");
        String ajDate = GetValueFromMap.getValueByUpperKey(paramMap, "aj_date");
        String ajName = GetValueFromMap.getValueByUpperKey(paramMap, "aj_name");
        String ajBranch = GetValueFromMap.getValueByUpperKey(paramMap, "aj_branch");
        String ajScanBranch = GetValueFromMap.getValueByUpperKey(paramMap, "aj_scanbranch");
        String field01 = GetValueFromMap.getValueByUpperKey(paramMap, "field01");

        if (BasicStringUtil.isNullString(userCode))
            actionMessage = actionMessage + "user为空;";
        if (BasicStringUtil.isNullString(mode))
            actionMessage = actionMessage + "mode为空;";
        if (BasicStringUtil.isNullString(businessCode))
            actionMessage = actionMessage + "BUSINESS_CODE为空;";
        if (BasicStringUtil.isNullString(flowCode))
            actionMessage = actionMessage + "FLOW_CODE为空;";
        if (BasicStringUtil.isNullString(ajDate))
            actionMessage = actionMessage + "AJ_DATE为空;";
        if (BasicStringUtil.isNullString(ajName))
            actionMessage = actionMessage + "AJ_NAME为空;";
        if (BasicStringUtil.isNullString(ajBranch))
        {
            actionMessage = actionMessage + "AJ_BRANCH为空;";
        }
        if ("scan".equals(mode))
        {
            if (BasicStringUtil.isNullString(ajScanBranch))
            {
                actionMessage = actionMessage + "AJ_SCANBRANCH为空;";
            }
        }
        if (BasicStringUtil.isNullString(field01))
        {
            actionMessage = actionMessage + "FIELD01为空;";
        }

        if (BasicStringUtil.isNotNullString(ajDate))
        {
            if (ajDate.length() == 10)
            {
                ajDate = ajDate.replaceAll("-", "");
            }

        }

        if ((BasicStringUtil.isNotNullString(ajDate)) && (!BasicNumberUtil.isNumberString(ajDate)))
        {
            actionMessage = actionMessage + "AJ_DATE不是数字;";
        }

        if ((BasicStringUtil.isNotNullString(ajDate)) && (ajDate.length() != 8))
        {
            actionMessage = actionMessage + "AJ_DATE不是YYYYMMDD的8位数字";
        }
        logger.info(actionMessage);

        if (BasicStringUtil.isNotNullString(actionMessage))
        {
            field.actionMessage("URL链接中参数有误:" + actionMessage + "!");
            field.setExecuteFlag(false);
        }


        field.reqMap.put("AJ_DATE", ajDate);
        field.ajxxMap.put("AJ_DATE", ajDate);
        field.ajxxMap.put("AJ_SCANMAN", userCode);

        long eTime = System.currentTimeMillis();
        long costTime = eTime - sTime;
        logger.info("docAjxxJudgeUrlPara cost Time:" + costTime);

        return field.reqMap;
    }
}