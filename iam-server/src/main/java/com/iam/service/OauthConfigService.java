package com.iam.service;
import com.iam.dto.OauthConfigDTO; import com.iam.vo.OauthConfigVO;
import java.util.List;
public interface OauthConfigService {
    List<OauthConfigVO> getList(Long integrationId);
    OauthConfigVO getById(Long id);
    void save(OauthConfigDTO dto);
    void update(Long id, OauthConfigDTO dto);
    void delete(Long id);
}
