package netsmart.shanghai.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import database.DBExecuteTranMgr;
import database.DBTableField;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.dto.kstb.KstbListDTO;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 跨省通办获取业务清单
 */
public class KstbList_01 implements EtlCustomRunInterface {

    public static final Logger log = Logger.getLogger(KstbList_01.class.getName());

    public static final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    @Override
    public int etlRun(EtlField etlField) {
        log.info("——————跨省通办获取归档数据清单,启动!——————");

//        String priKey = systemConfigMgr.getConfigString("kstb.priKey");//1234567890abcdef
//        String urlList = systemConfigMgr.getConfigString("ywxt.urlList");//http://101.102.37.133:7003/tqgl2023/api/archive/getList
        String kstbUrlList = systemConfigMgr.getConfigString("kstb.urlList");//http://101.102.37.133:7003/tqgl2023/api/archive/getList
//        String urlDetail = systemConfigMgr.getConfigString("ywxt.urlDetail");//http://101.102.37.133:7003/tqgl2023/api/archive/getDetail

        String code = "0";
        String message = "";
        String ywrq = BasicDateUtil.getCurrentDateString();
        String ywdl = "";
        log.info("——————查询归档数据清单——————");
        Map<String, String> map1 = new HashMap<>();
        map1.put("ywrq", ywrq);
        String data1 = BasicJsonUtil.getJsonFromMap(map1);
        log.info("请求参数 = " + data1);
        String listReqJson = HttpPostUtil.sendHttpsPostRequest(kstbUrlList, data1);
//        String listReqJson = HttpPostUtil.sendPost(kstbUrlList, data1);
        log.info("查询归档数据清单结果 = " + listReqJson.length());
        if (!listReqJson.isEmpty()) {
            HttpPostUtil.writeTxt(listReqJson, BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString() + "-KSTB.txt"));
            ObjectMapper listMapper = new ObjectMapper();
            try {
                KstbListDTO yewuListDTO = listMapper.readValue(listReqJson, KstbListDTO.class);
                if (!ObjectUtils.isEmpty(yewuListDTO)) {
                    if ("0000".equals(yewuListDTO.getRet_code())) {
                        List<Map<String, String>> list = yewuListDTO.getData();
                        if (!ObjectUtils.isEmpty(list)) {
                            ywdl = String.valueOf(yewuListDTO.getTag());
                            for (Map<String, String> dataMap : list) {
                                String id;
                                DBTableField guidangTable = new DBTableField(dbTran, "YEWU_LIST");
                                guidangTable.setShowMessageFlag(true);
                                Map<String, String> guidangMap = new TreeMap<>();
                                guidangMap.put("YWLSH", dataMap.get("id"));
                                guidangMap.put("YWLXDM", dataMap.get("type"));
                                guidangMap.put("YWDL", ywdl);
                                guidangMap.put("YWRQ", ywrq);
//                                guidangMap.put("FLAG", "0");
                                id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_LIST WHERE YWLSH='" + dataMap.get("id") + "' AND YWDL='" + ywdl + "' AND YWLXDM ='" + dataMap.get("type") + "'");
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
                            log.error("跨省通办list数据为空 = " + yewuListDTO.getData());
                            log.error("跨省通办list数据为空 = " + yewuListDTO.getRet_msg());
                        }

                    } else {
                        log.error("请求失败，错误信息 = " + yewuListDTO.getRet_msg());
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


        if ("1".equals(code)) {
            return 1;
        } else {
            return 0;
        }
    }
}
