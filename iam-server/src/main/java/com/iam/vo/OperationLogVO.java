package com.iam.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationLogVO {
    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String action;
    private String method;
    private String requestUri;
    private String ip;
    private Long duration;
    private Integer status;
    private String errorMsg;
    private LocalDateTime createTime;
}
