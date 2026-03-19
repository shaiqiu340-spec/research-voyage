<template>
  <div class="achievement-bulletin">
    <div class="page-header">
      <h2>成果公告栏</h2>
    </div>
    
    <div class="card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="全部" clearable style="width: 120px">
            <el-option label="论文" value="PAPER" />
            <el-option label="专利" value="PATENT" />
            <el-option label="软件著作权" value="SOFTWARE" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="成果名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-row :gutter="20">
        <el-col :span="12" v-for="item in tableData" :key="item.id">
          <div class="achievement-card">
            <div class="achievement-header">
              <div class="achievement-icon">
                <el-icon :size="32" :color="getTypeColor(item.achievementType)">
                  <component :is="getTypeIcon(item.achievementType)" />
                </el-icon>
              </div>
              <div class="achievement-info">
                <h3>{{ item.achievementName }}</h3>
                <p>{{ item.achievementTypeText }} | {{ item.publishDate }} | {{ item.applicantName }}</p>
              </div>
            </div>
            <div class="achievement-detail">
              <p v-if="item.journalOrPatent"><span>期刊/专利号：</span>{{ item.journalOrPatent }}</p>
              <p v-if="item.impactFactor"><span>影响因子：</span>{{ item.impactFactor }}</p>
              <p v-if="item.partitionLevel"><span>分区：</span>{{ item.partitionLevel }}</p>
              <p v-if="item.attachment">
                <span>附件：</span>
                <el-link type="primary" @click="handleDownload(item)">下载附件</el-link>
              </p>
            </div>
            <div class="achievement-actions">
              <el-button type="primary" size="small" @click="handleView(item)">查看详情</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
      
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </div>
    
    <el-dialog v-model="dialogVisible" title="成果详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="成果名称" :span="2">{{ currentAchievement.achievementName }}</el-descriptions-item>
        <el-descriptions-item label="成果类型">{{ currentAchievement.achievementTypeText }}</el-descriptions-item>
        <el-descriptions-item label="完成人">{{ currentAchievement.author }}</el-descriptions-item>
        <el-descriptions-item label="提交人">{{ currentAchievement.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="发表日期">{{ currentAchievement.publishDate }}</el-descriptions-item>
        <el-descriptions-item label="期刊/专利号">{{ currentAchievement.journalOrPatent }}</el-descriptions-item>
        <el-descriptions-item label="影响因子">{{ currentAchievement.impactFactor || '-' }}</el-descriptions-item>
        <el-descriptions-item label="分区">{{ currentAchievement.partitionLevel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="摘要" :span="2">{{ currentAchievement.summary }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPublicAchievements, getAchievementDetail } from '@/api/teacher/achievement'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const currentAchievement = ref({})

const searchForm = reactive({
  type: '',
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const getTypeIcon = (type) => {
  const icons = {
    PAPER: 'Document',
    PATENT: 'Medal',
    SOFTWARE: 'Monitor'
  }
  return icons[type] || 'Document'
}

const getTypeColor = (type) => {
  const colors = {
    PAPER: '#409EFF',
    PATENT: '#E6A23C',
    SOFTWARE: '#67C23A'
  }
  return colors[type] || '#909399'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getPublicAchievements({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.type = ''
  searchForm.keyword = ''
  fetchData()
}

const handleView = async (row) => {
  try {
    const res = await getAchievementDetail(row.id)
    currentAchievement.value = res.data
    dialogVisible.value = true
  } catch (error) {
    console.error(error)
  }
}

const handleDownload = async (item) => {
  try {
    const res = await request({
      url: `/teacher/achievements/${item.id}/attachment`,
      method: 'get',
      responseType: 'blob'
    })
    const blob = new Blob([res])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', item.attachment)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error(error)
    ElMessage.error('下载失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.achievement-bulletin {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h2 {
      font-size: 20px;
      font-weight: 500;
      color: #303133;
    }
  }
  
  .card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
  }
  
  .search-form {
    margin-bottom: 20px;
  }
  
  .achievement-card {
    background: #fafafa;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    .achievement-header {
      display: flex;
      align-items: center;
      margin-bottom: 16px;
      
      .achievement-icon {
        width: 48px;
        height: 48px;
        background: #fff;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
      }
      
      .achievement-info {
        flex: 1;
        
        h3 {
          font-size: 16px;
          font-weight: 500;
          color: #303133;
          margin: 0 0 4px 0;
        }
        
        p {
          font-size: 12px;
          color: #909399;
          margin: 0;
        }
      }
    }
    
    .achievement-detail {
      margin-bottom: 16px;
      
      p {
        margin: 4px 0;
        font-size: 14px;
        color: #606266;
        
        span {
          color: #909399;
        }
      }
    }
    
    .achievement-actions {
      display: flex;
      gap: 8px;
      justify-content: flex-end;
    }
  }
}
</style>
