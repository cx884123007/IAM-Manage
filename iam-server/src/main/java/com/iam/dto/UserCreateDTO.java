package com.iam.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UserCreateDTO {

    @NotNull(message = "请选择业务账号")
    private Long bizAccountId;

    private List<Long> roleIds;
}
