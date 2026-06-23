package com.iam.dto;
import jakarta.validation.constraints.NotBlank; import lombok.Data;
@Data
public class IntegrationCreateDTO {
    @NotBlank private String name; @NotBlank private String code;
    private String description; private String baseUrl;
    private Integer hasSync; private Integer hasAuth; private Integer status;
}
