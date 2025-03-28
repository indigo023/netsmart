package etl;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

    public class SyncDanJiEtl implements EtlCustomRunInterface {
    private final Logger logger = Logger.getLogger(getClass());

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("-------etl-------start");
        // 获取备注信息
        String aj_code=etlField.etlRunDesc;

        Map ajmap = new HashMap();
        Map femap = new HashMap();
        String ajCode;
        String jnxxNo;
        String pageNo;
        String fileName;
        String jpgFileName;
        String filePathName;
        String tempPath;
        String devicePath;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

        Map ywTempMap = null;
        String cnfTranDj = "select * from loan_main_ajxx order by create_time";
        if (BasicStringUtil.isNotNullString(aj_code)){
            cnfTranDj = "select * from loan_main_ajxx where aj_code='"+aj_code+"'";
        }
        // 连接数据库工具类
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(dbTran, SyncDanJiEtl.class.getName());
        // 对获取的数据进行分页查询
        if (dbFileUtil.loadDbData(cnfTranDj, 1000)) {

            while (dbFileUtil.hasNext()) {
                ywTempMap = dbFileUtil.next();
                // 获取数据进行创建案卷
                // if (syncAjxxData(dbTran, ywTempMap)) {
                // logger.info("同步业务案卷数据成功,准备开始处理图片。。。。FIELD01:" + ywTempMap.get("FIELD01"));
                // 判断案卷是否已经创建成功或者已经存在

                // 下载上传图片
                if (ywTempMap.size() > 0) {
                    ajCode = (String) ywTempMap.get("AJ_CODE");

                    String selFeSql = "select JNXX_NO,FILE_NAME,PAGE_NO from loan_main_file where aj_code='" + ajCode + "' order by jnxx_no,PAGE_NO";
                    logger.info("selFeSql:" + selFeSql);
                    Map allSQL = dbTran.ExecuteSelectAllSQL(selFeSql);
                    if (allSQL.size() > 0) {
                        for (int i = 1; i < allSQL.keySet().size(); i++) {
                            femap = (Map<String, String>) allSQL.get(String.valueOf(i));
                            jnxxNo = (String) femap.get("JNXX_NO");
                            fileName = (String) femap.get("FILE_NAME");
                            pageNo = (String) femap.get("PAGE_NO");
                            filePathName = getAjxxJnxxPath(dbTran, ajCode, jnxxNo, fileName);
                            logger.info("filePathName+filePathName:" + filePathName);
                            if (BasicStringUtil.isNotNullString(filePathName) && BasicFileUtil.isExistFile(filePathName) && new File(filePathName).length() > 0) {
                                System.out.println("111111111111111111");
//                                    if (uploadAjxxFiles(dbTran, cnfTranYx, ywTempMap, destPath)) {
//                                        if (recordYw(cnfTranYx, ywTempMap)) {
//                                            logger.info("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",迁移成功！");
//                                            syncFlag = true;
//                                        } else {
//                                            logger.info("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",迁移状态记录失败！");
//                                            syncFlag = false;
//                                            break;
//                                        }
//                                    } else {
//                                        logger.info("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",图片迁移失败！");
//                                    }
                            } else {
                                logger.error("文件不存在：" + filePathName);
                            }

                        }
                    }
                }


            }
        }


        return 0;
    }

    // 获取数据进行创建案卷
    private boolean syncAjxxData(DBExecuteTranMgr tranMgr, Map dataMap) {
        boolean syncFlag = false;


        String businessCode = (String) dataMap.get("AJ_TYPE");
        String field01 = (String) dataMap.get("FIELD01");

        String ajCode = tranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + businessCode + "'");
        if (BasicStringUtil.isNullString(ajCode)) {
            docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);
            syncFlag = createUtil.createDocument(businessCode, dataMap, null);
            if (syncFlag) {
                logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
                dataMap.put("AJ_CODE", createUtil.getAjCode());
            } else {
                logger.info("流水号(field01)为" + field01 + "的档案创建失败了------！message:" + createUtil.getMessage());
            }
        } else {
            logger.info("流水号(field01)为" + field01 + "的档案已经存在！");
            // isUploadFlag = true;
            syncFlag = true;
            dataMap.put("AJ_CODE", ajCode);
        }

        return syncFlag;
    }


    public String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
        return fileNamePath;
    }


}
