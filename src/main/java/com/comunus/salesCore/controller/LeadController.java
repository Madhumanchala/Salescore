package com.comunus.salesCore.controller;

import java.util.List;

import javax.validation.Valid;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.GetLeads;
import com.comunus.salesCore.model.GetTracks;
import com.comunus.salesCore.model.LeadDetailsRequest;
import com.comunus.salesCore.service.LeadService;

import io.swagger.annotations.Api;
import lombok.extern.log4j.Log4j2;

@RestController
@Api
@Log4j2
public class LeadController {

	@Autowired
	LeadService leadService;

	@PostMapping(path = "/saveLeadDetails")
	public ResponseEntity<Object> saveLeadDetails(@Valid @RequestBody com.comunus.salesCore.model.LeadDetailsRequest leadDetailsRequest)
			throws CustomException {
		log.info(new JSONObject(leadDetailsRequest));
		return ResponseEntity.ok(leadService.save(leadDetailsRequest));
	}
	
	@PostMapping(path = "/updateLeadDetails")
	public ResponseEntity<Object> udpateLeadDetails(@RequestBody com.comunus.salesCore.model.LeadDetailsRequest leadDetailsRequest) throws CustomException{
	//	log.info(new JSONObject(leadDetailsRequest));
		return ResponseEntity.ok(leadService.update(leadDetailsRequest));
	}

	@PostMapping(path = "/getLeadDetails")
	public ResponseEntity<Object> getLeadDetails(@RequestBody com.comunus.salesCore.model.LeadDetailsRequest leadDetailsRequest) throws CustomException{
		log.info(new JSONObject(leadDetailsRequest));
		return ResponseEntity.ok(leadService.getLeadDetails(leadDetailsRequest));
	}
	
	@PostMapping(path = "/getAllLeadDetails")
	public ResponseEntity<Object> getAllLeadtDetails(@RequestBody GetLeads getLeads)
			throws CustomException {
		return ResponseEntity.ok(leadService.getAllLeadDetails(getLeads));
	}
	
	@PostMapping(path = "/getLeadTrack")
	public ResponseEntity<Object> getLeadTrack(@RequestBody GetTracks getTracks) throws CustomException {
		log.info(new JSONObject(getTracks));
		return ResponseEntity.ok(leadService.getLeadTrack(getTracks));
	}
	
	@PostMapping(path = "/all-Leadstatus")
	public ResponseEntity<Object> getAllDepartments()
			throws CustomException {
		return ResponseEntity.ok(leadService.getAllLeadstatus());
	}

	
}
