package com.iam.dto;

import lombok.Data;

@Data
public class UserQueryDTO {
    private String username;
    private String accountNo;
    private String nickname;
    private Integer status;
    private Long deptId;
    private Integer page = 1;
    private Integer pageSize = 10;
}
