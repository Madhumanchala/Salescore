package com.comunus.salesCore.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.AuthorizationScope;
import springfox.documentation.service.GrantType;
import springfox.documentation.service.OAuth;
import springfox.documentation.service.ResourceOwnerPasswordCredentialsGrant;
import springfox.documentation.service.SecurityReference;
import springfox.documentation.service.SecurityScheme;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;


@Configuration
@EnableSwagger2
@SuppressWarnings("all")

public class SwaggerConfig implements WebMvcConfigurer {
	private static final String BEARER_AUTH="Authorization";;


	 	@Bean
	    public Docket api() {
	        return new Docket(DocumentationType.SWAGGER_2)
	                .select()
	                .apis(RequestHandlerSelectors.basePackage("com.comunus.salesCore.controller"))
	                .paths(PathSelectors.any())
	                .build();
//	                .apiInfo(apiInfo()); // Completely Optional
	    }
	 
	    private ApiInfo apiInfo() {
	        return new ApiInfoBuilder()
	                .title("Sales Application API")
	                .description("Demonstration of all write portal API")
	                .version("1.0")
	                .build();
	    }

	
//		private OAuth securitySchema() {
//			List<AuthorizationScope> authorizationScopeList = new ArrayList();
//
//			List<GrantType> grantTypes = new ArrayList();
//			GrantType creGrant = new ResourceOwnerPasswordCredentialsGrant("http://172.23.25.216/login/v1/init");
//			grantTypes.add(creGrant);
//
//			return new OAuth("oauth", authorizationScopeList, grantTypes);
//		}

	private SecurityReference bearerAuthReference() {
		return new SecurityReference(BEARER_AUTH, new AuthorizationScope[0]);
	}
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("swagger-ui.html")
				.addResourceLocations("classpath:/META-INF/resources/");

		registry.addResourceHandler("/webjars/**")
				.addResourceLocations("classpath:/META-INF/resources/webjars/");
	}}
