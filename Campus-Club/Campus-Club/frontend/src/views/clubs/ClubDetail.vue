<template>
  <div class="club-detail-container">
    <div class="page-header">
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
      <h2>社团详情</h2>
      <el-button type="primary" @click="$router.push(`/clubs/create?id=${club.id}`)">
        <el-icon><Edit /></el-icon>
        编辑社团
      </el-button>
    </div>
    
    <el-card shadow="hover" v-loading="loading">
      <!-- 社团基本信息 -->
      <div class="club-basic-info">
        <div class="club-header">
          <div class="club-cover" v-if="club.logo">
            <img :src="club.logo" alt="社团Logo">
          </div>
          <div class="club-cover placeholder" v-else>
            <el-icon><OfficeBuilding /></el-icon>
            <span>社团Logo</span>
          </div>
          <div class="club-info">
            <h3>{{ club.name }}</h3>
            <div class="club-meta">
              <el-tag>{{ club.category }}</el-tag>
              <el-tag :type="club.status === 1 ? 'success' : 'danger'">
                {{ club.status === 1 ? '正常' : '暂停' }}
              </el-tag>
              <span class="member-count">成员数: {{ club.memberCount || 0 }}</span>
            </div>
            <div class="club-contact">
              <p><strong>社长:</strong> {{ club.president }}</p>
              <p><strong>邮箱:</strong> {{ club.contactEmail }}</p>
              <p><strong>电话:</strong> {{ club.contactPhone }}</p>
              <p><strong>地址:</strong> {{ club.location }}</p>
              <p><strong>创建时间:</strong> {{ formatDate(club.createTime) }}</p>
            </div>
          </div>
        </div>
        
        <div class="club-description">
          <h4>社团简介</h4>
          <p>{{ club.description }}</p>
        </div>
        
        <div class="club-introduction">
          <h4>详细介绍</h4>
          <div class="introduction-content" v-html="formatContent(club.introduction)"></div>
        </div>
      </div>
      
      <!-- 标签页 -->
      <el-tabs v-model="activeTab" type="card" style="margin-top: 30px;">
        <el-tab-pane label="社团成员" name="members">
          <div class="tab-content">
            <el-button type="primary" size="small" @click="showAddMemberDialog">
              <el-icon><Plus /></el-icon>
              添加成员
            </el-button>
            <el-table :data="membersList" border stripe style="width: 100%; margin-top: 15px;" v-loading="membersLoading">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="userName" label="姓名" width="120"></el-table-column>
              <el-table-column prop="userStudentId" label="学号" width="150"></el-table-column>
              <el-table-column prop="role" label="角色" width="100">
                <template #default="scope">
                  <el-tag :type="getRoleType(scope.row.role)">
                    {{ getRoleLabel(scope.row.role) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="joinTime" label="加入时间" width="180">
                <template #default="scope">
                  {{ formatDate(scope.row.joinTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
                    {{ scope.row.status === 'ACTIVE' ? '活跃' : '退出' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="editMember(scope.row)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="danger" size="small" @click="removeMember(scope.row.id)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="membersList.length === 0 && !membersLoading" class="empty-state">
              <el-icon class="empty-icon"><UserFilled /></el-icon>
              <p>该社团暂无成员</p>
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="社团活动" name="activities">
          <div class="tab-content">
            <el-button type="primary" size="small" @click="addActivity">
              <el-icon><Plus /></el-icon>
              创建活动
            </el-button>
            <div class="activities-list" style="margin-top: 15px;">
              <el-card v-for="activity in activitiesList" :key="activity.id" shadow="hover" class="activity-card">
                <div class="activity-header">
                  <h4>{{ activity.title }}</h4>
                  <el-tag :type="getActivityStatusType(activity.status)">
                    {{ getActivityStatusLabel(activity.status) }}
                  </el-tag>
                </div>
                <div class="activity-meta">
                  <span><el-icon><Calendar /></el-icon> {{ formatDate(activity.activityTime) }}</span>
                  <span><el-icon><Location /></el-icon> {{ activity.location }}</span>
                  <span><el-icon><UserFilled /></el-icon> 参与人数: {{ activity.participantCount || 0 }}</span>
                </div>
                <div class="activity-description">{{ activity.description }}</div>
                <div class="activity-actions">
                  <el-button type="primary" size="small" @click="viewActivity(activity.id)">
                    查看详情
                  </el-button>
                </div>
              </el-card>
              <div v-if="activitiesList.length === 0" class="empty-state">
                <el-icon class="empty-icon"><Calendar /></el-icon>
                <p>该社团暂无活动</p>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 添加成员对话框 -->
    <el-dialog v-model="addMemberDialogVisible" title="添加成员" width="500px">
      <el-form :model="memberForm" :rules="memberRules" ref="memberFormRef" label-width="80px">
        <el-form-item label="选择用户" prop="userId">
          <el-select
            v-model="memberForm.userId"
            placeholder="请选择用户"
            filterable
            remote
            :remote-method="searchUsers"
            :loading="userSearchLoading"
            style="width: 100%"
          >
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="`${user.name} (${user.studentId || user.username})`"
              :value="user.id"
            >
              <span style="float: left">{{ user.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ user.studentId || user.username }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="memberForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="社长" value="PRESIDENT"></el-option>
            <el-option label="副社长" value="VICE_PRESIDENT"></el-option>
            <el-option label="秘书" value="SECRETARY"></el-option>
            <el-option label="成员" value="MEMBER"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="memberForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="活跃" value="ACTIVE"></el-option>
            <el-option label="退出" value="INACTIVE"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addMemberDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddMember" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 编辑成员对话框 -->
    <el-dialog v-model="editMemberDialogVisible" title="编辑成员" width="500px">
      <el-form :model="editMemberForm" :rules="memberRules" ref="editMemberFormRef" label-width="80px">
        <el-form-item label="用户">
          <el-input :value="editMemberForm.userName" disabled></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="editMemberForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="社长" value="PRESIDENT"></el-option>
            <el-option label="副社长" value="VICE_PRESIDENT"></el-option>
            <el-option label="秘书" value="SECRETARY"></el-option>
            <el-option label="成员" value="MEMBER"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="editMemberForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="活跃" value="ACTIVE"></el-option>
            <el-option label="退出" value="INACTIVE"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editMemberDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEditMember" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Edit, OfficeBuilding, Plus, Calendar, Location, UserFilled, Delete } from '@element-plus/icons-vue'

export default {
  name: 'ClubDetail',
  components: {
    ArrowLeft,
    Edit,
    OfficeBuilding,
    Plus,
    Calendar,
    Location,
    UserFilled,
    Delete
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const loading = ref(false)
    const membersLoading = ref(false)
    const activeTab = ref('members')
    
    const club = reactive({
      id: '',
      name: '',
      category: '',
      description: '',
      introduction: '',
      president: '',
      contactEmail: '',
      contactPhone: '',
      location: '',
      logo: '',
      status: 1,
      createTime: '',
      memberCount: 0
    })
    
    const membersList = ref([])
    const activitiesList = ref([])
    
    // 添加成员相关
    const addMemberDialogVisible = ref(false)
    const editMemberDialogVisible = ref(false)
    const submitLoading = ref(false)
    const userSearchLoading = ref(false)
    const userList = ref([])
    const memberFormRef = ref(null)
    const editMemberFormRef = ref(null)
    
    const memberForm = reactive({
      userId: '',
      clubId: '',
      role: 'MEMBER',
      status: 'ACTIVE'
    })
    
    const editMemberForm = reactive({
      id: '',
      userId: '',
      userName: '',
      clubId: '',
      role: 'MEMBER',
      status: 'ACTIVE'
    })
    
    const memberRules = {
      userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
      role: [{ required: true, message: '请选择角色', trigger: 'change' }],
      status: [{ required: true, message: '请选择状态', trigger: 'change' }]
    }
    
    // 获取社团详情
    const getClubDetail = async () => {
      loading.value = true
      try {
        const response = await api.club.getDetail(route.params.id)
        if (response.code === 200) {
          Object.assign(club, response.data)
          // 获取成员列表
          getMembers()
          // 获取活动列表
          getActivities()
        } else {
          ElMessage.error('获取社团详情失败')
          router.back()
        }
      } catch (error) {
        console.error('Get club detail error:', error)
        ElMessage.error('获取社团详情失败')
        router.back()
      } finally {
        loading.value = false
      }
    }
    
    // 获取成员列表
    const getMembers = async () => {
      membersLoading.value = true
      try {
        const response = await api.member.getList({ clubId: route.params.id, pageSize: 100 })
        if (response.code === 200) {
          membersList.value = response.data.records || []
        }
      } catch (error) {
        console.error('Get members error:', error)
      } finally {
        membersLoading.value = false
      }
    }
    
    // 获取活动列表
    const getActivities = async () => {
      try {
        const response = await api.activity.getList({ clubId: route.params.id, pageSize: 100 })
        if (response.code === 200) {
          activitiesList.value = response.data.records || []
        }
      } catch (error) {
        console.error('Get activities error:', error)
      }
    }
    
    // 搜索用户
    const searchUsers = async (query) => {
      if (query) {
        userSearchLoading.value = true
        try {
          const response = await api.user.getList({ name: query })
          if (response.code === 200) {
            userList.value = response.data || []
          }
        } catch (error) {
          console.error('Search users error:', error)
        } finally {
          userSearchLoading.value = false
        }
      } else {
        // 获取所有用户
        try {
          const response = await api.user.getList()
          if (response.code === 200) {
            userList.value = response.data || []
          }
        } catch (error) {
          console.error('Get users error:', error)
        }
      }
    }
    
    // 显示添加成员对话框
    const showAddMemberDialog = () => {
      memberForm.userId = ''
      memberForm.clubId = route.params.id
      memberForm.role = 'MEMBER'
      memberForm.status = 'ACTIVE'
      searchUsers('')
      addMemberDialogVisible.value = true
    }
    
    // 提交添加成员
    const submitAddMember = async () => {
      if (!memberFormRef.value) return
      
      try {
        await memberFormRef.value.validate()
        submitLoading.value = true
        
        const response = await api.member.create(memberForm)
        if (response.code === 200) {
          ElMessage.success('添加成员成功')
          addMemberDialogVisible.value = false
          getMembers()
          getClubDetail() // 刷新成员数
        } else {
          ElMessage.error(response.message || '添加成员失败')
        }
      } catch (error) {
        console.error('Add member error:', error)
        ElMessage.error('添加成员失败')
      } finally {
        submitLoading.value = false
      }
    }
    
    // 编辑成员
    const editMember = (member) => {
      editMemberForm.id = member.id
      editMemberForm.userId = member.userId
      editMemberForm.userName = member.userName
      editMemberForm.clubId = member.clubId
      editMemberForm.role = member.role
      editMemberForm.status = member.status
      editMemberDialogVisible.value = true
    }
    
    // 提交编辑成员
    const submitEditMember = async () => {
      if (!editMemberFormRef.value) return
      
      try {
        await editMemberFormRef.value.validate()
        submitLoading.value = true
        
        const response = await api.member.update(editMemberForm.id, {
          userId: editMemberForm.userId,
          clubId: editMemberForm.clubId,
          role: editMemberForm.role,
          status: editMemberForm.status
        })
        if (response.code === 200) {
          ElMessage.success('编辑成员成功')
          editMemberDialogVisible.value = false
          getMembers()
        } else {
          ElMessage.error(response.message || '编辑成员失败')
        }
      } catch (error) {
        console.error('Edit member error:', error)
        ElMessage.error('编辑成员失败')
      } finally {
        submitLoading.value = false
      }
    }
    
    // 移除成员
    const removeMember = async (id) => {
      try {
        await ElMessageBox.confirm('确定要移除该成员吗？', '确认移除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await api.member.delete(id)
        if (response.code === 200) {
          ElMessage.success('移除成员成功')
          getMembers()
          getClubDetail() // 刷新成员数
        } else {
          ElMessage.error(response.message || '移除成员失败')
        }
      } catch (error) {
        if (error === 'cancel') return
        console.error('Remove member error:', error)
        ElMessage.error('移除成员失败')
      }
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN')
    }
    
    // 格式化内容（将换行符转换为<br>）
    const formatContent = (content) => {
      if (!content) return ''
      return content.replace(/\n/g, '<br>')
    }
    
    // 获取角色标签
    const getRoleLabel = (role) => {
      const roleMap = {
        PRESIDENT: '社长',
        VICE_PRESIDENT: '副社长',
        SECRETARY: '秘书',
        MEMBER: '成员'
      }
      return roleMap[role] || role
    }
    
    // 获取角色类型
    const getRoleType = (role) => {
      const typeMap = {
        PRESIDENT: 'danger',
        VICE_PRESIDENT: 'warning',
        SECRETARY: 'success',
        MEMBER: 'info'
      }
      return typeMap[role] || 'info'
    }
    
    // 获取活动状态标签
    const getActivityStatusLabel = (status) => {
      const statusMap = {
        DRAFT: '草稿',
        PUBLISHED: '已发布',
        ONGOING: '进行中',
        COMPLETED: '已完成',
        CANCELED: '已取消'
      }
      return statusMap[status] || status
    }
    
    // 获取活动状态类型
    const getActivityStatusType = (status) => {
      const typeMap = {
        DRAFT: 'info',
        PUBLISHED: 'primary',
        ONGOING: 'success',
        COMPLETED: 'info',
        CANCELED: 'danger'
      }
      return typeMap[status] || 'default'
    }
    
    // 活动相关操作
    const addActivity = () => {
      router.push(`/activities/create?clubId=${club.id}`)
    }
    
    const viewActivity = (id) => {
      router.push(`/activities/${id}`)
    }
    
    onMounted(() => {
      getClubDetail()
    })
    
    return {
      loading,
      membersLoading,
      activeTab,
      club,
      membersList,
      activitiesList,
      addMemberDialogVisible,
      editMemberDialogVisible,
      submitLoading,
      userSearchLoading,
      userList,
      memberForm,
      editMemberForm,
      memberRules,
      memberFormRef,
      editMemberFormRef,
      formatDate,
      formatContent,
      getRoleLabel,
      getRoleType,
      getActivityStatusLabel,
      getActivityStatusType,
      showAddMemberDialog,
      searchUsers,
      submitAddMember,
      editMember,
      submitEditMember,
      removeMember,
      addActivity,
      viewActivity
    }
  }
}
</script>

<style scoped>
.club-detail-container {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 20px;
  font-size: 24px;
  font-weight: 600;
  color: #333;
  flex: 1;
}

/* 社团基本信息样式 */
.club-basic-info {
  margin-bottom: 30px;
}

.club-header {
  display: flex;
  margin-bottom: 30px;
  gap: 30px;
  align-items: flex-start;
}

.club-cover {
  width: 300px;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.club-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.club-cover.placeholder {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
  color: #909399;
}

.club-cover.placeholder .el-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.club-info {
  flex: 1;
}

.club-info h3 {
  margin: 0 0 15px 0;
  font-size: 28px;
  font-weight: 700;
  color: #333;
}

.club-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.member-count {
  color: #606266;
}

.club-contact p {
  margin: 5px 0;
  color: #606266;
}

.club-description, .club-introduction {
  margin-bottom: 20px;
}

.club-description h4, .club-introduction h4 {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

.club-description p, .club-introduction p {
  margin: 0;
  line-height: 1.6;
  color: #606266;
}

.introduction-content {
  white-space: pre-line;
}

/* 标签页样式 */
.tab-content {
  padding: 10px 0;
}

/* 成员列表样式 */
.members-table {
  margin-top: 15px;
}

/* 活动列表样式 */
.activities-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.activity-card {
  transition: all 0.3s ease;
}

.activity-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.activity-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.activity-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
  font-size: 14px;
  color: #606266;
}

.activity-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.activity-description {
  margin-bottom: 15px;
  color: #606266;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.activity-actions {
  text-align: right;
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 50px 0;
  color: #909399;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 15px;
}
</style>