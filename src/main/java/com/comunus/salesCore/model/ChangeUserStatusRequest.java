package com.comunus.salesCore.model;

import lombok.Data;

@Data
public class ChangeUserStatusRequest {

	private int id;
	private int status;
	private String updatedBy;
}
