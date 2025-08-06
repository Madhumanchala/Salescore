package com.comunus.salesCore.model;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TargetDetails {

    private int id;
    private String firstName;
    private String lastName;
    private String role;
    private String financialYear;
    private Integer empId;
    private BigDecimal target;
    private Integer zone;
    private Integer managerId;
    private Integer zoneId;
    private String zoneName;
    private String createdDate;   
    private String modifyDate;
    private String status;
    private String flag;


} 
