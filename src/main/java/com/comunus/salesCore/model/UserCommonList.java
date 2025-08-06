package com.comunus.salesCore.model;

import java.util.List;

import com.comunus.salesCore.model.UserCountry;

import lombok.Data;

@Data
public class UserCommonList {

	private List<UserCountry> userCountryList;
	private List<UserZone> userZoneList;
	private List<UserRole> userRoleList;
	private List<Manager>  userManager;
}
