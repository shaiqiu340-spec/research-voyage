<template>
  <div class="my-applications">
    <div class="page-header">
      <h2>我的申请</h2>
    </div>
    
    <div class="card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="全部" clearable style="width: 120px">
            <el-option label="项目立项" value="PROJECT" />
            <el-option label="经费支出" value="EXPENSE" />
            <el-option label="成果审核" value="ACHIEVEMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="approvalTypeText" label="申请类型" width="100" />
        <el-table-column prop="title" label="申请内容" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            {{ row.amount ? '¥' + row.amount.toLocaleString() : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="warning" link @click="handleWithdraw(row)" v-if="row.status === 0">撤回</el-button>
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
    
    <el-dialog v-model="dialogVisible" title="申请详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请类型">{{ currentApplication.approvalTypeText }}</el-descriptions-item>
        <el-descriptions-item label="申请编号">{{ currentApplication.approvalNo }}</el-descriptions-item>
        <el-descriptions-item label="申请内容" :span="2">{{ currentApplication.title }}</el-descriptions-item>
        <el-descriptions-item label="详细说明" :span="2">{{ currentApplication.content }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentApplication.createTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentApplication.status)">{{ currentApplication.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2" v-if="currentApplication.approveOpinion">
          {{ currentApplication.approveOpinion }}
        </el-descriptions-item>
      </el-descriptions>
      
      <div v-if="currentApplication.status === 0" style="margin-top: 20px; text-align: right;">
        <el-button type="warning" @click="handleWithdraw(currentApplication)">撤回申请</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyApplications, getApplicationDetail, withdrawApplication } from '@/api/teacher/application'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const currentApplication = ref({})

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
    const res = await getMyApplications({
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
    const res = await getApplicationDetail(row.id)
    currentApplication.value = res.data
    dialogVisible.value = true
  } catch (error) {
    console.error(error)
  }
}

const handleWithdraw = (row) => {
  ElMessageBox.confirm('确定要撤回该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await withdrawApplication(row.id)
      ElMessage.success('撤回成功')
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      console.error(error)
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.my-applications {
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
