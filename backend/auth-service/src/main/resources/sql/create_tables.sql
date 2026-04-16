-- 创建部门表
CREATE TABLE [dbo].[sys_department] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [department_name] NVARCHAR(50) NOT NULL,
    [parent_id] BIGINT NULL,
    [level] INT NOT NULL,
    [create_time] DATETIME DEFAULT GETDATE(),
    [update_time] DATETIME DEFAULT GETDATE(),
    CONSTRAINT [FK_sys_department_parent] FOREIGN KEY ([parent_id]) REFERENCES [dbo].[sys_department]([id])
);

-- 创建用户表
CREATE TABLE [dbo].[sys_user] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [username] NVARCHAR(50) UNIQUE NOT NULL,
    [password] NVARCHAR(100) NOT NULL,
    [nickname] NVARCHAR(50) NOT NULL,
    [email] NVARCHAR(100) UNIQUE NULL,
    [phone] NVARCHAR(20) UNIQUE NULL,
    [department_id] BIGINT NULL,
    [enabled] BIT DEFAULT 1,
    [account_non_expired] BIT DEFAULT 1,
    [account_non_locked] BIT DEFAULT 1,
    [credentials_non_expired] BIT DEFAULT 1,
    [last_login_time] DATETIME NULL,
    [password_reset_time] DATETIME NULL,
    [login_failure_count] INT DEFAULT 0,
    [lock_time] DATETIME NULL,
    [create_time] DATETIME DEFAULT GETDATE(),
    [update_time] DATETIME DEFAULT GETDATE(),
    CONSTRAINT [FK_sys_user_department] FOREIGN KEY ([department_id]) REFERENCES [dbo].[sys_department]([id])
);

-- 创建角色表
CREATE TABLE [dbo].[sys_role] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [role_name] NVARCHAR(50) UNIQUE NOT NULL,
    [role_code] NVARCHAR(50) UNIQUE NOT NULL,
    [description] NVARCHAR(200) NULL,
    [create_time] DATETIME DEFAULT GETDATE(),
    [update_time] DATETIME DEFAULT GETDATE()
);

-- 创建权限表
CREATE TABLE [dbo].[sys_permission] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [permission_name] NVARCHAR(50) NOT NULL,
    [permission_code] NVARCHAR(50) UNIQUE NOT NULL,
    [module_name] NVARCHAR(50) NOT NULL,
    [description] NVARCHAR(200) NULL,
    [create_time] DATETIME DEFAULT GETDATE(),
    [update_time] DATETIME DEFAULT GETDATE()
);

-- 创建用户角色关联表
CREATE TABLE [dbo].[sys_user_role] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [role_id] BIGINT NOT NULL,
    CONSTRAINT [FK_sys_user_role_user] FOREIGN KEY ([user_id]) REFERENCES [dbo].[sys_user]([id]),
    CONSTRAINT [FK_sys_user_role_role] FOREIGN KEY ([role_id]) REFERENCES [dbo].[sys_role]([id]),
    CONSTRAINT [UK_sys_user_role] UNIQUE ([user_id], [role_id])
);

-- 创建角色权限关联表
CREATE TABLE [dbo].[sys_role_permission] (
    [id] BIGINT IDENTITY(1,1) PRIMARY KEY,
    [role_id] BIGINT NOT NULL,
    [permission_id] BIGINT NOT NULL,
    CONSTRAINT [FK_sys_role_permission_role] FOREIGN KEY ([role_id]) REFERENCES [dbo].[sys_role]([id]),
    CONSTRAINT [FK_sys_role_permission_permission] FOREIGN KEY ([permission_id]) REFERENCES [dbo].[sys_permission]([id]),
    CONSTRAINT [UK_sys_role_permission] UNIQUE ([role_id], [permission_id])
);

