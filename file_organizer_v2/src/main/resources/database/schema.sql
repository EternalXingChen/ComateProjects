-- 文件整理及去重工具数据库表结构

-- 文件记录表
CREATE TABLE IF NOT EXISTS file_records (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    file_path TEXT NOT NULL,
    file_name TEXT NOT NULL,
    file_size INTEGER NOT NULL,
    md5_hash TEXT NOT NULL,
    file_type TEXT,
    processed_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    moved BOOLEAN DEFAULT 0,
    target_path TEXT,
    duplicate_count INTEGER DEFAULT 0,
    duplicate_info TEXT,
    is_shortest BOOLEAN DEFAULT 0,
    UNIQUE(file_path, file_name)
);

-- 创建索引以提高查询性能
CREATE INDEX IF NOT EXISTS idx_md5_hash ON file_records(md5_hash);
CREATE INDEX IF NOT EXISTS idx_file_type ON file_records(file_type);
CREATE INDEX IF NOT EXISTS idx_processed_time ON file_records(processed_time);
CREATE INDEX IF NOT EXISTS idx_moved ON file_records(moved);
CREATE INDEX IF NOT EXISTS idx_duplicate_count ON file_records(duplicate_count);

-- 创建视图用于方便查询
CREATE VIEW IF NOT EXISTS file_records_view AS
SELECT 
    id,
    file_path,
    file_name,
    file_size,
    md5_hash,
    file_type,
    processed_time,
    moved,
    target_path,
    duplicate_count,
    duplicate_info,
    is_shortest
FROM file_records;