package com.comunus.salesCore.config;

import java.lang.annotation.Annotation;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.extern.log4j.Log4j2;

/**
 * <p> This class contains all the application related configurations. </p>
 * 
 * @author Comunus
 *
 */
@Log4j2
@Configuration
@EnableAsync
public class AppConfig {
	
	@Autowired
	JdbcTemplate jdbcTemplate;

	/**
	 * <p> This method return customized RestTemplate.</p>
	 * @return RestTemplate
	 */
	@Bean
    public RestTemplate restTemplate(CustomRestTemplateCustomizer restTemplateCustomizer) {
		RestTemplateBuilder builder= new RestTemplateBuilder(restTemplateCustomizer);
        RestTemplate customTemplate = builder
                .setConnectTimeout(Duration.ofMillis(3000))
                .setReadTimeout(Duration.ofMillis(3000))
                .build();
        customTemplate.setRequestFactory(new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory()));
        customTemplate.setMessageConverters(getMessageConverters());
        
        return customTemplate;
    }
	
	/**
	 * <p>This returns list of HttpMessage converter.</p>
	 * @return List<HttpMessageConverter<?>> 
	 */
	
	

	
	private List<HttpMessageConverter<?>> getMessageConverters() {
	    List<HttpMessageConverter<?>> converters =  new ArrayList<>();
	    MappingJackson2HttpMessageConverter  mappingJackson = new MappingJackson2HttpMessageConverter();
	    mappingJackson.setSupportedMediaTypes(Arrays.asList(MediaType.ALL));
	    converters.add(mappingJackson);
	    mappingJackson.setObjectMapper(getObjectMapper());
	    //for xml response type
	    MappingJackson2XmlHttpMessageConverter xmlConverter =  new MappingJackson2XmlHttpMessageConverter();
		xmlConverter.setSupportedMediaTypes(Arrays.asList(MediaType.APPLICATION_XML));
//		xmlConverter.setObjectMapper(getXmlMapper());
		converters.add(xmlConverter);
		converters.add(new Converter());
		ResourceConverter r=new ResourceConverter();
		converters.add(r);
	    return converters;
	}
	
	/**
	 * <p> Return customize objectmapper to handle json type response.</p>
	 * @return ObjectMapper
	 */
	@Bean
	public ObjectMapper getObjectMapper() {
		 	ObjectMapper mapper = new ObjectMapper();
		    Annotation rootAnnotation = mapper.getTypeFactory().getClass().getAnnotation(JsonRootName.class);
		    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		    mapper.configure(DeserializationFeature.UNWRAP_ROOT_VALUE, Objects.nonNull(rootAnnotation));
		    mapper.registerModule(new JavaTimeModule());
		    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
		    return mapper;
	}
	
	/**
	 * <p>To handle xml formatted response.</p>
	 * @return XmlMapper
	 */
//	public  XmlMapper getXmlMapper() {
//		    JacksonXmlModule xmlModule = new JacksonXmlModule();
//	        xmlModule.setDefaultUseWrapper(false);
//	        XmlMapper xmlMapper = new XmlMapper(xmlModule);
//	        xmlMapper.configure(SerializationFeature.INDENT_OUTPUT, true);
//	        return xmlMapper;
//	        
//	}
	
	
	@Bean
	public MessageSource messageSource() {
	    ReloadableResourceBundleMessageSource messageSource
	      = new ReloadableResourceBundleMessageSource();
	    
	    messageSource.setBasename("classpath:messages");
	    messageSource.setDefaultEncoding("UTF-8");
	    return messageSource;
	}
	
	@Bean
	public LocalValidatorFactoryBean getValidator() {
	    LocalValidatorFactoryBean bean = new LocalValidatorFactoryBean();
	    bean.setValidationMessageSource(messageSource());
	    return bean;
	}
	
//	@Bean
//	public JavaMailSender getMailSender() {
//		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
//		//mailSender.setHost("mail.comunus.in");
//		//mailSender.setPort(465);
//		mailSender.setUsername("hrmsbuddy@comunus.in");
//		mailSender.setPassword("2bXyC53NaygS");
//
//		Properties javaMailProperties = new Properties();
//		javaMailProperties.put("mail.smtp.host", "mail.comunus.in"); //optional, defined in SMTPTransport
//		javaMailProperties.put("mail.smtp.auth", "true");
//		javaMailProperties.put("mail.smtp.socketFactory.port", "465");
//		javaMailProperties.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
//		javaMailProperties.put("mail.smtp.port", "587");
//		mailSender.setJavaMailProperties(javaMailProperties);
//		return mailSender;
//	}
	
	public void configureHttpMessageCodecs(ServerCodecConfigurer configurer) {
		configurer.defaultCodecs().maxInMemorySize(500 * 1024);

		System.out.println("************************* Max Size *********************************************");

	}
	
	

}
