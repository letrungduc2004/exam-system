-- =====================================================================
-- Thêm cột public_id (UUID) cho 9 bảng: Learning, Flashcard, Course, News
-- Chạy TRƯỚC khi khởi động code mới (ddl-auto=update không backfill được).
-- Backup trước:  mysqldump -u root -p exam_system > exam_system_backup.sql
-- =====================================================================

USE exam_system;

-- ---------------------------------------------------------------------
-- BƯỚC 0: Kiểm tra kiểu cột public_id hiện có của bảng exams.
-- Kỳ vọng: binary(16). Nếu KHÁC binary(16) thì DỪNG LẠI và báo lại.
-- ---------------------------------------------------------------------
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'exam_system'
  AND COLUMN_NAME = 'public_id';

-- ---------------------------------------------------------------------
-- BƯỚC 1: Thêm cột cho phép NULL
-- ---------------------------------------------------------------------
ALTER TABLE grammar        ADD COLUMN public_id BINARY(16) NULL;
ALTER TABLE kanji          ADD COLUMN public_id BINARY(16) NULL;
ALTER TABLE vocabulary     ADD COLUMN public_id BINARY(16) NULL;
ALTER TABLE card_set       ADD COLUMN public_id BINARY(16) NULL;
ALTER TABLE card_item      ADD COLUMN public_id BINARY(16) NULL;
ALTER TABLE instructors    ADD COLUMN public_id BINARY(16) NULL;
ALTER TABLE courses        ADD COLUMN public_id BINARY(16) NULL;
ALTER TABLE course_batches ADD COLUMN public_id BINARY(16) NULL;
ALTER TABLE news           ADD COLUMN public_id BINARY(16) NULL;

-- ---------------------------------------------------------------------
-- BƯỚC 2: Sinh UUID cho dữ liệu cũ (UUID() được tính lại cho từng dòng)
-- ---------------------------------------------------------------------
UPDATE grammar        SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;
UPDATE kanji          SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;
UPDATE vocabulary     SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;
UPDATE card_set       SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;
UPDATE card_item      SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;
UPDATE instructors    SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;
UPDATE courses        SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;
UPDATE course_batches SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;
UPDATE news           SET public_id = UUID_TO_BIN(UUID()) WHERE public_id IS NULL;

-- ---------------------------------------------------------------------
-- BƯỚC 3: NOT NULL + UNIQUE
-- ---------------------------------------------------------------------
ALTER TABLE grammar        MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_grammar_public_id        UNIQUE (public_id);
ALTER TABLE kanji          MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_kanji_public_id          UNIQUE (public_id);
ALTER TABLE vocabulary     MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_vocabulary_public_id     UNIQUE (public_id);
ALTER TABLE card_set       MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_card_set_public_id       UNIQUE (public_id);
ALTER TABLE card_item      MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_card_item_public_id      UNIQUE (public_id);
ALTER TABLE instructors    MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_instructors_public_id    UNIQUE (public_id);
ALTER TABLE courses        MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_courses_public_id        UNIQUE (public_id);
ALTER TABLE course_batches MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_course_batches_public_id UNIQUE (public_id);
ALTER TABLE news           MODIFY public_id BINARY(16) NOT NULL, ADD CONSTRAINT uk_news_public_id           UNIQUE (public_id);

-- ---------------------------------------------------------------------
-- BƯỚC 4: Kiểm tra — mọi dòng đều phải = 0
-- ---------------------------------------------------------------------
SELECT 'grammar'        AS tbl, COUNT(*) - COUNT(DISTINCT public_id) AS dup_or_null FROM grammar
UNION ALL SELECT 'kanji',          COUNT(*) - COUNT(DISTINCT public_id) FROM kanji
UNION ALL SELECT 'vocabulary',     COUNT(*) - COUNT(DISTINCT public_id) FROM vocabulary
UNION ALL SELECT 'card_set',       COUNT(*) - COUNT(DISTINCT public_id) FROM card_set
UNION ALL SELECT 'card_item',      COUNT(*) - COUNT(DISTINCT public_id) FROM card_item
UNION ALL SELECT 'instructors',    COUNT(*) - COUNT(DISTINCT public_id) FROM instructors
UNION ALL SELECT 'courses',        COUNT(*) - COUNT(DISTINCT public_id) FROM courses
UNION ALL SELECT 'course_batches', COUNT(*) - COUNT(DISTINCT public_id) FROM course_batches
UNION ALL SELECT 'news',           COUNT(*) - COUNT(DISTINCT public_id) FROM news;
