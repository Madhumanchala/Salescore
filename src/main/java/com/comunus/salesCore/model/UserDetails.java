package com.comunus.salesCore.model;

import java.math.BigInteger;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor	
@NoArgsConstructor
public class UserDetails {
	
	private int id;
	@NotBlank(message = "{firstName.NotBlank}")
	private String firstName;
	@NotBlank
	private String lastName;
	@NotBlank
	private String emailId;
	@NotBlank
	private String mobileNo;

	private String password;

	private String role;
	private String country;
	private String zone;
	private String userLocation;
	private int status;
	private String managerId;
	private String createBy;
//	 @JsonFormat
//     (shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private String createdDate;
	private String updatedBy;
//	@JsonFormat
//	(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private String updatedDate;
	private List<String> roleList;
	
	
public UserDetails(@NotBlank String emailId) {
	super();
	this.emailId = emailId;
}
	
	
	

}
