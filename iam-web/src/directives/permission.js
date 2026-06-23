import { useUserStore } from '@/store/user'

export const hasPermission = (el, binding) => {
  const { value } = binding
  if (value && Array.isArray(value)) {
    // Support array of permissions (OR logic)
    if (value.length > 0) {
      const userStore = useUserStore()
      const hasAny = value.some(perm => userStore.permissions.includes(perm))
      if (!hasAny) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    }
  } else if (value) {
    // Single permission
    const userStore = useUserStore()
    if (!userStore.permissions.includes(value)) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  } else {
    throw new Error('v-permission: 需要提供权限编码，如 v-permission="\'system:user:add\'"')
  }
}
