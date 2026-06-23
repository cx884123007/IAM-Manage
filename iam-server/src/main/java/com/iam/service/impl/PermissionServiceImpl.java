package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iam.common.exception.BusinessException;
import com.iam.dto.PermissionCreateDTO;
import com.iam.dto.PermissionUpdateDTO;
import com.iam.entity.Permission;
import com.iam.entity.RolePermission;
import com.iam.mapper.PermissionMapper;
import com.iam.mapper.RolePermissionMapper;
import com.iam.service.PermissionService;
import com.iam.vo.PermissionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public List<PermissionVO> getPermissionTree() {
        List<Permission> all = permissionMapper.selectList(
                new LambdaQueryWrapper<Permission>().orderByAsc(Permission::getSort));
        return buildTree(all, 0L);
    }

    @Override
    public PermissionVO getPermissionById(Long id) {
        Permission perm = permissionMapper.selectById(id);
        if (perm == null) {
            throw new BusinessException("权限不存在");
        }
        return toVO(perm);
    }

    @Override
    @Transactional
    public void createPermission(PermissionCreateDTO dto) {
        Permission perm = new Permission();
        perm.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        perm.setName(dto.getName());
        perm.setType(dto.getType());
        perm.setPath(dto.getPath());
        perm.setComponent(dto.getComponent());
        perm.setIcon(dto.getIcon());
        perm.setPermissionCode(dto.getPermissionCode());
        perm.setSort(dto.getSort() != null ? dto.getSort() : 0);
        perm.setVisible(dto.getVisible() != null ? dto.getVisible() : 1);
        perm.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        permissionMapper.insert(perm);
    }

    @Override
    @Transactional
    public void updatePermission(Long id, PermissionUpdateDTO dto) {
        Permission perm = permissionMapper.selectById(id);
        if (perm == null) {
            throw new BusinessException("权限不存在");
        }
        perm.setParentId(dto.getParentId() != null ? dto.getParentId() : perm.getParentId());
        perm.setName(dto.getName());
        perm.setType(dto.getType());
        perm.setPath(dto.getPath());
        perm.setComponent(dto.getComponent());
        perm.setIcon(dto.getIcon());
        perm.setPermissionCode(dto.getPermissionCode());
        if (dto.getSort() != null) perm.setSort(dto.getSort());
        if (dto.getVisible() != null) perm.setVisible(dto.getVisible());
        if (dto.getStatus() != null) perm.setStatus(dto.getStatus());
        permissionMapper.updateById(perm);
    }

    @Override
    @Transactional
    public void deletePermission(Long id) {
        Permission perm = permissionMapper.selectById(id);
        if (perm == null) {
            throw new BusinessException("权限不存在");
        }

        // Delete all children recursively
        deleteChildren(id);

        // Remove role-permission associations
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getPermissionId, id));

        permissionMapper.deleteById(id);
    }

    private void deleteChildren(Long parentId) {
        List<Permission> children = permissionMapper.selectList(
                new LambdaQueryWrapper<Permission>().eq(Permission::getParentId, parentId));
        for (Permission child : children) {
            deleteChildren(child.getId());
            rolePermissionMapper.delete(
                    new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getPermissionId, child.getId()));
            permissionMapper.deleteById(child.getId());
        }
    }

    private List<PermissionVO> buildTree(List<Permission> all, Long parentId) {
        List<PermissionVO> tree = new ArrayList<>();
        for (Permission perm : all) {
            if (perm.getParentId().equals(parentId)) {
                PermissionVO vo = toVO(perm);
                vo.setChildren(buildTree(all, perm.getId()));
                tree.add(vo);
            }
        }
        return tree;
    }

    private PermissionVO toVO(Permission perm) {
        PermissionVO vo = new PermissionVO();
        vo.setId(perm.getId());
        vo.setParentId(perm.getParentId());
        vo.setName(perm.getName());
        vo.setType(perm.getType());
        vo.setPath(perm.getPath());
        vo.setComponent(perm.getComponent());
        vo.setIcon(perm.getIcon());
        vo.setPermissionCode(perm.getPermissionCode());
        vo.setSort(perm.getSort());
        vo.setVisible(perm.getVisible());
        vo.setStatus(perm.getStatus());
        return vo;
    }
}
