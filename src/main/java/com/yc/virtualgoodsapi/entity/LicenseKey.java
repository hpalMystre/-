package com.yc.virtualgoodsapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("license_key") // 对应数据库的卡密表
public class LicenseKey {

    @TableId(type = IdType.AUTO) // 核心！告诉框架这是自增主键
    private Long keyId;

    private Long productId;
    @TableField("code")// 属于哪个商品
    private String keyValue; // 卡密真正的内容 (比如：A1B2-C3D4)
    private Integer status; // 状态：0未使用，1已使用
    private Long orderId; // 卖出后绑定的订单ID，方便追溯

    // --- 下面是手动生成的 Getter 和 Setter ---
    public Long getKeyId() { return keyId; }
    public void setKeyId(Long keyId) { this.keyId = keyId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getKeyValue() { return keyValue; }
    public void setKeyValue(String keyValue) { this.keyValue = keyValue; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
}