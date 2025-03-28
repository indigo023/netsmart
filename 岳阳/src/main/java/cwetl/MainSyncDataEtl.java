package cwetl;

import basic.BasicStringUtil;
import cwetl.sync.CWJZPZ;
import cwetl.util.BusUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public class MainSyncDataEtl implements EtlCustomRunInterface {
    private static Logger logger = Logger.getLogger(MainSyncDataEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("进入同步全部数据etl程序...start...");
        String businessCode = "JZPZ01";
        Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);
        String doDate = (String) descMap.get("doDate");
        String cwMapStr = (String) descMap.get("cwMap");
        String testFlag = (String) descMap.get("test");


        System.out.println(cwMapStr);


       /* if (!BusUtil.MarkPerDay(doDate, cwMapStr)) {
            logger.info("程序异常，在每天记录大表单日期时，失败了");
        }*/

        List fileTypeList = BusUtil.initList(cwMapStr);

       /* //判断当前日期是否为当月最后一天
        String stn = doDate.replaceAll("(.{4})", "$1-");
        String stni = stn.replaceAll("(.{7})", "$1-");
        String newdate = stni.substring(0,stni.length()-1);
        Calendar calendar = Calendar.getInstance();

        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
        boolean lastday ;
        Date date = null;
        try {
            date = sf.parse(newdate);
            String format = sf.format(date);
            //打印Date
            System.out.println(format);

            calendar.setTime(date);
            calendar.set(Calendar.DATE,(calendar.get(Calendar.DATE)+1));
             lastday = calendar.get(Calendar.DAY_OF_MONTH) == 1;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

        //月固化
        if ((BasicStringUtil.isNotNullString(doDate)) && lastday)
        {
            System.out.println("进行月固化获取数据");
            fileTypeList = BusUtil.MakeBaobiaoFileType(fileTypeList);
        }*/

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfDbTran = new cnfDBExecuteTranMgr("yueyanggjj_xt");
        String fileType = "";

        for (int i = 0; i < fileTypeList.size(); i++) {
            fileType = (String) fileTypeList.get(i);


            if (BusUtil.existData(fileType, businessCode, dbTran)) {
                if ("true".equals(testFlag)) {
                    DBExecuteMgr.ExecuteUpdateSQL("DELETE FROM BS_" + fileType + "_FLOAT WHERE doDate = '" + doDate + "'");
                    DBExecuteMgr.ExecuteUpdateSQL("DELETE FROM BS_" + fileType + "_FORM  WHERE doDate = '" + doDate + "'");
                }
                System.out.println("财务代码：" + fileType);

                if ("JZPZ01".equals(fileType)) {
                    System.out.println("开始获取记账凭证相关数据---");
                    if (new CWJZPZ().syncSheetFloatData(dbTran, cnfDbTran, doDate)) {
                        System.out.println("当天: " + doDate + "财务数据吗，" + fileType + ",同步完成");
                    }
                } else if (syncSheetFloatData(dbTran, cnfDbTran, doDate, fileType)) {
                    if (syncSheetGridData(dbTran, cnfDbTran, doDate, fileType)) {
                        logger.info("当天：" + doDate + " 财务数据，" + fileType + "，同步完成！");
                    }
                }

            } else {
                System.out.println("业务类不存在");
            }

        }

        logger.info("进入同步全部数据etl程序...end...");
        return 1;
    }

    private boolean syncSheetFloatData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate, String fileType) {
        try {
            Class c = Class.forName("cwetl.sync." + fileType);
            Method method = c.getMethod("syncSheetFloatData", new Class[]{DBExecuteTranMgr.class, cnfDBExecuteTranMgr.class, String.class});
            return ((Boolean) method.invoke(c.newInstance(), new Object[]{dbTran, cnfDbTran, doDate})).booleanValue();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (InstantiationException e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean syncSheetGridData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate, String fileType) {
        try {
            Class c = Class.forName("cwetl.sync." + fileType);
            Method method = c.getMethod("syncSheetGridData", new Class[]{DBExecuteTranMgr.class, cnfDBExecuteTranMgr.class, String.class});
            return ((Boolean) method.invoke(c.newInstance(), new Object[]{dbTran, cnfDbTran, doDate})).booleanValue();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (InstantiationException e) {
            e.printStackTrace();
        }

        return false;
    }
}
