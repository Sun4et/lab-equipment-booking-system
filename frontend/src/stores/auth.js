import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi, getMe } from '../api'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch (e) {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: readUser()
  }),
  getters: {
    role: (state) => state.user?.role || '',
    displayName: (state) => state.user?.realName || state.user?.username || ''
  },
  actions: {
    async login(form) {
      const res = await loginApi(form)
      this.token = res.data.token
      this.user = res.data.user
      localStorage.setItem('token', this.token)
      localStorage.setItem('user', JSON.stringify(this.user))
      return res
    },
    async register(form) {
      return registerApi(form)
    },
    async fetchMe() {
      const res = await getMe()
      this.user = res.data
      localStorage.setItem('user', JSON.stringify(this.user))
      return res
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})
