<template>
  <div class="login-container" :class="loginRole">
    <!-- 背景装饰 -->
    <div class="bg-shape shape-1"></div>
    <div class="bg-shape shape-2"></div>
    
    <div class="login-box">
      <div class="login-header">
        <div class="logo-wrapper">
          <img src="@/assets/images/logo.png" alt="Logo" class="logo-img" v-if="hasLogo" />
          <el-icon v-else :size="40" color="#409EFF"><Platform /></el-icon>
        </div>
        <h1>科研管理平台</h1>
        <p>Research Management System</p>
      </div>
      
      <div class="login-tabs">
        <div 
          class="tab-item" 
          :class="{ active: loginRole === 'admin' }"
          @click="loginRole = 'admin'"
        >
          管理员登录
        </div>
        <div 
          class="tab-item" 
          :class="{ active: loginRole === 'teacher' }"
          @click="loginRole = 'teacher'"
        >
          教师登录
        </div>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            size="large"
            prefix-icon="User"
            class="custom-input"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            prefix-icon="Lock"
            show-password
            class="custom-input"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <p class="tips-title">测试账号</p>
        <div class="tips-content">
          <span class="tag admin">管理员: admin / admin123</span>
          <span class="tag teacher">教师: teacher1 / teacher123</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)
const loginRole = ref('admin')
const hasLogo = ref(true) // 假设有logo图片，如果没有可以改为false显示图标

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.loginAction({
          ...loginForm,
          role: loginRole.value
        })
      } catch (error) {
        console.error('登录失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background-color: #f0f2f5;
  transition: all 0.5s ease;
  
  &.admin {
    background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
    
    .login-btn {
      background: linear-gradient(90deg, #1e3c72, #2a5298);
      border: none;
      
      &:hover {
        opacity: 0.9;
      }
    }
  }
  
  &.teacher {
    background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
    
    .login-btn {
      background: linear-gradient(90deg, #56ab2f, #a8e063);
      border: none;
      
      &:hover {
        opacity: 0.9;
      }
    }
  }
  
  // 背景装饰
  .bg-shape {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    z-index: 0;
    opacity: 0.6;
  }
  
  .shape-1 {
    width: 300px;
    height: 300px;
    background: rgba(255, 255, 255, 0.3);
    top: -50px;
    left: -50px;
  }
  
  .shape-2 {
    width: 400px;
    height: 400px;
    background: rgba(255, 255, 255, 0.2);
    bottom: -100px;
    right: -100px;
  }
}

.login-box {
  width: 420px;
  padding: 48px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  z-index: 1;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.2);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
  
  .logo-wrapper {
    margin-bottom: 16px;
    .logo-img {
      height: 48px;
    }
  }
  
  h1 {
    font-size: 26px;
    color: $text-primary;
    margin-bottom: 8px;
    font-weight: 600;
    letter-spacing: 1px;
  }
  
  p {
    font-size: 14px;
    color: $text-secondary;
    letter-spacing: 0.5px;
  }
}

.login-tabs {
  display: flex;
  margin-bottom: 28px;
  background: #f5f7fa;
  padding: 4px;
  border-radius: 8px;
  
  .tab-item {
    flex: 1;
    text-align: center;
    padding: 10px;
    font-size: 14px;
    color: $text-regular;
    cursor: pointer;
    border-radius: 6px;
    transition: all 0.3s;
    font-weight: 500;
    
    &.active {
      background: #fff;
      color: $primary-color;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      
      .login-container.admin & {
        color: #1e3c72;
      }
      
      .login-container.teacher & {
        color: #56ab2f;
      }
    }
  }
}

.login-form {
  .custom-input {
    :deep(.el-input__wrapper) {
      box-shadow: none;
      border: 1px solid #dcdfe6;
      border-radius: 8px;
      transition: all 0.3s;
      padding: 4px 11px;
      
      &:hover {
        border-color: #c0c4cc;
      }
      
      &.is-focus {
        border-color: $primary-color;
        box-shadow: 0 0 0 1px $primary-color inset;
      }
    }
  }
  
  .login-btn {
    width: 100%;
    margin-top: 12px;
    height: 44px;
    font-size: 16px;
    font-weight: 500;
    border-radius: 8px;
    letter-spacing: 2px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    transition: all 0.3s;
    
    &:active {
      transform: scale(0.98);
    }
  }
}

.login-footer {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #EBEEF5;
  text-align: center;
  
  .tips-title {
    color: $text-secondary;
    font-size: 12px;
    margin-bottom: 12px;
  }
  
  .tips-content {
    display: flex;
    flex-direction: column;
    gap: 8px;
    align-items: center;
    
    .tag {
      display: inline-block;
      padding: 4px 12px;
      border-radius: 4px;
      font-size: 12px;
      background: #f0f2f5;
      color: $text-regular;
      font-family: monospace;
      
      &.admin {
        background: rgba(30, 60, 114, 0.1);
        color: #1e3c72;
      }
      
      &.teacher {
        background: rgba(86, 171, 47, 0.1);
        color: #56ab2f;
      }
    }
  }
}
</style>
