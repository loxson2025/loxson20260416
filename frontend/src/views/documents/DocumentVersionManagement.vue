<template>
  <div class="document-version-management-container">
    <!-- 搜索和筛选 -->
    <div class="search-filter-container">
      <el-input v-model="searchKeyword" placeholder="搜索文档名称" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchDocumentVersions">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-select v-model="documentId" placeholder="文档筛选" style="width: 200px; margin-right: 10px">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="doc in documents" :key="doc.id" :label="doc.documentName" :value="doc.id"></el-option>
      </el-select>
    </div>
    
    <!-- 文档版本列表 -->
    <el-table :data="documentVersions" style="width: 100%">
      <el-table-column prop="id" label="版本ID" width="100"></el-table-column>
      <el-table-column prop="document.documentName" label="文档名称" width="200"></el-table-column>
      <el-table-column prop="version" label="版本号" width="100"></el-table-column>
      <el-table-column prop="fileName" label="文件名" width="200"></el-table-column>
      <el-table-column prop="fileSize" label="文件大小" width="100">
        <template #default="scope">
          {{ formatFileSize(scope.row.fileSize) }}
        </template>
      </el-table-column>
      <el-table-column prop="uploaderId" label="上传人ID" width="100"></el-table-column>
      <el-table-column prop="uploadTime" label="上传时间" width="180"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleDownloadVersion(scope.row)">下载</el-button>
          <el-button type="info" size="small" @click="handleViewVersion(scope.row)">查看</el-button>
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
    
    <!-- 查看文档版本对话框 -->
    <el-dialog v-model="viewDialogVisible" title="文档版本详情" width="800px">
      <el-form :model="currentVersion" label-width="100px">
        <el-form-item label="版本ID">
          <el-input v-model="currentVersion.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="文档名称">
          <el-input :value="currentVersion.document?.documentName" disabled></el-input>
        </el-form-item>
        <el-form-item label="版本号">
          <el-input v-model="currentVersion.version" disabled></el-input>
        </el-form-item>
        <el-form-item label="文件名">
          <el-input v-model="currentVersion.fileName" disabled></el-input>
        </el-form-item>
        <el-form-item label="文件大小">
          <el-input :value="formatFileSize(currentVersion.fileSize)" disabled></el-input>
        </el-form-item>
        <el-form-item label="上传人ID">
          <el-input v-model="currentVersion.uploaderId" disabled></el-input>
        </el-form-item>
        <el-form-item label="上传时间">
          <el-input v-model="currentVersion.uploadTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="版本描述">
          <el-input v-model="currentVersion.description" type="textarea" disabled></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="handleDownloadVersion(currentVersion)">下载</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const documentVersions = ref([])
const documents = ref([])
const currentVersion = ref({})
const searchKeyword = ref('')
const documentId = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const viewDialogVisible = ref(false)

// 获取文档版本列表
const getDocumentVersions = async () => {
  try {
    const response = await axios.get('/documents/versions', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        documentId: documentId.value
      }
    })
    documentVersions.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取文档版本列表失败:', error)
  }
}

// 获取文档列表
const getDocuments = async () => {
  try {
    const response = await axios.get('/documents')
    documents.value = response.data
  } catch (error) {
    console.error('获取文档列表失败:', error)
  }
}

// 搜索文档版本
const searchDocumentVersions = () => {
  currentPage.value = 1
  getDocumentVersions()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getDocumentVersions()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getDocumentVersions()
}

// 下载文档版本
const handleDownloadVersion = async (version) => {
  try {
    const response = await axios.get(`/documents/versions/${version.id}/download`, {
      responseType: 'blob'
    })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', version.fileName)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('下载成功')
  } catch (error) {
    console.error('下载文档版本失败:', error)
    ElMessage.error('下载失败')
  }
}

// 查看文档版本
const handleViewVersion = (version) => {
  currentVersion.value = version
  viewDialogVisible.value = true
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (!size) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  let i = 0
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024
    i++
  }
  return `${size.toFixed(2)} ${units[i]}`
}

onMounted(() => {
  getDocumentVersions()
  getDocuments()
})
</script>

<style scoped>
.document-version-management-container {
  padding: 20px;
}

.search-filter-container {
  display: flex;
  margin-bottom: 20px;
  align-items: center;
  flex-wrap: wrap;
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
