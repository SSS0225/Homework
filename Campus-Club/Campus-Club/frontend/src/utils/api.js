import axios from 'axios'
import store from '../store'

// 创建axios实例
const api = axios.create({
  baseURL: '/api', // 基础URL，会被添加到每个请求前
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 从store中获取token
    const token = store.state.token
    // 如果token存在，添加到请求头
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    // 处理请求错误
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    // 只返回响应数据
    return response.data
  },
  error => {
    // 处理响应错误
    if (error.response) {
      // 请求已发出，服务器返回状态码不在2xx范围内
      console.error('Error status:', error.response.status)
      console.error('Error data:', error.response.data)
      
      // 处理401未授权错误
      if (error.response.status === 401) {
        // 清除用户信息并跳转到登录页
        store.dispatch('logout')
        // 这里需要注意，如果使用router.push，需要导入router
        // router.push('/login')
      }
    } else if (error.request) {
      // 请求已发出，但没有收到响应
      console.error('Error request:', error.request)
    } else {
      // 请求配置时发生错误
      console.error('Error message:', error.message)
    }
    return Promise.reject(error)
  }
)

// 导出API方法
export default {
  // 用户相关
  user: {
    login(data) {
      return api.post('/user/login', data)
    },
    register(data) {
      return api.post('/user/register', data)
    },
    getInfo() {
      return api.get('/user/info')
    },
    updateInfo(data) {
      return api.post('/user/update', data)
    },
    changePassword(data) {
      return api.post('/user/change-password', data)
    },
    getList(params) {
      return api.get('/user/list', { params })
    }
  },
  
  // 社团相关
  club: {
    getList(params) {
      return api.get('/club', { params })
    },
    getDetail(id) {
      return api.get(`/club/${id}`)
    },
    create(data) {
      return api.post('/club', data)
    },
    update(id, data) {
      return api.put(`/club/${id}`, data)
    },
    delete(id) {
      return api.delete(`/club/${id}`)
    }
  },
  
  // 成员相关
  member: {
    getList(params) {
      return api.get('/club-member', { params })
    },
    getDetail(id) {
      return api.get(`/club-member/${id}`)
    },
    create(data) {
      return api.post('/club-member', data)
    },
    update(id, data) {
      return api.put(`/club-member/${id}`, data)
    },
    delete(id) {
      return api.delete(`/club-member/${id}`)
    }
  },
  
  // 活动相关
  activity: {
    getList(params) {
      return api.get('/activity', { params })
    },
    getDetail(id) {
      return api.get(`/activity/${id}`)
    },
    create(data) {
      return api.post('/activity', data)
    },
    update(id, data) {
      return api.put(`/activity/${id}`, data)
    },
    delete(id) {
      return api.delete(`/activity/${id}`)
    },
    // 活动参与者相关
    getParticipants(params) {
      return api.get('/activity-participant', { params })
    },
    addParticipant(activityId, data) {
      return api.post(`/activity-participant/${activityId}`, data)
    },
    removeParticipant(activityId, participantId) {
      return api.delete(`/activity-participant/${activityId}/${participantId}`)
    }
  },
  
  // 仪表盘相关
  dashboard: {
    getStatistics() {
      return api.get('/dashboard/statistics')
    },
    getRecentActivities(params) {
      return api.get('/dashboard/recent-activities', { params })
    }
  },
  
  // 文件上传相关
  file: {
    upload(file) {
      const formData = new FormData()
      formData.append('file', file)
      return api.post('/file/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
    }
  },
  
  // AI助手相关 - 通义千问（通过后端代理）
  ai: {
    ask(question) {
      console.log('AI API请求开始，问题:', question);
      return api.post('/ai/chat', { question })
        .then(response => {
          if (response.code === 200 && response.data) {
            return {
              answer: response.data.answer
            };
          } else {
            throw new Error(response.message || 'AI服务响应异常');
          }
        })
        .catch(error => {
          console.error('AI API请求失败:', error.message);
          throw new Error('AI助手服务暂时不可用，请稍后重试。');
        });
    }
  }
}
