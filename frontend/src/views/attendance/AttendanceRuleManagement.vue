<template>
  <div class="attendance-rule-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索考勤规则" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchAttendanceRules">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddAttendanceRule">
        <el-icon><Plus /></el-icon>
        <span>添加考勤规则</span>
      </el-button>
    </div>
    
    <!-- 考勤规则列表 -->
    <el-table :data="attendanceRules" style="width: 100%">
      <el-table-column prop="id" label="规则ID" width="100"></el-table-column>
      <el-table-column prop="ruleName" label="规则名称" width="150"></el-table-column>
      <el-table-column prop="ruleCode" label="规则编码" width="150"></el-table-column>
      <el-table-column prop="workStartTime" label="上班时间" width="150"></el-table-column>
      <el-table-column prop="workEndTime" label="下班时间" width="150"></el-table-column>
      <el-table-column prop="lateThreshold" label="迟到阈值" width="100"></el-table-column>
      <el-table-column prop="earlyLeaveThreshold" label="早退阈值" width="100"></el-table-column>
      <el-table-column prop="description" label="规则描述"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditAttendanceRule(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeleteAttendanceRule(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 添加/编辑考勤规则对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="attendanceRuleForm" :rules="attendanceRuleRules" ref="attendanceRuleFormRef" label-width="120px">
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="attendanceRuleForm.ruleName"></el-input>
        </el-form-item>
        <el-form-item label="规则编码" prop="ruleCode">
          <el-input v-model="attendanceRuleForm.ruleCode"></el-input>
        </el-form-item>
        <el-form-item label="上班时间" prop="workStartTime">
          <el-time-picker v-model="attendanceRuleForm.workStartTime" placeholder="请选择上班时间"></el-time-picker>
        </el-form-item>
        <el-form-item label="下班时间" prop="workEndTime">
          <el-time-picker v-model="attendanceRuleForm.workEndTime" placeholder="请选择下班时间"></el-time-picker>
        </el-form-item>
        <el-form-item label="迟到阈值" prop="lateThreshold">
          <el-input v-model="attendanceRuleForm.lateThreshold" type="number" placeholder="单位：分钟"></el-input>
        </el-form-item>
        <el-form-item label="早退阈值" prop="earlyLeaveThreshold">
          <el-input v-model="attendanceRuleForm.earlyLeaveThreshold" type="number" placeholder="单位：分钟"></el-input>
        </el-form-item>
        <el-form-item label="规则描述" prop="description">
          <el-input v-model="attendanceRuleForm.description" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const attendanceRules = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('添加考勤规则')
const attendanceRuleFormRef = ref(null)
const attendanceRuleForm = reactive({
  id: null,
  ruleName: '',
  ruleCode: '',
  workStartTime: '',
  workEndTime: '',
  lateThreshold: 0,
  earlyLeaveThreshold: 0,
  description: ''
})
const attendanceRuleRules = {
  ruleName: [
    { required: true, message: '请输入规则名称', trigger: 'blur' }
  ],
  ruleCode: [
    { required: true, message: '请输入规则编码', trigger: 'blur' }
  ],
  workStartTime: [
    { required: true, message: '请选择上班时间', trigger: 'blur' }
  ],
  workEndTime: [
    { required: true, message: '请选择下班时间', trigger: 'blur' }
  ],
  lateThreshold: [
    { required: true, message: '请输入迟到阈值', trigger: 'blur' }
  ],
  earlyLeaveThreshold: [
    { required: true, message: '请输入早退阈值', trigger: 'blur' }
  ]
}

// 获取考勤规则列表
const getAttendanceRules = async () => {
  try {
    const response = await axios.get('/attendance/rules', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    attendanceRules.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取考勤规则列表失败:', error)
  }
}

// 搜索考勤规则
const searchAttendanceRules = () => {
  currentPage.value = 1
  getAttendanceRules()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getAttendanceRules()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getAttendanceRules()
}

// 添加考勤规则
const handleAddAttendanceRule = () => {
  dialogTitle.value = '添加考勤规则'
  Object.assign(attendanceRuleForm, {
    id: null,
    ruleName: '',
    ruleCode: '',
    workStartTime: '',
    workEndTime: '',
    lateThreshold: 0,
    earlyLeaveThreshold: 0,
    description: ''
  })
  dialogVisible.value = true
}

// 编辑考勤规则
const handleEditAttendanceRule = (rule) => {
  dialogTitle.value = '编辑考勤规则'
  Object.assign(attendanceRuleForm, rule)
  dialogVisible.value = true
}

// 删除考勤规则
const handleDeleteAttendanceRule = (id) => {
  ElMessageBox.confirm('确定要删除该考勤规则吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/attendance/rules/${id}`)
      ElMessage.success('删除成功')
      getAttendanceRules()
    } catch (error) {
      console.error('删除考勤规则失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await attendanceRuleFormRef.value.validate()
    
    if (attendanceRuleForm.id) {
      // 更新考勤规则
      await axios.put(`/attendance/rules/${attendanceRuleForm.id}`, attendanceRuleForm)
      ElMessage.success('更新成功')
    } else {
      // 添加考勤规则
      await axios.post('/attendance/rules', attendanceRuleForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getAttendanceRules()
  } catch (error) {
    console.error('保存考勤规则失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getAttendanceRules()
})
</script>

<style scoped>
.attendance-rule-management-container {
  padding: 20px;
}

.search-add-container {
  display: flex;
  margin-bottom: 20px;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
</style>
