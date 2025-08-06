package com.comunus.salesCore.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.GetUserDetailsResponse;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.model.TargetDetails;
import com.comunus.salesCore.model.TotalTargetDetails;
import com.comunus.salesCore.utility.DomainSpliter;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Repository
public class TargetServiceImpl implements TargetService{
	
	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	HttpServletRequest request;

	@Autowired
	ApplicationContext context;
	
	@Autowired
	DomainSpliter domainSpliter;
	
	@Override
    public ServiceResponseWrapperModel<List<GetUserDetailsResponse>> getManagerDetails(GetUserDetails getUserDetails)
            throws CustomException {
        ServiceResponseWrapperModel<List<GetUserDetailsResponse>> response = new ServiceResponseWrapperModel<>();
        List<GetUserDetailsResponse> userDetailsList = new ArrayList<>();
        List<GetUserDetailsResponse> userDetailsList1 = new ArrayList<>();

        SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
                context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
        SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(getUserDetails))
                .addValue("flag", "FM");
        String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
        Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(in);
        log.info(out);
        log.info(out.get("sp_status"));
        if ((Integer) out.get("sp_status") == 0) {
            List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
            for (Map<String, Object> map : d) {
                GetUserDetailsResponse userDetails = new GetUserDetailsResponse();
                userDetails.setId((Integer) map.get("ID"));
                userDetails.setFirstName((String) map.get("FIRST_NAME"));
                userDetails.setLastName((String) map.get("LAST_NAME"));
                userDetails.setEmailId((String) map.get("EMAIL_ID"));
                userDetails.setMobileNo((String) map.get("MOBILE_NO"));
                userDetails.setRole((String) map.get("ROLE"));
                userDetails.setZone((int) map.get("ZONE"));
                userDetails.setCountry((int) map.get("COUNTRY"));
                userDetails.setManagerId((int) map.get("MANAGER_ID"));
                userDetailsList.add(userDetails);
            }	

            log.info("::::--00000---" + userDetailsList);
           }
            for (GetUserDetailsResponse getUserDetailsResponse : userDetailsList) {
                GetUserDetails getUserDetailsreq=new GetUserDetails();
                getUserDetailsreq.setId(getUserDetailsResponse.getId());
                getUserDetailsreq.setManagerId(getUserDetailsResponse.getManagerId());
                getUserDetailsreq.setZone(getUserDetailsResponse.getZone());
                log.info(":::::::::==="+getUserDetailsreq);
                SqlParameterSource inn = new MapSqlParameterSource().addValue("Json_data", new JSONObject(getUserDetailsreq))
                        .addValue("flag", "FB");
                //String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
                Map<String, Object> outt = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_USER_DETAILS").execute(inn);
                log.info(outt);

                log.info(outt.get("sp_status"));
                log.info(outt.get("message"));
                if ((Integer) outt.get("sp_status") == 0) {
                    List<Map<String, Object>> dd = (List<Map<String, Object>>) outt.get("#result-set-1");
                    for (Map<String, Object> map : dd) {
                        GetUserDetailsResponse userDetails = new GetUserDetailsResponse();
                        userDetails.setId((Integer) map.get("ID"));
                        userDetails.setFirstName((String) map.get("FIRST_NAME"));
                        userDetails.setLastName((String) map.get("LAST_NAME"));
                        userDetails.setEmailId((String) map.get("EMAIL_ID"));
                        userDetails.setMobileNo((String) map.get("MOBILE_NO"));
                        userDetails.setRole((String) map.get("ROLE"));
                        userDetails.setZone((int) map.get("ZONE"));
                        userDetails.setCountry((int) map.get("COUNTRY"));
                        userDetails.setManagerId((int) map.get("MANAGER_ID"));
                        userDetailsList1.add(userDetails);
                    }
                    response.setData(userDetailsList1);
                    log.info("::::---doo-11111-" + userDetailsList1);
                    response.setErrors(new APIErrorModel("0000", ""));
            }
        else {
            log.info(out.get("sp_status"));
            log.info(out.get("message"));
            response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
            throw new CustomException("Please Try again later!!");
        }
        }
        return response;
    }


	@Override
	public ServiceResponseWrapperModel<TargetDetails> saveTarget(TargetDetails targetDetails) throws CustomException {
		ServiceResponseWrapperModel<TargetDetails> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(targetDetails))
				.addValue("flag", "IT");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_TARGET").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
		}

		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			response.setData(targetDetails);
			response.setErrors(new APIErrorModel("0000", "Target Details Saved Succesfully."));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}


	@Override
	public ServiceResponseWrapperModel<TotalTargetDetails> saveTotalTarget(TotalTargetDetails totalTargetDetails)
			throws CustomException {
		ServiceResponseWrapperModel<TotalTargetDetails> response = new ServiceResponseWrapperModel<>();
		
		log.info("totalTargetDetails :::::"+totalTargetDetails);
		
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(totalTargetDetails))
				.addValue("flag", "TT");
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_TARGET").execute(in);
		for (Entry<String, Object> map : out.entrySet()) {
			log.info(map.getKey() + ":" + map.getValue());
		}

		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			response.setData(totalTargetDetails);
			response.setErrors(new APIErrorModel("0000", "Total Target Details Saved"));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}


	@Override
	public ServiceResponseWrapperModel<List<TotalTargetDetails>> getAllTargetData() throws CustomException {
		
		ServiceResponseWrapperModel<List<TotalTargetDetails>> response = new ServiceResponseWrapperModel<>();
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}") // Empty
				.addValue("flag", "FM"); 
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
    	log.info("Inside salesCore getAllTargetData Method Serviceimpl");

		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_TARGET").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			log.info("Inside IF Error");
		    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // or any other format
		   // DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // or any other format

			List<TotalTargetDetails> allTargets = new ArrayList<>();
			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				TotalTargetDetails totalTargetDetails=new TotalTargetDetails();
				
				totalTargetDetails.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
		        totalTargetDetails.setTotaltarget((BigDecimal) map.get("TOTAL_TARGET"));
			     totalTargetDetails.setAssignedtarget((BigDecimal) map.get("ASSIGNED_TARGET"));
			        totalTargetDetails.setUnassignedtarget((BigDecimal) map.get("UNASSIGNED_TARGET"));
			        
				 Object createdDateObject = map.get("CREATED_DATE");
			        if (createdDateObject != null) {
			            LocalDateTime modifyDate = (LocalDateTime) createdDateObject;
			            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
			        } else {
			            totalTargetDetails.setCreatedDate("");  // If MODIFY_DATE is null, set it to null
			        }
			        
			        Object modifyDateObject = map.get("MODIFY_DATE");
			        if (modifyDateObject != null) {
			            LocalDateTime modifyDate = (LocalDateTime) modifyDateObject;
			            totalTargetDetails.setModifyDate(modifyDate.format(formatter));  // Format LocalDateTime to String
			        } else {
			            totalTargetDetails.setModifyDate("");  // If MODIFY_DATE is null, set it to null
			        }
			        
			        totalTargetDetails.setStatus((String) map.get("STATUS"));;
			        
				allTargets.add(totalTargetDetails);
			}
			response.setData(allTargets);
			response.setErrors(new APIErrorModel("0000", "All Target Details Fetched successfully "));
		} else {
			log.info("Inside else Error");
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}


	@Override
	public ServiceResponseWrapperModel<TotalTargetDetails> getTargetDetails(TotalTargetDetails totalTargetDetails)
			throws CustomException {
		ServiceResponseWrapperModel<TotalTargetDetails> response = new ServiceResponseWrapperModel<>();
		TotalTargetDetails totalTargetDetailsRes=new TotalTargetDetails();
		
		log.info("dddddddd"+totalTargetDetails);
		log.info("Checking data "+totalTargetDetails.getStatus());
		if(totalTargetDetails.getStatus().equals("1"))
		{
			log.info("INSIDE IF Checking data "+totalTargetDetails.getStatus());

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
					context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(totalTargetDetails))
					.addValue("flag", "FT");
			String schema_name=request.getHeader("domainName");
//			 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
			Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_TARGET").execute(in);
			log.info("RESULT SET HERE "+out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
			    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // or any other format
			    List<TargetDetails> targetDetailsList = new ArrayList<>();

				List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : d) {
					
//					   totalTargetDetailsRes.setId((Integer) map.get("total_target_id"));
//			            totalTargetDetailsRes.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
//			            totalTargetDetailsRes.setTotaltarget((BigDecimal) map.get("TOTAL_TARGET"));
//			            totalTargetDetailsRes.setAssignedtarget((BigDecimal) map.get("ASSIGNED_TARGET"));
//			            totalTargetDetailsRes.setUnassignedtarget((BigDecimal) map.get("UNASSIGNED_TARGET"));
//			            totalTargetDetailsRes.setStatus((String) map.get("STATUS"));
//			            
//			            Object createdDateObject = map.get("total_created_date");
//				        if (createdDateObject != null) {
//				            LocalDateTime modifyDate = (LocalDateTime) createdDateObject;
//				            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
//				        } else {
//				            totalTargetDetails.setCreatedDate("");  // If MODIFY_DATE is null, set it to null
//				        }
//				        
//				        Object modifyDateObject = map.get("total_modify_date");
//				        if (modifyDateObject != null) {
//				            LocalDateTime modifyDate = (LocalDateTime) modifyDateObject;
//				            totalTargetDetails.setModifyDate(modifyDate.format(formatter));  // Format LocalDateTime to String
//				        } else {
//				            totalTargetDetails.setModifyDate("");  // If MODIFY_DATE is null, set it to null
//				        }
//				        
//			            //totalTargetDetailsRes.setModifyDate((String) map.get("total_modify_date"));
//
//			            // Create and set the data for TargetDetails
//			            TargetDetails targetDetails = new TargetDetails();
//				        targetDetails.setId(map.get("target_id") != null ? Integer.parseInt(map.get("target_id").toString()) : 0);
//			            targetDetails.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
//			            targetDetails.setEmpId((Integer) map.get("EMP_ID"));
//			            
//			            targetDetails.setFirstName((String) map.get("FIRST_NAME"));
//			            targetDetails.setLastName((String) map.get("LAST_NAME"));;
//			            targetDetails.setRole((String) map.get("ROLE"));	
//			            
//			            targetDetails.setZone(map.get("ZONE") != null ? Integer.parseInt(map.get("ZONE").toString()) : 0);
//			            targetDetails.setManagerId(map.get("MANAGER_ID") != null ? Integer.parseInt(map.get("MANAGER_ID").toString()) : 0);
//			            
//			            targetDetails.setTarget((BigDecimal) map.get("TARGET"));
//			            targetDetails.setZoneId(map.get("ZONE_ID") != null ? Integer.parseInt(map.get("ZONE_ID").toString()) : 0);
//			            targetDetails.setZoneName(map.get("ZONE_NAME") != null ? map.get("ZONE_NAME").toString() : "");	
//			            targetDetails.setStatus((String) map.get("STATUS"));;
//			            
//			            Object targetcreatedDateObject = map.get("target_created_date");
//				        if (targetcreatedDateObject != null) {
//				            LocalDateTime modifyDate = (LocalDateTime) targetcreatedDateObject;
//				            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
//				        } else {
//				            totalTargetDetails.setCreatedDate("");  // If MODIFY_DATE is null, set it to null
//				        }
//				        
//				        Object targetmodifyDateObject = map.get("target_modify_date");
//				        if (targetmodifyDateObject != null) {
//				            LocalDateTime modifyDate = (LocalDateTime) targetmodifyDateObject;
//				            totalTargetDetails.setModifyDate(modifyDate.format(formatter));  // Format LocalDateTime to String
//				        } else {
//				            totalTargetDetails.setModifyDate("");  // If MODIFY_DATE is null, set it to null
//				        }
//				        
//			          //  targetDetails.setModifyDate((String) map.get("target_modify_date"));
//
//			            targetDetailsList.add(targetDetails);
//			            totalTargetDetailsRes.setTargetdetails(targetDetailsList);
					
					  totalTargetDetailsRes.setId((Integer) map.get("total_target_id"));
			            totalTargetDetailsRes.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
			            totalTargetDetailsRes.setTotaltarget((BigDecimal) map.get("TOTAL_TARGET"));
			            totalTargetDetailsRes.setAssignedtarget((BigDecimal) map.get("ASSIGNED_TARGET"));
			            totalTargetDetailsRes.setUnassignedtarget((BigDecimal) map.get("UNASSIGNED_TARGET"));
			            totalTargetDetailsRes.setStatus((String) map.get("STATUS"));
			            
			            Object createdDateObject = map.get("total_created_date");
				        if (createdDateObject != null) {
				            LocalDateTime modifyDate = (LocalDateTime) createdDateObject;
				            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
				        } else {
				            totalTargetDetails.setCreatedDate("");  // If MODIFY_DATE is null, set it to null
				        }
				        
			            totalTargetDetailsRes.setModifyDate((String) map.get("total_modify_date"));

			            // Create and set the data for TargetDetails
			            TargetDetails targetDetails = new TargetDetails();
				        targetDetails.setId(map.get("target_id") != null ? Integer.parseInt(map.get("target_id").toString()) : 0);
			            targetDetails.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
			            targetDetails.setEmpId((Integer) map.get("EMP_ID"));
			            
			            targetDetails.setFirstName((String) map.get("FIRST_NAME"));
			            targetDetails.setLastName((String) map.get("LAST_NAME"));;
			            targetDetails.setRole((String) map.get("ROLE"));	
			            
			            targetDetails.setZone(map.get("ZONE") != null ? Integer.parseInt(map.get("ZONE").toString()) : 0);
			            targetDetails.setManagerId(map.get("MANAGER_ID") != null ? Integer.parseInt(map.get("MANAGER_ID").toString()) : 0);
			            
			            targetDetails.setTarget((BigDecimal) map.get("TARGET"));
			            targetDetails.setZoneId(map.get("ZONE_ID") != null ? Integer.parseInt(map.get("ZONE_ID").toString()) : 0);
			            targetDetails.setZoneName(map.get("ZONE_NAME") != null ? map.get("ZONE_NAME").toString() : "");	
			            targetDetails.setStatus((String) map.get("STATUS"));;
			            
			            Object targetcreatedDateObject = map.get("target_created_date");
				        if (targetcreatedDateObject != null) {
				            LocalDateTime modifyDate = (LocalDateTime) targetcreatedDateObject;
				            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
				        } else {
				            totalTargetDetails.setCreatedDate(null);  // If MODIFY_DATE is null, set it to null
				        }
				        
			            targetDetails.setModifyDate((String) map.get("target_modify_date"));

			            targetDetailsList.add(targetDetails);
			            totalTargetDetailsRes.setTargetdetails(targetDetailsList);

					
				}
				response.setData(totalTargetDetailsRes);
				response.setErrors(new APIErrorModel("0000", ""));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
			
			
		} else {
			
			log.info("INSIDE ELSE Checking data "+totalTargetDetails.getStatus());

				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
						context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
				SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(totalTargetDetails))
						.addValue("flag", "FV");
				String schema_name=request.getHeader("domainName");
