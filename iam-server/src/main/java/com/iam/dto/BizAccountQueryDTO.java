package com.iam.dto;

import lombok.Data;

@Data
public class BizAccountQueryDTO {

    private String name;
    private String accountNo;
    private Integer status;
    private Integer backendLogin;
    private Long deptId;

    private Integer page = 1;
    private Integer pageSize = 10;
}
