<template>
  <div class="member-list-container">
    <div class="page-header">
      <h2>成员管理</h2>
      <el-button type="primary" @click="$router.push('/members/create')">
        <el-icon><Plus /></el-icon>
        添加成员
      </el-button>
    </div>
    
    <el-card shadow="hover">
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索成员姓名或学号"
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
          v-model="roleFilter"
          placeholder="角色筛选"
          clearable
          style="width: 120px; margin-right: 15px"
        >
          <el-option label="全部" value=""></el-option>
          <el-option label="社长" value="PRESIDENT"></el-option>
          <el-option label="副社长" value="VICE_PRESIDENT"></el-option>
          <el-option label="秘书" value="SECRETARY"></el-option>
          <el-option label="成员" value="MEMBER"></el-option>
        </el-select>
        <el-select
          v-model="statusFilter"
          placeholder="状态筛选"
          clearable
          style="width: 120px; margin-right: 15px"
        >
          <el-option label="全部" value=""></el-option>
          <el-option label="活跃" value="ACTIVE"></el-option>
          <el-option label="退出" value="INACTIVE"></el-option>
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
        :data="memberList"
        border
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="userName" label="姓名" width="120"></el-table-column>
        <el-table-column prop="userStudentId" label="学号" width="150"></el-table-column>
        <el-table-column prop="clubName" label="所属社团" width="180"></el-table-column>
        <el-table-column prop="role" label="角色" width="120" align="center">
          <template #default="scope">
            <el-tag :type="getRoleType(scope.row.role)">
              {{ getRoleLabel(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userEmail" label="邮箱" min-width="180"></el-table-column>
        <el-table-column prop="userPhone" label="电话" width="130"></el-table-column>
        <el-table-column prop="joinTime" label="加入时间" width="180" align="center" :formatter="dateFormatter"></el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ scope.row.status === 'ACTIVE' ? '活跃' : '退出' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editMember(scope.row.id)" style="margin-right: 5px;">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="removeMember(scope.row.id)">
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
  name: 'MemberList',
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
    const memberList = ref([])
    const clubs = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const selectedMembers = ref([])
    
    const searchQuery = ref('')
    const clubFilter = ref('')
    const roleFilter = ref('')
    const statusFilter = ref('')
    
    // 获取成员列表
    const getMemberList = async () => {
      loading.value = true
      try {
        const params = {
          page: currentPage.value,
          pageSize: pageSize.value,
          name: searchQuery.value,
          clubId: clubFilter.value,
          role: roleFilter.value,
          status: statusFilter.value
        }
        const response = await api.member.getList(params)
        if (response.code === 200) {
          memberList.value = response.data.records
          total.value = response.data.total
        } else {
          ElMessage.error('获取成员列表失败')
        }
      } catch (error) {
        console.error('Get member list error:', error)
        ElMessage.error('获取成员列表失败')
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
      getMemberList()
    }
    
    // 重置搜索
    const resetSearch = () => {
      searchQuery.value = ''
      clubFilter.value = ''
      roleFilter.value = ''
      statusFilter.value = ''
      currentPage.value = 1
      getMemberList()
    }
    
    // 编辑成员
    const editMember = (id) => {
      router.push(`/members/create?id=${id}`)
    }
    
    // 删除成员
    const removeMember = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除这个成员吗？', '删除确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await api.member.delete(id)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          getMemberList()
        } else {
          ElMessage.error('删除失败')
        }
      } catch (error) {
        if (error === 'cancel') {
          // 用户取消删除
          return
        }
        console.error('Delete member error:', error)
        ElMessage.error('删除失败')
      }
    }
    
    // 分页处理
    const handleSizeChange = (size) => {
      pageSize.value = size
      getMemberList()
    }
    
    const handleCurrentChange = (page) => {
      currentPage.value = page
      getMemberList()
    }
    
    // 多选处理
    const handleSelectionChange = (selection) => {
      selectedMembers.value = selection
    }
    
    // 日期格式化
    const dateFormatter = (row, column, cellValue) => {
      if (!cellValue) return ''
      const date = new Date(cellValue)
      return date.toLocaleString('zh-CN')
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
    
    // 获取角色标签类型
    const getRoleType = (role) => {
      const typeMap = {
        PRESIDENT: 'primary',
        VICE_PRESIDENT: 'success',
        SECRETARY: 'warning',
        MEMBER: 'info'
      }
      return typeMap[role] || 'info'
    }
    
    onMounted(() => {
      getClubs()
      getMemberList()
    })
    
    return {
      searchQuery,
      clubFilter,
      roleFilter,
      statusFilter,
      loading,
      memberList,
      clubs,
      total,
      currentPage,
      pageSize,
      selectedMembers,
      handleSearch,
      resetSearch,
      editMember,
      removeMember,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      dateFormatter,
      getRoleLabel,
      getRoleType
    }
  }
}
</script>

<style scoped>
.member-list-container {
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