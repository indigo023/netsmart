package test;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class tiquTest {
	public static void main(String[] args) throws IOException {
		//创建读取文本字符流
		InputStreamReader isr = new InputStreamReader(new FileInputStream("C:\\Users\\panhaopeng\\Desktop\\catalina.out"), "UTF-8");
		BufferedReader in = new BufferedReader(isr);
		//行对象
		String line = "";
		//保存需要的数据
		String str="";
		//循环遍历每行内容，截取需要的数据
		while((line = in.readLine())!=null)
		{
			if(line.indexOf("uploadCaFile接收参数：")>-1) {
				str+=line.substring(line.indexOf("uploadCaFile接收参数：[")+1)+"\n";
			}
		}
		if(!"".equals(str)) {
			System.out.println(str);
		}
	}

}
