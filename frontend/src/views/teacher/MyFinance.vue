<template>
  <div class="my-finance">
    <div class="page-header">
      <h2>我的经费</h2>
    </div>
    
    <div class="stat-cards">
      <el-row :gutter="20">
        <el-col :span="8">
          <div class="stat-card">
            <div class="stat-value">{{ formatMoney(totalBudget) }}</div>
            <div class="stat-label">总预算</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-card used">
            <div class="stat-value">{{ formatMoney(usedBudget) }}</div>
            <div class="stat-label">已使用</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-card remaining">
            <div class="stat-value">{{ formatMoney(totalBudget - usedBudget) }}</div>
            <div class="stat-label">可用余额</div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <div class="card">
      <div class="card-header">
        <h3>支出记录</h3>
        <el-button type="primary" @click="handleApply">申请支出</el-button>
      </div>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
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
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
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
        <el-descriptions-item label="项目名称">{{ currentExpense.projectName }}</el-descriptions-item>
        <el-descriptions-item label="支出项">{{ currentExpense.expenseItem }}</el-descriptions-item>
        <el-descriptions-item label="金额">¥{{ currentExpense.expenseAmount?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="支出日期">{{ currentExpense.expenseDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentExpense.status)">{{ currentExpense.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentExpense.createTime }}</el-descriptions-item>
        <el-descriptions-item label="说明" :span="2">{{ currentExpense.description }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2" v-if="currentExpense.approveOpinion">
          {{ currentExpense.approveOpinion }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyExpenses, getExpenseDetail } from '@/api/teacher/expense'
import { getMyProjects } from '@/api/teacher/project'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const currentExpense = ref({})
const totalBudget = ref(0)
const usedBudget = ref(0)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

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

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyExpenses({
      current: pagination.current,
      size: pagination.size
    })
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchBudget = async () => {
  try {
    const res = await getMyProjects({ current: 1, size: 100 })
    const projects = res.data.records || []
    totalBudget.value = projects.reduce((sum, p) => sum + (p.budget || 0), 0)
    usedBudget.value = projects.reduce((sum, p) => sum + (p.usedBudget || 0), 0)
  } catch (error) {
    console.error(error)
  }
}

const handleApply = () => {
  ElMessage.info('请在快速申请中选择经费支出申请')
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

onMounted(() => {
  fetchData()
  fetchBudget()
})
</script>

<style lang="scss" scoped>
.my-finance {
  .page-header {
    margin-bottom: 20px;
    
    h2 {
      font-size: 20px;
      font-weight: 500;
      color: #303133;
    }
  }
  
  .stat-cards {
    margin-bottom: 20px;
    
    .stat-card {
      background: #fff;
      border-radius: 8px;
      padding: 30px;
      text-align: center;
      
      .stat-value {
        font-size: 32px;
        font-weight: 600;
        color: #303133;
      }
      
      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 8px;
      }
      
      &.used {
        background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
      }
      
      &.remaining {
        background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
        
        .stat-value, .stat-label {
          color: #fff;
        }
      }
    }
  }
  
  .card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      h3 {
        font-size: 16px;
        font-weight: 500;
        color: #303133;
        margin: 0;
      }
    }
  }
}
</style>
