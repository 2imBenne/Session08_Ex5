package com.session08_bai5.controller;

import com.session08_bai5.dto.StockOrderRequest;
import com.session08_bai5.entity.StockOrder;
import com.session08_bai5.service.PlaceOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller xử lý các endpoint liên quan đến đặt lệnh chứng khoán.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final PlaceOrderService placeOrderService;

    public OrderController(PlaceOrderService placeOrderService) {
        this.placeOrderService = placeOrderService;
    }

    /**
     * POST /api/orders/place
     * Header: X-User (tên người dùng)
     * Body: StockOrderRequest JSON
     *
     * Luồng xử lý (theo thứ tự @Order của Aspect):
     *   1. LoggingAspect      (@Order 1) -> ghi log thông tin lệnh
     *   2. TradingTimeAspect  (@Order 2) -> kiểm tra khung giờ giao dịch
     *   3. BalanceValidation  (@Order 3) -> kiểm tra số dư tài khoản
     *   4. PlaceOrderService             -> kiểm tra biên độ giá + lưu DB
     */
    @PostMapping("/place")
    public ResponseEntity<?> placeOrder(
            @RequestHeader("X-User") String username,
            @Valid @RequestBody StockOrderRequest request) {

        // Bẫy quy định lô giao dịch: quantity phải là bội số của 100
        if (request.getQuantity() % 100 != 0) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", 400);
            error.put("error", "Lot Size Violation");
            error.put("message", "Khối lượng đặt lệnh phải là bội số của 100. Giá trị không hợp lệ: " + request.getQuantity());
            return ResponseEntity.badRequest().body(error);
        }

        StockOrder savedOrder = placeOrderService.placeOrder(request, username);

        Map<String, Object> response = new HashMap<>();
        response.put("status", 200);
        response.put("message", "Đặt lệnh thành công!");
        response.put("orderId", savedOrder.getId());
        response.put("stockCode", savedOrder.getStockCode());
        response.put("quantity", savedOrder.getQuantity());
        response.put("price", savedOrder.getPrice());
        response.put("orderType", savedOrder.getOrderType());

        return ResponseEntity.ok(response);
    }

    /**
     * Xử lý lỗi validation của @Valid (MethodArgumentNotValidException)
     * trực tiếp trong Controller cho các lỗi @Pattern, @NotBlank, @Positive, ...
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put("status", 400);
        errors.put("error", "Validation Failed");

        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        errors.put("details", fieldErrors);
        return ResponseEntity.badRequest().body(errors);
    }
}
