<template>
  <div id="app">
    <!-- 公共路由（登录/注册） -->
    <router-view v-if="!$store.getters.isLoggedIn" />
    <!-- 私有路由布局（左侧栏+主内容区） -->
    <div v-else class="app-container">
      <!-- 左侧导航栏 -->
      <aside class="sidebar">
        <div class="sidebar-header">
          <h3>校园社团系统</h3>
        </div>
        <nav class="sidebar-nav">
          <router-link to="/" class="nav-item" active-class="active">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </router-link>
          <router-link to="/dashboard" class="nav-item" active-class="active">
            <el-icon><PieChart /></el-icon>
            <span>仪表盘</span>
          </router-link>
          <router-link to="/clubs" class="nav-item" active-class="active">
            <el-icon><OfficeBuilding /></el-icon>
            <span>社团管理</span>
          </router-link>
          <router-link to="/members" class="nav-item" active-class="active">
            <el-icon><UserFilled /></el-icon>
            <span>成员管理</span>
          </router-link>
          <router-link to="/activities" class="nav-item" active-class="active">
            <el-icon><Calendar /></el-icon>
            <span>活动管理</span>
          </router-link>
          <router-link to="/profile" class="nav-item" active-class="active">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </router-link>
          <router-link to="/ai-assistant" class="nav-item" active-class="active">
            <el-icon><ChatDotRound /></el-icon>
            <span>AI助手</span>
          </router-link>
        </nav>
        <div class="sidebar-footer">
          <el-button type="text" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </el-button>
        </div>
      </aside>
      
      <!-- 右侧主内容区 -->
      <main class="main-content">
        <!-- 顶部通知栏 -->
        <header class="top-bar">
          <div class="top-bar-left">
            <el-button type="text" @click="toggleSidebar">
              <el-icon><Menu /></el-icon>
            </el-button>
            <h1>{{ $route.meta.title || '校园社团信息管理系统' }}</h1>
          </div>
          <div class="top-bar-right">
            <!-- 通知功能 -->
            <el-dropdown>
              <span class="notification-icon">
                <el-icon><Bell /></el-icon>
                <el-badge :value="notificationCount" type="danger" :hidden="notificationCount === 0"></el-badge>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleNotification('club-applications')">
                    <el-icon><Document /></el-icon>
                    <span>审核社团申请</span>
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleNotification('activity-applications')">
                    <el-icon><Calendar /></el-icon>
                    <span>审核活动申请</span>
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleNotification('event-signups')">
                    <el-icon><UserFilled /></el-icon>
                    <span>活动报名申请</span>
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleNotification('system-notifications')">
                    <el-icon><Warning /></el-icon>
                    <span>系统通知</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            
            <!-- 用户信息 -->
            <el-dropdown>
              <span class="user-info">
                <el-avatar :size="32" :src="$store.getters.currentUser.avatar"></el-avatar>
                <span>{{ $store.getters.currentUser.name }}</span>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item>
                    <router-link to="/profile">
                      <el-icon><User /></el-icon>
                      <span>个人中心</span>
                    </router-link>
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>
                    <span>退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </header>
        
        <!-- 内容区域 -->
        <div class="content-wrapper">
          <router-view :key="$route.fullPath" />
        </div>
      </main>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { Bell, Document, Calendar, UserFilled, Warning, HomeFilled, PieChart, OfficeBuilding, User, SwitchButton, Menu, ArrowDown, ChatDotRound } from '@element-plus/icons-vue'

export default {
  name: 'App',
  components: {
    Bell,
    Document,
    Calendar,
    UserFilled,
    Warning,
    HomeFilled,
    PieChart,
    OfficeBuilding,
    User,
    SwitchButton,
    Menu,
    ArrowDown,
    ChatDotRound
  },
  setup() {
    const router = useRouter()
    const store = useStore()
    const isSidebarOpen = ref(true)
    
    // 通知数量
    const notificationCount = ref(4)

    // 初始化用户信息
    onMounted(() => {
      store.dispatch('initUser')
    })

    // 切换侧边栏
    const toggleSidebar = () => {
      isSidebarOpen.value = !isSidebarOpen.value
    }

    // 退出登录
    const handleLogout = () => {
      store.dispatch('logout')
      router.push('/login')
    }
    
    // 处理通知点击
    const handleNotification = (type) => {
      // 根据通知类型跳转到相应页面
      switch(type) {
        case 'club-applications':
          console.log('跳转至社团申请审核页面')
          // 实际项目中应该跳转到对应的审核页面
          // router.push('/club-applications')
          break
        case 'activity-applications':
          console.log('跳转至活动申请审核页面')
          // router.push('/activity-applications')
          break
        case 'event-signups':
          console.log('跳转至活动报名申请页面')
          // router.push('/event-signups')
          break
        case 'system-notifications':
          console.log('查看系统通知')
          // router.push('/system-notifications')
          break
        default:
          break
      }
    }

    return {
      isSidebarOpen,
      toggleSidebar,
      handleLogout,
      notificationCount,
      handleNotification
    }
  }
}
</script>

<style scoped>
.app-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

/* 左侧导航栏 */
.sidebar {
  width: 240px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
}

.sidebar-header {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.sidebar-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.sidebar-nav {
  flex: 1;
  padding: 20px 0;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: white;
  text-decoration: none;
  transition: all 0.3s ease;
  border-radius: 0 20px 20px 0;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.2);
  padding-left: 25px;
}

.nav-item.active {
  background: rgba(255, 255, 255, 0.3);
  font-weight: 600;
}

.nav-item .el-icon {
  margin-right: 10px;
  font-size: 18px;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.sidebar-footer .el-button {
  width: 100%;
  justify-content: flex-start;
  color: white;
}

.sidebar-footer .el-button:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* 右侧主内容区 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
  overflow: hidden;
}

/* 顶部通知栏 */
.top-bar {
  height: 60px;
  background-color: white;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.top-bar-left {
  display: flex;
  align-items: center;
}

.top-bar-left h1 {
  margin: 0 20px;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.notification-icon {
  position: relative;
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 20px;
  transition: background-color 0.3s;
  margin-right: 15px;
  font-size: 20px;
}

.notification-icon:hover {
  background-color: #f0f2f5;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 20px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f0f2f5;
}

.user-info .el-avatar {
  margin-right: 10px;
}

/* 内容区域 */
.content-wrapper {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
</style>