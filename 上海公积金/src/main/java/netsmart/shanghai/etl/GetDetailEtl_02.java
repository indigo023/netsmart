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
import netsmart.shanghai.dto.yewu.GJDetailDataDTO;
import netsmart.shanghai.dto.yewu.HSDetailDataDTO;
import netsmart.shanghai.dto.yewu.YewuDetailDTO;
import netsmart.shanghai.dto.yewu.YewuDetailDataDTO;
import netsmart.shanghai.util.HttpPostUtil;
import netsmart.shanghai.util.SM4Utils;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;
import systemconfig.systemConfigMgr;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

/**
 * 获取业务数据
 */
public class GetDetailEtl_02 implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(GetDetailEtl_02.class.getName());
    static boolean flag = false;
    static String err = "";

    public static void main(String[] args) {

        String DetailReqJson = "{\"ajtm\":\"商品房-二手房_余磊\",\"czgyzh\":\"huangjiaqian\",\"dkje\":1100000,\"dkqx\":312,\"dkzh\":\"009032024010902527084\",\"dwmc\":\"宁德时代（上海）智能科技有限公司\",\"dwzh\":\"890333530205\",\"fileList\":[{\"cjys\":2,\"mlbh\":\"SFZM\",\"mlmc\":\"身份证明\",\"mlxh\":1,\"wjxxList\":[{\"wjid\":101418104,\"wjlj\":\"2024/01/09/GDDQ/009032024010902527084/093423122be348076c4225895ca398d6ee344f.jpg\",\"wjxh\":1},{\"wjid\":101418105,\"wjlj\":\"2024/01/09/GDDQ/009032024010902527084/0934248207b757316742f9923a44193ab31c31.jpg\",\"wjxh\":2}]},{\"cjys\":5,\"mlbh\":\"RHZXCXSQS\",\"mlmc\":\"征信及其他授权材料\",\"mlxh\":2,\"wjxxList\":[{\"wjid\":101418080,\"wjlj\":\"2024/01/09/GDDQ/009032024010902527084/093409a941bce5fb914746b76154e729b1efb6.jpg\",\"wjxh\":1},{\"wjid\":101418084,\"wjlj\":\"2024/01/09/GDDQ/009032024010902527084/093410531aa5c569bc4e16a254842733490ae9.jpg\",\"wjxh\":2},{\"wjid\":101418086,\"wjlj\":\"2024/01/09/GDDQ/009032024010902527084/093411b936a9b914d249d6a7b2f43540bc69ca.jpg\",\"wjxh\":3},{\"wjid\":101418088,\"wjlj\":\"2024/01/09/GDDQ/009032024010902527084/093412d8a95f6c9ba94bcfb1a82aa32482be4d.jpg\",\"wjxh\":4},{\"wjid\":101418089,\"wjlj\":\"2024/01/09/GDDQ/009032024010902527084/0934147681f761a1474f33a156535e7502c40d.jpg\",\"wjxh\":5}]},{\"cjys\":1,\"mlbh\":\"FWZKXXCXJG\",\"mlmc\":\"房屋状况信息查询结果\",\"mlxh\":3,\"wjxxList\":[{\"wjid\":101565798,\"wjlj\":\"2024/01/15/GDDQ/009032024010902527084/11101282c4b59cfcb144b7906a3618a784575e.jpg\",\"wjxh\":1}]},{\"cjys\":1,\"mlbh\":\"ESFPGBG\",\"mlmc\":\"二手房评估报告\",\"mlxh\":4,\"wjxxList\":[{\"wjid\":101565824,\"wjlj\":\"2024/01/15/GDDQ/009032024010902527084/1110308fcf4486c7854d45a1154cab3b2afbc5.pdf\",\"wjxh\":1}]},{\"cjys\":1,\"mlbh\":\"GXZM\",\"mlmc\":\"关系证明\",\"mlxh\":5,\"wjxxList\":[{\"wjid\":101565846,\"wjlj\":\"2024/01/15/GDDQ/009032024010902527084/111059f2327664594d45a9b67e5f808fd124fa.pdf\",\"wjxh\":1}]},{\"cjys\":1,\"mlbh\":\"SKRCL\",\"mlmc\":\"收款人材料\",\"mlxh\":6,\"wjxxList\":[{\"wjid\":101565923,\"wjlj\":\"2024/01/15/GDDQ/009032024010902527084/111203f77e5207b7274f6a9d406eee6895d215.pdf\",\"wjxh\":1}]},{\"cjys\":1,\"mlbh\":\"QTDKSQCL\",\"mlmc\":\"其他贷款申请材料\",\"mlxh\":7,\"wjxxList\":[{\"wjid\":101565966,\"wjlj\":\"2024/01/15/GDDQ/009032024010902527084/11124015277cd7509e4774b744b148c5bac78c.pdf\",\"wjxh\":1}]},{\"cjys\":3,\"mlbh\":\"DKHTCL\",\"mlmc\":\"贷款合同材料\",\"mlxh\":8,\"wjxxList\":[{\"wjid\":101930229,\"wjlj\":\"2024/01/29/GDDQ/009032024010902527084/1659486c95b5d94f1e400baa12c8e80700a142.jpg\",\"wjxh\":1},{\"wjid\":101930236,\"wjlj\":\"2024/01/29/GDDQ/009032024010902527084/165957ee76d8080631412c99622199358605d8.jpg\",\"wjxh\":2},{\"wjid\":101930239,\"wjlj\":\"2024/01/29/GDDQ/009032024010902527084/170005daea2048232146eaa88bccec8159e0e5.jpg\",\"wjxh\":3}]},{\"cjys\":1,\"mlbh\":\"DYQZJCZFYJ\",\"mlmc\":\"抵押权证及产证复印件\",\"mlxh\":9,\"wjxxList\":[{\"wjid\":101930205,\"wjlj\":\"2024/01/29/GDDQ/009032024010902527084/165921ef7779c3cbce49c783fd5c824180fba4.jpg\",\"wjxh\":1}]}],\"grxm\":\"余磊\",\"grzh\":\"192312352205\",\"jkhtbh\":\"009032024010902527084\",\"sfbhgh\":\"0\",\"swtyhmc\":\"农业银行\",\"swtyhzhmc\":\"农业银行闵行支行个贷中心\",\"xmmc\":\"上海春城\",\"ywbljgdm\":\"034046\",\"ywlsh\":\"20240109GDDQ009032024010902527084\",\"ywlxdm\":\"GDSL00010201\",\"ywrq\":\"20240109\",\"yxxtywbh\":\"009032024010902527084\",\"zjhm\":\"411526198908271957\",\"zjlx\":\"01\"}\n";
        ObjectMapper detailDataMapper = new ObjectMapper();
        try {
            YewuDetailDataDTO hsDetailDataDTO = detailDataMapper.readValue(DetailReqJson, YewuDetailDataDTO.class);
            System.out.println("hsDetailDataDTO. = " + hsDetailDataDTO.getXmmc());

        } catch (IOException e) {
            e.printStackTrace();
        }

    }


    public int etlRun(EtlField etlField) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(GetDetailEtl_02.class.getName());
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, GetDetailEtl_02.class.getName());

        log.info("——————业务获取归档数据结果etl,启动!——————");
        String priKey = systemConfigMgr.getConfigString("ywxt.priKey");
