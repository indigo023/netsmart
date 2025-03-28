package netsmart.shanghai.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.DBTableField;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.dto.kstb.KstbDetailDTO;
import netsmart.shanghai.dto.kstb.KstbDetailDataDTO;
import netsmart.shanghai.util.HttpPostUtil;
import netsmart.shanghai.util.SM4Utils;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 跨省通办获取业务数据
 */
public class KstbDetail_02 implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(KstbDetail_02.class.getName());
    public static final DBExecuteTranMgr dbTran = new DBExecuteTranMgr(KstbDetail_02.class.getName());
    //    public static final String PRIVATE_KEY = systemConfigMgr.getConfigString("kstb.priKey");
    public static final String PRIVATE_KEY = systemConfigMgr.getConfigString("ywxt.priKey");
    static String err = "";

    @Override
    public int etlRun(EtlField etlField) {
        log.info("——————跨省通办获取归档数据结果etl,启动!——————");

//        String priKey = systemConfigMgr.getConfigString("kstb.priKey");//1234567890abcdef
        String kstbUrlList = systemConfigMgr.getConfigString("kstb.urlList");//http://101.102.37.133:7003/tqgl2023/api/archive/getList
        String KstbUrlDetail = systemConfigMgr.getConfigString("kstb.urlDetail");//http://101.102.37.133:7003/tqgl2023/api/archive/getDetail
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, KstbDetail_02.class.getName());

//        String ywrq;
        String ywdl;
        String ywlxdm;
        String ywlsh = "";
        String etlDesc = etlField.getEtlRunDesc();
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("业务对接测试etl运行备注信息===" + etlDesc);
            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);
            if (!ObjectUtils.isEmpty(paramMap)) {
                ywlsh = paramMap.get("ywlsh");
            } else {
                log.error("业务归档etl运行备注信息转换Map失败===" + etlDesc);
            }
            log.info("备注获取结构化数据  = " + paramMap);
        }
        String sql;
        if (BasicStringUtil.isNotNullString(ywlsh)) {
            sql = "SELECT * FROM YEWU_LIST WHERE FLAG = 0 AND YWLSH='" + ywlsh + "' AND YWDL ='KSTB' ORDER BY YWRQ,ID";
        } else {
            sql = "SELECT * FROM YEWU_LIST WHERE FLAG = 0 AND YWDL ='KSTB' ORDER BY YWRQ,ID";
        }
        log.info("sql:{}" + sql);
        if (util.loadDbData(sql, 100)) {
            Map<String, String> nextMap;
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======跨省通办获取归档数据结果etl——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }

                String id = nextMap.get("ID");
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_LIST SET FLAG = 5 WHERE FLAG = 0 AND ID='" + id + "'")) {
                    log.info("该笔数据已被其他进程任务处理,ID： " + id);
                    continue;
                }

                ywlsh = nextMap.get("YWLSH");
                ywlxdm = nextMap.get("YWLXDM");
//                ywrq = nextMap.get("YWRQ");

                log.info("——————查询归档文件数据——————");
                Map<String, String> map2 = new HashMap<>();
                map2.put("id", ywlsh);
                map2.put("type", ywlxdm);
                String data2 = BasicJsonUtil.getJsonFromMap(map2);
                log.info("请求参数 = " + data2);
                data2 = SM4Utils.encrypt(data2, PRIVATE_KEY);
                /*//返回信息使用私钥加密
                byte[] dataByte1;
                try {
                    dataByte1 = RSAUtil_DEMO.encryptByPrivateKey(data2.getBytes(), Base64.decodeBase64(PRIVATE_KEY.getBytes()));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                data2 = Base64.encodeBase64String(dataByte1);
                */

                //调用银行最终入参
                Map<String, Object> secReqMap = new HashMap<>();
                secReqMap.put("data", data2);
                data2 = BasicJsonUtil.getJsonFromMap(secReqMap);
                log.info("加密后请求参数 = " + data2);
