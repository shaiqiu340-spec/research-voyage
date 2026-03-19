<template>
  <div class="teacher-layout">
    <el-container>
      <el-aside :width="sidebarCollapsed ? '64px' : '200px'" class="sidebar">
        <div class="sidebar-logo">
          <img src="@/assets/images/logo.png" alt="Logo" class="logo-img" />
          <span v-show="!sidebarCollapsed" class="logo-text">科研管理</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          :collapse="sidebarCollapsed"
          :collapse-transition="false"
          background-color="#56ab2f"
          text-color="#fff"
          active-text-color="#ffd04b"
          router
        >
          <el-menu-item index="/teacher/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          <el-menu-item index="/teacher/my-projects">
            <el-icon><Folder /></el-icon>
            <template #title>我的项目</template>
          </el-menu-item>
          <el-menu-item index="/teacher/research-process">
            <el-icon><Notebook /></el-icon>
            <template #title>科研过程</template>
          </el-menu-item>
          <el-menu-item index="/teacher/student-manage">
            <el-icon><User /></el-icon>
            <template #title>学生管理</template>
          </el-menu-item>
          <el-menu-item index="/teacher/my-finance">
            <el-icon><Wallet /></el-icon>
            <template #title>我的经费</template>
          </el-menu-item>
          <el-menu-item index="/teacher/my-achievements">
            <el-icon><Trophy /></el-icon>
            <template #title>我的成果</template>
          </el-menu-item>
          <el-menu-item index="/teacher/achievement-bulletin">
            <el-icon><DataBoard /></el-icon>
            <template #title>成果公告</template>
          </el-menu-item>
          <el-menu-item index="/teacher/my-applications">
            <el-icon><Document /></el-icon>
            <template #title>我的申请</template>
          </el-menu-item>
          <el-menu-item index="/teacher/documents">
            <el-icon><Files /></el-icon>
            <template #title>文档资料</template>
          </el-menu-item>
          <el-menu-item index="/teacher/ai-chat">
            <el-icon><ChatDotRound /></el-icon>
            <template #title>智能问答</template>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="header">
          <div class="header-left">
            <el-icon class="collapse-btn" @click="toggleSidebar">
              <Fold v-if="!sidebarCollapsed" />
              <Expand v-else />
            </el-icon>
          </div>
          <div class="header-right">
            <el-dropdown trigger="click" @command="handleQuickAction">
              <el-button type="primary">
                发起申请 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="project">项目立项申请</el-dropdown-item>
                  <el-dropdown-item command="expense">经费支出申请</el-dropdown-item>
                  <el-dropdown-item command="achievement">成果提交审核</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-badge :value="pendingCount" :hidden="pendingCount === 0" :is-dot="pendingCount > 0" class="notification-badge" type="danger">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="32" icon="UserFilled" />
                <span class="username">{{ userInfo.realName || '教师' }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <component :is="currentComponent" @success="handleSuccess" @cancel="dialogVisible = false" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, shallowRef, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/modules/app'
import { useUserStore } from '@/stores/modules/user'
import { getMyApplications } from '@/api/teacher/application'
import {
  HomeFilled,
  Folder,
  User,
  Wallet,
  Trophy,
  Document,
  Files,
  ChatDotRound,
  Fold,
  Expand,
  ArrowDown,
  Bell,
  Notebook,
  DataBoard
} from '@element-plus/icons-vue'
import ProjectApplyForm from '@/components/business/ProjectApplyForm.vue'
import ExpenseApplyForm from '@/components/business/ExpenseApplyForm.vue'
import AchievementSubmitForm from '@/components/business/AchievementSubmitForm.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
const userInfo = computed(() => userStore.userInfo)
const activeMenu = computed(() => route.path)
const pendingCount = ref(0)

const dialogVisible = ref(false)
const dialogTitle = ref('')
const currentComponent = shallowRef(null)

const toggleSidebar = () => {
  appStore.toggleSidebar()
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logoutAction()
  }
}

const handleQuickAction = (command) => {
  switch (command) {
    case 'project':
      dialogTitle.value = '项目立项申请'
      currentComponent.value = ProjectApplyForm
      break
    case 'expense':
      dialogTitle.value = '经费支出申请'
      currentComponent.value = ExpenseApplyForm
      break
    case 'achievement':
      dialogTitle.value = '成果提交审核'
      currentComponent.value = AchievementSubmitForm
      break
  }
  dialogVisible.value = true
}

const handleSuccess = () => {
  dialogVisible.value = false
  fetchPendingCount()
}

const fetchPendingCount = async () => {
  try {
    const res = await getMyApplications({ current: 1, size: 1, status: 0 })
    pendingCount.value = res.data?.total || 0
  } catch (error) {
    console.error('获取待审批申请数量失败:', error)
  }
}

onMounted(() => {
  fetchPendingCount()
})
</script>

<style lang="scss" scoped>
.teacher-layout {
  height: 100vh;
  
  .el-container {
    height: 100%;
  }
  
  .sidebar {
    background-color: #56ab2f;
    transition: width 0.3s;
    overflow: hidden;
    
    .sidebar-logo {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 0 16px;
      background-color: #4a9a25;
      
      .logo-img {
        width: 32px;
        height: 32px;
      }
      
      .logo-text {
        margin-left: 12px;
        font-size: 18px;
        font-weight: 600;
        color: #fff;
        white-space: nowrap;
      }
    }
    
    .el-menu {
      border-right: none;
    }
  }
  
  .header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background-color: #fff;
    box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
    padding: 0 20px;
    
    .header-left {
      .collapse-btn {
        font-size: 20px;
        cursor: pointer;
        color: #606266;
        
        &:hover {
          color: #56ab2f;
        }
      }
    }
    
    .header-right {
      display: flex;
      align-items: center;
      gap: 20px;
      
      .notification-badge {
        cursor: pointer;
      }
      
      .user-dropdown {
        display: flex;
        align-items: center;
        cursor: pointer;
        
        .username {
          margin: 0 8px;
          color: #606266;
        }
      }
    }
  }
  
  .main-content {
    background-color: #f0f2f5;
    padding: 20px;
    overflow-y: auto;
  }
}
</style>
