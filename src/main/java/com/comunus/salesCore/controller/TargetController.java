package com.comunus.salesCore.controller;

import javax.validation.Valid;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.config.JwtTokenUtil;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.TotalTargetDetails;
import com.comunus.salesCore.security.AuthProvider;
import com.comunus.salesCore.service.TargetService;
import com.comunus.salesCore.service.UserService;

import io.swagger.annotations.Api;
import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
@Api
public class TargetController {
	
	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private AuthProvider authProvider;
	
	@Autowired
	TargetService targetService;
	
	
	@Autowired
	ApplicationContext context;
	
	@PostMapping(path = "/getAllManagerDetails")
    public ResponseEntity<Object> getAllManagerDetails(@RequestBody GetUserDetails getUserDetails) throws CustomException{
      log.info("Inside getAllManagerDetails :::::");
		log.info(new JSONObject(getUserDetails));
        return ResponseEntity.ok(targetService.getManagerDetails(getUserDetails));
    }


    @PostMapping(path = "/saveTargetDetails")
    public ResponseEntity<Object> saveTargetDetails(@Valid @RequestBody com.comunus.salesCore.model.TargetDetails targetDetails) throws CustomException{
        log.info(new JSONObject(targetDetails));
        return ResponseEntity.ok(targetService.saveTarget(targetDetails));
    }
    
    @PostMapping(path = "/saveTotalTargetDetails")
    public ResponseEntity<Object> saveTotalTargetDetails(@Valid @RequestBody TotalTargetDetails totalTargetDetails) throws CustomException{
        log.info(new JSONObject(totalTargetDetails));
        log.info("totalTargetDetails :::::::::"+totalTargetDetails);
        return ResponseEntity.ok(targetService.saveTotalTarget(totalTargetDetails));
    }

    @PostMapping(path = "/getAllTargetDetails")
	public ResponseEntity<Object> getAllTargetDetails() throws CustomException {
    	log.info("Inside salesCore getAllTargetDetails Method  ");
		return ResponseEntity.ok(targetService.getAllTargetData());
	}
    
    @PostMapping(path = "/getTargetDetails")
	public ResponseEntity<Object> getTargetDetails(@RequestBody TotalTargetDetails totalTargetDetails)
			throws CustomException {
		log.info(new JSONObject(totalTargetDetails));
		return ResponseEntity.ok(targetService.getTargetDetails(totalTargetDetails));
	}
    
}
