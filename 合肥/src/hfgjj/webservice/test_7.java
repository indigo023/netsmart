package hfgjj.webservice;

import com.cloopen.rest.sdk.utils.encoder.BASE64Decoder;
import com.cloopen.rest.sdk.utils.encoder.BASE64Encoder;
import org.apache.log4j.Logger;

import java.io.*;

public class test_7 
{

	private static Logger logger = Logger.getLogger(test_7.class.getName());

	public static void main(String[] args) throws Exception
	{

		String str = "<?xml version=\"1.0\" encoding=\"utf-8\"?><flzlGD><field01>201407020460001327x1</field01><person><signperson><sfzh>429004199922222222</sfzh><xingming>HUANGXING</xingming><sfbm>01</sfbm></signperson></person></flzlGD>";
		BASE64Encoder be = new BASE64Encoder();
		String encode = be.encode(str.getBytes());
		encode = encode.replaceAll("[\\s*\t\n\r]", "");
		
		System.out.println("获取到的请求参数为,这个方法可以把xml内容转base64：" + encode);
		
		

		BASE64Decoder bd = new BASE64Decoder();
		byte[] decodeBuffer = bd.decodeBuffer(encode);
		String destr = new String(decodeBuffer);
		System.out.println("-------------"+destr);
		
		
	}

	

	private static byte[] toByteArray(Object obj)
	{
		byte[] bytes = null;
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		try
		{
			ObjectOutputStream oos = new ObjectOutputStream(bos);
			oos.writeObject(obj);
			oos.flush();
			bytes = bos.toByteArray();
			oos.close();
			bos.close();
		} catch (IOException ex)
		{
			ex.printStackTrace();
		}
		return bytes;
	}

	private static byte[] getBytes(String filePath)
	{
		byte[] buffer = null;
		try
		{
			File file = new File(filePath);
			FileInputStream fis = new FileInputStream(file);
			ByteArrayOutputStream bos = new ByteArrayOutputStream(1000);
			byte[] b = new byte[1000];
			int n;
			while ((n = fis.read(b)) != -1)
			{
				bos.write(b, 0, n);
			}
			fis.close();
			bos.close();
			buffer = bos.toByteArray();
		} catch (FileNotFoundException e)
		{
			e.printStackTrace();
		} catch (IOException e)
		{
			e.printStackTrace();
		}
		return buffer;
	}

	public static void saveFile(String filePathName, byte[] data) throws Exception
	{
		if (data != null)
		{
			String filepath = filePathName;
			File file = new File(filepath);
			if (file.exists())
			{
				file.delete();
			}
			FileOutputStream fos = new FileOutputStream(file);
			fos.write(data, 0, data.length);
			fos.flush();
			fos.close();
		}
	}



}
