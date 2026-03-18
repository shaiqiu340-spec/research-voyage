<template>
  <div class="admin-layout">
    <el-container>
      <el-aside :width="sidebarCollapsed ? '64px' : '240px'" class="sidebar">
        <div class="sidebar-logo">
          <div class="logo-wrapper">
            <img src="@/assets/images/logo.png" alt="Logo" class="logo-img" v-if="hasLogo" />
            <el-icon v-else :size="24" color="#fff"><Platform /></el-icon>
          </div>
          <span v-show="!sidebarCollapsed" class="logo-text">科研管理平台</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          :collapse="sidebarCollapsed"
          :collapse-transition="false"
          background-color="#1e3c72"
          text-color="#bfcbd9"
          active-text-color="#ffffff"
          unique-opened
          router
          class="custom-menu"
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><Odometer /></el-icon>
            <template #title>仪表盘</template>
          </el-menu-item>
          
          <div class="menu-group-title" v-show="!sidebarCollapsed">业务管理</div>
          
          <el-menu-item index="/admin/pending-approvals">
            <el-icon><Document /></el-icon>
            <template #title>待办审批</template>
          </el-menu-item>
          <el-menu-item index="/admin/project-manage">
            <el-icon><Folder /></el-icon>
            <template #title>项目管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/expense-approve">
            <el-icon><Wallet /></el-icon>
            <template #title>经费审批</template>
          </el-menu-item>
          <el-menu-item index="/admin/achievement-review">
            <el-icon><Trophy /></el-icon>
            <template #title>成果审核</template>
          </el-menu-item>
          
          <div class="menu-group-title" v-show="!sidebarCollapsed">系统管理</div>
          
          <el-menu-item index="/admin/user-manage">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/system-settings">
            <el-icon><Setting /></el-icon>
            <template #title>系统设置</template>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="header">
          <div class="header-left">
            <div class="collapse-btn" @click="toggleSidebar">
              <el-icon :size="20">
                <Fold v-if="!sidebarCollapsed" />
                <Expand v-else />
              </el-icon>
            </div>
            <el-breadcrumb separator="/" class="breadcrumb">
              <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-for="(item, index) in breadcrumbs" :key="index">
                {{ item.meta.title }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <div class="action-item">
              <el-badge :value="pendingCount" :hidden="pendingCount === 0" :is-dot="pendingCount > 0" class="notification-badge" type="danger">
                <el-icon :size="20"><Bell /></el-icon>
              </el-badge>
            </div>
            <el-dropdown @command="handleCommand" trigger="click">
              <span class="user-dropdown">
                <el-avatar :size="32" :src="userInfo.avatar" icon="UserFilled" class="user-avatar" />
                <span class="username">{{ userInfo.realName || '管理员' }}</span>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu class="user-dropdown-menu">
                  <div class="dropdown-header">
                    <p class="name">{{ userInfo.realName || '管理员' }}</p>
                    <p class="role">超级管理员</p>
                  </div>
                  <el-dropdown-item command="profile" icon="User">个人中心</el-dropdown-item>
                  <el-dropdown-item command="settings" icon="Setting">账号设置</el-dropdown-item>
                  <el-dropdown-item command="logout" divided icon="SwitchButton" class="danger-item">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        <el-main class="main-content">
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/modules/app'
import { useUserStore } from '@/stores/modules/user'
import { getPendingList } from '@/api/admin/approval'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()
const hasLogo = ref(true)
const pendingCount = ref(0)

const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
const userInfo = computed(() => userStore.userInfo)
const activeMenu = computed(() => route.path)

const breadcrumbs = computed(() => {
  return route.matched.filter(item => item.meta && item.meta.title && item.meta.title !== '首页')
})

const toggleSidebar = () => {
  appStore.toggleSidebar()
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logoutAction()
  }
}

const fetchPendingCount = async () => {
  try {
    const res = await getPendingList({ current: 1, size: 1 })
    pendingCount.value = res.data?.total || 0
  } catch (error) {
    console.error('获取待办数量失败:', error)
  }
}

