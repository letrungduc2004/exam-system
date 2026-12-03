package com.example.exam_system.config.exception;


import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // COMMON
    SYSTEM_ERROR(1001, "System error", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVICE_UNAVAILABLE(1002, "System unavailable", HttpStatus.SERVICE_UNAVAILABLE),
    VALIDATION_FAIL(1003, "Validation failure", HttpStatus.UNPROCESSABLE_ENTITY),
    RESOURCE_ALREADY_EXISTS(1004, "Resource already exists", HttpStatus.CONFLICT),
    RESOURCE_NOT_FOUND(1005, "Resource not found", HttpStatus.NOT_FOUND),
    INVALID_REQUEST(1006, "Invalid request", HttpStatus.BAD_REQUEST),
    OPERATION_NOT_ALLOWED(1007, "Operation not allowed", HttpStatus.METHOD_NOT_ALLOWED),
    MEDIA_TYPE_NOT_SUPPORTED(1008, "Content-Type not supported", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    GOOGLE_LOGIN_FAILED(2009, "Đăng nhập Google thất bại, vui lòng thử lại", HttpStatus.BAD_REQUEST),
    GOOGLE_EMAIL_NOT_VERIFIED(2010, "Email Google chưa được xác minh, không thể đăng nhập", HttpStatus.BAD_REQUEST),
    OAUTH2_CODE_EMPTY(2011, "Thiếu mã xác thực (code) từ Google", HttpStatus.BAD_REQUEST),
    OAUTH2_CODE_VERIFIER_EMPTY(2012, "Thiếu code_verifier (PKCE)", HttpStatus.BAD_REQUEST),
    SSE_TICKET_INVALID(2013, "Mã kết nối thông báo không hợp lệ hoặc đã hết hạn", HttpStatus.UNAUTHORIZED),

    // SECURITY
    UNAUTHORIZED(2000, "phiên đăng nhập của bạn đã hết hạn", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(2000, "vui lòng xác minh danh tính", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(2001, "bạn không có quyền truy cập(access denied)", HttpStatus.FORBIDDEN),
    TOKEN_EXPIRED(2002, "token đã hết hạn", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN(2003, "Invalid token", HttpStatus.UNAUTHORIZED),
    TOKEN_EMPTY(2003, "token không được để trống", HttpStatus.BAD_REQUEST),
    PASSWORD_NOT_VALID(2004, "mật khẩu hoặc tài khoản không khớp", HttpStatus.UNAUTHORIZED),
    GOOGLE_OAUTH_NOT_VALID(2004, "Xác thực thông tin thất bại", HttpStatus.UNAUTHORIZED),


    PERMISSION_EXIST(2004, "Permession name already exists", HttpStatus.CONFLICT),
    PERMISSION_NOT_EXIST(2005, "Permession name not exists", HttpStatus.NOT_FOUND),
    ROLE_EXIST(2006, "Role name already exists", HttpStatus.CONFLICT),
    ROLE_NOT_EXIST(2007, "Role name not exists", HttpStatus.NOT_FOUND),

// FIELD VALIDATION
    // API THIRD
    MAIL_SERVICE_FAIL(4000, "Không gửi được mail", HttpStatus.BAD_REQUEST),
    CLOUDINARY_SERVICE_FAIL(4000, "Lưu thất bại", HttpStatus.BAD_REQUEST),

    // Instructor
    INSTRUCTOR_NOT_FOUND(4000, "Giáo viên không tồn tại", HttpStatus.NOT_FOUND),


    // EXAM
    EXAM_NOT_FOUND(3000, "Exam not found", HttpStatus.NOT_FOUND),
    EXAM_EXIST(3001, "Exam already exists", HttpStatus.CONFLICT),
    EXAM_TYPE(3002, "Exam type not found", HttpStatus.NOT_FOUND),
    EXAM_TYPE_STRATEGY(3002, "Can not find exam type in system", HttpStatus.NOT_FOUND),


    EXAM_TITLE_EMPTY(3002, "Exam title can not be empty", HttpStatus.BAD_REQUEST),
    EXAM_TYPE_EMPTY(3002, "Exam type can not be empty", HttpStatus.BAD_REQUEST),
    EXAM_DURATION_EMPTY(3002, "Exam duration can not be empty", HttpStatus.BAD_REQUEST),
    EXAM_DURATION_POSITIVE(3002, "Exam duration must be large than 0", HttpStatus.BAD_REQUEST),
    EXAM_LEVEL_EMPTY(3002, "Exam level can not be empty", HttpStatus.BAD_REQUEST),
    EXAM_DIFFICULTY_EMPTY(3002, "Exam difficulty level can not be empty", HttpStatus.BAD_REQUEST),
    EXAM_PRICE_EMPTY(3002, "Exam price can not be empty", HttpStatus.BAD_REQUEST),
    EXAM_PRICE_POSITIVE(3002, "Exam price must be large than 0", HttpStatus.BAD_REQUEST),
    EXAM_TIME_EMPTY(3002, "Number times can not be empty", HttpStatus.BAD_REQUEST),
    EXAM_TIME_POSITIVE(3002, "Number times must be large than 0", HttpStatus.BAD_REQUEST),
    EXAM_TOTAL_QUESTION_EMPTY(3002, "Total question can not be empty", HttpStatus.BAD_REQUEST),
    EXAM_TOTAL_QUESTION_POSITIVE(3002, "Total question must be large than 0", HttpStatus.BAD_REQUEST),

    // ADMIN: cập nhật bài thi
    EXAM_TYPE_INVALID(3002, "Loại bài thi chỉ được là JLPT hoặc BJT", HttpStatus.BAD_REQUEST),
    EXAM_LEVEL_INVALID(3002, "Cấp độ JLPT chỉ được là N1, N2, N3, N4, N5", HttpStatus.BAD_REQUEST),
    EXAM_DIFFICULTY_INVALID(3002, "Độ khó chỉ được là 1 (khó), 2 (trung bình), 3 (dễ)", HttpStatus.BAD_REQUEST),
    EXAM_PRICE_INVALID(3002, "Giá bài thi không được âm", HttpStatus.BAD_REQUEST),
    EXAM_PARTS_EMPTY(3002, "Bài thi phải có ít nhất 1 phần thi", HttpStatus.BAD_REQUEST),
    PART_ID_EMPTY(3002, "Mã phần thi không được để trống", HttpStatus.BAD_REQUEST),
    PART_NAME_EMPTY(3002, "Tên phần thi không được để trống", HttpStatus.BAD_REQUEST),
    PART_DURATION_EMPTY(3002, "Thời gian phần thi không được để trống", HttpStatus.BAD_REQUEST),
    PART_DURATION_POSITIVE(3002, "Thời gian phần thi phải lớn hơn 0", HttpStatus.BAD_REQUEST),
    QUESTION_ID_EMPTY(3002, "Mã câu hỏi không được để trống", HttpStatus.BAD_REQUEST),
    QUESTION_CONTENT_EMPTY(3002, "Nội dung câu hỏi không được để trống", HttpStatus.BAD_REQUEST),
    QUESTION_SCORE_WEIGHT_EMPTY(3002, "Trọng số câu hỏi không được để trống", HttpStatus.BAD_REQUEST),
    QUESTION_SCORE_WEIGHT_POSITIVE(3002, "Trọng số câu hỏi phải lớn hơn 0", HttpStatus.BAD_REQUEST),
    OPTION_ID_EMPTY(3002, "Mã đáp án không được để trống", HttpStatus.BAD_REQUEST),
    OPTION_CONTENT_EMPTY(3002, "Nội dung đáp án không được để trống", HttpStatus.BAD_REQUEST),
    OPTION_IS_CORRECT_EMPTY(3002, "Trạng thái đáp án đúng không được để trống", HttpStatus.BAD_REQUEST),
    QUESTION_OPTIONS_INVALID(3002, "Câu hỏi mới phải có ít nhất 2 đáp án", HttpStatus.BAD_REQUEST),
    PART_NOT_IN_EXAM(3006, "Phần thi không thuộc bài thi này", HttpStatus.BAD_REQUEST),
    QUESTION_NOT_IN_EXAM(3006, "Câu hỏi không thuộc phần thi này", HttpStatus.BAD_REQUEST),
    OPTION_NOT_IN_EXAM(3006, "Đáp án không thuộc câu hỏi này", HttpStatus.BAD_REQUEST),
    EXPLANATION_NOT_IN_EXAM(3006, "Lời giải thích không thuộc câu hỏi này", HttpStatus.BAD_REQUEST),
    QUESTION_CONTENT_EXIST(3007, "Nội dung câu hỏi đã tồn tại", HttpStatus.CONFLICT),
    QUESTION_CORRECT_OPTION_INVALID(3008, "Mỗi câu hỏi phải có đúng 1 đáp án đúng", HttpStatus.BAD_REQUEST),
    SCORE_WEIGHT_INVALID(3008, "Tổng trọng số câu hỏi không khớp với tổng điểm bài thi", HttpStatus.BAD_REQUEST),
    EXAM_HAS_ATTEMPT(3009, "Bài thi đã có người làm, không thể xóa", HttpStatus.CONFLICT),
    QUESTION_IN_USE(3009, "Câu hỏi đã có bình luận hoặc báo cáo, không thể xóa", HttpStatus.CONFLICT),
    PART_LAST_DELETE(3010, "Bài thi phải có ít nhất 1 phần thi, không thể xóa phần thi cuối cùng", HttpStatus.CONFLICT),

    // EXAM_ATTEMPT
    EXAM_ATTEMPT_NOT_FOUND(3003, "Không tìm thấy phiên thi", HttpStatus.NOT_FOUND),
    EXAM_ATTEMPT_SUBMIT(3004, "Bài thi đã được nộp, không thể thay đổi kết quả", HttpStatus.CONFLICT),

    // QUESTION
    QUESTION_NOT_VALID(3005, "Câu hỏi không thuộc phạm vi bài thi", HttpStatus.CONFLICT),
    QUESTION_NOT_FOUND(3005, "Không tìm thấy câu hỏi", HttpStatus.CONFLICT),
    QUESTION_REPORT_DUPLICATED(4000, "Báo cáo câu hỏi đã được lưu, không thao tác lại!", HttpStatus.BAD_REQUEST),



    // USER
    USER_NOT_FOUND(4000, "Tài khoản của bạn không tồn tại", HttpStatus.NOT_FOUND),
    USER_ALREADY_EXISTS(4001, "Tài khoản người dùng đã tồn tại", HttpStatus.CONFLICT),
    USERNAME_EMPTY(4002, "Tên người dùng không được để trống", HttpStatus.BAD_REQUEST),
    FULLNAME_EMPTY(4003, "Tên không được để trống", HttpStatus.BAD_REQUEST),
    EMAIL_EMPTY(4004, "Email không được để trống", HttpStatus.BAD_REQUEST),
    EMAIL_ISVALID(4005, "Email không đúng định dạng(abc@gmail.com)", HttpStatus.BAD_REQUEST),
    PASSWORD_EMPTY(4006, "Mật khẩu không được để trống", HttpStatus.BAD_REQUEST),
    CONFIRM_PASSWORD_EMPTY(4006, "Mật khẩu xác nhận không được để trống", HttpStatus.BAD_REQUEST),
    PASSWORD_ISVALID(4007, "Mật khẩu phải có 8 ký tự, bao gồm cả chữ và số.", HttpStatus.BAD_REQUEST),
    CONFIRM_PASSWORD_ISVALID(4007, "Mật khẩu xác nhận phải có 8 ký tự, bao gồm cả chữ và số.", HttpStatus.BAD_REQUEST),
    CONFIRM_PASSWORD(4007, "Mật khẩu xác nhận không khớp, hãy nhập lại", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(4007, "Mật khẩu hiện tại không khớp với mật khẩu cũ", HttpStatus.BAD_REQUEST),
    ACCOUNT_LOCKED(4008, "Tài khoản của bạn đã bị khóa", HttpStatus.FORBIDDEN),
    USER_STATUS_EMPTY(4009, "Trạng thái tài khoản không được để trống", HttpStatus.BAD_REQUEST),
    CANNOT_LOCK_YOURSELF(4010, "Bạn không thể tự khóa tài khoản của mình", HttpStatus.BAD_REQUEST),
    FULLNAME_TOO_LONG(4011, "Họ và tên không được vượt quá 100 ký tự", HttpStatus.BAD_REQUEST),
    UPDATE_INFO_EMPTY(4012, "Không có thông tin nào để cập nhật", HttpStatus.BAD_REQUEST),

    // ACCOUNT
    USERNAME_PASSWORD_NOT_FOUND(4000, "Email hoặc mật khẩu không khớp", HttpStatus.NOT_FOUND),
    MAIL_NOT_FOUND(4000, "Email của bạn không tồn tại", HttpStatus.NOT_FOUND),
    OTP_EMPTY(4000, "Mã OTP không được để trống", HttpStatus.BAD_REQUEST),
    OTP_INVALID(4000, "Mã OTP không khớp", HttpStatus.BAD_REQUEST),
    OTP_EXPIRATION_TIME(4000, "Mã OTP đã hết hiệu lực", HttpStatus.BAD_REQUEST),

    // ORDER
    ORDER_NOT_FOUND(4000, "Không tìm thấy mã đơn hàng", HttpStatus.NOT_FOUND),
    PAYMENT_INVALID(4000, "Giao dịch không hợp lệ", HttpStatus.BAD_REQUEST),
    ORDER_ACTIVE_EMPTY(4000, "Trạng thái hiệu lực không được để trống", HttpStatus.BAD_REQUEST),

    // COURSES
    COURSES_NOT_FOUND(4000, "Khóa học không tồn tại", HttpStatus.NOT_FOUND),
    COURSES_EMPTY(4000, "Khóa học không được bỏ trống", HttpStatus.BAD_REQUEST),
    COURSES_FIELD_TOO_LONG(4000, "Nội dung không được vượt quá 255 ký tự", HttpStatus.BAD_REQUEST),
    COURSES_TITLE_EMPTY(4000, "Tên khóa học không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_TITLE_DUPLICATED(4000, "Tên khóa học đã tồn tại", HttpStatus.BAD_REQUEST),
    COURSES_TYPE_EMPTY(4000, "Loại khóa học không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_TYPE_INVALID(4000, "Loại khóa học không hợp lệ", HttpStatus.BAD_REQUEST),
    COURSES_START_EMPTY(4000, "Ngày khai giảng không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_SCHEDULE_EMPTY(4000, "Lịch học không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_TIME_SLOT_EMPTY(4000, "Giờ học không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_SIZE_EMPTY(4000, "Sĩ số không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_SIZE_INVALID(4000, "Sĩ số phải lớn hơn 0", HttpStatus.BAD_REQUEST),
    COURSES_PRICE_EMPTY(4000, "Học phí không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_PRICE_INVALID(4000, "Học phí không được nhỏ hơn 0", HttpStatus.BAD_REQUEST),
    COURSES_INSTRUCTOR_EMPTY(4000, "Giảng viên không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_IMAGE_EMPTY(4000, "Vui lòng chọn ảnh khóa học", HttpStatus.BAD_REQUEST),

    // SYLLABUS
    COURSES_SYLLABUS_NOT_FOUND(4000, "Không tìm thấy lộ trình khóa học", HttpStatus.NOT_FOUND),
    COURSES_SYLLABUS_STAGE_LABEL_EMPTY(4000, "Tên chặng không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_SYLLABUS_TITLE_EMPTY(4000, "Nội dung chặng không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_SYLLABUS_CONTENT_EMPTY(4000, "Nội dung bài học không được để trống", HttpStatus.BAD_REQUEST),

    // BATCHES (Course_Schedule)
    COURSES_BATCHES_NOT_FOUND(4000, "Không tìm thấy thông tin lịch học", HttpStatus.NOT_FOUND),
    COURSES_BATCHES_TITLE_EMPTY(4000, "Tên lớp không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_BATCHES_START_EMPTY(4000, "Ngày khai giảng không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_BATCHES_SIZE_EMPTY(4000, "Sĩ số không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_BATCHES_SIZE_INVALID(4000, "Sĩ số không hợp lệ", HttpStatus.BAD_REQUEST),

    // SALES
    PHONE_NUMBER_EMPTY(4000, "Số điện thoại không được để trống", HttpStatus.BAD_REQUEST),
    TIME_SALE_EMPTY(4000, "Thời gian tư vấn không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_BATCHES_EMPTY(4000, "Lịch học không được bỏ trống", HttpStatus.BAD_REQUEST),
    COURSES_SALES_DUPLICATED(4000, "Thông tin của bạn đã được lưu, vui lòng không thao tác thêm!", HttpStatus.BAD_REQUEST),
    SALE_NOT_FOUND(4000, "Không tìm thấy thông tin khách hàng cần tư vấn", HttpStatus.NOT_FOUND),
    SALE_STATUS_EMPTY(4000, "Trạng thái tư vấn không được để trống", HttpStatus.BAD_REQUEST),
    SALE_STATUS_INVALID(4000, "Trạng thái tư vấn không hợp lệ", HttpStatus.BAD_REQUEST),

    // NEWS
    NEWS_NOT_FOUND(4000, "Không tìm thấy tin tức", HttpStatus.NOT_FOUND),
    NEWS_DETAIL_NOT_FOUND(4000, "Không tìm thấy nội dung tin tức", HttpStatus.NOT_FOUND),
    NEWS_IMAGE_EMPTY(4000, "Vui lòng chọn ảnh bìa bài viết", HttpStatus.BAD_REQUEST),
    NEWS_DETAIL_EMPTY(4000, "Bài viết phải có ít nhất 1 đoạn nội dung", HttpStatus.BAD_REQUEST),

    // FLASHCARD
    FLASHCARD_INVALID(4000, "Bạn không thể làm bộ thẻ của người khác", HttpStatus.BAD_REQUEST),
    FLASHCARD_NOT_FOUND(4000, "Không tìm thấy bộ thẻ", HttpStatus.BAD_REQUEST),
    CARD_ITEM_NOT_FOUND(4000, "Không tìm thấy thẻ", HttpStatus.BAD_REQUEST),
    CARD_SET_ID_EMPTY(4000, "Mã bộ thẻ không được để trống", HttpStatus.BAD_REQUEST),
    CARD_SET_NAME_EMPTY(4000, "Tên bộ thẻ không được để trống", HttpStatus.BAD_REQUEST),
    CARD_SET_LEVEL_EMPTY(4000, "Cấp độ bộ thẻ không được để trống", HttpStatus.BAD_REQUEST),
    CARD_SET_LEVEL_INVALID(4000, "Cấp độ bộ thẻ chỉ được là N1, N2, N3, N4 hoặc N5", HttpStatus.BAD_REQUEST),
    CARD_ITEM_LIST_EMPTY(4000, "Bộ thẻ phải có ít nhất 1 thẻ", HttpStatus.BAD_REQUEST),
    CARD_ITEM_ID_EMPTY(4000, "Mã thẻ không được để trống", HttpStatus.BAD_REQUEST),
    CARD_ITEM_WORD_EMPTY(4000, "Từ vựng không được để trống", HttpStatus.BAD_REQUEST),
    CARD_ITEM_HIRAGANA_EMPTY(4000, "Cách đọc không được để trống", HttpStatus.BAD_REQUEST),
    CARD_ITEM_MEANING_EMPTY(4000, "Nghĩa của từ không được để trống", HttpStatus.BAD_REQUEST),
    CARD_ITEM_TYPE_EMPTY(4000, "Loại từ không được để trống", HttpStatus.BAD_REQUEST),
    FLASHCARD_FIELD_TOO_LONG(4000, "Nội dung không được vượt quá 255 ký tự", HttpStatus.BAD_REQUEST),
    CARD_SET_KIND_INVALID(4000, "Loại bộ thẻ không hợp lệ cho thao tác này", HttpStatus.BAD_REQUEST),
    CARD_QUESTION_DUPLICATED(4000, "Câu hỏi đã có trong bộ thẻ này", HttpStatus.CONFLICT),
    CARD_QUESTION_NOT_FOUND(4000, "Câu hỏi không có trong bộ thẻ", HttpStatus.BAD_REQUEST),
    CARD_QUESTION_MODE_INVALID(4000, "Chế độ ôn tập chỉ được là all hoặc unmastered", HttpStatus.BAD_REQUEST),
    EXAM_ATTEMPT_ID_EMPTY(4000, "Mã phiên thi không được để trống", HttpStatus.BAD_REQUEST),
    EXAM_ATTEMPT_NOT_SUBMITTED(4000, "Chỉ lưu được câu hỏi của bài thi đã nộp", HttpStatus.BAD_REQUEST),

    // LEARNING
    GRAMMAR_NOT_FOUND(4000, "Không tìm thấy ngữ pháp", HttpStatus.NOT_FOUND),
    KANJI_NOT_FOUND(4000, "Không tìm thấy Hán tự (Kanji)", HttpStatus.NOT_FOUND),
    VOCABULARY_NOT_FOUND(4000, "Không tìm thấy từ vựng", HttpStatus.NOT_FOUND),
    LEARNING_LEVEL_EMPTY(4000, "Cấp độ không được để trống", HttpStatus.BAD_REQUEST),
    LEARNING_MEANING_EMPTY(4000, "Nghĩa không được để trống", HttpStatus.BAD_REQUEST),
    GRAMMAR_STRUCTURE_EMPTY(4000, "Cấu trúc ngữ pháp không được để trống", HttpStatus.BAD_REQUEST),
    KANJI_CHARACTER_EMPTY(4000, "Hán tự không được để trống", HttpStatus.BAD_REQUEST),
    COMPOUND_WORD_KANJI_EMPTY(4000, "Từ ghép Kanji không được để trống", HttpStatus.BAD_REQUEST),
    VOCABULARY_HIRAGANA_EMPTY(4000, "Hiragana không được để trống", HttpStatus.BAD_REQUEST),

    ;
    private int code;
    private String message;
    private HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
