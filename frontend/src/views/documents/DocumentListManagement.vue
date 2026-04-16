<template>
  <div class="document-list-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索文档名称" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchDocuments">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-select v-model="categoryId" placeholder="分类筛选" style="width: 200px; margin-right: 10px">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="category in documentCategories" :key="category.id" :label="category.categoryName" :value="category.id"></el-option>
      </el-select>
      <el-upload
        class="upload-document"
        action="/documents/upload"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :show-file-list="false"
        :headers="{ Authorization: `Bearer ${typeof localStorage !== 'undefined' ? localStorage.getItem('token') : ''}` }"
      >
        <el-button type="primary">
          <el-icon><Upload /></el-icon>
          <span>上传文档</span>
        </el-button>
      </el-upload>
    </div>
    
    <!-- 文档列表 -->
    <el-table :data="documents" style="width: 100%">
      <el-table-column prop="id" label="文档ID" width="100"></el-table-column>
      <el-table-column prop="documentName" label="文档名称" width="200"></el-table-column>
      <el-table-column prop="documentCategory.categoryName" label="所属分类" width="150"></el-table-column>
      <el-table-column prop="fileName" label="文件名" width="200"></el-table-column>
      <el-table-column prop="fileSize" label="文件大小" width="100">
        <template #default="scope">
          {{ formatFileSize(scope.row.fileSize) }}
        </template>
      </el-table-column>
      <el-table-column prop="version" label="版本" width="80"></el-table-column>
      <el-table-column prop="uploaderId" label="上传人ID" width="100"></el-table-column>
      <el-table-column prop="uploadTime" label="上传时间" width="180"></el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleDownloadDocument(scope.row)">下载</el-button>
          <el-button type="info" size="small" @click="handleViewDocument(scope.row)">查看</el-button>
          <el-button type="danger" size="small" @click="handleDeleteDocument(scope.row.id)">删除</el-button>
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
    
    <!-- 查看文档对话框 -->
    <el-dialog v-model="viewDialogVisible" title="文档详情" width="800px">
      <el-form :model="currentDocument" label-width="100px">
        <el-form-item label="文档ID">
          <el-input v-model="currentDocument.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="文档名称">
          <el-input v-model="currentDocument.documentName" disabled></el-input>
        </el-form-item>
        <el-form-item label="所属分类">
          <el-input :value="currentDocument.documentCategory?.categoryName" disabled></el-input>
        </el-form-item>
        <el-form-item label="文件名">
          <el-input v-model="currentDocument.fileName" disabled></el-input>
        </el-form-item>
        <el-form-item label="文件大小">
          <el-input :value="formatFileSize(currentDocument.fileSize)" disabled></el-input>
        </el-form-item>
        <el-form-item label="版本">
          <el-input v-model="currentDocument.version" disabled></el-input>
        </el-form-item>
        <el-form-item label="上传人ID">
          <el-input v-model="currentDocument.uploaderId" disabled></el-input>
        </el-form-item>
        <el-form-item label="上传时间">
          <el-input v-model="currentDocument.uploadTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="文档描述">
          <el-input v-model="currentDocument.description" type="textarea" disabled></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="handleDownloadDocument(currentDocument)">下载</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search, Upload } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const documents = ref([])
const documentCategories = ref([])
const currentDocument = ref({})
const searchKeyword = ref('')
const categoryId = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const viewDialogVisible = ref(false)

// 获取文档列表
const getDocuments = async () => {
  try {
    const response = await axios.get('/documents', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        categoryId: categoryId.value
      }
    })
    documents.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取文档列表失败:', error)
  }
}

// 获取文档分类列表
const getDocumentCategories = async () => {
  try {
    const response = await axios.get('/documents/categories')
    documentCategories.value = response.data
  } catch (error) {
    console.error('获取文档分类列表失败:', error)
  }
}

// 搜索文档
const searchDocuments = () => {
  currentPage.value = 1
  getDocuments()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getDocuments()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getDocuments()
}

// 上传文档成功
const handleUploadSuccess = (response) => {
  ElMessage.success('上传成功')
  getDocuments()
}

// 上传文档失败
const handleUploadError = (error) => {
  console.error('上传文档失败:', error)
  ElMessage.error('上传失败')
}

// 下载文档
const handleDownloadDocument = async (document) => {
  try {
    const response = await axios.get(`/documents/${document.id}/download`, {
      responseType: 'blob'
    })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', document.fileName)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('下载成功')
  } catch (error) {
    console.error('下载文档失败:', error)
    ElMessage.error('下载失败')
  }
}

// 查看文档
const handleViewDocument = (document) => {
  currentDocument.value = document
  viewDialogVisible.value = true
}

// 删除文档
const handleDeleteDocument = (id) => {
  ElMessageBox.confirm('确定要删除该文档吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/documents/${id}`)
      ElMessage.success('删除成功')
      getDocuments()
    } catch (error) {
      console.error('删除文档失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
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
  getDocuments()
  getDocumentCategories()
})
</script>

<style scoped>
.document-list-management-container {
  padding: 20px;
}

.search-add-container {
  display: flex;
  margin-bottom: 20px;
  align-items: center;
  flex-wrap: wrap;
}

.upload-document {
  margin-left: 10px;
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
