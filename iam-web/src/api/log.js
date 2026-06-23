import request from '@/utils/request'

export function getOperationLogs(params) {
  return request({
    url: '/logs/operation',
    method: 'get',
    params
  })
}

export function getOperationLogDetail(id) {
  return request({
    url: `/logs/operation/${id}`,
    method: 'get'
  })
}

export function getLoginLogs(params) {
  return request({
    url: '/logs/login',
    method: 'get',
    params
  })
}
