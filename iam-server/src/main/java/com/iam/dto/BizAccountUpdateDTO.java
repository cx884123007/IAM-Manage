package com.iam.dto;

import lombok.Data;

@Data
public class BizAccountUpdateDTO {

    private String name;
    private String accountNo;
    private String password;
    private String phone;
    private String email;
    private Long deptId;
    private Integer backendLogin;
    private Integer status;
    private String description;
}
