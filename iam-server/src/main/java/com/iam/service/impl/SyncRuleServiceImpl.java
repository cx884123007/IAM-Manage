package com.iam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iam.common.exception.BusinessException;
import com.iam.dto.ConditionDTO; import com.iam.dto.SyncRuleCreateDTO; import com.iam.dto.SyncRuleUpdateDTO;
import com.iam.entity.BizAccount;
import com.iam.entity.Dept;
import com.iam.entity.Integration; import com.iam.entity.SyncRule;
import com.iam.mapper.BizAccountMapper;
import com.iam.mapper.DeptMapper;
import com.iam.mapper.IntegrationMapper; import com.iam.mapper.SyncRuleMapper;
import com.iam.service.SyncRuleService; import com.iam.vo.ConditionVO; import com.iam.vo.SyncRuleVO;
import lombok.RequiredArgsConstructor; import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime; import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service @RequiredArgsConstructor
public class SyncRuleServiceImpl implements SyncRuleService {
    private final SyncRuleMapper mapper; private final IntegrationMapper integrationMapper;
    private final BizAccountMapper bizAccountMapper; private final DeptMapper deptMapper;
    private final ObjectMapper om = new ObjectMapper();

    @Override public Page<SyncRuleVO> getPage(Integer page, Integer pageSize, Long integrationId) {
        LambdaQueryWrapper<SyncRule> w = new LambdaQueryWrapper<>();
        if(integrationId!=null) w.eq(SyncRule::getIntegrationId, integrationId);
        w.orderByDesc(SyncRule::getCreateTime);
        Page<SyncRule> p = mapper.selectPage(new Page<>(page, pageSize), w);
        Page<SyncRuleVO> vp = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vp.setRecords(p.getRecords().stream().map(this::toVO).toList());
        return vp;
    }
    @Override public SyncRuleVO getById(Long id) { SyncRule e = mapper.selectById(id); if(e==null) throw new BusinessException("规则不存在"); return toVO(e); }

    @Override @Transactional public void create(SyncRuleCreateDTO dto) {
        if(mapper.selectCount(new LambdaQueryWrapper<SyncRule>().eq(SyncRule::getIntegrationId,dto.getIntegrationId()))>0)
            throw new BusinessException("该系统已有同步规则，每个系统仅可配置一条");
        SyncRule e = new SyncRule(); e.setIntegrationId(dto.getIntegrationId()); e.setName(dto.getName());
        e.setDataObject(dto.getDataObject()); e.setSyncType(dto.getSyncType()!=null?dto.getSyncType():"push");
        e.setPushUrl(dto.getPushUrl());
        e.setPullEnabled(dto.getPullEnabled()!=null?dto.getPullEnabled():0);
        if(e.getPullEnabled()==1) e.setApiKey(UUID.randomUUID().toString().replace("-",""));
        try { e.setConditionsJson(om.writeValueAsString(dto.getConditions())); } catch(Exception ex) { e.setConditionsJson("[]"); }
        e.setStatus(dto.getStatus()!=null?dto.getStatus():1); mapper.insert(e);
    }

    @Override @Transactional public void update(Long id, SyncRuleUpdateDTO dto) {
        SyncRule e = mapper.selectById(id); if(e==null) throw new BusinessException("规则不存在");
        if(dto.getName()!=null) e.setName(dto.getName()); if(dto.getIntegrationId()!=null) e.setIntegrationId(dto.getIntegrationId());
        if(dto.getDataObject()!=null) e.setDataObject(dto.getDataObject()); if(dto.getSyncType()!=null) e.setSyncType(dto.getSyncType());
        if(dto.getPushUrl()!=null) e.setPushUrl(dto.getPushUrl());
        if(dto.getPullEnabled()!=null) {
            e.setPullEnabled(dto.getPullEnabled());
            if(dto.getPullEnabled()==1 && (e.getApiKey()==null||e.getApiKey().isEmpty()))
                e.setApiKey(UUID.randomUUID().toString().replace("-",""));
            if(dto.getPullEnabled()==0) e.setApiKey("");
        }
        if(dto.getConditions()!=null) { try { e.setConditionsJson(om.writeValueAsString(dto.getConditions())); } catch(Exception ex) {} }
        if(dto.getStatus()!=null) e.setStatus(dto.getStatus()); mapper.updateById(e);
    }

