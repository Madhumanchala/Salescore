package com.comunus.salesCore.utility;

import org.springframework.stereotype.Component;

@Component
public class DomainSpliter {
	
	
	public String splitDomain(String str)
	{
		String domain=null;
		
		int dotIndex = str.indexOf(".");

	        // Get the first part (comunus)
		 domain = str.substring(0, dotIndex);
		 
		 System.out.println("DomainSpliter ============= Domian is ========"+domain);
		return domain;
	}
	
//	public static void main(String[] args) {
//		
//		
//		DomainSpliter ds=new DomainSpliter();
//		
//		String splitDomain = ds.splitDomain("comunus.mysalestracker.in");
//		
//		System.out.println(splitDomain);
//		
//	}

}
