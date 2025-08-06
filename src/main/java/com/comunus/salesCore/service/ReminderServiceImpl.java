package com.comunus.salesCore.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.APIErrorModel;
import com.comunus.salesCore.model.GetLeads;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.GetUserDetailsResponse;
import com.comunus.salesCore.model.LeadDetailsRequest;
import com.comunus.salesCore.model.Reminder;
import com.comunus.salesCore.model.ReminderDetailsResponse;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.UserDetails;
import com.comunus.salesCore.utility.DomainSpliter;

import lombok.extern.log4j.Log4j2;

@Repository
@Log4j2
public class ReminderServiceImpl implements ReminderService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	HttpServletRequest request;

	@Autowired
	ApplicationContext context;
	
	@Autowired
	DomainSpliter domainSpliter;

	@Override
	public ServiceResponseWrapperModel<List<ReminderDetailsResponse>> getAllReminders(GetLeads getLeads)
			throws CustomException {

		ServiceResponseWrapperModel<List<ReminderDetailsResponse>> response = new ServiceResponseWrapperModel<>();
		List<ReminderDetailsResponse> allReminders = new ArrayList<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
					context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(getLeads))
					.addValue("flag", "FA");
			String schema_name=request.getHeader("domainName");
//			 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
			Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {

				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					ReminderDetailsResponse reminder = new ReminderDetailsResponse();
					reminder.setId((Integer) map.get("ID"));
					reminder.setSourceId(map.get("SOURCE_ID") != null ? Integer.parseInt(map.get("SOURCE_ID").toString()) : 0);
					reminder.setRemark((String) map.get("REMARK"));
					reminder.setSource((String) map.get("SOURCE"));
					LocalDateTime l = (LocalDateTime) map.get("REMINDER_DATE_TIME");
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

					log.info(l.format(formatter));
					reminder.setRemainderDate(l.format(formatter));
					reminder.setLeadName((String) map.get("LEAD_NAME"));
					allReminders.add(reminder);
				}
				response.setData(allReminders);
				response.setErrors(new APIErrorModel("0000", "Reminder Fetched Successfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
		} catch (Exception e) {
			log.error("An unexpected error occurred", e);
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<Reminder> Save(Reminder reminder) throws CustomException {
		ServiceResponseWrapperModel<Reminder> response = new ServiceResponseWrapperModel<>();

		try {
			DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
			DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			String formattedDateTime = LocalDateTime.parse(reminder.getRemainderDate(), inputFormatter)
					.format(outputFormatter);
			reminder.setRemainderDate(formattedDateTime);

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
					context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
					.addValue("flag", "FP");

			String schema_name=request.getHeader("domainName");
//			 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
			Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);

			if ((Integer) out.get("sp_status") == 0) {
				for (Entry<String, Object> map : out.entrySet()) {
					log.info(map.getKey() + ":" + map.getValue());
				}
				response.setData(reminder);
				response.setErrors(new APIErrorModel("0000", "Reminder Details Saved"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
		} catch (DataAccessException e) {
			log.error("Database access error", e);
		} catch (Exception e) {
			log.error("An unexpected error occurred", e);
		}
		return response;
	}

	@Override
   public ServiceResponseWrapperModel<Reminder> closeReminder(Reminder reminder) throws CustomException {
		ServiceResponseWrapperModel<Reminder> response = new ServiceResponseWrapperModel<>();

		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
					context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
					.addValue("flag", "C");
			String schema_name=request.getHeader("domainName");
//			 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
			Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);
			log.info(out);
			if ((Integer) out.get("sp_status") == 0) {
				for (Entry<String, Object> map : out.entrySet()) {
					log.info(map.getKey() + ":" + map.getValue());
				}
				response.setData(reminder);
				response.setErrors(new APIErrorModel("0000", "Reminder Closed."));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}

		} catch (Exception e) {
			log.error("An unexpected error occurred", e);
		}
		return response;
	}

	 public ServiceResponseWrapperModel<Reminder> addOneDayToReminder(Reminder reminder) throws CustomException {
		if (reminder == null || reminder.getRemainderDate() == null) {
			throw new CustomException("Reminder or Reminder Date is null");
		}
		ServiceResponseWrapperModel<Reminder> response = new ServiceResponseWrapperModel<>();
		log.info("Request" + reminder);
		try {
			// Fetch the current reminder date
			LocalDateTime currentReminderDate = LocalDateTime.parse(reminder.getRemainderDate(),
					DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
			// Add one day to the current reminder date
			LocalDateTime newReminderDate = currentReminderDate.plusDays(1);
			// Format the new date to match your date format
			String formattedNewReminderDate = newReminderDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
			// Set the new reminder date
			reminder.setRemainderDate(formattedNewReminderDate);

			reminder.setId(reminder.getId());
			reminder.setRemainderDate(formattedNewReminderDate);
			log.info(reminder + "JSON OBJECT ");
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
					context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
					.addValue("flag", "AU");
			String schema_name=request.getHeader("domainName");
//			 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
			Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);

			if ((Integer) out.get("sp_status") == 0) {
				for (Entry<String, Object> map : out.entrySet()) {
					log.info(map.getKey() + ":" + map.getValue());
				}
				response.setData(reminder);
				response.setErrors(new APIErrorModel("0000", ""));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
		} catch (DateTimeParseException e) {
			throw new CustomException("Failed to parse date: " + reminder.getRemainderDate());
		} catch (Exception e) {
			throw new CustomException("An error occurred while updating reminder date");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ReminderDetailsResponse> getReminderDetails(Reminder reminder) throws CustomException {
			ServiceResponseWrapperModel<ReminderDetailsResponse> response = new  ServiceResponseWrapperModel<>();
			ReminderDetailsResponse reminderDetailsResponse=new ReminderDetailsResponse();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
					context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
					.addValue("flag", "F");
			String schema_name=request.getHeader("domainName");
//			 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
			Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {

				List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : d) {
					reminderDetailsResponse.setId((Integer) map.get("ID"));
					reminderDetailsResponse.setSourceId(
							map.get("SOURCE_ID") != null ? Integer.parseInt(map.get("SOURCE_ID").toString()) : 0);
					reminderDetailsResponse.setRemark((String) map.get("REMARK"));
					reminderDetailsResponse.setSource((String) map.get("SOURCE"));
					LocalDateTime l = (LocalDateTime) map.get("REMINDER_DATE_TIME");
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

					log.info(l.format(formatter));
					reminderDetailsResponse.setRemainderDate(l.format(formatter));
					reminderDetailsResponse.setReminderStatus((Integer) map.get("REMINDER_STATUS"));
					reminderDetailsResponse.setUserId((Integer) map.get("USER_ID"));
				}
				response.setData(reminderDetailsResponse);
				response.setErrors(new APIErrorModel("0000", "Reminder Details Fetched Successfully"));

			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
		} catch (Exception e) {
			log.error("An unexpected error occurred", e);
		}
		return response;
	}
	
	@Override
	public ServiceResponseWrapperModel<ReminderDetailsResponse> getLeadReminderDetails(Reminder reminder) throws CustomException {
			ServiceResponseWrapperModel<ReminderDetailsResponse> response = new  ServiceResponseWrapperModel<>();
			ReminderDetailsResponse reminderDetailsResponse=new ReminderDetailsResponse();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
					context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
					.addValue("flag", "FL");
			String schema_name=request.getHeader("domainName");
//			 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
			Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {

				List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : d) {
					reminderDetailsResponse.setId((Integer) map.get("ID"));
					reminderDetailsResponse.setSourceId(
							map.get("SOURCE_ID") != null ? Integer.parseInt(map.get("SOURCE_ID").toString()) : 0);
					reminderDetailsResponse.setRemark((String) map.get("REMARK"));
					reminderDetailsResponse.setSource((String) map.get("SOURCE"));
					LocalDateTime l = (LocalDateTime) map.get("REMINDER_DATE_TIME");
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

					log.info(l.format(formatter));
					reminderDetailsResponse.setRemainderDate(l.format(formatter));
					reminderDetailsResponse.setReminderStatus((Integer) map.get("REMINDER_STATUS"));
					reminderDetailsResponse.setUserId((Integer) map.get("USER_ID"));
				}
				response.setData(reminderDetailsResponse);
				response.setErrors(new APIErrorModel("0000", ""));

			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
		} catch (Exception e) {
			log.error("An unexpected error occurred", e);
		}
		return response;
	}
	 
	@Override
    public ServiceResponseWrapperModel<Reminder> update(Reminder reminder) throws CustomException {
		ServiceResponseWrapperModel<Reminder> response = new  ServiceResponseWrapperModel<>();
		log.info("in lead deatils update call" + reminder);
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
				.addValue("flag", "U");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
		}

		if ((Integer) out.get("sp_status") == 0) {
			response.setErrors(new APIErrorModel("0000", "Reminder Details Updated"));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}
	
	@Override
    public ServiceResponseWrapperModel<Reminder> updateleadReminder(Reminder reminder) throws CustomException {
		ServiceResponseWrapperModel<Reminder> response = new  ServiceResponseWrapperModel<>();
		log.info("in lead deatils update call" + reminder);
 		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
				.addValue("flag", "UL");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
		}

		if ((Integer) out.get("sp_status") == 0) {
			response.setErrors(new APIErrorModel("0000", "Lead Reminder details Updated Successfully "));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}
	
	@Override
    public ServiceResponseWrapperModel<List<ReminderDetailsResponse>> getUserReminderDetails(Reminder reminder) throws CustomException {
        ServiceResponseWrapperModel<List<ReminderDetailsResponse>> response = new  ServiceResponseWrapperModel<>();
    try {
        List<ReminderDetailsResponse> ReminderList= new ArrayList<>();
        log.info(":::Request in getUserReminder "+reminder);
        SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
                context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
        SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
                .addValue("flag", "FU");
        String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
        Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);
        log.info(out);
        log.info(out.get("sp_status"));
        log.info(out.get("message"));

        if ((Integer) out.get("sp_status") == 0) {

            List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
            for (Map<String, Object> map : d) {
                ReminderDetailsResponse reminderDetailsResponse=new ReminderDetailsResponse();

                reminderDetailsResponse.setId((Integer) map.get("ID"));
                reminderDetailsResponse.setSourceId(
                        map.get("SOURCE_ID") != null ? Integer.parseInt(map.get("SOURCE_ID").toString()) : 0);
                reminderDetailsResponse.setRemark((String) map.get("REMARK"));
                reminderDetailsResponse.setSource((String) map.get("SOURCE"));
                LocalDateTime l = (LocalDateTime) map.get("REMINDER_DATE_TIME");
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                log.info(l.format(formatter));
                reminderDetailsResponse.setRemainderDate(l.format(formatter));
            //    reminderDetailsResponse.setReminderStatus((Integer) map.get("REMINDER_STATUS"));
                reminderDetailsResponse.setUserId((Integer) map.get("USER_ID"));
                ReminderList.add(reminderDetailsResponse);
            }
            response.setData(ReminderList);
            response.setErrors(new APIErrorModel("0000", ""));

        } else {
            log.info(out.get("sp_status"));
            log.info(out.get("message"));
            response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
            throw new CustomException("Please Try again later!!");
        }
    } catch (Exception e) {
        log.error("An unexpected error occurred", e);
    }
    return response;
}

@Override
    public ServiceResponseWrapperModel<Integer> getRemindersCount(Reminder reminder) throws CustomException {
        ServiceResponseWrapperModel<Integer> response = new  ServiceResponseWrapperModel<>();
    try {
        log.info(":::Request in getUserReminder "+reminder);
        SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
                context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
        SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(reminder))
                .addValue("flag", "RC");
        String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
        Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_REMINDER").execute(in);
        log.info(out);
        log.info(out.get("sp_status"));
        log.info(out.get("message"));
       // Integer count = 0; // Initialize count here
        if ((Integer) out.get("sp_status") == 0) {

            List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
            Integer count = 0;

            for (Map<String, Object> map : resultSet) {
                count = ((Number) map.get("count")).intValue(); // Safely cast to Integer
                log.info(":::count {}", count);
            }

            response.setData(count);
            response.setErrors(new APIErrorModel("0000", "Today Reminders Fetched Successfully"));
        } else {
            log.info(out.get("sp_status"));
            log.info(out.get("message"));
            response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
            throw new CustomException("Please Try again later!!");
        }
    } catch (Exception e) {
        log.error("An unexpected error occurred", e);
    }
    return response;
} 

}
