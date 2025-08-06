package com.comunus.salesCore.controller;

import java.util.Collections;
import java.util.Map;

import javax.validation.Valid;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.GetLeads;
import com.comunus.salesCore.service.ReminderService;

import io.swagger.annotations.Api;
import lombok.extern.log4j.Log4j2;

@RestController
@Api
@Log4j2
public class ReminderController {
	
	@Autowired
	ReminderService reminderService;
	
	@PostMapping(path = "/getAllReminders")
	public ResponseEntity<Object> getAllReminders(@RequestBody GetLeads getLeads) throws CustomException {
		log.info(new JSONObject(getLeads));
		return ResponseEntity.ok(reminderService.getAllReminders(getLeads));
	}
	
	@PostMapping(path = "/saveReminder")
	public ResponseEntity<Object> saveReminder(
			@Valid @RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException {
		log.info("Inside Save Reminder Method Req");
		log.info(new JSONObject(reminder));
		return ResponseEntity.ok(reminderService.Save(reminder));
	}
	
	@PostMapping(path = "/closeReminder")
	public ResponseEntity<Object> closeReminder(@RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException {
	   log.info(new JSONObject(reminder));
		return ResponseEntity.ok(reminderService.closeReminder(reminder));
	}
	
	@PostMapping(path = "/addOneDay")
	public ResponseEntity<Object> addOneDayToReminder(@RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException {
	    return ResponseEntity.ok(reminderService.addOneDayToReminder(reminder));
	}

	@PostMapping(path = "/getReminderDetails")
	public ResponseEntity<Object> getReminderDetails(@RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException{
		log.info(new JSONObject(reminder));
		return ResponseEntity.ok(reminderService.getReminderDetails(reminder));
	}
	
	@PostMapping(path = "/getLeadReminderDetails")
	public ResponseEntity<Object> getLeadReminderDetails(@RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException{
		log.info(new JSONObject(reminder));
		return ResponseEntity.ok(reminderService.getLeadReminderDetails(reminder));
	}

	
	@PostMapping(path = "/updateReminder")
	public ResponseEntity<Object> updateReminder(@RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException{
		log.info(new JSONObject(reminder));
		return ResponseEntity.ok(reminderService.update(reminder));
	}
	
	@PostMapping(path = "/updateleadReminder")
	public ResponseEntity<Object> updateleadReminder(@RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException{
		log.info(new JSONObject(reminder));
		return ResponseEntity.ok(reminderService.updateleadReminder(reminder));
	}

	@PostMapping(path = "/getUserReminderDetails")
    public ResponseEntity<Object> getUserReminderDetails(@RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException{
        log.info(new JSONObject(reminder));
        return ResponseEntity.ok(reminderService.getUserReminderDetails(reminder));
    }

    @PostMapping(path = "/todayRemindersCount")
    public ResponseEntity<Object> getRemindersCount(@RequestBody com.comunus.salesCore.model.Reminder reminder) throws CustomException{
        log.info(new JSONObject(reminder));
        return ResponseEntity.ok(reminderService.getRemindersCount(reminder));
    }

}
