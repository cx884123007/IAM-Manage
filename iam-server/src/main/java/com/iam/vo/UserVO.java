package com.iam.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String accountNo;
    private Boolean backendLogin;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Integer gender;
    private Long deptId;
    private String deptName;
    private Integer status;
    private List<Long> roleIds;
    private List<String> roleNames;
    private LocalDateTime createTime;
}
