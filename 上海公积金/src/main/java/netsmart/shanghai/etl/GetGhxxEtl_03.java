package netsmart.shanghai.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.DBTableField;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.dto.yewu.YewuListDTO;
import netsmart.shanghai.dto.yewu.xxgh.DA002;
import netsmart.shanghai.dto.yewu.xxgh.DA003;
import netsmart.shanghai.util.HttpPostUtil;
import netsmart.shanghai.util.SM4Utils;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;
import systemconfig.systemConfigMgr;

import java.util.*;

/**
 * 获取固化数据
 */
public class GetGhxxEtl_03 implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(GetGhxxEtl_03.class.getName());

    public static void main(String[] args) {
        StringBuilder builder = new StringBuilder();
        builder.append("123656544aaabcc");
        System.out.println("builder = " + builder);
        builder.deleteCharAt(builder.length() - 1);
        System.out.println("builder = " + builder);
        builder.delete(builder.length() - 1, builder.length());
        System.out.println("builder = " + builder);


        List<String> list = null;
        for (String s : list) {
            System.out.println("s = " + s);
        }

    }

    @Override
    public int etlRun(EtlField etlField) {
        log.info("——————业务获取固化数据清单,启动!——————");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(GetGhxxEtl_03.class.getName());
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, GetGhxxEtl_03.class.getName());
        String priKey = systemConfigMgr.getConfigString("ywxt.priKey");//1234567890abcdef
        String ghxxList = systemConfigMgr.getConfigString("ywxt.ghxxList");//http://101.102.37.134:7005/tqgl2023/api/archive/getGhxx

        String ywlsh = "";
        String ywlxdm = "";
        String xxghsjlxdm = "";
