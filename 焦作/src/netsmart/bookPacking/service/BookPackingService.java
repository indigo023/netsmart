package netsmart.bookPacking.service;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class BookPackingService {
    private static Logger logger = Logger.getLogger(BookPackingService.class.getName());

    public static Map packing1(String bookIds, String boxId) {
        Boolean flag = Boolean.valueOf(true);
        String[] books = bookIds.split(",");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        HashMap<Object, Object> res = new HashMap<>();
        if (!dbTran.beginTran()) {
            res.put("flag", Boolean.valueOf(false));
            res.put("message", "开启数据库事物失败，卷装盒操作失败！");
            return res;
        }
        int i = 0;
        for (int l = books.length; i < l; i++) {
            String bookId = books[i];
            String updateAjSql = "UPDATE LOAN_MAIN_AJXX SET FLAG = '20' ,BOX_WKBL='" + boxId + "' WHERE ZJ_WKBL = '" + bookId + "'";
            if (dbTran.ExecuteUpdateSQL(updateAjSql) > 0) {
                if (dbTran.ExecuteUpdateSQL("UPDATE LOAN_LJG_INFO SET LJ_FLAG =5 WHERE LJ_CODE='" + bookId + "'") <= 0)
                    logger.info("案卷更改失败！！book_id:" + bookId);
                logger.info("装盒成功！book_id:" + bookId);
            } else {
                flag = Boolean.valueOf(false);
                logger.info("案卷装盒操作失败:updateAjSql:" + updateAjSql);
                res.put("message", "案卷装盒操作失败");
                break;
            }
        }
        boolean updateCountFlag = dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_BOX_WKBL SET DOC_COUNT=(DOC_COUNT+" + books.length + "),BOX_FLAG=1 WHERE BOX_ID= '" + boxId + "' ");
        if (!flag.booleanValue() || !updateCountFlag) {
            flag = Boolean.valueOf(false);
            logger.info("更新数量失败,sql:UPDATE DOC_BOX_WKBL SET DOC_COUNT=(DOC_COUNT+" + books.length + "), BOX_FLAG=1 WHERE BOX_ID= '" + boxId + "'  ");
            res.put("message", "更新数量失败！");
        }
        if (flag.booleanValue()) {
            res.put("message", "卷装盒操作成功");
            dbTran.commitTran();
        } else {
            dbTran.rollbackTran();
        }
        res.put("flag", flag);
        return res;
    }

    public static Map packing(String bookIds, String boxId) {
        Boolean flag = Boolean.valueOf(true);
        String[] books = bookIds.split(",");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        HashMap<Object, Object> res = new HashMap<>();
        if (!dbTran.beginTran()) {
            res.put("flag", Boolean.valueOf(false));
            res.put("message", "开启数据库事物失败，册装盒操作失败！");
            return res;
        }
        Map boxDataMap = dbTran.getSelectSQLFieldMap("SELECT DOC_TYPE,BOX_ID,ARCHIVE_TEMP_CODE,ARCHIVE_MIN_CODE,ARCHIVE_MAX_CODE,GD_HAO,AJ_HAO FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'");
        String boxType = (String) boxDataMap.get("DOC_TYPE");
        String GD_HAO = (String) boxDataMap.get("GD_HAO");
        String AJ_HAO = (String) boxDataMap.get("AJ_HAO");
        String minLjid = "XXXXXXXXXXXXXXXXXXXXXXXXXXYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYY";
        String maxLjid = "";
        String beginData = "";
        String bookYear="";
        beginData = (String) boxDataMap.get("ARCHIVE_MIN_CODE");
        if (BasicStringUtil.isNotNullString(beginData) && beginData.contains("-")) {
            System.out.println("44444444444444444444");
            beginData = beginData.substring(0, beginData.lastIndexOf("-"));
            if (!BasicStringUtil.isNotNullString(beginData)) {
                res.put("flag", Boolean.valueOf(false));
                res.put("message", "1案卷的立卷的档号不合规，不能进行后续操作，请联系管理员！");
                logger.info("1案卷的立卷的档号不合规，不能进行后续操作，请联系管理员！");
                return res;
            }
        } else {
            System.out.println(books);
            System.out.println(books.length);
            for (int j = 0, k = books.length; j < k; j++) {
                String bookId = books[j];
                System.out.println("bookId" + bookId);
                String ljId = dbTran.getFirstSQLFieldValue(" select LJ_CODE from LOAN_LJG_INFO where LJ_CODE = '" + bookId + "' and LJ_FLAG = '2'  ");
                if (BasicStringUtil.isNotNullString(ljId) && ljId.contains("-")) {
                    beginData = ljId.substring(0, ljId.lastIndexOf("-"));
                    if (BasicStringUtil.isNotNullString(beginData)) {
                        break;
                    }
                    res.put("flag", Boolean.valueOf(false));
                    res.put("message", "2案卷的立卷的档号不合规，不能进行后续操作，请联系管理员！");
                    logger.info("2案卷的立卷的档号不合规，不能进行后续操作，请联系管理员！");
                    return res;
                }
            }
        }
        for (int i = 0, l = books.length; i < l; i++) {
            String bookId = books[i];
            String ljId = dbTran.getFirstSQLFieldValue(" select LJ_CODE from LOAN_LJG_INFO where LJ_CODE = '" + bookId + "' and LJ_FLAG = '2'  ");
            if (BasicStringUtil.isNotNullString(ljId) && ljId.contains("-")) {

                if (beginData.equals(ljId.substring(0, ljId.lastIndexOf("-")))) {
                    String bookType = dbTran.getSelectSQLFieldValue("SELECT LJ_TYPE FROM LOAN_LJG_INFO WHERE LJ_CODE='" + bookId + "'", "LJ_TYPE");
                    String book_GD_HAO = dbTran.getSelectSQLFieldValue("SELECT GD_HAO FROM LOAN_LJG_INFO WHERE LJ_CODE='" + bookId + "'", "GD_HAO");
                    String book_AJ_HAO = dbTran.getSelectSQLFieldValue("SELECT AJ_HAO FROM LOAN_LJG_INFO WHERE LJ_CODE='" + bookId + "'", "AJ_HAO");
                    bookYear = dbTran.getSelectSQLFieldValue("SELECT LJ_YEAR FROM LOAN_LJG_INFO WHERE LJ_CODE='" + bookId + "'", "LJ_YEAR");

                    if (boxType.equals(bookType)) {
                        System.out.println(GD_HAO + "      " + book_GD_HAO);
                        System.out.println(AJ_HAO + "      " + book_AJ_HAO);
                        if (BasicStringUtil.isNotNullString(GD_HAO) && BasicStringUtil.isNotNullString(GD_HAO)) {
                            if (GD_HAO.equals(book_GD_HAO) && AJ_HAO.equals(book_AJ_HAO)) {

                                String updateAjSql = "UPDATE LOAN_MAIN_AJXX SET FLAG = '20' ,BOX_WKBL='" + boxId + "' WHERE ZJ_WKBL = '" + bookId + "'";
                                if (dbTran.ExecuteUpdateSQL(updateAjSql) > 0) {
                                    if (dbTran.ExecuteUpdateSQL("UPDATE LOAN_LJG_INFO SET LJ_FLAG =5 WHERE LJ_CODE='" + bookId + "'") <= 0)
                                        logger.error("案卷更改失败！！book_id:" + bookId);
                                    logger.info("装盒成功！book_id:" + bookId);
                                } else {
                                    flag = Boolean.valueOf(false);
                                    logger.error("案卷装盒操作失败:updateAjSql:" + updateAjSql);
                                    res.put("message", "案卷装盒操作失败");
                                    break;
                                }
                            } else {
                                flag = Boolean.valueOf(false);
                                res.put("message", "册与盒归档号或案卷号不一致");
                                logger.error("册与盒归档号或案卷号不一致");
                                break;
                            }
                        } else {
                            flag = Boolean.valueOf(false);
                            res.put("message", "盒归档号或案卷号为空，请修改！");
                            logger.error("盒归档号或案卷号为空，请修改！");
                            break;
                        }


                    } else {
                        flag = Boolean.valueOf(false);
                        res.put("message", "册与盒类型不一致");
                        logger.error("册与盒类型不一致");
                        break;
                    }
                    if (ljId.compareTo(minLjid) < 0)
                        minLjid = ljId;
                    if (ljId.compareTo(maxLjid) > 0)
                        maxLjid = ljId;
                } else {
                    flag = Boolean.valueOf(false);
                    logger.error("该卷卷号类型与档案盒不一样！");
                    res.put("message", "该卷卷号类型与档案盒不一样！");
                    break;
                }
            } else {
                flag = Boolean.valueOf(false);
                logger.info("该册所在的卷还未封卷或已装盒！");
                res.put("message", "该册所在的卷还未封卷或已装盒！");
                break;
            }
        }
        if (flag.booleanValue()) {
            String archiveminCode = (String) boxDataMap.get("ARCHIVE_MIN_CODE");
            String archiveMaxCode = (String) boxDataMap.get("ARCHIVE_MAX_CODE");
            if (BasicStringUtil.isNotNullString(archiveminCode, archiveMaxCode)) {
                if (minLjid.compareTo(archiveminCode) > 0)
                    minLjid = archiveminCode;
                if (maxLjid.compareTo(archiveMaxCode) < 0)
                    maxLjid = archiveMaxCode;
            }
            String updateBoxArchiveSql = "update doc_box_wkbl  set BOX_YEAR='"+bookYear+"',ARCHIVE_MIN_CODE ='" + minLjid + "' , archive_max_code ='" + maxLjid + "' where box_id = '" + boxId + "'";
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateBoxArchiveSql)) {
                boolean updateCountFlag = dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_BOX_WKBL SET DOC_COUNT=(DOC_COUNT+" + books.length + "),BOX_FLAG=1 WHERE BOX_ID= '" + boxId + "' ");
                if (!flag.booleanValue() || !updateCountFlag) {
                    flag = Boolean.valueOf(false);
                    logger.info("更新数量失败,sql:UPDATE DOC_BOX_WKBL SET DOC_COUNT=(DOC_COUNT+" + books.length + "), BOX_FLAG=1 WHERE BOX_ID= '" + boxId + "'  ");
                    res.put("message", "更新数量失败！");
                }
            } else {
                logger.info("更新档号区间失败了！sql:" + updateBoxArchiveSql);
                res.put("message", "更新档号区间失败了！");
                flag = Boolean.valueOf(false);
            }
        }
        if (flag.booleanValue()) {
            res.put("message", "卷装盒操作成功");
            dbTran.commitTran();
        } else {
            dbTran.rollbackTran();
        }
        res.put("flag", flag);
        return res;
    }
}
