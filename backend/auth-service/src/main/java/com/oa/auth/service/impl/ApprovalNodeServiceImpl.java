package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.ApprovalNode;
import com.oa.auth.repository.ApprovalNodeMapper;
import com.oa.auth.service.ApprovalNodeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批节点服务实现
 */
@Service
public class ApprovalNodeServiceImpl extends ServiceImpl<ApprovalNodeMapper, ApprovalNode> implements ApprovalNodeService {

    @Override
    public List<ApprovalNode> getApprovalNodesByFlowId(Long flowId) {
        LambdaQueryWrapper<ApprovalNode> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalNode::getFlowId, flowId);
        queryWrapper.orderByAsc(ApprovalNode::getOrderNum);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public ApprovalNode createApprovalNode(ApprovalNode approvalNode) {
        // 设置默认值
        if (approvalNode.getOrderNum() == null) {
            approvalNode.setOrderNum(0);
        }
        approvalNode.setCreateTime(LocalDateTime.now());
        approvalNode.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(approvalNode);
        return approvalNode;
    }

    @Override
    public ApprovalNode updateApprovalNode(ApprovalNode approvalNode) {
        approvalNode.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(approvalNode);
        return approvalNode;
    }

    @Override
    public void deleteApprovalNode(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public List<ApprovalNode> batchCreateApprovalNodes(List<ApprovalNode> approvalNodes) {
        for (ApprovalNode node : approvalNodes) {
            if (node.getOrderNum() == null) {
                node.setOrderNum(0);
            }
            node.setCreateTime(LocalDateTime.now());
            node.setUpdateTime(LocalDateTime.now());
        }
        saveBatch(approvalNodes);
        return approvalNodes;
    }

    @Override
    public void deleteApprovalNodesByFlowId(Long flowId) {
        LambdaQueryWrapper<ApprovalNode> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalNode::getFlowId, flowId);
        baseMapper.delete(queryWrapper);
    }
}
