import request from '@/utils/request'

// 接入系统
export function getIntegrationList(params) { return request({ url: '/integrations', method: 'get', params }) }
export function getIntegrationById(id) { return request({ url: `/integrations/${id}`, method: 'get' }) }
export function createIntegration(data) { return request({ url: '/integrations', method: 'post', data }) }
export function updateIntegration(id, data) { return request({ url: `/integrations/${id}`, method: 'put', data }) }
export function deleteIntegration(id) { return request({ url: `/integrations/${id}`, method: 'delete' }) }

// 同步规则
export function getSyncRuleList(params) { return request({ url: '/sync-rules', method: 'get', params }) }
export function getSyncRuleById(id) { return request({ url: `/sync-rules/${id}`, method: 'get' }) }
export function createSyncRule(data) { return request({ url: '/sync-rules', method: 'post', data }) }
export function updateSyncRule(id, data) { return request({ url: `/sync-rules/${id}`, method: 'put', data }) }
export function deleteSyncRule(id) { return request({ url: `/sync-rules/${id}`, method: 'delete' }) }

// OAuth配置
export function getOauthConfigList(params) { return request({ url: '/oauth-configs', method: 'get', params }) }
export function getOauthConfigById(id) { return request({ url: `/oauth-configs/${id}`, method: 'get' }) }
export function createOauthConfig(data) { return request({ url: '/oauth-configs', method: 'post', data }) }
export function updateOauthConfig(id, data) { return request({ url: `/oauth-configs/${id}`, method: 'put', data }) }
export function deleteOauthConfig(id) { return request({ url: `/oauth-configs/${id}`, method: 'delete' }) }

// Scope映射
export function getScopeMappingList(params) { return request({ url: '/scope-mappings', method: 'get', params }) }
export function getScopeMappingById(id) { return request({ url: `/scope-mappings/${id}`, method: 'get' }) }
export function createScopeMapping(data) { return request({ url: '/scope-mappings', method: 'post', data }) }
export function updateScopeMapping(id, data) { return request({ url: `/scope-mappings/${id}`, method: 'put', data }) }
export function deleteScopeMapping(id) { return request({ url: `/scope-mappings/${id}`, method: 'delete' }) }
