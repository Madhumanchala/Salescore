package com.comunus.salesCore.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.service.UserService;


@Service
public class CustomUserDetailsService implements UserDetailsService {
	
	@Autowired
	UserService userService;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// TODO Auto-generated method stub
		
		UserPrincipal principal = null;
		try {
			com.comunus.salesCore.model.UserDetails user = userService.findyByEmailId(new com.comunus.salesCore.model.UserDetails(username));
		} catch (CustomException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//		principal = UserPrincipal.create(null, null)
		return principal;
	}
	
	@Transactional
	public  UserDetails loadUserById(UserPrincipal userPrincipal) throws UsernameNotFoundException {
		
		return userPrincipal;
	}

}
