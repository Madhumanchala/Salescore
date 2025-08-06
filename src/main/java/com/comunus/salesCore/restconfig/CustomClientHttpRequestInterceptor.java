package com.comunus.salesCore.restconfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;

import lombok.extern.log4j.Log4j2;


@Log4j2
public class CustomClientHttpRequestInterceptor implements ClientHttpRequestInterceptor {
	
	private static final Logger logger = LoggerFactory.getLogger(CustomClientHttpRequestInterceptor.class);
	private String serviceName;
	

    
    public CustomClientHttpRequestInterceptor(String serviceName1) {
		super();
		serviceName=serviceName1;
	}

	@Override
	public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
			throws IOException {
		ClientHttpResponse response =null;
		try {
		log.info("request.getURI().toString():"+request.getURI().toString());
		
		log.info("new String(body, StandardCharsets.UTF_8):"+new String(body, StandardCharsets.UTF_8));
		logRequest(request, body);
		response = execution.execute(request, body);
		
		logResponse(response);
		}catch(Exception ex) {
			logger.error("error ", ex);	
		}
		
		
		return response;
	}
    /**
     * @param request
     * @param body
     * @throws IOException
     */
    private void logRequest(HttpRequest request, byte[] body) throws IOException {

    	if (request!=null) {
    		log.info("===========================Request Begin================================================");
    		log.info("URI         : {}", request.getURI());
    		HttpMethod method = request.getMethod();
			log.info("Method      : {}", method);
    		log.info("Headers     : {}", request.getHeaders());
    		
    		if (method!=null && method.equals(HttpMethod.POST)) {
    			log.info("Request Body: {}", new String(body,StandardCharsets.UTF_8));
    		}
    		log.info("==========================Request End====================================================");
    	}
    }

    /**
     * @param response
     * @throws IOException
     */
    private void logResponse(ClientHttpResponse response) throws IOException {

        log.info("============================Response Begin==========================================");
        log.info("Status code  : {}", response.getStatusCode());
        log.info("Status text  : {}", response.getStatusText());
        log.info("Headers      : {}", response.getHeaders());
        log.info("Response body: {}", StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8));
        log.info("=======================Response End=================================================");
    }

}
