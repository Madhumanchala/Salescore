package com.comunus.salesCore.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TotalTargetDetails {
	

    private Integer id;
    private String financialYear;
    private BigDecimal totaltarget;
    private BigDecimal assignedtarget;
    private BigDecimal unassignedtarget;
    private String createdDate;
    private String modifyDate;
    private String status;
    private String flag;
    private List<TargetDetails> targetdetails;
   


}