onMounted(() => {
  fetchPendingCount()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.admin-layout {
  height: 100vh;
  
  .el-container {
    height: 100%;
  }
  
  .sidebar {
    background-color: $admin-primary;
    background-image: linear-gradient(180deg, $admin-primary 0%, #162c52 100%);
    transition: width 0.3s cubic-bezier(0.2, 0, 0, 1);
    overflow: hidden;
    box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15);
    z-index: 10;
    
    .sidebar-logo {
      height: 64px;
      display: flex;
      align-items: center;
      padding: 0 20px;
      background-color: rgba(0, 0, 0, 0.1);
      overflow: hidden;
      
      .logo-wrapper {
        width: 32px;
        height: 32px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        
        .logo-img {
          width: 100%;
          height: 100%;
          object-fit: contain;
        }
      }
      
      .logo-text {
        margin-left: 12px;
        font-size: 18px;
        font-weight: 600;
        color: #fff;
        white-space: nowrap;
        letter-spacing: 1px;
        opacity: 1;
        transition: opacity 0.3s;
      }
    }
    
    .custom-menu {
      border-right: none;
      padding-top: 8px;
      
      :deep(.el-menu-item) {
        margin: 4px 12px;
        border-radius: 8px;
        height: 50px;
        line-height: 50px;
        
        &.is-active {
          background-color: $primary-color !important;
          box-shadow: 0 4px 12px rgba($primary-color, 0.3);
          font-weight: 500;
        }
        
        &:hover:not(.is-active) {
          background-color: rgba(255, 255, 255, 0.1) !important;
        }
        
        .el-icon {
          font-size: 18px;
        }
      }
      
      .menu-group-title {
        padding: 12px 24px 8px;
        font-size: 12px;
        color: rgba(255, 255, 255, 0.4);
        text-transform: uppercase;
        letter-spacing: 1px;
      }
    }
  }
  
  .header {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    background-color: #fff;
    box-shadow: 0 1px 4px rgba(0, 21, 41, 0.05);
    padding: 0 24px;
    z-index: 9;
    
    .header-left {
      display: flex;
      align-items: center;
      
      .collapse-btn {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 40px;
        height: 40px;
        border-radius: 8px;
        cursor: pointer;
        color: $text-regular;
        transition: all 0.3s;
        margin-right: 16px;
        
        &:hover {
          background-color: #f5f7fa;
          color: $primary-color;
        }
      }
      
      .breadcrumb {
        margin-left: 8px;
      }
    }
    
    .header-right {
      display: flex;
      align-items: center;
      gap: 16px;
      
      .action-item {
        width: 40px;
        height: 40px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        color: $text-regular;
        
        &:hover {
          background-color: #f5f7fa;
          color: $primary-color;
        }
      }
      
      .user-dropdown {
        display: flex;
        align-items: center;
        cursor: pointer;
        padding: 4px 8px;
        border-radius: 8px;
        transition: all 0.3s;
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        .user-avatar {
          border: 2px solid #fff;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        }
        
        .username {
          margin: 0 8px;
          color: $text-primary;
          font-weight: 500;
        }
        
        .el-icon {
          color: $text-secondary;
          font-size: 12px;
        }
      }
    }
  }
  
  .main-content {
    background-color: #f5f7fa;
    padding: 24px;
    overflow-y: auto;
    position: relative;
  }
}

.dropdown-header {
  padding: 12px 16px;
  border-bottom: 1px solid $border-lighter;
  margin-bottom: 4px;
  
  .name {
    font-weight: 600;
    color: $text-primary;
    font-size: 14px;
  }
  
  .role {
    font-size: 12px;
    color: $text-secondary;
    margin-top: 4px;
  }
}

.danger-item {
  color: $danger-color;
  
  &:hover {
    color: $danger-color;
    background-color: rgba($danger-color, 0.1);
  }
}

// 页面切换动画
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.4s cubic-bezier(0.2, 0, 0.2, 1);
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>
