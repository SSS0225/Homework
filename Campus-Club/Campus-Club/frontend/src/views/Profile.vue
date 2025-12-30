<template>
  <div class="profile-container">
    <h1>个人中心</h1>
    <div class="profile-content">
      <div class="profile-info">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          <div class="info-item">
            <span class="label">用户名：</span>
            <span class="value">{{ user.username }}</span>
          </div>
          <div class="info-item">
            <span class="label">姓名：</span>
            <span class="value">{{ user.name }}</span>
          </div>
          <div class="info-item">
            <span class="label">邮箱：</span>
            <span class="value">{{ user.email }}</span>
          </div>
          <div class="info-item">
            <span class="label">手机号：</span>
            <span class="value">{{ user.phone }}</span>
          </div>
          <div class="info-item">
            <span class="label">学号：</span>
            <span class="value">{{ user.studentId }}</span>
          </div>
          <div class="info-item">
            <span class="label">角色：</span>
            <span class="value">{{ getRoleLabel(user.role) }}</span>
          </div>
          <div class="info-item">
            <span class="label">注册时间：</span>
            <span class="value">{{ formatDate(user.createTime) }}</span>
          </div>
        </el-card>
      </div>
      <div class="profile-actions">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>账户操作</span>
            </div>
          </template>
          <div class="button-group">
            <el-button type="primary" @click="showPasswordDialog">修改密码</el-button>
            <el-button type="warning" @click="showEditDialog">编辑资料</el-button>
            <el-button type="danger" @click="logout">退出登录</el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 编辑资料弹窗 -->
    <el-dialog v-model="editDialogVisible" title="编辑资料" width="500px">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="editForm.studentId" placeholder="请输入学号"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateInfo" :loading="updating">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="500px">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword" :loading="changingPassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import api from '../utils/api'
import { ElMessage } from 'element-plus'

export default {
  name: 'Profile',
  setup() {
    const store = useStore()
    const router = useRouter()
    
    const user = computed(() => store.state.user || {})
    
    // 编辑资料
    const editDialogVisible = ref(false)
    const editFormRef = ref(null)
    const updating = ref(false)
    const editForm = reactive({
      name: '',
      email: '',
      phone: '',
      studentId: ''
    })
    const editRules = {
      name: [
        { required: true, message: '请输入姓名', trigger: 'blur' },
        { min: 2, max: 20, message: '姓名长度在2到20个字符', trigger: 'blur' }
      ],
      email: [
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
      ],
      phone: [
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
      ]
    }
    
    // 修改密码
    const passwordDialogVisible = ref(false)
    const passwordFormRef = ref(null)
    const changingPassword = ref(false)
    const passwordForm = reactive({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    const passwordRules = {
      oldPassword: [
        { required: true, message: '请输入旧密码', trigger: 'blur' }
      ],
      newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请再次输入新密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
      ]
    }
    
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    const getRoleLabel = (role) => {
      const roleMap = {
        'ADMIN': '管理员',
        'CLUB_MANAGER': '社团管理员',
        'MEMBER': '会员',
        'GUEST': '访客'
      }
      return roleMap[role] || role
    }
    
    const showEditDialog = () => {
      editForm.name = user.value.name || ''
      editForm.email = user.value.email || ''
      editForm.phone = user.value.phone || ''
      editForm.studentId = user.value.studentId || ''
      editDialogVisible.value = true
    }
    
    const showPasswordDialog = () => {
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      passwordDialogVisible.value = true
    }
    
    const handleUpdateInfo = async () => {
      if (!editFormRef.value) return
      
      try {
        await editFormRef.value.validate()
        updating.value = true
        
        const response = await api.user.updateInfo(editForm)
        if (response.code === 200) {
          ElMessage.success('资料更新成功')
          // 更新 store 中的用户信息
          store.commit('SET_USER', response.data)
          localStorage.setItem('user', JSON.stringify(response.data))
          editDialogVisible.value = false
        } else {
          ElMessage.error(response.message || '更新失败')
        }
      } catch (error) {
        console.error('Update info error:', error)
        ElMessage.error('更新失败')
      } finally {
        updating.value = false
      }
    }
    
    const handleChangePassword = async () => {
      if (!passwordFormRef.value) return
      
      try {
        await passwordFormRef.value.validate()
        changingPassword.value = true
        
        const response = await api.user.changePassword({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        
        if (response.code === 200) {
          ElMessage.success('密码修改成功，请重新登录')
          passwordDialogVisible.value = false
          // 退出登录
          store.dispatch('logout')
          router.push('/login')
        } else {
          ElMessage.error(response.message || '修改失败')
        }
      } catch (error) {
        console.error('Change password error:', error)
        ElMessage.error('修改失败')
      } finally {
        changingPassword.value = false
      }
    }
    
    const logout = () => {
      store.dispatch('logout')
      router.push('/login')
    }
    
    return {
      user,
      formatDate,
      getRoleLabel,
      logout,
      // 编辑资料
      editDialogVisible,
      editFormRef,
      editForm,
      editRules,
      updating,
      showEditDialog,
      handleUpdateInfo,
      // 修改密码
      passwordDialogVisible,
      passwordFormRef,
      passwordForm,
      passwordRules,
      changingPassword,
      showPasswordDialog,
      handleChangePassword
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-content {
  display: flex;
  gap: 20px;
  margin-top: 20px;
}

.profile-info {
  flex: 1;
}

.profile-actions {
  width: 300px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-item {
  margin-bottom: 15px;
  display: flex;
}

.label {
  font-weight: bold;
  margin-right: 10px;
  min-width: 80px;
}

.value {
  color: #606266;
}

.button-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.button-group .el-button {
  width: 100%;
}
</style>
