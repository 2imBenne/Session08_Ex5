package com.session08_bai5.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * LoggingAspect - @Order(1): Ưu tiên cao nhất trong chuỗi Aspect.
 *
 * Ghi nhận thông tin thô của lệnh đặt vào Console hệ thống
 * ngay khi request vừa chạm vào tầng Service (trước tất cả các Aspect còn lại).
 */
@Aspect
@Order(1)
@Component
public class LoggingAspect {

    /**
     * Pointcut: áp dụng cho method placeOrder trong PlaceOrderService.
     */
    @Before("execution(* com.session08_bai5.service.PlaceOrderService.placeOrder(..))")
    public void logRawOrderInfo(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        System.out.println("============================================================");
        System.out.println("[LoggingAspect] Nhận được yêu cầu đặt lệnh mới:");
        System.out.println("[LoggingAspect]   Phương thức: " + joinPoint.getSignature().toShortString());
        if (args.length > 0) {
            System.out.println("[LoggingAspect]   Thông tin lệnh: " + args[0]);
        }
        if (args.length > 1) {
            System.out.println("[LoggingAspect]   Người dùng (X-User): " + args[1]);
        }
        System.out.println("[LoggingAspect] Bắt đầu xử lý chuỗi kiểm duyệt Aspect...");
        System.out.println("============================================================");
    }
}
