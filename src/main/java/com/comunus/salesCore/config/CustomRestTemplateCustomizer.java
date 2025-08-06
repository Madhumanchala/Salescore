package com.comunus.salesCore.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.comunus.salesCore.restconfig.CustomRestErrorHandler;


/**
 * <p>
 * This class is used to add interceptors and other configuration details with
 * restTemplate.</
 * 
 * @author Comunus
 */
@Component
public class CustomRestTemplateCustomizer implements RestTemplateCustomizer {

	
	@Value("${spring.application.name}")
	private String serviceName;
	
	@Override
	public void customize(RestTemplate restTemplate) {
		restTemplate.setErrorHandler(new CustomRestErrorHandler());
	}
	

}
