package netsmart.picexif;

import com.drew.imaging.jpeg.JpegMetadataReader;
import com.drew.imaging.jpeg.JpegProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.MetadataException;
import com.drew.metadata.Tag;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class exiftest
{

	public static void main(String[] args) throws IOException, JpegProcessingException, MetadataException
	{
		File file = new File("E:\\tempdata\\ywgjj\\20220524191817.jpg");
		Map map = new HashMap();
		Metadata metadata = JpegMetadataReader.readMetadata(file);
		Iterator directories = metadata.getDirectoryIterator();
		while (directories.hasNext()) {
		      Directory directory = (Directory)directories.next();
		      // iterate through tags and print to System.out
		      Iterator tags = directory.getTagIterator();
		      while (tags.hasNext()) {
		          Tag tag = (Tag)tags.next();
		          // use Tag.toString()
//		          System.out.println(tag.toString());
		          System.out.format( "[%s] - %s = %s\n", directory.getName(), tag.getTagName().toUpperCase().replace(" ", "_").replace("/", "_"), tag.getDescription());
		          map.put(tag.getTagName().toUpperCase().replace(" ", "_").replace("/", "_"), tag.getDescription());
		      }
		}
		// 打印照片信息
		System.out.println("----"+map+"-----");
        printPicExifInfo(map);
	}
	
	public static Map getExifData(String filePathName){
		Map dataMap = new HashMap();
		File file = new File(filePathName);
		try
		{
			Metadata metadata = JpegMetadataReader.readMetadata(file);
			Iterator directories = metadata.getDirectoryIterator();
			while (directories.hasNext()) {
			      Directory directory = (Directory)directories.next();
			      // iterate through tags and print to System.out
			      Iterator tags = directory.getTagIterator();
			      while (tags.hasNext()) {
			          Tag tag = (Tag)tags.next();
//			          System.out.format( "[%s] - %s = %s\n", directory.getName(), tag.getTagName(), tag.getDescription());
			          dataMap.put(tag.getTagName().toUpperCase().replace(" ", "_").replace("/", "_").replace("-", "_"), tag.getDescription());
			      }
			}
		} catch (JpegProcessingException e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (MetadataException e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return dataMap;
	}
//	
	private static void printPicExifInfo(Map<String, String> map) {
        String[] strings = new String[]{"Date/Time", "Compression", "Image Width", "Image Height", "Make", "Model", "Software","GPS Version ID", "GPS Latitude",
        		"GPS Longitude", "GPS Altitude", "GPS Time-Stamp", "GPS Date Stamp",
                "ISO Speed Ratings", "Exposure Time", "Exposure Mode", "F-Number", "Focal Length", "Color Space", "File Source", "Scene Type","Max Aperture Value"};
        String[] names = new String[]{"图片拍摄时间", "压缩格式", "图像宽度", "图像高度", "拍摄手机", "型号", "手机系统版本号","gps版本", "经度", "纬度", "高度", "UTC时间戳", "gps日期",
                "iso速率", "曝光时间", "曝光模式", "光圈值", "焦距", "图像色彩空间", "文件源", "场景类型","最大光圈值"};
        for (int i = 0; i < strings.length; i++) {
            if (map.containsKey(strings[i])) {
                System.out.println(names[i] + "  " + strings[i] + " : " + map.get(strings[i]));
            }
        }

	}
	
//	/***
//     * 经纬度坐标格式转换（* °转十进制格式）
//     * @param gps
//     */
//    public static double latLng2Decimal(String gps) {
//        String a = gps.split("°")[0].replace(" ", "");
//        String b = gps.split("°")[1].split("'")[0].replace(" ", "");
//        String c = gps.split("°")[1].split("'")[1].replace(" ", "").replace("\"", "");
//        double gps_dou = Double.parseDouble(a) + Double.parseDouble(b) / 60 + Double.parseDouble(c) / 60 / 60;
//        return gps_dou;
//    }
	
}
