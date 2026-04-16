<template>
  <div class="document-management-container">
    <h2>文档管理</h2>
    
    <!-- 标签页 -->
    <el-tabs v-model="activeTab">
      <el-tab-pane label="文档分类" name="documentCategory">
        <document-category-management />
      </el-tab-pane>
      <el-tab-pane label="文档管理" name="document">
        <document-list-management />
      </el-tab-pane>
      <el-tab-pane label="文档版本" name="documentVersion">
        <document-version-management />
      </el-tab-pane>
      <el-tab-pane label="文档权限" name="documentPermission">
        <document-permission-management />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import DocumentCategoryManagement from './DocumentCategoryManagement.vue'
import DocumentListManagement from './DocumentListManagement.vue'
import DocumentVersionManagement from './DocumentVersionManagement.vue'
import DocumentPermissionManagement from './DocumentPermissionManagement.vue'

const activeTab = ref('documentCategory')
</script>

<style scoped>
.document-management-container {
  padding: 20px;
}
</style>
