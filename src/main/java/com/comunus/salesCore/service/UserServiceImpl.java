package com.comunus.salesCore.service;

import java.security.SecureRandom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import com.comunus.salesCore.utility.AESUtility;
import com.comunus.salesCore.utility.DomainSpliter;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Repository;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.config.EmailUtility;
import com.comunus.salesCore.exception.EmailIdNotFound;
import com.comunus.salesCore.exception.OtpNotFound;
import com.comunus.salesCore.model.APIErrorModel;
import com.comunus.salesCore.model.ChangePasswordRequest;
import com.comunus.salesCore.model.ChangeUserStatusRequest;
import com.comunus.salesCore.model.ChangeUserStatusResponse;
import com.comunus.salesCore.model.ContactForm;
import com.comunus.salesCore.model.ForgotPasswordRequest;
import com.comunus.salesCore.model.ForgotPasswordResponse;
import com.comunus.salesCore.model.GetUserCommonList;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.GetUserDetailsResponse;
import com.comunus.salesCore.model.InvalidOtpException;
import com.comunus.salesCore.model.Manager;
import com.comunus.salesCore.model.ProjectDetailsResponse;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.UserCommonList;
import com.comunus.salesCore.model.UserCountry;
import com.comunus.salesCore.model.UserDetails;
import com.comunus.salesCore.model.UserListResponse;
import com.comunus.salesCore.model.UserRole;
import com.comunus.salesCore.model.UserZone;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Repository
public class UserServiceImpl implements UserService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	HttpServletRequest request;

	@Autowired
	ApplicationContext context;
	
	private static String mailUserName;
	
	@Autowired
	DomainSpliter domainSpliter;
	
	@Autowired
	private EmailUtility emailUtility;

	private static final long OTP_EXPIRATION_TIME = 2 * 60 * 1000; // 5 minutes in milliseconds

	@Override
	public ServiceResponseWrapperModel<UserDetails> save(UserDetails userDetails) throws Exception {
		
		ServiceResponseWrapperModel<UserDetails> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		
		String alphanumericChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
		SecureRandom random = new SecureRandom();
		StringBuilder password = new StringBuilder(7); // Length of 7

		// Generate the password
		for (int i = 0; i < 7; i++) {
		    int index = random.nextInt(alphanumericChars.length());
		    password.append(alphanumericChars.charAt(index)); // Append random character
		}

		// Convert to string
		String generatedPassword = password.toString();
		System.out.println("Generated Password: " + generatedPassword);
		userDetails.setPassword(AESUtility.encrypt(generatedPassword));
	//	userDetails.setPassword(generatedPassword);

		
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(userDetails))
				.addValue("flag", "I");
		
		 String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);

		if ((Integer) out.get("sp_status") == 0) {

			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : d) {
				userDetails.setId((Integer) map.get("ID"));
			}
			
			String Pass = userDetails.getPassword();
			String decriptedpass = AESUtility.decrypt(Pass);
			String emailId = userDetails.getEmailId();
			
			
//			MimeMessage message = mailSender.createMimeMessage();
//			message.setSubject("Welcome to Sales Application - Your Account Details");
//			MimeMessageHelper helper;
//			helper = new MimeMessageHelper(message, true);
//			helper.setFrom("hrmsbuddy@comunus.in");
//			helper.setTo(emailId);
//			//log.info(emailId);
//			helper.setText("Dear " + userDetails.getFirstName()
//					+ ",\n\nYour account has been successfully created, and you can now log in to our system. Below are your login details:"
//					+ ".\n\nUsername : " + userDetails.getEmailId()
//					+ ".\nPassword : " + decriptedpass
//					
//					+ ".\n\nTo access your account, please visit: http://mysalestracker.in/ "
//					
//						+ ".\nFor security reasons, we request you to change your password After your first login."
//					 + ".\n\nBest Regards,\nTeam Sales.");
//			log.info("After setTo emailto : ");
//			try {
//				mailSender.send(message);
//			} catch (Exception e) {
//				e.printStackTrace();
//			}
			
