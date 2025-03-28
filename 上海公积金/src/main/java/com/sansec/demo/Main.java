package com.sansec.demo;

import com.sansec.demo.HMAC.HMACTest;
import com.sansec.demo.Hash.TestHash;
import com.sansec.demo.RSA.TestRSA;
import com.sansec.demo.Random.TestRandom;
import com.sansec.demo.SM2.TestSM2;
import com.sansec.demo.Symmertry.TestSymmertry;

public class Main {

	public static void main(String[] args) throws Exception{
//		AddProvider.main(null);
		TestRSA.main(null);
		TestSM2.main(null);
		TestSymmertry.main(null);
		TestRandom.main(null);
		TestHash.main(null);
		HMACTest.main(null);
	
	}

}
