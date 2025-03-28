package netsmart.ajgather.test;

import com.itextpdf.text.DocumentException;
import netsmart.ajgather.service.addFileSyUtil;

import java.io.*;

public class ShuiYinTest {
    public static void main(String[] args) {
        String name = "C:\\Users\\indigo\\Desktop\\321.pdf";
        String filepath = "C:\\Users\\indigo\\Desktop\\321.pdf";
        String newfilepath="C:\\Users\\indigo\\Desktop\\3211.pdf";

        String sy = "邢台市住房公积金管理中心";

        if (name.endsWith(".pdf") || name.endsWith(".PDF")) {
            BufferedOutputStream bos;
            try {
                bos = new BufferedOutputStream(new FileOutputStream(new File(newfilepath)));

                try {
                    try {
                        addFileSyUtil.setWatermark(bos, filepath, sy);
                    } catch (DocumentException e) {
                        e.printStackTrace();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }

        } else if (name.endsWith(".jpg") || name.endsWith(".JPG") || name.endsWith(".jpeg") || name.endsWith(".JPEG") || name.endsWith(".png")
                || name.endsWith(".PNG")) { //图片
            addFileSyUtil.ImageByText(sy, filepath, newfilepath, -30);

        }


    }
}
