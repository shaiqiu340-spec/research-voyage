
<template>
  <div class="ai-chat-container">
    <!-- 左侧会话列表 -->
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <el-button type="primary" class="new-chat-btn" @click="createNewSession">
          <el-icon><Plus /></el-icon> 新建对话
        </el-button>
      </div>
      
      <div class="session-list" v-loading="sessionsLoading">
        <div 
          v-for="session in sessions" 
          :key="session.id" 
          class="session-item"
          :class="{ active: currentSessionId === session.id }"
          @click="selectSession(session)"
        >
          <div class="session-info">
            <div class="session-title">{{ session.title }}</div>
            <div class="session-time">{{ formatTime(session.updateTime || session.createTime) }}</div>
          </div>
          <el-button 
            class="delete-btn" 
            type="danger" 
            link 
            @click.stop="deleteSession(session.id)"
          >
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
        
        <div v-if="sessions.length === 0 && !sessionsLoading" class="empty-sessions">
          暂无历史对话
        </div>
      </div>
    </div>

    <!-- 右侧聊天区域 -->
    <div class="chat-main">
      <div class="chat-header">
        <div class="header-content">
          <h2>🤖 智能问答助手</h2>
          <p class="subtitle">基于 Ollama + Spring AI，支持项目查询和文档检索</p>
        </div>
      </div>

      <!-- 聊天消息列表 -->
      <div class="message-list" ref="messageListRef">
        <div v-if="messages.length === 0" class="welcome-screen">
          <div class="welcome-icon">👋</div>
          <h3>你好！我是科研项目管理助手</h3>
          <p>我可以帮你查询项目进度、经费使用情况，或者检索相关文档。</p>
        </div>

        <div
          v-for="(message, index) in messages"
          :key="index"
          class="message-item"
          :class="message.role"
        >
          <div class="message-avatar">
            <span v-if="message.role === 'user'">👤</span>
            <span v-else>🤖</span>
          </div>
          <div class="message-content">
            <div class="message-text">{{ message.content }}</div>
            <div class="message-time">{{ formatTime(message.createTime) }}</div>
          </div>
        </div>

        <!-- 加载中 -->
        <div v-if="loading" class="message-item ai">
          <div class="message-avatar">🤖</div>
          <div class="message-content">
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area">
        <div class="input-wrapper">
          <el-input
            v-model="inputMessage"
            placeholder="请输入您的问题，例如：有哪些项目？、项目进度如何？、上传了哪些文档？"
            @keyup.enter="sendMessage"
            :disabled="loading"
            :rows="3"
            type="textarea"
            resize="none"
          />
          <el-button
            type="primary"
            :loading="loading"
            @click="sendMessage"
            class="send-btn"
          >
            <span v-if="!loading">发送</span>
            <span v-else>思考中...</span>
          </el-button>
        </div>
        
        <!-- 快捷问题 -->
        <div class="quick-questions">
          <span class="label">快捷提问：</span>
          <el-tag
            v-for="(q, index) in quickQuestions"
            :key="index"
            effect="plain"
            size="small"
            class="question-tag"
            @click="askQuickQuestion(q)"
          >
            {{ q }}
          </el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'

const messageListRef = ref(null)
const inputMessage = ref('')
const loading = ref(false)
const sessionsLoading = ref(false)
const sessions = ref([])
const currentSessionId = ref(null)
const messages = ref([])

// 快捷问题
const quickQuestions = [
  '有哪些项目？',
  '项目进度如何？',
  '上传了哪些文档？',
  '我的项目经费使用情况？'
]

