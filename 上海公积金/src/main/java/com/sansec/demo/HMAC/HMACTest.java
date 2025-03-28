package com.sansec.demo.HMAC;
import java.security.Key;
import javax.crypto.Mac;
import com.sansec.demo.Symmertry.GenerateExternalKey;
import com.sansec.devicev4.util.BytesUtil;

//HMAC支持的算法 ：HMACSM3/HMACSHA1/HMACSHA224/HMACSHA256/HMACSHA384/HMACSHA512
public class HMACTest {
	public static void main(String[] args) throws Exception {
		//自定义数据的长度
		int datalen=128; 
		
		//待hmac计算的原文数据
		byte[] data = new byte[datalen];
		
		//hmac密钥算法
		String alg="SM4";
		
		//获得Key对象。可获取密码设备内部或使用外部产生的密钥，此示例临时采用外部产生的密钥，实际业务中应该从密码设备或其他途径获取
		int keysize=128;//外部密钥长度
		Key key = GenerateExternalKey.genExtKey(alg, keysize);
		//int keyIndex = 1;//内部密钥索引号码
		//Key key = GenerateInternalKey.genKey(alg,keyIndex);
		
		//HMAC算法支持：HMACSM3/HMACSHA1/HMACSHA224/HMACSHA256/HMACSHA384/HMACSHA512,在此以HMACSM3为例
		String macalg="HMACSM3";
		
		//实例化mac对象
		Mac mac = Mac.getInstance(macalg, "SwxaJCE");
		
		//初始化mac对象
		mac.init(key);

		//更新原文数据
		mac.update(data);

		//声明一个byte数组，存放mac计算的结果
		byte[] rawHmac = mac.doFinal();
		System.out.println("HMAC数据：" + BytesUtil.bytes2hex(rawHmac));
}
}
