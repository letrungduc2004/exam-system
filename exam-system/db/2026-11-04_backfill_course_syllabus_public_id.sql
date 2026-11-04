-- =====================================================================
-- Sửa public_id của course_syllabus: bảng này không nằm trong script
-- 2026-11-01_add_public_id.sql nên cột do ddl-auto=update tạo ra và mọi
-- dòng cũ đều mang giá trị 00000000-0000-0000-0000-000000000000.
-- Chưa chạy script này thì không PUT/DELETE được các chặng lộ trình cũ.
-- Backup trước:  mysqldump -u root -p exam_system > exam_system_backup.sql
-- =====================================================================

USE exam_system;

SET SQL_SAFE_UPDATES = 0;

-- ---------------------------------------------------------------------
-- BƯỚC 1: Sinh UUID cho các dòng đang mang giá trị toàn số 0
-- ---------------------------------------------------------------------
UPDATE course_syllabus
SET public_id = UUID_TO_BIN(UUID())
WHERE public_id = UUID_TO_BIN('00000000-0000-0000-0000-000000000000');

SET SQL_SAFE_UPDATES = 1;

-- ---------------------------------------------------------------------
-- BƯỚC 2: UNIQUE
-- ---------------------------------------------------------------------
ALTER TABLE course_syllabus ADD CONSTRAINT uk_course_syllabus_public_id UNIQUE (public_id);

-- ---------------------------------------------------------------------
-- BƯỚC 3: Kiểm tra — phải = 0
-- ---------------------------------------------------------------------
SELECT COUNT(*) - COUNT(DISTINCT public_id) AS dup_or_null FROM course_syllabus;
