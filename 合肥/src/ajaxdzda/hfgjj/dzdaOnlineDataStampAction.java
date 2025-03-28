package ajaxdzda.hfgjj;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.cnfConnection.cnfDBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
public class dzdaOnlineDataStampAction implements AjaxJsonInterface {
    Logger logger = Logger.getLogger(dzdaOnlineDataStampAction.class.getName());

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        this.logger.info("进入网厅留痕接口,当前时间:" + BasicDateUtil.getCurrentDateTimeString());
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(dzdaOnlineDataStampAction.class.getName());
        cnfDBExecuteTranMgr cnfDBTran = new cnfDBExecuteTranMgr("jianhang");
        actionItem.response.setHeader("Content-type", "text/html;charset=UTF-8");
        actionItem.response.setCharacterEncoding("UTF-8");
        Map<String, String> resultMap = new HashMap<>();
        String field01 = request.getParameter("ywlsh");
        String businessCode = request.getParameter("ywlxdm");
        String ajBranch = request.getParameter("ywjgdm");
        String viewName = request.getParameter("sjbm");
        String ajName = request.getParameter("name");
        String fileType = request.getParameter("file_type");
        String liuhenTableName = String.valueOf(fileType) + "_INFO";
        if (BasicStringUtil.isNotNullString(field01, businessCode, ajBranch, viewName, ajName) && BasicStringUtil.isNotNullString(fileType)) {
            if (dbTran.beginTran()) {
                boolean tranFlag = false;
                if (getPdfDataFromViewToDzda(field01, viewName, liuhenTableName, dbTran, cnfDBTran, resultMap, businessCode, ajBranch, fileType, ajName)) {
                    resultMap.put("code", String.valueOf(1));
                    resultMap.put("message", "记录留痕数据成功!");
                    tranFlag = true;
                }
                if (tranFlag) {
                    dbTran.commitTran();
                } else {
                    dbTran.rollbackTran();
                }
            }
        } else {
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "参数有误!业务序号:" + field01 + ",业务类型代码:" + businessCode + ",机构代码:" + ajBranch + ",视图名称:" + viewName + ",模板代码:" + fileType + ",档案名称:" + ajName);
            this.logger.info("参数有误!业务序号:" + field01 + ",业务类型代码:" + businessCode + ",机构代码:" + ajBranch + ",视图名称:" + viewName + ",模板代码:" + fileType + ",档案名称:" + ajName);
        }
        this.logger.info("网厅留痕接口处理完成,当前时间:" + BasicDateUtil.getCurrentDateTimeString());
        actionItem.setAjaxReturnMap(resultMap);
        return true;
    }


    private boolean getPdfDataFromViewToDzda(String field01, String viewName, String liuhenTableName, DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDBTran, Map<String, String> resultMap, String business_code, String aj_branch, String fileType, String aj_name) {
        boolean flag = false;
        String sql = "SELECT * FROM " + viewName + " WHERE BUSIID = '" + field01 + "'";
        this.logger.info("视图查询sql：" + sql);
        Map viewDataMap = cnfDBTran.ExecuteSelectAllSQL(sql);
        this.logger.info("viewDataMap：" + viewDataMap);
        try {
            if (viewDataMap.size() > 1) {
                String selectSql = "SELECT FIELD01 FROM " + liuhenTableName + " WHERE FIELD01 = '" + field01 + "'";
                String updateSql = "DELETE FROM  " + liuhenTableName + "  WHERE FIELD01 = '" + field01 + "'";
                if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selectSql)))
                    if (dbTran.ExecuteUpdateSQL(updateSql) > 0) {
                        this.logger.info("------历史数据作废");
                    } else {
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "历史数据作废失败！失败的sql为：" + updateSql);
                        this.logger.info("-----进行数据库记录更新操作失败了，失败的sql为：" + updateSql);
                        return false;
                    }
                Map tmpMap = new HashMap();
                String colName = "";
                String colValue = "";
                DbFieldSqlUtil dbField = null;
                if ("BS_013_INFO".equals(liuhenTableName)) {
                    dbField = new DbFieldSqlUtil(liuhenTableName);
                    int a = 10;
                    String id = dbTran.getSequence("S_" + liuhenTableName);
                    this.logger.info("------------------------插入ID-----------------------------" + id);
                    dbField.addInsertField(new DbField("ID", id));
                    dbField.addInsertField(new DbField("FIELD01", field01));
                    dbField.addInsertField(new DbField("BUSINESS_CODE", business_code));
                    dbField.addInsertField(new DbField("AJ_BRANCH", aj_branch));
                    dbField.addInsertField(new DbField("VIEW_NAME", viewName));
                    dbField.addInsertField(new DbField("AJ_NAME", aj_name));
                    dbField.addInsertField(new DbField("FILE_TYPE", fileType));
                    for (int i = 1; i < viewDataMap.size(); i++) {
                        tmpMap = (Map) viewDataMap.get(String.valueOf(i));

                        Map<String, String> tmpMapOrder = sortMapByKey(tmpMap);    //按Key进行排序


                        Iterator<Map.Entry<String, String>> it = tmpMapOrder.entrySet().iterator();
                        while (it.hasNext()) {
                            Map.Entry entry = it.next();
                            colName = (String) entry.getKey();
                            colValue = (String) entry.getValue();
                            if (!"rownumber".equalsIgnoreCase(colName)) {
                                if (colName.indexOf("DATA_") != (-1)) {
                                    if (Integer.parseInt(colName.substring(5)) > 8) {
                                        if (dbField.getInsertSql().indexOf(colName) > 0) {
                                            a++;
                                            colName = "DATA_" + a;
                                            dbField.addInsertField(new DbField(colName, colValue));
                                        } else {
                                            dbField.addInsertField(new DbField(colName, colValue));
                                        }
                                    } else {
                                        dbField.addInsertField(new DbField(colName, colValue));
                                    }
                                } else {
                                    dbField.addInsertField(new DbField(colName, colValue));
                                }

                            }

                        }
                    }
                    String insertSql = dbField.getInsertSql();
                    this.logger.info("获取到的多孩提取插入sql为:" + insertSql);
                    if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                        this.logger.info("------记录留痕数据成功了");
                        flag = true;
                    } else {
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "记录留痕数据失败，请检查数据完整性！失败的sql为：" + insertSql);
                        this.logger.info("-----进行数据库记录插入操作失败了，失败的sql为：" + insertSql);
                        flag = false;
                    }
                } else {
                    for (int i = 1; i < viewDataMap.size(); i++) {
                        tmpMap = (Map) viewDataMap.get(String.valueOf(i));
                        dbField = new DbFieldSqlUtil(liuhenTableName);
                        String id = dbTran.getSequence("S_" + liuhenTableName);
                        this.logger.info("------------------------插入ID-----------------------------" + id);
                        dbField.addInsertField(new DbField("ID", id));
                        dbField.addInsertField(new DbField("FIELD01", field01));
                        dbField.addInsertField(new DbField("BUSINESS_CODE", business_code));
                        dbField.addInsertField(new DbField("AJ_BRANCH", aj_branch));
                        dbField.addInsertField(new DbField("VIEW_NAME", viewName));
                        dbField.addInsertField(new DbField("AJ_NAME", aj_name));
                        dbField.addInsertField(new DbField("FILE_TYPE", fileType));
                        Iterator<Map.Entry> it = tmpMap.entrySet().iterator();
                        while (it.hasNext()) {
                            Map.Entry entry = it.next();
                            colName = (String) entry.getKey();
                            colValue = (String) entry.getValue();
                            if (!"rownumber".equalsIgnoreCase(colName))
                                dbField.addInsertField(new DbField(colName, colValue));
                        }
                        String insertSql = dbField.getInsertSql();
                        this.logger.info("获取到的插入sql为:" + insertSql);
                        if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                            this.logger.info("------记录留痕数据成功了");
                            flag = true;
                        } else {
                            resultMap.put("code", String.valueOf(0));
                            resultMap.put("message", "记录留痕数据失败，请检查数据完整性！失败的sql为：" + insertSql);
                            this.logger.info("-----进行数据库记录插入操作失败了，失败的sql为：" + insertSql);
                            flag = false;
                            break;
                        }
                    }
                }
            } else {
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "业务系统视图中不存在此业务序号!" + field01);
                this.logger.info("业务系统视图中不存在此业务序号!" + field01);
            }
        } catch (Exception e) {
            logger.error("程序异常");
            e.printStackTrace();
        }

        return flag;
    }


    /**
     * 使用 Map按key进行排序
     *
     * @param map
     * @return
     */
    public static Map<String, String> sortMapByKey(Map<String, String> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }

        Map<String, String> sortMap = new TreeMap<String, String>(
                new MapKeyComparator());

        sortMap.putAll(map);

        return sortMap;
    }

}
