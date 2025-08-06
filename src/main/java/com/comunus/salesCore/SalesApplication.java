package com.comunus.salesCore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.PropertySources;

@SpringBootApplication
//@PropertySources({@PropertySource(value= "file:/C:/Users/comunus186/Music/salesCore.properties",ignoreResourceNotFound = true)})
//@PropertySources({@PropertySource(value = "file:${catalina.base}/salesCore.properties", ignoreResourceNotFound = true)})
public class SalesApplication {

	public static void main(String[] args) {
		SpringApplication.run(SalesApplication.class, args);
	}

}
