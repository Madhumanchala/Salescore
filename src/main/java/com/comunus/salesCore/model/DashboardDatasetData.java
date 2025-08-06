package com.comunus.salesCore.model;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class DashboardDatasetData {

	private int month;
	private String monthName;
	private BigDecimal budget;
	private BigDecimal wonbudget;
	private int status;
	private String statusName;
	private int userId;
}
