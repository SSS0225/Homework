<template>
  <div class="event-list-container">
    <div class="page-header">
      <h2>活动管理</h2>
      <el-button type="primary" @click="$router.push('/activities/create')">
        <el-icon><Plus /></el-icon>
        发布活动
      </el-button>
    </div>
    
    <el-card shadow="hover">
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索活动名称或描述"
          :prefix-icon="Search"
          clearable
          style="width: 300px; margin-right: 15px"
          @keyup.enter="handleSearch"
        ></el-input>
        <el-select
          v-model="clubFilter"
          placeholder="社团筛选"
          clearable
          style="width: 180px; margin-right: 15px"
        >
          <el-option label="全部" value=""></el-option>
          <el-option v-for="club in clubs" :key="club.id" :label="club.name" :value="club.id"></el-option>
        </el-select>
        <el-select
          v-model="statusFilter"
          placeholder="状态筛选"
          clearable
          style="width: 120px; margin-right: 15px"
        >
          <el-option label="全部" value=""></el-option>
          <el-option label="草稿" value="DRAFT"></el-option>
          <el-option label="已发布" value="PUBLISHED"></el-option>
          <el-option label="进行中" value="ONGOING"></el-option>
          <el-option label="已完成" value="COMPLETED"></el-option>
          <el-option label="已取消" value="CANCELED"></el-option>
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 280px; margin-right: 15px"
        ></el-date-picker>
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
        :data="eventList"
        border
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="title" label="活动名称" min-width="200">
          <template #default="scope">
            <el-link :underline="false" @click="viewDetail(scope.row.id)">
              {{ scope.row.title }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="clubName" label="所属社团" width="150"></el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="活动地点" width="150"></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" align="center" :formatter="dateFormatter"></el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180" align="center" :formatter="dateFormatter"></el-table-column>
        <el-table-column prop="currentParticipants" label="参与人数" width="100" align="center">
          <template #default="scope">
            {{ scope.row.currentParticipants || 0 }}/{{ scope.row.maxParticipants || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="organizer" label="组织者" width="120"></el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editEvent(scope.row.id)" style="margin-right: 5px;">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteEvent(scope.row.id)">
              <el-icon><Delete /></el-icon>
              删除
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
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, RefreshRight, Edit, Delete } from '@element-plus/icons-vue'

export default {
  name: 'EventList',
  components: {
    Plus,
    Search,
    RefreshRight,
    Edit,
    Delete
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const eventList = ref([])
    const clubs = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const selectedEvents = ref([])
    
    const searchQuery = ref('')
    const clubFilter = ref('')
    const statusFilter = ref('')
    const dateRange = ref([])
    
    // 获取活动列表
    const getEventList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          pageSize: pageSize.value,
          title: searchQuery.value,
          clubId: clubFilter.value,
          status: statusFilter.value
        }
        
        // 添加日期范围筛选
        if (dateRange.value && dateRange.value.length === 2) {
          params.startDate = dateRange.value[0]
          params.endDate = dateRange.value[1]
        }
        
        const response = await api.activity.getList(params)
        if (response.code === 200) {
          eventList.value = response.data.records
          total.value = response.data.total
        } else {
          ElMessage.error('获取活动列表失败')
        }
      } catch (error) {
        console.error('Get event list error:', error)
        ElMessage.error('获取活动列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 获取社团列表（用于筛选）
    const getClubs = async () => {
      try {
        const response = await api.club.getList({ pageSize: 100 })
        if (response.code === 200) {
          clubs.value = response.data.records
        }
      } catch (error) {
        console.error('Get clubs error:', error)
      }
    }
    
    // 搜索
    const handleSearch = () => {
      currentPage.value = 1
      getEventList()
    }
    
    // 重置搜索
    const resetSearch = () => {
      searchQuery.value = ''
      clubFilter.value = ''
      statusFilter.value = ''
      dateRange.value = []
      currentPage.value = 1
      getEventList()
    }
    
    // 查看详情
    const viewDetail = (id) => {
      router.push(`/activities/${id}`)
    }
    
    // 编辑活动
    const editEvent = (id) => {
      router.push(`/activities/create?id=${id}`)
    }
    
    // 删除活动
    const deleteEvent = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除这个活动吗？', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await api.activity.delete(id)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          getEventList()
        } else {
          ElMessage.error('删除失败')
        }
      } catch (error) {
        if (error === 'cancel') {
          // 用户取消删除
          return
        }
        console.error('Delete event error:', error)
        ElMessage.error('删除失败')
      }
    }
    
    // 分页处理
    const handleSizeChange = (size) => {
      pageSize.value = size
      getEventList()
    }
    
    const handleCurrentChange = (page) => {
      currentPage.value = page
      getEventList()
    }
    
    // 多选处理
    const handleSelectionChange = (selection) => {
      selectedEvents.value = selection
    }
    
    // 日期格式化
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
      getClubs()
      getEventList()
    })
    
    return {
      searchQuery,
      clubFilter,
      statusFilter,
      dateRange,
      loading,
      eventList,
      clubs,
      total,
      currentPage,
      pageSize,
      selectedEvents,
      handleSearch,
      resetSearch,
      viewDetail,
      editEvent,
      deleteEvent,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      dateFormatter,
      getStatusLabel,
      getStatusType
    }
  }
}
</script>

<style scoped>
.event-list-container {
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

.search-bar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 表格样式优化 */
:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-table__header-wrapper th) {
  background-color: #f5f7fa;
  font-weight: 600;
}
</style>