//			String body="Dear " + userDetails.getFirstName()
//			+ ",\n\nYour account has been successfully created, and you can now log in to our system. Below are your login details:"
//			+ ".\n\nUsername : " + userDetails.getEmailId()
//			+ ".\nPassword : " + decriptedpass
//			+ ".\n\nTo access your account, please visit: http://mysalestracker.in/ "
//			+ ".\nFor security reasons, we request you to change your password After your first login."
//			 + ".\n\nBest Regards,\nTeam Sales.";
//			
//			emailUtility.sendEmail(emailId,"Welcome to Sales Application - Your Account Details" ,body , request.getHeader("domainName"));
			
			// Query to get the email subject and body from the database
			String emailQuery = "SELECT MAIL_SUBJECT, MAIL_BODY FROM sales_mast_email WHERE MAIL_TYPE = 'accountcreation'";

			// Fetch the email subject and body from the database
			Map<String, Object> emailData = jdbcTemplate.queryForMap(emailQuery);

			// Extract subject and body from the query result
			String emailSubject = (String) emailData.get("MAIL_SUBJECT");
			String emailBodyTemplate = (String) emailData.get("MAIL_BODY");

			// Replace placeholders in the email body with actual data
			String emailBody = emailBodyTemplate
			    .replace("<name>", userDetails.getFirstName())
			    .replace("<email>", userDetails.getEmailId())
			    .replace("<password>", decriptedpass)
			    .replace("\\n", "\n"); // Replace escaped newlines with actual newlines

			// Send email using emailUtility
			emailUtility.sendEmail(emailId, emailSubject, emailBody, request.getHeader("domainName"));
			
			response.setData(userDetails);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
			
		}

		return response;
	}

	@Override
	public ServiceResponseWrapperModel<UserDetails> update(UserDetails userDetails) throws CustomException {
		
		log.info(userDetails);
		ServiceResponseWrapperModel<UserDetails> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(userDetails))
				.addValue("flag", "U");
	String schema_name=request.getHeader("domainName");
//	 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
		}

		if ((Integer) out.get("sp_status") == 0) {
			
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}

		return response;
	}

	@Override
	public ServiceResponseWrapperModel<GetUserDetailsResponse> getUserDetails(GetUserDetails getUserDetails) throws CustomException {
		ServiceResponseWrapperModel<GetUserDetailsResponse> response = new  ServiceResponseWrapperModel<>();
		
		GetUserDetailsResponse userDetails = new GetUserDetailsResponse();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(getUserDetails))
				.addValue("flag", "F");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));
		if ((Integer) out.get("sp_status") == 0) {

			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : d) {
				userDetails.setId((Integer)map.get("ID"));
				userDetails.setFirstName((String) map.get("FIRST_NAME"));
				userDetails.setLastName((String) map.get("LAST_NAME"));
				userDetails.setEmailId((String) map.get("EMAIL_ID"));
				userDetails.setMobileNo((String) map.get("MOBILE_NO"));
				userDetails.setRole((String)map.get("ROLE"));
				  Object zoneIdObj = map.get("ZONE");
		            if (zoneIdObj != null) {
		                userDetails.setZone((int) (zoneIdObj));
		            } else {
		                userDetails.setZone(0); // Or another default value that makes sense in your context
		            }
		            
				userDetails.setCountry((int)map.get("COUNTRY"));
	            Object managerIdObj = map.get("MANAGER_ID");
	            if (managerIdObj != null) {
	                userDetails.setManagerId((int)(managerIdObj));
	            } else {
	                userDetails.setManagerId(0); // Or another default value that makes sense in your context
	            }
	            
	        	userDetails.setZonalHeadName(map.get("zonalHeadName") != null ? map.get("zonalHeadName").toString() : null);
	        	userDetails.setCountryHeadName(map.get("countryHeadName") != null ? map.get("countryHeadName").toString() : null);
			}
			log.info(":::dataaaaaa"+userDetails);
			response.setData(userDetails);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}

		return response;
	}

	@SuppressWarnings("unchecked")
	@Override
	public UserDetails findyByEmailId(UserDetails userDetails) throws CustomException {
		ServiceResponseWrapperModel<UserDetails> response = new  ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		
		log.info(mailUserName);
		log.info(new JSONObject(userDetails));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(userDetails))
				.addValue("flag", "FE");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
