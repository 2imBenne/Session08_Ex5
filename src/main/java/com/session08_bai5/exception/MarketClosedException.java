package com.session08_bai5.exception;

/**
 * Ném ra khi đặt lệnh ngoài khung giờ giao dịch (09:00 - 15:00).
 */
public class MarketClosedException extends RuntimeException {

    public MarketClosedException(String message) {
        super(message);
    }
}
