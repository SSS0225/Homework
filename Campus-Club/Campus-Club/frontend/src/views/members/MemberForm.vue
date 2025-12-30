<template>
  <div class="member-form-container">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑成员' : '添加成员' }}</h2>
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>
    
    <el-card shadow="hover">
      <el-form
        ref="memberFormRef"
        :model="memberForm"
        :rules="formRules"
        label-width="100px"
        label-position="left"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="选择用户" prop="userId">
              <el-select
                v-model="memberForm.userId"
                placeholder="请选择用户"
                filterable
                remote
                :remote-method="searchUsers"
                :loading="userLoading"
                style="width: 100%"
              >
                <el-option
                  v-for="user in users"
                  :key="user.id"
                  :label="`${user.name} (${user.studentId || user.username})`"
                  :value="user.id"
                >
                  <span style="float: left">{{ user.name }}</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">{{ user.studentId || user.username }}</span>
                </el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="所属社团" prop="clubId">
              <el-select
                v-model="memberForm.clubId"
                placeholder="请选择所属社团"
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="club in clubs"
                  :key="club.id"
                  :label="club.name"
                  :value="club.id"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="角色" prop="role">
              <el-select
                v-model="memberForm.role"
                placeholder="请选择角色"
                style="width: 100%"
              >
                <el-option label="社长" value="PRESIDENT"></el-option>
                <el-option label="副社长" value="VICE_PRESIDENT"></el-option>
                <el-option label="秘书" value="SECRETARY"></el-option>
                <el-option label="成员" value="MEMBER"></el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="状态" prop="status">
              <el-select
                v-model="memberForm.status"
                placeholder="请选择状态"
                style="width: 100%"
              >
                <el-option label="活跃" value="ACTIVE"></el-option>
                <el-option label="退出" value="INACTIVE"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <div class="form-actions">
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '添加成员' }}
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../../utils/api'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'

export default {
  name: 'MemberForm',
  components: {
    ArrowLeft
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const memberFormRef = ref()
    const isEdit = ref(false)
    const memberId = ref('')
    const clubs = ref([])
    const users = ref([])
    const userLoading = ref(false)
    
    // 表单数据
    const memberForm = reactive({
      userId: '',
      clubId: '',
      role: 'MEMBER',
      status: 'ACTIVE'
    })
    
    // 表单验证规则
    const formRules = {
      userId: [
        { required: true, message: '请选择用户', trigger: 'change' }
      ],
      clubId: [
        { required: true, message: '请选择所属社团', trigger: 'change' }
      ],
      role: [
        { required: true, message: '请选择角色', trigger: 'change' }
      ],
      status: [
        { required: true, message: '请选择状态', trigger: 'change' }
      ]
    }
    
    // 获取社团列表
    const getClubs = async () => {
      try {
        const response = await api.club.getList({ pageSize: 100 })
        if (response.code === 200) {
          clubs.value = response.data.records
        }
      } catch (error) {
        console.error('Get clubs error:', error)
        ElMessage.error('获取社团列表失败')
      }
    }
    
    // 获取用户列表
    const getUsers = async () => {
      try {
        const response = await api.user.getList()
        if (response.code === 200) {
          users.value = response.data
        }
      } catch (error) {
        console.error('Get users error:', error)
      }
    }
    
    // 搜索用户
    const searchUsers = async (query) => {
      if (query) {
        userLoading.value = true
        try {
          const response = await api.user.getList({ name: query })
          if (response.code === 200) {
            users.value = response.data
          }
        } catch (error) {
          console.error('Search users error:', error)
        } finally {
          userLoading.value = false
        }
      } else {
        getUsers()
      }
    }
    
    // 获取成员详情
    const getMemberDetail = async (id) => {
      try {
        const response = await api.member.getDetail(id)
        if (response.code === 200) {
          Object.assign(memberForm, response.data)
          // 确保用户在列表中
          if (response.data.userId) {
            const userInList = users.value.find(u => u.id === response.data.userId)
            if (!userInList) {
              users.value.push({
                id: response.data.userId,
                name: response.data.userName,
                studentId: response.data.userStudentId,
                username: response.data.userName
              })
            }
          }
        } else {
          ElMessage.error('获取成员详情失败')
          handleBack()
        }
      } catch (error) {
        console.error('Get member detail error:', error)
        ElMessage.error('获取成员详情失败')
        handleBack()
      }
    }
    
    // 提交表单
    const handleSubmit = async () => {
      if (!memberFormRef.value) return
      
      try {
        await memberFormRef.value.validate()
        
        let response
        if (isEdit.value) {
          response = await api.member.update(memberId.value, memberForm)
        } else {
          response = await api.member.create(memberForm)
        }
        
        if (response.code === 200) {
          ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
          router.push('/members')
        } else {
          ElMessage.error(response.message || (isEdit.value ? '修改失败' : '添加失败'))
        }
      } catch (error) {
        console.error('Submit form error:', error)
        ElMessage.error('操作失败')
      }
    }
    
    // 重置表单
    const handleReset = () => {
      if (!memberFormRef.value) return
      memberFormRef.value.resetFields()
      if (isEdit.value) {
        getMemberDetail(memberId.value)
      }
    }
    
    // 返回列表
    const handleBack = () => {
      router.push('/members')
    }
    
    // 监听路由参数变化
    watch(() => route.query.id, (newId) => {
      if (newId) {
        isEdit.value = true
        memberId.value = newId
        getMemberDetail(newId)
      } else {
        isEdit.value = false
        memberId.value = ''
        Object.assign(memberForm, {
          userId: '',
          clubId: '',
          role: 'MEMBER',
          status: 'ACTIVE'
        })
      }
    })
    
    onMounted(() => {
      getClubs()
      getUsers()
      const id = route.query.id
      if (id) {
        isEdit.value = true
        memberId.value = id
        getMemberDetail(id)
      }
    })
    
    return {
      memberFormRef,
      memberForm,
      formRules,
      isEdit,
      clubs,
      users,
      userLoading,
      searchUsers,
      handleSubmit,
      handleReset,
      handleBack
    }
  }
}
</script>

<style scoped>
.member-form-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.form-actions {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

:deep(.el-form-item) {
  margin-bottom: 25px;
}
</style>
