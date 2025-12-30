<template>
  <div class="homepage-container">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1>欢迎使用校园社团信息管理系统</h1>
        <p>高效管理社团信息，提升校园活动质量</p>
        <el-button type="primary" size="large" @click="goToDashboard">
          <el-icon><View /></el-icon>
          进入仪表盘
        </el-button>
      </div>
    </div>

    <!-- 功能快速入口 -->
    <div class="quick-actions">
      <h3>快速操作</h3>
      <div class="action-cards">
        <el-card shadow="hover" class="action-card" @click="goToClubs">
          <div class="card-icon club">
            <el-icon><School /></el-icon>
          </div>
          <div class="card-title">社团管理</div>
          <div class="card-desc">创建、管理和查看社团信息</div>
        </el-card>

        <el-card shadow="hover" class="action-card" @click="goToMembers">
          <div class="card-icon member">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="card-title">成员管理</div>
          <div class="card-desc">管理社团成员信息和权限</div>
        </el-card>

        <el-card shadow="hover" class="action-card" @click="goToActivities">
          <div class="card-icon activity">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="card-title">活动管理</div>
          <div class="card-desc">发布和管理校园活动信息</div>
        </el-card>

        <el-card shadow="hover" class="action-card" @click="goToProfile">
          <div class="card-icon profile">
            <el-icon><User /></el-icon>
          </div>
          <div class="card-title">个人中心</div>
          <div class="card-desc">管理个人信息和账户设置</div>
        </el-card>
      </div>
    </div>

    <!-- 系统概览 -->
    <div class="overview-section">
      <h3>系统概览</h3>
      <div class="overview-stats">
        <el-statistic
          v-for="(stat, index) in overviewStats"
          :key="index"
          class="overview-stat"
          :title="stat.title"
          :value="stat.value"
          :value-style="{ color: stat.color }"
        >
          <template #prefix>
            <el-icon :color="stat.color">
              <component :is="stat.icon" />
            </el-icon>
          </template>
        </el-statistic>
      </div>
    </div>

    <!-- 最近公告 -->
    <div class="announcements-section">
      <h3>最近公告</h3>
      <el-timeline>
        <el-timeline-item
          v-for="(announcement, index) in announcements"
          :key="index"
          :timestamp="announcement.date"
        >
          <el-card shadow="hover" class="announcement-card">
            <div class="announcement-title">{{ announcement.title }}</div>
            <div class="announcement-content">{{ announcement.content }}</div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </div>
  </div>
</template>

<script>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { School, UserFilled, Calendar, User, View } from '@element-plus/icons-vue'
import api from '../utils/api'
import { ElMessage } from 'element-plus'

export default {
  name: 'HomePage',
  components: {
    School,
    UserFilled,
    Calendar,
    User,
    View
  },
  setup() {
    const router = useRouter()

    // 欢迎区域跳转
    const goToDashboard = () => {
      router.push('/dashboard')
    }

    // 快速操作跳转
    const goToClubs = () => {
      router.push('/clubs')
    }

    const goToMembers = () => {
      router.push('/members')
    }

    const goToActivities = () => {
      router.push('/activities')
    }

    const goToProfile = () => {
      router.push('/profile')
    }

    // 系统概览统计数据
    const overviewStats = reactive([
      {
        title: '社团总数',
        value: 0,
        color: '#67c23a',
        icon: School
      },
      {
        title: '成员总数',
        value: 0,
        color: '#409eff',
        icon: UserFilled
      },
      {
        title: '活动总数',
        value: 0,
        color: '#e6a23c',
        icon: Calendar
      },
      {
        title: '今日活跃',
        value: 0,
        color: '#f56c6c',
        icon: User
      }
    ])

    // 获取统计数据
    const getStatistics = async () => {
      try {
        const response = await api.dashboard.getStatistics()
        if (response.code === 200) {
          // 更新统计数据
          overviewStats[0].value = response.data.clubCount
          overviewStats[1].value = response.data.memberCount
          overviewStats[2].value = response.data.eventCount
          overviewStats[3].value = response.data.activeEventCount
        } else {
          ElMessage.error('获取统计数据失败')
        }
      } catch (error) {
        console.error('Get statistics error:', error)
        ElMessage.error('获取统计数据失败')
      }
    }

    // 组件挂载时获取数据
    onMounted(() => {
      getStatistics()
    })

    // 最近公告
    const announcements = reactive([
      {
        date: '2025-10-15',
        title: '新学期社团招新开始',
        content: '请各社团负责人及时提交招新计划，招新时间为10月20日-25日。'
      },
      {
        date: '2025-10-10',
        title: '社团活动资金申请截止',
        content: '请需要申请活动资金的社团在10月15日前提交申请材料。'
      },
      {
        date: '2025-10-05',
        title: '系统更新通知',
        content: '系统将于10月8日进行维护更新，期间可能无法访问，带来不便敬请谅解。'
      }
    ])

    return {
      goToDashboard,
      goToClubs,
      goToMembers,
      goToActivities,
      goToProfile,
      overviewStats,
      announcements
    }
  }
}
</script>

<style scoped>
.homepage-container {
  padding: 20px;
}

/* 欢迎区域 */
.welcome-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 15px;
  padding: 60px 40px;
  margin-bottom: 30px;
  color: white;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.3);
}

.welcome-content h1 {
  margin: 0 0 15px 0;
  font-size: 36px;
  font-weight: 700;
}

.welcome-content p {
  margin: 0 0 30px 0;
  font-size: 18px;
  opacity: 0.9;
}

/* 功能快速入口 */
.quick-actions h3,
.overview-section h3,
.announcements-section h3 {
  margin: 0 0 20px 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
  border-left: 4px solid #667eea;
  padding-left: 15px;
}

.action-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.action-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
}

.action-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 15px;
  font-size: 28px;
  color: white;
}

.card-icon.club {
  background-color: #67c23a;
}

.card-icon.member {
  background-color: #409eff;
}

.card-icon.activity {
  background-color: #e6a23c;
}

.card-icon.profile {
  background-color: #f56c6c;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 5px;
  color: #333;
}

.card-desc {
  font-size: 14px;
  color: #666;
  text-align: center;
}

/* 系统概览 */
.overview-section {
  margin-bottom: 30px;
}

.overview-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.overview-stat {
  background-color: white;
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  text-align: center;
}

/* 最近公告 */
.announcements-section {
  margin-bottom: 30px;
}

.announcement-card {
  margin: 0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.announcement-card:hover {
  transform: translateX(10px);
}

.announcement-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 5px;
  color: #333;
}

.announcement-content {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .welcome-content h1 {
    font-size: 28px;
  }

  .welcome-content p {
    font-size: 16px;
  }

  .action-cards {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }

  .overview-stats {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }
}
</style>