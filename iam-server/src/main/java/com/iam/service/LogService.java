package com.iam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.dto.LogQueryDTO;
import com.iam.vo.LoginLogVO;
import com.iam.vo.OperationLogVO;

public interface LogService {
    Page<OperationLogVO> getOperationLogPage(LogQueryDTO query);
    Page<LoginLogVO> getLoginLogPage(LogQueryDTO query);
    OperationLogVO getOperationLogDetail(Long id);
}
