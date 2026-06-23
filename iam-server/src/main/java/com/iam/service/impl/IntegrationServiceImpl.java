package com.iam.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.common.exception.BusinessException;
import com.iam.dto.IntegrationCreateDTO; import com.iam.dto.IntegrationUpdateDTO;
import com.iam.entity.Integration; import com.iam.entity.OauthConfig; import com.iam.entity.SyncRule;
import com.iam.mapper.IntegrationMapper; import com.iam.mapper.OauthConfigMapper; import com.iam.mapper.SyncRuleMapper;
import com.iam.service.IntegrationService; import com.iam.vo.IntegrationVO;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; import org.springframework.util.StringUtils;
@Service @RequiredArgsConstructor
public class IntegrationServiceImpl implements IntegrationService {
    private final IntegrationMapper mapper; private final SyncRuleMapper syncMapper; private final OauthConfigMapper oauthMapper;
    @Override public Page<IntegrationVO> getPage(Integer page, Integer pageSize, String name, Integer status) {
        LambdaQueryWrapper<Integration> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) w.like(Integration::getName, name);
        if (status != null) w.eq(Integration::getStatus, status);
        w.orderByDesc(Integration::getCreateTime);
        Page<Integration> p = mapper.selectPage(new Page<>(page, pageSize), w);
        Page<IntegrationVO> vp = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vp.setRecords(p.getRecords().stream().map(i -> {
            IntegrationVO vo = toVO(i);
            vo.setHasSync(syncMapper.selectCount(new LambdaQueryWrapper<SyncRule>().eq(SyncRule::getIntegrationId,i.getId()).eq(SyncRule::getStatus,1)) > 0 ? 1 : 0);
            vo.setHasAuth(oauthMapper.selectCount(new LambdaQueryWrapper<OauthConfig>().eq(OauthConfig::getIntegrationId,i.getId()).eq(OauthConfig::getStatus,1)) > 0 ? 1 : 0);
            return vo;
        }).toList());
        return vp;
    }
    @Override public IntegrationVO getById(Long id) { Integration e = mapper.selectById(id); if(e==null) throw new BusinessException("系统不存在"); return toVO(e); }
    @Override @Transactional public void create(IntegrationCreateDTO dto) {
        if(mapper.selectCount(new LambdaQueryWrapper<Integration>().eq(Integration::getCode,dto.getCode()))>0) throw new BusinessException("系统编码已存在");
        Integration e = new Integration(); e.setName(dto.getName()); e.setCode(dto.getCode());
        e.setDescription(dto.getDescription()); e.setBaseUrl(dto.getBaseUrl());
        e.setHasSync(dto.getHasSync()!=null?dto.getHasSync():0); e.setHasAuth(dto.getHasAuth()!=null?dto.getHasAuth():0);
        e.setStatus(dto.getStatus()!=null?dto.getStatus():1); mapper.insert(e);
    }
    @Override @Transactional public void update(Long id, IntegrationUpdateDTO dto) {
        Integration e = mapper.selectById(id); if(e==null) throw new BusinessException("系统不存在");
        if(StringUtils.hasText(dto.getCode())&&!dto.getCode().equals(e.getCode())&&mapper.selectCount(new LambdaQueryWrapper<Integration>().eq(Integration::getCode,dto.getCode()))>0) throw new BusinessException("系统编码已存在");
        if(dto.getName()!=null) e.setName(dto.getName()); if(dto.getCode()!=null) e.setCode(dto.getCode());
        if(dto.getDescription()!=null) e.setDescription(dto.getDescription()); if(dto.getBaseUrl()!=null) e.setBaseUrl(dto.getBaseUrl());
        if(dto.getHasSync()!=null) e.setHasSync(dto.getHasSync()); if(dto.getHasAuth()!=null) e.setHasAuth(dto.getHasAuth());
        if(dto.getStatus()!=null) e.setStatus(dto.getStatus()); mapper.updateById(e);
    }
    @Override @Transactional public void delete(Long id) {
        if(mapper.selectById(id)==null) throw new BusinessException("系统不存在");
        syncMapper.delete(new LambdaQueryWrapper<SyncRule>().eq(SyncRule::getIntegrationId,id));
        oauthMapper.delete(new LambdaQueryWrapper<OauthConfig>().eq(OauthConfig::getIntegrationId,id));
        mapper.deleteById(id);
    }
    private IntegrationVO toVO(Integration e) {
        IntegrationVO vo = new IntegrationVO(); vo.setId(e.getId()); vo.setName(e.getName()); vo.setCode(e.getCode());
        vo.setDescription(e.getDescription()); vo.setBaseUrl(e.getBaseUrl());
        vo.setHasSync(e.getHasSync()); vo.setHasAuth(e.getHasAuth()); vo.setStatus(e.getStatus()); vo.setCreateTime(e.getCreateTime());
        return vo;
    }
}
