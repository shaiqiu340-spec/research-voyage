<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
    <el-form-item label="项目名称" prop="projectName">
      <el-input v-model="form.projectName" placeholder="请输入项目名称" />
    </el-form-item>
    <el-form-item label="项目类型" prop="projectType">
      <el-select v-model="form.projectType" placeholder="请选择项目类型">
        <el-option label="国家级" value="国家级" />
        <el-option label="省部级" value="省部级" />
        <el-option label="市厅级" value="市厅级" />
        <el-option label="校级" value="校级" />
      </el-select>
    </el-form-item>
    <el-form-item label="起止日期" prop="dateRange">
      <el-date-picker
        v-model="form.dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
      />
    </el-form-item>
    <el-form-item label="预算金额" prop="budget">
      <el-input-number v-model="form.budget" :min="0" :precision="2" />
      <span style="margin-left: 8px;">元</span>
    </el-form-item>
    <el-form-item label="项目描述" prop="description">
      <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入项目描述" />
    </el-form-item>
    <el-form-item>
      <el-button @click="$emit('cancel')">取消</el-button>
      <el-button type="primary" @click="handleSubmit">提交申请</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { submitProjectApproval } from '@/api/teacher/application'

const emit = defineEmits(['success', 'cancel'])

const formRef = ref(null)

const form = reactive({
  projectName: '',
  projectType: '',
  dateRange: [],
  budget: 0,
  description: ''
})

const rules = {
  projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  projectType: [{ required: true, message: '请选择项目类型', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择起止日期', trigger: 'change' }],
  budget: [{ required: true, message: '请输入预算金额', trigger: 'blur' }]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await submitProjectApproval({
          projectName: form.projectName,
          projectType: form.projectType,
          startDate: form.dateRange[0],
          endDate: form.dateRange[1],
          budget: form.budget,
          description: form.description
        })
        ElMessage.success('立项申请已提交，等待管理员审批')
        emit('success')
      } catch (error) {
        console.error(error)
      }
    }
  })
}
</script>
