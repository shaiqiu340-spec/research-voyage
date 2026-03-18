<template>
  <div class="system-settings">
    <div class="page-header">
      <h2>系统设置</h2>
    </div>
    
    <div class="card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="审批流程设置" name="approval">
          <el-form label-width="150px">
            <h4>经费支出审批额度设置</h4>
            <el-form-item label="≤¥1,000">
              <el-tag>自动通过</el-tag>
            </el-form-item>
            <el-form-item label="¥1,000-¥10,000">
              <el-tag type="warning">管理员审批</el-tag>
            </el-form-item>
            <el-form-item label=">¥10,000">
              <el-tag type="danger">需要上级领导审批</el-tag>
            </el-form-item>
            
            <el-divider />
            
            <h4>项目立项审批</h4>
            <el-form-item label="审批要求">
              <el-checkbox v-model="settings.projectApprovalRequired">需要管理员审批</el-checkbox>
            </el-form-item>
            <el-form-item label="材料要求">
              <el-checkbox v-model="settings.projectReportRequired">需要上传可行性报告</el-checkbox>
            </el-form-item>
            
            <el-divider />
            
            <h4>成果审核</h4>
            <el-form-item label="SCI论文">
              <el-checkbox v-model="settings.sciAutoApprove">自动通过</el-checkbox>
            </el-form-item>
            <el-form-item label="专利">
              <el-checkbox v-model="settings.patentManualReview">需要人工审核</el-checkbox>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="预算管理设置" name="budget">
          <el-form label-width="150px">
            <el-form-item label="预算预警阈值">
              <el-input-number v-model="settings.budgetWarningThreshold" :min="0" :max="100" />
              <span style="margin-left: 10px;">%</span>
            </el-form-item>
            <el-form-item label="超预算处理">
              <el-radio-group v-model="settings.budgetExceedAction">
                <el-radio value="warn">仅警告</el-radio>
                <el-radio value="block">禁止申请</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="用户权限设置" name="permission">
          <el-form label-width="150px">
            <el-form-item label="新用户默认角色">
              <el-select v-model="settings.defaultRole">
                <el-option label="教师" value="TEACHER" />
                <el-option label="管理员" value="ADMIN" />
              </el-select>
            </el-form-item>
            <el-form-item label="密码强度要求">
              <el-checkbox v-model="settings.passwordStrength">要求包含字母和数字</el-checkbox>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('approval')

const settings = reactive({
  projectApprovalRequired: true,
  projectReportRequired: true,
  sciAutoApprove: true,
  patentManualReview: false,
  budgetWarningThreshold: 80,
  budgetExceedAction: 'warn',
  defaultRole: 'TEACHER',
  passwordStrength: true
})

const saveSettings = () => {
  ElMessage.success('设置保存成功')
}
</script>

<style lang="scss" scoped>
.system-settings {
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
  
  h4 {
    margin-bottom: 16px;
    color: #303133;
  }
}
</style>
