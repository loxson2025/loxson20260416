package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.Notification;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService extends IService<Notification> {

    /**
     * 获取用户的通知列表
     * @param userId 用户ID
     * @return 通知列表
     */
    List<Notification> getNotificationsByUserId(Long userId);

    /**
     * 获取用户的未读通知列表
     * @param userId 用户ID
     * @return 未读通知列表
     */
    List<Notification> getUnreadNotificationsByUserId(Long userId);

    /**
     * 创建通知
     * @param notification 通知信息
     * @return 创建的通知
     */
    Notification createNotification(Notification notification);

    /**
     * 标记通知为已读
     * @param id 通知ID
     * @return 标记后的通知
     */
    Notification markAsRead(Long id);

    /**
     * 标记用户的所有通知为已读
     * @param userId 用户ID
     */
    void markAllAsRead(Long userId);

    /**
     * 删除通知
     * @param id 通知ID
     */
    void deleteNotification(Long id);

    /**
     * 获取用户的未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    int getUnreadCount(Long userId);
}
