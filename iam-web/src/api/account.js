import request from '@/utils/request'

export function getAccountList(params) {
  return request({ url: '/accounts', method: 'get', params })
}

export function getAccountById(id) {
  return request({ url: `/accounts/${id}`, method: 'get' })
}

export function createAccount(data) {
  return request({ url: '/accounts', method: 'post', data })
}

export function updateAccount(id, data) {
  return request({ url: `/accounts/${id}`, method: 'put', data })
}

export function deleteAccount(id) {
  return request({ url: `/accounts/${id}`, method: 'delete' })
}