//        String code = "0";
//        String message = "";
//        String ywrq = BasicDateUtil.getCurrentDateString();
//        String ywdl = "";
        String etlDesc = etlField.getEtlRunDesc();
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("业务对接测试etl运行备注信息===" + etlDesc);

            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);

            if (!ObjectUtils.isEmpty(paramMap)) {
                ywlsh = paramMap.get("ywlsh");
                ywlxdm = paramMap.get("ywlxdm");
                xxghsjlxdm = paramMap.get("xxghsjlxdm");
            } else {
                log.error("业务固化etl运行备注信息转换Map失败===" + etlDesc);
            }
            log.info("备注获取结构化数据  = " + paramMap);
        }

        String sql;
        if (BasicStringUtil.isNotNullString(ywlsh, ywlxdm, xxghsjlxdm)) {
            sql = "SELECT * FROM YEWU_DETAIL_XXGH WHERE FLAG = 0 AND YWLSH='" + ywlsh + "' AND YWLXDM ='" + ywlxdm + "' AND GHLXDM='" + xxghsjlxdm + "' ORDER BY YWRQ,ID,XH";
        } else {
            sql = "SELECT * FROM YEWU_DETAIL_XXGH WHERE FLAG = 0 ORDER BY YWRQ,ID,XH";
        }
        log.info("开始处理信息固化数据sql: " + sql);
        Map<String, String> nextMap;
        if (util.loadDbData(sql, 100)) {
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======业务获取信息固化数据etl——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }

                String id = nextMap.get("ID");
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL_XXGH SET FLAG = 5 WHERE FLAG = 0 AND ID='" + id + "'")) {
                    log.info("该笔数据已被其他进程任务处理,ID： " + id);
                    continue;
                }
                ywlsh = nextMap.get("YWLSH");
                ywlxdm = nextMap.get("YWLXDM");
                xxghsjlxdm = nextMap.get("GHLXDM");
                log.info("——————查询固化数据清单——————");
                Map<String, String> map1 = new HashMap<>();
                map1.put("ywlsh", ywlsh);
                map1.put("ywlxdm", ywlxdm);
                map1.put("xxghsjlxdm", xxghsjlxdm);
                String data1 = BasicJsonUtil.getJsonFromMap(map1);
                log.info("请求参数 = " + data1);
                data1 = SM4Utils.encrypt(data1, priKey);
                log.info("加密后请求参数 = " + data1);
                String listReqJson = HttpPostUtil.sendPost(ghxxList, data1);
                log.info("查询固化数据清单结果 = " + listReqJson);
                if (!listReqJson.isEmpty()) {

                    HttpPostUtil.writeTxt(listReqJson, BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString() + "-jiaMi-ghxx-" + xxghsjlxdm + "-" + ywlsh + ".txt"));
                    ObjectMapper listMapper = new ObjectMapper();
                    try {
                        YewuListDTO yewuListDTO = listMapper.readValue(listReqJson, YewuListDTO.class);
                        if (!ObjectUtils.isEmpty(yewuListDTO)) {
                            if ("200".equals(yewuListDTO.getCode())) {
                                listReqJson = SM4Utils.decrypt(yewuListDTO.getData(), priKey);
                                HttpPostUtil.writeTxt(listReqJson, BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString() + "-jieMi-ghxx-" + xxghsjlxdm + "-" + ywlsh + ".txt"));

                                if ("DA_002".equals(xxghsjlxdm)) {
                                    insertDA002(listMapper, listReqJson, dbTran, nextMap);
                                }

                                if ("DA_003".equals(xxghsjlxdm)) {
                                    insertDA003(listMapper, listReqJson, dbTran, nextMap);
                                }

                            } else {
                                log.error("请求失败，错误信息 = " + yewuListDTO.getMessage());
                            }
                        } else {
                            log.error("结构数据转换失败，错误信息 = " + listReqJson);
                        }

                    } catch (Exception e) {
                        log.error("异常信息：" + e.getMessage());
                        e.printStackTrace();
                    }
                } else {
                    log.error("请求失败，错误信息 = " + listReqJson);
                }

            }
        }


        return 1;

    }

    private static void insertDA002(ObjectMapper listMapper, String listReqJson, DBExecuteTranMgr dbTran, Map<String, String> nextMap) {
        try {
            DA002 da002 = listMapper.readValue(listReqJson, DA002.class);
            if (!ObjectUtils.isEmpty(da002)) {

                List<DA002.XxghListDTO> xxghList = da002.getXxghList();

                System.out.println("xxghList = " + xxghList);
                if (!ObjectUtils.isEmpty(xxghList)) {
                    for (DA002.XxghListDTO xxghListDTO : xxghList) {
                        if (!ObjectUtils.isEmpty(xxghListDTO)) {
                            log.info("开始记录数据");
                            boolean tranFlag = false;
                            try {
                                if (insertDA002FloatData(xxghListDTO, dbTran, nextMap)) {
                                    tranFlag = true;
                                }
                            } catch (Exception e) {
                                log.error("档案数据处理异常");
                                e.printStackTrace();
                            }
                            commitGhxx(dbTran, nextMap, tranFlag);

                        }
                        log.info("xxghListDTO = " + xxghListDTO.getXxghsjbh());


                    }
                }

            } else {
                log.error("结构数据转换失败，错误信息 = " + listReqJson);
            }

        } catch (Exception e) {
            log.error("异常信息：" + e.getMessage());
            e.printStackTrace();
        }
    }


    private static void insertDA003(ObjectMapper listMapper, String listReqJson, DBExecuteTranMgr dbTran, Map<String, String> nextMap) {
        try {
            DA003 da003 = listMapper.readValue(listReqJson, DA003.class);
            if (!ObjectUtils.isEmpty(da003)) {

                List<DA003.XxghListDTO> xxghList = da003.getXxghList();

                System.out.println("xxghList = " + xxghList);
                if (!ObjectUtils.isEmpty(xxghList)) {
                    for (DA003.XxghListDTO xxghListDTO : xxghList) {
                        if (!ObjectUtils.isEmpty(xxghListDTO)) {
                            log.info("开始记录数据");
                            boolean tranFlag = false;
                            if (insertDA003FloatData(xxghListDTO, dbTran, nextMap)) {
                                tranFlag = true;
                            } else {
                                log.error("档案数据处理异常");
                            }


                            commitGhxx(dbTran, nextMap, tranFlag);

                        }
                        log.info("xxghListDTO = " + xxghListDTO.getXxghsjbh());


                    }
                }

            } else {
                log.error("结构数据转换失败，错误信息 = " + listReqJson);
            }

        } catch (Exception e) {
            log.error("异常信息：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void commitGhxx(DBExecuteTranMgr dbTran, Map<String, String> nextMap, boolean tranFlag) {
        if (tranFlag) {
            dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL_XXGH SET FLAG = 1,MESSAGE='数据获取成功' WHERE FLAG = 5 AND ID = '" + nextMap.get("ID") + "'");
        } else {
            dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL_XXGH SET FLAG = -1,MESSAGE='数据获取失败' WHERE FLAG = 5 AND ID = '" + nextMap.get("ID") + "'");
        }
    }

    private static boolean insertDA003FloatData(DA003.XxghListDTO xxghListDTO, DBExecuteTranMgr dbTran, Map<String, String> nextMap) {

        boolean code = false;
        String message;

        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "DA_003");
        guidangTable.setShowMessageFlag(true);
        DA003.XxghListDTO.InfoDTO infoDTO = new DA003.XxghListDTO.InfoDTO();

        try {
            infoDTO = xxghListDTO.getInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!ObjectUtils.isEmpty(infoDTO)) {
            Map<String, String> DA002Map = new TreeMap<>();
            DA002Map.put("YWLSH", nextMap.get("YWLSH"));
            DA002Map.put("FIELD01", nextMap.get("YWLSH"));
            DA002Map.put("YWLXDM", nextMap.get("YWLXDM"));
            DA002Map.put("DATA_01", infoDTO.getYwbh());
            DA002Map.put("DATA_02", infoDTO.getLyqd());
            DA002Map.put("DATA_03", infoDTO.getSjtgf());
            DA002Map.put("DATA_04", infoDTO.getCxsj());
            DA002Map.put("DATA_05", infoDTO.getXingMing());
            DA002Map.put("DATA_06", infoDTO.getZjhm());
            DA002Map.put("DATA_07", infoDTO.getZjlxCn());
            DA002Map.put("DATA_08", infoDTO.getBltxrq());
            DA002Map.put("DATA_09", infoDTO.getLqyljrq());

            id = dbTran.getFirstSQLFieldValue("SELECT ID FROM DA_003 WHERE YWLSH='" + DA002Map.get("YWLSH") + "' AND YWLXDM='" + DA002Map.get("YWLXDM") + "'");
            if (BasicStringUtil.isNotNullString(id)) {
                DA002Map.put("ID", id);
                if (guidangTable.update(DA002Map)) {
                    code = true;
                    message = "更新DA003表成功";
                    log.info(message);
                } else {
                    message = "更新表失败,sql:" + guidangTable.getRunSql();
                    log.error(message);
                }
            } else {
                id = dbTran.getSequence("S_DA_003");
                DA002Map.put("ID", id);
                if (guidangTable.insert(DA002Map)) {

                    code = true;
                    message = "插入DA003表成功";
                    log.info(message);
                } else {
                    message = "插入表失败,sql:" + guidangTable.getRunSql();
                    log.error(message);
                }
            }

        } else {
            message = "DA003模板信息固化数据为空！";
            log.info(message);
        }


        return code;
    }

    private static boolean insertDA002FloatData(DA002.XxghListDTO xxghListDTO, DBExecuteTranMgr dbTran, Map<String, String> nextMap) {
        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "DA_002");
        guidangTable.setShowMessageFlag(true);
        DA002.XxghListDTO.InfoDTO infoDTO = new DA002.XxghListDTO.InfoDTO();
        DA002.XxghListDTO.InfoDTO.HouseInfoDTO fangWuInfo = new DA002.XxghListDTO.InfoDTO.HouseInfoDTO();
        DA002.XxghListDTO.InfoDTO.ContractInfoDTO heTongInfo = new DA002.XxghListDTO.InfoDTO.ContractInfoDTO();
        List<DA002.XxghListDTO.InfoDTO.InvoiceInfoDTO> faPiaoInfoList = new ArrayList<>();
        List<DA002.XxghListDTO.InfoDTO.PersonListDTO> renYuanInfoList = new ArrayList<>();
        try {
            infoDTO = xxghListDTO.getInfo();
            if (!ObjectUtils.isEmpty(infoDTO)) {
                fangWuInfo = infoDTO.getHouseInfo();
                heTongInfo = infoDTO.getContractInfo();
                faPiaoInfoList = infoDTO.getInvoiceInfo();
                renYuanInfoList = infoDTO.getPersonList();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        Map<String, String> DA002Map = new TreeMap<>();
        DA002Map.put("YWLSH", nextMap.get("YWLSH"));
        DA002Map.put("FIELD01", nextMap.get("YWLSH"));
        DA002Map.put("YWLXDM", nextMap.get("YWLXDM"));
        DA002Map.put("DATA_01", infoDTO.getCsjApplyNo());
        DA002Map.put("DATA_02", infoDTO.getForwardDepositName());
        DA002Map.put("DATA_03", infoDTO.getCallerName());
        DA002Map.put("DATA_04", BasicDateUtil.getCurrentDateString());
        DA002Map.put("DATA_05", infoDTO.getApplyId());
        DA002Map.put("DATA_06", infoDTO.getForwardDepositName());
        DA002Map.put("DATA_07", fangWuInfo.getProvinceName());
        DA002Map.put("DATA_08", fangWuInfo.getCityName());
        DA002Map.put("DATA_09", fangWuInfo.getPropertyCertificateNum());
        DA002Map.put("DATA_10", fangWuInfo.getBuilddingArea());
        DA002Map.put("DATA_11", fangWuInfo.getHousingUse());
        DA002Map.put("DATA_12", fangWuInfo.getNatureOfHousing());
        DA002Map.put("DATA_13", fangWuInfo.getAddress());
        DA002Map.put("DATA_14", heTongInfo.getContractNum());
        DA002Map.put("DATA_15", heTongInfo.getOnlineContractDate());
        DA002Map.put("DATA_16", heTongInfo.getContractType());
        DA002Map.put("DATA_17", String.valueOf(heTongInfo.getHousingPrice()));//合同金额是否是房价，还是首付款
        DA002Map.put("DATA_24", fangWuInfo.getPropertyCertificateDate());
        DA002Map.put("DATA_25", fangWuInfo.getPropertyUnitNum());
        DA002Map.put("DATA_31", heTongInfo.getAddress());
        //产权人信息
        List<DA002.XxghListDTO.InfoDTO.HouseInfoDTO.PropertyOwnerDTO> propertyOwnerList = fangWuInfo.getPropertyOwner();
        if (ObjectUtil.isNotEmpty(propertyOwnerList)) {
            StringBuilder sb = new StringBuilder();
            for (DA002.XxghListDTO.InfoDTO.HouseInfoDTO.PropertyOwnerDTO propertyOwner : propertyOwnerList) {
                sb.append(propertyOwner.getName()).append("：").append(propertyOwner.getIdentityNo()).append("；");
            }
            if (sb.length() > 0) {
                sb.deleteCharAt(sb.length() - 1);
            }
            DA002Map.put("DATA_28", sb.toString());
        }
        //买方信息
        List<DA002.XxghListDTO.InfoDTO.ContractInfoDTO.BuyerInfoDTO> buyerInfoList = heTongInfo.getBuyerInfo();
        if (ObjectUtil.isNotEmpty(buyerInfoList)) {
            StringBuilder sb = new StringBuilder();
            for (DA002.XxghListDTO.InfoDTO.ContractInfoDTO.BuyerInfoDTO buyerInfo : buyerInfoList) {
                sb.append(buyerInfo.getName()).append("：").append(buyerInfo.getIdentityNo()).append("；");
            }
            if (sb.length() > 0) {
                sb.deleteCharAt(sb.length() - 1);
            }
            DA002Map.put("DATA_29", sb.toString());
        }
        //卖方信息
        List<DA002.XxghListDTO.InfoDTO.ContractInfoDTO.SellerInfoDTO> sellerInfoList = heTongInfo.getSellerInfo();
        if (ObjectUtil.isNotEmpty(sellerInfoList)) {
            StringBuilder sb = new StringBuilder();
            for (DA002.XxghListDTO.InfoDTO.ContractInfoDTO.SellerInfoDTO sellerInfo : sellerInfoList) {
                sb.append(sellerInfo.getName()).append("：").append(sellerInfo.getIdentityNo()).append("；");
            }
            if (sb.length() > 0) {
                sb.deleteCharAt(sb.length() - 1);
            }
            DA002Map.put("DATA_30", sb.toString());
        }
        for (DA002.XxghListDTO.InfoDTO.PersonListDTO renYuanInfo : renYuanInfoList) {
            if ("1".equals(renYuanInfo.getRelationship())) {
                DA002Map.put("DATA_18", renYuanInfo.getName());
                DA002Map.put("DATA_19", renYuanInfo.getDepositName());
                DA002Map.put("DATA_20", renYuanInfo.getIdentityNo());
                DA002Map.put("DATA_26", renYuanInfo.getHouseholdRegisterName());
                DA002Map.put("DATA_32", renYuanInfo.getMarriage());
            }
            if ("2".equals(renYuanInfo.getRelationship())) {
                DA002Map.put("DATA_21", renYuanInfo.getName());
                DA002Map.put("DATA_22", renYuanInfo.getDepositName());
                DA002Map.put("DATA_23", renYuanInfo.getIdentityNo());
                DA002Map.put("DATA_27", renYuanInfo.getHouseholdRegisterName());
            }
        }
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM DA_002 WHERE YWLSH='" + DA002Map.get("YWLSH") + "' AND YWLXDM='" + DA002Map.get("YWLXDM") + "'");
        String message;
        if (BasicStringUtil.isNotNullString(id)) {
            DA002Map.put("ID", id);
            if (guidangTable.update(DA002Map)) {
                code = true;
                message = "更新DA_002表成功";
                log.info(message);
            } else {
                message = "更新表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_DA_002");
            DA002Map.put("ID", id);
            if (guidangTable.insert(DA002Map)) {

                code = true;
                message = "插入DA_002表成功";
                log.info(message);
            } else {
                message = "插入表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }


        if (code) {
            int i = 0;
            if (ObjectUtil.isNotEmpty(renYuanInfoList)) {
                outerLoop:
                for (DA002.XxghListDTO.InfoDTO.PersonListDTO renYuanInfo : renYuanInfoList) {
                    if (ObjectUtil.isNotEmpty(renYuanInfo) && ObjectUtil.isNotEmpty(renYuanInfo.getProvidentFundAccountList())) {
                        for (DA002.XxghListDTO.InfoDTO.PersonListDTO.ProvidentFundAccountListDTO zhangHaoInfo : renYuanInfo.getProvidentFundAccountList()) {
                            i++;
                            if (!insertDA002ListDataOne(renYuanInfo, zhangHaoInfo, i, DA002Map, dbTran)) {
                                code = false;
                                break outerLoop;
                            }
                        }
                    } else {
                        log.error("人员固化数据或账号数据为空！");
                    }

                }

            } else {
                log.error("人员清单固化数据为空！");
            }

        }

        if (code) {
            int i = 0;
            if (ObjectUtil.isNotEmpty(faPiaoInfoList)) {
                for (DA002.XxghListDTO.InfoDTO.InvoiceInfoDTO faPiaoInfo : faPiaoInfoList) {
                    i++;
                    if (!insertDA002ListDataTwo(faPiaoInfo, i, DA002Map, dbTran)) {
                        code = false;
                        break;
                    }
                }
            } else {
                log.error("发票清单固化数据为空！");
            }
        }
        return code;
    }

    private static boolean insertDA002ListDataTwo(DA002.XxghListDTO.InfoDTO.InvoiceInfoDTO faPiaoInfo, int i, Map<String, String> DA002Map, DBExecuteTranMgr dbTran) {

        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "DA_002_LIST02");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("MAIN_ID", DA002Map.get("ID"));
        guidangMap.put("XH", String.valueOf(i));
        guidangMap.put("YWLSH", DA002Map.get("YWLSH"));
        guidangMap.put("YWLXDM", DA002Map.get("YWLXDM"));
        guidangMap.put("DATA_01", String.valueOf(faPiaoInfo.getInvoiceAmount()));
        guidangMap.put("DATA_02", faPiaoInfo.getInvoiceCode());
        guidangMap.put("DATA_03", faPiaoInfo.getInvoiceNum());
        guidangMap.put("DATA_04", faPiaoInfo.getInvoiceDate());
        guidangMap.put("DATA_05", "1".equals(faPiaoInfo.getInvoiceCheckResult()) ? "真实" : "查询无结果");
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM DA_002_LIST02 WHERE MAIN_ID='" + DA002Map.get("ID") + "' AND XH='" + i + "'");
        String message;
        if (BasicStringUtil.isNotNullString(id)) {
            guidangMap.put("ID", id);
            if (guidangTable.update(guidangMap)) {
                code = true;
                message = "更新DA_002_LIST02表成功";
                log.info(message);
            } else {
                message = "更新DA_002_LIST02表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_DA_002_LIST02");
            guidangMap.put("ID", id);

            if (guidangTable.insert(guidangMap)) {

                code = true;
                message = "插入DA_002_LIST02表成功";
                log.info(message);
            } else {
                message = "插入DA_002_LIST02表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }
        return code;
    }

    private static boolean insertDA002ListDataOne(DA002.XxghListDTO.InfoDTO.PersonListDTO renYuanInfo, DA002.XxghListDTO.InfoDTO.PersonListDTO.ProvidentFundAccountListDTO zhangHaoInfo, int i, Map<String, String> DA002Map, DBExecuteTranMgr dbTran) {

        boolean code = false;
        String id;
        DBTableField guidangTable = new DBTableField(dbTran, "DA_002_LIST01");
        guidangTable.setShowMessageFlag(true);
        Map<String, String> guidangMap = new TreeMap<>();
        guidangMap.put("MAIN_ID", DA002Map.get("ID"));
        guidangMap.put("XH", String.valueOf(i));
        guidangMap.put("YWLSH", DA002Map.get("YWLSH"));
        guidangMap.put("YWLXDM", DA002Map.get("YWLXDM"));
        guidangMap.put("DATA_01", renYuanInfo.getName());
        guidangMap.put("DATA_02", renYuanInfo.getExtractBankName());
        guidangMap.put("DATA_03", renYuanInfo.getExtractAccount());
        guidangMap.put("DATA_04", zhangHaoInfo.getProvidentFundAccount());
        guidangMap.put("DATA_05", String.valueOf(zhangHaoInfo.getExtractAmount()));
        id = dbTran.getFirstSQLFieldValue("SELECT ID FROM DA_002_LIST01 WHERE MAIN_ID='" + DA002Map.get("ID") + "' AND XH='" + i + "'");
        String message;
        if (BasicStringUtil.isNotNullString(id)) {
            guidangMap.put("ID", id);
            if (guidangTable.update(guidangMap)) {
                code = true;
                message = "更新DA_002_LIST01表成功";
                log.info(message);
            } else {
                message = "更新DA_002_LIST01表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = dbTran.getSequence("S_DA_002_LIST01");
            guidangMap.put("ID", id);

            if (guidangTable.insert(guidangMap)) {

                code = true;
                message = "插入DA_002_LIST01表成功";
                log.info(message);
            } else {
                message = "插入DA_002_LIST01表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }
        return code;

    }


}
