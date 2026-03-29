package com.yc.virtualgoodsapi.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yc.virtualgoodsapi.common.Result;
import com.yc.virtualgoodsapi.entity.LicenseKey;
import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.entity.User;
import com.yc.virtualgoodsapi.service.LicenseKeyService;
import com.yc.virtualgoodsapi.service.ProductService;
import com.yc.virtualgoodsapi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@Tag(name = "交易核心模块", description = "处理商品购买、扣款、发货逻辑")
@RestController
@RequestMapping("/api/trade")
public class TradeController {

    @Autowired private ProductService productService;
    @Autowired private UserService userService;
    @Autowired private LicenseKeyService licenseKeyService;
    @Autowired private RedisTemplate<String, Object> redisTemplate;
    @Autowired private com.yc.virtualgoodsapi.service.OrderService orderService;

    @Operation(summary = "购买虚拟商品", description = "包含库存校验、余额扣减、自动发货")
    @PostMapping("/buy")
    @Transactional(rollbackFor = Exception.class)
    public Result<String> buyProduct(@RequestParam Long productId, jakarta.servlet.http.HttpServletRequest request) {

        // 1. 获取当前买家 ID
        Long buyerId = ((Number) request.getAttribute("currentUserId")).longValue();

        // 2. 检查商品是否存在
        Product product = productService.getById(productId);
        if (product == null) {
            return Result.error("商品已下架");
        }

        // 3. 以卡密表的实际可用数量为准（比 stock 字段更可靠）
        QueryWrapper<LicenseKey> countQuery = new QueryWrapper<>();
        countQuery.eq("product_id", productId).eq("status", 0);
        long availableKeys = licenseKeyService.count(countQuery);
        if (availableKeys <= 0) {
            return Result.error("手慢了，库存不足！");
        }

        // 4. 检查买家余额
        User buyer = userService.getById(buyerId);
        if (buyer == null) {
            return Result.error("用户不存在");
        }
        if (buyer.getBalance().compareTo(product.getPrice()) < 0) {
            return Result.error("余额不足，请先充值！当前余额：" + buyer.getBalance() + "，商品价格：" + product.getPrice());
        }

        // 5. 取出一张可用卡密（加 FOR UPDATE 悲观锁防并发超卖）
        QueryWrapper<LicenseKey> keyQuery = new QueryWrapper<>();
        keyQuery.eq("product_id", productId)
                .eq("status", 0)
                .last("LIMIT 1 FOR UPDATE");
        LicenseKey validKey = licenseKeyService.getOne(keyQuery);
        if (validKey == null) {
            return Result.error("手慢了，库存不足！");
        }

        // 6. 扣减买家余额
        buyer.setBalance(buyer.getBalance().subtract(product.getPrice()));
        userService.updateById(buyer);

        // 7. 同步更新商品库存字段（保持 stock 与卡密表一致）
        product.setStock(Math.max(0, product.getStock() - 1));
        productService.updateById(product);

        // 8. 生成订单
        com.yc.virtualgoodsapi.entity.Order order = new com.yc.virtualgoodsapi.entity.Order();
        order.setOrderNo("VSHOP" + System.currentTimeMillis());
        order.setUserId(buyerId);
        order.setProductId(productId);
        order.setPayAmount(product.getPrice());
        order.setStatus(1);
        orderService.save(order);

        // 9. 标记卡密为已售出并绑定订单
        validKey.setStatus(1);
        validKey.setOrderId(order.getOrderId());
        licenseKeyService.updateById(validKey);

        // 10. 清理 Redis 缓存
        redisTemplate.delete("product:list:all");

        return Result.success("购买成功！您的专属卡密是：【" + validKey.getKeyValue() + "】");
    }
}