-- 创建索引
CREATE INDEX [IX_sys_user_department_id] ON [dbo].[sys_user]([department_id]);
CREATE INDEX [IX_sys_user_role_user_id] ON [dbo].[sys_user_role]([user_id]);
CREATE INDEX [IX_sys_user_role_role_id] ON [dbo].[sys_user_role]([role_id]);
CREATE INDEX [IX_sys_role_permission_role_id] ON [dbo].[sys_role_permission]([role_id]);
CREATE INDEX [IX_sys_role_permission_permission_id] ON [dbo].[sys_role_permission]([permission_id]);

-- 插入初始数据
-- 插入默认部门
INSERT INTO [dbo].[sys_department] ([department_name], [parent_id], [level]) VALUES ('总公司', NULL, 1);

-- 插入默认角色
INSERT INTO [dbo].[sys_role] ([role_name], [role_code], [description]) VALUES 
('超级管理员', 'SUPER_ADMIN', '系统最高权限角色'),
('管理员', 'ADMIN', '系统管理员角色'),
('部门经理', 'DEPT_MANAGER', '部门经理角色'),
('普通员工', 'EMPLOYEE', '普通员工角色');

-- 插入默认权限
INSERT INTO [dbo].[sys_permission] ([permission_name], [permission_code], [module_name], [description]) VALUES 
('用户管理', 'USER_MANAGE', '系统管理', '用户的增删改查权限'),
('角色管理', 'ROLE_MANAGE', '系统管理', '角色的增删改查权限'),
('权限管理', 'PERMISSION_MANAGE', '系统管理', '权限的增删改查权限'),
('部门管理', 'DEPARTMENT_MANAGE', '系统管理', '部门的增删改查权限'),
('审批流程', 'APPROVAL_MANAGE', '业务管理', '审批流程的管理权限'),
('考勤管理', 'ATTENDANCE_MANAGE', '业务管理', '考勤的管理权限'),
('文档管理', 'DOCUMENT_MANAGE', '业务管理', '文档的管理权限'),
('公告管理', 'ANNOUNCEMENT_MANAGE', '业务管理', '公告的管理权限');

-- 为超级管理员分配所有权限
DECLARE @superAdminRoleId BIGINT = (SELECT [id] FROM [dbo].[sys_role] WHERE [role_code] = 'SUPER_ADMIN');
INSERT INTO [dbo].[sys_role_permission] ([role_id], [permission_id])
SELECT @superAdminRoleId, [id] FROM [dbo].[sys_permission];

-- 为管理员分配系统管理权限
DECLARE @adminRoleId BIGINT = (SELECT [id] FROM [dbo].[sys_role] WHERE [role_code] = 'ADMIN');
INSERT INTO [dbo].[sys_role_permission] ([role_id], [permission_id])
SELECT @adminRoleId, [id] FROM [dbo].[sys_permission] WHERE [module_name] = '系统管理';

-- 为部门经理分配业务管理权限
DECLARE @deptManagerRoleId BIGINT = (SELECT [id] FROM [dbo].[sys_role] WHERE [role_code] = 'DEPT_MANAGER');
INSERT INTO [dbo].[sys_role_permission] ([role_id], [permission_id])
SELECT @deptManagerRoleId, [id] FROM [dbo].[sys_permission] WHERE [module_name] = '业务管理';

-- 插入默认超级管理员用户
INSERT INTO [dbo].[sys_user] ([username], [password], [nickname], [email], [phone], [department_id], [enabled], [account_non_expired], [account_non_locked], [credentials_non_expired], [password_reset_time])
VALUES ('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '超级管理员', 'admin@example.com', '13800138000', 1, 1, 1, 1, 1, GETDATE());

-- 为超级管理员分配角色
DECLARE @adminUserId BIGINT = (SELECT [id] FROM [dbo].[sys_user] WHERE [username] = 'admin');
INSERT INTO [dbo].[sys_user_role] ([user_id], [role_id]) VALUES (@adminUserId, @superAdminRoleId);
