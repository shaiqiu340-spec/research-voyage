<template>
  <div class="project-manage">
    <div class="page-header">
      <h2>项目管理</h2>
    </div>
    
    <div class="card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.keyword" placeholder="项目名称/编号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="待立项" :value="0" />
            <el-option label="立项中" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已终止" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="projectCode" label="项目编号" width="150" />
        <el-table-column prop="projectName" label="项目名称" />
        <el-table-column prop="leaderName" label="负责人" width="100" />
        <el-table-column prop="projectType" label="类型" width="100" />
        <el-table-column prop="progress" label="进度" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :status="row.progress >= 100 ? 'success' : ''" />
          </template>
        </el-table-column>
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="budget" label="预算" width="120">
          <template #default="{ row }">
            ¥{{ row.budget?.toLocaleString() || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="danger" link @click="handleTerminate(row)" v-if="row.status === 2">终止</el-button>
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
    
    <el-dialog v-model="dialogVisible" title="项目详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目编号">{{ currentProject.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ currentProject.projectName }}</el-descriptions-item>
        <el-descriptions-item label="项目负责人">{{ currentProject.leaderName }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ currentProject.projectType }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ currentProject.startDate }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ currentProject.endDate }}</el-descriptions-item>
        <el-descriptions-item label="总预算">¥{{ currentProject.budget?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="已使用">¥{{ currentProject.usedBudget?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="项目状态">
          <el-tag :type="getStatusType(currentProject.status)">{{ currentProject.statusText }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="项目进度">
          <el-progress :percentage="currentProject.progress" />
        </el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="2">{{ currentProject.description }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProjectList, getProjectDetail, terminateProject, deleteProject } from '@/api/admin/project'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const currentProject = ref({})

const searchForm = reactive({
  keyword: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const getStatusType = (status) => {
  const types = {
    0: 'info',
    1: 'warning',
    2: 'primary',
    3: 'success',
    4: 'danger'
  }
  return types[status] || 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getProjectList({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error(error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.status = null
  fetchData()
}

const handleView = async (row) => {
  try {
    const res = await getProjectDetail(row.id)
    currentProject.value = res.data
    dialogVisible.value = true
  } catch (error) {
    console.error(error)
    ElMessage.error('加载项目详情失败')
  }
}

const handleTerminate = (row) => {
  ElMessageBox.confirm('确定要终止该项目吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await terminateProject(row.id)
      ElMessage.success('项目已终止')
      fetchData()
    } catch (error) {
      console.error(error)
      ElMessage.error('终止项目失败')
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该项目吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteProject(row.id)
    ElMessage.success('项目已删除')
    fetchData()
  } catch (error) {
    if (error === 'cancel') return // 用户取消操作
    console.error(error)
    ElMessage.error('删除项目失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.project-manage {
  padding: 20px;

  .page-header {
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
    }
  }

  .card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
  }
}
</style>
