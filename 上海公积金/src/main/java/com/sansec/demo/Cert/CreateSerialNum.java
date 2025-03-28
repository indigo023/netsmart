package com.sansec.demo.Cert;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class CreateSerialNum {
	public static BigInteger createSerialNum() {

		SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmssSSS");
		//声明一个新的时间
		String newtime = format.format(Calendar.getInstance().getTime());
		//声明一个新的随机数
		String newrandom = String.valueOf((int) (Math.random() * 100) + 1);

		return BigInteger.valueOf(Long.valueOf(newtime + newrandom).longValue());
	}

}
