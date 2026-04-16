-- 考勤记录表
CREATE TABLE sys_attendance_record (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    check_in_time DATETIME,
    check_out_time DATETIME,
    date DATE NOT NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'NORMAL', -- NORMAL, LATE, EARLY_LEAVE, ABSENT, HOLIDAY
    work_hours DECIMAL(5,2),
    remark NVARCHAR(MAX),
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 请假申请表
CREATE TABLE sys_leave_application (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    leave_type NVARCHAR(50) NOT NULL, -- ANNUAL, SICK, PERSONAL, MATERNITY, PATERNITY
    reason NVARCHAR(MAX) NOT NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    approval_instance_id BIGINT,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (approval_instance_id) REFERENCES sys_approval_instance(id)
);

-- 加班申请表
CREATE TABLE sys_overtime_application (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    date DATE NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    hours DECIMAL(5,2) NOT NULL,
    reason NVARCHAR(MAX) NOT NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    approval_instance_id BIGINT,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (approval_instance_id) REFERENCES sys_approval_instance(id)
);

-- 考勤规则表
CREATE TABLE sys_attendance_rule (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    work_start_time TIME NOT NULL DEFAULT '09:00:00',
    work_end_time TIME NOT NULL DEFAULT '18:00:00',
    late_threshold TIME NOT NULL DEFAULT '09:15:00',
    early_leave_threshold TIME NOT NULL DEFAULT '17:45:00',
    is_enabled BIT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE()
);

-- 初始化考勤规则数据
INSERT INTO sys_attendance_rule (name, work_start_time, work_end_time, late_threshold, early_leave_threshold, is_enabled) VALUES
('标准考勤规则', '09:00:00', '18:00:00', '09:15:00', '17:45:00', 1);
