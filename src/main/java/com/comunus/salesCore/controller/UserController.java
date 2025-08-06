package com.comunus.salesCore.controller;

import java.text.ParseException;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.config.JwtTokenUtil;
import com.comunus.salesCore.exception.EmailIdNotFound;
import com.comunus.salesCore.model.APIErrorModel;
import com.comunus.salesCore.model.ChangePasswordRequest;
import com.comunus.salesCore.model.ChangeUserStatusRequest;
import com.comunus.salesCore.model.ForgotPasswordRequest;
import com.comunus.salesCore.model.ForgotPasswordResponse;
import com.comunus.salesCore.model.GetLeads;
import com.comunus.salesCore.model.GetUserCommonList;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.InvalidOtpException;
import com.comunus.salesCore.model.JwtResponse;
import com.comunus.salesCore.model.LoginRequest;
import com.comunus.salesCore.model.ProjectDetailsResponse;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.UserZone;
import com.comunus.salesCore.security.AuthProvider;
import com.comunus.salesCore.security.UserPrincipal;
import com.comunus.salesCore.service.UserService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
@Api
public class UserController {


	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private AuthProvider authProvider;
	
	@Autowired
	UserService userService;
	
	
	@Autowired
	ApplicationContext context;
	
	
	@PostMapping(path = "/login")
	@ApiOperation(value = "Login API")
	public ResponseEntity<Object> login( @RequestBody LoginRequest authenticationRequest,HttpServletResponse headerResponse) throws Exception {
		
		UsernamePasswordAuthenticationToken authObj = new UsernamePasswordAuthenticationToken(authenticationRequest.getUsername(), authenticationRequest.getPassword());
		authObj.setDetails(authenticationRequest);
		
	//	Authentication authentication = authProvider.authenticate(authObj);
	    ServiceResponseWrapperModel<Object> responseWrapper = new ServiceResponseWrapperModel<>();
		 Authentication authentication = null;
		    try {
		        // Attempt to authenticate the user
		        authentication = authProvider.authenticate(authObj);
		    } catch (BadCredentialsException e) {
		        // If authentication fails, return an error response with error code 1001
		        responseWrapper.setErrors(new APIErrorModel("1001", "Invalid credentials"));
		        return ResponseEntity.ok(responseWrapper);
		       // return new ResponseEntity<>(responseWrapper, HttpStatus.UNAUTHORIZED);
		    } catch (Exception e) {
		        // Handle any other exceptions and return a generic error message
		        responseWrapper.setErrors(new APIErrorModel("9999", "Invalid Credentials, Please try with Correct Credentials"));
		        return ResponseEntity.ok(responseWrapper);
		        //  return new ResponseEntity<>(responseWrapper, HttpStatus.UNAUTHORIZED);
		    }
		    
		log.info(authentication.getDetails());
		log.info(authentication.getPrincipal());
		UserPrincipal p = (UserPrincipal) authentication.getPrincipal();
		SecurityContextHolder.getContext().setAuthentication(authentication);

		final String token = jwtTokenUtil.generateToken(authentication);
		
		 // Wrap the response
	    JwtResponse jwtResponse = new JwtResponse(token, p.getId());
	    
	    responseWrapper.setData(jwtResponse);
	    responseWrapper.setErrors(new APIErrorModel("0000", "User Loged successfully "));

	    return ResponseEntity.ok(responseWrapper);
	    //  return new ResponseEntity<>(responseWrapper, HttpStatus.OK);
	}

		
	
	
	@PostMapping(path = "/saveUserDetails")
	public ResponseEntity<Object> saveUserDetails(@Valid @RequestBody com.comunus.salesCore.model.UserDetails userDetails) throws Exception{
		log.info(new JSONObject(userDetails));
		return ResponseEntity.ok(userService.save(userDetails));
	}
	@PostMapping(path = "/updateUserDetails")
	public ResponseEntity<Object> udpateUserDetails(@RequestBody com.comunus.salesCore.model.UserDetails userDetails) throws CustomException{
		log.info(new JSONObject(userDetails));
		return ResponseEntity.ok(userService.update(userDetails));
	}
	@PostMapping(path = "/changeUserStatus")
	public ResponseEntity<Object> changeUserStatus(@RequestBody ChangeUserStatusRequest changeUserStatus) throws CustomException{
		log.info(new JSONObject(changeUserStatus));
		return ResponseEntity.ok(userService.changeUserStatus(changeUserStatus));
	}
	@PostMapping(path = "/getUserDetails")
	public ResponseEntity<Object> getUserDetails(@RequestBody GetUserDetails getUserDetails) throws CustomException{
		log.info(new JSONObject(getUserDetails));
		return ResponseEntity.ok(userService.getUserDetails(getUserDetails));
	}
	@PostMapping(path = "/getUserCommonList")
	public ResponseEntity<Object> getUserCommonList(@RequestBody GetUserCommonList getUserCommonList) throws CustomException{
		log.info(getUserCommonList);
		return ResponseEntity.ok(userService.getUserCommonList(getUserCommonList));
	}
	@PostMapping(path = "/getAllUserDetails")
	public ResponseEntity<Object> getAllUserDetails() throws CustomException{
		return ResponseEntity.ok(userService.getAllUsers());
	}
	@PostMapping(path= "/forgotpassword")
	public ResponseEntity<Object> forgotPassword(@RequestBody ForgotPasswordRequest forgotPasswordRequest) throws CustomException, ParseException, EmailIdNotFound, MessagingException {
		log.info(new JSONObject(forgotPasswordRequest));
		return ResponseEntity.ok(userService.findyByEmailIdForgot(forgotPasswordRequest));
	}
	
