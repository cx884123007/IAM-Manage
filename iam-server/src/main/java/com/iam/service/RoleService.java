package com.iam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.dto.RoleCreateDTO;
import com.iam.dto.RoleUpdateDTO;
import com.iam.vo.RoleVO;

import java.util.List;

public interface RoleService {
    Page<RoleVO> getRolePage(Integer page, Integer pageSize, String name);
    List<RoleVO> getAllRoles();
    RoleVO getRoleById(Long id);
    void createRole(RoleCreateDTO dto);
    void updateRole(Long id, RoleUpdateDTO dto);
    void deleteRole(Long id);
}
