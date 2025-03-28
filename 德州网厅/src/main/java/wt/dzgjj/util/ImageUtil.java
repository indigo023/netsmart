package wt.dzgjj.util;

import basic.BasicStringUtil;
import org.apache.commons.codec.binary.Base64;
import sun.misc.BASE64Encoder;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.*;

public class ImageUtil {
    public static void main(String[] args) throws IOException {
        //2.jpg:指纹  1.jpg：签字笔迹
        // 重新调整b.png尺寸 生成d.png
        //changeSize("C:\\Users\\admin\\Desktop\\dzcs\\qianzi\\2.jpg", "C:\\Users\\admin\\Desktop\\dzcs\\qianzi\\3.jpg", 394, 288, false);
        //  changeSize("C:\\Users\\admin\\Desktop\\dzcs\\qianzi\\2.jpg", "C:\\Users\\admin\\Desktop\\dzcs\\qianzi\\3.jpg", 10, 10, false);
        // 合并a.png+d.png->c.png
        mergeImage("C:\\Users\\admin\\Desktop\\dzcs\\qianzi\\1.jpg", "C:\\Users\\admin\\Desktop\\dzcs\\qianzi\\2.jpg", "C:\\Users\\admin\\Desktop\\dzcs\\qianzi\\4.jpg");
    }

    /**
     * 功能描述: <br>
     * 〈调整图像到固定大小〉
     *
     * @param srcImageFile  源图像文件地址
     * @param descImageFile 缩放后的图像地址
     * @param width         缩放后的宽度
     * @param height        缩放后的高度
     * @param isPadding     是否补白
     */
    public final static void changeSize(String srcImageFile, String descImageFile, int width, int height, boolean isPadding) {
        try {
            // 缩放比例
            double ratio = 0.0;
            File file = new File(srcImageFile);
            BufferedImage bufferedImage = ImageIO.read(file);
            Image image = bufferedImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            // 计算缩放比例
            if (bufferedImage.getHeight() > bufferedImage.getWidth()) {
                ratio = (new Integer(height)).doubleValue() / bufferedImage.getHeight();
            } else {
                ratio = (new Integer(width)).doubleValue() / bufferedImage.getWidth();
            }
            AffineTransformOp op = new AffineTransformOp(AffineTransform.getScaleInstance(ratio, ratio), null);
            image = op.filter(bufferedImage, null);

            // 是否需要补白
            if (isPadding) {
                BufferedImage tempBufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics2d = tempBufferedImage.createGraphics();
                graphics2d.setColor(Color.white);
                graphics2d.fillRect(0, 0, width, height);
                if (width == image.getWidth(null)) {
                    graphics2d.drawImage(image, 0, (height - image.getHeight(null)) / 2, image.getWidth(null), image.getHeight(null), Color.white, null);
                } else {
                    graphics2d.drawImage(image, (width - image.getWidth(null)) / 2, 0, image.getWidth(null), image.getHeight(null), Color.white, null);
                }
                graphics2d.dispose();
                image = tempBufferedImage;
            }
            ImageIO.write((BufferedImage) image, "png", new File(descImageFile));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Rectangle calculatorRotatedSize(Rectangle src, int angel) {
        if (angel >= 90) {
            if (angel / 90 % 2 == 1) {
                int temp = src.height;
                src.height = src.width;
                src.width = temp;
            }
            angel %= 90;
        }
        double r = Math.sqrt((src.height * src.height + src.width * src.width)) / 2.0D;
        double len = 2.0D * Math.sin(Math.toRadians(angel) / 2.0D) * r;
        double angel_alpha = (Math.PI - Math.toRadians(angel)) / 2.0D;
        double angel_dalta_width = Math.atan(src.height / src.width);
        double angel_dalta_height = Math.atan(src.width / src.height);
        int len_dalta_width = (int) (len * Math.cos(Math.PI - angel_alpha - angel_dalta_width));
        int len_dalta_height = (int) (len * Math.cos(Math.PI - angel_alpha - angel_dalta_height));
        int des_width = src.width + len_dalta_width * 2;
        int des_height = src.height + len_dalta_height * 2;
        return new Rectangle(new Dimension(des_width, des_height));
    }

    public static BufferedImage rotateImage(BufferedImage bufferedImage, int angel, String blankImgFilePath) throws IOException {
        if (bufferedImage == null)
            return null;
        if (angel < 0)
            angel += 360;
        int imageWidth = bufferedImage.getWidth(null);
        int imageHeight = bufferedImage.getHeight(null);
        Rectangle rectangle = calculatorRotatedSize(new Rectangle(new Dimension(imageWidth, imageHeight)), angel);
        int type = bufferedImage.getColorModel().getTransparency();
        BufferedImage newImage = null;
        newImage = new BufferedImage(rectangle.width, rectangle.height, type);
        Graphics2D graphics = newImage.createGraphics();
        graphics.translate((rectangle.width - imageWidth) / 2, (rectangle.height - imageHeight) / 2);
        graphics.rotate(Math.toRadians(angel), (imageWidth / 2), (imageHeight / 2));
        if (BasicStringUtil.isNotNullString(blankImgFilePath))
            graphics.drawImage(ImageIO.read(new File(blankImgFilePath)), 0, 0, null);
        graphics.drawImage(bufferedImage, null, null);
        return newImage;
    }

    /**
     * 功能描述: <br>
     * 〈利用画布生成新的图片〉
     *
     * @param backImage 背景图文件地址
     * @param srcImage  前景图文件地址
     * @param descImage 生成图文件地址
     * @return
     */
    public static void mergeImage(String backImage, String srcImage, String descImage) {
        try {
            int offset = 0;
            BufferedImage backBufferedImage = ImageIO.read(new File(backImage));
            BufferedImage srcBufferedImage = ImageIO.read(new File(srcImage));
            // 输出图片宽度
            int width = backBufferedImage.getWidth() + offset;
            // 输出图片高度
            int height = backBufferedImage.getHeight() + offset;
            System.out.println("width:" + width + "--height:" + height);
            BufferedImage descBufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_4BYTE_ABGR);
            Graphics2D graphics2d = (Graphics2D) descBufferedImage.getGraphics();
            graphics2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            // 往画布上添加图片,并设置边距
            graphics2d.drawImage(backBufferedImage, null, 0, 0);
            //graphics2d.drawImage(srcBufferedImage, null, 175, 175);
            //graphics2d.drawImage(srcBufferedImage, null, 50, 10);
            graphics2d.drawImage(srcBufferedImage, null, 0, 0);
            graphics2d.dispose();
            // 输出新图片
            ImageIO.write(descBufferedImage, "png", new File(descImage));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*
     * base64转文件
     * */
    public static void base64ToFile(String base64Str, String targetFilePath) {
        byte[] buffer = Base64.decodeBase64(base64Str);
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(targetFilePath);
            out.write(buffer);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (null != out) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /*
     * 文件转base64
     * */
    public static String getFileStr(String filePath) {
        InputStream in = null;
        byte[] data = null;
        // 读取文件字节数组
        try {
            in = new FileInputStream(filePath);
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                in.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // 对字节数组Base64编码
        BASE64Encoder encoder = new BASE64Encoder();
        // 返回 Base64 编码过的字节数组字符串
        return encoder.encode(data);
    }
}
