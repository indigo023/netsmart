package getBankEtl;

import basic.*;
import com.itextpdf.text.pdf.codec.Base64;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import getBankEtl.util.getBankDataUtil;
import getBankEtl.util.zipUtil;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class getBankPicEtl implements EtlCustomRunInterface {
    private final Logger logger = Logger.getLogger(getBankPicEtl.class.getName());

    public static docClient getDocClient() {
        docClient client = new docClient();

        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public int etlRun(EtlField arg0) {
        this.logger.info("邯郸公积金---开始进入回单获取接口etl------------------------start----------------");

        String desc = arg0.getEtlRunDesc();
        Map descMap = BasicStringUtil.getParseMapString(desc);

        String bank05Desc = (String) descMap.get("bank05");
        String bankCodeDesc = (String) descMap.get("bank_code");
        String dzdaTestFlag = (String) descMap.get("test_flag");

        try {
            boolean retFlag = false;
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(getBankPicEtl.class.getName());

            cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("ntgjj");
/*
            if (sygnDzhdDzdaData(dbTran)) {
*/
            String nowDate = BasicDateUtil.getCurrentDateString();
            String selBankCodeSql = "select bank_code from  basic_bank_url_info where IS_USE_FLAG ='1' and bank_url is not null ";
            Map bankAllMap = dbTran.ExecuteSelectAllSQL(selBankCodeSql);
            if (bankAllMap.size() > 1) {
                Map tempBankMap = new HashMap();
                String bankCodeData = "";
                for (int ii = 1; ii < bankAllMap.size(); ii++) {
                    tempBankMap = (Map) bankAllMap.get(String.valueOf(ii));
                    if (BasicStringUtil.isNotNullString(bankCodeData)) {
                        bankCodeData = bankCodeData + ",'" + tempBankMap.get("BANK_CODE") + "'";
                    } else {
                        bankCodeData = "'" + (String) tempBankMap.get("BANK_CODE") + "'";
                    }
                }
                this.logger.info("从档案表basic_bank_url_info中获取到的银行编号为---------------：" + bankCodeData);

                String getYwxtDataSql = "";


                logger.info("备注 test_flag为1，那么 填写下面的备注，跑一批银行的一批日期：具体填写方式如下：test_flag=1;bank05='20220301','20220307','20220308','20220309'；bank_code='xxxxx交行的代码','xxxxxx农行的代码','......'    【（对应银行的basic_bank_url_info表中银行flag需要为1）】");
                logger.info("备注 test_flag=2的时候，跑  最近4天 所有dzda_flag=0 或者 dzda_flag= null的数据，不区分日期 也不区分银行!【对应银行的basic_bank_url_info表中银行flag需要为1】");
                logger.info("备注什么都不填的时候，自动跑指定银行前一天的数据。【对应银行的basic_bank_url_info表中银行flag需要为1】");
                if ("1".equals(dzdaTestFlag)) {
                    //跑指定银行、指定日期。
                    getYwxtDataSql = "select t.*,t.field02 as field01,bank05 as aj_date,'999' as aj_branch, '999' as aj_scanbranch,field02 as aj_name  from DZDA_BANK_INFO t where (dzda_flag ='0' or dzda_flag is null) and bank01 is not null   and    bank_code in (" + bankCodeData + ") and    bank_code in (" + bankCodeDesc + ")  and bank05 in (" + bank05Desc + ")";

                } else if ("2".equals(dzdaTestFlag)) {

                    //一次跑 3 天内整个库所有。
                    getYwxtDataSql = "select t.*,t.field02 as field01,bank05 as aj_date,'999' as aj_branch, '999' as aj_scanbranch,field02 as aj_name  from DZDA_BANK_INFO t where (dzda_flag ='0' or dzda_flag is null) and bank01 is not null  and    bank_code in (" + bankCodeData + ")   and bank05 >= '" + BasicDateUtil.getDateBeforeDayDateString(BasicDateUtil.getCurrentDateString(), 7) + "' ";
                } else {
                    String dayTime = BasicDateUtil.getDateBeforeDayDateString(BasicDateUtil.getCurrentDateString(), 1);
                    //跑前一天的正常数据。
                    getYwxtDataSql = "select t.*,t.field02 as field01,bank05 as aj_date,'999' as aj_branch, '999' as aj_scanbranch,field02 as aj_name  from DZDA_BANK_INFO t where (dzda_flag ='0' or dzda_flag is null) and bank01 is not null  and    bank_code in (" + bankCodeData + ")  and bank05 = " + dayTime + "";
                }


                this.logger.info("chaxun 待处理回单的sql为--------------：" + getYwxtDataSql);

                Map allYwMap = cnfTran.ExecuteSelectAllSQL(getYwxtDataSql);
                Map tmpMap = new HashMap();
                String updateSql = "";
                String businessCode = "CAIWU_HD";

                String ajType = dbTran.getFirstSQLFieldValue("select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='" + businessCode + "')");
                for (int i = 1; i < allYwMap.size(); i++) {
                    tmpMap = (Map) allYwMap.get(String.valueOf(i));
                    tmpMap.put("BUSINESS_CODE", businessCode);
                    tmpMap.put("AJ_TYPE", ajType);
                    if (createAjxx(dbTran, tmpMap)) {
                        String existFileSql = "select aj_code from loan_main_file where aj_code ='" + tmpMap.get("AJ_CODE") + "' and jnxx_no=1234 ";
                        if (BasicStringUtil.isNullString(dbTran.getFirstSQLFieldValue(existFileSql))) {
                            if (getBankPicData(dbTran, tmpMap)) {
                                updateSql = "update DZDA_BANK_INFO set dzda_flag ='1' where field02='{:field02}' and bank01 ='{:BANK01}'  and bank03 ='{:BANK03}' and bank04 ='{:BANK04}' and bank05 ='{:BANK05}'  and bank_code ='{:BANK_CODE}' ";
                                updateSql = BasicParamString.getParseString(updateSql, tmpMap);
                                if (cnfTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                    this.logger.info("处理成功一条，并回写成功了");
                                    retFlag = true;
                                } else {
                                    this.logger.info("处理成功一条，但回写时失败了，updateSql:" + updateSql);
                                    retFlag = false;
                                    break;
                                }
                            } else {
                                updateSql = "update DZDA_BANK_INFO set dzda_flag ='0' where field02='{:field02}' and bank01 ='{:BANK01}'  and bank03 ='{:BANK03}' and bank04 ='{:BANK04}' and bank05 ='{:BANK05}'  and bank_code ='{:BANK_CODE}' ";
                                updateSql = BasicParamString.getParseString(updateSql, tmpMap);
                                if (cnfTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                    this.logger.info("处理失败了，并做了标记");
                                    retFlag = true;
                                } else {
                                    this.logger.info("处理失败了，标记时也失败了，updateSql:" + updateSql);
                                    retFlag = false;
                                    break;
                                }
                            }
                        } else {
                            updateSql = "update DZDA_BANK_INFO set dzda_flag ='2' where field02='{:field02}' and bank01 ='{:BANK01}'  and bank03 ='{:BANK03}' and bank04 ='{:BANK04}' and bank05 ='{:BANK05}'  and bank_code ='{:BANK_CODE}' ";
                            updateSql = BasicParamString.getParseString(updateSql, tmpMap);
                            if (cnfTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                this.logger.info("已有纸质拍照，无需处理，标记成功");
                                retFlag = true;
                            } else {
                                this.logger.info("已有纸质拍照，无需处理，标记失败了，updateSql:" + updateSql);
                                retFlag = false;
                                break;
                            }
                        }
                    } else {
                        this.logger.info("创建档案失败了！tmpMap:" + tmpMap);
                        retFlag = false;
                        break;
                    }
                }
                if (retFlag) {
                    this.logger.info("etl 处理成功, 结束了-----------------------");
                    return 1;
                }
            } else {
                this.logger.error("档案系统并未在档案数据库中basic_bank_url_info 表中配置IS_USE_FLAG=1 的链接数据。 ");
            }
            /*} else {
                this.logger.error("同步业务系统数据到dzda_bank_info表失败了！");
            }*/
            this.logger.info("etl 处理, 结束了----------------------");
            return 0;
        } catch (Exception e) {
            e.printStackTrace();

            this.logger.info("etl 结束了---------------------");

            this.logger.info("开始进入回单获取接口etl------------------------over----------------");
        }
        return 0;
    }

    public boolean sygnDzhdDzdaData(DBExecuteTranMgr dbTran) {
        boolean flag = false;

        String selBankSql = "select * from  hfms.v_dzda_bank_info  where (field02,bank_code,bank01,bank03,bank04,bank05 )  not in (select field02,bank_code,bank01,bank03,bank04,bank05 from dzda_bank_info)";

        Map map = dbTran.ExecuteSelectAllSQL(selBankSql);
        System.out.println("map.size():" + map.size());
        if (map.size() > 1) {
            Map tempMap = new HashMap();
            for (int i = 0; i < map.size(); i++) {
                tempMap = (Map) map.get(String.valueOf(i));

                System.out.println("tempMap.get():" + tempMap.get("field02"));
                System.out.println("tempMap.get():" + tempMap.get("BANK_CODE"));
                System.out.println("tempMap.get():" + tempMap.get("BANK01"));

                String field02 = String.valueOf(tempMap.get("field02"));
                String bank_code = String.valueOf(tempMap.get("BANK_CODE"));
                String bank01 = String.valueOf(tempMap.get("BANK01"));
                String bank03 = String.valueOf(tempMap.get("BANK03"));
                String bank04 = String.valueOf(tempMap.get("BANK04"));
                String bank05 = String.valueOf(tempMap.get("BANK05"));

                System.out.println("field02:" + field02);
                System.out.println("bank_code:" + bank_code);
                System.out.println("bank01:" + bank01);
                System.out.println("bank03:" + bank03);
                System.out.println("bank04:" + bank04);
                System.out.println("bank05:" + bank05);

                boolean existsData = dbTran.isExistsData("SELECT *FROM DZDA_BANK_INFO WHERE field02='" + field02 + "'" + " AND " + "BANK_CODE=" + "'" + bank_code + "'" + " AND " + "BANK01=" + "'" + bank01 + "'" + " AND " + "BANK03=" + "'" + bank03 + "'" + " AND " + "BANK04=" + "'" + bank04 + "'" + " AND "
                        + "BANK05=" + "'" + bank05 + "'");
                System.out.println("数据库中数据是否存在" + existsData);
                if (!existsData) {
                    String id = dbTran.getSequence("S_DZDA_BANK_INFO");

                    boolean b = dbTran.ExecuteUpdateOnlyoneSQL(
                            "INSERT INTO DZDA_BANK_INFO(ID,field02,BANK_CODE,BANK01,BANK03,BANK04,BANK05) VALUES(" + id + ",'" + field02 + "'" + "," + "'" + bank_code + "'" + "," + "'" + bank01 + "'" + "," + "'" + bank03 + "'" + "," + "'" + bank04 + "'" + "," + "'" + bank05 + "'" + ")");
                    if (b) {
                        System.out.println("数据插入成功!!!!");
                        flag = true;
                    } else {
                        System.out.println(
                                "数据插入失败!!!!INSERT INTO DZDA_BANK_INFO(ID,field02,BANK_CODE,BANK01,BANK03,BANK04,BANK05) VALUES(" + id + ",'" + field02 + "'" + "," + "'" + bank_code + "'" + "," + "'" + bank01 + "'" + "," + "'" + bank03 + "'" + "," + "'" + bank04 + "'" + "," + "'" + bank05 + "'" + ")");
                        return false;
                    }
                }
            }
        } else {
            flag = true;
        }
        return flag;
    }

    private boolean createAjxx(DBExecuteTranMgr dbTran, Map tmpMap) {
        boolean retFlag = false;
        if ((BasicStringUtil.isNotNullString((String) tmpMap.get("AJ_DATE"), (String) tmpMap.get("AJ_BRANCH"), (String) tmpMap.get("AJ_SCANBRANCH"), (String) tmpMap.get("BUSINESS_CODE")))
                && (BasicStringUtil.isNotNullString((String) tmpMap.get("field02"), (String) tmpMap.get("BANK01"), (String) tmpMap.get("BANK_CODE")))) {
            String existSql = "select aj_code from loan_main_ajxx where field01 ='{:field02}' and aj_type =(select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='{:BUSINESS_CODE}')) ";

            tmpMap.put("FIELD01", tmpMap.get("field02"));
            if (!dbTran.isExistsData(BasicParamString.getParseString(existSql, tmpMap))) {
                String ajType = (String) tmpMap.get("AJ_TYPE");

                String ajSaveTime = dbTran.getFirstSQLFieldValue("select doc_time from basic_doc_info where code ='" + ajType + "'");
                if (BasicStringUtil.isNotNullString(ajSaveTime)) {
                    ajSaveTime = "4";
                }
                String ajBranch = (String) tmpMap.get("AJ_BRANCH");
                String ajScanBranch = (String) tmpMap.get("AJ_SCANBRANCH");

                String userCode = "xtzd";

                String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "alaways", (String) tmpMap.get("AJ_DATE") + "-" + ajBranch + "-" + ajType);
                ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
                String ajCode = "3" + (String) tmpMap.get("AJ_DATE") + ajBranch + ajType + ajNo;

                String ajName = (String) tmpMap.get("BANK01");

                tmpMap.put("AJ_CODE", ajCode);
                tmpMap.put("AJ_NAME", ajName);
                tmpMap.put("AJ_YEAR", BasicStringUtil.left((String) tmpMap.get("AJ_DATE"), 4));
                tmpMap.put("AJ_NO", ajNo);
                tmpMap.put("AJ_TYPE", ajType);
                tmpMap.put("AJ_BRANCH", ajBranch);
                tmpMap.put("AJ_SCANBRANCH", ajScanBranch);
                tmpMap.put("AJ_SCANMAN", userCode);
                tmpMap.put("AJ_SAVETIME", ajSaveTime);
                tmpMap.put("AJ_SCANDATE", BasicDateUtil.getCurrentDateString());

                String insertAjxxSql = "INSERT INTO LOAN_MAIN_AJXX (AJ_CODE,AJ_NAME,AJ_YEAR,AJ_TYPE,AJ_NO,AJ_DATE,AJ_BRANCH,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SAVETIME,AJ_SCANDATE,FIELD01,FIELD02,FIELD03,FIELD04,BANK01,BANK03,BANK04,BANK05) VALUES ('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_NO}','{:AJ_DATE}','{:AJ_BRANCH}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SAVETIME}','{:AJ_SCANDATE}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:BANK01}','{:BANK03}','{:BANK04}','{:BANK05}')";
                if (dbTran.beginTran()) {
                    if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertAjxxSql, tmpMap))) {
                        if (insertJnxxUtil(dbTran, tmpMap)) {
                            dbTran.commitTran();
                            retFlag = true;
                        } else {
                            dbTran.roolbackTran();
                            this.logger.info("创建档案时，添加目录失败了");
                            retFlag = false;
                        }
                    } else {
                        this.logger.info("创建档案失败了");
                        retFlag = false;
                    }
                } else {
                    this.logger.info("创建档案，开启事物失败了,sql:" + BasicParamString.getParseString(insertAjxxSql, tmpMap));
                    retFlag = false;
                }
            } else {
                String ajCode = dbTran.getFirstSQLFieldValue(
                        "select aj_code from loan_main_ajxx where field01 = '" + (String) tmpMap.get("FIELD01") + "' and aj_type = (select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='" + (String) tmpMap.get("BUSINESS_CODE") + "') )");
                tmpMap.put("AJ_CODE", ajCode);
                retFlag = true;
            }
        } else {
            this.logger.info("业务系统中间表，当前业务数据存在空值，tmpMap: " + tmpMap);
            retFlag = false;
        }
        return retFlag;
    }

    private boolean insertJnxxUtil(DBExecuteTranMgr dbTran, Map tmpMap) {
        boolean retFlag = false;

        Map allJnxxMap = dbTran.ExecuteSelectAllSQL("select id JNXX_NO,name from loan_main_ajxxname where aj_type ='" + (String) tmpMap.get("AJ_TYPE") + "'");
        Map tmpJnxxMap = new HashMap();
        String insertJnxxSql = "";
        if (allJnxxMap.size() > 1) {
            for (int i = 1; i < allJnxxMap.size(); i++) {
                tmpJnxxMap = (Map) allJnxxMap.get(String.valueOf(i));
                insertJnxxSql = "INSERT INTO  (AJ_CODE,JNXX_NO,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,JNXX_TITLE,ITEM_ORDER) VALUES ('{:AJ_CODE}','{:JNXX_NO}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:AJ_DATE}','{:NAME}'," + i + ")";
                insertJnxxSql = BasicParamString.getParseString(insertJnxxSql, tmpJnxxMap, tmpMap);
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertJnxxSql)) {
                    retFlag = true;
                } else {
                    this.logger.info("创建档案时，添加目录失败了，sql:" + insertJnxxSql);
                    retFlag = false;
                    break;
                }
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }

    private boolean getBankPicData(DBExecuteTranMgr dbTran, Map tmpMap) {
        //AESUtils aes = new AESUtils();
        boolean retFlag = false;
        getBankDataUtil getBankUtil = new getBankDataUtil();

        Map urlDataMap = getBankUtil.getBankUrlData(dbTran, tmpMap);
        if (urlDataMap != null) {
            String url = (String) urlDataMap.get("BANK_URL");
            String data = (String) urlDataMap.get("DATA");
            String bankCode = (String) urlDataMap.get("BANK_CODE");
            String passWord = (String) urlDataMap.get("PASSWORD");

            this.logger.info("-----接口传参为~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~：----：" + data);
            if (BasicStringUtil.isNotNullString(url, data)) {
                String resultData = "";
                if (bankCode.startsWith("jianhang")) {
                    this.logger.info("通用银行请求--建设银行请求--");
                    resultData = interfaceUtil(url, data);
                    this.logger.info("--------------------接口回参为：" + resultData);
                } else {
                    this.logger.info("--建设银行请求--");
                    resultData = interfaceUtil(url, data);
                    this.logger.info("--------------------接口回参为：" + resultData);
                }
                if (BasicStringUtil.isNotNullString(resultData)) {
                    if (getFileFromZipBase64(resultData, getBankUtil, urlDataMap, dbTran, tmpMap)) {
                        retFlag = true;
                    } else {
                        this.logger.info("接收处理银行数据包出错了。");
                        retFlag = false;
                    }
                } else {
                    this.logger.info("调用接口失败了，获取参数为空");
                    retFlag = false;
                }
            } else {
                this.logger.info("根据业务系统的参数，获取银行接口的url失败了,urlDataMap:" + urlDataMap);
                retFlag = false;
            }
        } else {
            this.logger.info("根据业务系统的参数，获取银行接口的url等数据失败了");
            retFlag = false;
        }
        return retFlag;
    }

    private boolean getFileFromZipBase64(String resultData, getBankDataUtil getBankUtil, Map urlDataMap, DBExecuteTranMgr dbTran, Map tmpMap) {
        boolean retFlag = false;

       // resultData = getBankUtil.getBankDataAse(resultData, urlDataMap);

        Map resultDataMap = new HashMap();
        resultDataMap = getBankUtil.getMapFromStr(resultData);
        if (resultDataMap != null) {
            if ("1".equals(resultDataMap.get("code"))) {
                String base64Zip = (String) resultDataMap.get("fileBase");
                if (BasicStringUtil.isNullString(base64Zip)) {
                    base64Zip = (String) resultDataMap.get("filebase");
                }
                Map zipDataXmlMap = new HashMap();
                this.logger.info("已经开始处理压缩包啦-----------");
                zipDataXmlMap = getZipSource(base64Zip, tmpMap, dbTran, zipDataXmlMap);
                if (zipDataXmlMap != null) {
                    docClient docClient = getDocClient();
                    if (docClient != null) {
                        if (appendFile(tmpMap, docClient, zipDataXmlMap, dbTran, tmpMap)) {
                            this.logger.info("成功处理一笔，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
                            return true;
                        }
                        this.logger.info("上传文件一系列操作失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
                        retFlag = false;
                    } else {
                        this.logger.info("连接文档服务器失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
                        retFlag = false;
                    }
                } else {
                    this.logger.info("2处理压缩包文件，失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
                    retFlag = false;
                }
            } else {
                this.logger.info("接口调用失败了，业务接口回参为：" + resultDataMap);
                this.logger.info("调用银行接口后，银行接口处理失败了,失败原因：" + resultDataMap.get("message"));
                this.logger.info("调用银行接口后，银行接口处理失败了。失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
                retFlag = false;
            }
        } else {
            this.logger.info("解析回参失败了，银行接口处理失败了。失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
            retFlag = false;
        }
        return retFlag;
    }

    private Map getZipSource(String base64Zip, Map tmpMap, DBExecuteTranMgr dbTran, Map zipDataXmlMap) {
        byte[] fileSource = Base64.decode(base64Zip);
        String zipPath = getZipFile(fileSource, tmpMap);
        if (zipPath != null) {
            String destDir = BasicStringUtil.cutRightString(zipPath, ".zip".length());
            BasicFileUtil.makeDirectory(destDir);

            System.out.println("获取到的压缩包路径为zipPath:" + zipPath + " ，待解压的文件夹路径为destDir:" + destDir);
            if (BasicFileUtil.isExistFile(zipPath)) {
                zipUtil zip = new zipUtil();
                String uniCode = "GBK";
                if (zip.unZip(zipPath, destDir, uniCode)) {
                    System.out.println(zipPath + "解压成功");

                    zipDataXmlMap = getDataFromXml(dbTran, destDir, tmpMap);
                    if ((zipDataXmlMap != null) && (zipDataXmlMap.size() > 0)) {
                        zipDataXmlMap.put("destDir", destDir);

                        return zipDataXmlMap;
                    }
                    this.logger.info("1解析xml文件失败了，未获取到数据");
                } else {
                    this.logger.info("1解压压缩包失败了");
                }
            } else {
                this.logger.info("2接收压缩包失败了002");
            }
        } else {
            this.logger.info("1接收压缩包失败了001");
        }
        return null;
    }

    private String getZipFile(byte[] fileSource, Map tmpMap) {
        String zipPath = docServerConfig.getConfigString("debug.filepath");
        zipPath = BasicFileUtil.getMakeFilePath(zipPath, "DZDA_BANK");

        String addPathStr = BasicDateUtil.getCurrentDateString();
        String addFilePath = BasicFileUtil.getMakeFilePath(zipPath, addPathStr);
        if (BasicFileUtil.makeDirectory(addFilePath)) {
            zipPath = addFilePath;
        }
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStamp = sdf.format(new Date()).trim();
        timeStamp = timeStamp + "-" + tmpMap.get("FIELD01") + "-" + BasicStringUtil.getRandomString(4);

        String destZipFilePath = BasicFileUtil.getMakeFilePath(zipPath, timeStamp + ".zip");
        System.out.println("压缩文件临时路径:" + destZipFilePath);
        try {
            new File(destZipFilePath);
            fos = new FileOutputStream(destZipFilePath);
            bos = new BufferedOutputStream(fos);
            bos.write(fileSource);
            bos.flush();
        } catch (IOException e) {
            e.printStackTrace();
            this.logger.info("接收压缩包路径错误");
            return null;
        } finally {
            try {
                if (bos != null) {
                    bos.close();
                    bos = null;
                }
                if (fos != null) {
                    fos.close();
                    fos = null;
                }
            } catch (IOException e) {
                e.printStackTrace();
                this.logger.info("文件流关闭异常,上传文件失败!");
                return null;
            }
        }
        return destZipFilePath;
    }

    private Map getDataFromXml(DBExecuteTranMgr dbTran, String destDir, Map tmpMap) {
        HashMap zipDataMap = new HashMap();
        try {
            String xmlFilePathName = BasicFileUtil.getMakeFilePath(destDir, "FLZLGD.XML");
            if (!BasicFileUtil.isExistFile(xmlFilePathName)) {
                xmlFilePathName = BasicFileUtil.getMakeFilePath(destDir, "FLZLGD.xml");
            }
            SAXReader reader = new SAXReader();
            File file = new File(xmlFilePathName);
            Document document = reader.read(file);
            if (document != null) {
                String bank01 = document.selectSingleNode("/flzlGD/bank01").getText().trim();
                zipDataMap.put("bank01", bank01);
                String flzlno = "";
                String filecount = "";
                String flzlmc = "";
                List flzlList = document.selectNodes("/flzlGD/flzl");
                List fileList = null;
                Element flzlElement = null;
                Element fileElement = null;
                zipDataMap.put("flzlSize", String.valueOf(flzlList.size()));
                for (int i = 0; i < flzlList.size(); i++) {
                    flzlElement = (Element) flzlList.get(i);
                    flzlno = flzlElement.elementTextTrim("flzlno");
                    flzlmc = flzlElement.elementTextTrim("flzlmc");
                    filecount = flzlElement.elementTextTrim("filecount");
                    zipDataMap.put("flzlno-" + i, flzlno);
                    zipDataMap.put("flzlmc-" + i, flzlmc);
                    zipDataMap.put("filecount-" + i, filecount);

                    fileList = flzlElement.selectNodes("file");
                    zipDataMap.put(flzlno + ".fileSize", String.valueOf(fileList.size()));
                    for (int j = 0; j < fileList.size(); j++) {
                        fileElement = (Element) fileList.get(j);
                        zipDataMap.put(flzlno + ".fileno-" + j, fileElement.elementTextTrim("fileno"));
                        zipDataMap.put(flzlno + ".filemc-" + j, fileElement.elementTextTrim("filemc"));
                    }
                }
            }
        } catch (DocumentException e1) {
            e1.printStackTrace();
            this.logger.info("获取xml数据异常");
            zipDataMap = null;
        }
        System.out.println("解析后的xml数据zipDataMap为:" + zipDataMap);
        return zipDataMap;
    }

    public boolean appendFile(Map tmpMap, docClient docClient, Map xmlDataMap, DBExecuteTranMgr dbTran, Map tempBankMap) {
        String ajCode = (String) tmpMap.get("AJ_CODE");
        String dirPath = (String) xmlDataMap.get("destDir");

        boolean bRet = false;

        int flzlSize = Integer.valueOf((String) xmlDataMap.get("flzlSize")).intValue();
        String jnxxNo = null;
        String jnxxName = null;
        String fileName = null;
        for (int i = 0; i < flzlSize; i++) {
            jnxxNo = (String) xmlDataMap.get("flzlno-" + i);
            jnxxName = (String) xmlDataMap.get("flzlmc-" + i);

            docClient.setLocalDirectory(BasicFileUtil.getMakeFilePath(dirPath, jnxxNo));
            if (BasicStringUtil.isNotNullString(jnxxNo)) {
                if (!dbTran.isExistsData("SELECT * FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
                    if (!addJnxxRecord(ajCode, tmpMap, jnxxNo, jnxxName, dbTran)) {
                        bRet = false;
                        this.logger.info("创建目录失败：" + docClient.getMessage() + ";jnxxNo：" + jnxxNo + ";field01:" + (String) tmpMap.get("FIELD01"));
                        return bRet;
                    }
                }
                if (docClient.openDocument(ajCode, jnxxNo, 1)) {
                    int fileSize = Integer.valueOf((String) xmlDataMap.get(jnxxNo + ".fileSize")).intValue();
                    for (int j = 0; j < fileSize; j++) {
                        fileName = (String) xmlDataMap.get(jnxxNo + ".filemc-" + j);

                        String fileDesc = tempBankMap.get("BANK05") + "-" + tempBankMap.get("BANK01");
                        docClient.setFileDesc(fileDesc);
                        if (docClient.appendFile(fileName)) {
                            bRet = true;
                        } else {
                            bRet = false;
                            this.logger.info("append文件失败:" + docClient.getMessage() + ";field01:" + (String) tmpMap.get("FIELD01") + ";fileName:" + fileName);
                            docClient.closeDocument();
                            return bRet;
                        }
                    }
                    docClient.closeDocument();
                } else {
                    bRet = false;
                    this.logger.info("打开目录失败。" + docClient.getMessage() + ";field01:" + (String) tmpMap.get("FIELD01"));
                    return bRet;
                }
            } else {
                bRet = false;
                this.logger.info("目录编号为空【flzlno】;field01:" + (String) tmpMap.get("FIELD01"));
                return bRet;
            }
        }
        return bRet;
    }

    private boolean addJnxxRecord(String ajCode, Map tmpMap, String jnxxNo, String jnxx_title, DBExecuteTranMgr dbTran) {
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE");
        dbField.addInsertField(new DbField("AJ_CODE", ajCode));
        dbField.addInsertField(new DbField("AJ_YEAR", BasicDateUtil.getCurrentYearString()));
        dbField.addInsertField(new DbField("AJ_TYPE", (String) tmpMap.get("AJ_TYPE")));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String) tmpMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_ONEEVENT", "0"));
        dbField.addInsertField(new DbField("JNXX_DATE", (String) tmpMap.get("AJ_DATE")));
        dbField.addInsertField(new DbField("JNXX_NO", jnxxNo));
        dbField.addInsertField(new DbField("JNXX_TITLE", "银行--" + jnxx_title));
        return DBExecuteMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
    }

    private String interfaceUtil(String path, String data) {
        PrintWriter out = null;
        InputStream is = null;
        try {
            System.out.println("-----------接口传参data为：" + data);

            URL url = new URL(path);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");
            conn.setRequestProperty("Content-Type", "application/json");

            conn.setDoOutput(true);
            conn.setDoInput(true);

            conn.setRequestMethod("POST");

            out = new PrintWriter(conn.getOutputStream());
            out.print(data);
            out.flush();

            is = conn.getInputStream();

            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String str = "";
            String retStr = "";
            while ((str = br.readLine()) != null) {
                str = new String(str.getBytes(), "UTF-8");

                retStr = retStr + str;
            }
            is.close();
            out.close();
            conn.disconnect();

            System.out.println("获取数据--完整结束");
            return retStr;
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.info("程序未知异常");
        } finally {
            try {
                if (is != null) {
                    is.close();
                    is = null;
                }
                if (out != null) {
                    out.close();
                    out = null;
                }
            } catch (IOException e) {
                e.printStackTrace();
                this.logger.info("文件流关闭异常,上传文件失败!", e);
                return null;
            }
        }
        return null;
    }

    private String jsonInterfaceUtil(String path, String data) {
        PrintWriter out = null;
        InputStream is = null;
        try {
            System.out.println("-----------接口传参data为：" + data);

            URL url = new URL(path);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");

            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setDoOutput(true);
            conn.setDoInput(true);

            conn.setRequestMethod("POST");

            out = new PrintWriter(conn.getOutputStream());
            out.print(data);
            out.flush();

            is = conn.getInputStream();

            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String str = "";
            String retStr = "";
            while ((str = br.readLine()) != null) {
                str = new String(str.getBytes(), "UTF-8");

                retStr = retStr + str;
            }
            is.close();
            out.close();
            conn.disconnect();

            System.out.println("获取数据--完整结束");
            return retStr;
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.info("程序未知异常");
        } finally {
            try {
                if (is != null) {
                    is.close();
                    is = null;
                }
                if (out != null) {
                    out.close();
                    out = null;
                }
            } catch (IOException e) {
                e.printStackTrace();
                this.logger.info("文件流关闭异常,上传文件失败!", e);
                return null;
            }
        }
        return null;
    }
}
