package com.comunus.salesCore.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.ClientManagerDetails;
import com.comunus.salesCore.model.ClientManagerResponse;
import com.comunus.salesCore.model.DashboardDetails;
import com.comunus.salesCore.model.DashboardResponse;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.LeadDetailsRequest;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;

@Service
public interface DashboardService {

	public ServiceResponseWrapperModel<DashboardResponse> getData(String jsonRequestData) throws CustomException;
	
	  public ServiceResponseWrapperModel<List<LeadDetailsRequest>> getAllBudgetStatus(String createDate) throws CustomException;

	  public ServiceResponseWrapperModel<List<LeadDetailsRequest>> getYaerBudgetStatus(String jsonRequest) throws CustomException;
		public ServiceResponseWrapperModel<List<DashboardDetails>> getAllbyZone(Map<String, List<Integer>> requestBody) throws CustomException;


}
