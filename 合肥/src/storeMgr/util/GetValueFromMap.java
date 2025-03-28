package storeMgr.util;

import basic.BasicStringUtil;

import java.util.Map;

public class GetValueFromMap
{
    public static String getValueByUpperKey(Map paramMap, String paramString)
    {
        String str = null;

        if ((paramMap != null) && (BasicStringUtil.isNotNullString(paramString)))
        {
            if (BasicStringUtil.isNullString(str = (String)paramMap.get(paramString)))
            {
                str = (String)paramMap.get(paramString.toUpperCase());
            }
        }

        return str;
    }
}