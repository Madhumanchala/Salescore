package com.comunus.salesCore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.DashboardDetails;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.service.DashboardService;
import com.comunus.salesCore.service.UserService;

@RestController
public class DashboardController {
	
	@Autowired
	UserService userService;
	
	@Autowired
	DashboardService dashboardService;
	
	
	@Autowired
	ApplicationContext context;
	
	
	@PostMapping(path = "/getDashboardData")
	public ResponseEntity<Object> getDashboardData(@RequestBody String jsonRequest) throws CustomException{
		return ResponseEntity.ok(dashboardService.getData(jsonRequest));
	}
	
	 @PostMapping("/getAllBudget")
     public ResponseEntity<Object> getAllBudget(@RequestBody String jsonRequest) throws CustomException {
        return ResponseEntity.ok(dashboardService.getAllBudgetStatus(jsonRequest));
        }

     @PostMapping("/getYearBudgets")
     public ResponseEntity<Object> getYearBudgets(@RequestBody String jsonRequestData) throws CustomException {
        return ResponseEntity.ok(dashboardService.getYaerBudgetStatus(jsonRequestData));
        }
     
     @PostMapping("/getAllbyzone")
     public ResponseEntity<Object> getAllbyzone(@RequestBody Map<String, List<Integer>> requestBody) throws CustomException {
    	 return ResponseEntity.ok(dashboardService.getAllbyZone(requestBody));
        }
     
    

}
