package util;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RQBJDX {
    public static void main(String[] args) throws ParseException {

        String beginTime=new String("2021-07-27 17:34");
        String endTime=new String("2021-07-27 17:34:32");

        //直接用Date自带方法before()和after()比较

        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        Date sd1=df.parse(beginTime);
        System.out.println(sd1);
        Date sd2=df.parse(endTime);
        System.out.println(endTime);
        System.out.println(beginTime);

        System.out.println(sd1.before(sd2));
        System.out.println(sd1.after(sd2));

        //用String的compareTo()方法：

        Integer i=beginTime.compareTo(endTime);

        System.out.println(i);

        //返回正值是代表左侧日期大于参数日期，反之亦然，日期格式必须一致
    }
}
