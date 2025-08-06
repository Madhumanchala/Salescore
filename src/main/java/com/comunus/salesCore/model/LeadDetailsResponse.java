package com.comunus.salesCore.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class LeadDetailsResponse {
	
	private Integer id;
	private int userId;
	private String assignedId;
	private String assignedUserName;
	private int clientId;
	private String clientName;
	private String leadName;
	private int clientManagerId;
	private String projectType;
	private BigDecimal budget;
	private String description;
	private String status;
	private String leadRemark;
	private String createDateTime;
	private String timeline;
	
	private Reminder reminder;
	private Leadtracker leadtracker;
    private List<Leadtracker> leadTrackHistory;

	
	private String createdBy;
	private String createdDate;
	private String updatedBy;
	private String updatedDate;
	

}
