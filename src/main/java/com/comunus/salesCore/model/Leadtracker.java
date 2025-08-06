package com.comunus.salesCore.model;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class Leadtracker {
	
	private int id; 
	private int leadid; 
	private String leadupdatedts;  
	private String leadRemark; 
	private String status; 
	private String filename;
	//private String file;
	private byte[] file;
	//private MultipartFile file;;
	private String createdBy;
	private String createdDate;
	private String updatedBy;
	private String updatedDate;
	private String image;
//	private byte[] document;
	
	

}
