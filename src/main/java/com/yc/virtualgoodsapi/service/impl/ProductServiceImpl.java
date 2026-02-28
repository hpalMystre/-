package com.yc.virtualgoodsapi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.mapper.ProductMapper;
import com.yc.virtualgoodsapi.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @SuppressWarnings("unchecked")
    public List<Product> getProductListWithCache() {
        String cacheKey = "product:list:all";

        // 1. 先查缓存
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);
        if (cachedData != null) {
            System.out.println("⚡ 触发 Redis 缓存，没有查询数据库！");
            List<Product> list = (List<Product>) cachedData;
            // 💡 亮点逻辑：增加浏览量，为智能调价提供数据支持
            this.updateViewsCount(list);
            return list;
        }

        synchronized (this) {
            // 双重检查
            cachedData = redisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                return (List<Product>) cachedData;
            }

            System.out.println("🐢 缓存失效且拿到锁，正在拼命查询 MySQL 数据库...");
            List<Product> dbList = this.list();

            if (dbList == null || dbList.isEmpty()) {
                System.out.println("🛡️ 数据库也是空的，缓存一个空集合防止恶意穿透！");
                redisTemplate.opsForValue().set(cacheKey, dbList, 1, TimeUnit.MINUTES);
            } else {
                // 💡 亮点逻辑：查库时也增加浏览量
                this.updateViewsCount(dbList);
                // 存入缓存 30 分钟
                redisTemplate.opsForValue().set(cacheKey, dbList, 30, TimeUnit.MINUTES);
            }
            return dbList;
        }
    }

    /**
     * 模拟真实流量，增加商品浏览量
     */
    private void updateViewsCount(List<Product> list) {
        if (list != null && !list.isEmpty()) {
            list.forEach(p -> {
                // 确保 views 字段不为 null
                Integer currentViews = p.getViews();
                p.setViews(currentViews == null ? 1 : currentViews + 1);
            });
            this.updateBatchById(list);
        }
    }
}