package com.comunus.salesCore.controller;

import javax.validation.Valid;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.ClientDetails;
import com.comunus.salesCore.model.ClientManagerDetails;
import com.comunus.salesCore.service.ClientService;

import io.swagger.annotations.Api;
import lombok.extern.log4j.Log4j2;

@RestController
@Api
@Log4j2
public class ClientController {

	@Autowired
	ClientService clientService;

	@PostMapping(path = "/saveClientDetails")
	public ResponseEntity<Object> saveClientDetails(
			@Valid @RequestBody com.comunus.salesCore.model.ClientDetails clientDetails) throws CustomException {
		log.info(new JSONObject(clientDetails));
		return ResponseEntity.ok(clientService.Save(clientDetails));
	}

	@PostMapping(path = "/updateClientDetails")
	public ResponseEntity<Object> updateClientDetails(@RequestBody com.comunus.salesCore.model.ClientDetails clientDetails)
			throws CustomException {
		log.info(new JSONObject(clientDetails));
		return ResponseEntity.ok(clientService.update(clientDetails));
	}

	@PostMapping(path = "/getClientDetails")
	public ResponseEntity<Object> getClientDetails(@RequestBody com.comunus.salesCore.model.ClientDetails clientDetails)
			throws CustomException {
		log.info(new JSONObject(clientDetails));
		return ResponseEntity.ok(clientService.getClientDetails(clientDetails));
	}

	@PostMapping(path = "/getClientDetailsbyid")
	public ResponseEntity<Object> getAllClientDetails(@RequestBody ClientDetails clientDetails) throws CustomException {
		return ResponseEntity.ok(clientService.getAllClientDetailsbyid(clientDetails));
	}

	@PostMapping(path = "/getAllClientDetails")
	public ResponseEntity<Object> getAllClientDetails() throws CustomException {
		return ResponseEntity.ok(clientService.getAllClientDetails());
	}

	@PostMapping(path = "/getAllDepartments")
	public ResponseEntity<Object> getAllDepartments() throws CustomException {
		return ResponseEntity.ok(clientService.getAllDepartments());
	}

	@PostMapping(path = "/getAllProjectType")
	public ResponseEntity<Object> getAllProjectType() throws CustomException {
		return ResponseEntity.ok(clientService.getAllProjectType());
	}
	
	@PostMapping(path = "/getAllZones")
	public ResponseEntity<Object> getAllZones() throws CustomException {
		return ResponseEntity.ok(clientService.getAllZones());
	}

//	@PostMapping(path = "/deleteClinet")
//	public ResponseEntity<Object> closeReminder(@RequestBody ClientDetails clientDetails) throws CustomException {
//	   log.info(clientDetails);
//		return ResponseEntity.ok(clientService.deleteClient(clientDetails));
//	}
}