	@PostMapping(path= "/updatePassword")
    public ResponseEntity<Object> updatePassword(@RequestBody ForgotPasswordRequest forgotPasswordRequest) throws Exception {
            log.info(new JSONObject(forgotPasswordRequest));
            return ResponseEntity.ok(userService.updatePasswordRequest(forgotPasswordRequest));
        }

	
	@PostMapping(path= "/changepassword")
	public ResponseEntity<Object> changepassword(@RequestBody ChangePasswordRequest changePasswordRequest) throws EmailIdNotFound, Exception {
		log.info("Inside Change password Req");
		log.info(new JSONObject(changePasswordRequest));
		return ResponseEntity.ok(userService.changePassword(changePasswordRequest));
	}
	
	
	@PostMapping(path = "/saveZoneDetails")
	public ResponseEntity<Object> saveZoneDetails(
			@Valid @RequestBody UserZone userZone) throws CustomException {
		log.info(new JSONObject(userZone));
		return ResponseEntity.ok(userService.Save(userZone));
	}
	
	@PostMapping(path = "/changeZoneStatus")
	public ResponseEntity<Object> changeZoneStatus(@RequestBody com.comunus.salesCore.model.UserZone userZone) throws CustomException {
	    return ResponseEntity.ok(userService.changeStatus(userZone));
	}
	
	@PostMapping(path = "/saveProjectDetails")
	public ResponseEntity<Object> saveProjectDetails(
			@Valid @RequestBody ProjectDetailsResponse projectDetailsResponse) throws CustomException {
		log.info(new JSONObject(projectDetailsResponse));
		return ResponseEntity.ok(userService.SaveProject(projectDetailsResponse));
		
	}
	
	@PostMapping(path = "/saveContactDetails")
	public ResponseEntity<Object> saveContact(
			@Valid @RequestBody com.comunus.salesCore.model.ContactForm contactForm) throws CustomException {
		log.info(new JSONObject(contactForm));
		return ResponseEntity.ok(userService.SaveContact(contactForm));
	}
	
	@PostMapping(path = "/getCompanydetails")
	public ResponseEntity<Object> getAllReminders() throws CustomException {
		log.info("Inside GetCompany Details Controller");
		
		return ResponseEntity.ok(userService.getCompanydata());
	}
	
	@PostMapping(path = "/getCompanyEmails")
	public ResponseEntity<Object> getAllEmails() throws CustomException {
		log.info("Inside getCompanyEmails Details Controller");
		
		return ResponseEntity.ok(userService.getCompanyEmails());
	}
	
	@PostMapping(path = "/getManagerByZone")
	public ResponseEntity<Object> getManagerByZone(@RequestBody com.comunus.salesCore.model.UserDetails userDetails)
	        throws CustomException {
	    log.info(new JSONObject(userDetails));
	    return ResponseEntity.ok(userService.getManagerByZone(userDetails));
	}
	
}
