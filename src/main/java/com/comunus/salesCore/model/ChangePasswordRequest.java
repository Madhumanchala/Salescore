package com.comunus.salesCore.model;

import lombok.Data;

@Data
public class ChangePasswordRequest {

	private String EmailId;
    private String currentPassword;
    private String newPassword;
    private String confirmPassword;

}
