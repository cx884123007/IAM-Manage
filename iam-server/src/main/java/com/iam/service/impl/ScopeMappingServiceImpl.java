package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iam.common.exception.BusinessException;
import com.iam.dto.ScopeMappingDTO;
import com.iam.entity.ScopeMapping;
import com.iam.mapper.ScopeMappingMapper;
import com.iam.service.ScopeMappingService;
import com.iam.vo.ScopeMappingVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScopeMappingServiceImpl implements ScopeMappingService {

    private final ScopeMappingMapper mapper;
    private final ObjectMapper om = new ObjectMapper();

    /** biz_account 允许的字段白名单 */
    private static final Set<String> ALLOWED_FIELDS = Set.of(
        "id", "accountNo", "name", "phone", "email",
        "deptId", "deptName", "status", "description"
    );

    @Override
    public List<ScopeMappingVO> getList() {
        LambdaQueryWrapper<ScopeMapping> w = new LambdaQueryWrapper<>();
        w.orderByDesc(ScopeMapping::getCreateTime);
        return mapper.selectList(w).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public ScopeMappingVO getById(Long id) {
        ScopeMapping e = mapper.selectById(id);
        if (e == null) throw new BusinessException("Scope映射不存在");
        return toVO(e);
    }

    @Override
    @Transactional
    public void save(ScopeMappingDTO dto) {
        if (mapper.selectCount(new LambdaQueryWrapper<ScopeMapping>().eq(ScopeMapping::getScopeCode, dto.getScopeCode())) > 0)
            throw new BusinessException("该Scope编码已存在");
        validateFieldMapping(dto.getFieldMapping());
        ScopeMapping e = new ScopeMapping();
        fillEntity(e, dto);
        mapper.insert(e);
    }

    @Override
    @Transactional
    public void update(Long id, ScopeMappingDTO dto) {
        ScopeMapping e = mapper.selectById(id);
        if (e == null) throw new BusinessException("Scope映射不存在");
        // check unique scopeCode if changed
        if (dto.getScopeCode() != null && !dto.getScopeCode().equals(e.getScopeCode())) {
            if (mapper.selectCount(new LambdaQueryWrapper<ScopeMapping>().eq(ScopeMapping::getScopeCode, dto.getScopeCode())) > 0)
                throw new BusinessException("该Scope编码已存在");
        }
        if (dto.getFieldMapping() != null) validateFieldMapping(dto.getFieldMapping());
        fillEntity(e, dto);
        mapper.updateById(e);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (mapper.selectById(id) == null) throw new BusinessException("Scope映射不存在");
        mapper.deleteById(id);
    }

    @Override
    public Set<String> resolveFields(List<String> scopeCodes) {
        if (scopeCodes == null || scopeCodes.isEmpty()) return Collections.emptySet();
        List<ScopeMapping> mappings = mapper.selectList(
            new LambdaQueryWrapper<ScopeMapping>()
                .in(ScopeMapping::getScopeCode, scopeCodes)
                .eq(ScopeMapping::getStatus, 1));
        Set<String> fields = new LinkedHashSet<>();
        for (ScopeMapping m : mappings) {
            fields.addAll(m.getFieldList());
        }
        return fields;
    }

    /** 校验 fieldMapping JSON 中的字段名均在白名单内 */
    private void validateFieldMapping(String fieldMapping) {
        try {
            List<String> fields = om.readValue(fieldMapping, new TypeReference<List<String>>() {});
            for (String f : fields) {
                if (!ALLOWED_FIELDS.contains(f))
                    throw new BusinessException("不允许的字段: " + f + "，仅支持: " + String.join(", ", ALLOWED_FIELDS));
            }
        } catch (BusinessException be) { throw be;
        } catch (Exception e) { throw new BusinessException("fieldMapping 格式错误，需为 JSON 数组"); }
    }

    private void fillEntity(ScopeMapping e, ScopeMappingDTO dto) {
        if (dto.getScopeCode() != null) e.setScopeCode(dto.getScopeCode());
        if (dto.getDisplayName() != null) e.setDisplayName(dto.getDisplayName());
        if (dto.getFieldMapping() != null) e.setFieldMapping(dto.getFieldMapping());
        if (dto.getDescription() != null) e.setDescription(dto.getDescription());
        if (dto.getStatus() != null) e.setStatus(dto.getStatus());
    }

    private ScopeMappingVO toVO(ScopeMapping e) {
        ScopeMappingVO vo = new ScopeMappingVO();
        vo.setId(e.getId());
        vo.setScopeCode(e.getScopeCode());
        vo.setDisplayName(e.getDisplayName());
        vo.setFieldMapping(e.getFieldMapping());
        vo.setDescription(e.getDescription());
        vo.setStatus(e.getStatus());
        vo.setCreateTime(e.getCreateTime());
        return vo;
    }
}
