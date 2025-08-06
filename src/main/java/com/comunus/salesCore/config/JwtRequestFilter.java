package com.comunus.salesCore.config;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.comunus.salesCore.security.CustomUserDetailsService;
import com.comunus.salesCore.security.UserPrincipal;
import com.comunus.salesCore.service.JwtUserDetailsService;

import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
public class JwtRequestFilter extends OncePerRequestFilter {

	@Autowired
	private CustomUserDetailsService customUserDetailsService;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		final String requestTokenHeader = request.getHeader("Authorization");
		final String domainName = "localhost";//request.getHeader("domainName");
		log.info(request.getRequestURI());
	//	log.info(request.getRequestURL());
		if (domainName == null) {
			log.info("Inside if condition!!!!!!!!!!!!!!!!");
			response.setStatus(401);

		} else {
			log.info("Inside else ondition!!!!!!!!!!!!!!!!");
			String username = null;
			String jwtToken = null;
			// JWT Token is in the form "Bearer token". Remove Bearer word and get only the
			// Token
			if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
				jwtToken = requestTokenHeader.substring(7);
				try {
					username = jwtTokenUtil.getUsernameFromToken(jwtToken);
				} catch (IllegalArgumentException e) {
					System.out.println("Unable to get JWT Token");
				} catch (ExpiredJwtException e) {
					System.out.println("JWT Token has expired");
				}
			} else {
				logger.warn("JWT Token does not begin with Bearer String");
				
			}

			// Once we get the token validate it.
			if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

				// UserDetails userDetails = customUserDetailsService.loadUserByUsername
				// (username);
				UserPrincipal userPrincipal = jwtTokenUtil.getJWT(jwtToken);

				UserDetails ud = customUserDetailsService.loadUserById(userPrincipal);

				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(ud, null,
						ud.getAuthorities());
				authentication.setDetails(new WebAuthenticationDetails(request));

				String token = jwtTokenUtil.generateToken(authentication);
				SecurityContextHolder.getContext().setAuthentication(authentication);

				response.setHeader("auth", token);

			}
			chain.doFilter(request, response);
		}
	    }
	

}
