package netsmart.sjdp;

import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class ShuJuDaPingEtl implements EtlCustomRunInterface {
    public static void main(String[] args) {
        LocalDateTime currentTime = LocalDateTime.now();
        System.out.println("当前时间为：" + currentTime);
    }


    @Override
    public int etlRun(EtlField etlField) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("wt");

        BasicLoadDbFileUtil dbAjFileUtil = new BasicLoadDbFileUtil(dbTran, ShuJuDaPingEtl.class.getName());

        Map<String, String> map = new HashMap();
        String id;
        String code;
        String name;
        String selAjSql = "select id,code,name from SHU_JU_DA_PING order by ID";

        if (dbAjFileUtil.loadDbData(selAjSql, 500)) {
            while (dbAjFileUtil.hasNext()) {
                try {
                    map = dbAjFileUtil.next();
                    id = map.get("ID");
                    code = map.get("CODE");
                    name = map.get("NAME");
                    Object[] methodArgs = {dbTran, cnfTran};
                    System.out.println("开始" + name);
                    //获取了 ShuJuDaPingService 类的 Class 对象
                    Class<?> myClass = Class.forName(ShuJuDaPingService.class.getName());
                    //通过调用 newInstance() 方法创建了一个 ShuJuDaPingService 类的实例对象 myClassInstance
                    Object myClassInstance = myClass.newInstance();
                    //从数据库中获取了一个方法名称
                    String methodName = code;
                    //并通过 getDeclaredMethod() 方法获取了该方法的 Method 对象。这个方法对象包含了该方法的所有信息，例如方法名、参数类型、返回值类型等等。
                    Method method = myClass.getDeclaredMethod(methodName);
                    //使用 invoke() 方法调用了该方法，并将 myClassInstance 作为该方法的调用者。这个方法调用会执行 ShuJuDaPingService 类中对应的方法，并返回该方法的返回值。如果该方法没有返回值，则返回值为 null 。
                    Object result = method.invoke(myClassInstance);
//                String res = BasicInterfaceUtil.RunMethodReturnString(ShuJuDaPingService.class.getName(), code, null);
                    String res = result.toString();
                    if (BasicStringUtil.isNotNullString(res)) {
                        if (dbTran.ExecuteUpdateOnlyoneSQL("update SHU_JU_DA_PING set value ='" + res + "' where id ='" + id + "' and code='" + code + "'")) {
                            System.out.println("更新" + name + "成功！");
                        } else {
                            System.out.println("更新" + name + "失败！");
                        }
                    } else {
                        System.out.println(name + "返回结果为空！");
                    }
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                } catch (InstantiationException e) {
                    e.printStackTrace();
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                } catch (NoSuchMethodException e) {
                    e.printStackTrace();
                } catch (InvocationTargetException e) {
                    e.printStackTrace();
                }
            }
        }


        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    LocalDateTime currentTime = LocalDateTime.now();
                    System.out.println("开始获取网厅实时增长档案数量,当前时间:" + currentTime);
                    //获取了 ShuJuDaPingService 类的 Class 对象
                    Class<?> myClass = Class.forName(ShuJuDaPingService.class.getName());
                    //通过调用 newInstance() 方法创建了一个 ShuJuDaPingService 类的实例对象 myClassInstance
                    Object myClassInstance = myClass.newInstance();
                    //从数据库中获取了一个方法名称
                    String methodName = "getWangTingDangTian";
                    //并通过 getDeclaredMethod() 方法获取了该方法的 Method 对象。这个方法对象包含了该方法的所有信息，例如方法名、参数类型、返回值类型等等。
                    Method method = myClass.getDeclaredMethod(methodName);
                    //使用 invoke() 方法调用了该方法，并将 myClassInstance 作为该方法的调用者。这个方法调用会执行 ShuJuDaPingService 类中对应的方法，并返回该方法的返回值。如果该方法没有返回值，则返回值为 null 。
                    Object result = method.invoke(myClassInstance);
//                String res = BasicInterfaceUtil.RunMethodReturnString(ShuJuDaPingService.class.getName(), code, null);
                    String res = result.toString();
                    if (BasicStringUtil.isNotNullString(res)) {
                        if (dbTran.ExecuteUpdateOnlyoneSQL("update SHU_JU_DA_PING set value ='" + res + "' where id ='7' and code='getWangTingDangTian'")) {
                            System.out.println("更新获取网厅实时增长档案数量成功！");
                        } else {
                            System.out.println("更新获取网厅实时增长档案数量失败！");
                        }
                    } else {
                        System.out.println("获取网厅实时增长档案数量，返回结果为空！");
                    }
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                } catch (InstantiationException e) {
                    e.printStackTrace();
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                } catch (NoSuchMethodException e) {
                    e.printStackTrace();
                } catch (InvocationTargetException e) {
                    e.printStackTrace();
                }
            }
        }, 0, 180000);


        return 1;

    }
}
