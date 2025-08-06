package com.comunus.salesCore.model;

import lombok.Data;

@Data
public class GetUserDetailsResponse {
	
	private int id;
	private String firstName;
	private String lastName;
	private String emailId;
	private String mobileNo;
	private String password;
	private String role;
	private int country;
	private int zone;
	private String userLocation;
	private int managerId;
	private int status;
	private String zonalHeadName;
	private String countryHeadName;
	private String createBy;
	private String createdDate;
	private String updatedBy;
	private String updatedDate;
}
