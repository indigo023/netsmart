package Trigger;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docTrigger.CustomFileTriggerInterface;
import docftp.docTrigger.FileTriggerField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

public class DeleteGrrzkTrigger implements CustomFileTriggerInterface {

    Logger logger = Logger.getLogger(DeleteGrrzkTrigger.class.getName());

    /**
     * @param fileTrriger
     * @return true 放行   false 触发
     */
    @Override

    public boolean fileTriggerExecute(FileTriggerField fileTrriger) {

        boolean bRet = true;

        logger.info("ShareFileTriggerOperator fileOperType:" + fileTrriger.fileOperType);
        logger.info("ShareFileTriggerOperator cmdString:" + fileTrriger.env.cmdString);
        logger.info("ShareFileTriggerOperator fileoperTime:" + fileTrriger.fileoperTime);
        logger.info("ShareFileTriggerOperator pageNo:" + fileTrriger.env.pageNo);
        logger.info("ShareFileTriggerOperator docId:" + fileTrriger.env.docId);
        logger.info("ShareFileTriggerOperator flowId:" + fileTrriger.env.flowId);

        String ajCode = fileTrriger.env.docId;

        if (BasicStringUtil.isNotNullString(ajCode)){

            String selSql = "SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
            String ajType = fileTrriger.dbExecTran.getFirstSQLFieldValue(selSql);
            logger.info("ajCode:" + ajCode + "--ajType:" + ajType);

            if (BasicStringUtil.isNotNullString(ajType)){

                if (getBusinessCode(ajType, fileTrriger.dbExecTran)) {
                    logger.info("触发");
                    bRet=false;
                } else {
                    logger.info("该业务代码不是个人认证库!");
                    System.out.println("该业务代码不是个人认证库!");
                }

            }else{
                logger.info("未找到该案卷类型!");
                System.out.println("未获取到案卷类型!");
            }
        }else {
            logger.info("未找到该案卷!");
            System.out.println("未获取到案卷编号!");
        }
        System.out.println("flag = " + bRet);
        fileTrriger.actionMessage("该案卷类型的扫描文件不能删除，无法提交");
        return bRet;
    }
     //获取业务代码并判断业务是否是个人认证库
    private boolean getBusinessCode(String ajType, DBExecuteTranMgr dbExecTran) {
        boolean rebet=false;

        String selectSql="SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID= " +
                "(SELECT ID FROM BASIC_DOC_INFO WHERE CODE ='"+ajType+"')";
        String BusinessCode = dbExecTran.getFirstSQLFieldValue(selectSql);
        logger.info("业务代码为"+BusinessCode);

        System.out.println("业务代码为"+BusinessCode);

        String bussCode = systemConfigMgr.getConfigString("businessCode");
        System.out.println("businessCode为"+bussCode);

        if (BusinessCode.equals(bussCode)){
            rebet=true;
        }

        return rebet;
    }
}
