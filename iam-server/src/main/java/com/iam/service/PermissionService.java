package com.iam.service;

import com.iam.dto.PermissionCreateDTO;
import com.iam.dto.PermissionUpdateDTO;
import com.iam.vo.PermissionVO;

import java.util.List;

public interface PermissionService {
    List<PermissionVO> getPermissionTree();
    PermissionVO getPermissionById(Long id);
    void createPermission(PermissionCreateDTO dto);
    void updatePermission(Long id, PermissionUpdateDTO dto);
    void deletePermission(Long id);
}
