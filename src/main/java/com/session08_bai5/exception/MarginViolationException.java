package com.session08_bai5.exception;

/**
 * Ném ra khi giá đặt lệnh lệch quá 7% so với giá tham chiếu (100.0).
 */
public class MarginViolationException extends RuntimeException {

    public MarginViolationException(String message) {
        super(message);
    }
}
