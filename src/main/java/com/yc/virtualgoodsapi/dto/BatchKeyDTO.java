package com.yc.virtualgoodsapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "批量导入卡密参数")
public class BatchKeyDTO {

    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @Schema(description = "卡密列表", example = "[\"CARD-001\", \"CARD-002\", \"CARD-003\"]")
    private List<String> keys;

    // 手动生成 Getter 和 Setter
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public List<String> getKeys() { return keys; }
    public void setKeys(List<String> keys) { this.keys = keys; }
}