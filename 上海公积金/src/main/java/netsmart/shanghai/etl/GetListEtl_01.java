package netsmart.shanghai.etl;

import basic.BasicDateUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import database.DBExecuteTranMgr;
import database.DBTableField;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.dto.yewu.YewuListDTO;
import netsmart.shanghai.dto.yewu.YewuListDataDTO;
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
 * 获取业务清单
 */
public class GetListEtl_01 implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(GetListEtl_01.class.getName());

    DBExecuteTranMgr dbTran = new DBExecuteTranMgr(GetListEtl_01.class.getName());

    //现在提取和个贷走清单接口    项目贷款  核算   归集都是走的文件GetListFileEtl_01
    @Override
    public int etlRun(EtlField etlField) {
        log.info("——————业务获取归档数据清单,启动!——————");

        String type;
        String priKey = systemConfigMgr.getConfigString("ywxt.priKey");//1234567890abcdef
        String tqUrlList = systemConfigMgr.getConfigString("ywxt.tq.urlList");//http://101.102.37.133:7003/tqgl2023/api/archive/getList
        String gdUrlList = systemConfigMgr.getConfigString("ywxt.gd.urlList");//http://101.102.37.133:7003/tqgl2023/api/archive/getList
//        String gjUrlList = systemConfigMgr.getConfigString("ywxt.gj.urlList");//http://101.102.37.133:7003/tqgl2023/api/archive/getList
//        String urlDetail = systemConfigMgr.getConfigString("ywxt.urlDetail");//http://101.102.37.133:7003/tqgl2023/api/archive/getDetail

        type = "提取";
        log.info("开始获取" + type + "清单数据");
        getYewuList(etlField, priKey, tqUrlList, type);
        type = "个贷";
        log.info("开始获取" + type + "清单数据");
        getYewuList(etlField, priKey, gdUrlList, type);

        return 1;
    }

    private void getYewuList(EtlField etlField, String priKey, String urlList, String type) {
        String code = "0";
        String message = "";
        String ywrq = BasicDateUtil.getCurrentDateString();
        String ywdl = "";
        String etlDesc = etlField.getEtlRunDesc();
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("业务获取归档数据清单etl运行备注信息===" + etlDesc);

            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);

            if (!ObjectUtils.isEmpty(paramMap)) {
                ywrq = BasicStringUtil.isNotNullString(paramMap.get("ywrq")) ? paramMap.get("ywrq") : ywrq;
            } else {
                log.error("业务获取归档数据清单etl运行备注信息转换Map失败===" + etlDesc);
            }

            log.info("备注获取结构化数据  = " + paramMap);

        }
        log.info("——————查询归档数据清单——————");
        Map<String, String> map1 = new HashMap<>();
        map1.put("ywrq", ywrq);
        String data1 = BasicJsonUtil.getJsonFromMap(map1);
        log.info(type + "请求参数 = " + data1);
        data1 = SM4Utils.encrypt(data1, priKey);
        log.info(type + "加密后请求参数 = " + data1);
        String listReqJson = HttpPostUtil.sendPost(urlList, data1);
        log.info(type + "查询归档数据清单结果 = " + listReqJson.length());
        if (!listReqJson.isEmpty()) {
            ObjectMapper listMapper = new ObjectMapper();
            try {
                YewuListDTO yewuListDTO = listMapper.readValue(listReqJson, YewuListDTO.class);
                if (!ObjectUtils.isEmpty(yewuListDTO)) {
                    if ("200".equals(yewuListDTO.getCode())) {

                        listReqJson = SM4Utils.decrypt(yewuListDTO.getData(), priKey);
                        log.info("解密后data = " + listReqJson.length());
                        ObjectMapper listDataMapper = new ObjectMapper();
                        List<YewuListDataDTO> list = listDataMapper.readValue(listReqJson, new TypeReference<List<YewuListDataDTO>>() {
                        });
                        if (!ObjectUtils.isEmpty(list)) {
                            ywdl = String.valueOf(yewuListDTO.getTag());

                            for (YewuListDataDTO data : list) {
                                String id;
                                DBTableField guidangTable = new DBTableField(dbTran, "YEWU_LIST");
                                guidangTable.setShowMessageFlag(true);
                                Map<String, String> guidangMap = new TreeMap<>();
                                guidangMap.put("YWLSH", data.getYwlsh());
                                guidangMap.put("YWLXDM", data.getYwlxdm());
                                guidangMap.put("YWDL", ywdl);
                                guidangMap.put("YWRQ", ywrq);
//                                guidangMap.put("FLAG", "0");
                                id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_LIST WHERE YWLSH='" + data.getYwlsh() + "' AND YWLXDM ='" + data.getYwlxdm() + "'");
                                if (BasicStringUtil.isNotNullString(id)) {
                                    guidangMap.put("ID", id);
                                    if (guidangTable.update(guidangMap)) {
                                        code = "1";
                                        message = "更新成功";
                                        log.info(message);
                                    } else {
                                        message = "更新表失败,sql:" + guidangTable.getRunSql();
                                        log.error(message);
                                    }
                                } else {
                                    id = dbTran.getSequence("S_YEWU_LIST");
                                    guidangMap.put("ID", id);

                                    if (guidangTable.insert(guidangMap)) {
                                        code = "1";
                                        message = "插入成功";
                                        log.info(message);
                                    } else {
                                        message = "插入表失败,sql:" + guidangTable.getRunSql();
                                        log.error(message);
                                    }
                                }
                            }
                        } else {
                            log.error(type + "业务list数据为空，message = " + yewuListDTO.getMessage());
                            log.error(type + "业务list数据为空，data = " + listReqJson);
                        }

                    } else {
                        log.error(type + "请求失败，错误信息 = " + yewuListDTO.getMessage());
                    }
                } else {
                    log.error(type + "结构数据转换失败，错误信息 = " + listReqJson);
                }

            } catch (Exception e) {
                log.error(type + "异常信息：" + e.getMessage());
                e.printStackTrace();
            }
        } else {
            log.error(type + "请求失败，错误信息 = " + listReqJson);
        }
    }
}
