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

import java.math.BigDecimal;

@Tag(name = "交易核心模块", description = "处理商品购买、扣款、发货逻辑")
@RestController
@RequestMapping("/api/trade")
public class TradeController {

    @Autowired
    private ProductService productService;
    @Autowired
    private UserService userService;
    @Autowired
    private LicenseKeyService licenseKeyService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private com.yc.virtualgoodsapi.service.OrderService orderService;

    @Operation(summary = "购买虚拟商品", description = "包含库存校验、余额扣减、自动发货")
    @PostMapping("/buy")
    // 🔥 毕设答辩超级亮点：开启数据库事务！
    // 只要下面任何一步报错（比如钱不够、网络断了），所有操作全部回滚撤销，绝不吞用户的钱！
    @Transactional(rollbackFor = Exception.class) 
    public Result<String> buyProduct(@RequestParam Long productId, jakarta.servlet.http.HttpServletRequest request) {
        // 1. 获取当前买家 ID
        Long buyerId = ((Number) request.getAttribute("currentUserId")).longValue();

        // 2. 检查商品是否存在及库存
        Product product = productService.getById(productId);
        if (product == null) {
            return Result.error("商品已下架");
        }
        if (product.getStock() <= 0) {
            return Result.error("手慢了，库存不足！");
        }

        // 3. 检查买家余额
        User buyer = userService.getById(buyerId);
        if (buyer.getBalance().compareTo(product.getPrice()) < 0) {
            return Result.error("余额不足，请先充值！");
        }

        // 4. 🔥 核心发货逻辑：从卡密库里提取一张未使用的卡密 (status = 0)
        QueryWrapper<LicenseKey> keyQuery = new QueryWrapper<>();
        keyQuery.eq("product_id", productId)
                .eq("status", 0)
                .last("LIMIT 1"); // 只拿1张
        LicenseKey validKey = licenseKeyService.getOne(keyQuery);
        
        if (validKey == null) {
            return Result.error("系统开小差了，未找到有效卡密，请联系商家补货");
        }

        // --- 开始执行数据变更 (任何报错都会触发回滚) ---

        // --- 开始执行数据变更 (任何报错都会触发回滚) ---

        // 5. 扣减买家余额
        buyer.setBalance(buyer.getBalance().subtract(product.getPrice()));
        userService.updateById(buyer);

        // 6. 扣减商品库存
        product.setStock(product.getStock() - 1);
        productService.updateById(product);

        // 🔥 7. 新增：生成真实的订单记录 (打小票)
        com.yc.virtualgoodsapi.entity.Order order = new com.yc.virtualgoodsapi.entity.Order();
        order.setOrderNo("VSHOP" + System.currentTimeMillis()); // 生成 VSHOP开头的随机订单号
        order.setUserId(buyerId);
        order.setProductId(productId);
        order.setPayAmount(product.getPrice());
        order.setStatus(1); // 状态设为 1 (已支付/已完成)
        orderService.save(order); // 保存订单到数据库

        // 8. 将卡密标记为已售出，并【绑定到刚才生成的订单上】
        validKey.setStatus(1);
        validKey.setOrderId(order.getOrderId()); // 让卡密认主，绑定订单ID
        licenseKeyService.updateById(validKey);

        // 9. 清理商品大厅的 Redis 缓存
        redisTemplate.delete("product:list:all");

        // 10. 交易成功，直接返回提货卡密！
        return Result.success("购买成功！您的专属卡密是：【" + validKey.getKeyValue() + "】");
    }
}