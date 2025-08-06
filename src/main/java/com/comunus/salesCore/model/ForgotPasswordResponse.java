package com.comunus.salesCore.model;

import java.util.Date;

import lombok.Data;


@Data
public class ForgotPasswordResponse {

	private int id;
	private String otpId;
    private String otp;
    private String mobileNo;
    private String password;
    private String emailId;
    private String isActive;
    private String otpGenerationTime;
    private String createdBy;
    private Date createdDate;
    private String updatedBy;
    private Date updatedDate;
    private String errorCode;
    private String errorMessage;
	
}
