package com.iam.service;

import com.iam.dto.ScopeMappingDTO;
import com.iam.vo.ScopeMappingVO;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ScopeMappingService {
    List<ScopeMappingVO> getList();
    ScopeMappingVO getById(Long id);
    void save(ScopeMappingDTO dto);
    void update(Long id, ScopeMappingDTO dto);
    void delete(Long id);

    /** 根据scope编码列表，返回合并后的字段集合 */
    Set<String> resolveFields(List<String> scopeCodes);
}
