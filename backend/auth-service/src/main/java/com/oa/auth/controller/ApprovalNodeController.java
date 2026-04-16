package com.oa.auth.controller;

import com.oa.auth.entity.ApprovalNode;
import com.oa.auth.service.ApprovalNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批节点控制器
 */
@RestController
@RequestMapping("/approvals/nodes")
public class ApprovalNodeController {

    @Autowired
    private ApprovalNodeService approvalNodeService;

    /**
     * 获取所有审批节点
     * @return 审批节点列表
     */
    @GetMapping
    public ResponseEntity<List<ApprovalNode>> getAllApprovalNodes() {
        List<ApprovalNode> approvalNodes = approvalNodeService.list();
        return ResponseEntity.ok(approvalNodes);
    }

    /**
     * 根据流程ID获取审批节点列表
     * @param flowId 流程ID
     * @return 审批节点列表
     */
    @GetMapping("/flow/{flowId}")
    public ResponseEntity<List<ApprovalNode>> getApprovalNodesByFlowId(@PathVariable Long flowId) {
        List<ApprovalNode> approvalNodes = approvalNodeService.getApprovalNodesByFlowId(flowId);
        return ResponseEntity.ok(approvalNodes);
    }

    /**
     * 创建审批节点
     * @param approvalNode 审批节点信息
     * @return 创建的审批节点
     */
    @PostMapping
    public ResponseEntity<?> createApprovalNode(@RequestBody ApprovalNode approvalNode) {
        try {
            ApprovalNode createdApprovalNode = approvalNodeService.createApprovalNode(approvalNode);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApprovalNode);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 批量创建审批节点
     * @param approvalNodes 审批节点列表
     * @return 创建的审批节点列表
     */
    @PostMapping("/batch")
    public ResponseEntity<?> batchCreateApprovalNodes(@RequestBody List<ApprovalNode> approvalNodes) {
        try {
            List<ApprovalNode> createdApprovalNodes = approvalNodeService.batchCreateApprovalNodes(approvalNodes);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApprovalNodes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新审批节点
     * @param id 审批节点ID
     * @param approvalNode 审批节点信息
     * @return 更新后的审批节点
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateApprovalNode(@PathVariable Long id, @RequestBody ApprovalNode approvalNode) {
        try {
            approvalNode.setId(id);
            ApprovalNode updatedApprovalNode = approvalNodeService.updateApprovalNode(approvalNode);
            return ResponseEntity.ok(updatedApprovalNode);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除审批节点
     * @param id 审批节点ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApprovalNode(@PathVariable Long id) {
        try {
            approvalNodeService.deleteApprovalNode(id);
            return ResponseEntity.ok("审批节点删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 批量删除审批节点
     * @param flowId 流程ID
     * @return 删除结果
     */
    @DeleteMapping("/flow/{flowId}")
    public ResponseEntity<?> deleteApprovalNodesByFlowId(@PathVariable Long flowId) {
        try {
            approvalNodeService.deleteApprovalNodesByFlowId(flowId);
            return ResponseEntity.ok("审批节点批量删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
