package com.comunus.salesCore.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.ClientDetails;
import com.comunus.salesCore.model.DepartmentDetailsResponse;
import com.comunus.salesCore.model.GetLeads;
import com.comunus.salesCore.model.GetTracks;
import com.comunus.salesCore.model.LeadDetailsRequest;
import com.comunus.salesCore.model.LeadDetailsResponse;
import com.comunus.salesCore.model.LeadStatusResponse;
import com.comunus.salesCore.model.Leadtracker;
import com.comunus.salesCore.model.Reminder;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.UserDetails;

@Service
public interface LeadService {
	
public ServiceResponseWrapperModel<LeadDetailsRequest> save(LeadDetailsRequest leadDetailsRequest) throws CustomException;
	public ServiceResponseWrapperModel<LeadDetailsRequest> update(LeadDetailsRequest leadDetailsRequest) throws CustomException;
	public ServiceResponseWrapperModel<LeadDetailsResponse> getLeadDetails(LeadDetailsRequest leadDetailsRequest) throws CustomException;

	public ServiceResponseWrapperModel<List<LeadDetailsResponse>> getAllLeadDetails(GetLeads getLeads) throws CustomException;

	public ServiceResponseWrapperModel<List<LeadStatusResponse>> getAllLeadstatus() throws CustomException;
	public ServiceResponseWrapperModel<List<Leadtracker>> getLeadTrack(GetTracks getTracks) throws CustomException;



}
