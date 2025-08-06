package com.comunus.salesCore.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.ClientDetails;
import com.comunus.salesCore.model.ClientDetailsResponse;
import com.comunus.salesCore.model.ClientManagerDetails;
import com.comunus.salesCore.model.DepartmentDetailsResponse;
import com.comunus.salesCore.model.LeadStatusResponse;
import com.comunus.salesCore.model.ProjectDetailsResponse;
import com.comunus.salesCore.model.Reminder;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.UserDetails;
import com.comunus.salesCore.model.UserZone;


@Service
public interface ClientService {
	
	public ServiceResponseWrapperModel<ClientDetails> Save(ClientDetails clientDetails) throws CustomException;

	//public ClientDetails Save(ClientDetails clientDetails) throws CustomException;
	public ServiceResponseWrapperModel<ClientDetails> update(ClientDetails clientDetails) throws CustomException;
	public ServiceResponseWrapperModel<ClientDetailsResponse> getClientDetails(ClientDetails clientDetails) throws CustomException;
	public ServiceResponseWrapperModel<List<ClientDetailsResponse>> getAllClientDetails() throws CustomException;
	public ServiceResponseWrapperModel<List<ClientDetailsResponse>> getAllClientDetailsbyid(ClientDetails clientDetails) throws CustomException;

	public ServiceResponseWrapperModel<List<ProjectDetailsResponse>> getAllProjectType() throws CustomException;
	public ServiceResponseWrapperModel<List<UserZone>> getAllZones() throws CustomException;
	public ServiceResponseWrapperModel<List<DepartmentDetailsResponse>> getAllDepartments() throws CustomException;
	
	//public ServiceResponseWrapperModel<ClientDetails> deleteClient(ClientDetails clientDetails) throws CustomException;



}