//        String urlList = systemConfigMgr.getConfigString("ywxt.urlList");
        String tqUrlDetail = systemConfigMgr.getConfigString("ywxt.tq.urlDetail");
        String gdUrlDetail = systemConfigMgr.getConfigString("ywxt.gd.urlDetail");
        String gjUrlDetail = systemConfigMgr.getConfigString("ywxt.gj.urlDetail");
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
            sql = "SELECT * FROM YEWU_LIST WHERE FLAG = 0 AND YWLSH='" + ywlsh + "' AND YWDL !='KSTB' ORDER BY YWRQ,ID";
        } else {
            sql = "SELECT * FROM YEWU_LIST WHERE FLAG = 0 AND YWDL !='KSTB' ORDER BY YWRQ,ID";
        }
        log.info("开始处理提取数据sql1: " + sql);
        if (util.loadDbData(sql, 100)) {
            Map<String, String> nextMap;
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======业务获取归档数据结果etl——————手动停止!=======");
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
                String ywlxdm = nextMap.get("YWLXDM");
                String ywrq = nextMap.get("YWRQ");
                String ywdl = nextMap.get("YWDL");
                String urlDetail;

                if (ywdl.equals("GDDQ")) {
                    urlDetail = gdUrlDetail;
                } else if (ywdl.equals("TQGL")) {
                    urlDetail = tqUrlDetail;
                } else {
                    urlDetail = gjUrlDetail;
                }
                log.info("——————查询归档文件数据——————");
                Map<String, String> map2 = new HashMap<>();
                map2.put("ywlsh", ywlsh);
                map2.put("ywlxdm", ywlxdm);
                String data2 = BasicJsonUtil.getJsonFromMap(map2);
                log.info("请求参数 = " + data2);
                data2 = SM4Utils.encrypt(data2, priKey);
                log.info("加密后请求参数 = " + data2);
                String DetailReqJson = HttpPostUtil.sendPostGJ(urlDetail, data2);
                log.info("请求地址 = " + urlDetail);
                log.info("查询归档文件数据结果 = " + DetailReqJson.length());
                boolean tranFlag = false;

                if (!DetailReqJson.isEmpty()) {
                    ObjectMapper detailMapper = new ObjectMapper();
                    try {
                        YewuDetailDTO yewuDetailDTO = detailMapper.readValue(DetailReqJson, YewuDetailDTO.class);
                        if (!ObjectUtils.isEmpty(yewuDetailDTO)) {
                            if ("200".equals(yewuDetailDTO.getCode())) {
                                DetailReqJson = SM4Utils.decrypt(yewuDetailDTO.getData(), priKey);
                                HttpPostUtil.writeTxt(DetailReqJson, BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString() + "-" + ywlsh + ".txt"));
                                log.info("解密后data = " + DetailReqJson.length());
                                ObjectMapper detailDataMapper = new ObjectMapper();
                                if (ywdl.equals("GJGL")) {
                                    log.info("处理归集数据。。。");
                                    GJDetailDataDTO gjDetailDataDTO = detailDataMapper.readValue(DetailReqJson, GJDetailDataDTO.class);
                                    if (!ObjectUtils.isEmpty(gjDetailDataDTO)) {
                                        ywrq = gjDetailDataDTO.getYwrq() != null ? gjDetailDataDTO.getYwrq().replace("-", "") : ywrq;
                                        log.info("业务大类:  " + ywdl);
                                        gjDetailDataDTO.setYwlxdm(ywlxdm);
                                        if (dbTran.beginTran()) {
                                            log.info("开始事务");
                                            try {
                                                //插入档案元数据
                                                if (insertGJDetail(ywrq, ywdl, gjDetailDataDTO, nextMap, dbTran)) {
                                                    List<GJDetailDataDTO.FileList> fileLists = gjDetailDataDTO.getFileList();
                                                    tranFlag = true;
                                                    if (!ObjectUtils.isEmpty(fileLists)) {
                                                        outerLoop:
                                                        for (GJDetailDataDTO.FileList fileList : fileLists) {
                                                            List<GJDetailDataDTO.FileList.WjxxList> wjxxLists = fileList.getWjxxList();
                                                            if (!ObjectUtils.isEmpty(wjxxLists)) {
                                                                for (GJDetailDataDTO.FileList.WjxxList wjxxList : wjxxLists) {
                                                                    //插入档案文件数据
                                                                    if (!insertGJDetailFile(ywrq, ywdl, gjDetailDataDTO, fileList, wjxxList, nextMap, dbTran)) {
                                                                        tranFlag = false;
                                                                        break outerLoop;
                                                                    }
                                                                }
                                                            } else {
                                                                log.error("文件数据列表为空");
                                                            }
                                                        }
                                                    } else {
                                                        log.error("档案目录数据列表为空");
                                                    }

                                                }
                                            } catch (Exception e) {
                                                tranFlag = false;
                                                err = "档案数据处理异常" + e.getMessage();
                                                log.error(err);
                                            }
                                            KstbDetail_02.commitOrRollbackTran(nextMap, tranFlag, dbTran, log);
                                        } else {
                                            log.error("事务开启失败   :" + dbTran.getMessage());
                                        }


                                    } else {
                                        err="结构数据转换失败，错误信息 = " + yewuDetailDTO.getMessage();
                                        log.error(err);
                                    }
                                } else if (ywdl.equals("HSGL")) {
                                    log.info("处理核算数据。。。");
                                    HSDetailDataDTO hsDetailDataDTO = detailDataMapper.readValue(DetailReqJson, HSDetailDataDTO.class);
                                    if (!ObjectUtils.isEmpty(hsDetailDataDTO)) {
                                        ywrq = hsDetailDataDTO.getYwrq() != null ? hsDetailDataDTO.getYwrq().replace("-", "") : ywrq;
                                        log.info("业务大类:  " + ywdl);
                                        hsDetailDataDTO.setYwlxdm(ywlxdm);
                                        if (dbTran.beginTran()) {
                                            log.info("开始事务");
                                            try {
                                                //插入档案元数据
                                                if (insertHSDetail(ywrq, ywdl, hsDetailDataDTO, nextMap, dbTran)) {
                                                    tranFlag = true;
                                                }

                                                if (tranFlag) {
                                                    List<HSDetailDataDTO.DzxxList> dzxxLists = new ArrayList<>();
                                                    try {
                                                        dzxxLists = hsDetailDataDTO.getDzxxList();
                                                    } catch (Exception e) {
                                                        log.error("没有核算动账信息固化数据");
                                                    }
                                                    if (!ObjectUtils.isEmpty(dzxxLists)) {
                                                        if (!insertHSDetailxxGh(ywrq, ywdl, hsDetailDataDTO, "DZXX", dbTran, nextMap)) {
                                                            tranFlag = false;
                                                        }
                                                        if (tranFlag) {
                                                            int i = 0;
                                                            for (HSDetailDataDTO.DzxxList dzxxList : dzxxLists) {
                                                                i++;
                                                                if (!insertDZXXFloatData(hsDetailDataDTO, dzxxList, dbTran, nextMap, i)) {
                                                                    tranFlag = false;
                                                                    break;
                                                                }
                                                            }
                                                        }

                                                    } else {
                                                        log.error("档案核算动账信息固化数据为空");
                                                    }


                                                    List<HSDetailDataDTO.JzpzList> jzpzLists = new ArrayList<>();
                                                    try {
                                                        jzpzLists = hsDetailDataDTO.getJzpzList();
                                                    } catch (Exception e) {
                                                        log.error("没有核算记账凭证固化数据");
                                                    }
                                                    if (!ObjectUtils.isEmpty(jzpzLists)) {
                                                        if (!insertHSDetailxxGh(ywrq, ywdl, hsDetailDataDTO, "JZPZ", dbTran, nextMap)) {
                                                            tranFlag = false;
                                                        }
                                                        if (tranFlag) {
                                                            int i = 0;
                                                            for (HSDetailDataDTO.JzpzList jzpzList : jzpzLists) {
                                                                i++;
                                                                if (!insertHS001List01(jzpzList, dbTran, nextMap, i)) {
                                                                    tranFlag = false;
                                                                    break;
                                                                }
                                                            }
                                                        }

                                                    } else {
                                                        log.error("档案核算记账凭证固化数据为空");
                                                    }
                                                }

                                            } catch (Exception e) {
                                                tranFlag = false;
                                                err = "档案数据处理异常" + e.getMessage();
                                                log.error(err);
                                            }
                                            KstbDetail_02.commitOrRollbackTran(nextMap, tranFlag, dbTran, log);
                                        } else {
                                            log.error("事务开启失败   :" + dbTran.getMessage());
                                        }

                                    } else {
                                        err = "结构数据转换失败，错误信息 = " + yewuDetailDTO.getMessage();
                                        log.error(err);
                                    }

                                } else {
                                    YewuDetailDataDTO yewuDetailDataDTO = detailDataMapper.readValue(DetailReqJson, YewuDetailDataDTO.class);
                                    if (!ObjectUtils.isEmpty(yewuDetailDataDTO)) {
                                        log.info("业务大类:  " + ywdl);
                                        ywrq = yewuDetailDataDTO.getYwrq() != null ? yewuDetailDataDTO.getYwrq().replace("-", "") : ywrq;
                                        yewuDetailDataDTO.setYwlxdm(ywlxdm);
                                        if (dbTran.beginTran()) {
                                            log.info("开始事务");
                                            try {
                                                if (insertYewuDetail(ywrq, ywdl, yewuDetailDataDTO, nextMap, dbTran)) {
                                                    List<YewuDetailDataDTO.FileList> fileLists = yewuDetailDataDTO.getFileList();
                                                    tranFlag = true;

                                                    if (!ObjectUtils.isEmpty(fileLists)) {
                                                        outerLoop:
                                                        for (YewuDetailDataDTO.FileList fileList : fileLists) {
                                                            List<YewuDetailDataDTO.FileList.WjxxList> wjxxLists = fileList.getWjxxList();
                                                            if (!ObjectUtils.isEmpty(wjxxLists)) {
                                                                for (YewuDetailDataDTO.FileList.WjxxList wjxxList : wjxxLists) {
                                                                    if (!insertDetailFile(ywrq, ywdl, yewuDetailDataDTO, fileList, wjxxList, nextMap, dbTran)) {
                                                                        tranFlag = false;
                                                                        break outerLoop;
                                                                    }
                                                                }
                                                            } else {
                                                                log.error("文件数据列表为空");
                                                            }
                                                        }
                                                    } else {
                                                        log.error("档案目录数据列表为空");
                                                    }
                                                    if (!ywdl.equals("DHGL")) {
                                                        if (tranFlag) {
                                                            List<YewuDetailDataDTO.Gdysj.LcxxList> lcxxLists = new ArrayList<>();
                                                            try {
                                                                lcxxLists = yewuDetailDataDTO.getGdysj().getLcxxList();
                                                            } catch (Exception e) {
                                                                log.error("没有流程信息数据");
                                                            }
                                                            if (!ObjectUtils.isEmpty(lcxxLists)) {
                                                                int i = 0;
                                                                for (YewuDetailDataDTO.Gdysj.LcxxList lcxxList : lcxxLists) {
                                                                    i++;
                                                                    if (!insertDetailLCXX(ywrq, ywdl, yewuDetailDataDTO, lcxxList, i, dbTran)) {
                                                                        tranFlag = false;
                                                                        break;
                                                                    }
                                                                }
                                                            } else {
                                                                log.error("档案流程信息数据为空");
                                                            }
                                                        }


                                                        if (tranFlag) {
                                                            List<YewuDetailDataDTO.XxghList> xxghLists = new ArrayList<>();
                                                            try {
                                                                xxghLists = yewuDetailDataDTO.getXxghList();
                                                            } catch (Exception e) {
                                                                log.error("没有信息固化数据");
                                                            }
                                                            if (!ObjectUtils.isEmpty(xxghLists)) {
                                                                int i = 0;
                                                                for (YewuDetailDataDTO.XxghList xxghList : xxghLists) {
                                                                    i++;
                                                                    if (!insertDetailxxGh(ywrq, ywdl, yewuDetailDataDTO, xxghList, i, dbTran, nextMap)) {
                                                                        tranFlag = false;
                                                                        break;
                                                                    }
                                                                }
                                                            } else {
                                                                log.error("档案信息固化数据为空");
                                                            }
                                                        }
                                                    }
                                                }
                                            } catch (Exception e) {
                                                tranFlag = false;
                                                err = "档案数据处理异常" + e.getMessage();
                                                log.error(err);
                                            }
                                            KstbDetail_02.commitOrRollbackTran(nextMap, tranFlag, dbTran, log);
                                        } else {
                                            log.error("事务开启失败   :" + dbTran.getMessage());
                                        }


                                    } else {
                                        err = "结构数据转换失败，错误信息 = " + yewuDetailDTO.getMessage();
                                        log.error(err);
                                    }
                                }


                            } else {
                                err = "请求失败，错误信息 = " + yewuDetailDTO.getMessage();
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


    private static boolean insertDZXXFloatData(HSDetailDataDTO hsDetailDataDTO, HSDetailDataDTO.DzxxList dzxxList, DBExecuteTranMgr dbTran, Map<String, String> nextMap, int i) {

        boolean code = false;
        String message;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "HS_002");
        guidangTable.setShowMessageFlag(true);
        if (!ObjectUtils.isEmpty(dzxxList)) {
            Map<String, String> HS001Map = new TreeMap<>();
            HS001Map.put("YWLSH", nextMap.get("YWLSH"));
            HS001Map.put("YWLXDM", nextMap.get("YWLXDM"));
            HS001Map.put("DATA_01", hsDetailDataDTO.getBusinessNo());
            HS001Map.put("DATA_02", hsDetailDataDTO.getBusinessSource());
            HS001Map.put("DATA_03", dzxxList.getYhzhhm());
            HS001Map.put("DATA_04", hsDetailDataDTO.getYwrq());
            HS001Map.put("DATA_05", dzxxList.getJydm());
            HS001Map.put("DATA_06", dzxxList.getSkzhhm());
            HS001Map.put("DATA_07", dzxxList.getSkzhmc());
            HS001Map.put("DATA_08", dzxxList.getZhaiyao());
            HS001Map.put("DATA_09", dzxxList.getYhjslsh());
            HS001Map.put("DATA_10", String.valueOf(dzxxList.getFse()));
            HS001Map.put("DATA_11", dzxxList.getRemark());
            HS001Map.put("XH", String.valueOf(i));
            id = dbTran.getFirstSQLFieldValue("SELECT ID FROM HS_002 WHERE YWLSH='" + nextMap.get("YWLSH") + "' AND YWLXDM='" + nextMap.get("YWLXDM") + "' AND XH ='" + i + "'");
            if (BasicStringUtil.isNotNullString(id)) {
                HS001Map.put("ID", id);
                if (guidangTable.update(HS001Map)) {
                    code = true;
                    message = "更新HS_002表成功";
                    log.info(message);
                } else {
                    message = "更新表失败,sql:" + guidangTable.getRunSql();
                    log.error(message);
                }
            } else {
                id = dbTran.getSequence("S_HS_002");
                HS001Map.put("ID", id);

                if (guidangTable.insert(HS001Map)) {

                    code = true;
                    message = "插入HS_002表成功";
                    log.info(message);
                } else {
                    message = "插入表失败,sql:" + guidangTable.getRunSql();
                    log.error(message);
                }
            }

        } else {
            message = "HS_002模板信息固化数据为空！";
            log.info(message);
        }


        return code;
    }

    private static boolean insertHS001List01(HSDetailDataDTO.JzpzList jzpzList, DBExecuteTranMgr dbTran, Map<String, String> nextMap, int i) {

        boolean code = false;
        String message;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "HS_001_LIST01");
        guidangTable.setShowMessageFlag(true);
        List<HSDetailDataDTO.JzpzList.FzpzList> fzpzLists = new ArrayList<>();
        Map<String, String> HS001Map = new TreeMap<>();
        try {
            fzpzLists = jzpzList.getFzpzList();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!ObjectUtils.isEmpty(jzpzList)) {
            HS001Map.put("YWLSH", nextMap.get("YWLSH"));
            HS001Map.put("YWLXDM", nextMap.get("YWLXDM"));
            HS001Map.put("HSDW", jzpzList.getHsdw());
            HS001Map.put("YWLX", jzpzList.getYwlx());
            HS001Map.put("JZPZH", jzpzList.getJzpzh());
            HS001Map.put("KMBH", jzpzList.getKmbh());
            HS001Map.put("DATA_01", jzpzList.getZhaiyao());
            HS001Map.put("DATA_02", jzpzList.getKmbh());
            HS001Map.put("DATA_03", jzpzList.getKmmc());
            HS001Map.put("DATA_04", String.valueOf(jzpzList.getJffse()));
            HS001Map.put("DATA_05", String.valueOf(jzpzList.getDffse()));
            HS001Map.put("DATA_10", jzpzList.getId());
            HS001Map.put("XH", jzpzList.getFlxh());
            id = dbTran.getFirstSQLFieldValue("SELECT ID FROM HS_001_LIST01 WHERE YWLSH='" + nextMap.get("YWLSH") + "' AND YWLXDM='" + nextMap.get("YWLXDM") + "' AND JZPZH='" + jzpzList.getJzpzh() + "' AND DATA_10 ='" + jzpzList.getId() + "'");
            if (BasicStringUtil.isNotNullString(id)) {
                HS001Map.put("ID", id);
                if (guidangTable.update(HS001Map)) {
                    code = true;
                    message = "更新HS_001_LIST01表成功";
                    log.info(message);
                } else {
                    message = "更新表失败,sql:" + guidangTable.getRunSql();
                    log.error(message);
                }
            } else {
                id = dbTran.getSequence("S_HS_001_LIST01");
                HS001Map.put("ID", id);

                if (guidangTable.insert(HS001Map)) {
                    code = true;
                    message = "插入HS_001_LIST01表成功";
                    log.info(message);
                } else {
                    message = "插入表失败,sql:" + guidangTable.getRunSql();
                    log.error(message);
                }
            }

        } else {
            message = "HS_001_LIST01模板信息固化数据为空！";
            log.info(message);
        }


        if (code) {
            i = 0;
            if (!ObjectUtils.isEmpty(fzpzLists)) {
                for (HSDetailDataDTO.JzpzList.FzpzList fzpzList : fzpzLists) {
                    if (!ObjectUtils.isEmpty(fzpzList)) {
                        i++;
                        if (!insertHS001List02(fzpzList, i, HS001Map, dbTran)) {
                            code = false;
                        }
                    }
                }
            }

        }

        return code;
    }

    private static boolean insertHS001List02(HSDetailDataDTO.JzpzList.FzpzList fzpzList, int i, Map<String, String> HS001Map, DBExecuteTranMgr dbTran) {

        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "HS_001_LIST02");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("MAIN_ID", HS001Map.get("ID"));
        guidangMap.put("JZPZH", HS001Map.get("JZPZH"));
        guidangMap.put("KMBH", HS001Map.get("KMBH"));
        guidangMap.put("XH", fzpzList.getFlxh());
        guidangMap.put("YWLSH", HS001Map.get("YWLSH"));
        guidangMap.put("YWLXDM", HS001Map.get("YWLXDM"));
        guidangMap.put("DATA_01", HS001Map.get("KMBH"));
        guidangMap.put("DATA_02", fzpzList.getHslx());
        guidangMap.put("DATA_03", fzpzList.getHslxmc());
        guidangMap.put("DATA_04", fzpzList.getHsxmbm());
        guidangMap.put("DATA_05", fzpzList.getHsxmmc());
        guidangMap.put("DATA_06", String.valueOf(fzpzList.getJffse()));
        guidangMap.put("DATA_07", String.valueOf(fzpzList.getDffse()));
        guidangMap.put("DATA_08", fzpzList.getUuid());
        guidangMap.put("DATA_10", fzpzList.getId());
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM HS_001_LIST02 WHERE MAIN_ID='" + HS001Map.get("ID") + "' AND XH='" + fzpzList.getFlxh() + "' AND DATA_10 = '" + fzpzList.getId() + "'");
        String message;
        if (BasicStringUtil.isNotNullString(id)) {
            guidangMap.put("ID", id);
            if (guidangTable.update(guidangMap)) {
                code = true;
                message = "更新HS_001_LIST02表成功";
                log.info(message);
            } else {
                message = "更新HS_001_LIST02表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_HS_001_LIST02");
            guidangMap.put("ID", id);
            if (guidangTable.insert(guidangMap)) {
                code = true;
                message = "插入HS_001_LIST02表成功";
                log.info(message);
            } else {
                message = "插入HS_001_LIST02表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }
        return code;

    }


    private boolean insertDetailFile(String ywrq, String ywdl, YewuDetailDataDTO yewuDetailDataDTO, YewuDetailDataDTO.FileList fileList, YewuDetailDataDTO.FileList.WjxxList wjxxList, Map<String, String> nextMap, DBExecuteTranMgr dbTran) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL_FILE");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", yewuDetailDataDTO.getYwlsh());
        guidangMap.put("YWLXDM", yewuDetailDataDTO.getYwlxdm());
        guidangMap.put("YWDL", ywdl);
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("CJYS", String.valueOf(fileList.getCjys()));
        guidangMap.put("MLBH", fileList.getMlbh());
        guidangMap.put("MLMC", fileList.getMlmc());
        guidangMap.put("MLXH", String.valueOf(fileList.getMlxh()));
        guidangMap.put("WJID", String.valueOf(wjxxList.getWjid()));
        guidangMap.put("WJLJ", wjxxList.getWjlj());
        guidangMap.put("WJXH", String.valueOf(wjxxList.getWjxh()));
        guidangMap.put("FLAG", "0");
        guidangMap.put("CREATE_TIME", "sysdate");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL_FILE WHERE YWLSH='" + yewuDetailDataDTO.getYwlsh() + "' AND YWLXDM='" + yewuDetailDataDTO.getYwlxdm() + "' AND WJID = '" + wjxxList.getWjid() + "'");
        String message;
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

    private boolean insertGJDetailFile(String ywrq, String ywdl, GJDetailDataDTO yewuDetailDataDTO, GJDetailDataDTO.FileList fileList, GJDetailDataDTO.FileList.WjxxList wjxxList, Map<String, String> nextMap, DBExecuteTranMgr dbTran) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL_FILE");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", yewuDetailDataDTO.getYwlsh());
        guidangMap.put("YWLXDM", yewuDetailDataDTO.getYwlxdm());
        guidangMap.put("YWDL", ywdl);
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("CJYS", String.valueOf(fileList.getCjys()));
        guidangMap.put("MLBH", fileList.getMlbh());
        guidangMap.put("MLMC", fileList.getMlmc());
        guidangMap.put("MLXH", String.valueOf(fileList.getMlxh()));
        guidangMap.put("WJID", String.valueOf(wjxxList.getWjid()));
        guidangMap.put("WJLJ", wjxxList.getWjlj());
        guidangMap.put("WJXH", String.valueOf(wjxxList.getWjxh()));
        guidangMap.put("FLAG", "0");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL_FILE WHERE YWLSH='" + yewuDetailDataDTO.getYwlsh() + "' AND YWLXDM='" + yewuDetailDataDTO.getYwlxdm() + "' AND WJID = '" + wjxxList.getWjid() + "'");
        String message;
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


    private boolean insertYewuDetail(String ywrq, String ywdl, YewuDetailDataDTO dataDTO, Map<String, String> nextMap, DBExecuteTranMgr dbTran) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL");
        guidangTable.setShowMessageFlag(true);
        YewuDetailDataDTO.Gdysj.Gdsxjbxx gdsxjbxx = new YewuDetailDataDTO.Gdysj.Gdsxjbxx();
        try {
            gdsxjbxx = dataDTO.getGdysj().getGdsxjbxx();
        } catch (Exception e) {
            log.error("没有归档事项基本信息数据");
        }
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", dataDTO.getYwlsh());
        guidangMap.put("YWLXDM", dataDTO.getYwlxdm());
        guidangMap.put("YWLXMC", dbTran.getFirstSQLFieldValue("SELECT BUSINESS_NAME FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+dataDTO.getYwlxdm()+"'"));
        guidangMap.put("YWDL", ywdl);
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("SHRQ", dataDTO.getShrq());
        guidangMap.put("AJTM", dataDTO.getAjtm());
        guidangMap.put("BUSINESSNO", dataDTO.getBusinessNo());
        guidangMap.put("YWBLJGDM", dataDTO.getYwbljgdm());
        guidangMap.put("YWCSJGDM", dataDTO.getYwbljgdm());
        guidangMap.put("CZGYZH", dataDTO.getCzgyzh());
        guidangMap.put("BLQD", dataDTO.getBlqd());
        guidangMap.put("DWMC", dataDTO.getDwmc());
        guidangMap.put("DWZH", dataDTO.getDwzh());
        guidangMap.put("GRXM", dataDTO.getGrxm());
        guidangMap.put("GRZH", dataDTO.getGrzh());
        guidangMap.put("TQJE", dataDTO.getTqje());
        guidangMap.put("JCJE", dataDTO.getJcje());
        guidangMap.put("DKJE", dataDTO.getDkje());
        guidangMap.put("DKQX", dataDTO.getDkqx());
        guidangMap.put("XMMC", dataDTO.getXmmc());
        guidangMap.put("DKZH", dataDTO.getDkzh());
        guidangMap.put("JKHTBH", dataDTO.getJkhtbh());
        guidangMap.put("SWTYHMC", dataDTO.getSwtyhmc());
        guidangMap.put("SWTYHZHMC", dataDTO.getSwtyhzhmc());
        guidangMap.put("ZJHM", dataDTO.getZjhm());
        guidangMap.put("ZJLX", dataDTO.getZjlx());
        guidangMap.put("GDSXLX", gdsxjbxx.getItemType());
        guidangMap.put("GDSXBM", gdsxjbxx.getItemCode());
        guidangMap.put("GDSXTYSPBM", gdsxjbxx.getApplyNumber());
        guidangMap.put("GDSXMC", gdsxjbxx.getItemName());
        guidangMap.put("GDSXBLDXLX", gdsxjbxx.getTargetType());
        guidangMap.put("GDSXBLDXMC", gdsxjbxx.getTargetName());
        guidangMap.put("GDSXBLDXZJLX", gdsxjbxx.getTargetLicenseType());
        guidangMap.put("GDSXBLDXBH", gdsxjbxx.getTargetLicenseNumber());
        guidangMap.put("GDSXSQJBRID", gdsxjbxx.getUserId());
        guidangMap.put("GDSXSQJBRXM", gdsxjbxx.getUserName());
        guidangMap.put("GDSXSQJBRZJLX", gdsxjbxx.getLicenseType());
        guidangMap.put("GDSXSQJBRZJBH", gdsxjbxx.getLicenseNumber());
        guidangMap.put("GDSXSQJBRSJH", gdsxjbxx.getMobileNumber());
        guidangMap.put("GDSXSQSJ", gdsxjbxx.getApplyTime());
        guidangMap.put("GDSXSLSJ", gdsxjbxx.getReceiveTime());
        guidangMap.put("GDSXBLBMBH", gdsxjbxx.getOperateDepartmentCode());
        guidangMap.put("GDSXBLBMMC", gdsxjbxx.getOperateDepartmentName());
        guidangMap.put("GDSXBLRBH", gdsxjbxx.getOperateuserId());
        guidangMap.put("GDSXBLRXM", gdsxjbxx.getOperateUsername());
        guidangMap.put("GDSXBLJG", gdsxjbxx.getResult());
        guidangMap.put("GDSXBJSJ", gdsxjbxx.getEndTime());
        guidangMap.put("CREATE_TIME", "sysdate");
        guidangMap.put("FLAG", "0");
        guidangMap.put("SIXING_FLAG", "0");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL WHERE YWLSH='" + dataDTO.getYwlsh() + "' AND YWLXDM='" + dataDTO.getYwlxdm() + "'");
        String message;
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

    private boolean insertGJDetail(String ywrq, String ywdl, GJDetailDataDTO dataDTO, Map<String, String> nextMap, DBExecuteTranMgr dbTran) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL");
        guidangTable.setShowMessageFlag(true);

        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", dataDTO.getYwlsh());
        guidangMap.put("YWLXDM", dataDTO.getYwlxdm());
        guidangMap.put("YWLXMC", dbTran.getFirstSQLFieldValue("SELECT BUSINESS_NAME FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+dataDTO.getYwlxdm()+"'"));
        guidangMap.put("YWDL", ywdl);
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("SHRQ", dataDTO.getShrq());
        guidangMap.put("AJTM", dataDTO.getAjtm());
        guidangMap.put("YWBLJGDM", dataDTO.getYwbljgdm());
        guidangMap.put("YWCSJGDM", dataDTO.getYwbljgdm());
        guidangMap.put("CZGYZH", dataDTO.getCzgyzh());
        guidangMap.put("YHHBDM", dataDTO.getYhhbdm());
        guidangMap.put("DWMC", dataDTO.getDwmc());
        guidangMap.put("DWZH", dataDTO.getDwzh());
        guidangMap.put("GRZH", dataDTO.getGrzh());
        guidangMap.put("JCJE", dataDTO.getJcje());
        guidangMap.put("ZJHM", dataDTO.getZjhm());
        guidangMap.put("BLQD", dataDTO.getBlqd());
        guidangMap.put("ZZJGDM", dataDTO.getZzjgdm());
        guidangMap.put("GRXM", dataDTO.getGrxm());
        guidangMap.put("CREATE_TIME", "sysdate");
        guidangMap.put("FLAG", "0");
        guidangMap.put("SIXING_FLAG", "0");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL WHERE YWLSH='" + dataDTO.getYwlsh() + "' AND YWLXDM='" + dataDTO.getYwlxdm() + "'");
        String message;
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

    private boolean insertHSDetail(String ywrq, String ywdl, HSDetailDataDTO dataDTO, Map<String, String> nextMap, DBExecuteTranMgr dbTran) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", dataDTO.getYwlsh());
        guidangMap.put("YWLXDM", dataDTO.getYwlxdm());
        guidangMap.put("YWLXMC", dbTran.getFirstSQLFieldValue("SELECT BUSINESS_NAME FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+dataDTO.getYwlxdm()+"'"));
        guidangMap.put("YWDL", ywdl);
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("AJTM", dataDTO.getAjtm());
        guidangMap.put("YWBLJGDM", dataDTO.getYwbljgdm());
        guidangMap.put("YWCSJGDM", dataDTO.getYwbljgdm());
        guidangMap.put("CZGYZH", dataDTO.getCzgyzh());
        guidangMap.put("GRXM", dataDTO.getAjtm());
        guidangMap.put("SKZHMC", dataDTO.getSkzhmc());
        guidangMap.put("JKLX", dataDTO.getJklx());
        guidangMap.put("BUSINESSSOURCE", dataDTO.getBusinessSource());
        guidangMap.put("BUSINESSNO", dataDTO.getBusinessNo());
        guidangMap.put("CREATE_TIME", "sysdate");
        guidangMap.put("FLAG", "0");
        guidangMap.put("SIXING_FLAG", "0");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL WHERE YWLSH='" + dataDTO.getYwlsh() + "' AND YWLXDM='" + dataDTO.getYwlxdm() + "'");
        String message;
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

    private boolean insertDetailLCXX(String ywrq, String ywdl, YewuDetailDataDTO yewuDetailDataDTO, YewuDetailDataDTO.Gdysj.LcxxList lcxxList, int lcxxOrder, DBExecuteTranMgr dbTran) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL_LCXX");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("YWLSH", yewuDetailDataDTO.getYwlsh());
        guidangMap.put("YWLXDM", yewuDetailDataDTO.getYwlxdm());
        guidangMap.put("YWDL", ywdl);
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("LCID", String.valueOf(lcxxOrder));
        guidangMap.put("HJMC", lcxxList.getNodeName());
        guidangMap.put("CLYJ", lcxxList.getSuggestion());
        guidangMap.put("CZBMBH", lcxxList.getOperationdepartmentCode());
        guidangMap.put("CZBMMC", lcxxList.getOperationdepartmentName());
        guidangMap.put("JBRYHXM", lcxxList.getOperationUserName());
        guidangMap.put("JBRYHBH", lcxxList.getOperationUserId());
        guidangMap.put("CLSJ", lcxxList.getOperationTime());
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL_LCXX WHERE YWLSH='" + yewuDetailDataDTO.getYwlsh() + "' AND YWLXDM='" + yewuDetailDataDTO.getYwlxdm() + "' AND HJMC = '" + lcxxList.getNodeName() + "' AND LCID = '" + lcxxOrder + "'");
        String message;
        if (BasicStringUtil.isNotNullString(id)) {
            guidangMap.put("ID", id);
            if (guidangTable.update(guidangMap)) {
                code = true;
                message = "更新YEWU_DETAIL_LCXX表成功";
                log.info(message);
            } else {
                message = "更新表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_YEWU_DETAIL_LCXX");
            guidangMap.put("ID", id);
            if (guidangTable.insert(guidangMap)) {


                code = true;
                message = "插入YEWU_DETAIL_LCXX表成功";
                log.info(message);
            } else {
                message = "插入表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }

        return code;
    }

    private boolean insertDetailxxGh(String ywrq, String ywdl, YewuDetailDataDTO yewuDetailDataDTO, YewuDetailDataDTO.XxghList lcxxList, int xxghOrder, DBExecuteTranMgr dbTran, Map<String, String> nextMap) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL_XXGH");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", yewuDetailDataDTO.getYwlsh());
        guidangMap.put("YWLXDM", yewuDetailDataDTO.getYwlxdm());
        guidangMap.put("GHLXDM", lcxxList.getXxghsjlxdm());
        guidangMap.put("YWDL", ywdl);
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("XH", String.valueOf(xxghOrder));
        guidangMap.put("FLAG", "0");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL_XXGH WHERE YWLSH='" + yewuDetailDataDTO.getYwlsh() + "' AND YWLXDM='" + yewuDetailDataDTO.getYwlxdm() + "' AND GHLXDM = '" + lcxxList.getXxghsjlxdm() + "' AND XH = '" + xxghOrder + "'");
        String message;
        if (BasicStringUtil.isNotNullString(id)) {
            guidangMap.put("ID", id);
            if (guidangTable.update(guidangMap)) {
                code = true;
                message = "更新YEWU_DETAIL_XXGH表成功";
                log.info(message);
            } else {
                message = "更新表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_YEWU_DETAIL_XXGH");
            guidangMap.put("ID", id);
            if (guidangTable.insert(guidangMap)) {


                code = true;
                message = "插入YEWU_DETAIL_XXGH表成功";
                log.info(message);
            } else {
                message = "插入表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }

        return code;
    }


    private boolean insertHSDetailxxGh(String ywrq, String ywdl, HSDetailDataDTO yewuDetailDataDTO, String GHLXDM, DBExecuteTranMgr dbTran, Map<String, String> nextMap) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "YEWU_DETAIL_XXGH");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("LIST_ID", nextMap.get("ID"));
        guidangMap.put("YWLSH", yewuDetailDataDTO.getYwlsh());
        guidangMap.put("YWLXDM", yewuDetailDataDTO.getYwlxdm());
        guidangMap.put("GHLXDM", GHLXDM);
        guidangMap.put("YWDL", ywdl);
        guidangMap.put("YWRQ", ywrq);
        guidangMap.put("XH", "1");
        guidangMap.put("FLAG", "1");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_DETAIL_XXGH WHERE YWLSH='" + yewuDetailDataDTO.getYwlsh() + "' AND YWLXDM='" + yewuDetailDataDTO.getYwlxdm() + "' AND GHLXDM = '" + GHLXDM + "'");
        String message;
        if (BasicStringUtil.isNotNullString(id)) {
            guidangMap.put("ID", id);
            if (guidangTable.update(guidangMap)) {
                code = true;
                message = "更新YEWU_DETAIL_XXGH表成功";
                log.info(message);
            } else {
                message = "更新表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_YEWU_DETAIL_XXGH");
            guidangMap.put("ID", id);
            if (guidangTable.insert(guidangMap)) {

                code = true;
                message = "插入YEWU_DETAIL_XXGH表成功";
                log.info(message);
            } else {
                message = "插入表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }

        return code;
    }

    public static String sendEncodePost(String Url, String data) {
        String res = "";
        try {
            // 创建URL对象
            URL url = new URL(Url);
            // 创建HttpURLConnection对象
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            // 设置请求方法为POST
            connection.setRequestMethod("POST");
            // 设置请求头
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "");

            // 启用输出流和输入流
            connection.setDoOutput(true);
            connection.setDoInput(true);
            // 构建请求体参数
            // 将请求体参数写入连接
            OutputStream outputStream = connection.getOutputStream();
            outputStream.write(data.getBytes());
            outputStream.flush();
            outputStream.close();
            // 发送请求并获取响应
            int responseCode = connection.getResponseCode();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            // 打印响应结果
            System.out.println("Response Code: " + responseCode);
            System.out.println("Response Body: " + response);
            res = response.toString();
            // 关闭连接
            connection.disconnect();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return res;
    }

}
