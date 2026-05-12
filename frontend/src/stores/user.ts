import { defineStore } from 'pinia'
import request from '@/utils/request'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    token: localStorage.getItem('token') || ''
  }),
  actions: {
    async login(form: any) {
      try {
        const res = await request.post('/auth/login', form)
        this.user = res.user
        this.token = res.token
        localStorage.setItem('user', JSON.stringify(res.user))
        localStorage.setItem('token', res.token)
        router.push('/')
        return res
      } catch (error) {
        throw error
      }
    },
    async register(form: any) {
      return request.post('/auth/register', form)
    },
    logout() {
      this.user = null
      this.token = ''
      localStorage.removeItem('user')
      localStorage.removeItem('token')
      router.push('/login')
    }
  }
})
