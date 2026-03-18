-- 修复 factory01 用户密码
DELETE FROM sys_user WHERE username = 'factory01';

-- 插入正确的 factory01 用户（使用与 farmer01 相同的 BCrypt 哈希，等于密码 "123456"）
INSERT INTO sys_user (username, password, nickname, role, status) 
VALUES ('factory01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '工厂01', 'FACTORY', 1);
