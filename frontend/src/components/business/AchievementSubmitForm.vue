<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
    <el-form-item label="关联项目" prop="projectId">
      <el-select v-model="form.projectId" placeholder="请选择项目（可选）" clearable style="width: 100%">
        <el-option
          v-for="project in projects"
          :key="project.id"
          :label="`${project.projectName} (${project.statusText || '未知'}，进度：${project.progress}%)`"
          :value="project.id"
          :disabled="project.progress < 100 || project.status !== 3"
        />
      </el-select>
      <el-alert 
        v-if="form.projectId"
        type="warning" 
        :title="getProjectAlertMessage(projects.find(p => p.id === form.projectId))"
        :closable="false"
        style="margin-top: 10px;"
      />
    </el-form-item>
    <el-form-item label="成果名称" prop="achievementName">
      <el-input v-model="form.achievementName" placeholder="请输入成果名称" />
    </el-form-item>
    <el-form-item label="成果类型" prop="achievementType">
      <el-select v-model="form.achievementType" placeholder="请选择成果类型">
        <el-option label="论文" value="PAPER" />
        <el-option label="专利" value="PATENT" />
        <el-option label="软件著作权" value="SOFTWARE" />
      </el-select>
    </el-form-item>
    <el-form-item label="发表日期" prop="publishDate">
      <el-date-picker v-model="form.publishDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
    </el-form-item>
    <el-form-item label="期刊/专利号" prop="journalOrPatent">
      <el-input v-model="form.journalOrPatent" placeholder="请输入期刊名称或专利号" />
    </el-form-item>
    <el-form-item label="影响因子">
      <el-input-number v-model="form.impactFactor" :min="0" :precision="2" />
    </el-form-item>
    <el-form-item label="分区">
      <el-select v-model="form.partitionLevel" placeholder="请选择分区" clearable>
        <el-option label="一区" value="一区" />
        <el-option label="二区" value="二区" />
        <el-option label="三区" value="三区" />
        <el-option label="四区" value="四区" />
      </el-select>
    </el-form-item>
    <el-form-item label="摘要">
      <el-input v-model="form.summary" type="textarea" :rows="3" placeholder="请输入成果摘要" />
    </el-form-item>
    <el-form-item label="附件">
      <el-upload
        class="upload-demo"
        action="/api/common/upload"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :limit="1"
        :show-file-list="true"
        :headers="headers"
      >
        <el-button type="primary">点击上传</el-button>
        <template #tip>
          <div class="el-upload__tip">
            支持任意格式文件，大小不超过 50MB
          </div>
        </template>
      </el-upload>
    </el-form-item>
    <el-form-item>
      <el-button @click="$emit('cancel')">取消</el-button>
      <el-button type="primary" @click="handleSubmit">提交审核</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { submitAchievement } from '@/api/teacher/achievement'
import { getMyProjects } from '@/api/teacher/project'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const headers = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const emit = defineEmits(['success', 'cancel'])

const formRef = ref(null)
const projects = ref([])

const form = reactive({
  projectId: null,
  achievementName: '',
  achievementType: '',
  publishDate: '',
  journalOrPatent: '',
  impactFactor: null,
  partitionLevel: '',
  summary: '',
  attachment: ''
})

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.attachment = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const rules = {
  achievementName: [{ required: true, message: '请输入成果名称', trigger: 'blur' }],
  achievementType: [{ required: true, message: '请选择成果类型', trigger: 'change' }],
  publishDate: [{ required: true, message: '请选择发表日期', trigger: 'change' }]
}

// 只有进度达到 100% 且状态为已完成的项目才可以选择
const availableProjects = computed(() => {
  return projects.value.filter(project => project.progress >= 100 && project.status === 3)
})

// 获取项目提示消息
const getProjectAlertMessage = (project) => {
  if (!project) return ''
  if (project.status === 4) {
    return '⚠️ 项目已终止，无法提交成果'
  }
  if (project.progress < 100) {
    return `⚠️ 项目进度未达到 100%（当前：${project.progress}%），无法提交成果`
  }
  if (project.status !== 3) {
    return `⚠️ 项目未完成（状态：${project.statusText || '未知'}），无法提交成果`
  }
  return '✅ 该项目可以提交成果'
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
      // 验证项目进度和状态
      if (form.projectId) {
        const project = projects.value.find(p => p.id === form.projectId)
        if (project) {
          if (project.progress < 100) {
            ElMessage.error('项目进度未达到 100%，无法提交成果')
            return
          }
          if (project.status === 4) {
            ElMessage.error('项目已终止，无法提交成果')
            return
          }
          if (project.status !== 3) {
            ElMessage.error('项目未完成，无法提交成果')
            return
          }
        }
      }
      
      try {
        await submitAchievement(form)
        ElMessage.success('提交成功')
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
