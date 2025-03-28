package util;

import basic.BasicFileUtil;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.codec.binary.Base64;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class uploadFileUtil {

    private static double getAccuracy(long size) {
        double accuracy;
        if (size < 900L) {
            accuracy = 0.9D;
        } else if (size < 2047L) {
            accuracy = 0.85D;
        } else if (size < 3275L) {
            accuracy = 0.82D;
        } else {
            accuracy = 0.8D;
        }

        return accuracy;
    }
	/**
     * 上传文件到服务器
     * @param file 需要上传的文件
     * @param RequestURL 文件服务器的rul
     * @return  返回响应的内容
     */
	
    public static String uploadFile(File file, String RequestURL) throws IOException {
        String result = null;
        // 边界标识 随机生成
        String BOUNDARY = "letv";
        String PREFIX = "--", LINE_END = "\r\n";
        // 内容类型
        String CONTENT_TYPE = "multipart/form-data";

        try {
            System.out.println(RequestURL);
            URL  url = new URL(RequestURL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setReadTimeout(100*1000);
            conn.setConnectTimeout(100*1000);
            // 允许输入流
            conn.setDoInput(true);
            // 允许输出流
            conn.setDoOutput(true);
            // 不允许使用缓存
            conn.setUseCaches(false);
            // 请求方式
            conn.setRequestMethod("POST");
            // 设置编码
            conn.setRequestProperty("Charset", "utf-8");
            conn.setRequestProperty("connection", "keep-alive");
            conn.setRequestProperty("Content-Type", CONTENT_TYPE + ";boundary="
                    + BOUNDARY);
            if (file != null) {
                /**
                 * 当文件不为空，把文件包装并且上传
                 */
                DataOutputStream dos = new DataOutputStream(
                        conn.getOutputStream());
                StringBuffer sb = new StringBuffer();
                sb.append(PREFIX);
                sb.append(BOUNDARY);
                sb.append(LINE_END);
                /**
                 * 这里重点注意： name里面的值为服务器端需要key 只有这个key 才可以得到对应的文件
                 * filename是文件的名字，包含后缀名的 比如:abc.png
                 */
                sb.append("Content-Disposition: form-data; name=\"file\"; filename=\""
                        + file.getName() + "\"" + LINE_END);
                sb.append("Content-Type: application/ctet-stream" + LINE_END);
                sb.append(LINE_END);
                dos.write(sb.toString().getBytes());
                InputStream is = new FileInputStream(file);
                byte[] bytes = new byte[1024 * 1024];
                int len = 0;
                while ((len = is.read(bytes)) != -1) {
                    dos.write(bytes, 0, len);
                }
                is.close();
                dos.write(LINE_END.getBytes());
                byte[] end_data = (PREFIX + BOUNDARY + PREFIX + LINE_END)
                        .getBytes();
                dos.write(end_data);
                dos.flush();
                /**
                 * 获取响应码 200=成功 当响应成功，获取响应的流
                 */
                System.out.println( "request success");
                InputStream input = conn.getInputStream();
                StringBuffer sb1 = new StringBuffer();
                int ss;
                while ((ss = input.read()) != -1) {
                    sb1.append((char) ss);
                }
                result = sb1.toString();
                result = new String(result.getBytes("iso8859-1"), "utf-8");
                System.out.println("result : " + result);
                dos.close();
                input.close();
                conn.disconnect();
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return result;
    }
    // 文件转换为base64
    private static String fileToBase64(File file) {
        Base64 encoder = new Base64();
        FileInputStream fin = null;
        BufferedInputStream bin = null;
        ByteArrayOutputStream baos = null;
        BufferedOutputStream bout = null;

        try {
            fin = new FileInputStream(file);
            bin = new BufferedInputStream(fin);
            baos = new ByteArrayOutputStream();
            bout = new BufferedOutputStream(baos);
            byte[] buffer = new byte[1024];

            for (int len = bin.read(buffer); len != -1; len = bin.read(buffer)) {
                bout.write(buffer, 0, len);
            }

            bout.flush();
            byte[] bytes = baos.toByteArray();
            String var10 = encoder.encodeAsString(bytes);
            return var10;
        } catch (FileNotFoundException var20) {
            var20.printStackTrace();
        } catch (IOException var21) {
            var21.printStackTrace();
        } finally {
            try {
                fin.close();
                bin.close();
                bout.close();
            } catch (IOException var19) {
                var19.printStackTrace();
            }

        }

        return null;
    }
   //压缩图片
    public static byte[] compressPicForScale(byte[] imageBytes, long desFileSize, String imageId) {
        if (imageBytes != null && imageBytes.length > 0 && (long) imageBytes.length >= desFileSize * 1024L) {
            long srcSize = (long) imageBytes.length;
            System.out.println(srcSize);
            double accuracy = getAccuracy(srcSize / 1024L);

            try {
                while ((long) imageBytes.length > desFileSize * 1024L) {
                    ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes);
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream(imageBytes.length);
                    Thumbnails.of(new InputStream[]{inputStream}).scale(accuracy).outputQuality(accuracy).toOutputStream(outputStream);
                    imageBytes = outputStream.toByteArray();
                }

                System.out.println("【图片压缩】imageId={" + imageId + "} | 图片原大小={" + srcSize / 1024L + "}kb | 压缩后大小={" + imageBytes.length / 1024 + "}kb");
            } catch (Exception var10) {
            }

            return imageBytes;
        } else {
            return imageBytes;
        }
    }
       //压缩文件
    public static void zipFiles(String filePath, List srcfile, File zipfile) {
        byte[] buf = new byte[1024];

        try {
            ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zipfile));

            for (int i = 0; i < srcfile.size(); ++i) {
                System.out.println((String) srcfile.get(i));
                File file = new File((String) srcfile.get(i));
                FileInputStream in = new FileInputStream(BasicFileUtil.getMakeFilePath(filePath, file.getName()));
                out.putNextEntry(new ZipEntry(file.getName()));

                int len;
                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }

                out.closeEntry();
                in.close();
            }

            out.close();
            System.out.println("压缩完成.");
        } catch (Exception var10) {
            var10.printStackTrace();
        }

    }
}