//		if(schema_name.equals("192.168.1.21"))
//		{
//			schema_name="sales_demo";
//		}
		
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));
		if ((Integer) out.get("sp_status") == 0) {

			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			if (d.size() == 0) {
			//	throw new CustomException("User Details not Found");				
				response.setErrors(new APIErrorModel("1000", "User email Details not Found"));
				}

			for (Map<String, Object> map : d) {
				userDetails.setId((Integer) map.get("ID"));
				userDetails.setFirstName((String) map.get("FIRST_NAME"));
				userDetails.setLastName((String) map.get("LAST_NAME"));
				userDetails.setEmailId((String) map.get("EMAIL_ID"));
				userDetails.setMobileNo((String) map.get("MOBILE_NO"));
				userDetails.setPassword((String) map.get("PASSWORD"));
				userDetails.setRole((String) map.get("ROLE"));
				userDetails.setRoleList(Arrays.asList((String)map.get("ROLE")));
			}
			response.setData(userDetails);
			 response.setErrors(new APIErrorModel("0000", "User Loged successfully "));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			throw new CustomException("Please Try again later!!");
		}

		return userDetails;
	}

	@Override
	public ServiceResponseWrapperModel<ForgotPasswordResponse> findyByEmailIdForgot(ForgotPasswordRequest forgotPasswordRequest) throws 
	CustomException, ParseException,EmailIdNotFound, MessagingException {
		ServiceResponseWrapperModel<ForgotPasswordResponse> response = new  ServiceResponseWrapperModel<>();

		ForgotPasswordResponse forgotPasswordResponse = new  ForgotPasswordResponse();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
        String emailId = forgotPasswordRequest.getEmailId();
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(forgotPasswordRequest))
				.addValue("flag", "FE");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			if (d.size() == 0) {
				response.setErrors(new APIErrorModel("1000", "User email Details not Found"));
			} else {
				Map<String, Object> map = d.get(0);
				UserDetails details=new UserDetails();
				details.setFirstName((String) map.get("FIRST_NAME"));
					forgotPasswordResponse.setEmailId((String) map.get("EMAIL_ID"));
					forgotPasswordResponse.setMobileNo((String) map.get("MOBILE_NO"));
					Date otpGenerationTime = new Date();
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					String formattedDate = formatter.format(otpGenerationTime);
					forgotPasswordResponse.setOtpGenerationTime(formattedDate);

				String otpId = UUID.randomUUID().toString();
				int otp = (int) (Math.random() * 9000) + 1000;
				String otpString = String.valueOf(otp);// Generate a 4-digit OTP
				forgotPasswordResponse.setOtp(otpString);
				forgotPasswordResponse.setOtpId(otpId);
				SimpleJdbcCall insertCall = new SimpleJdbcCall(
						context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
				SqlParameterSource insertParams = new MapSqlParameterSource()
						.addValue("Json_data", new JSONObject(forgotPasswordResponse)).addValue("flag", "I");
				//	String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
				Map<String, Object> insertResult = insertCall.withProcedureName(schema_name+"_SP_SALES_RESET_PASSWORD")
						.execute(insertParams);
				log.info(insertResult.get("SP_STATUS"));
				log.info(insertResult.get("MESSAGE"));
				
				if ((Integer) insertResult.get("SP_STATUS") == null) {
					
					// Query to get the email subject and body from the database
					String emailQuery = "SELECT MAIL_SUBJECT, MAIL_BODY FROM sales_mast_email WHERE MAIL_TYPE = 'resetpassword'";

					// Fetch the email subject and body from the database
					Map<String, Object> emailData = jdbcTemplate.queryForMap(emailQuery);

					// Extract subject and body from the query result
					String emailSubject = (String) emailData.get("MAIL_SUBJECT");
					String emailBodyTemplate = (String) emailData.get("MAIL_BODY");
					
		            
		            // Replace placeholders in the email body with actual data
		            String emailBody = emailBodyTemplate
		                .replace("<name>",details.getFirstName())
		                .replace("<otp>", otpString)
		                .replace("\\n", "\n");

		            // Send email using emailUtility
		            emailUtility.sendEmail(forgotPasswordRequest.getEmailId(), emailSubject, emailBody, request.getHeader("domainName"));
		            
		            
//					String body="Dear " + details.getFirstName()
//				+ ",\n\nYou have requested for OTP, please find below OTP to reset your password.\nYour OTP is "
//					+ otpString + ".\n\nBest Regards,\nTeam Sales.";
//					
//				emailUtility.sendEmail(emailId,"Reset your password" ,body , request.getHeader("domainName"));
					
					
					
//					MimeMessage message = mailSender.createMimeMessage();
//					message.setSubject("Reset your password");
//					MimeMessageHelper helper;
//					helper = new MimeMessageHelper(message, true);
//					helper.setFrom("hrmsbuddy@comunus.in");
//					helper.setTo(emailId);
//					log.info(emailId);
//					log.info("otp brfore send : " + otpString);
//					helper.setText("Dear " + details.getFirstName()
//							+ ",\n\nYou have requested for OTP, please find below OTP to reset your password.\nYour OTP is "
//							+ otpString + ".\n\nBest Regards,\nTeam Sales.");
//					log.info("After setTo emailto : ");
//					try {
//						mailSender.send(message);
//					} catch (Exception e) {
//						e.printStackTrace();
//					}
					
					response.setData(forgotPasswordResponse);
					response.setErrors(new APIErrorModel("0000", "OTP sent to your email!"));
				}
			}
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("2222", "Please Try again later"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ForgotPasswordResponse> updatePasswordRequest(ForgotPasswordRequest forgotPasswordRequest) 
			throws Exception {
		ServiceResponseWrapperModel<ForgotPasswordResponse> response = new  ServiceResponseWrapperModel<>();
		
		ForgotPasswordResponse forgotPasswordResponse = new  ForgotPasswordResponse();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(forgotPasswordRequest))
				.addValue("flag", "FE");
		
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_RESET_PASSWORD").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			if (d == null || d.isEmpty()) {
				response.setErrors(new APIErrorModel("1000", "Invalid OTP!!::"));
				return response;
			} else {
				Map<String, Object> map = d.get(0);
				String inputOtp = forgotPasswordRequest.getOtp();
				String inputOtpId = forgotPasswordRequest.getOtpId();
				String Req = (String) map.get("EMAIL_ID");
				forgotPasswordRequest.setEmailId(Req);
				String storedOtp = (String) map.get("OTP");
				String storedotpId = (String) map.get("OTP_ID");
				LocalDateTime otpGenerationTime = (LocalDateTime) map.get("OTP_GENERATION_TIME");
				Date otpGenerationDate = Date.from(otpGenerationTime.atZone(ZoneId.systemDefault()).toInstant());

				// Check if the OTP has expired
				if (isOtpExpired(otpGenerationDate)) {
					response.setErrors(new APIErrorModel("2000", "OTP has expired."));
					return response;
				}
				
				if (inputOtp.equals(storedOtp)) {
					
			        String newpassword=forgotPasswordRequest.getPassword();

			        String Encriptedpass= AESUtility.encrypt(newpassword);
					forgotPasswordRequest.setPassword(Encriptedpass);
					
					SimpleJdbcCall insertCall = new SimpleJdbcCall(
							context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
					SqlParameterSource insertParams = new MapSqlParameterSource()
							.addValue("Json_data", new JSONObject(forgotPasswordRequest)).addValue("flag", "FP");
//					 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
					Map<String, Object> insertResult = insertCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS")
							.execute(insertParams);
					for (Entry<String, Object> map1 : insertResult.entrySet()) {
						log.info(map1.getKey() + ":" + map1.getValue());
					}
					response.setErrors(new APIErrorModel("0000", "Password Updated Succesfully "));

				} else {
					response.setErrors(new APIErrorModel("1000", "Inavlid OTP "));
				}
			}
			
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			throw new RuntimeException("Please Try again later!!");
		}
		return response;
	}

	private boolean isOtpExpired(Date otpGenerationTime) {
		long currentTimeMillis = System.currentTimeMillis();
		long otpTimeMillis = otpGenerationTime.getTime();
		 boolean Value = (currentTimeMillis - otpTimeMillis) > OTP_EXPIRATION_TIME;
		 return Value;
	}

	@Override
	public ServiceResponseWrapperModel<List<UserListResponse>> getAllUsers() throws CustomException {
		List<UserListResponse> userDetailsList = new ArrayList<>();
		ServiceResponseWrapperModel<List<UserListResponse>> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject("{}"))
				.addValue("flag", "FA");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
