package com.comunus.salesCore.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.GetUserDetailsResponse;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.TargetDetails;
import com.comunus.salesCore.model.TotalTargetDetails;

@Service
public interface TargetService {
	
	public ServiceResponseWrapperModel<TotalTargetDetails> saveTotalTarget(TotalTargetDetails totalTargetDetails) throws CustomException;

	public ServiceResponseWrapperModel<TargetDetails> saveTarget(TargetDetails targetDetails) throws CustomException;
    public ServiceResponseWrapperModel<List<GetUserDetailsResponse>> getManagerDetails(GetUserDetails getUserDetails) throws CustomException; 
    
	public ServiceResponseWrapperModel<List<TotalTargetDetails>> getAllTargetData() throws CustomException;
	
	
	public ServiceResponseWrapperModel<TotalTargetDetails> getTargetDetails(TotalTargetDetails totalTargetDetails) throws CustomException;


}
