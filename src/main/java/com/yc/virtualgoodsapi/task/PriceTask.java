package com.yc.virtualgoodsapi.task;

import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
@Slf4j
public class PriceTask {

    @Autowired
    private ProductService productService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 🔥 每隔 1 分钟执行一次检测 (答辩演示专用频率，实际商业环境一般设置为 1 小时)
    @Scheduled(fixedRate = 60000)
    @Transactional(rollbackFor = Exception.class) // 加上事务注解，保证批量更新的原子性
    public void autoAdjustPrice() {
        List<Product> products = productService.list();
        boolean changed = false;

        for (Product product : products) {
            BigDecimal oldPrice = product.getPrice();
            boolean needUpdate = false;

            // 📈 策略1：供不应求（库存 < 5 且 浏览量 > 3），涨价 10%
            if (product.getStock() < 5 && product.getViews() > 3) {
                // 计算新价格，并保留两位小数，四舍五入
                BigDecimal newPrice = oldPrice.multiply(new BigDecimal("1.10")).setScale(2, RoundingMode.HALF_UP);

                // 🛑 终极防线：防止无限通货膨胀！
                // 如果你的数据库还没加 max_price 字段，这里用一个硬编码兜底（比如虚拟商品单价绝不能超过 9999 元）
                BigDecimal absoluteMax = new BigDecimal("9999.00");
                if (newPrice.compareTo(absoluteMax) > 0) {
                    newPrice = absoluteMax;
                }

                if (newPrice.compareTo(oldPrice) > 0) {
                    product.setPrice(newPrice);
                    product.setViews(0); // 重置近期热度，防止连环涨价
                    needUpdate = true;
                    log.info("🚀 [AI 智能涨价] 商品【{}】需求过旺，价格从 {} 调至 {}", product.getTitle(), oldPrice, newPrice);
                }
            }
            // 📉 策略2：滞销清仓（库存 > 50 且 浏览量 < 5），降价 5% 促销 (让系统更丰满)
            else if (product.getStock() > 50 && product.getViews() < 5) {
                BigDecimal newPrice = oldPrice.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);

                // 🛑 保底防线：防止亏本！(最低不能低于 9.9 元)
                BigDecimal absoluteMin = new BigDecimal("9.90");
                if (newPrice.compareTo(absoluteMin) < 0) {
                    newPrice = absoluteMin;
                }

                if (newPrice.compareTo(oldPrice) < 0) {
                    product.setPrice(newPrice);
                    product.setViews(0); // 重置近期热度
                    needUpdate = true;
                    log.info("📉 [AI 智能降价] 商品【{}】滞销，价格从 {} 降至 {}", product.getTitle(), oldPrice, newPrice);
                }
            }

            // 💾 如果有价格变动，提交更新
            if (needUpdate) {
                productService.updateById(product);
                changed = true;
            }
        }

        // 🧹 统一清理缓存
        // 如果有任何一个商品价格变动了，必须清除 Redis 大厅缓存，让买家刷新看到最新价格！
        if (changed) {
            redisTemplate.delete("product:list:all");
            log.info("🧹 [Redis 缓存刷新] 大厅商品价格已发生智能调度，缓存已清除");
        }
    }
}