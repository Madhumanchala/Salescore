package com.comunus.salesCore.config;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
 
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
 
@Component
public class CorsFilter extends OncePerRequestFilter {
 
    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest,
                                    HttpServletResponse httpServletResponse,
                                    FilterChain filterChain)
                                    throws ServletException, IOException {
    	httpServletResponse.setHeader("Access-Control-Allow-Origin", httpServletRequest.getHeader("Origin") );
    	httpServletResponse.setHeader("Access-Control-Allow-Methods", "POST,PUT,DELETE,GET,OPTIONS");
    	httpServletResponse.setHeader("Access-Control-Max-Age", "3600");
    	httpServletResponse.setHeader("Access-Control-Allow-Headers", "*");
    	httpServletResponse.setHeader("Access-Control-Expose-Headers", "Authorization");
    	if ("OPTIONS".equals(httpServletRequest.getMethod())) {
    		httpServletResponse.setStatus(HttpServletResponse.SC_OK);
    	} else {
    		filterChain.doFilter(httpServletRequest, httpServletResponse);
    	}
    }
    
}
