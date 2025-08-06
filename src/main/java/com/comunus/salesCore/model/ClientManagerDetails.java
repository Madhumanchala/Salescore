package com.comunus.salesCore.model;

import java.math.BigInteger;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientManagerDetails {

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
