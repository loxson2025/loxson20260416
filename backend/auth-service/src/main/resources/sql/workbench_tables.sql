-- 待办事项表
CREATE TABLE sys_todo (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    title NVARCHAR(255) NOT NULL,
    content NVARCHAR(MAX),
    user_id BIGINT NOT NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, COMPLETED
    priority NVARCHAR(50) NOT NULL DEFAULT 'NORMAL', -- LOW, NORMAL, HIGH, URGENT
    due_date DATETIME,
    completed_time DATETIME,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 通知表
CREATE TABLE sys_notification (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    title NVARCHAR(255) NOT NULL,
    content NVARCHAR(MAX),
    type NVARCHAR(50) NOT NULL, -- SYSTEM, APPROVAL, NOTICE, TASK
    user_id BIGINT,
    is_read BIT NOT NULL DEFAULT 0,
    read_time DATETIME,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 快捷入口表
CREATE TABLE sys_quick_entry (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    url NVARCHAR(500) NOT NULL,
    icon NVARCHAR(100),
    order_num INT NOT NULL DEFAULT 0,
    is_enabled BIT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE()
);

-- 初始化快捷入口数据
INSERT INTO sys_quick_entry (name, url, icon, order_num, is_enabled) VALUES
('审批流程', '/approval', 'el-icon-document', 1, 1),
('考勤管理', '/attendance', 'el-icon-time', 2, 1),
('文档管理', '/document', 'el-icon-folder', 3, 1),
('公告通知', '/announcement', 'el-icon-message', 4, 1),
('组织架构', '/organization', 'el-icon-s-operation', 5, 1);
