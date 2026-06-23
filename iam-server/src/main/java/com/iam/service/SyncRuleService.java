package com.iam.service;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.dto.SyncRuleCreateDTO; import com.iam.dto.SyncRuleUpdateDTO;
import com.iam.vo.SyncRuleVO;
import java.util.List; import java.util.Map;
public interface SyncRuleService {
    Page<SyncRuleVO> getPage(Integer page, Integer pageSize, Long integrationId);
    SyncRuleVO getById(Long id);
    void create(SyncRuleCreateDTO dto);
    void update(Long id, SyncRuleUpdateDTO dto);
    void delete(Long id);
    List<Map<String,Object>> pullData(String systemCode, String timestamp, String apiKey);
}
