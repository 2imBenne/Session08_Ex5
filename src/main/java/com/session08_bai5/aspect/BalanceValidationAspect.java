package com.session08_bai5.aspect;

import com.session08_bai5.dto.StockOrderRequest;
import com.session08_bai5.entity.AccountBalance;
import com.session08_bai5.exception.InsufficientFundsException;
import com.session08_bai5.repository.AccountBalanceRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * BalanceValidationAspect - @Order(3): Ưu tiên thứ ba trong chuỗi Aspect.
 *
 * Quét database MySQL để kiểm tra số dư tiền trong bảng AccountBalance.
 * Nếu cashAvailable < (quantity * price), ném ra InsufficientFundsException.
 */
@Aspect
@Order(3)
@Component
public class BalanceValidationAspect {

    private final AccountBalanceRepository accountBalanceRepository;

    public BalanceValidationAspect(AccountBalanceRepository accountBalanceRepository) {
        this.accountBalanceRepository = accountBalanceRepository;
    }

    /**
     * Pointcut: áp dụng cho method placeOrder trong PlaceOrderService.
     * args(request, username) - bind tham số của method để lấy username và thông tin lệnh.
     */
    @Before("execution(* com.session08_bai5.service.PlaceOrderService.placeOrder(..)) && args(request, username)")
    public void validateAccountBalance(JoinPoint joinPoint, StockOrderRequest request, String username) {
        double requiredAmount = request.getQuantity() * request.getPrice();
        System.out.println("[BalanceValidationAspect] Kiểm tra số dư tài khoản của: " + username);
        System.out.println("[BalanceValidationAspect] Số tiền cần thiết: " + requiredAmount);

        // Truy vấn database MySQL để lấy số dư tài khoản
        Optional<AccountBalance> accountOpt = accountBalanceRepository.findByUsername(username);

        if (accountOpt.isEmpty()) {
            throw new InsufficientFundsException(
                    "Không tìm thấy tài khoản với username: " + username
            );
        }

        AccountBalance account = accountOpt.get();
        double cashAvailable = account.getCashAvailable();
        System.out.println("[BalanceValidationAspect] Số dư hiện tại: " + cashAvailable);

        if (cashAvailable < requiredAmount) {
            throw new InsufficientFundsException(
                    String.format("Số dư không đủ. Cần: %.2f VNĐ, Hiện có: %.2f VNĐ (thiếu: %.2f VNĐ).",
                            requiredAmount, cashAvailable, requiredAmount - cashAvailable)
            );
        }

        System.out.println("[BalanceValidationAspect] Số dư hợp lệ. Tiếp tục xử lý...");
    }
}
