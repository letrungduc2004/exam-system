-- =====================================================================
-- Bỏ cột users.username: email là định danh duy nhất và là subject của JWT
-- ddl-auto=update KHÔNG xoá cột, mà cột username đang NOT NULL UNIQUE
-- nên mọi INSERT user mới (đăng ký, đăng nhập Google) sẽ lỗi nếu còn cột này.
-- Thứ tự chạy: tắt BE cũ -> chạy file này -> khởi động BE mới.
-- Sau khi chạy, mọi token cũ (subject = username) bị từ chối (401),
-- người dùng phải đăng nhập lại bằng email.
-- =====================================================================

USE exam_system;

-- 1. Kiểm tra trước: email phải có giá trị và không trùng.
--    Hai câu dưới phải trả về 0 dòng, nếu có thì xử lý dữ liệu trước khi chạy bước 2.
SELECT id, username FROM users WHERE email IS NULL OR TRIM(email) = '';
SELECT email, COUNT(*) AS total FROM users GROUP BY email HAVING COUNT(*) > 1;

-- 2. Xoá cột (MySQL tự xoá unique index đơn cột đi kèm)
ALTER TABLE users DROP COLUMN username;
