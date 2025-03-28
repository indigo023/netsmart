import basic.BasicStringUtil;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import java.io.File;

public class test {
    public static void main(String[] args) {
        String time = BasicStringUtil.getRandomTimeString(4);
        StringBuilder btime=new StringBuilder(time);

        System.out.println(btime);
        btime.insert(4,"-");
        btime.insert(7,"-");
        btime.insert(10,"-");
        btime.insert(13,"-");
        btime.insert(16,"-");
        System.out.println(btime);

        DataSource dataSource = new FileDataSource(new File("C:\\123.zip"));
        DataHandler  GDSJ=new DataHandler(dataSource);


    }
}
