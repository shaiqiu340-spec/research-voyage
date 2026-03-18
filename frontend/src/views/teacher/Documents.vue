<template>
  <div class="document-manage">
    <div class="toolbar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="文档标题或文件名" 
            clearable 
            @keyup.enter="fetchData"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="请选择" clearable>
            <el-option label="项目申报" value="project_declaration" />
            <el-option label="经费管理" value="fund_management" />
            <el-option label="成果管理" value="achievement_management" />
            <el-option label="政策文件" value="policy_document" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleUpload">
        <el-icon><Upload /></el-icon>
        上传文档
      </el-button>
    </div>

    <el-table v-loading="loading" :data="tableData" border style="width: 100%">
      <el-table-column prop="title" label="文档标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="fileName" label="文件名" width="200" show-overflow-tooltip />
      <el-table-column prop="category" label="分类" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.category === 'project_declaration'" type="primary">项目申报</el-tag>
          <el-tag v-else-if="row.category === 'fund_management'" type="success">经费管理</el-tag>
          <el-tag v-else-if="row.category === 'achievement_management'" type="warning">成果管理</el-tag>
          <el-tag v-else-if="row.category === 'policy_document'" type="info">政策文件</el-tag>
          <el-tag v-else>其他</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="fileSizeText" label="文件大小" width="100" />
      <el-table-column prop="uploadUserName" label="上传人" width="120" />
      <el-table-column prop="createTime" label="上传时间" width="160" />
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" link @click="handleView(row)">查看</el-button>
          <el-button type="primary" size="small" link @click="handleDownload(row)">下载</el-button>
          <el-button type="danger" size="small" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="pagination.current"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="fetchData"
      @current-change="fetchData"
      style="margin-top: 20px; justify-content: flex-end;"
    />

    <!-- 上传对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传文档" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="文档标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入文档标题" />
        </el-form-item>
        <el-form-item label="文档分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择文档分类">
            <el-option label="项目申报" value="project_declaration" />
            <el-option label="经费管理" value="fund_management" />
            <el-option label="成果管理" value="achievement_management" />
            <el-option label="政策文件" value="policy_document" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="文件" prop="file">
          <el-upload
            ref="uploadRef"
            class="upload-demo"
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :limit="1"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持 pdf、doc、docx、txt 等格式文件
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看文档对话框 -->
    <el-dialog v-model="viewDialogVisible" title="查看文档" width="800px" :fullscreen="false">
      <div v-loading="viewLoading" class="document-viewer">
        <div v-if="currentDocument" class="document-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="文档标题">{{ currentDocument.title }}</el-descriptions-item>
            <el-descriptions-item label="文件名">{{ currentDocument.fileName }}</el-descriptions-item>
            <el-descriptions-item label="分类">
              <el-tag v-if="currentDocument.category === 'project_declaration'" type="primary">项目申报</el-tag>
              <el-tag v-else-if="currentDocument.category === 'fund_management'" type="success">经费管理</el-tag>
              <el-tag v-else-if="currentDocument.category === 'achievement_management'" type="warning">成果管理</el-tag>
              <el-tag v-else-if="currentDocument.category === 'policy_document'" type="info">政策文件</el-tag>
              <el-tag v-else>其他</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="文件大小">{{ currentDocument.fileSizeText }}</el-descriptions-item>
            <el-descriptions-item label="上传人">{{ currentDocument.uploadUserName }}</el-descriptions-item>
            <el-descriptions-item label="上传时间">{{ currentDocument.createTime }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="document-content" style="margin-top: 20px;">
          <el-alert
            v-if="!currentDocument.content"
            title="文档内容预览"
            type="info"
            :closable="false"
            show-icon
          >
            <template #default>
              <div style="margin-top: 10px;">
                <p>该文档暂未提取文本内容，请下载后查看原始文件。</p>
                <p style="margin-top: 5px; font-size: 12px; color: #999;">
                  提示：支持 PDF、Word、TXT 等格式的在线预览，其他格式需要下载查看。
                </p>
              </div>
            </template>
          </el-alert>
          <div v-else class="content-text">
            <h4>文档内容：</h4>
            <div class="text-content">{{ currentDocument.content }}</div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleDownload(currentDocument)">下载文档</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { getDocumentList, uploadDocument, deleteDocument, downloadDocument } from '@/api/teacher/document'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const uploadDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const viewLoading = ref(false)
const formRef = ref(null)
const uploadRef = ref(null)
const currentDocument = ref(null)

const searchForm = reactive({
  keyword: '',
  category: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  title: '',
  category: '',
  file: null
})

const rules = {
  title: [{ required: true, message: '请输入文档标题', trigger: 'blur' }],
  file: [{ required: true, message: '请选择文件', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDocumentList({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.category = ''
  pagination.current = 1
  fetchData()
}

const handleUpload = () => {
  resetForm()
  uploadDialogVisible.value = true
}

const handleFileChange = (file) => {
  form.file = file.raw
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除文档"${row.title}"吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteDocument(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid && form.file) {
      submitLoading.value = true
      try {
        await uploadDocument({
          file: form.file,
          title: form.title,
          category: form.category
        })
        ElMessage.success('上传成功')
        uploadDialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    } else if (!form.file) {
      ElMessage.warning('请选择文件')
    }
  })
}

const resetForm = () => {
  form.title = ''
  form.category = ''
  form.file = null
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleDownload = async (row) => {
  try {
    const blob = await downloadDocument(row.id)
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = row.fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (error) {
    console.error(error)
    ElMessage.error('下载失败')
  }
}

const handleView = async (row) => {
  currentDocument.value = row
  viewLoading.value = true
  viewDialogVisible.value = true
  
  try {
    // 获取文档详情，包含内容
    const detail = await getDocumentDetail(row.id)
    currentDocument.value = detail.data
    viewLoading.value = false
  } catch (error) {
    console.error(error)
    viewLoading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.document-manage {
  padding: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
}

.document-viewer {
  min-height: 300px;
}

.document-info {
  margin-bottom: 20px;
}

.content-text {
  margin-top: 15px;
}

.text-content {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 4px;
  max-height: 500px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.6;
}
</style>
