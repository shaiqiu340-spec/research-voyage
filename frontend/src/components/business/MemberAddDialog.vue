<template>
  <el-dialog v-model="dialogVisible" title="添加项目成员" width="500px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="学生学号" prop="studentNo">
        <el-input 
          v-model="form.studentNo" 
          placeholder="请输入学生学号（如：S2024001）" 
          clearable
        />
      </el-form-item>
      <el-form-item label="角色">
        <el-tag type="primary">普通成员</el-tag>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { addProjectMember } from '@/api/teacher/projectMember'

const props = defineProps({
  projectId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['success', 'cancel'])

const dialogVisible = ref(false)
const loading = ref(false)
const formRef = ref(null)

const form = reactive({
  studentNo: ''
})

const rules = {
  studentNo: [{ required: true, message: '请输入学生学号', trigger: 'blur' }]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await addProjectMember(props.projectId, form.studentNo)
        ElMessage.success('添加成功')
        dialogVisible.value = false
        emit('success')
      } catch (error) {
        const message = error?.response?.data?.message || error?.message || '添加失败'
        ElMessage.error(message)
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}

watch(dialogVisible, (val) => {
  if (val) {
    // 打开对话框时清空表单
    if (formRef.value) {
      formRef.value.clearValidate()
    }
  } else {
    form.studentNo = ''
    emit('cancel')
  }
})

const open = () => {
  dialogVisible.value = true
}

defineExpose({
  open
})
</script>
