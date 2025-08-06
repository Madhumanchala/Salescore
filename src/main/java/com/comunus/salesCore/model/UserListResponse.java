package com.comunus.salesCore.model;

import lombok.Data;

@Data
public class UserListResponse {
	
	
	private int id;
	private String firstName;
	private String lastName;
	private String emailId;
	private String mobileNo;
	private String managerName;
	private String role;
	private String zone;
	private int status;
	

}
