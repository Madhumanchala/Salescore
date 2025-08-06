package com.comunus.salesCore.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.ClientDetails;
import com.comunus.salesCore.model.ClientManagerDetails;
import com.comunus.salesCore.model.ClientManagerResponse;
import com.comunus.salesCore.model.LeadDetailsRequest;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;

@Service
public interface ClientManagerService  {
	
	public ServiceResponseWrapperModel<ClientManagerDetails> Save(ClientManagerDetails clientManagerDetails) throws CustomException;

	public ServiceResponseWrapperModel<ClientManagerDetails> updateClieManager(ClientManagerDetails clientManagerDetails) throws CustomException;
	public ServiceResponseWrapperModel<ClientManagerResponse> getClieManagerDetails(ClientManagerDetails clientManagerDetails) throws CustomException;
	
	
	public ServiceResponseWrapperModel<List<ClientManagerResponse>> getAllClientManagerDetails(ClientManagerDetails clientManagerDetails) throws CustomException;

}
