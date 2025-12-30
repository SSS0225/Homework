<template>
  <div class="ai-assistant-container">
    <div class="page-header">
      <h2>AI助手</h2>
      <p class="subtitle">有什么关于校园社团信息管理的问题，我来帮您解答</p>
    </div>
    
    <!-- AI聊天界面 -->
    <div class="chat-container">
      <!-- 聊天记录区域 -->
      <div class="chat-messages" ref="messagesContainer">
        <!-- 系统欢迎消息 -->
        <div class="message system">
          <div class="message-content">
            <div class="message-avatar">
              <el-icon class="ai-icon"><ChatDotRound /></el-icon>
            </div>
            <div class="message-text">
              <p>您好！我是校园社团信息管理系统的AI助手，有什么可以帮您的吗？</p>
              <p>您可以问我关于社团管理、成员管理、活动管理等方面的问题。</p>
            </div>
          </div>
        </div>
        
        <!-- 聊天记录 -->
        <div 
          v-for="(message, index) in chatMessages" 
          :key="index" 
          :class="['message', message.type]"
        >
          <div class="message-content">
            <div class="message-avatar">
              <el-icon v-if="message.type === 'user'" class="user-icon"><User /></el-icon>
              <el-icon v-else class="ai-icon"><ChatDotRound /></el-icon>
            </div>
            <div class="message-text">
              {{ message.content }}
            </div>
          </div>
        </div>
        
        <!-- 加载中的消息 -->
        <div v-if="isLoading" class="message ai">
          <div class="message-content">
            <div class="message-avatar">
              <el-icon class="ai-icon"><ChatDotRound /></el-icon>
            </div>
            <div class="message-text">
              <el-skeleton :rows="2" animated />
            </div>
          </div>
        </div>
      </div>
      
      <!-- 输入区域 -->
      <div class="chat-input-area">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="请输入您的问题..."
          resize="none"
          @keyup.enter.exact="sendMessage"
        />
        <div class="input-actions">
          <el-button 
            type="primary" 
            :disabled="!inputMessage.trim() || isLoading"
            @click="sendMessage"
          >
            <el-icon><ArrowRight /></el-icon>
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, nextTick } from 'vue'
import { ChatDotRound, User, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage, ElSkeleton } from 'element-plus'
import api from '../utils/api'

export default {
  name: 'AiAssistant',
  components: {
    ChatDotRound,
    User,
    ArrowRight,
    ElSkeleton
  },
  setup() {
    const chatMessages = ref([])
    const inputMessage = ref('')
    const isLoading = ref(false)
    const messagesContainer = ref(null)
    
    // 发送消息
    const sendMessage = async () => {
      const question = inputMessage.value.trim()
      if (!question || isLoading.value) return
      
      // 添加用户消息到聊天记录
      const userMessage = {
        type: 'user',
        content: question
      }
      chatMessages.value.push(userMessage)
      
      // 清空输入框
      inputMessage.value = ''
      
      // 滚动到底部
      scrollToBottom()
      
      // 显示加载状态
      isLoading.value = true
      
      try {
        // 调用AI API
        console.log('开始调用AI API:', api.ai.ask)
        const response = await api.ai.ask(question)
        console.log('AI API调用成功:', response)
        
        // 添加AI回复到聊天记录
        const aiMessage = {
          type: 'ai',
          content: response.answer
        }
        chatMessages.value.push(aiMessage)
        
        // 滚动到底部
        await nextTick()
        scrollToBottom()
      } catch (error) {
        console.error('AI API error:', error)
        console.error('错误名称:', error.name)
        console.error('错误栈:', error.stack)
        console.error('完整错误对象:', JSON.stringify(error, Object.getOwnPropertyNames(error)))
        
        let errorMessage = 'AI助手暂时无法回答您的问题，请稍后再试'
        if (error.response) {
          errorMessage = `AI API错误: ${error.response.status} - ${error.response.data?.error?.message || '未知错误'}`
        } else if (error.request) {
          errorMessage = '无法连接到AI服务，请检查网络连接'
        } else {
          errorMessage = `AI调用失败: ${error.message}`
        }
        
        ElMessage.error(errorMessage)
      } finally {
        // 隐藏加载状态
        isLoading.value = false
      }
    }
    
    // 滚动到底部
    const scrollToBottom = () => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }
    
    // 组件挂载时滚动到底部
    onMounted(() => {
      scrollToBottom()
    })
    
    return {
      chatMessages,
      inputMessage,
      isLoading,
      messagesContainer,
      sendMessage
    }
  }
}
</script>

<style scoped>
.ai-assistant-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.subtitle {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

/* 聊天容器 */
.chat-container {
  height: calc(100vh - 200px);
  max-width: 800px;
  margin: 0 auto;
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 聊天记录区域 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f7fa;
}

/* 消息样式 */
.message {
  margin-bottom: 20px;
}

.message-content {
  display: flex;
  align-items: flex-start;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 10px;
  flex-shrink: 0;
}

.ai-icon {
  background-color: #667eea;
  color: white;
  font-size: 20px;
}

.user-icon {
  background-color: #409eff;
  color: white;
  font-size: 20px;
}

.message-text {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 18px;
  line-height: 1.6;
}

.system .message-text {
  background-color: #e6f7ff;
  color: #333;
  border: 1px solid #91d5ff;
  border-radius: 18px;
}

.ai .message-text {
  background-color: white;
  color: #333;
  border: 1px solid #d9d9d9;
  border-radius: 18px;
}

.user .message-text {
  background-color: #409eff;
  color: white;
  margin-left: auto;
  text-align: right;
}

/* 输入区域 */
.chat-input-area {
  padding: 20px;
  border-top: 1px solid #e4e7ed;
  background-color: white;
}

.input-actions {
  margin-top: 10px;
  text-align: right;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .chat-container {
    height: calc(100vh - 150px);
  }
  
  .message-text {
    max-width: 85%;
  }
}
</style>