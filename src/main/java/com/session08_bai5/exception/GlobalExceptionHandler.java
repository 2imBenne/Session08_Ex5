package com.session08_bai5.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global Exception Handler - Xử lý tập trung tất cả các ngoại lệ nghiệp vụ.
 *
 * Tất cả các exception từ chuỗi Aspect và Service đều được bắt tại đây
 * và trả về HTTP 400 Bad Request kèm thông điệp chi tiết dạng JSON.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Xử lý MarketClosedException - ném ra bởi TradingTimeAspect (@Order 2).
     * Trả về 400 Bad Request kèm thông điệp thời gian giao dịch.
     */
    @ExceptionHandler(MarketClosedException.class)
    public ResponseEntity<Map<String, Object>> handleMarketClosedException(MarketClosedException ex) {
        return buildErrorResponse("Market Closed", ex.getMessage());
    }

    /**
     * Xử lý InsufficientFundsException - ném ra bởi BalanceValidationAspect (@Order 3).
     * Trả về 400 Bad Request kèm thông điệp số dư không đủ.
     */
    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientFundsException(InsufficientFundsException ex) {
        return buildErrorResponse("Insufficient Funds", ex.getMessage());
    }

    /**
     * Xử lý MarginViolationException - ném ra bởi PlaceOrderService (Core Business).
     * Trả về 400 Bad Request kèm thông điệp vi phạm biên độ giá.
     */
    @ExceptionHandler(MarginViolationException.class)
    public ResponseEntity<Map<String, Object>> handleMarginViolationException(MarginViolationException ex) {
        return buildErrorResponse("Margin Violation", ex.getMessage());
    }

    /**
     * Xử lý tất cả các ngoại lệ không mong đợi còn lại.
     * Trả về 500 Internal Server Error.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", 500);
        body.put("error", "Internal Server Error");
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    /**
     * Helper method xây dựng response body chuẩn cho HTTP 400 Bad Request.
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(String errorType, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", errorType);
        body.put("message", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
