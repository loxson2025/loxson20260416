package com.oa.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档权限实体类
 */
@Data
@TableName("sys_document_permission")
public class DocumentPermission {
    /**
     * 权限ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 权限类型：VIEW, EDIT, DELETE, DOWNLOAD
     */
    private String permissionType;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
