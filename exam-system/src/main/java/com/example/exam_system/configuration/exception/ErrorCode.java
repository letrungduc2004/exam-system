package com.example.exam_system.configuration.exception;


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

    // SECURITY
    UNAUTHORIZED(2000, "phiên đăng nhập của bạn đã hết hạn", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(2000, "vui lòng xác minh danh tính", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(2001, "bạn không có quyền truy cập(access denied)", HttpStatus.FORBIDDEN),
    TOKEN_EXPIRED(2002, "token đã hết hạn", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN(2003, "Invalid token", HttpStatus.UNAUTHORIZED),
    TOKEN_EMPTY(2003, "token không được để trống", HttpStatus.BAD_REQUEST),
    PASSWORD_NOT_VALID(2004, "mật khẩu hoặc tài khoản không khớp", HttpStatus.UNAUTHORIZED),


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

    // ACCOUNT
    USERNAME_PASSWORD_NOT_FOUND(4000, "Tên tài khoản hoặc mật khẩu không khớp", HttpStatus.NOT_FOUND),
    MAIL_NOT_FOUND(4000, "Email của bạn không tồn tại", HttpStatus.NOT_FOUND),
    OTP_EMPTY(4000, "Mã OTP không được để trống", HttpStatus.BAD_REQUEST),
    OTP_INVALID(4000, "Mã OTP không khớp", HttpStatus.BAD_REQUEST),
    OTP_EXPIRATION_TIME(4000, "Mã OTP đã hết hiệu lực", HttpStatus.BAD_REQUEST),

    // ORDER
    ORDER_NOT_FOUND(4000, "Không tìm thấy mã đơn hàng", HttpStatus.NOT_FOUND),
    PAYMENT_INVALID(4000, "Giao dịch không hợp lệ", HttpStatus.BAD_REQUEST),


    // COURSES
    COURSES_NOT_FOUND(4000, "Khóa học không tồn tại", HttpStatus.NOT_FOUND),
    COURSES_EMPTY(4000, "Khóa học không được bỏ trống", HttpStatus.BAD_REQUEST),

    // BATCHES (Course_Schedule)
    COURSES_BATCHES_NOT_FOUND(4000, "Không tìm thấy thông tin lịch học", HttpStatus.NOT_FOUND),

    // SALES
    PHONE_NUMBER_EMPTY(4000, "Số điện thoại không được để trống", HttpStatus.BAD_REQUEST),
    TIME_SALE_EMPTY(4000, "Thời gian tư vấn không được để trống", HttpStatus.BAD_REQUEST),
    COURSES_BATCHES_EMPTY(4000, "Lịch học không được bỏ trống", HttpStatus.BAD_REQUEST),
    COURSES_SALES_DUPLICATED(4000, "Thông tin của bạn đã được lưu, vui lòng không thao tác thêm!", HttpStatus.BAD_REQUEST),

    // NEWS
    NEWS_NOT_FOUND(4000, "Không tìm thấy tin tức", HttpStatus.NOT_FOUND),
    NEWS_DETAIL_NOT_FOUND(4000, "Không tìm thấy nội dung tin tức", HttpStatus.NOT_FOUND),

    // FLASHCARD
    FLASHCARD_INVALID(4000, "Bạn không thể làm bộ thẻ của người khác", HttpStatus.BAD_REQUEST),
    FLASHCARD_NOT_FOUND(4000, "Không tìm thấy bộ thẻ", HttpStatus.BAD_REQUEST),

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
