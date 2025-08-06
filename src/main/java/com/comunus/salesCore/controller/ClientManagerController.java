package com.comunus.salesCore.controller;

import javax.validation.Valid;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.service.ClientManagerService;

import io.swagger.annotations.Api;
import lombok.extern.log4j.Log4j2;

@RestController
@Api
@Log4j2
public class ClientManagerController {
	
	@Autowired
	ClientManagerService clientManagerService; 
	
	@PostMapping(path = "/saveClientManager")
	public ResponseEntity<Object> saveClientManager(
			@Valid @RequestBody com.comunus.salesCore.model.ClientManagerDetails clientManagerDetails) throws CustomException {
		log.info(new JSONObject(clientManagerDetails));
		return ResponseEntity.ok(clientManagerService.Save(clientManagerDetails));
	}

	
	@PostMapping(path = "/getAllClientManagerDetails")
	public ResponseEntity<Object> getAllClientDetails(
			 @RequestBody com.comunus.salesCore.model.ClientManagerDetails clientManagerDetails)
			throws CustomException {
		log.info(new JSONObject(clientManagerDetails));
		return ResponseEntity.ok(clientManagerService.getAllClientManagerDetails(clientManagerDetails));
	}
	
	@PostMapping(path = "/updateClientManager")
	public ResponseEntity<Object> udpateClientManager(@RequestBody com.comunus.salesCore.model.ClientManagerDetails clientManagerDetails) throws CustomException{
		log.info(new JSONObject(clientManagerDetails));
		return ResponseEntity.ok(clientManagerService.updateClieManager(clientManagerDetails));
	}

	@PostMapping(path = "/getClientManager")
	public ResponseEntity<Object> ClientManager(@RequestBody com.comunus.salesCore.model.ClientManagerDetails clientManagerDetails) throws CustomException{
		log.info(new JSONObject(clientManagerDetails));
		return ResponseEntity.ok(clientManagerService.getClieManagerDetails(clientManagerDetails));
	}
	
	
}
