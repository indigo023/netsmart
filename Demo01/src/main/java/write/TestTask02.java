package write;

import basic.BasicFormatUtil;
import basic.BasicParamString;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;

import java.util.Map;

public class TestTask02
{

    public static void main(String[] args)
    {
//       事务控制变量
        boolean status=true;
//       所有LOAN_MAIN_AJXX的记录
        Map ajxxOldMap;
//        原AJ_CODE的值
        String oldAjCode;
//        数据库序列的自增值
        String sequence;
//        查询表的联合主键AJ_NO的值
        String ajNo;
//        组合AJ_YEAR，AJ_BRANCH，AJ_TYPE，AJ_NO的新AJ_CODE
        String newAjCode;

//      初始化数据库
        CopyAjxxJnxx.init();

        DBExecuteTranMgr mgr = new DBExecuteTranMgr();

        String selectAjxx="SELECT AJ_CODE, AJ_NAME, AJ_YEAR, AJ_DATE, AJ_TYPE, AJ_BRANCH, AJ_NO, AJ_ONEEVENT, AJ_SAVETIME, AJ_DESC, AJ_FILE, AJ_JNXXPAGE, AJ_ROOM, AJ_SCANBRANCH, AJ_SCANMAN, AJ_SCANDATE, FLAG, HANDTAKE_WKBL, BOX_WKBL, BOX_DOC_POS, AJ_HREF, FIELD01, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD16, FIELD17, FIELD18, FIELD19, FIELD20, FIELD21, FIELD22, FIELD23, FIELD24, FIELD25, FIELD26, FIELD27, FIELD28, FIELD29, FIELD30, BACKUP_FLAG, AJ_FLOW, AJ_SHARE_ID, AJ_CHECKFLAG, UPDATE_TIME, CREATE_TIME, NUMBER01, VER_STRING, DOC_DOCCODE, CHECK_DESC, CHECK_FLAG, DEL_FLAG, EXT_NUMBER, WS_AJ_NAME, WS_AJ_NO, BUSINESS_CODE, ARCHIVE_FLAG, HANDTAKE_NUM, AJ_LINK_CODE, BACKUP_TIME, TYPE_ENCODING " +
                "FROM LOAN_MAIN_AJXX";

        BasicLoadDbDynamicFileUtil dynamicFileUtil = new BasicLoadDbDynamicFileUtil(mgr,TestTask02.class.getName());
//      查询AJXX的sql
        if (dynamicFileUtil.loadDbData(selectAjxx, 1000))
        {
            while (dynamicFileUtil.hasNext()) {
//              获取下一个值存储到Map
                ajxxOldMap = dynamicFileUtil.next();
//              取出旧的AJ_CODE存储备用
                oldAjCode = (String) ajxxOldMap.get("AJ_CODE");
//              获得LOAN_MAIN_AJXX的sequence
                sequence = databaseIDMgr.getSequence(mgr,"S_LOAN_MAIN_AJXX_CSP");
//              补足五位
                ajNo = BasicFormatUtil.getFormatString(sequence, "fillleft,5,0");
//              生成新的AJ_CODE
                newAjCode=ajxxOldMap.get("AJ_YEAR")+(String) ajxxOldMap.get("AJ_BRANCH")+ajxxOldMap.get("AJ_TYPE")+ajNo;

                if (mgr.beginTran("com.wangzhi.day05.TestTask02"))
                {
//                  插入到数据库
                    if (getAjxxInsertSql(mgr, ajxxOldMap,newAjCode))
                    {
//                      传入旧的AJ_CODE查询所有JNXX表数据，-传入新的AJ_CODE用于插入数据JNXX表，执行JnxxInsertData
                        status = JnxxInsertData(mgr, oldAjCode, newAjCode);
                    }else {
                        status=false;
                    }

                    if (status)
                    {
                        System.out.println("执行成功，事务提交!");
                        mgr.commitTran();
                    }else {
                        System.out.println("执行失败，事务回滚!");
                        mgr.roolbackTran();
                    }
                }
            }
        }
    }


