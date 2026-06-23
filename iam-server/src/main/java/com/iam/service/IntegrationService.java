package com.iam.service;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.dto.IntegrationCreateDTO; import com.iam.dto.IntegrationUpdateDTO;
import com.iam.vo.IntegrationVO;
public interface IntegrationService {
    Page<IntegrationVO> getPage(Integer page, Integer pageSize, String name, Integer status);
    IntegrationVO getById(Long id);
    void create(IntegrationCreateDTO dto);
    void update(Long id, IntegrationUpdateDTO dto);
    void delete(Long id);
}
