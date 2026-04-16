<template>
  <div class="approval-management-container">
    <h2>审批流程管理</h2>
    
    <!-- 标签页 -->
    <el-tabs v-model="activeTab">
      <el-tab-pane label="审批类型" name="approvalType">
        <approval-type-management />
      </el-tab-pane>
      <el-tab-pane label="审批流程" name="approvalFlow">
        <approval-flow-management />
      </el-tab-pane>
      <el-tab-pane label="审批节点" name="approvalNode">
        <approval-node-management />
      </el-tab-pane>
      <el-tab-pane label="审批实例" name="approvalInstance">
        <approval-instance-management />
      </el-tab-pane>
      <el-tab-pane label="审批任务" name="approvalTask">
        <approval-task-management />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import ApprovalTypeManagement from './ApprovalTypeManagement.vue'
import ApprovalFlowManagement from './ApprovalFlowManagement.vue'
import ApprovalNodeManagement from './ApprovalNodeManagement.vue'
import ApprovalInstanceManagement from './ApprovalInstanceManagement.vue'
import ApprovalTaskManagement from './ApprovalTaskManagement.vue'

const activeTab = ref('approvalType')
</script>

<style scoped>
.approval-management-container {
  padding: 20px;
}
</style>
