package com.comunus.salesCore.config;
	
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
	
	@Autowired
	CustomRestTemplateCustomizer restTemplateCustomizer;
	
	public RestTemplate getRestTemplateInstance( Long timeOut) {
		RestTemplateBuilder builder= new RestTemplateBuilder(restTemplateCustomizer);
        RestTemplate customTemplate = builder
                .setConnectTimeout(Duration.ofMillis(timeOut))
                .setReadTimeout(Duration.ofMillis(timeOut))
                .build();
        
        customTemplate.setRequestFactory(new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory()));
        customTemplate.setMessageConverters(getMessageConverters());
        

		return customTemplate;
	}
	
	@Bean
	public RestTemplate getrestTemplate()
	{
		RestTemplate restTemplate = new RestTemplate();
		restTemplate.getMessageConverters().add(0, new  StringHttpMessageConverter(StandardCharsets.UTF_8));
		return restTemplate;
		
	}
	
	
	private List<HttpMessageConverter<?>> getMessageConverters() {
	    List<HttpMessageConverter<?>> converters =  new ArrayList<>();
	    MappingJackson2HttpMessageConverter  mappingJackson = new MappingJackson2HttpMessageConverter();
	    mappingJackson.setSupportedMediaTypes(Arrays.asList(MediaType.ALL));
	    converters.add(mappingJackson);
	    
	    return converters;

	}
}
