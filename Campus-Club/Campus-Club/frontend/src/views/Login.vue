<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>校园社团信息管理系统</h2>
        <p>欢迎回来，请登录</p>
      </div>
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-position="left" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            size="large"
          ></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password" class="password-item">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            size="large"
            show-password
          ></el-input>
        </el-form-item>
        <el-form-item class="remember-me">
          <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
          <el-link type="primary" :underline="false" style="float: right">忘记密码？</el-link>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-button"
            @click="handleLogin"
            :loading="loading"
          >
            登录
          </el-button>
        </el-form-item>
        <div class="register-link">
          <span>还没有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/register')">立即注册</el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

export default {
  name: 'Login',
  components: {
    User,
    Lock
  },
  setup() {
    const router = useRouter()
    const store = useStore()
    const loginFormRef = ref(null)
    const loading = ref(false)
    
    const loginForm = reactive({
      username: '',
      password: '',
      rememberMe: false
    })
    
    const loginRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
      ]
    }
    
    const handleLogin = async () => {
      // 表单验证
      await loginFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            // 调用登录API
            console.log('Login data:', loginForm);
            const response = await api.user.login(loginForm)
            console.log('Login response:', response);
            
            if (response.code === 200) {
              // 登录成功，保存用户信息到Vuex
              await store.dispatch('login', {
                user: response.data.user,
                token: response.data.token
              })
              
              // 检查登录状态
              console.log('Is logged in:', store.getters.isLoggedIn);
              console.log('Current user:', store.state.user);
              
              // 显示成功消息
              ElMessage.success('登录成功')
              
              // 跳转到首页
              console.log('Navigating to home page...');
              router.push('/')
              console.log('Navigation completed');
            } else {
              // 登录失败，显示错误消息
              console.log('Login failed:', response.message);
              ElMessage.error(response.message || '登录失败')
            }
          } catch (error) {
            console.error('Login error:', error)
            console.error('Error details:', error.response?.data || error.message);
            ElMessage.error('登录失败，请稍后重试')
          } finally {
            loading.value = false
          }
        } else {
          return false
        }
      })
    }
    
    return {
      loginFormRef,
      loginForm,
      loginRules,
      loading,
      handleLogin
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-box {
  width: 100%;
  max-width: 450px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  padding: 40px;
  animation: slideUp 0.6s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(50px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  margin: 0 0 10px 0;
  font-size: 28px;
  font-weight: 700;
  color: #333;
}

.login-header p {
  margin: 0;
  font-size: 16px;
  color: #666;
}

.el-form {
  width: 100%;
}

.el-form-item {
  margin-bottom: 25px;
  width: 100%;
}

.el-form-item.password-item {
  margin-bottom: 0; /* 与记住我选项合并间距 */
}

.el-form-item__label {
  font-weight: 600;
  color: #333;
  flex-shrink: 0;
}

/* 确保输入框左右对齐 */
.el-input {
  width: 100%;
  flex-grow: 1;
}

.remember-me {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding-left: 80px; /* 与label宽度保持一致，使记住我与文本框左对齐 */
  margin-bottom: 25px;
}

.login-button {
  width: 100%;
  height: 45px;
  border-radius: 25px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s ease;
  margin: 0 auto;
  display: block;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.register-link {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}
</style>