package historyData;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import util.FuncUtil;

import java.util.HashMap;
import java.util.Map;

public class HistoryDataEtl implements EtlCustomRunInterface {

    private final Logger logger = Logger.getLogger("etl.HistoryDataEtl");

    @Override
    public int etlRun(EtlField arg0) {
        String selectSq = "";
        String code ="";
        String ywName="";
        String selSql="";
        boolean signFlag =false;
        logger.info("--历史数据迁移开始--");

        // 连接我们自己的数据库
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        //链接业务系统的数据库
        cnfDBExecuteTranMgr cnfdbTran = new cnfDBExecuteTranMgr("yzgjj");
        Map descMap = BasicStringUtil.getParseMapString(arg0.etlRunDesc);

        String doDate = (String)descMap.get("doDate");
        selectSq = "SELECT CODE,AJ_NAME,AJ_BRANCH,BUSINESS_CODE,AJ_DATE,AJ_SCANMAN,AJ_SCANBRANCH,FYTJ,T_YW_NAME,DADZ_FLAG FROM HISTORY_DATA WHERE AJ_DATE LIKE '"+doDate+"%' AND DADZ_FLAG ='0'";

        BasicLoadDbFileUtil dbFile = new BasicLoadDbFileUtil(cnfdbTran,"etl.HistoryDataEtl");
        Map tempMap = null;
        if(dbFile.loadDbData(selectSq,1000)){
            while (dbFile.hasNext()){
                tempMap =dbFile.next();
                //根据对应的视图名称 去对应的表里查数据
                ywName = (String)tempMap.get("T_YW_NAME");
                //贷款业务
                if(ywName.equals("V_DK")){
                    signFlag = insertHistoryDkData(tempMap,dbTran,cnfdbTran);
                    //提取业务
                }else if(ywName.equals("V_TQ")){
                    signFlag = insertHistoryTQData(tempMap,dbTran,cnfdbTran);
                    //个人归集业务
                }else if(ywName.equals("V_GRGJ")){
                    signFlag = insertHistoryGRGJData(tempMap,dbTran,cnfdbTran);
                    //单位归集业务
                }else if(ywName.equals("V_DWGJ")){
                    signFlag = insertHistoryDWGJData(tempMap,dbTran,cnfdbTran);
                    //开发商业务
                }else if(ywName.equals("V_KFS")){
                    signFlag = insertHistoryKFSData(tempMap,dbTran,cnfdbTran);
                }
            }
        }






        return 0;
    }




    //贷款业务
    private boolean insertHistoryDkData( Map tempMap, DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfdbTran) {
        boolean DKFlag = false;
        String code = (String)tempMap.get("CODE");
        String ywName = (String)tempMap.get("T_YW_NAME");
        String sql = "SELECT CODE,ZJHM,GRZH,DKJE,DKFFE,DKQX,XMMC,JKHTBH,YHHBDM FROM "+ywName+" WHERE CODE = '"+code+"'";
        Map resultMap = cnfdbTran.getSelectSQLFieldMap(sql);
        tempMap.put("FIELD01",code);
        tempMap.put("FIELD02",tempMap.get("AJ_DATE"));
        tempMap.put("FIELD03",tempMap.get("BUSINESS_CODE"));
        tempMap.put("FIELD04",resultMap.get("ZJHM"));
        tempMap.put("FIELD05",resultMap.get("GRZH"));
        tempMap.put("FIELD06",resultMap.get("DKJE"));
        tempMap.put("FIELD07",resultMap.get("DKFFE"));
        tempMap.put("FIELD08",resultMap.get("DKQX"));
        tempMap.put("FIELD09",resultMap.get("XMMC"));
        tempMap.put("FIELD10",resultMap.get("JKHTBH"));
        tempMap.put("FIELD11",resultMap.get("YHHBDM"));

        if(insertAjxx(tempMap,dbTran,cnfdbTran)){
            DKFlag = true;
            logger.info("迁移成功");
            if(cnfdbTran.ExecuteUpdateOnlyoneSQL("UPDATE "+ywName+" SET DADZ_FLAG = '1' WHERE CODE ='"+code+"'")){
                logger.info("修改业务系统的Flag成功");
            }
        }else{
            DKFlag = false;
            logger.info("迁移失败");
        }

        return DKFlag;
    }


