package com.session08_bai5.aspect;

import com.session08_bai5.exception.MarketClosedException;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

/**
 * TradingTimeAspect - @Order(2): Ưu tiên thứ hai trong chuỗi Aspect.
 *
 * Kiểm tra thời gian hệ thống hiện tại.
 * Sàn chứng khoán chỉ cho phép đặt lệnh trong khung giờ 09:00 - 15:00.
 * Nếu nằm ngoài khung giờ này, ném ra MarketClosedException.
 */
@Aspect
@Order(2)
@Component
public class TradingTimeAspect {

    private static final LocalTime MARKET_OPEN  = LocalTime.of(9, 0);   // 09:00
    private static final LocalTime MARKET_CLOSE = LocalTime.of(15, 0);  // 15:00

    /**
     * Pointcut: áp dụng cho method placeOrder trong PlaceOrderService.
     */
    @Before("execution(* com.session08_bai5.service.PlaceOrderService.placeOrder(..))")
    public void checkTradingTime() {
        LocalTime now = LocalTime.now();
        System.out.println("[TradingTimeAspect] Thời gian hiện tại: " + now
                + " | Khung giờ giao dịch: " + MARKET_OPEN + " - " + MARKET_CLOSE);

        if (now.isBefore(MARKET_OPEN) || now.isAfter(MARKET_CLOSE)) {
            throw new MarketClosedException(
                    "Sàn chứng khoán hiện đang đóng cửa. Vui lòng đặt lệnh trong khung giờ "
                    + MARKET_OPEN + " - " + MARKET_CLOSE + ". Thời gian hiện tại: " + now
            );
        }

        System.out.println("[TradingTimeAspect] Thời gian hợp lệ. Tiếp tục xử lý...");
    }
}
