package com.comunus.salesCore.restconfig;

import java.io.IOException;

import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.DefaultResponseErrorHandler;

import lombok.extern.log4j.Log4j2;


@Log4j2
public class CustomRestErrorHandler extends DefaultResponseErrorHandler{

    @Override
    public void handleError(ClientHttpResponse response) throws IOException {

       log.error("Rest ErrorCode: {}",response.getStatusCode()+" Error body: "+response.getBody());
    }
}
