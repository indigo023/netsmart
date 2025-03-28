import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class dateTest {
    public static void main(String[] args) {
        //oldDateStr是你传入的年份（前台的时间戳）

        DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String oldDateStr = "2022-01-01 11:11:11";
        Date date = null;
        try {
            date = df.parse(oldDateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        DateFormat df2 = new SimpleDateFormat("yyyy");
        DateFormat df3 = new SimpleDateFormat("yyyyMMdd");

        String year2 = df3.format(date);


        String year = df2.format(date);

        System.out.println(year);
        System.out.println(year2);

    }
}
