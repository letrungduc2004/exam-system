-- =====================================================================
-- Flashcard câu hỏi (giai đoạn 1)
-- ddl-auto=update tự tạo bảng card_question và cột card_set.kind.
-- Chạy file này SAU khi khởi động code mới để gán kind cho bộ thẻ cũ.
-- (Code coi kind NULL là VOCAB nên không chạy cũng không lỗi.)
-- =====================================================================

USE exam_system;

UPDATE card_set SET kind = 'VOCAB' WHERE kind IS NULL;
