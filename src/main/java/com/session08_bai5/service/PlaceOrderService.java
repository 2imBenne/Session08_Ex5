package com.session08_bai5.service;

import com.session08_bai5.dto.StockOrderRequest;
import com.session08_bai5.entity.StockOrder;
import com.session08_bai5.exception.MarginViolationException;
import com.session08_bai5.repository.StockOrderRepository;
import org.springframework.stereotype.Service;

/**
 * Core Business Logic - PlaceOrderService.
 *
 * Lớp này CHỈ chứa logic tính toán khớp lệnh:
 *   1. Kiểm tra biên độ giá (7% so với giá tham chiếu 100.0).
 *   2. Lưu lệnh vào database nếu hợp lệ.
 *
 * Tất cả các bước kiểm tra điều kiện tiên quyết (thời gian, số dư, ghi log)
 * được xử lý hoàn toàn bởi chuỗi Aspect bên ngoài theo thứ tự:
 *   @Order(1) LoggingAspect  -> @Order(2) TradingTimeAspect -> @Order(3) BalanceValidationAspect
 */
@Service
public class PlaceOrderService {

    private static final double REFERENCE_PRICE = 100.0;
    private static final double MAX_MARGIN_PERCENT = 0.07; // 7%

    private final StockOrderRepository stockOrderRepository;

    public PlaceOrderService(StockOrderRepository stockOrderRepository) {
        this.stockOrderRepository = stockOrderRepository;
    }

    /**
     * Đặt lệnh mua/bán chứng khoán.
     *
     * @param request  thông tin lệnh đặt từ client
     * @param username tên người dùng (lấy từ header X-User)
     * @return StockOrder đã được lưu thành công vào database
     * @throws MarginViolationException nếu giá lệch quá 7% so với giá tham chiếu
     */
    public StockOrder placeOrder(StockOrderRequest request, String username) {
        // Kiểm tra biên độ giá: |price - referencePrice| / referencePrice > 7%
        double deviation = Math.abs(request.getPrice() - REFERENCE_PRICE) / REFERENCE_PRICE;
        if (deviation > MAX_MARGIN_PERCENT) {
            throw new MarginViolationException(
                    String.format("Giá đặt lệnh %.2f lệch %.2f%% so với giá tham chiếu %.2f (tối đa 7%%).",
                            request.getPrice(), deviation * 100, REFERENCE_PRICE)
            );
        }

        // Lưu lệnh vào database
        StockOrder order = new StockOrder(
                request.getStockCode(),
                request.getQuantity(),
                request.getPrice(),
                request.getOrderType()
        );
        return stockOrderRepository.save(order);
    }
}
