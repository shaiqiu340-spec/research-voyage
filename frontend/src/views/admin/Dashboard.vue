<template>
  <div class="admin-dashboard">
    <div class="welcome-banner">
      <div class="welcome-text">
        <h2>欢迎回来，{{ userStore.userInfo.realName || '管理员' }}</h2>
        <p>今天是 {{ currentDate }}，祝您工作愉快！</p>
      </div>
      <img src="@/assets/images/logo.png" alt="Welcome" class="welcome-img" style="opacity: 0.1; width: 120px;" />
    </div>

    <el-row :gutter="24">
      <el-col :span="6" :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-card__left">
            <div class="stat-value">{{ stat.pendingCount || 0 }}</div>
            <div class="stat-label">待审批申请</div>
          </div>
          <div class="stat-card__right pending-icon-bg">
            <el-icon><Document /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6" :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-card__left">
            <div class="stat-value">{{ stat.projectCount || 0 }}</div>
            <div class="stat-label">在研项目</div>
          </div>
          <div class="stat-card__right project-icon-bg">
            <el-icon><Folder /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6" :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-card__left">
            <div class="stat-value">{{ stat.userCount || 0 }}</div>
            <div class="stat-label">注册用户</div>
          </div>
          <div class="stat-card__right user-icon-bg">
            <el-icon><User /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6" :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-card__left">
            <div class="stat-value">{{ formatMoney(stat.totalBudget) }}</div>
            <div class="stat-label">累计经费</div>
          </div>
          <div class="stat-card__right money-icon-bg">
            <el-icon><Wallet /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="24" style="margin-top: 24px;">
      <el-col :span="12" :xs="24">
        <div class="card">
          <div class="card__header">
            <span class="title">最近审批动态</span>
            <el-button link type="primary" @click="$router.push('/admin/pending-approvals')">
              查看全部 <el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
          </div>
          <el-table :data="recentApprovals" style="width: 100%" :header-cell-style="{ background: '#f5f7fa' }">
            <el-table-column prop="applicantName" label="申请人" width="100">
              <template #default="{ row }">
                <div class="user-info">
                  <el-avatar :size="24" :src="row.applicantAvatar" icon="UserFilled" />
                  <span class="name">{{ row.applicantName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="申请事项" min-width="150" show-overflow-tooltip />
            <el-table-column prop="approvalTypeText" label="类型" width="80">
              <template #default="{ row }">
                <el-tag effect="light" size="small">{{ row.approvalTypeText }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="statusText" label="状态" width="80">
              <template #default="{ row }">
                <div class="status-indicator" :class="getStatusClass(row.status)">
                  <span class="dot"></span>
                  <span>{{ row.statusText }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="提交时间" width="140" />
          </el-table>
        </div>
      </el-col>
      <el-col :span="6" :xs="24">
        <div class="card h-full">
          <div class="card__header">
            <span class="title">审批结果分布</span>
          </div>
          <div class="chart-container">
            <div ref="chartRef" style="height: 300px; width: 100%;"></div>
          </div>
        </div>
      </el-col>
      <el-col :span="6" :xs="24">
        <div class="card h-full">
          <div class="card__header">
            <span class="title">成果类型分布</span>
          </div>
          <div class="chart-container">
            <div ref="achievementChartRef" style="height: 300px; width: 100%;"></div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getDashboardStat } from '@/api/admin/project'
import { getPendingList } from '@/api/admin/approval'
import { useUserStore } from '@/stores/modules/user'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const userStore = useUserStore()
const stat = ref({})
const recentApprovals = ref([])
const chartRef = ref(null)
const achievementChartRef = ref(null)

const currentDate = computed(() => {
  return dayjs().format('YYYY年MM月DD日')
})

const formatMoney = (value) => {
  if (!value && value !== 0) return '¥0'
  if (value >= 10000) {
    return '¥' + (value / 10000).toFixed(1) + '万'
  }
  return '¥' + Number(value).toLocaleString()
}

const getStatusClass = (status) => {
  const map = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return map[status] || 'info'
}

const fetchStat = async () => {
  try {
    const res = await getDashboardStat()
    stat.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const fetchRecentApprovals = async () => {
  try {
    const res = await getPendingList({ current: 1, size: 5 })
    recentApprovals.value = res.data.records || []
  } catch (error) {
    console.error(error)
  }
}

const initChart = () => {
  if (!chartRef.value) return
  
  const chart = echarts.init(chartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: '5%',
      left: 'center',
      icon: 'circle'
    },
    color: ['#67C23A', '#F56C6C', '#E6A23C'],
    series: [
      {
        name: '审批统计',
        type: 'pie',
        radius: ['50%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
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
          },
          scale: true,
          scaleSize: 10
        },
        labelLine: {
          show: false
        },
        data: [
          { value: stat.value.approvedCount || 0, name: '已通过' },
          { value: stat.value.rejectedCount || 0, name: '已拒绝' },
          { value: stat.value.pendingCount || 0, name: '待审批' }
        ]
      }
    ]
  }
  
  chart.setOption(option)
  
  window.addEventListener('resize', () => {
    chart.resize()
  })
}

const initAchievementChart = () => {
  if (!achievementChartRef.value) return
  
  const chart = echarts.init(achievementChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: '5%',
      left: 'center',
      icon: 'circle'
    },
    color: ['#409EFF', '#E6A23C', '#67C23A'],
    series: [
      {
        name: '成果分布',
        type: 'pie',
        radius: ['50%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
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
          },
          scale: true,
          scaleSize: 10
        },
        labelLine: {
          show: false
        },
        data: [
          { value: stat.value.achievementPaperCount || 0, name: '论文' },
          { value: stat.value.achievementPatentCount || 0, name: '专利' },
          { value: stat.value.achievementSoftwareCount || 0, name: '软著' }
        ]
      }
    ]
  }
  
  chart.setOption(option)
  
  window.addEventListener('resize', () => {
    chart.resize()
  })
}

onMounted(() => {
  fetchStat().then(() => {
    setTimeout(() => {
      initChart()
      initAchievementChart()
    }, 100)
  })
  fetchRecentApprovals()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.admin-dashboard {
  .welcome-banner {
    background: linear-gradient(135deg, #fff 0%, #f0f7ff 100%);
    padding: 24px 32px;
    border-radius: 12px;
    margin-bottom: 24px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: $shadow-sm;
    
    .welcome-text {
      h2 {
        font-size: 24px;
        color: $text-primary;
        margin-bottom: 8px;
        font-weight: 600;
      }
      p {
        color: $text-secondary;
      }
    }
  }

  .stat-card {
    &__right {
      color: #fff;
      font-size: 24px;
      
      &.pending-icon-bg {
        background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
        color: #fff;
      }
      
      &.project-icon-bg {
        background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
        color: #fff;
      }
      
      &.user-icon-bg {
        background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
        color: #fff;
      }
      
      &.money-icon-bg {
        background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 99%, #fecfef 100%);
        color: #fff;
      }
    }
  }
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .name {
      font-weight: 500;
    }
  }
  
  .status-indicator {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    
    .dot {
      width: 6px;
      height: 6px;
      border-radius: 50%;
    }
    
    &.warning {
      color: $warning-color;
      .dot { background-color: $warning-color; }
    }
    
    &.success {
      color: $success-color;
      .dot { background-color: $success-color; }
    }
    
    &.danger {
      color: $danger-color;
      .dot { background-color: $danger-color; }
    }
    
    &.info {
      color: $info-color;
      .dot { background-color: $info-color; }
    }
  }
  
  .h-full {
    height: 100%;
  }
  
  .chart-container {
    display: flex;
    align-items: center;
    justify-content: center;
  }
}
</style>
