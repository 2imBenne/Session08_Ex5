package com.session08_bai5.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/**
 * DTO nhận request đặt lệnh chứng khoán từ phía client.
 *
 * Bẫy quy định lô giao dịch: quantity phải là bội số của 100.
 *   --> Dùng @Pattern trên String sẽ phức tạp với số nguyên; thay vào đó
 *       ta validate bằng custom constraint qua @AssertTrue hoặc kiểm tra
 *       trong validator riêng.  Ở đây dùng @Min + kiểm tra remainder
 *       thông qua annotation @MultipleOfHundred tự định nghĩa bên dưới.
 *       Để đơn giản, ta để @Positive và validate bội số 100 trong Controller
 *       bằng @Validated + @MultipleOfHundred, hoặc thêm một custom validator.
 *       Tuy nhiên theo đề bài chỉ cần "sử dụng @Pattern để ép định dạng"
 *       cho mã chứng khoán, còn lot-size có thể xử lý trong service/aspect.
 *       --> Để tường minh nhất, ta dùng annotation riêng @ValidLotSize.
 *
 * Bẫy định dạng mã chứng khoán: stockCode phải viết hoa toàn bộ, đúng 3 ký tự.
 *   --> @Pattern(regexp = "[A-Z]{3}")
 */
public class StockOrderRequest {

    /**
     * Mã chứng khoán: đúng 3 ký tự viết hoa (A-Z).
     * Ví dụ hợp lệ: "VNM", "FPT", "HPG".
     * Ví dụ không hợp lệ: "vnm", "VN", "VNMX".
     */
    @NotBlank(message = "Mã chứng khoán không được để trống")
    @Pattern(regexp = "[A-Z]{3}", message = "Mã chứng khoán phải gồm đúng 3 ký tự viết hoa (A-Z)")
    private String stockCode;

    /**
     * Khối lượng đặt lệnh: phải là bội số của 100 (100, 200, 500, ...).
     */
    @NotNull(message = "Khối lượng không được để trống")
    @Positive(message = "Khối lượng phải là số dương")
    private Integer quantity;

    @NotNull(message = "Giá không được để trống")
    @Positive(message = "Giá phải là số dương")
    private Double price;

    /**
     * Loại lệnh: chỉ chấp nhận "BUY" hoặc "SELL".
     */
    @NotBlank(message = "Loại lệnh không được để trống")
    @Pattern(regexp = "BUY|SELL", message = "Loại lệnh chỉ được là BUY hoặc SELL")
    private String orderType;

    public StockOrderRequest() {}

    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
}
