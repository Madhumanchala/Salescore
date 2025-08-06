package com.comunus.salesCore.service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import com.comunus.salesCore.config.CustomException;
import com.comunus.salesCore.model.APIErrorModel;
import com.comunus.salesCore.model.GetLeads;
import com.comunus.salesCore.model.GetTracks;
import com.comunus.salesCore.model.LeadDetailsRequest;
import com.comunus.salesCore.model.LeadDetailsResponse;
import com.comunus.salesCore.model.LeadStatusResponse;
import com.comunus.salesCore.model.Leadtracker;
import com.comunus.salesCore.model.Reminder;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.utility.DomainSpliter;

import lombok.extern.log4j.Log4j2;

@Repository
@Log4j2
public class LeadServiceImpl implements LeadService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	HttpServletRequest request;

	@Autowired
	ApplicationContext context;

	@Autowired
	DomainSpliter domainSpliter;

	@Override
	public ServiceResponseWrapperModel<LeadDetailsRequest> save(LeadDetailsRequest leadDetailsRequest)
			throws CustomException {
		ServiceResponseWrapperModel<LeadDetailsRequest> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(leadDetailsRequest))
				.addValue("flag", "I")
				.addValue("file", null);
		String schema_name = request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name + "_SP_SALES_LEAD_DETAILS").execute(in);

		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			response.setData(leadDetailsRequest);
			response.setErrors(new APIErrorModel("0000", "Lead Details Saved Successfully "));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<LeadDetailsRequest> update(LeadDetailsRequest leadDetailsRequest)
			throws CustomException {
		ServiceResponseWrapperModel<LeadDetailsRequest> response = new ServiceResponseWrapperModel<>();

		//log.info("in lead deatils update call" + leadDetailsRequest);
		//log.info("::leadDetailsRequest.getWonbudget():::"+leadDetailsRequest.getWonbudget());
		
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(leadDetailsRequest))
				.addValue("flag", "U")
				.addValue("file", leadDetailsRequest.getLeadtracker().getFile());
		
		String schema_name = request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name + "_SP_SALES_LEAD_DETAILS").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
		//	log.info(map.getKey() + ":" + map.getValue());

		}

		if ((Integer) out.get("sp_status") == 0) {
			response.setErrors(new APIErrorModel("0000", ""));

		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}

		return response;
	}

	@Override
	public ServiceResponseWrapperModel<LeadDetailsResponse> getLeadDetails(LeadDetailsRequest leadDetailsRequest)
			throws CustomException {
		ServiceResponseWrapperModel<LeadDetailsResponse> response = new ServiceResponseWrapperModel<>();

		LeadDetailsResponse leadDetailsResponse = new LeadDetailsResponse();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(leadDetailsRequest))
				.addValue("flag", "F")
				.addValue("file", null);
		String schema_name = request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name + "_SP_SALES_LEAD_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {

			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : d) {
				leadDetailsResponse.setId((Integer) map.get("ID"));
				leadDetailsResponse.setProjectType((String) map.get("PROJECT_TYPE"));
				leadDetailsResponse.setClientName((String) map.get("CLIENT_NAME"));
				leadDetailsResponse.setBudget((BigDecimal) map.get("BUDGET"));
				leadDetailsResponse.setDescription((String) map.get("DESCRIPTION"));
				leadDetailsResponse.setStatus((String) map.get("STATUS"));
				leadDetailsResponse.setTimeline((String) map.get("TIMELINE"));
				leadDetailsResponse.setLeadRemark((String) map.get("LEAD_REMARK"));
				Reminder reminder = new Reminder();
				LocalDateTime l = (LocalDateTime) map.get("REMINDER_DATE_TIME");
				if (l != null) {
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
					log.info(l.format(formatter));
					reminder.setRemainderDate(l.format(formatter));
				} else {
					log.info("REMINDER_DATE_TIME is null");
					reminder.setRemainderDate(""); // or handle it as per your requirement
				}

				String remark = (String) map.get("REMARK");
				if (remark != null) {
					reminder.setRemark(remark);
				} else {
					log.info("REMARK is null");
					reminder.setRemark(""); // or handle it as per your requirement
				}
				log.info("rreminder dara " + reminder);
				leadDetailsResponse.setReminder(reminder);
			}

			response.setData(leadDetailsResponse);
			response.setErrors(new APIErrorModel("0000", "Get Lead Details Fetched Successfully"));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<List<LeadDetailsResponse>> getAllLeadDetails(GetLeads getLeads)
			throws CustomException {
		ServiceResponseWrapperModel<List<LeadDetailsResponse>> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(getLeads))
				.addValue("flag", "FA")
				.addValue("file", null);
		String schema_name = request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name + "_SP_SALES_LEAD_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<LeadDetailsResponse> allLeads = new ArrayList<>();

			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				LeadDetailsResponse leadDetailsResponse = new LeadDetailsResponse();
				leadDetailsResponse.setId((Integer) map.get("ID"));
				leadDetailsResponse.setAssignedUserName((String) map.get("ASSIGNED_TO"));
				leadDetailsResponse.setLeadName((String) map.get("LEAD_NAME"));
				leadDetailsResponse.setProjectType((String) map.get("PROJECT_TYPE"));
				leadDetailsResponse.setClientName((String) map.get("CLIENT_NAME"));
				leadDetailsResponse.setDescription((String) map.get("DESCRIPTION"));
				leadDetailsResponse.setTimeline((String) map.get("TIMELINE"));
				BigDecimal budget = (BigDecimal) map.get("BUDGET");
				leadDetailsResponse.setBudget(budget != null ? budget : new BigDecimal(0));
				leadDetailsResponse.setStatus((String) map.get("STATUS"));
				allLeads.add(leadDetailsResponse);
			}
			response.setData(allLeads);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;

	}

	@Override
	public ServiceResponseWrapperModel<List<Leadtracker>> getLeadTrack(GetTracks getTracks) throws CustomException {
		ServiceResponseWrapperModel<List<Leadtracker>> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(getTracks))
				.addValue("flag", "F");
		String schema_name = request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name + "_SP_SALES_LEAD_TRACKER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<Leadtracker> allLeadtrack = new ArrayList<>();
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : d) {
				Leadtracker leadtracker = new Leadtracker();
				leadtracker.setId((Integer) map.get("ID"));
				leadtracker.setLeadid((Integer) map.get("LEAD_ID"));
				leadtracker.setStatus((String) map.get("STATUS"));
				leadtracker.setLeadRemark((String) map.get("REMARK"));
				// Handle filename (empty string if null)
				String fileName = (String) map.get("FILE_NAME");
				leadtracker.setFilename(fileName != null ? fileName : ""); // Set filename to empty string if null
				// Handle file data (Base64 encoding if file is present)

				if (map.get("FILE") != null) {
					
					Object file = map.get("FILE");
					byte[] fileData = (byte[]) file;

	              //  String base64File = new String(fileData, StandardCharsets.UTF_8);
	                String base64File = org.apache.commons.codec.binary.Base64.encodeBase64String(fileData);
	                leadtracker.setImage(base64File); // Store the Base64 encoded file
	             //   leadtracker.setFile(fileData);
	                
				} else {
					leadtracker.setImage(null); // No file present
				}

				LocalDateTime l = (LocalDateTime) map.get("LEAD_UPDATED_TS");
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
				leadtracker.setLeadupdatedts(l.format(formatter));
				log.info(l.format(formatter));
				allLeadtrack.add(leadtracker);
			}
			response.setData(allLeadtrack);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;

	}

	@Override
	public ServiceResponseWrapperModel<List<LeadStatusResponse>> getAllLeadstatus() throws CustomException {
		ServiceResponseWrapperModel<List<LeadStatusResponse>> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag", "FA");
		String schema_name = request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name + "_SP_SALES_LEAD_STATUS_MASTER")
				.execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<LeadStatusResponse> AllLeadstatus = new ArrayList<>();

			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				LeadStatusResponse leadStatusResponse = new LeadStatusResponse();
				leadStatusResponse.setId((Integer) map.get("ID"));
				leadStatusResponse.setStatusName((String) map.get("STATUS_NAME"));
				leadStatusResponse.setIsActive((Integer) map.get("IS_ACTIVE"));
				AllLeadstatus.add(leadStatusResponse);
			}
			response.setData(AllLeadstatus);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

}
