package com.comunus.salesCore.security;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.LoginRequest;
import com.comunus.salesCore.model.UserDetails;
import com.comunus.salesCore.service.UserService;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Component
public class AuthProvider implements AuthenticationProvider {

	@Autowired
	UserService userservice;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		// TODO Auto-generated method stub

		String username = (String) authentication.getPrincipal();
		String password = (String) authentication.getCredentials();


		List<String> roles = new ArrayList<>();

		UserDetails userDetails = null;
		try {
			userDetails = userservice.findyByEmailId(new UserDetails(username));
			if (!userDetails.getPassword().equals(password)) {
				throw new BadCredentialsException("Invalid Credentials");
			}
			roles.add(userDetails.getRole());
			log.info(roles.stream().map(x -> new SimpleGrantedAuthority("ROLE_" + x)).collect(Collectors.toList()));
		} catch (CustomException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return new UsernamePasswordAuthenticationToken(
				UserPrincipal.create(userDetails, (LoginRequest) authentication.getDetails()), password,
				roles.stream().map(x -> new SimpleGrantedAuthority("ROLE_" + x)).collect(Collectors.toList()));
	}

	@Override
	public boolean supports(Class<?> authentication) {
		// TODO Auto-generated method stub
		return authentication.equals(UsernamePasswordAuthenticationToken.class);
	}

}
