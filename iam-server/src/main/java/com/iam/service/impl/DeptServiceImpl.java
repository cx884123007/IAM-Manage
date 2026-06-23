package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iam.common.exception.BusinessException;
import com.iam.dto.DeptCreateDTO;
import com.iam.dto.DeptUpdateDTO;
import com.iam.entity.BizAccount;
import com.iam.entity.Dept;
import com.iam.entity.User;
import com.iam.mapper.BizAccountMapper;
import com.iam.mapper.DeptMapper;
import com.iam.mapper.UserMapper;
import com.iam.service.DeptService;
import com.iam.vo.DeptVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DeptServiceImpl implements DeptService {

    private final DeptMapper deptMapper;
    private final UserMapper userMapper;
    private final BizAccountMapper bizAccountMapper;

    @Override
    public List<DeptVO> getDeptTree() {
        return getDeptTree(null, "admin");
    }

    @Override
    public List<DeptVO> getDeptTree(String types, String view) {
        List<Dept> all = deptMapper.selectList(
                new LambdaQueryWrapper<Dept>().orderByAsc(Dept::getSort));
        Map<Long, Dept> deptMap = new HashMap<>();
        for (Dept d : all) deptMap.put(d.getId(), d);

        // 类型过滤
        if (types != null && !types.isEmpty()) {
            Set<String> typeSet = new HashSet<>(Arrays.asList(types.split(",")));
            Set<Long> keepIds = new HashSet<>();
            for (Dept d : all) {
                if (typeSet.contains(d.getType())) {
                    Long cur = d.getId();
                    while (cur != null && cur != 0 && keepIds.add(cur)) {
                        Dept parent = deptMap.get(cur);
                        cur = (parent != null && parent.getParentId() != 0) ? parent.getParentId() : null;
                    }
                }
            }
            all = all.stream().filter(d -> keepIds.contains(d.getId())).toList();
        }

        // 账号计数
        Map<Long, Integer> acMap = new HashMap<>();
        for (BizAccount a : bizAccountMapper.selectList(null)) {
            if (a.getDeptId() != null) acMap.merge(a.getDeptId(), 1, Integer::sum);
        }

        if ("group".equals(view)) {
            return buildGroupTree(all, 0L, acMap);
        }
        return buildAdminTree(all, 0L, acMap);
    }

    /** 行政视图：parent_id 构建树，隐藏 type=group */
    private List<DeptVO> buildAdminTree(List<Dept> all, Long parentId, Map<Long, Integer> acMap) {
        List<DeptVO> tree = new ArrayList<>();
        for (Dept d : all) {
            if (d.getParentId().equals(parentId) && !"group".equals(d.getType())) {
                DeptVO vo = toVO(d);
                vo.setAccountCount(acMap.getOrDefault(d.getId(), 0));
                vo.setChildren(buildAdminTree(all, d.getId(), acMap));
                for (DeptVO c : vo.getChildren()) vo.setAccountCount(vo.getAccountCount() + c.getAccountCount());
                tree.add(vo);
            }
        }
        return tree;
    }

    /** 分组视图：group_parent_id 构建树（含分组节点） */
    private List<DeptVO> buildGroupTree(List<Dept> all, Long parentId, Map<Long, Integer> acMap) {
        List<DeptVO> tree = new ArrayList<>();
        for (Dept d : all) {
            // 确定此节点在当前视图中的"父"
            Long effectiveParent = d.getGroupParentId() != null && d.getGroupParentId() > 0
                    ? d.getGroupParentId() : d.getParentId();
            if (effectiveParent.equals(parentId)) {
                DeptVO vo = toVO(d);
                vo.setAccountCount(acMap.getOrDefault(d.getId(), 0));
                vo.setChildren(buildGroupTree(all, d.getId(), acMap));
                for (DeptVO c : vo.getChildren()) vo.setAccountCount(vo.getAccountCount() + c.getAccountCount());
                tree.add(vo);
            }
        }
        return tree;
    }

    @Override
    public DeptVO getDeptById(Long id) {
        Dept dept = deptMapper.selectById(id);
        if (dept == null) throw new BusinessException("组织不存在");
        Long cnt = bizAccountMapper.selectCount(
                new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getDeptId, id));
        DeptVO vo = toVO(dept);
        vo.setAccountCount(cnt.intValue());
        return vo;
    }

    @Override
    @Transactional
    public void createDept(DeptCreateDTO dto) {
        Dept dept = new Dept();
        dept.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        dept.setGroupParentId(dto.getGroupParentId() != null ? dto.getGroupParentId() : 0L);
        dept.setName(dto.getName());
        dept.setSort(dto.getSort() != null ? dto.getSort() : 0);
        dept.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        dept.setType(dto.getType() != null ? dto.getType() : "department");
        deptMapper.insert(dept);
    }

    @Override
    @Transactional
    public void updateDept(Long id, DeptUpdateDTO dto) {
        Dept dept = deptMapper.selectById(id);
        if (dept == null) throw new BusinessException("组织不存在");
        dept.setParentId(dto.getParentId() != null ? dto.getParentId() : dept.getParentId());
        dept.setGroupParentId(dto.getGroupParentId() != null ? dto.getGroupParentId() : dept.getGroupParentId());
        dept.setName(dto.getName());
        if (dto.getSort() != null) dept.setSort(dto.getSort());
        if (dto.getStatus() != null) dept.setStatus(dto.getStatus());
        if (dto.getType() != null) dept.setType(dto.getType());
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional
    public void deleteDept(Long id) {
        Dept dept = deptMapper.selectById(id);
        if (dept == null) throw new BusinessException("组织不存在");
        if (deptMapper.selectCount(new LambdaQueryWrapper<Dept>().eq(Dept::getParentId, id)) > 0)
            throw new BusinessException("该组织下存在子组织，无法删除");
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getDeptId, id)) > 0)
            throw new BusinessException("该组织下存在系统用户，无法删除");
        if (bizAccountMapper.selectCount(new LambdaQueryWrapper<BizAccount>().eq(BizAccount::getDeptId, id)) > 0)
            throw new BusinessException("该组织下存在业务账号，无法删除");
        deptMapper.deleteById(id);
    }

    private DeptVO toVO(Dept d) {
        DeptVO vo = new DeptVO();
        vo.setId(d.getId());
        vo.setParentId(d.getParentId());
        vo.setGroupParentId(d.getGroupParentId());
        vo.setName(d.getName());
        vo.setSort(d.getSort());
        vo.setStatus(d.getStatus());
        vo.setType(d.getType());
        return vo;
    }
}
