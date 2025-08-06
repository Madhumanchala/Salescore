package com.comunus.salesCore.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.GetLeads;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.Reminder;
import com.comunus.salesCore.model.ReminderDetailsResponse;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;

@Service
public interface ReminderService {
	
	public ServiceResponseWrapperModel<List<ReminderDetailsResponse>> getAllReminders(GetLeads getLeads) throws CustomException;
	public ServiceResponseWrapperModel<Reminder> Save(Reminder reminder) throws CustomException;

	public ServiceResponseWrapperModel<Reminder> closeReminder(Reminder reminder) throws CustomException;
	public ServiceResponseWrapperModel<Reminder> addOneDayToReminder(Reminder reminder) throws CustomException;

	
	public ServiceResponseWrapperModel<ReminderDetailsResponse> getReminderDetails(Reminder reminder) throws CustomException;
	public ServiceResponseWrapperModel<ReminderDetailsResponse> getLeadReminderDetails(Reminder reminder) throws CustomException;

	public ServiceResponseWrapperModel<Reminder> update(Reminder reminder) throws CustomException;
	public ServiceResponseWrapperModel<Reminder> updateleadReminder(Reminder reminder) throws CustomException;

	public ServiceResponseWrapperModel<List<ReminderDetailsResponse>> getUserReminderDetails(Reminder reminder) throws CustomException;
    public ServiceResponseWrapperModel<Integer> getRemindersCount(Reminder reminder) throws CustomException;


	
}
