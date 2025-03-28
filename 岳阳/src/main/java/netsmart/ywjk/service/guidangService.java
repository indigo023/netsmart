package netsmart.ywjk.service;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class guidangService {
    private final Logger logger = Logger.getLogger(guidangService.class.getName());

    public Map dzdaGuiDang(Map dataMap) {
        boolean retFlag = false;
        Map resultMap = new HashMap<String, Object>();
        Map ajxxMap = new HashMap<String, Object>();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(guidangService.class.getName());
        String businessCode = (String)dataMap.get("ywlxdm");
        String ywlsh = (String)dataMap.get("ywlsh");
        try {
            if (createAjxx(dbTran, dataMap, ajxxMap, resultMap)) {
                String fileData = dataMap.get("file_data").toString();
                JSONArray jSONArray = JSONArray.fromObject(fileData);
                if (addJnxxAndFile(dbTran, (List)jSONArray, ajxxMap, resultMap)) {
                    this.logger.info("案卷归档成功");
                    resultMap.put("code", String.valueOf(1));
                    resultMap.put("message", "案卷归档成功");
                    retFlag = true;
                } else {
                    this.logger.error("创建目录或上传文件失败");
                }
            } else {
                this.logger.error("创建案卷失败");
            }
        } catch (Exception e) {
            this.logger.error("接口异常002", e);
        }
        if (retFlag) {
            markSuccessDataUtil("1", ywlsh, businessCode, "归档成功！", dbTran);
        } else {
            markDataUtil("100", ywlsh, businessCode, resultMap.toString(), dbTran);
        }
        return resultMap;
    }

    private boolean markSuccessDataUtil(String resultFlag, String field01, String businessCode, String lastReturnData, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        if (dbTran.isExistsData("select field01 from basic_guidang_err_info where field01 ='" + field01 + "' and business_code ='" + businessCode + "'")) {
            String updateSql = "update basic_guidang_err_info set flag ='" + resultFlag + "'  ,last_req_time = sysdate, last_req_data = '" + lastReturnData + "' where field01 = '" + field01 + "' and business_code = '" + businessCode + "' ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                retFlag = true;
                this.logger.info("档案归档接收成功，更新标记操作成功了！");
            } else {
                this.logger.error("更新标记操作失败了！" + updateSql);
            }
        }
        return retFlag;
    }

    private boolean markDataUtil(String resultFlag, String field01, String businessCode, String lastReturnData, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        if (dbTran.isExistsData("select field01 from basic_guidang_err_info where field01 ='" + field01 + "' and business_code ='" + businessCode + "'")) {
            String updateSql = "update basic_guidang_err_info set flag ='" + resultFlag + "' ,req_num = req_num +1 ,last_req_time = sysdate, last_req_data = '" + lastReturnData + "' where field01 = '" + field01 + "' and business_code = '" + businessCode + "' ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                retFlag = true;
                this.logger.info("档案归档接收异常，更新标记操作成功了！");
            } else {
                this.logger.error("更新标记操作失败了！" + updateSql);
            }
        } else {
            String id = dbTran.getSequence("S_BASIC_GUIDANG_ERR_INFO");
            String insertSql = "insert into basic_guidang_err_info (ID,field01,business_code,flag,req_num,last_req_time) values (" + id + ",'" + field01 + "','" + businessCode + "','" + resultFlag + "',1,sysdate)";
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                this.logger.info(" 档案归档接收异常，标记成功了001！ ");
            } else {
                this.logger.error("档案归档接收异常，标记失败了002！");
            }
        }
        return retFlag;
    }

    public boolean createAjxx(DBExecuteTranMgr dbTran, Map dataMap, Map<String, String> ajxxMap, Map<String, String> resultMap) {
        boolean flag = false;
        try {
            String businessCode = (String)dataMap.get("ywlxdm");
            String businessName = (String)dataMap.get("ywlxmc");
            String busiDate = (String)dataMap.get("ywrq");
            String ywlsh = (String)dataMap.get("ywlsh");
            String ywdldm = (String)dataMap.get("ywdldm");
            String ywdlmc = (String)dataMap.get("ywdlmc");
            String ajScanman = (String)dataMap.get("ywslgyzh");
            ajxxMap.put("BUSINESS_CODE", businessCode);
            ajxxMap.put("AJ_DATE", busiDate);
            ajxxMap.put("AJ_NAME", (String)dataMap.get("datm"));
            ajxxMap.put("AJ_YEAR", BasicStringUtil.left(busiDate, 4));
            ajxxMap.put("AJ_BRANCH", (String)dataMap.get("ywjgdm"));
            ajxxMap.put("AJ_SCANBRANCH", (String)dataMap.get("ywcsjgdm"));
            ajxxMap.put("AJ_SCANMAN", ajScanman);
            ajxxMap.put("FIELD01", String.valueOf(dataMap.get("ywlsh")));
            ajxxMap.put("FIELD02", busiDate);
            ajxxMap.put("FIELD03", businessCode);
            ajxxMap.put("FIELD04", String.valueOf(dataMap.get("zjhm")));
            ajxxMap.put("FIELD05", String.valueOf(dataMap.get("dwzh")));
            ajxxMap.put("FIELD06", String.valueOf(dataMap.get("gjjzh")));
            ajxxMap.put("FIELD07", String.valueOf(dataMap.get("xingming")));
            ajxxMap.put("FIELD08", String.valueOf(dataMap.get("dwmc")));
            ajxxMap.put("FIELD09", String.valueOf(dataMap.get("htbh")));
            ajxxMap.put("FIELD10", String.valueOf(dataMap.get("dkje")));
            ajxxMap.put("FIELD11", String.valueOf(dataMap.get("tqje")));
            ajxxMap.put("FIELD12", String.valueOf(dataMap.get("jcje")));
            ajxxMap.put("FIELD13", String.valueOf(dataMap.get("yhhbmc")));
            ajxxMap.put("FIELD14", String.valueOf(dataMap.get("xmbh")));
            ajxxMap.put("FIELD15", String.valueOf(dataMap.get("xmmc")));
            ajxxMap.put("FIELD16", String.valueOf(dataMap.get("kfsbh")));
            ajxxMap.put("FIELD17", String.valueOf(dataMap.get("kfsmc")));
            ajxxMap.put("FIELD18", String.valueOf(dataMap.get("grckzhhm")));
            ajxxMap.put("FIELD19", String.valueOf(dataMap.get("zzjgdm")));
            ajxxMap.put("FIELD20", String.valueOf(dataMap.get("ywlxmc")));
            ajxxMap.put("FIELD21", String.valueOf(dataMap.get("")));
            ajxxMap.put("FIELD22", String.valueOf(dataMap.get("pzbh")));
            ajxxMap.put("FIELD23", String.valueOf(dataMap.get("cwnd")));
            ajxxMap.put("FIELD24", String.valueOf(dataMap.get("")));
            ajxxMap.put("FIELD25", String.valueOf(dataMap.get("jfje")));
            ajxxMap.put("FIELD26", String.valueOf(dataMap.get("dfje")));
            ajxxMap.put("FIELD27", String.valueOf(dataMap.get("zfrq")));
            ajxxMap.put("FIELD28", String.valueOf(dataMap.get("zy")));
            ajxxMap.put("FIELD29", String.valueOf(dataMap.get("bz")));
            ajxxMap.put("FIELD30", String.valueOf(dataMap.get("fkzhzh")));
            ajxxMap.put("FIELD31", String.valueOf(dataMap.get("fkzhhm")));
            ajxxMap.put("FIELD32", String.valueOf(dataMap.get("skzhzh")));
            ajxxMap.put("FIELD33", String.valueOf(dataMap.get("skzhhm")));
            ajxxMap.put("FIELD34", String.valueOf(dataMap.get("je")));
            ajxxMap.put("FIELD35", String.valueOf(dataMap.get("fkyh")));
            ajxxMap.put("FIELD36", String.valueOf(dataMap.get("skyh")));
            ajxxMap.put("FIELD37", String.valueOf(dataMap.get("wjsjcjrq")));
            ajxxMap.put("FIELD38", String.valueOf(dataMap.get("id")));
            ajxxMap.put("OVER_DATE", String.valueOf(dataMap.get("ywwjrq")));
            ajxxMap.put("SOURCE_TYPE", String.valueOf(dataMap.get("blqd")));
            ajxxMap.put("BAR_CODE", String.valueOf(dataMap.get("ywtm")));
            ajxxMap.put("IS_HAVEPAPER", String.valueOf(dataMap.get("sflczz")));
            if (createGenYwlxAndYwdlAndBusiness(dbTran, ywdldm, ywdlmc, businessCode, businessName)) {
                if (BasicStringUtil.isNotNullString(businessCode, ywlsh, (String)dataMap.get("datm"), busiDate, (String)dataMap.get("ywjgdm")) && BasicStringUtil.isNotNullString((String)dataMap.get("ywslgyzh"), (String)dataMap.get("ywcsjgdm"))) {
                    String ajCode = "";
                    if (getAjType(dbTran, ajxxMap)) {
                        String selectajxx = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajxxMap.get("AJ_TYPE") + "' AND FIELD01='" + ywlsh + "'";
                        ajCode = dbTran.getFirstSQLFieldValue(selectajxx);
                        if (BasicStringUtil.isNotNullString(ajCode))
                            deleteExistAjxxFile(ajCode, dbTran);
                        docAjxxJnxxCreateUtil ajxxUtil = new docAjxxJnxxCreateUtil(dbTran);
                        if (ajxxUtil.createDocument(businessCode, ajxxMap, null)) {
                            this.logger.info("档案开始创建,field01/ywlsh:" + ywlsh);
                            ajCode = ajxxUtil.getAjCode();
                            ajxxMap.put("AJ_CODE", ajCode);
                            flag = true;
                        } else {
                            flag = false;
                            this.logger.error("创建档案失败；" + ajxxUtil.getMessage());
                            resultMap.put("code", "0");
                            resultMap.put("message", "创建档案失败:" + ajxxUtil.getMessage());
                        }
                    } else {
                        flag = false;
                        resultMap.put("code", "0");
                        resultMap.put("message", "该业务类型未配置！businessCode:" + dataMap.get("ywlxdm"));
                        this.logger.error("1-该业务类型未配置！businessCode:" + dataMap.get("ywlxdm"));
                    }
                } else {
                    flag = false;
                    this.logger.error("业务系统传递的部分参数为空！dataMap:" + dataMap);
                    this.logger.error("业务系统传递的部分参数为空！ywlsh:" + ywlsh + ";ajname:" + dataMap.get("datm") + ";busiDate:" + busiDate + ";branchcode:" + dataMap.get("ywjgdm") + ";usercode:" + dataMap.get("ywslgyzh") + ";ywbranchcode:" + dataMap.get("ywcsjgdm"));
                    resultMap.put("code", "0");
                    resultMap.put("message", "业务系统传递的部分参数为空！ywlsh:" + ywlsh + ";ajname:" + dataMap.get("datm") + ";busiDate:" + busiDate + ";branchcode:" + dataMap.get("ywjgdm") + ";usercode:" + dataMap.get("ywslgyzh") + ";ywbranchcode:" + dataMap.get("ywcsjgdm"));
                }
            } else {
                this.logger.error("同步业务类失败businessCode：" + businessCode);
                resultMap.put("code", "0");
                resultMap.put("message", "同步业务类失败businessCode：" + businessCode);
            }
        } catch (Exception e) {
            this.logger.error("接口异常003", e);
        }
        return flag;
    }

    private boolean createGenYwlxAndYwdlAndBusiness(DBExecuteTranMgr dbTran, String ywdldm, String ywdlmc, String businessCode, String businessName) {
        boolean retFlag = false;
        String insertSql = "";
        if (dbTran.isExistsData(" select code from basic_doc_info where code = '99999' ")) {
            retFlag = true;
        } else {
            insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME,LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)VALUES ( '99999','0','99999-','99999','岳阳公积金业务类',  '0',  'YW','02',2,0) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                retFlag = true;
            } else {
                this.logger.error("添加根业务目录失败了！！！" + insertSql);
                retFlag = false;
                return retFlag;
            }
        }
        if (retFlag)
            if (!dbTran.isExistsData(" select code from basic_doc_info where ywdldm = '" + ywdldm + "' ")) {
                Map docMap = dbTran.getSelectSQLFieldMap(" select id,ownstring,LEVELS,PARENT_ID from basic_doc_info where  code = '99999' ");
                String newId = dbTran.getSequence("S_BASIC_DOC_INFO");
                insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME,LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE,YWDLDM,YWDLMC)VALUES ( '" + newId + "','" + docMap.get("ID") + "','" + docMap.get("OWNSTRING") + newId + "-','" + newId + "','" + ywdlmc +
                        "',  '2',  'YW','02',2,0,'" + ywdldm + "','" + ywdlmc + "') ";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                    this.logger.info("同步业务大类成功！");
                } else {
                    this.logger.info("同步业务大类失败！" + insertSql);
                    retFlag = false;
                    return retFlag;
                }
            }
        if (retFlag)
            if (!dbTran.isExistsData(" select business_code from basic_doc_business where business_code = '" + businessCode + "' and doc_id in (select id from basic_doc_info) ")) {
                dbTran.ExecuteUpdateSQL("delete from basic_doc_business where business_code = '" + businessCode + "'");
                if (makeBusinessCode(businessCode, businessName, dbTran, ywdldm)) {
                    this.logger.info("业务小类同步成功！");
                } else {
                    retFlag = false;
                    this.logger.error("同步业务类失败了！businessCode:" + businessCode + ";businessName:" + businessName + ";ywdldm:" + ywdldm + ";ywdlmc:" + ywdlmc);
                }
            }
        return retFlag;
    }

    private boolean makeBusinessCode(String businessCode, String businessName, DBExecuteTranMgr dbTran, String ywdldm) {
        boolean retFlag = false;
        String newId = dbTran.getSequence("S_BASIC_DOC_INFO");
        Map docMap = dbTran.getSelectSQLFieldMap(" select id,PARENT_ID,ownstring,LEVELS from basic_doc_info where ywdldm = '" + ywdldm + "'");
        if (docMap.size() > 0) {
            if (dbTran.beginTran()) {
                String insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME,  LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)VALUES ( '" + newId + "','" + docMap.get("ID") + "','" + docMap.get("OWNSTRING") + newId + "-'   ,'" + newId + "','" + businessName +
                        "',  '3',  'YW','02',2,0) ";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                    if (sygnBusinessCodeData(dbTran, newId, businessCode, businessName)) {
                        this.logger.info("成功插入一条业务类数据！");
                        retFlag = true;
                    } else {
                        this.logger.error("同步业务类型代码相关数据失败了！");
                    }
                } else {
                    this.logger.error("插入数据失败了！sql:" + insertSql);
                }
                if (retFlag) {
                    dbTran.commitTran();
                    String hasChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where parent_id ='" + docMap.get("ID") + "'");
                    String updateHasChildSql = "update basic_doc_info set has_child ='" + hasChild + "' where id = '" + docMap.get("ID") + "'";
                    String allChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where ownstring like ((select ownstring from basic_doc_info where code = '99999' )  || '%')");
                    String updateAllChildSql = "update basic_doc_info set has_child ='" + allChild + "' where id = '99999'";
                    if (dbTran.ExecuteUpdateOnlyoneSQL(updateHasChildSql) && dbTran.ExecuteUpdateOnlyoneSQL(updateAllChildSql)) {
                        retFlag = true;
                    } else {
                        this.logger.error("更新业务类的层级数失败了！" + updateHasChildSql);
                        this.logger.error("更新业务类的层级数失败了！" + updateAllChildSql);
                        return false;
                    }
                } else {
                    dbTran.roolbackTran();
                }
            } else {
                this.logger.error("开启事物失败了！");
            }
        } else {
            this.logger.error("档案系统类型定义名称失败！");
        }
        return retFlag;
    }

    private boolean sygnBusinessCodeData(DBExecuteTranMgr dbTran, String docId, String businessCode, String businessName) {
        boolean retFlag = false;
        String existSql = "select business_code from basic_doc_business where business_code ='" + businessCode + "'";
        if (!dbTran.isExistsData(existSql)) {
            String businessId = dbTran.getSequence("S_BASIC_DOC_BUSINESS");
            String insertBusinessSql = "insert into basic_doc_business (DOC_ID,BUSINESS_ID,BUSINESS_CODE,BUSINESS_NAME) values (" + docId + "," + businessId + ",'" + businessCode + "','" + businessName + "'  ) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertBusinessSql)) {
                String processCreateId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
                String insertCreateSql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values (" + docId + "," + businessId + "," + processCreateId + ",'create','创建') ";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertCreateSql)) {
                    String paramCreateId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
                    String createParamDesc = "OVER_DATE,BAR_CODE,SOURCE_TYPE,IS_HAVEPAPER,AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,MULTI_JNXX_FLAG,AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANDATE,AJ_SCANMAN,AJ_SCANBRANCH,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,FIELD31,FIELD32,FIELD33,FIELD34,FIELD35,FIELD36,FIELD37,FIELD38,FIELD39,FIELD40 ";
                    String insertCreateCenterSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE ) values (" + paramCreateId + "," + docId + "," + businessId + "," + processCreateId +
                            ", 0 , 'AJXX_SQL_FIELD' ,'" + createParamDesc + "',null,0, 'PROCESS' ) ";
                    if (dbTran.ExecuteUpdateOnlyoneSQL(insertCreateCenterSql)) {
                        String processQueryId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
                        String insertQuerySql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values (" + docId + "," + businessId + "," + processQueryId + ",'query','查看') ";
                        if (dbTran.ExecuteUpdateOnlyoneSQL(insertQuerySql)) {
                            String paramQueryId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
                            String insertQueryBeforeSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE ) values (" + paramQueryId + "," + docId + "," + businessId + "," + processQueryId +
                                    ", 0 , 'AJXX_SQL_FIELD' ,'FIELD01',null,0, 'PROCESS' ) ";
                            if (dbTran.ExecuteUpdateOnlyoneSQL(insertQueryBeforeSql)) {
                                this.logger.info("插入business_code相关数据成功！");
                                retFlag = true;
                            } else {
                                this.logger.error("插入create数据失败了！insertQueryBeforeSql： " + insertQueryBeforeSql);
                            }
                        } else {
                            this.logger.error("插入query数据失败了insertQuerySql：" + insertQuerySql);
                        }
                    } else {
                        this.logger.error("插入create执行中的数据失败了：" + insertCreateCenterSql);
                        return false;
                    }
                } else {
                    this.logger.error("插入craete数据失败了insertCreateSql：" + insertCreateSql);
                }
            } else {
                this.logger.error("插入business数据失败了！ssql:" + insertBusinessSql);
            }
        } else {
            this.logger.error("档案类型代码，在档案系统中已经存在了sql：" + existSql);
        }
        return retFlag;
    }

    private boolean deleteExistAjxxFile(String ajCode, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        String bakSql = "update loan_main_ajxx set field01=field01 || '_bak',aj_type =aj_type || '_bak' ,aj_name = aj_name || '_重复调用归档作废',aj_branch = aj_branch || '_bak' ,aj_scanbranch = aj_scanbranch || '_bak' where aj_code ='" + ajCode + "' ";
        if (dbTran.ExecuteUpdateOnlyoneSQL(bakSql)) {
            retFlag = true;
        } else {
            this.logger.error("注释原档案数据失败了！" + bakSql);
        }
        return retFlag;
    }

    private boolean addJnxxAndFile(DBExecuteTranMgr dbTran, List dataList, Map ajxxMap, Map<String, String> resultMap) {
        boolean flag = false;
        try {
            docClient client = getDocClient();
            if (client == null) {
                this.logger.error("文档服务器连接失败");
                resultMap.put("code", "0");
                resultMap.put("message", "文档服务器连接失败");
                return false;
            }
            Map fileDataMap = new HashMap<Object, Object>();
            for (int i = 0; i < dataList.size(); i++) {
                Object obj = dataList.get(i);
                JSONObject jso = JSONObject.fromObject(obj);
                this.logger.info("jso:" + jso.toString());
                fileDataMap.put("ITEM_ORDER", jso.get("zlmlid"));
                fileDataMap.put("JNXX_TITLE", jso.get("wjmc"));
                fileDataMap.put("JNXX_FIELD01", jso.get("mlid"));
                fileDataMap.put("FILE_NUM", jso.get("cjys"));
                fileDataMap.put("IS_NEED", jso.get("sfbs"));
                if (addJnxx(dbTran, ajxxMap, fileDataMap, resultMap)) {
                    this.logger.info("开始处理文件！");
                    JSONArray array = jso.getJSONArray("file_list");
                    for (int j = 0; j < array.size(); j++) {
                        JSONObject o = array.getJSONObject(j);
                        fileDataMap.put("gathertime", o.get("cjsj"));
                        fileDataMap.put("operusercode", o.get("cjgyzh"));
                        fileDataMap.put("FILE_PATH", o.get("wjlj"));
                        fileDataMap.put("FILE_NAME", o.get("wjmc"));
                        fileDataMap.put("FILE_NAME_TYPE", o.get("tplx"));
                        if (insertFile(dbTran, ajxxMap, fileDataMap, resultMap, client)) {
                            flag = true;
                            this.logger.info("上传一个文件成功了！");
                        } else {
                            this.logger.error("文件上传失败");
                            flag = false;
                            break;
                        }
                    }
                    if (!flag) {
                        this.logger.error("文件上传操作失败了！");
                        break;
                    }
                } else {
                    flag = false;
                    this.logger.error("创建目录失败");
                    break;
                }
            }
            client.disConnectServer();
        } catch (Exception e) {
            this.logger.error("接口异常004", e);
        }
        return flag;
    }

    private boolean addJnxx(DBExecuteTranMgr dbTran, Map ajxxMap, Map<String, String> fileDataMap, Map<String, String> resultMap) {
        boolean bRet = false;
        try {
            String insJnxxSql = "INSERT INTO (AJ_CODE,JNXX_NO,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH,IS_NEED,FIELD01) VALUES('{:AJ_CODE}',{:JNXX_NO},'{:AJ_YEAR}','{:AJ_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}','{:IS_NEED}','{:JNXX_FIELD01}')";
            String exiJnxxSql = "SELECT JNXX_NO FROM  WHERE AJ_CODE='{:AJ_CODE}' AND FIELD01='{:JNXX_FIELD01}'";
            String jnxxNo = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(exiJnxxSql, ajxxMap, fileDataMap));
            if (BasicStringUtil.isNotNullString(jnxxNo)) {
                this.logger.info("目录已经存在了！");
                fileDataMap.put("JNXX_NO", jnxxNo);
                bRet = true;
            } else {
                this.logger.info(BasicParamString.getParseString(insJnxxSql, ajxxMap, fileDataMap));
                jnxxNo = dbTran.getSequence("S__ML");
                fileDataMap.put("JNXX_NO", jnxxNo);
                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insJnxxSql, ajxxMap, fileDataMap))) {
                    this.logger.info("正常案卷[" + ajxxMap.get("AJ_CODE") + "]目录插入成功");
                    bRet = true;
                } else {
                    this.logger.error("添加目录失败！");
                    bRet = false;
                    resultMap.put("code", "0");
                    resultMap.put("message", "添加目录失败！");
                }
            }
        } catch (Exception e) {
            this.logger.error("接口异常005", e);
        }
        return bRet;
    }

    public static String getRootPath() {
        String classpath = guidangService.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    private boolean insertFile(DBExecuteTranMgr dbTran, Map ajxxMap, Map<String, String> fileDataMap, Map<String, String> resultMap, docClient client) {
        boolean bRet = false;
        try {
            String saveFilePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", (String)ajxxMap.get("AJ_CODE"));
            if (BasicFileUtil.isExistFolder(saveFilePath))
                BasicFileUtil.makeDirectory(saveFilePath);
            String fileName = (String)fileDataMap.get("FILE_NAME");
            String url = (String)fileDataMap.get("FILE_PATH");
            String fileNameType = (String)fileDataMap.get("FILE_NAME_TYPE");
            this.logger.info("下载文件路径为：" + url);
            String newFileName = "";
            if (BasicStringUtil.isNotNullString(fileNameType) && !fileName.contains(".")) {
                newFileName = String.valueOf(fileName) + "." + fileNameType;
            } else {
                newFileName = fileName;
            }
            String filePath = BasicFileUtil.getMakeFilePath(saveFilePath, newFileName);
            try {
                url = getNowUrl(url);
                this.logger.info("替换ip后，下载文件路径为：" + url);
                downLoadByUrl(url, newFileName, saveFilePath);
                if (BasicFileUtil.isExistFile(filePath)) {
                    this.logger.info("文件下载成功，路径为：" + filePath);
                    fileDataMap.put("FILE_NAME", newFileName);
                } else {
                    this.logger.error("文件下载失败了，路径下没有文件：" + filePath);
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", "文件下载失败了，路径下没有文件：" + filePath);
                    bRet = false;
                    return bRet;
                }
            } catch (IOException e) {
                e.printStackTrace();
                this.logger.error("下载文件异常了", e);
            }
            this.logger.info("filePath :" + filePath);
            if (client.openDocument((String)ajxxMap.get("AJ_CODE"), fileDataMap.get("JNXX_NO"), 1)) {
                if (BasicFileUtil.isExistFile(filePath)) {
                    if (client.appendFile(filePath)) {
                        bRet = true;
                        this.logger.info("文件上传成功！");
                    } else {
                        bRet = false;
                        this.logger.error("文件上传失败！" + client.getMessage());
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "文件上传失败了:" + client.getMessage());
                    }
                } else {
                    bRet = false;
                    this.logger.error("文件不存在！" + filePath);
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", "案卷创建成功，但文件路径不存在");
                }
                client.closeDocument();
            } else {
                this.logger.error("打开文档失败！" + client.getMessage());
                bRet = false;
            }
        } catch (Exception e) {
            this.logger.error("接口异常006", e);
        }
        return bRet;
    }

    private String getNowUrl(String url) {
        String ipPort = systemConfigMgr.getConfigString("whgjj.picipport");
        this.logger.info("--------------从配置文件中获取到的picipport:" + ipPort);
        String overUrl = "";
        try {
            if (url.startsWith("http") || url.startsWith("HTTP")) {
                URL urlUtil = new URL(url);
                overUrl = String.valueOf(urlUtil.getProtocol()) + "://" + ipPort + urlUtil.getPath() + "?" + urlUtil.getQuery();
                if (BasicStringUtil.isNullString(urlUtil.getQuery()))
                    overUrl = String.valueOf(urlUtil.getProtocol()) + "://" + ipPort + urlUtil.getPath();
            } else {
                overUrl = "http://" + ipPort + url;
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
        return overUrl;
    }

    private void downLoadByUrl(String urlStr, String fileName, String savePath) throws IOException {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection)url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 5.0; Windows NT; DigExt)");
            InputStream inputStream = conn.getInputStream();
            byte[] getData = readInputStream(inputStream);
            File saveDir = new File(savePath);
            if (!saveDir.exists())
                saveDir.mkdir();
            File file = new File(saveDir + File.separator + fileName);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(getData);
            if (fos != null)
                fos.close();
            if (inputStream != null)
                inputStream.close();
            System.out.println("info:" + url + " download success");
        } catch (Exception e) {
            this.logger.error("接口异常007", e);
        }
    }

    private byte[] readInputStream(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[1024];
        int len = 0;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        while ((len = inputStream.read(buffer)) != -1)
            bos.write(buffer, 0, len);
        bos.close();
        return bos.toByteArray();
    }

    private docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        this.logger.info("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    private boolean getAjType(DBExecuteTranMgr dbTran, Map<String, String> dataMap) {
        boolean flag = false;
        String ajType = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT CODE FROM BASIC_DOC_INFO WHERE ID = ( SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}' )", dataMap));
        if (BasicStringUtil.isNotNullString(ajType)) {
            dataMap.put("AJ_TYPE", ajType);
            flag = true;
        } else {
            this.logger.error("1-该业务类型未配置！businessCode:" + dataMap.get("BUSINESS_CODE"));
        }
        return flag;
    }
}