// 格式化时间
function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 滚动到底部
function scrollToBottom() {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

// 获取会话列表
async function fetchSessions() {
  sessionsLoading.value = true
  try {
    const res = await request.get('/teacher/ai/sessions')
    sessions.value = res.data || []
  } catch (error) {
    ElMessage.error('获取会话列表失败')
  } finally {
    sessionsLoading.value = false
  }
}

// 创建新会话
async function createNewSession() {
  // 如果当前已经是新会话（无ID且无消息），则不重复创建
  if (!currentSessionId.value && messages.value.length === 0) return

  // 清空当前状态，准备新对话
  currentSessionId.value = null
  messages.value = []
  inputMessage.value = ''
}

// 选择会话
async function selectSession(session) {
  if (currentSessionId.value === session.id) return
  
  currentSessionId.value = session.id
  loading.value = true
  messages.value = [] // 先清空
  
  try {
    const res = await request.get(`/teacher/ai/sessions/${session.id}/messages`)
    messages.value = res.data || []
    scrollToBottom()
  } catch (error) {
    ElMessage.error('获取消息记录失败')
  } finally {
    loading.value = false
  }
}

// 删除会话
function deleteSession(sessionId) {
  ElMessageBox.confirm('确定要删除该对话吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/teacher/ai/sessions/${sessionId}`)
      ElMessage.success('删除成功')
      
      // 如果删除的是当前会话，重置状态
      if (currentSessionId.value === sessionId) {
        currentSessionId.value = null
        messages.value = []
      }
      
      // 刷新列表
      fetchSessions()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 发送消息
async function sendMessage() {
  const question = inputMessage.value.trim()
  if (!question) {
    ElMessage.warning('请输入问题')
    return
  }

  // 如果没有当前会话ID，先创建会话
  if (!currentSessionId.value) {
    try {
      // 使用问题的前20个字作为标题
      const title = question.substring(0, 20) + (question.length > 20 ? '...' : '')
      const res = await request.post('/teacher/ai/sessions', { title })
      currentSessionId.value = res.data
      // 刷新列表以显示新会话
      fetchSessions()
    } catch (error) {
      ElMessage.error('创建会话失败')
      return
    }
  }

  // 添加用户消息到界面（乐观更新）
  messages.value.push({
    role: 'user',
    content: question,
    createTime: new Date().toISOString()
  })

  inputMessage.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const res = await request.post(`/teacher/ai/sessions/${currentSessionId.value}/ask`, {
      question
    })

    // 添加 AI 回复
    messages.value.push({
      role: 'ai',
      content: res.data,
      createTime: new Date().toISOString()
    })

    scrollToBottom()
  } catch (error) {
    ElMessage.error('获取回答失败：' + (error.message || '未知错误'))
    // 可以考虑移除刚才添加的用户消息或者添加错误提示消息
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

// 快捷提问
function askQuickQuestion(question) {
  inputMessage.value = question
  sendMessage()
}

onMounted(async () => {
  await fetchSessions()
  // 如果没有选中会话且有列表，选中第一个
  if (!currentSessionId.value && sessions.value.length > 0) {
    selectSession(sessions.value[0])
  }
})
</script>

<style scoped lang="scss">
.ai-chat-container {
  display: flex;
  height: calc(100vh - 140px);
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.chat-sidebar {
  width: 260px;
  background: #f8f9fa;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  
  .sidebar-header {
    padding: 20px;
    border-bottom: 1px solid #e4e7ed;
    
    .new-chat-btn {
      width: 100%;
    }
  }
  
  .session-list {
    flex: 1;
    overflow-y: auto;
    padding: 10px;
    
    .session-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 12px;
      margin-bottom: 8px;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        background: #ecf5ff;
        
        .delete-btn {
          opacity: 1;
        }
      }
      
      &.active {
        background: #e6f1fc;
        border-left: 3px solid #409eff;
      }
      
      .session-info {
        flex: 1;
        overflow: hidden;
        
        .session-title {
          font-size: 14px;
          color: #333;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          margin-bottom: 4px;
        }
        
        .session-time {
          font-size: 12px;
          color: #999;
        }
      }
      
      .delete-btn {
        opacity: 0;
        transition: opacity 0.2s;
        padding: 4px;
        margin-left: 4px;
      }
    }
    
    .empty-sessions {
      text-align: center;
      color: #999;
      padding-top: 40px;
      font-size: 13px;
    }
  }
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #fff;
}

.chat-header {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  flex-shrink: 0;
  
  h2 {
    margin: 0 0 8px 0;
    font-size: 20px;
    font-weight: 600;
  }
  
  .subtitle {
    margin: 0;
    font-size: 13px;
    opacity: 0.9;
  }
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
  
  .welcome-screen {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    color: #606266;
    
    .welcome-icon {
      font-size: 48px;
      margin-bottom: 20px;
    }
    
    h3 {
      font-size: 20px;
      margin-bottom: 10px;
    }
    
    p {
      font-size: 14px;
      color: #909399;
    }
  }
  
  .message-item {
    display: flex;
    margin-bottom: 20px;
    
    &.user {
      flex-direction: row-reverse;
      
      .message-content {
        align-items: flex-end;
        
        .message-text {
          background: #409eff;
          color: #fff;
          border-radius: 12px 12px 0 12px;
        }
      }
    }
    
    &.ai {
      .message-content {
        align-items: flex-start;
        
        .message-text {
          background: #fff;
          color: #333;
          border-radius: 12px 12px 12px 0;
        }
      }
    }
    
    .message-avatar {
      font-size: 32px;
      margin: 0 10px;
      flex-shrink: 0;
    }
    
    .message-content {
      max-width: 70%;
      display: flex;
      flex-direction: column;
      
      .message-text {
        padding: 12px 16px;
        line-height: 1.6;
        word-wrap: break-word;
        white-space: pre-wrap;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
      }
      
      .message-time {
        font-size: 12px;
        color: #999;
        margin-top: 6px;
        padding: 0 4px;
      }
    }
  }
  
  .typing-indicator {
    display: flex;
    gap: 4px;
    padding: 12px 16px;
    background: #fff;
    border-radius: 12px 12px 12px 0;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    
    span {
      width: 8px;
      height: 8px;
      background: #409eff;
      border-radius: 50%;
      animation: typing 1.4s infinite;
      
      &:nth-child(2) {
        animation-delay: 0.2s;
      }
      
      &:nth-child(3) {
        animation-delay: 0.4s;
      }
    }
  }
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.7;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.input-area {
  border-top: 1px solid #e4e7ed;
  background: #fff;
  padding: 20px;
}

.input-wrapper {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
  
  :deep(.el-textarea__inner) {
    border-radius: 8px;
    resize: none;
  }
  
  .send-btn {
    width: 100px;
    height: auto;
    border-radius: 8px;
  }
}

.quick-questions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  
  .label {
    font-size: 13px;
    color: #666;
    font-weight: 500;
  }
  
  .question-tag {
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
    }
  }
}
</style>
