<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
    <el-form-item label="选择项目" prop="projectId">
      <el-select v-model="form.projectId" placeholder="请选择项目" style="width: 100%">
        <el-option
          v-for="project in projects"
          :key="project.id"
          :label="project.projectName"
          :value="project.id"
        />
      </el-select>
    </el-form-item>
    <el-form-item label="支出项" prop="expenseItem">
      <el-select v-model="form.expenseItem" placeholder="请选择支出项">
        <el-option label="设备费" value="设备费" />
        <el-option label="材料费" value="材料费" />
        <el-option label="差旅费" value="差旅费" />
        <el-option label="会议费" value="会议费" />
        <el-option label="其他费用" value="其他费用" />
      </el-select>
    </el-form-item>
    <el-form-item label="支出金额" prop="expenseAmount">
      <el-input-number v-model="form.expenseAmount" :min="0" :precision="2" />
      <span style="margin-left: 8px;">元</span>
    </el-form-item>
    <el-form-item label="支出日期" prop="expenseDate">
      <el-date-picker v-model="form.expenseDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
    </el-form-item>
    <el-form-item label="说明" prop="description">
      <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入支出说明" />
    </el-form-item>
    <el-form-item>
      <el-button @click="$emit('cancel')">取消</el-button>
      <el-button type="primary" @click="handleSubmit">提交申请</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { applyExpense } from '@/api/teacher/expense'
import { getMyProjects } from '@/api/teacher/project'

const emit = defineEmits(['success', 'cancel'])

const formRef = ref(null)
const projects = ref([])

const form = reactive({
  projectId: null,
  expenseItem: '',
  expenseAmount: 0,
  expenseDate: '',
  description: ''
})

const rules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  expenseItem: [{ required: true, message: '请选择支出项', trigger: 'change' }],
  expenseAmount: [{ required: true, message: '请输入支出金额', trigger: 'blur' }],
  expenseDate: [{ required: true, message: '请选择支出日期', trigger: 'change' }]
}

const fetchProjects = async () => {
  try {
    const res = await getMyProjects({ current: 1, size: 100 })
    projects.value = res.data.records || []
  } catch (error) {
    console.error(error)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await applyExpense(form)
        ElMessage.success('申请已提交')
        emit('success')
      } catch (error) {
        console.error(error)
      }
    }
  })
}

onMounted(() => {
  fetchProjects()
})
</script>
