<template>
  <div class="achievement-review">
    <div class="page-header">
      <h2>成果审核</h2>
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
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="achievementName" label="成果名称" />
        <el-table-column prop="achievementTypeText" label="类型" width="100" />
        <el-table-column prop="applicantName" label="完成人" width="100" />
        <el-table-column prop="publishDate" label="发表日期" width="120" />
        <el-table-column prop="journalOrPatent" label="期刊/专利号" width="150" />
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="公开状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isPublic ? 'success' : 'info'">
              {{ row.isPublic ? '已公开' : '未公开' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button 
              :type="row.isPublic ? 'warning' : 'success'" 
              link 
              @click="handleTogglePublic(row)"
            >
              {{ row.isPublic ? '取消公开' : '设为公开' }}
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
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
        <el-descriptions-item label="发表日期">{{ currentAchievement.publishDate }}</el-descriptions-item>
        <el-descriptions-item label="期刊/专利号">{{ currentAchievement.journalOrPatent }}</el-descriptions-item>
        <el-descriptions-item label="影响因子">{{ currentAchievement.impactFactor || '-' }}</el-descriptions-item>
        <el-descriptions-item label="分区">{{ currentAchievement.partitionLevel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentAchievement.status)">{{ currentAchievement.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="摘要" :span="2">{{ currentAchievement.summary }}</el-descriptions-item>
        <el-descriptions-item label="审核意见" :span="2" v-if="currentAchievement.reviewOpinion">
          {{ currentAchievement.reviewOpinion }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAchievementList, getAchievementDetail, deleteAchievement, adminTogglePublicStatus } from '@/api/admin/achievement'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const currentAchievement = ref({})

const searchForm = reactive({
  type: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const getStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return types[status] || 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAchievementList({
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
  searchForm.status = null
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

const handleTogglePublic = async (item) => {
  try {
    await adminTogglePublicStatus(item.id)
    item.isPublic = !item.isPublic
    ElMessage.success(item.isPublic ? '已设为公开' : '已取消公开')
  } catch (error) {
    console.error(error)
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该成果记录吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteAchievement(row.id)
    ElMessage.success('记录已删除')
    fetchData()
  } catch (error) {
    if (error === 'cancel') return
    console.error(error)
    ElMessage.error('删除记录失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.achievement-review {
  .page-header {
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
}
</style>
