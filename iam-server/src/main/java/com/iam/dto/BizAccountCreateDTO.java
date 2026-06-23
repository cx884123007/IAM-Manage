package com.iam.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BizAccountCreateDTO {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "账号编号不能为空")
    private String accountNo;

    private String password;
    private String phone;
    private String email;
    private Long deptId;
    private Integer status;
    private String description;
}