//		if(schema_name.equals("192.168.1.21"))
//		{
//			schema_name="sales_demo";
//		}
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));
		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
//			if (d.size() == 0) {
//				throw new CustomException("User Details not Found");
//			}
			for (Map<String, Object> map : d) {
				UserListResponse userDetails = new UserListResponse();
				userDetails.setId((Integer) map.get("ID"));
				userDetails.setFirstName((String) map.get("FIRST_NAME"));
				userDetails.setLastName((String) map.get("LAST_NAME"));
				userDetails.setEmailId((String) map.get("EMAIL_ID"));
				userDetails.setMobileNo((String) map.get("MOBILE_NO"));
				userDetails.setManagerName((String) map.get("MANAGER_NAME"));
				userDetails.setRole((String) map.get("ROLE"));
				userDetails.setZone((String) map.get("ZONE"));
				userDetails.setStatus((Integer)map.get("STATUS"));
				userDetailsList.add(userDetails);
			}
			response.setData(userDetailsList);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}

		return response;
	}

	@Override
	public ServiceResponseWrapperModel<UserCommonList> getUserCommonList(GetUserCommonList getUserCommonList) throws CustomException {

		log.info(getUserCommonList);
		UserCommonList userCommonList = new UserCommonList();
		List<UserCountry> userCountryList = new ArrayList<>();
		List<UserZone> userZoneList = new ArrayList<>();
		List<UserRole> userRoleList = new ArrayList<>();
		List<Manager> userManagerList = new ArrayList<>();
		ServiceResponseWrapperModel<UserCommonList> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(getUserCommonList))
				.addValue("flag", "ALL");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
