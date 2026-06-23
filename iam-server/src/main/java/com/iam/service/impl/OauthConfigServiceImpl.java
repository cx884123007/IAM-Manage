package com.iam.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iam.common.exception.BusinessException;
import com.iam.dto.OauthConfigDTO; import com.iam.entity.Integration; import com.iam.entity.OauthConfig;
import com.iam.mapper.IntegrationMapper; import com.iam.mapper.OauthConfigMapper;
import com.iam.service.OauthConfigService; import com.iam.vo.OauthConfigVO;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.util.List; import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class OauthConfigServiceImpl implements OauthConfigService {
    private final OauthConfigMapper mapper; private final IntegrationMapper integrationMapper;
    @Override public List<OauthConfigVO> getList(Long integrationId) {
        LambdaQueryWrapper<OauthConfig> w = new LambdaQueryWrapper<>();
        if(integrationId!=null) w.eq(OauthConfig::getIntegrationId, integrationId);
        w.orderByDesc(OauthConfig::getCreateTime);
        return mapper.selectList(w).stream().map(this::toVO).collect(Collectors.toList());
    }
    @Override public OauthConfigVO getById(Long id) { OauthConfig e = mapper.selectById(id); if(e==null) throw new BusinessException("配置不存在"); return toVO(e); }
    @Override @Transactional public void save(OauthConfigDTO dto) {
        if(mapper.selectCount(new LambdaQueryWrapper<OauthConfig>().eq(OauthConfig::getIntegrationId,dto.getIntegrationId()))>0)
            throw new BusinessException("该系统已存在认证配置");
        OauthConfig e = new OauthConfig(); fillEntity(e, dto); mapper.insert(e);
    }
    @Override @Transactional public void update(Long id, OauthConfigDTO dto) { OauthConfig e = mapper.selectById(id); if(e==null) throw new BusinessException("配置不存在"); fillEntity(e, dto); mapper.updateById(e); }
    @Override @Transactional public void delete(Long id) { if(mapper.selectById(id)==null) throw new BusinessException("配置不存在"); mapper.deleteById(id); }
    private void fillEntity(OauthConfig e, OauthConfigDTO dto) {
        e.setIntegrationId(dto.getIntegrationId()); e.setClientId(dto.getClientId()); e.setClientSecret(dto.getClientSecret());
        e.setAuthUrl(dto.getAuthUrl()); e.setTokenUrl(dto.getTokenUrl()); e.setRedirectUri(dto.getRedirectUri());
        e.setScope(dto.getScope()); e.setGrantType(dto.getGrantType()!=null?dto.getGrantType():"authorization_code");
        e.setStatus(dto.getStatus()!=null?dto.getStatus():1);
    }
    private OauthConfigVO toVO(OauthConfig e) {
        OauthConfigVO vo = new OauthConfigVO(); vo.setId(e.getId()); vo.setIntegrationId(e.getIntegrationId());
        vo.setClientId(e.getClientId()); vo.setClientSecret(e.getClientSecret()); vo.setAuthUrl(e.getAuthUrl()); vo.setTokenUrl(e.getTokenUrl());
        vo.setRedirectUri(e.getRedirectUri()); vo.setScope(e.getScope()); vo.setGrantType(e.getGrantType()); vo.setStatus(e.getStatus()); vo.setCreateTime(e.getCreateTime());
        Integration integ = integrationMapper.selectById(e.getIntegrationId());
        if(integ!=null) vo.setIntegrationName(integ.getName());
        return vo;
    }
}
