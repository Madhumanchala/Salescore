package com.comunus.salesCore.service;

import java.text.ParseException;
import java.util.List;

import javax.mail.MessagingException;

import org.springframework.stereotype.Service;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.config.InvalidOTPID;
import com.comunus.salesCore.exception.EmailIdNotFound;
import com.comunus.salesCore.model.ChangePasswordRequest;
import com.comunus.salesCore.model.ChangeUserStatusRequest;
import com.comunus.salesCore.model.ChangeUserStatusResponse;
import com.comunus.salesCore.model.ClientManagerDetails;
import com.comunus.salesCore.model.ContactForm;
import com.comunus.salesCore.model.ForgotPasswordRequest;
import com.comunus.salesCore.model.ForgotPasswordResponse;
import com.comunus.salesCore.model.GetUserCommonList;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.GetUserDetailsResponse;
import com.comunus.salesCore.model.ProjectDetailsResponse;
import com.comunus.salesCore.model.Reminder;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.UserCommonList;
import com.comunus.salesCore.model.UserDetails;
import com.comunus.salesCore.model.UserListResponse;
import com.comunus.salesCore.model.UserZone;

@Service
public interface UserService {

	public ServiceResponseWrapperModel<UserDetails> save(UserDetails userDetails) throws CustomException, MessagingException, Exception;
	public ServiceResponseWrapperModel<UserDetails> update(UserDetails userDetails) throws CustomException;
	public ServiceResponseWrapperModel<ChangeUserStatusResponse> changeUserStatus(ChangeUserStatusRequest changeUserRequest) throws CustomException;
	public ServiceResponseWrapperModel<GetUserDetailsResponse> getUserDetails(GetUserDetails getUserDetails) throws CustomException;
	public UserDetails findyByEmailId(UserDetails userDetails) throws CustomException;
	
	public ServiceResponseWrapperModel<List<UserListResponse>> getAllUsers() throws CustomException;
	public ServiceResponseWrapperModel<UserCommonList> getUserCommonList(GetUserCommonList getUserCommonList) throws CustomException;
	
	public ServiceResponseWrapperModel<ForgotPasswordResponse> findyByEmailIdForgot(ForgotPasswordRequest forgotPasswordRequest) throws CustomException, ParseException,EmailIdNotFound, MessagingException;
	public ServiceResponseWrapperModel<ForgotPasswordResponse> updatePasswordRequest(ForgotPasswordRequest forgotPasswordRequest) throws CustomException, InvalidOTPID, Exception;
	public ServiceResponseWrapperModel<ForgotPasswordResponse> changePassword(ChangePasswordRequest changePasswordRequest) throws CustomException, ParseException,EmailIdNotFound, MessagingException, Exception;

	
	public ServiceResponseWrapperModel<UserZone> Save(UserZone userZone) throws CustomException;
	
	public ServiceResponseWrapperModel<UserZone> changeStatus(UserZone userZone) throws CustomException;

	public ServiceResponseWrapperModel<ProjectDetailsResponse> SaveProject(ProjectDetailsResponse projectDetailsResponse) throws CustomException;
	
	public ServiceResponseWrapperModel<ContactForm> SaveContact(ContactForm contactForm) throws CustomException;

	public ServiceResponseWrapperModel<List<ContactForm>> getCompanydata() throws CustomException;
	
	public ServiceResponseWrapperModel<List<ContactForm>> getCompanyEmails() throws CustomException;
	
	public ServiceResponseWrapperModel<List<UserDetails>> getManagerByZone(UserDetails userDetails) throws CustomException;



}
