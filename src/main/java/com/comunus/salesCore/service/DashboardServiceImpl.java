package com.comunus.salesCore.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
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
import com.comunus.salesCore.model.DashboardDatasetData;
import com.comunus.salesCore.model.DashboardDetails;
import com.comunus.salesCore.model.DashboardResponse;
import com.comunus.salesCore.model.DashboardStatusBudget;
import com.comunus.salesCore.model.GetUserDetails;
import com.comunus.salesCore.model.LeadDetailsRequest;
import com.comunus.salesCore.model.ServiceResponseWrapperModel;
import com.comunus.salesCore.utility.DomainSpliter;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Repository
public class DashboardServiceImpl implements DashboardService {
	
	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	HttpServletRequest request;

	@Autowired
	ApplicationContext context;
	
	@Autowired
	DomainSpliter domainSpliter;

	@Override
    public ServiceResponseWrapperModel<DashboardResponse> getData(String jsonRequestData) throws CustomException { // DashboardResponse
        ServiceResponseWrapperModel<DashboardResponse> response = new ServiceResponseWrapperModel<>();

        DashboardResponse dashboardResponse = new DashboardResponse();
        SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
                context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
        SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(jsonRequestData)).addValue("flag", "F");
        String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
        Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_DASHBOARD").execute(in);
        log.info(out);
        log.info(out.get("sp_status"));
        log.info(out.get("message"));

        if ((Integer) out.get("sp_status") == 0) {
            List<DashboardDatasetData> dashboardDatasetDatas = new ArrayList<>();
            List<DashboardStatusBudget> dashboardStatusBudgets = new ArrayList<>();
            List<Map<String, Object>> dashboardDatasetDataResultSet = (List<Map<String, Object>>) out.get("#result-set-1");
            for (Map<String, Object> map : dashboardDatasetDataResultSet) {
                DashboardDatasetData dashboardDatasetData = new DashboardDatasetData();
                dashboardDatasetData.setMonth((int) map.get("MONTH"));
                dashboardDatasetData.setMonthName((String) map.get("MONTH_NAME"));
                dashboardDatasetData.setBudget((BigDecimal) map.get("BUDGET"));
                dashboardDatasetData.setStatusName((String) map.get("STATUS_NAME")); 
                dashboardDatasetData.setStatus((int) map.get("STATUS"));
                dashboardDatasetData.setUserId((int) map.get("USER_ID"));
                dashboardDatasetDatas.add(dashboardDatasetData);
            }

            List<Map<String, Object>> dashboardStatusBudgetResultSet = (List<Map<String, Object>>) out.get("#result-set-2");
            for (Map<String, Object> map : dashboardStatusBudgetResultSet) {
                DashboardStatusBudget dashboardStatusBudget = new DashboardStatusBudget();
                dashboardStatusBudget.setStatusName((String) map.get("STATUS_NAME"));
                dashboardStatusBudget.setBudget((BigDecimal) map.get("BUDGET"));
                dashboardStatusBudgets.add(dashboardStatusBudget);
            }

            List<Map<String, Object>> targetResultSet = (List<Map<String, Object>>) out.get("#result-set-3");
            for (Map<String, Object> map : targetResultSet) {
                dashboardResponse.setMonthTarget((BigDecimal) map.get("MONTHLY"));
            }

            dashboardResponse.setDashboardStatusBudget(dashboardStatusBudgets);
            dashboardResponse.setDatasetData(dashboardDatasetDatas);
            dashboardResponse.setMonthList(getMonthList());

            response.setData(dashboardResponse);
            response.setErrors(new APIErrorModel("0000", ""));
        } else {
            log.info(out.get("sp_status"));
            log.info(out.get("message"));
            response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
            throw new CustomException("Please Try again later!!");
        }

