package com.iam.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BizAccountVO {

    private Long id;
    private String name;
    private String accountNo;
    private String phone;
    private String email;
    private Long deptId;
    private String deptName;
    private Integer backendLogin;
    private Integer status;
    private String description;
    private LocalDateTime createTime;
}