//		if(schema_name.equals("192.168.1.21"))
//		{
//			schema_name="sales_demo";
//		}
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_COMMON_MASTER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));
		if ((Integer) out.get("sp_status") == 0) {

			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");

			for (Map<String, Object> map : d) {
				UserCountry userCountry = new UserCountry();
				userCountry.setId((Integer) map.get("ID"));
				userCountry.setCountryName((String)map.get("COUNTRY_NAME"));
				userCountryList.add(userCountry);
			}
			List<Map<String, Object>> zoneList = (List<Map<String, Object>>) out.get("#result-set-2");
			
			for (Map<String, Object> map : zoneList) {
				UserZone userZone = new UserZone();
				userZone.setId((Integer) map.get("ID"));
				userZone.setZoneName((String)map.get("ZONE_NAME"));
				userZone.setStatus((Integer) map.get("STATUS"));
				userZoneList.add(userZone);
			}
			List<Map<String, Object>> roleList = (List<Map<String, Object>>) out.get("#result-set-3");
			
			for (Map<String, Object> map : roleList) {
				UserRole userRole = new UserRole();
				userRole.setRoleId((String) map.get("ROLE_ID"));
				userRole.setRoleName((String)map.get("ROLE_NAME"));
				userRoleList.add(userRole);
			}
			List<Map<String, Object>> managerList = (List<Map<String, Object>>) out.get("#result-set-4");
			
			for (Map<String, Object> map : managerList) {
				Manager manager  = new Manager();
				manager.setId((Integer) map.get("ID"));
				manager.setManagerName((String)map.get("NAME"));
				manager.setRole((String)map.get("ROLE"));
				  Object zoneIdObj = map.get("ZONE");
		            if (zoneIdObj != null) {
		            	manager.setZone((int) (zoneIdObj));
		            } else {
		            	manager.setZone(0); // Or another default value that makes sense in your context
		            }
		            
				userManagerList.add(manager);
			}
			List<Map<String, Object>> managerList1 = (List<Map<String, Object>>) out.get("#result-set-5");
			
			for (Map<String, Object> map : managerList1) {
				Manager manager  = new Manager();
				manager.setFinancialyear((String)map.get("FINANCIAL_YEAR"));
				//manager.setManagerName((String)map.get("NAME"));
				userManagerList.add(manager);
			}
			
			userCommonList.setUserCountryList(userCountryList);
			userCommonList.setUserZoneList(userZoneList);
			userCommonList.setUserRoleList(userRoleList);
			userCommonList.setUserManager(userManagerList);
			log.info(":::::::::d"+userCommonList);
			response.setData(userCommonList);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}

		return response;
	
	}

	@Override
	public ServiceResponseWrapperModel<ChangeUserStatusResponse> changeUserStatus(ChangeUserStatusRequest changeUserRequest)
			throws CustomException {
		
		log.info(changeUserRequest);
		ServiceResponseWrapperModel<ChangeUserStatusResponse> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(changeUserRequest))
				.addValue("flag", "UUS");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
		}

		if ((Integer) out.get("sp_status") == 0) {
//			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}

		return response;
	}
	
	@Override
	public ServiceResponseWrapperModel<ForgotPasswordResponse> changePassword(ChangePasswordRequest changePasswordRequest) throws Exception {
		ServiceResponseWrapperModel<ForgotPasswordResponse> response = new  ServiceResponseWrapperModel<>();
		//AESUtility gg=new AESUtility();
		ForgotPasswordResponse forgotPasswordResponse = new  ForgotPasswordResponse();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
        String currentpass = changePasswordRequest.getCurrentPassword();
        String newpassword=changePasswordRequest.getNewPassword();
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(changePasswordRequest))
				.addValue("flag", "FE");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			if (d.size() != 0) 
			{
				Map<String, Object> map = d.get(0);
				String inputpassword = changePasswordRequest.getCurrentPassword();
				String storedpassword = (String) map.get("PASSWORD");
				String Firstname = (String) map.get("FIRST_NAME");
			
				if (inputpassword.equals(storedpassword)) {
				ForgotPasswordRequest forgotPasswordRequest=new ForgotPasswordRequest();
				forgotPasswordRequest.setEmailId(changePasswordRequest.getEmailId());
				
				String Encriptedpass= AESUtility.encrypt(newpassword);
				forgotPasswordRequest.setPassword(Encriptedpass);
				
				SimpleJdbcCall insertCall = new SimpleJdbcCall(
						context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
				SqlParameterSource insertParams = new MapSqlParameterSource()
						.addValue("Json_data", new JSONObject(forgotPasswordRequest)).addValue("flag", "FP");

				
				Map<String, Object> insertResult = insertCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS")
						.execute(insertParams);
				for (Entry<String, Object> map1 : insertResult.entrySet()) {
					log.info(map1.getKey() + ":" + map1.getValue());
				}
				
//				MimeMessage message = mailSender.createMimeMessage();
//				message.setSubject("Your Password Has Been Updated");
//				MimeMessageHelper helper;
//				helper = new MimeMessageHelper(message, true);
//				helper.setFrom("hrmsbuddy@comunus.in");
//				helper.setTo(changePasswordRequest.getEmailId());
//				log.info(changePasswordRequest.getEmailId());
//				
//				helper.setText("Dear " + Firstname
//						+ ",\n\nYour password has been successfully changed"
//						+ ",\nYour New Password: " + newpassword
//						+ ",\nPlease use this password to log in to your account. "
//						
//					+ ".\n\nBest Regards,\nTeam Sales.");
//				log.info("After setTo emailto : ");
//				try {
//					mailSender.send(message);
//				} catch (Exception e) {
//					e.printStackTrace();
//				}
				
//				String body="Dear " + Firstname
//				+ ",\n\nYour password has been successfully changed"
//				+ ",\nYour New Password: " + newpassword
//				+ ",\nPlease use this password to log in to your account. "
//				
//			+ ".\n\nBest Regards,\nTeam Sales.";
//			
//			emailUtility.sendEmail(changePasswordRequest.getEmailId(),"Your Password Has Been Updated" ,body , request.getHeader("domainName"));
				
				// Query to get the email subject and body from the database
				String emailQuery = "SELECT MAIL_SUBJECT, MAIL_BODY FROM sales_mast_email WHERE MAIL_TYPE = 'updatedpassword'";

				// Fetch the email subject and body from the database
				Map<String, Object> emailData = jdbcTemplate.queryForMap(emailQuery);

				// Extract subject and body from the query result
				String emailSubject = (String) emailData.get("MAIL_SUBJECT");
				String emailBodyTemplate = (String) emailData.get("MAIL_BODY");

				// Replace placeholders in the email body with actual data
				String emailBody = emailBodyTemplate
				    .replace("<name>", Firstname)
				    .replace("<newpassword>", newpassword)
				    .replace("\\n", "\n"); // Replace escaped newlines with actual newlines

				// Send email using emailUtility
				emailUtility.sendEmail(changePasswordRequest.getEmailId(), emailSubject, emailBody, request.getHeader("domainName"));
				
				response.setErrors(new APIErrorModel("0000", "Password Changed Succesfully "));
				}
				
				else {
					response.setErrors(new APIErrorModel("0011", "Invalid current Password"));
					log.info("::::::INPUT NOT MATCH CURRENT PASSWORD ");
				}
			}
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("2222", "Please Try again later"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	
	@Override
	public ServiceResponseWrapperModel<UserZone> Save(UserZone userZone) throws CustomException {
		ServiceResponseWrapperModel<UserZone> response = new  ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(userZone))
				.addValue("flag", "I");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_ZONE_MASTER").execute(in);
		log.info("Request in core "+userZone);
		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			response.setData(userZone);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ProjectDetailsResponse> SaveProject(ProjectDetailsResponse projectDetailsResponse)
			throws CustomException {
		ServiceResponseWrapperModel<ProjectDetailsResponse> response = new  ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(projectDetailsResponse))
				.addValue("flag", "I");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_PROJECT_MASTER").execute(in);
		log.info("Request in core "+projectDetailsResponse);
		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			response.setData(projectDetailsResponse);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ContactForm> SaveContact(ContactForm contactForm) throws CustomException {
		ServiceResponseWrapperModel<ContactForm> response = new ServiceResponseWrapperModel<>();
		try {
			
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(contactForm))
					.addValue("flag", "I");
			Map<String, Object> out = simpleJdbcCall.withProcedureName("SP_SALES_COMPANY_DETAILS").execute(in);

			if ((Integer) out.get("sp_status") == 0) {
				for (Entry<String, Object> map : out.entrySet()) {
					log.info(map.getKey() + ":" + map.getValue());
				}
				
				String toMail = null;
//				MimeMessage message = mailSender.createMimeMessage();
//				message.setSubject("Company Registration!");
				toMail = "srinivas.chiliveri@comunus.in";
//				
//				MimeMessageHelper helper;
//				helper = new MimeMessageHelper(message, true);
//				helper.setFrom("hrmsbuddy@comunus.in");
//				helper.setTo(toMail);
//				
//				helper.setText("Dear COMUNUS ,\n\nPlease find below new company registration details. \nCompany Name : " + contactForm.getCompanyName() 
//						+ " \nContact Person Name : " + contactForm.getContactPersonName()
//						+ " \nContact No : " + contactForm.getMobileNo() 
//						+ " \nEmail ID : " + contactForm.getEmailId()
//						
//					+ ".\n\nBest Regards,\nTeam Sales.");
//				
//				log.info("After setTo emailto : ");
//				try {
//					mailSender.send(message);
//				} catch (Exception e) {
//					e.printStackTrace();
//				}
				
//				String body="Dear COMUNUS ,\n\nPlease find below new company registration details. \nCompany Name : " + contactForm.getCompanyName() 
//				+ " \nContact Person Name : " + contactForm.getContactPersonName()
//				+ " \nContact No : " + contactForm.getMobileNo() 
//				+ " \nEmail ID : " + contactForm.getEmailId()
//					+ ".\n\nBest Regards,\nTeam Sales.";
//					
//					emailUtility.sendEmail(toMail,"Company Registration!" ,body , request.getHeader("domainName"));
					
				
				// Query to get the email subject and body from the database
				String emailQuery = "SELECT MAIL_SUBJECT, MAIL_BODY FROM sales_mast_email WHERE MAIL_TYPE = 'companyregistration'";

				// Fetch the email subject and body from the database
				Map<String, Object> emailData = jdbcTemplate.queryForMap(emailQuery);

				// Extract subject and body from the query result
				String emailSubject = (String) emailData.get("MAIL_SUBJECT");
				String emailBodyTemplate = (String) emailData.get("MAIL_BODY");

				// Retrieve contact form data
				String companyName = contactForm.getCompanyName();
				String contactPersonName = contactForm.getContactPersonName();
				String mobileNo = contactForm.getMobileNo();
				String emailId = contactForm.getEmailId();

				// Replace placeholders in the email body with actual data
				String emailBody = emailBodyTemplate
				    .replace("<companyName>", companyName)
				    .replace("<contactPersonName>", contactPersonName)
				    .replace("<contactNo>", mobileNo)
				    .replace("<emailId>", emailId)
				    .replace("\\n", "\n"); // Replace escaped newlines with actual newlines

				// Send email using emailUtility
				emailUtility.sendEmail(toMail, emailSubject, emailBody, request.getHeader("domainName"));
				
				response.setData(contactForm);
				response.setErrors(new APIErrorModel("0000", ""));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
		
		} catch (Exception e) {
			log.error("An unexpected error occurred", e);
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<List<ContactForm>> getCompanydata() throws CustomException {
		ServiceResponseWrapperModel<List<ContactForm>> response = new ServiceResponseWrapperModel<>();
		
		log.info("Inside Get Company Details!!!!!!!!!!!!");
			log.info("jdbcTemplate here "+jdbcTemplate);
		List<ContactForm> companydetails = new ArrayList<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject("{}"))
					.addValue("flag", "FA");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("SP_SALES_COMPANY_DETAILS").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				log.info("in if");
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				log.info("resultSet : " + resultSet);
				for (Map<String, Object> map : resultSet) {
					ContactForm contactform = new ContactForm();
					contactform.setId(Integer.parseInt(map.get("ID").toString()));
					contactform.setCompanyName(map.get("COMPANY_NAME").toString());
					contactform.setEmailId(map.get("EMAIL_ID") != null ? map.get("EMAIL_ID").toString() : null);
					contactform.setMobileNo(map.get("MOBILE_NO") != null ? map.get("MOBILE_NO").toString() : null);
					contactform.setContactPersonName(map.get("CONTACT_PERSON_NAME").toString());
					contactform.setCompanyDomain(map.get("COMPANY_DOMAIN") != null ? map.get("COMPANY_DOMAIN").toString() : null);
					contactform.setDbUrl(map.get("DB_URL")!= null ? map.get("DB_URL").toString() : null);
					contactform.setSchemaName(map.get("SCHEMA_NAME")!= null ? map.get("SCHEMA_NAME").toString() : null);
					companydetails.add(contactform);
				}
				log.info(out.get("end if"));
				log.info("companydetails : "+companydetails);
				response.setData(companydetails);
				response.setErrors(new APIErrorModel("0000", ""));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error("An unexpected error occurred", e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<List<ContactForm>> getCompanyEmails() throws CustomException {
		ServiceResponseWrapperModel<List<ContactForm>> response = new ServiceResponseWrapperModel<>();
		
		log.info("Inside Get getCompanyEmails Details!!!!!!!!!!!!");

		List<ContactForm> companydetails = new ArrayList<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject())
					.addValue("flag", "FE");
			Map<String, Object> out = simpleJdbcCall.withProcedureName("SP_SALES_COMPANY_DETAILS").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				log.info("in if");
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				log.info("resultSet : " + resultSet);
				for (Map<String, Object> map : resultSet) {
					ContactForm contactform = new ContactForm();
					contactform.setEmailId(map.get("EMAIL_ID").toString());
					companydetails.add(contactform);
				}
				log.info(out.get("end if"));
				log.info("companydetails : "+companydetails);
				response.setData(companydetails);
				response.setErrors(new APIErrorModel("0000", ""));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error("An unexpected error occurred", e.getMessage());
		}
		return response;
	}
	
	
	 public ServiceResponseWrapperModel<UserZone> changeStatus(UserZone userZone) throws CustomException {
			
			ServiceResponseWrapperModel<UserZone> response = new ServiceResponseWrapperModel<>();
			log.info("Request" + userZone.getId());
			try {
				//userZone.setId(0);
			//	reminder.setId(reminder.getId());
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
						context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
				SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(userZone))
						.addValue("flag", "DZ");
				String schema_name=request.getHeader("domainName");
//				 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
				Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_ZONE_MASTER").execute(in);

				if ((Integer) out.get("sp_status") == 0) {
					for (Entry<String, Object> map : out.entrySet()) {
						log.info(map.getKey() + ":" + map.getValue());
					}
					response.setData(userZone);
					response.setErrors(new APIErrorModel("0000", ""));
				} else {
					log.info(out.get("sp_status"));
					log.info(out.get("message"));
					response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
					throw new CustomException("Please Try again later!!");
				}
			} catch (Exception e) {
				throw new CustomException("An error occurred while updating reminder date");
			}
			return response;
		}

	 @Override
	 public ServiceResponseWrapperModel<List<UserDetails>> getManagerByZone(UserDetails userDetails)
	         throws CustomException {
		 
	     ServiceResponseWrapperModel<List<UserDetails>> response = new ServiceResponseWrapperModel<>();

	     SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
	             context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
	     log.info(new JSONObject(userDetails));
	    
	     SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(userDetails))
	             .addValue("flag", "FZ");
	     
	     String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
	     Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
	     log.info(out);
	     log.info(out.get("sp_status"));
	     log.info(out.get("message"));

	     if ((Integer) out.get("sp_status") == 0) {
	         List<UserDetails> allUserManager = new ArrayList<>();
	         
	         List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
	         
	         for (Map<String, Object> map : resultSet) {
	        	 UserDetails userListResponse = new UserDetails();
	        	 
	             userListResponse.setId((Integer) map.get("ID"));
	             userListResponse.setFirstName((String) map.get("FIRST_NAME"));
	             userListResponse.setLastName((String) map.get("LAST_NAME"));
	             userListResponse.setRole((String) map.get("ROLE"));;
//	             userListResponse.setEmailId((String) map.get("EMAILID"));
//	             userListResponse.setMobileNo((String) map.get("MOBILENO"));
	            // userListResponse.setRole((String) map.get("ROLE"));
	           //  userListResponse.setZone((String) map.get("ZONE"));
	           //  userListResponse.setStatus((int) map.get("STATUS"));
	             allUserManager.add(userListResponse);
	         }

	         log.info("::::::::::" + allUserManager);
	         response.setData(allUserManager);
	         response.setErrors(new APIErrorModel("0000", ""));
	     } else {
	         log.info(out.get("sp_status"));
	         log.info(out.get("message"));
	         response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
	         throw new CustomException("Please Try again later!!");
	     }

	     return response;
	 }
	 
}
	
