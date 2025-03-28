package sync;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class clearFileEtl implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(getClass());


    @Override
    public int etlRun(EtlField etlField) {
        long count = 0;
        int notExistNum = 0;

        logger.info("开始清理file表废数据");
        String desc = etlField.etlRunDesc;
        logger.info("备注信息为:'all'时,清理全部数据，备注信息为档案编号时，指定清理一笔。");
        logger.info("当前备注信息为：" + desc);

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(clearFileEtl.class.getName());

        Map<String, String> ajxxTepMap = new HashMap();
        BasicLoadDbDynamicFileUtil fileutil = new BasicLoadDbDynamicFileUtil(dbTran, clearFileEtl.class.getName());
        String AJ_CODE = "";
        String JNXX_NO = "";
        String selectAjxxSQL;
        String filePath;

        if ("all".equals(desc)) {
            selectAjxxSQL = "select * from loan_main_file order by AJ_CODE,JNXX_NO,PAGE_NO";
        } else {
            selectAjxxSQL = "select * from loan_main_file where aj_code='" + desc + "' order by AJ_CODE,JNXX_NO,PAGE_NO";
        }


        logger.info("--------selectAjxxSQL-----------:" + selectAjxxSQL);
        if (fileutil.loadDbData(selectAjxxSQL, 1000)) {
            while (fileutil.hasNext()) {
                ajxxTepMap = fileutil.next();
                AJ_CODE = ajxxTepMap.get("AJ_CODE");
                JNXX_NO = ajxxTepMap.get("JNXX_NO");

                filePath = getAjxxJnxxPath(dbTran, AJ_CODE, JNXX_NO, ajxxTepMap.get("FILE_NAME"));

                if (BasicStringUtil.isNullString(filePath) || !BasicFileUtil.isExistFile(filePath)) {
                    String delSql = "delete from loan_main_file where aj_code='" + AJ_CODE + "' and jnxx_no ='" + JNXX_NO + "' and FILE_NAME='" + ajxxTepMap.get("FILE_NAME") + "'";
                    if (dbTran.ExecuteUpdateOnlyoneSQL(delSql)) {
                        logger.info("清理文件表废数据成功。");
                        notExistNum += 1;

                    } else {
                        logger.error("清理文件表数据失败：sql" + delSql);
                    }
                } else {
                    System.out.println("文件正常");
                }


            }
        }

        logger.info("不存在的文件数量为:" + notExistNum + "个。（空数据）");
        return 1;
    }


    /**
     * 获取文件存储路径
     *
     * @param dbTran
     * @param ajCode
     * @param jnxxNo
     * @param fileName
     * @return
     */
    public static String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
        return fileNamePath;
    }


}
