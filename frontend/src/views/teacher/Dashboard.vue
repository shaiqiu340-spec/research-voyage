<template>
  <div class="teacher-dashboard">
    <div class="welcome-section">
      <h2>欢迎回来，{{ userInfo.realName || '老师' }}！</h2>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-card__left">
            <div class="stat-value">{{ stat.projectCount || 0 }}</div>
            <div class="stat-label">我的项目</div>
          </div>
          <div class="stat-card__right">
            <el-icon :size="48" color="#56ab2f"><Folder /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-card__left">
            <div class="stat-value">{{ stat.pendingCount || 0 }}</div>
            <div class="stat-label">待审批</div>
          </div>
          <div class="stat-card__right">
            <el-icon :size="48" color="#E6A23C"><Clock /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-card__left">
            <div class="stat-value">{{ formatMoney(stat.totalBudget - stat.usedBudget) }}</div>
            <div class="stat-label">经费余额</div>
          </div>
          <div class="stat-card__right">
            <el-icon :size="48" color="#67C23A"><Wallet /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-card__left">
            <div class="stat-value">{{ stat.achievementCount || 0 }}</div>
            <div class="stat-label">我的成果</div>
          </div>
          <div class="stat-card__right">
            <el-icon :size="48" color="#F56C6C"><Trophy /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <div class="card">
          <h3 class="card-title">我的项目进度</h3>
          <div v-if="projects.length === 0" class="empty-text">暂无项目</div>
          <div v-for="project in projects" :key="project.id" class="project-item">
            <div class="project-info">
              <span class="project-name">{{ project.projectName }}</span>
              <span class="project-progress">{{ project.progress }}%</span>
            </div>
            <el-progress :percentage="project.progress" :status="project.progress >= 100 ? 'success' : ''" />
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card">
          <h3 class="card-title">待审批事项</h3>
          <div v-if="pendingApprovals.length === 0" class="empty-text">暂无待审批事项</div>
          <div v-for="item in pendingApprovals" :key="item.id" class="approval-item">
            <el-icon><Bell /></el-icon>
            <span class="approval-title">{{ item.title }}</span>
            <el-tag size="small" type="warning">待审批</el-tag>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <div class="card">
          <h3 class="card-title">我的申请记录</h3>
          <el-table :data="recentApplications" style="width: 100%">
            <el-table-column prop="title" label="申请内容" />
            <el-table-column prop="approvalTypeText" label="类型" width="100" />
            <el-table-column prop="statusText" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="提交时间" width="180" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/modules/user'
import { getDashboardStat, getMyProjects } from '@/api/teacher/project'
import { getMyApplications } from '@/api/teacher/application'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const stat = ref({})
const projects = ref([])
const pendingApprovals = ref([])
const recentApplications = ref([])

const formatMoney = (value) => {
  if (!value) return '¥0'
  return '¥' + Number(value).toLocaleString()
}

const getStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return types[status] || 'info'
}

const fetchStat = async () => {
  try {
    const res = await getDashboardStat()
    stat.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const fetchProjects = async () => {
  try {
    const res = await getMyProjects({ current: 1, size: 5 })
    projects.value = res.data.records || []
  } catch (error) {
    console.error(error)
  }
}

const fetchApplications = async () => {
  try {
    const res = await getMyApplications({ current: 1, size: 5 })
    recentApplications.value = res.data.records || []
    pendingApprovals.value = recentApplications.value.filter(item => item.status === 0)
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchStat()
  fetchProjects()
  fetchApplications()
})
</script>

<style lang="scss" scoped>
.teacher-dashboard {
  .welcome-section {
    margin-bottom: 20px;
    
    h2 {
      font-size: 20px;
      font-weight: 500;
      color: #303133;
    }
  }
  
  .stat-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    
    &__left {
      .stat-value {
        font-size: 28px;
        font-weight: 600;
        color: #303133;
      }
      
      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 8px;
      }
    }
  }
  
  .card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    
    .card-title {
      font-size: 16px;
      font-weight: 500;
      color: #303133;
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 1px solid #EBEEF5;
    }
    
    .empty-text {
      text-align: center;
      color: #909399;
      padding: 20px 0;
    }
    
    .project-item {
      margin-bottom: 16px;
      
      .project-info {
        display: flex;
        justify-content: space-between;
        margin-bottom: 8px;
        
        .project-name {
          font-size: 14px;
          color: #606266;
        }
        
        .project-progress {
          font-size: 14px;
          color: #909399;
        }
      }
    }
    
    .approval-item {
      display: flex;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #EBEEF5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .el-icon {
        margin-right: 12px;
        color: #E6A23C;
      }
      
      .approval-title {
        flex: 1;
        font-size: 14px;
        color: #606266;
      }
    }
  }
}
</style>
