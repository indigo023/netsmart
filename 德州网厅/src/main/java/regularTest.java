import basic.BasicFileUtil;
import wt.dzgjj.util.ImageUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class regularTest {
    public static void main(String[] args) {
        String str = "50010119961226923x";
        String pattern = "\\d{17}[\\d|x]|\\d{15}";

        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(str);
        System.out.println(m.matches());

        String outFileName = BasicFileUtil.getSingleFileName(".jpg");

        System.out.println(outFileName);
        String imgFilePath = "G:\\图片\\123465.jpg";
        System.out.println(rotateImage(imgFilePath));
    }


    private static String rotateImage(String imgFilePath) {
        String outFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(imgFilePath), "rotate.png");
        InputStream is;
        BufferedImage bi;
        BufferedImage bo2;
        try {
            is = new FileInputStream(imgFilePath);
            bi = ImageIO.read(is);
            bo2 = ImageUtil.rotateImage(bi, 90, "");
            ImageIO.write(bo2, "png", new File(outFilePath));
            is.close();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return outFilePath;
    }
}
