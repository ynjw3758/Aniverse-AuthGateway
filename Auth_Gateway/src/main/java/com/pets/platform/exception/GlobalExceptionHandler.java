package com.pets.platform.exception;

import org.apache.ibatis.javassist.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;


@RestControllerAdvice
public class GlobalExceptionHandler {
	
	private Logger logger = LoggerFactory.getLogger(this.getClass());

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponse> handleCustomException(CustomException ex) {
       
        ErrorCode ec = ex.getErrorCode();

        ErrorResponse response = new ErrorResponse(
            ec.getCode(),        // HTTP status
            ec.getErrorCode(),   // "E0001"
            ec.getMessage()      // message
        );

        return ResponseEntity.status(ec.getCode()).body(response);
    }
    
    // JSON 파싱 에러 (형식 불일치, key 누락 등)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonParse(HttpMessageNotReadableException ex) {
    	
        ErrorResponse error = new ErrorResponse(400, "E0010", "입력값이 올바르지 않습니다.");
        return ResponseEntity.badRequest().body(error);
    }

    // @Valid 유효성 검사 실패
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        ErrorResponse error = new ErrorResponse(400, "E0012", "필수 입력값이 누락되었거나 형식이 올바르지 않습니다.");
        return ResponseEntity.badRequest().body(error);
    }

    // 파라미터 타입 불일치
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ErrorResponse error = new ErrorResponse(400, "E0013", "요청 파라미터 형식이 잘못되었습니다.");
        return ResponseEntity.badRequest().body(error);
    }
    
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
    	logger.info("test");
        ErrorResponse error = new ErrorResponse(
            415,
            "E0014",  // 너가 지정한 에러 코드 체계에 따라
            "지원하지 않는 Content-Type 형식입니다."
        );
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(error);
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorResponse> handleMissingRequestPart(MissingServletRequestPartException ex) {
        ErrorResponse error = new ErrorResponse(
            400,
            "E0015",
            "필수 multipart 파트가 누락되었습니다: " + ex.getRequestPartName()
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        ErrorResponse error = new ErrorResponse(
            413,
            "E0016",
            "업로드 가능한 파일 크기를 초과했습니다."
        );
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(error);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> handleMultipartException(MultipartException ex) {
        ErrorResponse error = new ErrorResponse(
            400,
            "E0017",
            "multipart/form-data 요청 형식이 올바르지 않습니다."
        );
        return ResponseEntity.badRequest().body(error);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleOtherException(Exception ex) {
        logger.error("Unhandled request exception", ex);
        ErrorCode ec = ErrorCode.INTERNAL_SERVER_ERROR;

        ErrorResponse response = new ErrorResponse(
            ec.getCode(),        // 500
            ec.getErrorCode(),   // "E9999"  ✅ String
            ec.getMessage()      // "서버 내부 오류..."
        );

        return ResponseEntity.status(ec.getCode()).body(response);
    }
	
 
  

}
