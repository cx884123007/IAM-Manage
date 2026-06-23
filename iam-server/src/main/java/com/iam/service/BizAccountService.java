package com.iam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.dto.BizAccountCreateDTO;
import com.iam.dto.BizAccountQueryDTO;
import com.iam.dto.BizAccountUpdateDTO;
import com.iam.vo.BizAccountVO;

public interface BizAccountService {

    Page<BizAccountVO> getPage(BizAccountQueryDTO query);

    BizAccountVO getById(Long id);

    void create(BizAccountCreateDTO dto);

    void update(Long id, BizAccountUpdateDTO dto);

    void delete(Long id);
}
