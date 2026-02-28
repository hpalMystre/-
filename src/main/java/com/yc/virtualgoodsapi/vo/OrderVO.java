package com.yc.virtualgoodsapi.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "订单详情展示对象")
public class OrderVO {
    private String orderNo;     // 订单号
    private String productName; // 商品名称
    private BigDecimal price;   // 支付价格
    private String cardCode;    // 重点：买到的那串卡密内容
    private LocalDateTime time; // 购买时间

    // 手动生成 Getter/Setter (快捷键 Alt + Insert)
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCardCode() { return cardCode; }
    public void setCardCode(String cardCode) { this.cardCode = cardCode; }
    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }
}