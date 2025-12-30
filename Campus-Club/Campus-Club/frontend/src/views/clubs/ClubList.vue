<template>
  <div class="club-list-container">
    <div class="page-header">
      <h2>社团管理</h2>
      <el-button type="primary" @click="$router.push('/clubs/create')">
        <el-icon><Plus /></el-icon>
        新建社团
      </el-button>
    </div>
    
    <el-card shadow="hover">
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索社团名称或描述"
          :prefix-icon="Search"
          clearable
          style="width: 300px; margin-right: 15px"
          @keyup.enter="handleSearch"
        ></el-input>
        <el-select
          v-model="statusFilter"
          placeholder="状态筛选"
          clearable
          style="width: 150px; margin-right: 15px"
        >
          <el-option label="全部" value=""></el-option>
          <el-option label="正常" value="1"></el-option>
          <el-option label="暂停" value="0"></el-option>
        </el-select>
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
        :data="clubList"
        border
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="name" label="社团名称" min-width="150">
          <template #default="scope">
            <el-link type="primary" @click="$router.push(`/clubs/${scope.row.id}`)">{{ scope.row.name }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="社团描述" min-width="200"></el-table-column>
        <el-table-column prop="category" label="类别" width="120" align="center"></el-table-column>
        <el-table-column prop="president" label="社长" width="120" align="center"></el-table-column>
        <el-table-column prop="memberCount" label="成员数" width="100" align="center"></el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '暂停' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" :formatter="dateFormatter"></el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editClub(scope.row.id)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteClub(scope.row.id)">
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
  name: 'ClubList',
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
    const clubList = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const selectedClubs = ref([])
    
    const searchForm = reactive({
      searchQuery: '',
      statusFilter: ''
    })
    
    // 获取社团列表
    const getClubList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          pageSize: pageSize.value,
          name: searchForm.searchQuery,
          status: searchForm.statusFilter
        }
        const response = await api.club.getList(params)
        if (response.code === 200) {
          clubList.value = response.data.records
          total.value = response.data.total
        } else {
          ElMessage.error('获取社团列表失败')
        }
      } catch (error) {
        console.error('Get club list error:', error)
        ElMessage.error('获取社团列表失败')
      } finally {
        loading.value = false
      }
    }
    
    // 搜索
    const handleSearch = () => {
      currentPage.value = 1
      getClubList()
    }
    
    // 重置搜索
    const resetSearch = () => {
      searchForm.searchQuery = ''
      searchForm.statusFilter = ''
      currentPage.value = 1
      getClubList()
    }
    
    // 编辑社团
    const editClub = (id) => {
      router.push(`/clubs/create?id=${id}`)
    }
    
    // 删除社团
    const deleteClub = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除这个社团吗？', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await api.club.delete(id)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          getClubList()
        } else {
          ElMessage.error('删除失败')
        }
      } catch (error) {
        if (error === 'cancel') {
          // 用户取消删除
          return
        }
        console.error('Delete club error:', error)
        ElMessage.error('删除失败')
      }
    }
    
    // 分页处理
    const handleSizeChange = (size) => {
      pageSize.value = size
      getClubList()
    }
    
    const handleCurrentChange = (page) => {
      currentPage.value = page
      getClubList()
    }
    
    // 多选处理
    const handleSelectionChange = (selection) => {
      selectedClubs.value = selection
    }
    
    // 日期格式化
    const dateFormatter = (row, column, cellValue) => {
      if (!cellValue) return ''
      const date = new Date(cellValue)
      return date.toLocaleString('zh-CN')
    }
    
    onMounted(() => {
      getClubList()
    })
    
    return {
      ...searchForm,
      loading,
      clubList,
      total,
      currentPage,
      pageSize,
      selectedClubs,
      handleSearch,
      resetSearch,
      editClub,
      deleteClub,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      dateFormatter
    }
  }
}
</script>

<style scoped>
.club-list-container {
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