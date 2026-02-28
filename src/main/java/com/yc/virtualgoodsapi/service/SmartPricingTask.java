package com.yc.virtualgoodsapi.service;

import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Slf4j
public class SmartPricingTask {
    @Autowired
    private ProductMapper productMapper;

    // 每分钟执行一次检测 [cite: 64]
    @Scheduled(fixedRate = 60000)
    public void adjustPrices() {
        List<Product> products = productMapper.selectList(null);
        for (Product product : products) {
            // 💡 策略：库存少于 10 个，且浏览量大于 100 时，涨价 10% [cite: 52, 80]
            if (product.getStock() < 10 && product.getViews() > 100) {
                BigDecimal oldPrice = product.getPrice();
                BigDecimal newPrice = oldPrice.multiply(new BigDecimal("1.1"));
                product.setPrice(newPrice);
                productMapper.updateById(product);
                log.info("🚀 AI 自动定价：商品【{}】需求旺盛，价格从 {} 调至 {}", 
                         product.getTitle(), oldPrice, newPrice);
            }
        }
    }
}