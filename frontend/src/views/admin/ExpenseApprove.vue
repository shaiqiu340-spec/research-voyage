<template>
  <div class="expense-approve">
    <div class="page-header">
      <h2>经费审批记录</h2>
    </div>
    
    <div class="card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 150px">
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
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="projectName" label="项目名称" />
        <el-table-column prop="expenseItem" label="支出项" width="120" />
        <el-table-column prop="expenseAmount" label="金额" width="120">
          <template #default="{ row }">
            ¥{{ row.expenseAmount?.toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column prop="expenseDate" label="支出日期" width="120" />
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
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
    
    <el-dialog v-model="dialogVisible" title="支出详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请人">{{ currentExpense.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ currentExpense.projectName }}</el-descriptions-item>
        <el-descriptions-item label="支出项">{{ currentExpense.expenseItem }}</el-descriptions-item>
        <el-descriptions-item label="金额">¥{{ currentExpense.expenseAmount?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="支出日期">{{ currentExpense.expenseDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentExpense.status)">{{ currentExpense.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="说明" :span="2">{{ currentExpense.description }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2" v-if="currentExpense.approveOpinion">
          {{ currentExpense.approveOpinion }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExpenseList, getExpenseDetail, deleteExpense } from '@/api/admin/expense'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const currentExpense = ref({})

const searchForm = reactive({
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
    const res = await getExpenseList({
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
  searchForm.status = null
  fetchData()
}

const handleView = async (row) => {
  try {
    const res = await getExpenseDetail(row.id)
    currentExpense.value = res.data
    dialogVisible.value = true
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该经费申请记录吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteExpense(row.id)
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
.expense-approve {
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