    @Override @Transactional public void delete(Long id) { if(mapper.selectById(id)==null) throw new BusinessException("规则不存在"); mapper.deleteById(id); }

    /** 拉取API逻辑：根据systemCode和时间戳返回增量数据 */
    public List<Map<String,Object>> pullData(String systemCode, String timestamp, String apiKey) {
        Integration integ = integrationMapper.selectOne(new LambdaQueryWrapper<Integration>().eq(Integration::getCode, systemCode));
        if(integ==null) throw new BusinessException("系统不存在");
        SyncRule rule = mapper.selectOne(new LambdaQueryWrapper<SyncRule>().eq(SyncRule::getIntegrationId, integ.getId()));
        if(rule==null) throw new BusinessException("未配置同步规则");
        if(rule.getPullEnabled()!=1||rule.getStatus()!=1) throw new BusinessException("拉取模式未启用");
        if(!apiKey.equals(rule.getApiKey())) throw new BusinessException("API Key无效");

        LocalDateTime ts;
        try { ts = LocalDateTime.parse(timestamp, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")); }
        catch(Exception e) { throw new BusinessException("时间格式错误，需 yyyy-MM-dd HH:mm:ss"); }

        // 根据数据对象查对应的表
        if("biz_account".equals(rule.getDataObject())) {
            List<BizAccount> list = bizAccountMapper.selectList(
                new LambdaQueryWrapper<BizAccount>().gt(BizAccount::getUpdateTime, ts).orderByAsc(BizAccount::getUpdateTime));
            return list.stream().map(a -> { Map<String,Object> m = new HashMap<>(); m.put("id",a.getId()); m.put("name",a.getName()); m.put("accountNo",a.getAccountNo()); m.put("phone",a.getPhone()); m.put("email",a.getEmail()); m.put("deptId",a.getDeptId()); m.put("status",a.getStatus()); m.put("updateTime",a.getUpdateTime()); return m; }).collect(Collectors.toList());
        } else if("sys_dept".equals(rule.getDataObject())) {
            List<Dept> list = deptMapper.selectList(
                new LambdaQueryWrapper<Dept>().gt(Dept::getUpdateTime, ts).orderByAsc(Dept::getUpdateTime));
            return list.stream().map(d -> { Map<String,Object> m = new HashMap<>(); m.put("id",d.getId()); m.put("parentId",d.getParentId()); m.put("name",d.getName()); m.put("type",d.getType()); m.put("status",d.getStatus()); m.put("updateTime",d.getUpdateTime()); return m; }).collect(Collectors.toList());
        }
        throw new BusinessException("不支持的数据对象: " + rule.getDataObject());
    }

    private SyncRuleVO toVO(SyncRule e) {
        SyncRuleVO vo = new SyncRuleVO(); vo.setId(e.getId()); vo.setIntegrationId(e.getIntegrationId());
        vo.setName(e.getName()); vo.setDataObject(e.getDataObject()); vo.setSyncType(e.getSyncType());
        vo.setPushUrl(e.getPushUrl()); vo.setConditionsJson(e.getConditionsJson());
        vo.setPullEnabled(e.getPullEnabled()); vo.setApiKey(e.getApiKey());
        vo.setStatus(e.getStatus()); vo.setCreateTime(e.getCreateTime());
        Integration integ = integrationMapper.selectById(e.getIntegrationId());
        if(integ!=null) vo.setIntegrationName(integ.getName());
        try { vo.setConditions(om.readValue(e.getConditionsJson()!=null?e.getConditionsJson():"[]", new TypeReference<List<ConditionVO>>(){})); } catch(Exception ex) { vo.setConditions(Collections.emptyList()); }
        return vo;
    }
}
