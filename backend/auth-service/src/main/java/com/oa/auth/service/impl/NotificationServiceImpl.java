package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Notification;
import com.oa.auth.repository.NotificationMapper;
import com.oa.auth.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知服务实现
 */
@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Override
    public List<Notification> getNotificationsByUserId(Long userId) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notification::getUserId, userId);
        queryWrapper.orderByDesc(Notification::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<Notification> getUnreadNotificationsByUserId(Long userId) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notification::getUserId, userId);
        queryWrapper.eq(Notification::getIsRead, false);
        queryWrapper.orderByDesc(Notification::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public Notification createNotification(Notification notification) {
        // 设置默认值
        if (notification.getIsRead() == null) {
            notification.setIsRead(false);
        }
        notification.setCreateTime(LocalDateTime.now());
        notification.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(notification);
        return notification;
    }

    @Override
    public Notification markAsRead(Long id) {
        Notification notification = baseMapper.selectById(id);
        if (notification != null) {
            notification.setIsRead(true);
            notification.setReadTime(LocalDateTime.now());
            notification.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(notification);
        }
        return notification;
    }

    @Override
    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notification::getUserId, userId);
        queryWrapper.eq(Notification::getIsRead, false);
        List<Notification> notifications = baseMapper.selectList(queryWrapper);
        for (Notification notification : notifications) {
            notification.setIsRead(true);
            notification.setReadTime(LocalDateTime.now());
            notification.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(notification);
        }
    }

    @Override
    public void deleteNotification(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notification::getUserId, userId);
        queryWrapper.eq(Notification::getIsRead, false);
        return baseMapper.selectCount(queryWrapper).intValue();
    }
}
