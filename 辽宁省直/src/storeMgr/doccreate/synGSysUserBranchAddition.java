package storeMgr.doccreate;

import org.apache.log4j.Logger;

import java.util.Map;

public class synGSysUserBranchAddition implements docAjxxAdditionInterface {
    static final Logger logger = Logger.getLogger("storeMgr.doccreate.synGSysUserBranchAddition");

    public boolean docCreateAddition(Map paramMap) {
        boolean bool = false;
        synGsysUserBranchUtil localsynUserBranchUtil = new synGsysUserBranchUtil();
        long l = System.currentTimeMillis();
        if (paramMap != null) {
            String str = (String)paramMap.get("user");
            logger.info("paramMap3:" + paramMap);
            logger.info("synGSysUserBranchAddition---(String)paramMap.get(\"user\"):" + str);
            bool = localsynUserBranchUtil.insertUser(str, String.valueOf(paramMap.get("AJ_SCANBRANCH")));
        }
        return bool;
    }
}