//                String DetailReqJson = HttpPostUtil.sendHttpsPostRequest(KstbUrlDetail, data2);
                String DetailReqJson = HttpPostUtil.sendPost(KstbUrlDetail, data2);
                log.info("查询归档文件数据结果 = " + DetailReqJson.length());
                boolean tranFlag = false;
                if (!DetailReqJson.isEmpty()) {
                    ObjectMapper detailMapper = new ObjectMapper();
                    try {
                        secReqMap.clear();
                        secReqMap = detailMapper.readValue(DetailReqJson, Map.class);
                        DetailReqJson = secReqMap.get("data").toString();

                        if (DetailReqJson.isEmpty()) {
                            log.error("省市通办数据返回data结果为空");
                            continue;
                        }
                       /* byte[] decode2 = RSAUtil_DEMO.decryptByPrivateKey(Base64.decodeBase64(DetailReqJson.getBytes()), Base64.decodeBase64(PRIVATE_KEY.getBytes()));
                        DetailReqJson = new String(decode2);*/

                        DetailReqJson = SM4Utils.decrypt(DetailReqJson, PRIVATE_KEY);

                        log.info("解密后data = " + DetailReqJson.length());
                        HttpPostUtil.writeTxt(DetailReqJson, BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString() + "-KSTB-" + ywlsh + ".txt"));

                        detailMapper = new ObjectMapper();
                        KstbDetailDTO yewuDetailDTO = detailMapper.readValue(DetailReqJson, KstbDetailDTO.class);
                        if (!ObjectUtils.isEmpty(yewuDetailDTO)) {
                            if ("0000".equals(yewuDetailDTO.getRet_code())) {
                                KstbDetailDataDTO yewuDetailDataDTO = yewuDetailDTO.getData();
                                if (!ObjectUtils.isEmpty(yewuDetailDataDTO)) {
                                    ywdl = String.valueOf(yewuDetailDTO.getTag());
                                    log.info("跨省通办大类:  " + ywdl);
                                    if (dbTran.beginTran()) {
                                        log.info("开始事务");
                                        //记录档案数据

                                        //代收代办受理
                                        if ("dsdbsl".equalsIgnoreCase(ywlxdm)) {
                                            List<KstbDetailDataDTO.FileList> sdzxFjList = null;
                                            List<KstbDetailDataDTO.FileList> slFjList = null;
                                            try {
                                                sdzxFjList = yewuDetailDataDTO.getSdzxFjUrl();
                                                slFjList = yewuDetailDataDTO.getSlFjUrl();
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                            nextMap.put("AJTM", yewuDetailDataDTO.getSqblsx());
                                            insertData(ywdl, ywlxdm, nextMap, tranFlag, yewuDetailDataDTO, sdzxFjList, slFjList);

                                        }

                                        //两地联办受理
                                        if ("ldlbsl".equalsIgnoreCase(ywlxdm)) {
                                            List<KstbDetailDataDTO.FileList> xxcjyclUrlList = null;
                                            List<KstbDetailDataDTO.FileList> fjclFilenameList = null;
                                            try {
                                                xxcjyclUrlList = yewuDetailDataDTO.getXxcjyclUrlList();
                                                fjclFilenameList = yewuDetailDataDTO.getFjclFilenameList();
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                            nextMap.put("AJTM", yewuDetailDataDTO.getEmailZw());
                                            insertData(ywdl, ywlxdm, nextMap, tranFlag, yewuDetailDataDTO, xxcjyclUrlList, fjclFilenameList);
                                        }


                                    } else {
                                        log.error("事务开启失败   :" + dbTran.getMessage());
                                    }

                                } else {
                                    err = "结构数据转换失败，错误信息 = " + yewuDetailDTO.getRet_msg();
                                    log.error(err);
                                }


                            } else {
                                log.error("请求失败，错误信息 = " + yewuDetailDTO.getRet_msg());
                                err = "请求失败，错误信息 = " + yewuDetailDTO.getRet_msg();
                                log.error(err);
                            }
                        } else {
                            log.error("结构数据转换失败，错误信息 = " + DetailReqJson);
                            err = "结构数据转换失败";
                            log.error(err);
                        }
                    } catch (Exception e) {
                        log.error("异常信息：" + e.getMessage());
                        e.printStackTrace();
                    }
                } else {
                    err = "请求失败，返回结果为空 = " + DetailReqJson;
                    log.error(err);
                }

                dbTran.ExecuteUpdateOnlyoneSQL("update YEWU_LIST set message = '" + err + "' where id ='" + nextMap.get("ID") + "'");

            }
        }


        return 1;
    }

    private void insertData(String ywdl, String ywlxdm, Map<String, String> nextMap, boolean tranFlag, KstbDetailDataDTO yewuDetailDataDTO, List<KstbDetailDataDTO.FileList> sdzxFjList, List<KstbDetailDataDTO.FileList> slFjList) {


        try {
            if (insertYewuDetail(ywdl, yewuDetailDataDTO, ywlxdm, nextMap)) {
                tranFlag = true;


                int pageNo = 0;

                if (!ObjectUtils.isEmpty(sdzxFjList)) {
                    for (KstbDetailDataDTO.FileList fileList : sdzxFjList) {
                        pageNo++;
                        //记录文件数据
                        if (!insertDetailFile(ywdl, yewuDetailDataDTO, fileList, pageNo, ywlxdm, nextMap)) {
                            tranFlag = false;
                            break;
                        }
                    }
                } else {
                    if ("dsdbsl".equalsIgnoreCase(ywlxdm)) {
                        log.error("属地中心附件数据列表为空");
                    }
                    if ("ldlbsl".equalsIgnoreCase(ywlxdm)) {
                        log.error("信息处核验材料数据列表为空");
                    }
                }

                pageNo = 0;
                if (tranFlag) {
                    if (!ObjectUtils.isEmpty(slFjList)) {
                        for (KstbDetailDataDTO.FileList fileList : slFjList) {
                            pageNo++;
                            //记录文件数据
                            if (!insertDetailFile(ywdl, yewuDetailDataDTO, fileList, pageNo, ywlxdm, nextMap)) {
                                tranFlag = false;
                                break;
                            }

                        }
                    } else {
                        if ("dsdbsl".equalsIgnoreCase(ywlxdm)) {
                            log.error("受理附件数据列表为空");
                        }
                        if ("ldlbsl".equalsIgnoreCase(ywlxdm)) {
                            log.error("附件材料数据列表为空");
                        }
                    }
                }

            }
        } catch (Exception e) {
            tranFlag = false;
            log.error("档案数据处理异常" + e.getMessage());
        }

        commitOrRollbackTran(nextMap, tranFlag, dbTran, log);
    }

    public static void commitOrRollbackTran(Map<String, String> nextMap, boolean tranFlag, DBExecuteTranMgr dbTran, Logger log) {
        if (tranFlag) {
            dbTran.commitTran();
            log.info("事务提交");
            dbTran.ExecuteUpdateOnlyoneSQL("update YEWU_LIST set flag=1 ,message = '获取成功' where flag=5 and  id ='" + nextMap.get("ID") + "'");
        } else {
            dbTran.rollbackTran();
            log.info("事务回滚");
            dbTran.ExecuteUpdateOnlyoneSQL("update YEWU_LIST set flag=-1,message = '获取失败'  where flag=5 and  id ='" + nextMap.get("ID") + "'");
        }
    }

    private static boolean insertDetailFile(String ywdl, KstbDetailDataDTO yewuDetailDataDTO, KstbDetailDataDTO.FileList fileList, int pageNo, String ywlxdm, Map<String, String> nextMap) {
        boolean code = false;
        String message;

        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL_FILE");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", yewuDetailDataDTO.getId());
        guidangMap.put("YWLXDM", ywlxdm);
        guidangMap.put("YWDL", ywdl);
        String ywrq = yewuDetailDataDTO.getSqDate();
        ywrq = ywrq != null ? ywrq.replace("-", "") : ywrq;
        guidangMap.put("YWRQ", ywrq);
