<template>
  <div class="document-category-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索文档分类" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchDocumentCategories">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddDocumentCategory">
        <el-icon><Plus /></el-icon>
        <span>添加文档分类</span>
      </el-button>
    </div>
    
    <!-- 文档分类树 -->
    <el-card class="document-category-tree-card">
      <template #header>
        <div class="card-header">
          <span>文档分类树</span>
        </div>
      </template>
      <el-tree
        :data="documentCategoryTree"
        :props="defaultProps"
        node-key="id"
        @node-click="handleNodeClick"
        style="margin-bottom: 20px"
      >
        <template #default="{ node, data }">
          <span class="custom-tree-node">
            <span>{{ data.categoryName }}</span>
            <span>
              <el-button type="primary" size="small" @click.stop="handleEditDocumentCategory(data)">编辑</el-button>
              <el-button type="danger" size="small" @click.stop="handleDeleteDocumentCategory(data.id)">删除</el-button>
            </span>
          </span>
        </template>
      </el-tree>
    </el-card>
    
    <!-- 文档分类列表 -->
    <el-card class="document-category-list-card">
      <template #header>
        <div class="card-header">
          <span>文档分类列表</span>
        </div>
      </template>
      <el-table :data="documentCategories" style="width: 100%">
        <el-table-column prop="id" label="分类ID" width="100"></el-table-column>
        <el-table-column prop="categoryName" label="分类名称" width="150"></el-table-column>
        <el-table-column prop="categoryCode" label="分类编码" width="150"></el-table-column>
        <el-table-column prop="parentId" label="父分类ID" width="100"></el-table-column>
        <el-table-column prop="level" label="分类级别" width="100"></el-table-column>
        <el-table-column prop="description" label="分类描述"></el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEditDocumentCategory(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeleteDocumentCategory(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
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
    
    <!-- 添加/编辑文档分类对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="documentCategoryForm" :rules="documentCategoryRules" ref="documentCategoryFormRef" label-width="100px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="documentCategoryForm.categoryName"></el-input>
        </el-form-item>
        <el-form-item label="分类编码" prop="categoryCode">
          <el-input v-model="documentCategoryForm.categoryCode"></el-input>
        </el-form-item>
        <el-form-item label="父分类ID" prop="parentId">
          <el-input v-model="documentCategoryForm.parentId" type="number"></el-input>
        </el-form-item>
        <el-form-item label="分类描述" prop="description">
          <el-input v-model="documentCategoryForm.description" type="textarea"></el-input>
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

const documentCategories = ref([])
const documentCategoryTree = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('添加文档分类')
const documentCategoryFormRef = ref(null)
const documentCategoryForm = reactive({
  id: null,
  categoryName: '',
  categoryCode: '',
  parentId: null,
  description: ''
})
const documentCategoryRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ],
  categoryCode: [
    { required: true, message: '请输入分类编码', trigger: 'blur' }
  ]
}

// 文档分类树配置
const defaultProps = {
  children: 'children',
  label: 'categoryName'
}

// 获取文档分类列表
const getDocumentCategories = async () => {
  try {
    const response = await axios.get('/documents/categories', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    documentCategories.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取文档分类列表失败:', error)
  }
}

// 获取文档分类树
const getDocumentCategoryTree = async () => {
  try {
    const response = await axios.get('/documents/categories/tree')
    documentCategoryTree.value = response.data
  } catch (error) {
    console.error('获取文档分类树失败:', error)
  }
}

// 搜索文档分类
const searchDocumentCategories = () => {
  currentPage.value = 1
  getDocumentCategories()
}

// 节点点击
const handleNodeClick = (data) => {
  console.log('点击了节点:', data)
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getDocumentCategories()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getDocumentCategories()
}

// 添加文档分类
const handleAddDocumentCategory = () => {
  dialogTitle.value = '添加文档分类'
  Object.assign(documentCategoryForm, {
    id: null,
    categoryName: '',
    categoryCode: '',
    parentId: null,
    description: ''
  })
  dialogVisible.value = true
}

// 编辑文档分类
const handleEditDocumentCategory = (category) => {
  dialogTitle.value = '编辑文档分类'
  Object.assign(documentCategoryForm, category)
  dialogVisible.value = true
}

// 删除文档分类
const handleDeleteDocumentCategory = (id) => {
  ElMessageBox.confirm('确定要删除该文档分类吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/documents/categories/${id}`)
      ElMessage.success('删除成功')
      getDocumentCategories()
      getDocumentCategoryTree()
    } catch (error) {
      console.error('删除文档分类失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await documentCategoryFormRef.value.validate()
    
    if (documentCategoryForm.id) {
      // 更新文档分类
      await axios.put(`/documents/categories/${documentCategoryForm.id}`, documentCategoryForm)
      ElMessage.success('更新成功')
    } else {
      // 添加文档分类
      await axios.post('/documents/categories', documentCategoryForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getDocumentCategories()
    getDocumentCategoryTree()
  } catch (error) {
    console.error('保存文档分类失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getDocumentCategories()
  getDocumentCategoryTree()
})
</script>

<style scoped>
.document-category-management-container {
  padding: 20px;
}

.search-add-container {
  display: flex;
  margin-bottom: 20px;
  align-items: center;
}

.document-category-tree-card,
.document-category-list-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.custom-tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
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
