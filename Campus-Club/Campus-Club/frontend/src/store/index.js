import { createStore } from 'vuex'

export default createStore({
  state: {
    user: null,
    token: null,
    roles: []
  },
  getters: {
    isLoggedIn: state => !!state.token,
    currentUser: state => state.user,
    userRoles: state => state.roles
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
    },
    SET_TOKEN(state, token) {
      state.token = token
    },
    SET_ROLES(state, roles) {
      state.roles = roles
    },
    LOGOUT(state) {
      state.user = null
      state.token = null
      state.roles = []
    }
  },
  actions: {
    login({ commit }, { user, token }) {
      commit('SET_USER', user)
      commit('SET_TOKEN', token)
      commit('SET_ROLES', user.roles || [])
      // 保存到localStorage
      localStorage.setItem('token', token)
      localStorage.setItem('user', JSON.stringify(user))
    },
    logout({ commit }) {
      commit('LOGOUT')
      // 清除localStorage
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },
    initUser({ commit }) {
      // 从localStorage恢复用户信息
      const token = localStorage.getItem('token')
      const userStr = localStorage.getItem('user')
      if (token && userStr) {
        const user = JSON.parse(userStr)
        commit('SET_USER', user)
        commit('SET_TOKEN', token)
        commit('SET_ROLES', user.roles || [])
      }
    }
  },
  modules: {
    // 可以添加子模块
  }
})
