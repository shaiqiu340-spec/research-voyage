<template>
  <div class="pending-approvals">
    <div class="page-header">
      <h2>待办审批</h2>
    </div>

    <el-card class="table-card">
      <el-table :data="approvals" style="width: 100%" v-loading="loading">
        <el-table-column prop="approvalNo" label="审批编号" width="180" />
        <el-table-column prop="title" label="审批事项" min-width="200" />
        <el-table-column prop="applicantName" label="申请人" width="120" />
        <el-table-column prop="approvalType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.approvalType === 'PROJECT'" type="warning">项目立项</el-tag>
            <el-tag v-else-if="row.approvalType === 'EXPENSE'" type="success">经费支出</el-tag>
            <el-tag v-else-if="row.approvalType === 'ACHIEVEMENT'" type="info">成果审核</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleApprove(row)">同意</el-button>
            <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="approvalForm" label-width="100px">
        <el-form-item label="审批意见">
          <el-input
            v-model="approvalForm.opinion"
            type="textarea"
            :rows="4"
            placeholder="请输入审批意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApproval">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPendingList, approve, reject } from '@/api/admin/approval'

const loading = ref(false)
const approvals = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const currentApprovalId = ref(null)
const isApprove = ref(true)

const approvalForm = reactive({
  opinion: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getPendingList({
      current: currentPage.value,
      size: pageSize.value,
      status: 0
    })
    approvals.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleApprove = (row) => {
  currentApprovalId.value = row.id
  isApprove.value = true
  dialogTitle.value = '同意审批'
  approvalForm.opinion = '同意'
  dialogVisible.value = true
}

const handleReject = (row) => {
  currentApprovalId.value = row.id
  isApprove.value = false
  dialogTitle.value = '拒绝审批'
  approvalForm.opinion = '不同意'
  dialogVisible.value = true
}

const confirmApproval = async () => {
  try {
    if (isApprove.value) {
      await approve(currentApprovalId.value, { opinion: approvalForm.opinion })
      ElMessage.success('已同意')
    } else {
      await reject(currentApprovalId.value, { opinion: approvalForm.opinion })
      ElMessage.success('已拒绝')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.pending-approvals {
  padding: 20px;

  .page-header {
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
    }
  }

  .table-card {
    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
