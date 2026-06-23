package com.iam.vo;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class UserInfoVO {
    private Long id;
    private String username;
    private String accountNo;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Integer gender;
    private Long deptId;
    private String deptName;
    private Integer status;
    private List<String> roles;
    private Set<String> permissions;
    private List<MenuVO> menus;
}
