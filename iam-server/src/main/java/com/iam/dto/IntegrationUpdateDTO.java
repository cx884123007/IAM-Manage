package com.iam.dto;
import lombok.Data;
@Data
public class IntegrationUpdateDTO {
    private String name; private String code; private String description;
    private String baseUrl; private Integer hasSync; private Integer hasAuth; private Integer status;
}
