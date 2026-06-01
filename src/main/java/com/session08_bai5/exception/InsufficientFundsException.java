package com.session08_bai5.exception;

/**
 * Ném ra khi số dư tài khoản không đủ để thực hiện lệnh mua.
 */
public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
