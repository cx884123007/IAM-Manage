import { defineStore } from 'pinia'
import { getToken, setToken, removeToken, setRefreshToken, removeRefreshToken } from '@/utils/auth'
import { login as loginApi, getUserInfo, logout as logoutApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    id: null,
    username: '',
    nickname: '',
    avatar: '',
    email: '',
    phone: '',
    roles: [],
    permissions: [],
    menus: []
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    hasPermission: (state) => (code) => {
      return state.permissions.includes(code)
    }
  },

  actions: {
    async login(loginForm) {
      const { data } = await loginApi(loginForm)
      this.token = data.accessToken
      setToken(data.accessToken)
      setRefreshToken(data.refreshToken)
      await this.fetchUserInfo()
    },

    async fetchUserInfo() {
      const { data } = await getUserInfo()
      this.id = data.id
      this.username = data.username
      this.nickname = data.nickname
      this.avatar = data.avatar
      this.email = data.email
      this.phone = data.phone
      this.roles = data.roles || []
      this.permissions = data.permissions || []
      this.menus = data.menus || []
    },

    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // ignore
      }
      this.resetState()
    },

    resetState() {
      this.token = null
      this.id = null
      this.username = ''
      this.nickname = ''
      this.avatar = ''
      this.email = ''
      this.phone = ''
      this.roles = []
      this.permissions = []
      this.menus = []
      removeToken()
      removeRefreshToken()
    }
  }
})