//        guidangMap.put("CJYS", String.valueOf(fileList.getCjys()));
        guidangMap.put("MLBH", fileList.getMlxh());
        guidangMap.put("MLMC", fileList.getMlmc());
        guidangMap.put("MLXH", fileList.getMlxh());
        guidangMap.put("WJID", String.valueOf(pageNo));
        guidangMap.put("WJLJ", fileList.getUrl());
        guidangMap.put("WJXH", String.valueOf(pageNo));
        guidangMap.put("FLAG", "0");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL_FILE WHERE YWLSH='" + yewuDetailDataDTO.getId() + "' AND YWLXDM='" + ywlxdm + "' AND WJLJ = '" + fileList.getUrl() + "'");
        if (BasicStringUtil.isNotNullString(id)) {
            guidangMap.put("ID", id);
            if (guidangTable.update(guidangMap)) {
                code = true;
                message = "更新YEWU_DETAIL_FILE表成功";
                log.info(message);
            } else {
                message = "更新表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_YEWU_DETAIL_FILE");
            guidangMap.put("ID", id);
            if (guidangTable.insert(guidangMap)) {
                code = true;
                message = "插入YEWU_DETAIL_FILE表成功";
                log.info(message);

            } else {
                message = "插入表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }
        return code;
    }

    private static boolean insertYewuDetail(String ywdl, KstbDetailDataDTO dataDTO, String ywlxdm, Map<String, String> nextMap) {
        boolean code = false;
        String message;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", dataDTO.getId());
        guidangMap.put("YWLXDM", ywlxdm);
        guidangMap.put("YWLXMC", dbTran.getFirstSQLFieldValue("SELECT BUSINESS_NAME FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+ywlxdm+"'"));
        guidangMap.put("YWDL", ywdl);
        String ywrq = dataDTO.getSqDate();
        ywrq = ywrq != null ? ywrq.replace("-", "") : BasicDateUtil.getCurrentDateString();
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("AJTM", nextMap.get("AJTM"));
        String jgdm = getJgdm(dataDTO.getGlb());
        String yhdm = getYhdm(dataDTO.getJbr());
        guidangMap.put("YWBLJGDM", BasicStringUtil.isNullString(jgdm) ? dataDTO.getGlb() : jgdm);
        guidangMap.put("YWCSJGDM", BasicStringUtil.isNullString(jgdm) ? dataDTO.getGlb() : jgdm);
        guidangMap.put("CZGYZH", BasicStringUtil.isNullString(yhdm) ? dataDTO.getJbr() : yhdm);
        guidangMap.put("BIANHAO", dataDTO.getBianhao());
        guidangMap.put("SQRNAME", dataDTO.getSqrName());
        guidangMap.put("GRXM", dataDTO.getSqrName());
        guidangMap.put("CARDTYPE", dataDTO.getCardType());
        guidangMap.put("CARDNUM", dataDTO.getCardNum());
        guidangMap.put("ZJHM", dataDTO.getCardNum());
        guidangMap.put("PHONENUM", dataDTO.getPhoneNum());
        guidangMap.put("PRIACCOUNT", dataDTO.getPriAccount());
        guidangMap.put("GRZH", dataDTO.getPriAccount());
        guidangMap.put("UNITNAME", dataDTO.getUnitName());
        guidangMap.put("DWMC", dataDTO.getUnitName());
        guidangMap.put("SQBLSX", dataDTO.getSqblsx());
        guidangMap.put("JCDZXNAME", dataDTO.getJcdzxName());
        guidangMap.put("CREATETIME", dataDTO.getCreateTime());
        guidangMap.put("GLBBLJG", dataDTO.getGlbBljg());
        guidangMap.put("SDZXBLJG", dataDTO.getSdzxBljg());
        guidangMap.put("THYY", dataDTO.getThyy());
        guidangMap.put("YWSTATUS", dataDTO.getYwStatus());
        guidangMap.put("SQDATE", dataDTO.getSqDate());
        guidangMap.put("EMAILZW", dataDTO.getEmailZw());
        guidangMap.put("EMAILZT", dataDTO.getEmailZt());
        guidangMap.put("YWCODE", dataDTO.getYwcode());
        guidangMap.put("IDCARDTYPE", dataDTO.getIdcardType());
        guidangMap.put("IDCARDNUMBER", dataDTO.getIdcardNumber());
        guidangMap.put("PHONENUMBER", dataDTO.getPhoneNumber());
        guidangMap.put("SDZXBH", dataDTO.getSdzxBh());
        guidangMap.put("SDZXZHXXRNAME", dataDTO.getSdzxZhxxrName());
        guidangMap.put("CQRNAME", dataDTO.getCqrName());
        guidangMap.put("CQRIDCARDTYPE", dataDTO.getCqrIdcardType());
        guidangMap.put("CQRIDCARDNUMBER", dataDTO.getCqrIdcardNumber());
        guidangMap.put("CQZBH", dataDTO.getCqzbh());
        guidangMap.put("GFHTBH", dataDTO.getGfhtbh());
        guidangMap.put("SJBH", dataDTO.getSjbh());
        guidangMap.put("XXCBLQH", dataDTO.getXxcblqh());
        guidangMap.put("GLBIANHAO", dataDTO.getGlBianhao());
        guidangMap.put("SDZXNAME", dataDTO.getSdzxName());
        guidangMap.put("HSDATE", dataDTO.getHsDate());
        guidangMap.put("CREATE_TIME", "sysdate");
        guidangMap.put("FLAG", "0");
        guidangMap.put("SIXING_FLAG", "0");

        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL WHERE YWLSH='" + dataDTO.getId() + "' AND YWLXDM='" + ywlxdm + "'");
        if (BasicStringUtil.isNotNullString(id)) {
            guidangMap.put("ID", id);
            if (guidangTable.update(guidangMap)) {
                code = true;
                message = "更新YEWU_DETAIL表成功";
                log.info(message);
            } else {
                message = "更新表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_YEWU_DETAIL");
            guidangMap.put("ID", id);

            if (guidangTable.insert(guidangMap)) {
                code = true;
                message = "插入YEWU_DETAIL表成功";
                log.info(message);
            } else {
                message = "插入表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }
        return code;
    }

    private static String getYhdm(String jbr) {
        return dbTran.getFirstSQLFieldValue("select NAME from users where USERNAME='" + jbr + "'");
    }

    private static String getJgdm(String glb) {
        return dbTran.getFirstSQLFieldValue("select CODE from basic_branch_info where NAME='" + glb + "'");
    }


}
