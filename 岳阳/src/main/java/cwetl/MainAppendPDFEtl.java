package cwetl;

import basic.BasicStringUtil;
import cwetl.pdf.JZPZGH;
import cwetl.util.BusUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public class MainAppendPDFEtl implements EtlCustomRunInterface {
    private static Logger logger = Logger.getLogger(MainAppendPDFEtl.class.getName());
    @Override
    public int etlRun(EtlField etlField) {
        logger.info("进入凭证固化erl程序...start...");
        String businessCode = "JZPZ01";

        Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);
        String doDate = (String) descMap.get("doDate");
        String cwMapStr = (String) descMap.get("cwMap");
        String testFlag = (String) descMap.get("test");


        List fileTypeList = BusUtil.initList(cwMapStr);
        /*//判断当前日期是否为当月最后一天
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

        if ((BasicStringUtil.isNotNullString(doDate)) && lastday) {
            fileTypeList = BusUtil.MakeBaobiaoFileType(fileTypeList);
        }*/

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfDbTran = new cnfDBExecuteTranMgr("yueyanggjj_xt");
        String fileType = "";

        for (int i = 0; i < fileTypeList.size(); i++) {
            fileType = (String) fileTypeList.get(i);

//            if (doDate.endsWith("20")) {
//                List tmpList = new ArrayList();
//
//                if (BusUtil.MakeBaobiaoFileType(tmpList).contains(fileType)) {
//                    doDate = BusUtil.getBeforeMonthDate(doDate);
//
//                    businessCode = "CAIWU_GH_BB";
//                }
//
//            }

            if (BusUtil.existData(fileType, businessCode, dbTran)) {
                    if ("JZPZ01".equals(fileType)) {
                        JZPZGH jzpzgh = new JZPZGH();
                            if (jzpzgh.ghTyjzpzSheetPdf(dbTran, cnfDbTran, doDate, businessCode, fileType)) {
                                System.out.println("ghTyjzpzSheetPdf");
                                logger.info("当天：" + doDate + " 记账凭证核对清单固化完成！");
                            }

                    }else if (createSheetPdf(dbTran, doDate,businessCode, (String) fileTypeList.get(i))) {
                        logger.info("当天：" + doDate + " 核对清单固化完成！");
                    }

            }else {
                System.out.println("业务类型不存在");
            }
        }

        return 0;
    }
    private boolean createSheetPdf(DBExecuteTranMgr dbTran, String doDate,String businessCode ,String fileType) {
        try {
            Class<?> c = Class.forName("cwetl.pdf." + fileType + "GH");
            Method method = c.getMethod("createPDF", new Class[]{DBExecuteTranMgr.class, String.class, String.class, String.class});
            return ((Boolean) method.invoke(c.newInstance(), new Object[]{dbTran, doDate, businessCode, fileType})).booleanValue();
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