        return response;

    }

     public static void main(String[] args) {
            List<String> monthsList = getMonthList();

            System.out.println("List of months from April to March of the current fiscal year:");
            for (String m : monthsList) {
                System.out.println(m);
            }
        }

        private static List<String> getMonthList() {

            LocalDate currentDate = LocalDate.now();

            Month startMonth = Month.APRIL;
            Month endMonth = Month.MARCH;

            int fiscalYearStartYear = currentDate.getMonthValue() >= Month.APRIL.getValue() ?
                                      currentDate.getYear() : currentDate.minusYears(1).getYear();

            List<String> monthsList = new ArrayList<>();

            LocalDate date = LocalDate.of(fiscalYearStartYear, startMonth, 1);
            while (date.getMonth() != endMonth) {
                monthsList.add(toPascalCase(date.getMonth().name()));
                date = date.plusMonths(1);
            }
            monthsList.add(toPascalCase(endMonth.name())); // Add March

            return monthsList;
        }

        public static String toPascalCase(String input) {
            StringBuilder result = new StringBuilder();
            boolean capitalizeNext = true;

            for (char c : input.toCharArray()) {
                if (Character.isWhitespace(c)) {
                    capitalizeNext = true;
                } else if (capitalizeNext) {
                    result.append(Character.toUpperCase(c));
                    capitalizeNext = false;
                } else {
                    result.append(Character.toLowerCase(c));
                }
            }

            return result.toString();
        }



    @Override
    public ServiceResponseWrapperModel<List<LeadDetailsRequest>> getAllBudgetStatus(String jsonRequestData)
            throws CustomException {
        ServiceResponseWrapperModel<List<LeadDetailsRequest>> response = new ServiceResponseWrapperModel<>();

        SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
                context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
        log.info(":::::::::RequestJJJJJJJJJJJJJJJJJJ"+jsonRequestData);

        SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(jsonRequestData))
                .addValue("flag", "FA");
        String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
        Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_DASHBOARD").execute(in);

        log.info("Procedure output: {}", out);
        log.info("SP Status: {}", out.get("sp_status"));
        log.info("Message: {}", out.get("message"));

        if ((Integer) out.get("sp_status") == 0) {
            List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
            List<LeadDetailsRequest> leadDetailsList = new ArrayList<>();

            for (Map<String, Object> row : resultSet) {
                LeadDetailsRequest leadDetails = new LeadDetailsRequest();

                leadDetails.setStatus(row.get("STATUS").toString());
                leadDetails.setBudget((BigDecimal) row.get("TotalBudget"));
              //  leadDetails.setW((BigDecimal) row.get("TotalBudget"));
             //   leadDetails.setWonbudget((BigDecimal) row.get("TotalWonBudget"));;
                
                leadDetailsList.add(leadDetails);
            }
            response.setData(leadDetailsList);
            response.setErrors(new APIErrorModel("0000", ""));
        } else {
            log.info("SP Status: {}", out.get("sp_status"));
            log.info("Message: {}", out.get("message"));
            response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
            throw new CustomException("Please Try again later!!");
        }

        return response;
    }

    @Override
    public ServiceResponseWrapperModel<List<LeadDetailsRequest>> getYaerBudgetStatus(String jsonRequestData)
            throws CustomException {

        ServiceResponseWrapperModel<List<LeadDetailsRequest>> response = new ServiceResponseWrapperModel<>();

        SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
                context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
        SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(jsonRequestData))
                .addValue("flag", "FA");

        String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
        Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_DASHBOARD").execute(in);

        log.info("Procedure output: {}", out);
        log.info("SP Status: {}", out.get("sp_status"));
        log.info("Message: {}", out.get("message"));

        if ((Integer) out.get("sp_status") == 0) {
            List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
            List<LeadDetailsRequest> leadDetailsList = new ArrayList<>();

            for (Map<String, Object> row : resultSet) {
                LeadDetailsRequest leadDetails = new LeadDetailsRequest();

                leadDetails.setStatus(row.get("STATUS").toString());
                leadDetails.setBudget((BigDecimal) row.get("TotalBudget"));
                leadDetails.setWonbudget((BigDecimal) row.get("TotalWonBudget"));
                leadDetailsList.add(leadDetails);
            }
            response.setData(leadDetailsList);
            response.setErrors(new APIErrorModel("0000", ""));
        } else {
            log.info("SP Status: {}", out.get("sp_status"));
            log.info("Message: {}", out.get("message"));
            response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
            throw new CustomException("Please Try again later!!");
        }

        return response;
    }

    
    
	@Override
	public ServiceResponseWrapperModel<List<DashboardDetails>> getAllbyZone(Map<String, List<Integer>> requestBody)
			throws CustomException {
	    List<Integer> zones = requestBody.get("zones");

	ServiceResponseWrapperModel<List<DashboardDetails>> response = new  ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		 // Convert zones list to JSON array
	    JSONArray zonesJson = new JSONArray(zones);
	    JSONObject jsonObject = new JSONObject();
	    jsonObject.put("zones", zonesJson);
	    
		log.info(new JSONObject(jsonObject));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data",jsonObject.toString()) 
				.addValue("flag", "FZ"); // Use 'FCM' flag to fetching all managers of client
		String schema_name=request.getHeader("domainName");
//		 String schema_name=domainSpliter.splitDomain(request.getHeader("domainName"));
		Map<String, Object> out = simpleJdbcCall.withProcedureName(schema_name+"_SP_SALES_DASHBOARD").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<DashboardDetails> allusers = new ArrayList<>();

			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			
			
			for (Map<String, Object> map : resultSet) {
				DashboardDetails dashboard=new DashboardDetails();
				//Integer clientid = (Integer) map.get("CLIENT_ID");
				dashboard.setId((Integer)map.get("ID"));
				dashboard.setFirstName((String) map.get("FIRST_NAME"));  
				dashboard.setLastName((String) map.get("LAST_NAME"));
				dashboard.setRole((String) map.get("ROLE"));
				
				allusers.add(dashboard);
			}
			log.info("::::::::::++++"+allusers);
			response.setData(allusers);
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
