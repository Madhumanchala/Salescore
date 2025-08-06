package com.comunus.salesCore.model;

import lombok.Data;

@Data
public class ClientDetailsResponse {
	
	private Integer id;
	private String assignedId;
	private String clientName;
	private String clientNation;
	private String clientLocation;
	private String clientAddress;
	private ClientManagerDetails clientManagerDetails;
	private int createdBy;
	private String creadtedDate;
	private int updatedBy;
	private String updatedDate;

}
