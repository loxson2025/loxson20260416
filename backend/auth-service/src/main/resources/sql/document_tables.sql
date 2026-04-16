-- 文档分类表
CREATE TABLE sys_document_category (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    parent_id BIGINT,
    description NVARCHAR(MAX),
    order_num INT NOT NULL DEFAULT 0,
    is_enabled BIT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (parent_id) REFERENCES sys_document_category(id)
);

-- 文档表
CREATE TABLE sys_document (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    title NVARCHAR(255) NOT NULL,
    file_name NVARCHAR(255) NOT NULL,
    file_path NVARCHAR(MAX) NOT NULL,
    file_size BIGINT NOT NULL,
    file_type NVARCHAR(50) NOT NULL,
    category_id BIGINT,
    description NVARCHAR(MAX),
    creator_id BIGINT NOT NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, ARCHIVED, DELETED
    view_count INT NOT NULL DEFAULT 0,
    download_count INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    update_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (category_id) REFERENCES sys_document_category(id),
    FOREIGN KEY (creator_id) REFERENCES sys_user(id)
);

-- 文档版本表
CREATE TABLE sys_document_version (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    document_id BIGINT NOT NULL,
    version_num INT NOT NULL DEFAULT 1,
    file_name NVARCHAR(255) NOT NULL,
    file_path NVARCHAR(MAX) NOT NULL,
    file_size BIGINT NOT NULL,
    file_type NVARCHAR(50) NOT NULL,
    description NVARCHAR(MAX),
    creator_id BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (document_id) REFERENCES sys_document(id),
    FOREIGN KEY (creator_id) REFERENCES sys_user(id)
);

-- 文档权限表
CREATE TABLE sys_document_permission (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    document_id BIGINT NOT NULL,
    user_id BIGINT,
    role_id BIGINT,
    permission_type NVARCHAR(50) NOT NULL, -- VIEW, EDIT, DELETE, DOWNLOAD
    create_time DATETIME NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (document_id) REFERENCES sys_document(id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (role_id) REFERENCES sys_role(id)
);

-- 初始化文档分类数据
INSERT INTO sys_document_category (name, parent_id, description, order_num, is_enabled) VALUES
('公司文档', NULL, '公司级文档', 1, 1),
('部门文档', NULL, '部门级文档', 2, 1),
('项目文档', NULL, '项目级文档', 3, 1),
('个人文档', NULL, '个人文档', 4, 1);
