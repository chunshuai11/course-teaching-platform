import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('tpt_token') || '',
    user: JSON.parse(localStorage.getItem('tpt_user') || 'null')
  }),
  getters: {
    isLogin: state => !!state.token,
    role: state => (state.user ? state.user.role : '')
  },
  actions: {
    setLogin(token, user) {
      this.token = token
      this.user = user
      localStorage.setItem('tpt_token', token)
      localStorage.setItem('tpt_user', JSON.stringify(user))
    },
    setUser(user) {
      this.user = user
      localStorage.setItem('tpt_user', JSON.stringify(user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('tpt_token')
      localStorage.removeItem('tpt_user')
    }
  }
})