    //提取业务
    private boolean insertHistoryTQData(Map tempMap, DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfdbTran) {
        boolean TQFlag = false;
        String code = (String)tempMap.get("CODE");
        String ywName = (String)tempMap.get("T_YW_NAME");
        String sql = "SELECT CODE,ZJHM,GRZH,DWZH,DWMC,TQJE,YHHBDM FROM "+ywName+" WHERE CODE = '"+code+"'";
        Map resultMap = cnfdbTran.getSelectSQLFieldMap(sql);
        tempMap.put("FIELD01",code);
        tempMap.put("FIELD02",tempMap.get("AJ_DATE"));
        tempMap.put("FIELD03",tempMap.get("BUSINESS_CODE"));
        tempMap.put("FIELD04",resultMap.get("ZJHM"));
        tempMap.put("FIELD05",resultMap.get("GRZH"));
        tempMap.put("FIELD06",resultMap.get("DWZH"));
        tempMap.put("FIELD07",resultMap.get("DWMC"));
        tempMap.put("FIELD08",resultMap.get("TQJE"));
        tempMap.put("FIELD09",resultMap.get("YHHBDM"));


        if(insertAjxx(tempMap,dbTran,cnfdbTran)){
            TQFlag = true;
            logger.info("迁移成功");
            if(cnfdbTran.ExecuteUpdateOnlyoneSQL("UPDATE "+ywName+" SET DADZ_FLAG = '1' WHERE CODE ='"+code+"'")){
                logger.info("修改业务系统的Flag成功");
            }
        }else{
            TQFlag = false;
            logger.info("迁移失败");
        }

        return TQFlag;
    }

    //个人归集业务
    private boolean insertHistoryGRGJData(Map tempMap, DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfdbTran) {
        boolean GRGJFlag = false;
        String code = (String)tempMap.get("CODE");
        String ywName = (String)tempMap.get("T_YW_NAME");
        String sql = "SELECT CODE,ZJHM,GRZH,GRKHZH,JCJE FROM "+ywName+" WHERE CODE = '"+code+"'";
        Map resultMap = cnfdbTran.getSelectSQLFieldMap(sql);
        tempMap.put("FIELD01",code);
        tempMap.put("FIELD02",tempMap.get("AJ_DATE"));
        tempMap.put("FIELD03",tempMap.get("BUSINESS_CODE"));
        tempMap.put("FIELD04",resultMap.get("ZJHM"));
        tempMap.put("FIELD05",resultMap.get("GRZH"));
        tempMap.put("FIELD06",resultMap.get("GRKHZH"));
        tempMap.put("FIELD07",resultMap.get("JCJE"));

        if(insertAjxx(tempMap,dbTran,cnfdbTran)){
            GRGJFlag = true;
            logger.info("迁移成功");
            if(cnfdbTran.ExecuteUpdateOnlyoneSQL("UPDATE "+ywName+" SET DADZ_FLAG = '1' WHERE CODE ='"+code+"'")){
                logger.info("修改业务系统的Flag成功");
            }
        }else{
            GRGJFlag = false;
            logger.info("迁移失败");
        }

        return GRGJFlag;
    }

    //单位归集业务
    private boolean insertHistoryDWGJData(Map tempMap, DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfdbTran) {
        boolean DWGJFlag = false;
        String code = (String)tempMap.get("CODE");
        String ywName = (String)tempMap.get("T_YW_NAME");
        String sql = "SELECT CODE,DWZH,ZZJGDM,YHHBDM FROM "+ywName+" WHERE CODE = '"+code+"'";
        Map resultMap = cnfdbTran.getSelectSQLFieldMap(sql);
        tempMap.put("FIELD01",code);
        tempMap.put("FIELD02",tempMap.get("AJ_DATE"));
        tempMap.put("FIELD03",tempMap.get("BUSINESS_CODE"));
        tempMap.put("FIELD04",resultMap.get("DWZH"));
        tempMap.put("FIELD05",resultMap.get("ZZJGDM"));
        tempMap.put("FIELD06",resultMap.get("YHHBDM"));

        if(insertAjxx(tempMap,dbTran,cnfdbTran)){
            DWGJFlag = true;
            logger.info("迁移成功");
            if(cnfdbTran.ExecuteUpdateOnlyoneSQL("UPDATE "+ywName+" SET DADZ_FLAG = '1' WHERE CODE ='"+code+"'")){
                logger.info("修改业务系统的Flag成功");
            }
        }else{
            DWGJFlag = false;
            logger.info("迁移失败");
        }

        return DWGJFlag;

    }

