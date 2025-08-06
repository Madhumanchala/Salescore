package com.comunus.salesCore.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class DashboardResponse {
	
	private List<String> monthList;
	private List<DashboardDatasetData> datasetData;
	private BigDecimal monthTarget;
	private List<DashboardStatusBudget> dashboardStatusBudget;
}
