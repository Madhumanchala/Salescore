package com.comunus.salesCore.model;

import lombok.Data;

@Data
public class ReminderDetailsResponse {
	
	private int id;
	private int userId;
	private String source;
	private int sourceId;
	private String leadName;
	private String remainderDate;
	private String remark;
	private int reminderStatus;
	private String createdBy;
	private String createdDate;
	private String updatedBy;
	private String updatedDate;

}
