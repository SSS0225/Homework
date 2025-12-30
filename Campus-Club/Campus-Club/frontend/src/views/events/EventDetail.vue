<template>
  <div class="event-detail-container">
    <div class="page-header">
      <h2>活动详情</h2>
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>
    
    <!-- 活动基本信息卡片 -->
    <el-card shadow="hover" class="event-info-card">
      <el-row>
        <el-col :span="18">
          <div class="event-title">
            <h3>{{ eventDetail.title }}</h3>
            <el-tag :type="getStatusType(eventDetail.status)">
              {{ getStatusLabel(eventDetail.status) }}
            </el-tag>
            <el-tag v-if="eventDetail.isPublic" type="info">公开</el-tag>
            <el-tag v-else type="warning">私有</el-tag>
          </div>
          
          <div class="event-meta">
            <div class="meta-item">
              <el-icon><Calendar /></el-icon>
              <span>{{ formatDateTime(eventDetail.startTime) }} - {{ formatDateTime(eventDetail.endTime) }}</span>
            </div>
            <div class="meta-item">
              <el-icon><Location /></el-icon>
              <span>{{ eventDetail.location }}</span>
            </div>
            <div class="meta-item">
              <el-icon><User /></el-icon>
              <span>{{ eventDetail.organizer }}</span>
            </div>
            <div class="meta-item">
              <el-icon><Mobile /></el-icon>
              <span>{{ eventDetail.contactPhone }}</span>
            </div>
            <div class="meta-item">
              <el-icon><UserFilled /></el-icon>
              <span>{{ eventDetail.currentParticipants || 0 }}/{{ eventDetail.maxParticipants || '-' }}</span>
            </div>
          </div>
          
          <div class="event-club">
            <el-icon><School /></el-icon>
            <span class="club-name">{{ eventDetail.clubName || '未知社团' }}</span>
          </div>
          
          <div class="event-actions">
            <el-button type="primary" @click="$router.push(`/activities/create?id=${eventDetail.id}`)">
              <el-icon><Edit /></el-icon>
              编辑活动
            </el-button>
            <el-button type="danger" @click="handleDelete">
              <el-icon><Delete /></el-icon>
              删除活动
            </el-button>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="event-cover">
            <el-carousel height="250px" v-if="eventDetail.coverImages && eventDetail.coverImages.length > 0">
              <el-carousel-item v-for="(img, index) in eventDetail.coverImages" :key="index">
                <img :src="img.url" :alt="'活动封面' + (index + 1)" class="cover-image" />
              </el-carousel-item>
            </el-carousel>
            <div class="no-cover" v-else>
              <el-icon><Picture /></el-icon>
              <p>暂无封面图片</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
    
    <!-- 活动内容卡片 -->
    <el-card shadow="hover" class="event-content-card">
      <template #header>
        <div class="card-header">
          <h4>活动详情</h4>
        </div>
      </template>
      <div class="event-summary">
        <h4>活动简介</h4>
        <p>{{ eventDetail.summary }}</p>
      </div>
      <div class="event-description">
        <h4>活动详情</h4>
        <div v-html="eventDetail.description"></div>
      </div>
    </el-card>
    
    <!-- 参与者列表卡片 -->
    <el-card shadow="hover" class="participants-card">
      <template #header>
        <div class="card-header">
          <h4>参与者列表</h4>
          <el-button type="primary" @click="handleAddParticipant">
            <el-icon><Plus /></el-icon>
            添加参与者
          </el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索参与者姓名或学号"
          :prefix-icon="Search"
          clearable
          style="width: 300px; margin-right: 15px"
          @keyup.enter="handleSearch"
        ></el-input>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><RefreshRight /></el-icon>
          重置
        </el-button>
      </div>
      
      <el-table
        v-loading="loading"
        :data="participantsList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="55" align="center"></el-table-column>
        <el-table-column prop="userName" label="姓名" width="120"></el-table-column>
        <el-table-column prop="userStudentId" label="学号" width="150"></el-table-column>
        <el-table-column prop="userEmail" label="邮箱" min-width="180"></el-table-column>
        <el-table-column prop="userPhone" label="电话" width="130"></el-table-column>
        <el-table-column prop="joinTime" label="报名时间" width="180" align="center">
          <template #default="scope">
            {{ formatDateTime(scope.row.joinTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'JOINED' ? 'success' : 'info'">
              {{ scope.row.status === 'JOINED' ? '已报名' : scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="scope">
            <el-button type="danger" size="small" @click="handleRemoveParticipant(scope.row.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="participantsTotal"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>
    
    <!-- 添加参与者弹窗 -->
    <el-dialog
      v-model="addParticipantDialogVisible"
      title="添加参与者"
      width="500px"
    >
      <el-form
        ref="addParticipantFormRef"
        :model="addParticipantForm"
        :rules="addParticipantRules"
        label-width="100px"
      >
        <el-form-item label="选择用户" prop="userId">
          <el-select
            v-model="addParticipantForm.userId"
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
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addParticipantDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleAddParticipantSubmit" :loading="submitLoading">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, RefreshRight, Delete } from '@element-plus/icons-vue'
import api from '../../utils/api'

export default {
  name: 'EventDetail',
  components: {
    Plus,
    Search,
    RefreshRight,
    Delete
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const eventId = ref(route.params.id)
    
    // 活动详情数据
    const eventDetail = reactive({
      id: '',
      title: '',
      clubId: '',
      clubName: '',
      status: '',
      startTime: null,
      endTime: null,
      location: '',
      organizer: '',
      contactPerson: '',
      contactPhone: '',
      type: '',
      maxParticipants: 100,
      participantCount: 0,
      coverImages: [],
      isPublic: true,
      summary: '',
      description: '',
      createTime: null
    })
    
    // 参与者列表数据
    const loading = ref(false)
    const participantsList = ref([])
    const participantsTotal = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const searchQuery = ref('')
    
    // 添加参与者弹窗
    const addParticipantDialogVisible = ref(false)
    const addParticipantFormRef = ref()
    const submitLoading = ref(false)
    const userSearchLoading = ref(false)
    const userList = ref([])
    const addParticipantForm = reactive({
      userId: ''
    })
    
    const addParticipantRules = {
      userId: [
        { required: true, message: '请选择用户', trigger: 'change' }
      ]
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
    
    // 获取活动详情
    const getEventDetail = async () => {
      loading.value = true
      try {
        const response = await api.activity.getDetail(eventId.value)
        if (response.code === 200) {
          // 填充活动详情数据
          Object.assign(eventDetail, response.data)
          // 格式化日期和图片
          if (eventDetail.coverImages && typeof eventDetail.coverImages === 'string') {
            eventDetail.coverImages = JSON.parse(eventDetail.coverImages)
          } else if (!eventDetail.coverImages) {
            eventDetail.coverImages = []
          }
        } else {
          ElMessage.error('获取活动详情失败')
          handleBack()
        }
      } catch (error) {
        console.error('Get event detail error:', error)
        ElMessage.error('获取活动详情失败')
        handleBack()
      } finally {
        loading.value = false
      }
    }
    
    // 获取参与者列表
    const getParticipantsList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          pageSize: pageSize.value,
          activityId: eventId.value
        }
        const response = await api.activity.getParticipants(params)
        if (response.code === 200) {
          participantsList.value = response.data.records || []
          participantsTotal.value = response.data.total || 0
        } else {
          ElMessage.error('获取参与者列表失败')
        }
      } catch (error) {
        console.error('Get participants list error:', error)
        ElMessage.error('获取参与者列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 添加参与者
    const handleAddParticipant = () => {
      addParticipantForm.userId = ''
      searchUsers('')
      addParticipantDialogVisible.value = true
    }
    
    // 提交添加参与者表单
    const handleAddParticipantSubmit = async () => {
      if (!addParticipantFormRef.value) return
      
      try {
        await addParticipantFormRef.value.validate()
        submitLoading.value = true
        
        const response = await api.activity.addParticipant(eventId.value, { userId: addParticipantForm.userId })
        if (response.code === 200) {
          ElMessage.success('添加成功')
          addParticipantDialogVisible.value = false
          // 刷新参与者列表和活动详情
          getParticipantsList()
          getEventDetail()
        } else {
          ElMessage.error(response.message || '添加失败')
        }
      } catch (error) {
        console.error('Add participant error:', error)
        if (error && error.name === 'ValidationError') {
          return
        }
        ElMessage.error('添加失败')
      } finally {
        submitLoading.value = false
      }
    }
    
    // 移除参与者
    const handleRemoveParticipant = async (participantId) => {
      try {
        await ElMessageBox.confirm('确定要移除该参与者吗？', '移除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await api.activity.removeParticipant(eventId.value, participantId)
        if (response.code === 200) {
          ElMessage.success('移除成功')
          getParticipantsList()
          getEventDetail()
        } else {
          ElMessage.error('移除失败')
        }
      } catch (error) {
        if (error === 'cancel') {
          return
        }
        console.error('Remove participant error:', error)
        ElMessage.error('移除失败')
      }
    }
    
    // 删除活动
    const handleDelete = async () => {
      try {
        await ElMessageBox.confirm('确定要删除该活动吗？删除后不可恢复！', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'danger'
        })
        
        const response = await api.activity.delete(eventId.value)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          router.push('/activities')
        } else {
          ElMessage.error('删除失败')
        }
      } catch (error) {
        if (error === 'cancel') {
          return
        }
        console.error('Delete event error:', error)
        ElMessage.error('删除失败')
      }
    }
    
    // 搜索参与者
    const handleSearch = () => {
      currentPage.value = 1
      getParticipantsList()
    }
    
    // 重置搜索
    const resetSearch = () => {
      searchQuery.value = ''
      currentPage.value = 1
      getParticipantsList()
    }
    
    // 分页处理
    const handleSizeChange = (size) => {
      pageSize.value = size
      getParticipantsList()
    }
    
    const handleCurrentChange = (page) => {
      currentPage.value = page
      getParticipantsList()
    }
    
    // 返回列表
    const handleBack = () => {
      router.push('/activities')
    }
    
    // 格式化日期时间
    const formatDateTime = (date) => {
      if (!date) return ''
      const d = new Date(date)
      return d.toLocaleString('zh-CN')
    }
    
    // 格式化日期
    const dateFormatter = (row, column, cellValue) => {
      if (!cellValue) return ''
      const date = new Date(cellValue)
      return date.toLocaleString('zh-CN')
    }
    
    // 获取状态标签
    const getStatusLabel = (status) => {
      const statusMap = {
        DRAFT: '草稿',
        PUBLISHED: '已发布',
        ONGOING: '进行中',
        COMPLETED: '已完成',
        CANCELED: '已取消'
      }
      return statusMap[status] || status
    }
    
    // 获取状态标签类型
    const getStatusType = (status) => {
      const typeMap = {
        DRAFT: 'info',
        PUBLISHED: 'primary',
        ONGOING: 'success',
        COMPLETED: 'warning',
        CANCELED: 'danger'
      }
      return typeMap[status] || 'info'
    }
    
    onMounted(() => {
      getEventDetail()
      getParticipantsList()
    })
    
    return {
      eventDetail,
      loading,
      participantsList,
      participantsTotal,
      currentPage,
      pageSize,
      searchQuery,
      addParticipantDialogVisible,
      addParticipantFormRef,
      addParticipantForm,
      addParticipantRules,
      submitLoading,
      userSearchLoading,
      userList,
      searchUsers,
      handleAddParticipant,
      handleAddParticipantSubmit,
      handleRemoveParticipant,
      handleDelete,
      handleSearch,
      resetSearch,
      handleSizeChange,
      handleCurrentChange,
      handleBack,
      formatDateTime,
      dateFormatter,
      getStatusLabel,
      getStatusType
    }
  }
}
</script>

<style scoped>
.event-detail-container {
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

/* 活动信息卡片样式 */
.event-info-card {
  margin-bottom: 20px;
}

.event-title {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.event-title h3 {
  margin: 0 15px 0 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.event-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 15px;
  padding-left: 5px;
}

.meta-item {
  display: flex;
  align-items: center;
  color: #606266;
  font-size: 14px;
}

.meta-item .el-icon {
  margin-right: 5px;
  font-size: 16px;
  color: #409eff;
}

.event-club {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-left: 5px;
}

.event-club .el-icon {
  margin-right: 5px;
  font-size: 16px;
  color: #67c23a;
}

.club-name {
  font-weight: 500;
  color: #333;
}

.event-actions {
  display: flex;
  gap: 10px;
}

.event-cover {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 250px;
}

.no-cover {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-color: #f5f7fa;
  border-radius: 4px;
  color: #909399;
}

.no-cover .el-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
}

/* 活动内容卡片样式 */
.event-content-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.event-summary {
  margin-bottom: 20px;
}

.event-summary h4, .event-description h4 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
}

.event-description {
  line-height: 1.6;
  color: #606266;
}

/* 参与者卡片样式 */
.participants-card {
  margin-bottom: 20px;
}

.search-bar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>