package com.yc.virtualgoodsapi.task;

import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Slf4j
public class PriceTask {

    @Autowired
    private ProductService productService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 🔥 每隔 1 分钟执行一次检测 [cite: 52, 64]
    @Scheduled(fixedRate = 60000)
    public void autoAdjustPrice() {
        List<Product> products = productService.list();
        boolean changed = false;

        for (Product product : products) {
            // 💡 策略实现：当库存 < 5 且 浏览量 > 20 时，价格上调 10% [cite: 32, 52]
            if (product.getStock() < 5 && product.getViews() > 20) {
                BigDecimal oldPrice = product.getPrice();
                BigDecimal newPrice = oldPrice.multiply(new BigDecimal("1.10"));
                product.setPrice(newPrice);
                
                // 重置浏览量，防止无限涨价
                product.setViews(0); 
                
                productService.updateById(product);
                changed = true;
                log.info("🚀 [AI 智能调价] 商品【{}】需求过旺，价格从 {} 调至 {}", 
                         product.getTitle(), oldPrice, newPrice);
            }
        }

        // 如果有价格变动，必须清除 Redis 缓存，让买家在大厅看到最新价格！
        if (changed) {
            redisTemplate.delete("product:list:all");
        }
    }
}