//				 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
				Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_TARGET").execute(in);
				log.info("RESULT SET HERE "+out);
				log.info(out.get("sp_status"));
				log.info(out.get("message"));

				if ((Integer) out.get("sp_status") == 0) {
				    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // or any other format
				    List<TargetDetails> targetDetailsList = new ArrayList<>();

					List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
					for (Map<String, Object> map : d) {
						
						 totalTargetDetailsRes.setId((Integer) map.get("total_target_id"));
				            totalTargetDetailsRes.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
				            totalTargetDetailsRes.setTotaltarget((BigDecimal) map.get("TOTAL_TARGET"));
				            totalTargetDetailsRes.setAssignedtarget((BigDecimal) map.get("ASSIGNED_TARGET"));
				            totalTargetDetailsRes.setUnassignedtarget((BigDecimal) map.get("UNASSIGNED_TARGET"));
				            totalTargetDetailsRes.setStatus((String) map.get("STATUS"));
				            
				            Object createdDateObject = map.get("total_created_date");
					        if (createdDateObject != null) {
					            LocalDateTime modifyDate = (LocalDateTime) createdDateObject;
					            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
					        } else {
					            totalTargetDetails.setCreatedDate("");  // If MODIFY_DATE is null, set it to null
					        }
					        
					        Object modifyDateObject = map.get("total_modify_date");
					        if (modifyDateObject != null) {
					            LocalDateTime modifyDate = (LocalDateTime) modifyDateObject;
					            totalTargetDetails.setModifyDate(modifyDate.format(formatter));  // Format LocalDateTime to String
					        } else {
					            totalTargetDetails.setModifyDate("");  // If MODIFY_DATE is null, set it to null
					        }
					        
				            //totalTargetDetailsRes.setModifyDate((String) map.get("total_modify_date"));

				            // Create and set the data for TargetDetails
				            TargetDetails targetDetails = new TargetDetails();
					        targetDetails.setId(map.get("target_id") != null ? Integer.parseInt(map.get("target_id").toString()) : 0);
				            targetDetails.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
				            targetDetails.setEmpId((Integer) map.get("EMP_ID"));
				            
				            targetDetails.setFirstName((String) map.get("FIRST_NAME"));
				            targetDetails.setLastName((String) map.get("LAST_NAME"));;
				            targetDetails.setRole((String) map.get("ROLE"));	
				            
				            targetDetails.setZone(map.get("ZONE") != null ? Integer.parseInt(map.get("ZONE").toString()) : 0);
				            targetDetails.setManagerId(map.get("MANAGER_ID") != null ? Integer.parseInt(map.get("MANAGER_ID").toString()) : 0);
				            
				            targetDetails.setTarget((BigDecimal) map.get("TARGET"));
				            targetDetails.setZoneId(map.get("ZONE_ID") != null ? Integer.parseInt(map.get("ZONE_ID").toString()) : 0);
				            targetDetails.setZoneName(map.get("ZONE_NAME") != null ? map.get("ZONE_NAME").toString() : "");	
				            targetDetails.setStatus((String) map.get("STATUS"));;
				            
				            Object targetcreatedDateObject = map.get("target_created_date");
					        if (targetcreatedDateObject != null) {
					            LocalDateTime modifyDate = (LocalDateTime) targetcreatedDateObject;
					            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
					        } else {
					            totalTargetDetails.setCreatedDate("");  // If MODIFY_DATE is null, set it to null
					        }
					        
					        Object targetmodifyDateObject = map.get("target_modify_date");
					        if (targetmodifyDateObject != null) {
					            LocalDateTime modifyDate = (LocalDateTime) targetmodifyDateObject;
					            totalTargetDetails.setModifyDate(modifyDate.format(formatter));  // Format LocalDateTime to String
					        } else {
					            totalTargetDetails.setModifyDate("");  // If MODIFY_DATE is null, set it to null
					        }
					        
				          //  targetDetails.setModifyDate((String) map.get("target_modify_date"));

				            targetDetailsList.add(targetDetails);
				            totalTargetDetailsRes.setTargetdetails(targetDetailsList);
						
//						   totalTargetDetailsRes.setId((Integer) map.get("total_target_id"));
//				            totalTargetDetailsRes.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
//				            totalTargetDetailsRes.setTotaltarget((BigDecimal) map.get("TOTAL_TARGET"));
//				            totalTargetDetailsRes.setAssignedtarget((BigDecimal) map.get("ASSIGNED_TARGET"));
//				            totalTargetDetailsRes.setUnassignedtarget((BigDecimal) map.get("UNASSIGNED_TARGET"));
//				            totalTargetDetailsRes.setStatus((String) map.get("STATUS"));
//				            
//				            Object createdDateObject = map.get("total_created_date");
//					        if (createdDateObject != null) {
//					            LocalDateTime modifyDate = (LocalDateTime) createdDateObject;
//					            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
//					        } else {
//					            totalTargetDetails.setCreatedDate("");  // If MODIFY_DATE is null, set it to null
//					        }
//					        
//				            totalTargetDetailsRes.setModifyDate((String) map.get("total_modify_date"));
//
//				            // Create and set the data for TargetDetails
//				            TargetDetails targetDetails = new TargetDetails();
//					        targetDetails.setId(map.get("target_id") != null ? Integer.parseInt(map.get("target_id").toString()) : 0);
//				            targetDetails.setFinancialYear((String) map.get("FINANCIAL_YEAR"));
//				            targetDetails.setEmpId((Integer) map.get("EMP_ID"));
//				            
//				            targetDetails.setFirstName((String) map.get("FIRST_NAME"));
//				            targetDetails.setLastName((String) map.get("LAST_NAME"));;
//				            targetDetails.setRole((String) map.get("ROLE"));	
//				            
//				            targetDetails.setZone(map.get("ZONE") != null ? Integer.parseInt(map.get("ZONE").toString()) : 0);
//				            targetDetails.setManagerId(map.get("MANAGER_ID") != null ? Integer.parseInt(map.get("MANAGER_ID").toString()) : 0);
//				            
//				            targetDetails.setTarget((BigDecimal) map.get("TARGET"));
//				            targetDetails.setZoneId(map.get("ZONE_ID") != null ? Integer.parseInt(map.get("ZONE_ID").toString()) : 0);
//				            targetDetails.setZoneName(map.get("ZONE_NAME") != null ? map.get("ZONE_NAME").toString() : "");	
//				            targetDetails.setStatus((String) map.get("STATUS"));;
//				            
//				            Object targetcreatedDateObject = map.get("target_created_date");
//					        if (targetcreatedDateObject != null) {
//					            LocalDateTime modifyDate = (LocalDateTime) targetcreatedDateObject;
//					            totalTargetDetails.setCreatedDate(modifyDate.format(formatter));  // Format LocalDateTime to String
//					        } else {
//					            totalTargetDetails.setCreatedDate(null);  // If MODIFY_DATE is null, set it to null
//					        }
//					        
//				            targetDetails.setModifyDate((String) map.get("target_modify_date"));
//
//				            targetDetailsList.add(targetDetails);
//				            totalTargetDetailsRes.setTargetdetails(targetDetailsList);

						
					}
					response.setData(totalTargetDetailsRes);
					response.setErrors(new APIErrorModel("0000", ""));
				} else {
					log.info(out.get("sp_status"));
					log.info(out.get("message"));
					response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
					throw new CustomException("Please Try again later!!");
				}
				
		}
				return response;
	}



}
