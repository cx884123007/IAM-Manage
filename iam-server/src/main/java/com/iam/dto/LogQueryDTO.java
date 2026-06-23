package com.iam.dto;

import lombok.Data;

@Data
public class LogQueryDTO {
    private String username;
    private String module;
    private Integer status;
    private String startTime;
    private String endTime;
    private Integer page = 1;
    private Integer pageSize = 10;
}
