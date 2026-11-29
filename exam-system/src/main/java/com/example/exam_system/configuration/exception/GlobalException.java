package com.example.exam_system.configuration.exception;

import com.example.exam_system.common.dto.APIResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;


@Slf4j
@ControllerAdvice
public class GlobalException {

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<APIResponse> exception(Exception e) {
        log.error("Bắt lỗi Controller Advice " + e.getMessage());
        e.printStackTrace();
        ErrorCode error = ErrorCode.SYSTEM_ERROR;
        APIResponse response = APIResponse.builder()
                .code(error.getCode())
                .message(error.getMessage())
                .build();
        return ResponseEntity.status(error.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(value = AppException.class)
    public ResponseEntity<APIResponse> appException(AppException ap) {
        ErrorCode errorCode = ap.getErrorCode();
        APIResponse response = APIResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<APIResponse> methodArgument(MethodArgumentNotValidException exception) {
        String keyException = exception.getFieldError().getDefaultMessage();
        ErrorCode errorCode = ErrorCode.valueOf(keyException);
        APIResponse response = APIResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    // Bắt lỗi sai kiểu tham số trên URL (vd: publicId không phải UUID)
    // body JSON không đọc được (vd: UUID sai định dạng trong request)
    // và request multipart thiếu part bắt buộc
    @ExceptionHandler(value = {MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class,
            MissingServletRequestPartException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<APIResponse> invalidRequest(Exception exception) {
        log.error("Request không hợp lệ: " + exception.getMessage());
        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        APIResponse response = APIResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    // Bắt lỗi gọi sai HTTP method (vd: PUT vào endpoint chỉ có GET) -> 405 thay vì 500
    @ExceptionHandler(value = HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<APIResponse> methodNotSupported(HttpRequestMethodNotSupportedException exception) {
        log.error("HTTP method không được hỗ trợ: " + exception.getMessage());
        ErrorCode errorCode = ErrorCode.OPERATION_NOT_ALLOWED;
        APIResponse response = APIResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    // Bắt lỗi thiếu/sai Content-Type (vd: không gửi application/json) -> 415 thay vì 500
    @ExceptionHandler(value = HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<APIResponse> mediaTypeNotSupported(HttpMediaTypeNotSupportedException exception) {
        log.error("Content-Type không được hỗ trợ: " + exception.getMessage());
        ErrorCode errorCode = ErrorCode.MEDIA_TYPE_NOT_SUPPORTED;
        APIResponse response = APIResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    // Bắt lỗi URL không khớp endpoint nào (vd: thiếu id "/admin/exams/{id}/questions/") -> 404 thay vì 500
    @ExceptionHandler(value = {NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<APIResponse> resourceNotFound(Exception exception) {
        log.error("Không tìm thấy endpoint: " + exception.getMessage());
        ErrorCode errorCode = ErrorCode.RESOURCE_NOT_FOUND;
        APIResponse response = APIResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    // Bắt lỗi 403 từ @PreAuthorize / Method Security
    @ExceptionHandler(value = AccessDeniedException.class)
    public ResponseEntity<APIResponse> accessDenied(AccessDeniedException exception) {
        log.error("Lỗi 403 đi vào global exception");
        ErrorCode errorCode = ErrorCode.FORBIDDEN;
        APIResponse apiResponse = APIResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(apiResponse);
    }

}
