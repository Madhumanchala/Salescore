package com.comunus.salesCore.service;

import java.math.BigInteger;
import java.util.ArrayList;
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
import com.comunus.salesCore.model.ClientDetails;
import com.comunus.salesCore.model.ClientDetailsResponse;
import com.comunus.salesCore.model.ClientManagerDetails;
import com.comunus.salesCore.model.DepartmentDetailsResponse;
import com.comunus.salesCore.model.LeadDetailsRequest;
import com.comunus.salesCore.model.ProjectDetailsResponse;
import com.comunus.salesCore.model.Reminder;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.UserZone;
import com.comunus.salesCore.utility.DomainSpliter;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Repository
public class ClientServiceimpl implements ClientService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	HttpServletRequest request;

	@Autowired
	ApplicationContext context;
	
	@Autowired
	DomainSpliter domainSpliter;

	public ServiceResponseWrapperModel<ClientDetails> Save(ClientDetails clientDetails) throws CustomException {
		ServiceResponseWrapperModel<ClientDetails> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(clientDetails))
				.addValue("flag", "I");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_DETAILS").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
		}

		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			response.setData(clientDetails);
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
	public ServiceResponseWrapperModel<ClientDetails> update(ClientDetails clientDetails) throws CustomException {
		ServiceResponseWrapperModel<ClientDetails> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("json_data", new JSONObject(clientDetails))
				.addValue("flag", "U");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_DETAILS").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
		}
		
		if ((Integer) out.get("sp_status") == 0) {
			response.setData(clientDetails);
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
	public ServiceResponseWrapperModel<ClientDetailsResponse> getClientDetails(ClientDetails clientDetails)
			throws CustomException {
		ServiceResponseWrapperModel<ClientDetailsResponse> response = new ServiceResponseWrapperModel<>();
ClientDetailsResponse clientDetailsResponse=new ClientDetailsResponse();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(clientDetails))
				.addValue("flag", "FI");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {

			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : d) {
				clientDetailsResponse.setId((Integer) map.get("ID"));
				clientDetailsResponse.setClientName((String) map.get("CLIENT_NAME"));
				clientDetailsResponse.setClientNation((String) map.get("CLIENT_NATION"));
				clientDetailsResponse.setClientLocation((String) map.get("CLIENT_LOCATION"));
				clientDetailsResponse.setClientAddress((String) map.get("CLIENT_ADDRESS"));
				ClientManagerDetails clientManagerDetails=new ClientManagerDetails();
				clientManagerDetails.setId((Integer) map.get("ID"));
				clientManagerDetails.setManagername((String) map.get("MANAGER_NAME"));
				clientManagerDetails.setMobileno((String) map.get("MOBILE_NO"));
				clientManagerDetails.setEmailId((String) map.get("EMAIL_ID"));
				clientManagerDetails.setDesignation((String) map.get("DESIGNATION"));
				clientDetailsResponse.setClientManagerDetails(clientManagerDetails);
			}
			response.setData(clientDetailsResponse);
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
	public ServiceResponseWrapperModel<List<ClientDetailsResponse>> getAllClientDetailsbyid(ClientDetails clientDetails)
			throws CustomException {
		ServiceResponseWrapperModel<List<ClientDetailsResponse>> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));

		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(clientDetails)) // Empty
				.addValue("flag", "FC"); // Use 'FA' flag to indicate fetching all clients
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<ClientDetailsResponse> allClients = new ArrayList<>();
			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				ClientDetailsResponse clientDetailsResponse=new ClientDetailsResponse();
			//	ClientDetails clientDetailss = new ClientDetails();
				clientDetailsResponse.setId((Integer) map.get("ID"));
				clientDetailsResponse.setClientName((String) map.get("CLIENT_NAME"));
				clientDetailsResponse.setClientNation((String) map.get("CLIENT_NATION"));
				clientDetailsResponse.setClientLocation((String) map.get("CLIENT_LOCATION"));
				clientDetailsResponse.setClientAddress((String) map.get("CLIENT_ADDRESS"));
				allClients.add(clientDetailsResponse);
			}
			response.setData(allClients);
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
	public ServiceResponseWrapperModel<List<DepartmentDetailsResponse>> getAllDepartments() throws CustomException {
		ServiceResponseWrapperModel<List<DepartmentDetailsResponse>> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag", "FA");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_DEPARTMENT_MASTER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<DepartmentDetailsResponse> allDepartment = new ArrayList<>();

			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				DepartmentDetailsResponse departmentDetailsResponse = new DepartmentDetailsResponse();
				departmentDetailsResponse.setId((Integer) map.get("ID"));
				departmentDetailsResponse.setDepartmentName((String) map.get("DEPARTMENT_NAME"));
				allDepartment.add(departmentDetailsResponse);
			}
			response.setData(allDepartment);
			response.setErrors(new APIErrorModel("0000", "Department Details Fetched Successfully "));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<List<ClientDetailsResponse>> getAllClientDetails() throws CustomException {
		ServiceResponseWrapperModel<List<ClientDetailsResponse>> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}") // Empty
				.addValue("flag", "FA"); // Use 'FA' flag to indicate fetching all clients
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_DETAILS").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<ClientDetailsResponse> allClients = new ArrayList<>();
			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				ClientDetailsResponse clientDetailsResponse=new ClientDetailsResponse();
				//ClientDetails clientDetails = new ClientDetails();
				clientDetailsResponse.setId((Integer) map.get("ID"));
				clientDetailsResponse.setClientName((String) map.get("CLIENT_NAME"));
				clientDetailsResponse.setClientNation((String) map.get("CLIENT_NATION"));
				clientDetailsResponse.setClientLocation((String) map.get("CLIENT_LOCATION"));
				clientDetailsResponse.setClientAddress((String) map.get("CLIENT_ADDRESS"));
				clientDetailsResponse.setAssignedId((String) map.get("ASSIGNED_ID"));
				allClients.add(clientDetailsResponse);
			}
			response.setData(allClients);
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
	public ServiceResponseWrapperModel<List<ProjectDetailsResponse>> getAllProjectType() throws CustomException {
		ServiceResponseWrapperModel<List<ProjectDetailsResponse>> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag", "FA");

		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_PROJECT_MASTER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<ProjectDetailsResponse> allProjects = new ArrayList<>();

			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				ProjectDetailsResponse projectDetailsResponse = new ProjectDetailsResponse();
				projectDetailsResponse.setId((Integer) map.get("ID"));
				projectDetailsResponse.setProjecttype((String) map.get("PROJECT_TYPE"));
				allProjects.add(projectDetailsResponse);
			}
			response.setData(allProjects);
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
	public ServiceResponseWrapperModel<List<UserZone>> getAllZones() throws CustomException {
		ServiceResponseWrapperModel<List<UserZone>> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag", "FA");

		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_ZONE_MASTER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<UserZone> zoneList = new ArrayList<>();

			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				UserZone userZone = new UserZone();
				userZone.setId((Integer) map.get("ID"));
				userZone.setZoneName((String)map.get("ZONE_NAME"));
				userZone.setStatus((Integer) map.get("STATUS"));
				zoneList.add(userZone);
			}
			response.setData(zoneList);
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
