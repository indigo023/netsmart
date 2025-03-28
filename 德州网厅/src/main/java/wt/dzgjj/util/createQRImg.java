package wt.dzgjj.util;

import basic.BasicFileUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Hashtable;

public class createQRImg {
    private static final int BLACK = -16777216;

    private static final int WHITE = -1;

    public static void createQRImg(String ajCode, String qrUrl, String tempPath) {
        int width = 298;
        int height = 298;
        String format = "jpg";
        Hashtable hints = new Hashtable();
        hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
        try {
            BitMatrix bitMatrix = (new MultiFormatWriter()).encode(qrUrl, BarcodeFormat.QR_CODE, width, height, hints);
            String outFilePath = BasicFileUtil.getMakeFilePath(tempPath, ajCode + "." + format);
            File outputFile = new File(outFilePath);
            writeToFile(bitMatrix, format, outputFile);
        } catch (WriterException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static BufferedImage toBufferedImage(BitMatrix matrix) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        BufferedImage image = new BufferedImage(width, height,
                1);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++)
                image.setRGB(x, y, matrix.get(x, y) ? -16777216 : -1);
        }
        return image;
    }

    public static void writeToFile(BitMatrix matrix, String format, File file) throws IOException {
        BufferedImage image = toBufferedImage(matrix);
        if (!ImageIO.write(image, format, file))
            throw new IOException("Could not write an image of format " +
                    format + " to " + file);
    }

    public static void writeToStream(BitMatrix matrix, String format, OutputStream stream) throws IOException {
        BufferedImage image = toBufferedImage(matrix);
        if (!ImageIO.write(image, format, stream))
            throw new IOException("Could not write an image of format " + format);
    }

    public static void main(String[] args) throws Exception {
        String text = "张*\n123123";
        int width = 400;
        int height = 400;
        String format = "jpg";
        Hashtable<EncodeHintType, String> hints = new Hashtable<>();
        hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
        BitMatrix bitMatrix = (new MultiFormatWriter()).encode(text,
                BarcodeFormat.QR_CODE, width, height, hints);
        File outputFile = new File("d:" + File.separator + "new.jpg");
        writeToFile(bitMatrix, format, outputFile);
    }
}
