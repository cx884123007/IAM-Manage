package com.iam.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UserUpdateDTO {

    @Size(min = 3, max = 64, message = "用户名长度为3-64个字符")
    private String username;

    private String nickname;
    private String email;
    private String phone;
    private Integer gender;
    private Long deptId;
    private Integer status;
    private List<Long> roleIds;
}
