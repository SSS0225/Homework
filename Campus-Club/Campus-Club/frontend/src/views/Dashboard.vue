<template>
  <div class="dashboard-container">
    <div class="page-header">
      <h2>仪表盘</h2>
    </div>
    
    <!-- 统计卡片区域 -->
    <div class="stat-cards">
      <el-card shadow="hover" class="stat-card">
        <div class="card-content">
          <div class="card-icon club-icon">
            <el-icon><School /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-number">{{ statistics.clubCount }}</div>
            <div class="card-label">社团总数</div>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="card-content">
          <div class="card-icon member-icon">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-number">{{ statistics.memberCount }}</div>
            <div class="card-label">成员总数</div>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="card-content">
          <div class="card-icon event-icon">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-number">{{ statistics.eventCount }}</div>
            <div class="card-label">活动总数</div>
          </div>
        </div>
      </el-card>
      
      <el-card shadow="hover" class="stat-card">
        <div class="card-content">
          <div class="card-icon active-event-icon">
            <el-icon><AlarmClock /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-number">{{ statistics.activeEventCount }}</div>
            <div class="card-label">进行中活动</div>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <div class="card-header">
                <h4>社团类别分布</h4>
              </div>
            </template>
            <div ref="clubCategoryChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <div class="card-header">
                <h4>活动类型分布</h4>
              </div>
            </template>
            <div ref="eventTypeChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <div class="card-header">
                <h4>每月新增活动趋势</h4>
              </div>
            </template>
            <div ref="monthlyEventChartRef" class="chart-container large-chart"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 最近动态区域 -->
    <div class="recent-activities">
      <el-card shadow="hover">
        <template #header>
          <div class="card-header">
            <h4>最近动态</h4>
          </div>
        </template>
        
        <el-timeline>
          <el-timeline-item
            v-for="activity in recentActivities"
            :key="activity.id"
            :timestamp="formatDateTime(activity.time)"
            :type="getActivityType(activity.type)"
          >
            <div class="timeline-content">
              <span class="activity-title">{{ activity.title }}</span>
              <p class="activity-desc">{{ activity.description }}</p>
              <span class="activity-source">{{ activity.source }}</span>
            </div>
          </el-timeline-item>
        </el-timeline>
        
        <div class="load-more">
          <el-button type="text" @click="loadMoreActivities">查看更多</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useStore } from 'vuex'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import {
  School, UserFilled, Calendar, AlarmClock, User, Star, Plus, Edit, Delete
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  components: {
    School,
    UserFilled,
    Calendar,
    AlarmClock,
    User,
    Star,
    Plus,
    Edit,
    Delete
  },
  setup() {
    const store = useStore()
    const loading = ref(false)
    
    // 统计数据
    const statistics = reactive({
      clubCount: 0,
      memberCount: 0,
      eventCount: 0,
      activeEventCount: 0
    })
    
    // 图表引用
    const clubCategoryChartRef = ref(null)
    const eventTypeChartRef = ref(null)
    const monthlyEventChartRef = ref(null)
    
    // 图表实例
    let clubCategoryChart = null
    let eventTypeChart = null
    let monthlyEventChart = null
    
    // 最近动态
    const recentActivities = ref([])
    const pageSize = 10
    const currentPage = ref(1)
    
    // 获取统计数据
    const getStatistics = async () => {
      try {
        const response = await api.dashboard.getStatistics()
        if (response.code === 200) {
          Object.assign(statistics, response.data)
        } else {
          ElMessage.error('获取统计数据失败')
        }
      } catch (error) {
        console.error('Get statistics error:', error)
        ElMessage.error('获取统计数据失败')
      }
    }
    
    // 获取最近动态
    const getRecentActivities = async () => {
      try {
        const response = await api.dashboard.getRecentActivities({
          page: currentPage.value,
          pageSize: pageSize
        })
        if (response.code === 200) {
          recentActivities.value = [...recentActivities.value, ...response.data.records]
        } else {
          ElMessage.error('获取最近动态失败')
        }
      } catch (error) {
        console.error('Get recent activities error:', error)
        ElMessage.error('获取最近动态失败')
      }
    }
    
    // 加载更多动态
    const loadMoreActivities = () => {
      currentPage.value++
      getRecentActivities()
    }
    
    // 初始化社团类别分布图表
    const initClubCategoryChart = () => {
      if (!clubCategoryChartRef.value) return
      
      clubCategoryChart = echarts.init(clubCategoryChartRef.value)
      
      // 模拟数据（实际项目中应该从后端获取）
      const categories = [
        { name: '学术科技', value: 12 },
        { name: '文化艺术', value: 8 },
        { name: '体育健身', value: 15 },
        { name: '公益志愿', value: 5 },
        { name: '其他', value: 7 }
      ]
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          type: 'scroll'
        },
        series: [
          {
            name: '社团类别分布',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 20,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: categories
          }
        ]
      }
      
      clubCategoryChart.setOption(option)
    }
    
    // 初始化活动类型分布图表
    const initEventTypeChart = () => {
      if (!eventTypeChartRef.value) return
      
      eventTypeChart = echarts.init(eventTypeChartRef.value)
      
      // 模拟数据（实际项目中应该从后端获取）
      const eventTypes = [
        { name: '会议', value: 25 },
        { name: '讲座', value: 18 },
        { name: '比赛', value: 35 },
        { name: '活动', value: 50 },
        { name: '培训', value: 12 },
        { name: '其他', value: 8 }
      ]
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          type: 'scroll'
        },
        series: [
          {
            name: '活动类型分布',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 20,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: eventTypes
          }
        ]
      }
      
      eventTypeChart.setOption(option)
    }
    
    // 初始化每月新增活动趋势图表
    const initMonthlyEventChart = () => {
      if (!monthlyEventChartRef.value) return
      
      monthlyEventChart = echarts.init(monthlyEventChartRef.value)
      
      // 模拟数据（实际项目中应该从后端获取）
      const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      const eventCounts = [8, 12, 15, 20, 25, 30, 18, 15, 22, 28, 35, 40]
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: [
          {
            type: 'category',
            data: months,
            axisTick: {
              alignWithLabel: true
            }
          }
        ],
        yAxis: [
          {
            type: 'value',
            name: '活动数量',
            nameLocation: 'middle',
            nameGap: 30
          }
        ],
        series: [
          {
            name: '新增活动数量',
            type: 'bar',
            barWidth: '60%',
            data: eventCounts,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#83bff6' },
                { offset: 0.5, color: '#188df0' },
                { offset: 1, color: '#188df0' }
              ])
            }
          }
        ]
      }
      
      monthlyEventChart.setOption(option)
    }
    
    // 格式化日期时间
    const formatDateTime = (date) => {
      if (!date) return ''
      const d = new Date(date)
      return d.toLocaleString('zh-CN')
    }
    
    // 获取动态类型
    const getActivityType = (type) => {
      const typeMap = {
        club: 'primary',
        member: 'success',
        event: 'warning',
        other: 'info'
      }
      return typeMap[type] || 'info'
    }
    
    // 窗口大小变化时重新渲染图表
    const handleResize = () => {
      clubCategoryChart && clubCategoryChart.resize()
      eventTypeChart && eventTypeChart.resize()
      monthlyEventChart && monthlyEventChart.resize()
    }
    
    // 组件挂载时初始化
    onMounted(() => {
      getStatistics()
      getRecentActivities()
      
      // 初始化图表
      setTimeout(() => {
        initClubCategoryChart()
        initEventTypeChart()
        initMonthlyEventChart()
      }, 100)
      
      // 监听窗口大小变化
      window.addEventListener('resize', handleResize)
    })
    
    // 组件卸载时清理
    onUnmounted(() => {
      // 销毁图表实例
      clubCategoryChart && clubCategoryChart.dispose()
      eventTypeChart && eventTypeChart.dispose()
      monthlyEventChart && monthlyEventChart.dispose()
      
      // 移除窗口大小变化监听
      window.removeEventListener('resize', handleResize)
    })
    
    return {
      statistics,
      clubCategoryChartRef,
      eventTypeChartRef,
      monthlyEventChartRef,
      recentActivities,
      loadMoreActivities,
      formatDateTime,
      getActivityType
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

/* 统计卡片样式 */
.stat-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.stat-card {
  flex: 1;
  min-width: 250px;
  max-width: calc(25% - 15px);
}

.card-content {
  display: flex;
  align-items: center;
}

.card-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.club-icon {
  background-color: #67c23a;
}

.member-icon {
  background-color: #409eff;
}

.event-icon {
  background-color: #e6a23c;
}

.active-event-icon {
  background-color: #f56c6c;
}

.card-info {
  flex: 1;
}

.card-number {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 5px;
}

.card-label {
  font-size: 14px;
  color: #909399;
}

/* 图表区域样式 */
.charts-section {
  margin-bottom: 20px;
}

.chart-card {
  height: 350px;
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

.chart-container {
  width: 100%;
  height: calc(100% - 50px);
}

.large-chart {
  height: calc(100% - 50px);
}

/* 最近动态样式 */
.recent-activities {
  margin-bottom: 20px;
}

.timeline-content {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.activity-title {
  font-weight: 500;
  color: #333;
  margin-right: 10px;
}

.activity-desc {
  margin: 5px 0;
  color: #606266;
  font-size: 14px;
}

.activity-source {
  font-size: 12px;
  color: #909399;
}

.load-more {
  text-align: center;
  margin-top: 20px;
}

/* 响应式设计 */
@media screen and (max-width: 1200px) {
  .stat-card {
    max-width: calc(50% - 10px);
  }
}

@media screen and (max-width: 768px) {
  .stat-card {
    max-width: 100%;
  }
}
</style>