    //开发商业务
    private boolean insertHistoryKFSData(Map tempMap, DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfdbTran) {
        boolean KFSFlag = false;
        String code = (String)tempMap.get("CODE");
        String ywName = (String)tempMap.get("T_YW_NAME");
        String sql = "SELECT CODE,XMBH,KFSBH,KFSMC FROM "+ywName+" WHERE CODE = '"+code+"'";
        Map resultMap = cnfdbTran.getSelectSQLFieldMap(sql);
        tempMap.put("FIELD01",code);
        tempMap.put("FIELD02",tempMap.get("AJ_DATE"));
        tempMap.put("FIELD03",tempMap.get("BUSINESS_CODE"));
        tempMap.put("FIELD04",resultMap.get("XMBH"));
        tempMap.put("FIELD05",resultMap.get("XMMC"));
        tempMap.put("FIELD06",resultMap.get("KFSBH"));
        tempMap.put("FIELD07",resultMap.get("KFSMC"));

        if(insertAjxx(tempMap,dbTran,cnfdbTran)){
            KFSFlag = true;
            logger.info("迁移成功");
            if(cnfdbTran.ExecuteUpdateOnlyoneSQL("UPDATE "+ywName+" SET DADZ_FLAG = '1' WHERE CODE ='"+code+"'")){
                logger.info("修改业务系统的Flag成功");
            }
        }else{
            KFSFlag = false;
            logger.info("迁移失败");
        }

        return KFSFlag;

    }