    /**
     * @param mgr DBExecuteTranMgr
     * @param ajxxOldMap  AJXX的表记录
     * @return  返回一条插入语句
     */
    public static boolean getAjxxInsertSql(DBExecuteTranMgr mgr, Map ajxxOldMap, String newAjCode)
    {
//      将这个新的AJ_CODE替换到ajxxMap中的旧AJ_CODE
        ajxxOldMap.put("AJ_CODE",newAjCode);

//      定义插入LOAN_MAIN_AJXX_CSP的sql模板
        String ajxxSql="INSERT INTO LOAN_MAIN_AJXX_CSP " +
                "(AJ_CODE, AJ_NAME, AJ_YEAR, AJ_DATE, AJ_TYPE, AJ_BRANCH, AJ_NO, AJ_ONEEVENT, AJ_SAVETIME, AJ_DESC, AJ_FILE, AJ_JNXXPAGE, AJ_ROOM, AJ_SCANBRANCH, AJ_SCANMAN, AJ_SCANDATE, FLAG, HANDTAKE_WKBL, BOX_WKBL, BOX_DOC_POS, AJ_HREF, FIELD01, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD16, FIELD17, FIELD18, FIELD19, FIELD20, FIELD21, FIELD22, FIELD23, FIELD24, FIELD25, FIELD26, FIELD27, FIELD28, FIELD29, FIELD30, BACKUP_FLAG, AJ_FLOW, AJ_SHARE_ID, AJ_CHECKFLAG, UPDATE_TIME, CREATE_TIME, NUMBER01, VER_STRING, DOC_DOCCODE, CHECK_DESC, CHECK_FLAG, DEL_FLAG, EXT_NUMBER, WS_AJ_NAME, WS_AJ_NO, BUSINESS_CODE, ARCHIVE_FLAG, HANDTAKE_NUM, AJ_LINK_CODE, BACKUP_TIME, TYPE_ENCODING) " +
                "VALUES" +
                "('{:AJ_CODE}', '{:AJ_NAME}', '{:AJ_YEAR}', '{:AJ_DATE}', '{:AJ_TYPE}', '{:AJ_BRANCH}', '{:AJ_NO}', {:AJ_ONEEVENT}, {:AJ_SAVETIME}, '{:AJ_DESC}', {:AJ_FILE}, {:AJ_JNXXPAGE}, '{:AJ_ROOM}', '{:AJ_SCANBRANCH}', '{:AJ_SCANMAN}', '{:AJ_SCANDATE}',{:FLAG}, '{:HANDTAKE_WKBL}', '{:BOX_WKBL}', '{:BOX_DOC_POS}', {:AJ_HREF}, '{:FIELD01}', '{:FIELD02}', '{:FIELD03}', '{:FIELD04}', '{:FIELD05}', '{:FIELD06}', '{:FIELD07}', '{:FIELD08}', '{:FIELD09}', '{:FIELD10}', '{:FIELD11}', '{:FIELD12}', '{:FIELD13}', '{:FIELD14}', '{:FIELD15}', '{:FIELD16}', '{:FIELD17}', '{:FIELD18}', '{:FIELD19}', '{:FIELD20}', '{:FIELD21}', '{:FIELD22}', '{:FIELD23}', '{:FIELD24}', '{:FIELD25}', '{:FIELD26}', '{:FIELD27}', '{:FIELD28}', '{:FIELD29}', '{:FIELD30}','{:BACKUP_FLAG}', {:AJ_FLOW}, '{:AJ_SHARE_ID}', '{:AJ_CHECKFLAG}',  to_date('{:UPDATE_TIME}', 'yyyy-mm-dd hh24:mi:ss'), to_date('{:CREATE_TIME}', 'yyyy-mm-dd hh24:mi:ss'), {:NUMBER01}, {:VER_STRING}, '{:DOC_DOCCODE}', '{:CHECK_DESC}', '{:CHECK_FLAG}', '{:DEL_FLAG}', {:EXT_NUMBER}, '{:WS_AJ_NAME}', '{:WS_AJ_NO}', '{:BUSINESS_CODE}', {:ARCHIVE_FLAG}, '{:HANDTAKE_NUM}', '{:AJ_LINK_CODE}', '{:BACKUP_TIME}', '{:TYPE_ENCODING}')";
//      生成插入LOAN_MAIN_AJXX_CSP的sql
        String ajxxInsertSql = BasicParamString.getParseString(ajxxSql, ajxxOldMap);

        return mgr.ExecuteUpdateOnlyoneSQL(ajxxInsertSql);
    }


