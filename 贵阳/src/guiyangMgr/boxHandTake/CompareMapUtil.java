package guiyangMgr.boxHandTake;

import basic.BasicStringUtil;

import java.util.Map;
import java.util.Vector;

public class CompareMapUtil {
    public static boolean compareMapValue(Map map1, Map map2, String key) {
        boolean bRet = false;
        try {
            Vector<String> vcKey = BasicStringUtil.getSplitStringVector(key, ",");
            for (int i = 0; i < vcKey.size(); i++) {
                String tmpKey = vcKey.get(i);
                if (map1 != null && map2 != null && BasicStringUtil.isNotNullString(tmpKey)) {
                    String val1 = (String)map1.get(tmpKey);
                    String val2 = (String)map2.get(tmpKey);
                    if (BasicStringUtil.isNotNullString(val1, val2) && val1.equals(val2)) {
                        bRet = true;
                    } else {
                        bRet = false;
                        break;
                    }
                } else {
                    bRet = false;
                    break;
                }
            }
        } catch (Exception e) {
            bRet = false;
        }
        return bRet;
    }
}
