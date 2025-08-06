package com.comunus.salesCore.model;

import lombok.Data;

@Data
public class ClientManagerResponse {
	
	private Integer id;
	private int clientid;
	private String managername;
	private String mobileno;
	private String emailId;
	private String designation;
	private int departmentid;

	private String createdBy;
	private String creadtedDate;
	private String updatedBy;
	private String updatedDate;

}
