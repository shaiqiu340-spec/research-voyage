<template>
  <div class="my-projects">
    <div class="page-header">
      <h2>我的项目</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新建项目申请
      </el-button>
    </div>
    
    <div class="card">
      <el-form :inline="true" :model="searchForm" class="search-form">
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
      
      <el-row :gutter="20">
        <el-col :span="12" v-for="project in tableData" :key="project.id">
          <div class="project-card">
            <div class="project-header">
              <h3>{{ project.projectName }}</h3>
              <el-tag :type="getStatusType(project.status)">{{ project.statusText }}</el-tag>
            </div>
            <div class="project-info">
              <p><span>项目编号：</span>{{ project.projectCode }}</p>
              <p><span>项目类型：</span>{{ project.projectType }}</p>
              <p><span>起止日期：</span>{{ project.startDate }} 至 {{ project.endDate }}</p>
            </div>
            <div class="project-budget">
              <span>经费：¥{{ project.budget?.toLocaleString() || 0 }}</span>
              <span>已使用：¥{{ project.usedBudget?.toLocaleString() || 0 }}</span>
            </div>
            <div class="project-progress">
              <span>进度：{{ project.progress }}%</span>
              <el-progress :percentage="project.progress" :show-text="false" />
            </div>
            <div class="project-actions">
              <el-button type="primary" size="small" @click="handleView(project)">查看详情</el-button>
              <el-button type="success" size="small" @click="handleApplyExpense(project)" v-if="project.status === 2">申请经费</el-button>
              <el-button type="warning" size="small" @click="handleUpdateProgress(project)" v-if="project.status === 2">更新进度</el-button>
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
    
    <el-dialog v-model="dialogVisible" title="项目详情" width="800px">
      <el-tabs>
        <el-tab-pane label="项目信息">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="项目编号">{{ currentProject.projectCode }}</el-descriptions-item>
            <el-descriptions-item label="项目名称">{{ currentProject.projectName }}</el-descriptions-item>
            <el-descriptions-item label="项目类型">{{ currentProject.projectType }}</el-descriptions-item>
            <el-descriptions-item label="项目状态">
              <el-tag :type="getStatusType(currentProject.status)">{{ currentProject.statusText }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="开始日期">{{ currentProject.startDate }}</el-descriptions-item>
            <el-descriptions-item label="结束日期">{{ currentProject.endDate }}</el-descriptions-item>
            <el-descriptions-item label="总预算">¥{{ currentProject.budget?.toLocaleString() }}</el-descriptions-item>
            <el-descriptions-item label="已使用">¥{{ currentProject.usedBudget?.toLocaleString() }}</el-descriptions-item>
            <el-descriptions-item label="项目进度" :span="2">
              <el-progress :percentage="currentProject.progress" />
            </el-descriptions-item>
            <el-descriptions-item label="项目描述" :span="2">{{ currentProject.description }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="项目成员">
          <div style="margin-bottom: 16px;">
            <el-button type="primary" size="small" @click="openAddMember">
              <el-icon><Plus /></el-icon>
              添加成员
            </el-button>
          </div>
          <el-table :data="memberList" style="width: 100%">
            <el-table-column prop="realName" label="姓名" width="120" />
            <el-table-column prop="studentNo" label="学号/工号" width="150" />
            <el-table-column prop="role" label="角色" width="120">
              <template #default="{ row }">
                <el-tag :type="row.role === 'LEADER' ? 'danger' : 'primary'">
                  {{ row.role === 'LEADER' ? '负责人' : '成员' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="major" label="专业" width="150" />
            <el-table-column prop="grade" label="年级" width="100" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column prop="phone" label="电话" width="150" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button 
                  type="danger" 
                  size="small" 
                  link 
                  @click="handleRemoveMember(row)"
                  v-if="row.role !== 'LEADER'"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
    
    <el-dialog v-model="progressDialogVisible" title="更新进度" width="400px">
      <el-form label-width="80px">
        <el-form-item label="当前进度">
          <el-slider v-model="progressValue" :min="0" :max="100" show-input />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="progressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProgress">确定</el-button>
      </template>
    </el-dialog>
    
    <MemberAddDialog 
      ref="memberAddDialogRef"
      :projectId="currentProject.id"
      @success="fetchMembers"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMyProjects, getProjectDetail, updateProgress } from '@/api/teacher/project'
import { getProjectMembers, addProjectMember, removeProjectMember } from '@/api/teacher/projectMember'
import MemberAddDialog from '@/components/business/MemberAddDialog.vue'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const progressDialogVisible = ref(false)
const currentProject = ref({})
const progressValue = ref(0)
const memberList = ref([])
const memberAddDialogRef = ref(null)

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
    0: 'info',
    1: 'warning',
    2: 'primary',
    3: 'success',
    4: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    0: '待立项',
    1: '立项中',
    2: '进行中',
    3: '已完成',
    4: '已终止'
  }
  return texts[status] || '未知'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyProjects({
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

const handleCreate = () => {
  ElMessage.info('请在快速申请中选择项目立项申请')
}

const handleView = async (row) => {
  try {
    const res = await getProjectDetail(row.id)
    currentProject.value = res.data
    dialogVisible.value = true
    // 获取成员列表
    if (currentProject.value.id) {
      fetchMembers()
    }
  } catch (error) {
    console.error(error)
  }
}

const fetchMembers = async () => {
  try {
    const res = await getProjectMembers(currentProject.value.id)
    memberList.value = res.data || []
  } catch (error) {
    const message = error?.response?.data?.message || error?.message || '获取成员列表失败'
    ElMessage.error(message)
    console.error(error)
  }
}

const openAddMember = () => {
  if (memberAddDialogRef.value) {
    memberAddDialogRef.value.open()
  }
}

const handleRemoveMember = async (member) => {
  try {
    console.log('删除成员:', member)
    await ElMessageBox.confirm(
      `确定要删除成员"${member.realName}"吗？`,
      '提示',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    console.log('成员 ID:', member.id)
    await removeProjectMember(member.id)
    ElMessage.success('成员已删除')
    fetchMembers()
  } catch (error) {
    if (error !== 'cancel') {
      const message = error?.response?.data?.message || error?.message || '删除失败'
      ElMessage.error(message)
      console.error(error)
    }
  }
}

const handleApplyExpense = (project) => {
  ElMessage.info('请在快速申请中选择经费支出申请')
}

const handleUpdateProgress = (project) => {
  currentProject.value = project
  progressValue.value = project.progress
  progressDialogVisible.value = true
}

const submitProgress = async () => {
  try {
    await updateProgress(currentProject.value.id, progressValue.value)
    ElMessage.success('进度更新成功')
    progressDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.my-projects {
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
  
  .project-card {
    background: #fafafa;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    .project-header {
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
    
    .project-info {
      p {
        margin: 8px 0;
        font-size: 14px;
        color: #606266;
        
        span {
          color: #909399;
        }
      }
    }
    
    .project-budget {
      display: flex;
      justify-content: space-between;
      margin: 12px 0;
      font-size: 14px;
      color: #606266;
    }
    
    .project-progress {
      margin: 12px 0;
      
      span {
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
        display: block;
      }
    }
    
    .project-actions {
      display: flex;
      gap: 8px;
      margin-top: 16px;
    }
  }
}
</style>