    /**
     * 传入旧的AJ_CODE查询所有JNXX表数据，-传入新的AJ_CODE用于插入数据JNXX表，执行JnxxInsertData
     * @param mgr DBExecuteTranMgr
     * @param oldAjCode     传入旧的AJ_CODE查询所有JNXX表数据
     * @param newAjCode     传入新的AJ_CODE用于插入数据JNXX表
     * @return  执行JnxxInsertData，返回执行结果----true或者false
     */
    public static boolean JnxxInsertData(DBExecuteTranMgr mgr, String oldAjCode, String newAjCode)
    {
        boolean status=true;
//        生成的jnxx的sql
        String jnxxInsertSql;
//        查询语句
        String selectJnxx="SELECT AJ_CODE, JNXX_NO, ITEM_ORDER, AJ_YEAR, AJ_TYPE, AJ_BRANCH, AJ_ONEEVENT, JNXX_DATE, JNXX_DOCNO, JNXX_TITLE, JNXX_PAPER, JNXX_DESC, JNXX_PAGES, JNXX_PAGESNO, FILE_NUM, DOC_SIZE, SVR_CODE, VOLUME_ID, DOC_FLAG, IMAGE_FLAG, PROCESS_FLAG, MODIFY_FLAG, MODIFY_MAN, MODIFY_TIME, FIELD01, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, AJ_LINK_CODE, SHARE_AJ_CODE, SHARE_JNXX_NO, SHARE_FILE_NUM, SHARE_USE_FLAG, SHARE_OWNER_FLAG, SHARE_INIT_FLAG " +
                "FROM  " +
                "WHERE AJ_CODE="+oldAjCode;
        //  定义JNXX的sql语句模板
        String jnxxSql="INSERT INTO _CSP (AJ_CODE, JNXX_NO, ITEM_ORDER, AJ_YEAR, AJ_TYPE, AJ_BRANCH, AJ_ONEEVENT, JNXX_DATE, JNXX_DOCNO, JNXX_TITLE, JNXX_PAPER, JNXX_DESC, JNXX_PAGES, JNXX_PAGESNO, FILE_NUM, DOC_SIZE, SVR_CODE, VOLUME_ID, DOC_FLAG, IMAGE_FLAG, PROCESS_FLAG, MODIFY_FLAG, MODIFY_MAN, MODIFY_TIME, FIELD01, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, AJ_LINK_CODE, SHARE_AJ_CODE, SHARE_JNXX_NO, SHARE_FILE_NUM, SHARE_USE_FLAG, SHARE_OWNER_FLAG, SHARE_INIT_FLAG)\n" +
                "VALUES" +
                "('{:AJ_CODE}', {:JNXX_NO}, {:ITEM_ORDER}, '{:AJ_YEAR}', '{:AJ_TYPE}', '{:AJ_BRANCH}', {:AJ_ONEEVENT}, '{:JNXX_DATE}', '{:JNXX_DOCNO}', '{:JNXX_TITLE}', {:JNXX_PAPER}, '{:JNXX_DESC}', {:JNXX_PAGES}, {:JNXX_PAGESNO}, {:FILE_NUM}, {:DOC_SIZE}, '{:SVR_CODE}', {:VOLUME_ID}, {:DOC_FLAG}, {:IMAGE_FLAG}, {:PROCESS_FLAG}, {:MODIFY_FLAG}, '{:MODIFY_MAN}', to_date('{:MODIFY_TIME}', 'yyyy-mm-dd hh24:mi:ss'), '{:FIELD01}', '{:FIELD02}', '{:FIELD03}', '{:FIELD04}', '{:FIELD05}', '{:FIELD06}', '{:FIELD07}', '{:FIELD08}', '{:FIELD09}', '{:FIELD10}', '{:FIELD11}', '{:AJ_LINK_CODE}', '{:SHARE_AJ_CODE}',{:SHARE_JNXX_NO}, {:SHARE_FILE_NUM},{:SHARE_USE_FLAG}, {:SHARE_OWNER_FLAG},{:SHARE_INIT_FLAG})";

        Map JnxxMap = mgr.ExecuteSelectAllSQL(selectJnxx);

        for (int i=1;i<JnxxMap.size();i++)
        {
//          使用AJXX表的AJ_CODE来查询JNXX对应的值
            Map jnxxOneMap = (Map) JnxxMap.get(String.valueOf(i));

            //  替换AJ_CODE和JNXX_NO
            jnxxOneMap.put("AJ_CODE",newAjCode);

            //  生成JNXX的sql语句模板
            jnxxInsertSql= BasicParamString.getParseString(jnxxSql, jnxxOneMap);

//          执行插入并判断是否成功
            if (!mgr.ExecuteUpdateOnlyoneSQL(jnxxInsertSql))
            {
                status = false;
                System.out.println("有一条sql插入失败，请检查_CSP表，旧的AJ_CODE为"+oldAjCode+"\nsql语句是："+jnxxInsertSql);
                break;
            }
        }
        return status;
    }

}
