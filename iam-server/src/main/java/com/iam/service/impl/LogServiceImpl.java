package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.exception.BusinessException;
import com.iam.dto.LogQueryDTO;
import com.iam.entity.LoginLog;
import com.iam.entity.OperationLog;
import com.iam.mapper.LoginLogMapper;
import com.iam.mapper.OperationLogMapper;
import com.iam.service.LogService;
import com.iam.vo.LoginLogVO;
import com.iam.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private final OperationLogMapper operationLogMapper;
    private final LoginLogMapper loginLogMapper;

    @Override
    public Page<OperationLogVO> getOperationLogPage(LogQueryDTO query) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(OperationLog::getUsername, query.getUsername());
        }
        if (StringUtils.hasText(query.getModule())) {
            wrapper.eq(OperationLog::getModule, query.getModule());
        }
        if (query.getStatus() != null) {
            wrapper.eq(OperationLog::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getStartTime())) {
            wrapper.ge(OperationLog::getCreateTime, query.getStartTime());
        }
        if (StringUtils.hasText(query.getEndTime())) {
            wrapper.le(OperationLog::getCreateTime, query.getEndTime());
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);

        Page<OperationLog> logPage = operationLogMapper.selectPage(
                new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Page<OperationLogVO> voPage = new Page<>(logPage.getCurrent(), logPage.getSize(), logPage.getTotal());
        voPage.setRecords(logPage.getRecords().stream().map(this::toOpVO).toList());
        return voPage;
    }

    @Override
    public Page<LoginLogVO> getLoginLogPage(LogQueryDTO query) {
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(LoginLog::getUsername, query.getUsername());
        }
        if (query.getStatus() != null) {
            wrapper.eq(LoginLog::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getStartTime())) {
            wrapper.ge(LoginLog::getCreateTime, query.getStartTime());
        }
        if (StringUtils.hasText(query.getEndTime())) {
            wrapper.le(LoginLog::getCreateTime, query.getEndTime());
        }
        wrapper.orderByDesc(LoginLog::getCreateTime);

        Page<LoginLog> logPage = loginLogMapper.selectPage(
                new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Page<LoginLogVO> voPage = new Page<>(logPage.getCurrent(), logPage.getSize(), logPage.getTotal());
        voPage.setRecords(logPage.getRecords().stream().map(this::toLoginVO).toList());
        return voPage;
    }

    @Override
    public OperationLogVO getOperationLogDetail(Long id) {
        OperationLog log = operationLogMapper.selectById(id);
        if (log == null) {
            throw new BusinessException("日志不存在");
        }
        return toOpVO(log);
    }

    private OperationLogVO toOpVO(OperationLog log) {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(log.getId());
        vo.setUserId(log.getUserId());
        vo.setUsername(log.getUsername());
        vo.setModule(log.getModule());
        vo.setAction(log.getAction());
        vo.setMethod(log.getMethod());
        vo.setRequestUri(log.getRequestUri());
        vo.setIp(log.getIp());
        vo.setDuration(log.getDuration());
        vo.setStatus(log.getStatus());
        vo.setErrorMsg(log.getErrorMsg());
        vo.setCreateTime(log.getCreateTime());
        return vo;
    }

    private LoginLogVO toLoginVO(LoginLog log) {
        LoginLogVO vo = new LoginLogVO();
        vo.setId(log.getId());
        vo.setUserId(log.getUserId());
        vo.setUsername(log.getUsername());
        vo.setIp(log.getIp());
        vo.setLocation(log.getLocation());
        vo.setBrowser(log.getBrowser());
        vo.setOs(log.getOs());
        vo.setStatus(log.getStatus());
        vo.setMessage(log.getMessage());
        vo.setCreateTime(log.getCreateTime());
        return vo;
    }
}
