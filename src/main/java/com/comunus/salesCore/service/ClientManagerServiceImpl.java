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
import com.comunus.salesCore.model.ClientManagerDetails;
import com.comunus.salesCore.model.ClientManagerResponse;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.utility.DomainSpliter;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Repository
public class ClientManagerServiceImpl implements ClientManagerService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	HttpServletRequest request;

	@Autowired
	ApplicationContext context;
	
	@Autowired
	DomainSpliter domainSpliter;
	
	@Override
	public ServiceResponseWrapperModel<ClientManagerDetails> Save(ClientManagerDetails clientManagerDetails) throws CustomException {
		ServiceResponseWrapperModel<ClientManagerDetails> response = new  ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(clientManagerDetails))
				.addValue("flag", "I");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_MANAGER").execute(in);
		log.info("Request in core "+clientManagerDetails);
		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			response.setData(clientManagerDetails);
			response.setErrors(new APIErrorModel("0000", "Client Manager Details Saved Successfully"));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<List<ClientManagerResponse>> getAllClientManagerDetails(ClientManagerDetails clientManagerDetails) throws CustomException {
		ServiceResponseWrapperModel<List<ClientManagerResponse>> response = new  ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		log.info(new JSONObject(clientManagerDetails));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(clientManagerDetails)) 
				.addValue("flag", "FCM"); // Use 'FCM' flag to fetching all managers of client
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));

		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_MANAGER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<ClientManagerResponse> allClientmanager = new ArrayList<>();

			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			
			
			for (Map<String, Object> map : resultSet) {
				ClientManagerResponse clientManagerDetail=new ClientManagerResponse();
				Integer clientid = (Integer) map.get("CLIENT_ID");
				clientManagerDetail.setId((Integer)map.get("ID"));
				clientManagerDetail.setClientid(clientid != null ? clientid : 0);
				clientManagerDetail.setManagername((String) map.get("MANAGER_NAME"));
				clientManagerDetail.setMobileno((String) map.get("MOBILE_NO"));
				clientManagerDetail.setEmailId((String) map.get("EMAIL_ID"));
				clientManagerDetail.setDesignation((String) map.get("DESIGNATION"));
				Integer departmentid = (Integer) map.get("DEPARTMENT_ID");
				clientManagerDetail.setDepartmentid(departmentid != null ? departmentid : 0);
				allClientmanager.add(clientManagerDetail);
			}
			log.info("::::::::::++++"+allClientmanager);
			response.setData(allClientmanager);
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
	public ServiceResponseWrapperModel<ClientManagerDetails> updateClieManager(ClientManagerDetails clientManagerDetails) throws CustomException {
		ServiceResponseWrapperModel<ClientManagerDetails> response=new ServiceResponseWrapperModel<>();

	//public ClientManagerDetails updateClieManager(ClientManagerDetails clientManagerRequest) throws CustomException {
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(clientManagerDetails))
				.addValue("flag", "U");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_MANAGER").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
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
	public ServiceResponseWrapperModel<ClientManagerResponse> getClieManagerDetails(ClientManagerDetails clientManagerDetails) 
			throws CustomException {

		ServiceResponseWrapperModel<ClientManagerResponse> response=new ServiceResponseWrapperModel<>();

		ClientManagerResponse clientManagerResponse=new ClientManagerResponse();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(clientManagerDetails))
				.addValue("flag", "F");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_CLIENT_MANAGER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {

			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : d) {
				clientManagerResponse.setId((Integer) map.get("ID"));
				clientManagerResponse.setClientid((Integer) map.get("CLIENT_ID"));
				clientManagerResponse.setManagername((String) map.get("MANAGER_NAME"));
				clientManagerResponse.setMobileno((String) map.get("MOBILE_NO"));
				clientManagerResponse.setEmailId((String) map.get("EMAIL_ID"));
				clientManagerResponse.setDesignation((String) map.get("DESIGNATION"));
				clientManagerResponse.setDepartmentid((Integer) map.get("DEPARTMENT_ID"));
			}
			response.setData(clientManagerResponse);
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
