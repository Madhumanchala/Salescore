package com.comunus.salesCore.model;

import java.math.BigInteger;

import javax.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientDetails {
	
	private Integer id;
	private String assignedId;
	@NotBlank(message = "{clientname.NotBlank}")
	private String clientName;
	@NotBlank
	private String clientNation;
	@NotBlank
	private String clientLocation;
	@NotBlank
	private String clientAddress;
	private ClientManagerDetails clientManagerDetails;
	private int createdBy;
	private String creadtedDate;
	private int updatedBy;
	private String updatedDate;
	
	

}
