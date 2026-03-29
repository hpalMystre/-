package com.yc.virtualgoodsapi.service;

import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
@Slf4j
public class SmartPricingTask {
    @Autowired
    private ProductMapper productMapper;

    private static final BigDecimal MAX_PRICE = new BigDecimal("9999.00");
    private static final BigDecimal MIN_PRICE = new BigDecimal("9.90");

    @Scheduled(fixedRate = 60000)
    public void adjustPrices() {
        List<Product> products = productMapper.selectList(null);
        for (Product product : products) {
            BigDecimal oldPrice = product.getPrice();

            // 先修正已经超出范围的价格
            if (oldPrice.compareTo(MAX_PRICE) > 0) {
                product.setPrice(MAX_PRICE);
                productMapper.updateById(product);
                log.warn("⚠️ 价格修正：商品【{}】价格 {} 超出上限，已重置为 {}",
                        product.getTitle(), oldPrice, MAX_PRICE);
                continue;
            }

            // 策略：库存少于 10 且浏览量大于 100 时，涨价 10%
            if (product.getStock() < 10 && product.getViews() > 100) {
                BigDecimal newPrice = oldPrice
                        .multiply(new BigDecimal("1.1"))
                        .setScale(2, RoundingMode.HALF_UP);

                // 价格上限保护
                if (newPrice.compareTo(MAX_PRICE) > 0) {
                    newPrice = MAX_PRICE;
                }

                if (newPrice.compareTo(oldPrice) > 0) {
                    product.setPrice(newPrice);
                    product.setViews(0); // 重置热度，防止连环涨价
                    productMapper.updateById(product);
                    log.info("🚀 AI 自动定价：商品【{}】需求旺盛，价格从 {} 调至 {}",
                            product.getTitle(), oldPrice, newPrice);
                }
            }
        }
    }
}
