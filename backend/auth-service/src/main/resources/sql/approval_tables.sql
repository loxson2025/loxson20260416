-- 审批类型表
CREATE TABLE sys_approval_type (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    code NVARCHAR(100) NOT NULL,
    description NVARCHAR(MAX),
    is_enabled BIT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE()
);

-- 审批流程表
CREATE TABLE sys_approval_flow (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    approval_type_id BIGINT NOT NULL,
    description NVARCHAR(MAX),
    is_enabled BIT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (approval_type_id) REFERENCES sys_approval_type(id)
);

-- 审批节点表
CREATE TABLE sys_approval_node (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    flow_id BIGINT NOT NULL,
    name NVARCHAR(100) NOT NULL,
    node_type NVARCHAR(50) NOT NULL, -- START, APPROVE, CC, END
    approver_type NVARCHAR(50) NOT NULL, -- USER, ROLE, DEPARTMENT_MANAGER
    approver_id BIGINT,
    order_num INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (flow_id) REFERENCES sys_approval_flow(id)
);

-- 审批实例表
CREATE TABLE sys_approval_instance (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    flow_id BIGINT NOT NULL,
    approval_type_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    title NVARCHAR(255) NOT NULL,
    content NVARCHAR(MAX),
    status NVARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, CANCELLED
    submit_time DATETIME NOT NULL DEFAULT GETDATE(),
    complete_time DATETIME,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (flow_id) REFERENCES sys_approval_flow(id),
    FOREIGN KEY (approval_type_id) REFERENCES sys_approval_type(id),
    FOREIGN KEY (applicant_id) REFERENCES sys_user(id)
);

-- 审批任务表
CREATE TABLE sys_approval_task (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    instance_id BIGINT NOT NULL,
    node_id BIGINT NOT NULL,
    assignee_id BIGINT NOT NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    comment NVARCHAR(MAX),
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (instance_id) REFERENCES sys_approval_instance(id),
    FOREIGN KEY (node_id) REFERENCES sys_approval_node(id),
    FOREIGN KEY (assignee_id) REFERENCES sys_user(id)
);

-- 初始化审批类型数据
INSERT INTO sys_approval_type (name, code, description, is_enabled) VALUES
('请假申请', 'LEAVE', '员工请假申请', 1),
('加班申请', 'OVERTIME', '员工加班申请', 1),
('报销申请', 'REIMBURSEMENT', '费用报销申请', 1),
('出差申请', 'BUSINESS_TRIP', '员工出差申请', 1),
('采购申请', 'PURCHASE', '物品采购申请', 1);