    private boolean insertAjxx(Map tempMap, DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfdbTran) {
        boolean appendFlag = false;
        boolean tranFlag = false;
        Map jnxxMap = new HashMap();
        String jnxxSql = "";
        String field01 = (String)tempMap.get("FIELD01");
        String businessCode = (String)tempMap.get("FIELD03");
        String ajDate = (String) tempMap.get("AJ_DATE");
        String ajName = (String) tempMap.get("AJ_NAME");
        String ajBranch = (String) tempMap.get("AJ_BRANCH");
        String ajScanman = (String) tempMap.get("AJ_SCANMAN");
        String deleteSql = "";
        String jnxxTitle = "";
        String jnxxNo = "";
        String jnxxSelSql = "";
        String photoSql = "";
        String errorMessage = "";
        String fileName = "";
        String filePath = "";
        String JnxxDate = "";
        String fileDesc = "";
        String selJnxnSql="";
        int length = 0;
        if(BasicStringUtil.isNotNullString(field01,businessCode,ajDate,ajName)){
            if(BasicStringUtil.isNotNullString(ajBranch,ajScanman)){

                //查询该档案的ajType
                String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+businessCode +"')");
                logger.info("ajType:"+ajType+"------businessCode:"+businessCode);
                if(BasicStringUtil.isNotNullString(ajType)){
                    //判断这笔案卷存在
                    String ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "'");
                    if(BasicStringUtil.isNotNullString(ajCode)){
                        logger.info("流水号(field01)为" + field01 + "的档案已经存在！");
                        tranFlag = true;
                    }else{
                        //不存在的话，就创建这笔案卷
                        tempMap.put("LSSJQY","1");
                        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(null);
                        if(createUtil.createDocument(businessCode, tempMap, null))
                        {
                            ajCode = createUtil.getAjCode();
                            logger.info("创建档案成功，："+ajCode);
                            tranFlag = true;
                            if(tranFlag){
                                //案卷生成后 会自动生成目录，将目录删除，添加需要的目录,如果是存在图片的话 就直接跳过。
                                deleteSql = "DELETE FROM  WHERE AJ_CODE ='"+ajCode+"'";
                                if(dbTran.ExecuteUpdateSQL(deleteSql)>1){
                                    tranFlag =true;
                                    logger.info("删除成功");

                                }else{
                                    tranFlag =true;
                                    logger.info("不存在目录不需要删除" );
                                }
                            }
                        }
                        else
                        {
                            logger.info("创建档案失败！原因为："+createUtil.getMessage());
                        }

                    }

                    //案卷创建成功，创建目录
                    if(tranFlag){
                        jnxxSql = "SELECT CODE,CLBM,JNXX_TITLE,JNXX_DATE,AJ_SCANDATE,JNXX_ORDER FROM HISTORY_MLXX WHERE CODE = '"+field01+"' AND FIELD02 = '"+businessCode+"' ORDER BY JNXX_ORDER";
                        jnxxMap= cnfdbTran.ExecuteSelectAllSQL(jnxxSql);
                        Map jnxxTempMap = null;
                        if(jnxxMap.size()>1){
                            for(int i = 1 ; i < jnxxMap.size();i++){
                                jnxxTempMap = (Map)jnxxMap.get(String.valueOf(i));
                                ajBranch = (String)jnxxTempMap.get("AJ_BRANCH");
                                JnxxDate = (String)jnxxTempMap.get("JNXX_DATE");
                                jnxxTitle = (String)jnxxTempMap.get("JNXX_TITLE");
                                selJnxnSql = "SELECT DISTINCT JNXX_NO FROM  WHERE AJ_TYPE='"+ajType+"' and JNXX_TITLE='"+jnxxTitle+"' ORDER BY JNXX_NO";

                                jnxxSelSql = "SELECT JNXX_NO FROM  WHERE AJ_CODE = '"+ajCode+"' AND JNXX_TITLE = '"+jnxxTitle+"'";
                                //通过
                                jnxxNo = dbTran.getFirstSQLFieldValue(jnxxSelSql);
                                if(BasicStringUtil.isNullString(jnxxNo)){
                                    jnxxNo = dbTran.getFirstSQLFieldValue(selJnxnSql);
                                    if(BasicStringUtil.isNullString(jnxxNo)){
                                        //自动生成jnxxNo
                                        jnxxNo = dbTran.getSequence("S_YZ_HISTORY_JNXX");
                                    }
                                    if(createJnxx(ajCode,jnxxNo,jnxxTitle,JnxxDate,dbTran)){
                                        logger.info("目录创建成功");
                                    }else{
                                        logger.info("目录创建失败");
                                        break;
                                    }
                                }else{
                                    logger.info("目录已存在，不需要创建目录");
                                }

                                //目录创建完成后，将目录对应的图片放入
                                photoSql = "SELECT CODE,CLBM,JNXX_TITLE,FILE_PATH,FILE_NAME,FILE_ORDER,FILE_FLAG FROM HISTORY_TPXX WHERE FIELD01 ='"+field01+"' AND FIELD02 = '"+businessCode+"' AND FILE_FLAG = '0'  ORDER BY FILE_ORDER";
                                Map fileJnxxMap = cnfdbTran.ExecuteSelectAllSQL(photoSql);
                                Map fileTempMap = null;
                                for (int j=1;j<fileJnxxMap.size();j++){
                                    fileTempMap = (Map) fileJnxxMap.get(String.valueOf(j));

                                    filePath = (String)fileTempMap.get("FILE_PATH");
                                    fileDesc = (String)fileTempMap.get("FILE_NAME");
                                    fileName = (String)fileTempMap.get("FILE_NAME");
                                    logger.info(filePath);
                                    if (BasicStringUtil.isNotNullString(fileName, filePath)) {
                                        tranFlag = true;
                                        logger.info("上传文件路径为："+filePath+",上传文件名称为："+fileName+"设置的工作路径为:"+fileDesc);
                                    }else{
                                        logger.info("获取图片失败");
                                    }
                                    if(tranFlag){
                                        //上传到对应的文档服务器
                                        if(FuncUtil.appendAjxxFile(dbTran, ajCode,jnxxNo, fileName, fileDesc,filePath)){
                                            appendFlag = true;
                                            logger.info("文件上传成功");

                                        }else{
                                            logger.info("上传失败");
                                        }
                                    }
                                }
                            }
                        }else{
                            appendFlag = true;
                            logger.info("该档案图片已被处理或不存在图片！");
                        }
                    }else{
                        logger.info("案卷创建失败");
                    }

                }else{
                    logger.info("查询到该业务类型代码没有配置！流水号为"+field01+"业务类型为"+businessCode);
                    appendFlag =false;
                }
            }else{
                logger.info("机构代码为空");
            }
        }else{
            logger.info("存在空值");
        }
        return appendFlag;
    }

    //创建目录的方法
    private boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, String jnxxDate, DBExecuteTranMgr dbTran) {
        boolean jnxxFlag = false;

        Map jnxxMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + ajCode + "'");
        String selSql = "SELECT COUNT(*) FROM  WHERE AJ_CODE = '" + ajCode + "'";
        int itemOrder = Integer.parseInt(dbTran.getFirstSQLFieldValue(selSql)) + 1;

        jnxxMap.put("JNXX_NO", jnxxNo);
        jnxxMap.put("ITEM_ORDER", Integer.valueOf(itemOrder));
        jnxxMap.put("JNXX_TITLE", jnxxTitle);
        jnxxMap.put("JNXX_DATE", jnxxDate);

        logger.info("Jnxxmap集合为"+jnxxMap);
        String insertSql = "INSERT INTO  (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,JNXX_DATE,JNXX_TITLE,AJ_BRANCH) VALUES('{:AJ_CODE}',{:JNXX_NO},"+Integer.valueOf(itemOrder)+",'{:AJ_YEAR}','{:AJ_TYPE}','{:JNXX_DATE}','{:JNXX_TITLE}','{:AJ_BRANCH}')";
        insertSql = BasicParamString.getParseString(insertSql, jnxxMap);
        logger.info("创建目录的语句为："+insertSql);
        if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
            jnxxFlag = true;
        }
        else {
            this.logger.info("-创建目录失败了，insertSql :" + insertSql);
        }

        return jnxxFlag;
    }


}
