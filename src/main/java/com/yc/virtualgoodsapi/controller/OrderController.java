package com.yc.virtualgoodsapi.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yc.virtualgoodsapi.common.Result;
import com.yc.virtualgoodsapi.entity.LicenseKey;
import com.yc.virtualgoodsapi.entity.Order;
import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.entity.User;
import com.yc.virtualgoodsapi.service.LicenseKeyService;
import com.yc.virtualgoodsapi.service.OrderService;
import com.yc.virtualgoodsapi.service.ProductService;
import com.yc.virtualgoodsapi.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "订单流水模块", description = "买家看订单，商家看售出，超管看全站")
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired private OrderService orderService;
    @Autowired private UserService userService;
    @Autowired private ProductService productService;
    @Autowired private LicenseKeyService licenseKeyService;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getOrderList(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = ((Number) request.getAttribute("currentUserId")).longValue();
        User currentUser = userService.getById(userId);

        List<Order> orders = new ArrayList<>();

        // 🔥 核心逻辑：根据角色查不同的数据
        if (currentUser.getRole() == 0) {
            // 1. 超管：查询全站所有订单
            orders = orderService.list(new QueryWrapper<Order>().orderByDesc("create_time"));
        } else if (currentUser.getRole() == 1) {
            // 2. 商家：先查出自己所有的商品ID，再去查这些商品卖出的订单
            List<Product> myProducts = productService.list(new QueryWrapper<Product>().eq("merchant_id", userId));
            List<Long> productIds = myProducts.stream().map(Product::getProductId).collect(Collectors.toList());
            if (!productIds.isEmpty()) {
                orders = orderService.list(new QueryWrapper<Order>().in("product_id", productIds).orderByDesc("create_time"));
            }
        } else {
            // 3. 买家：只看自己花钱买的订单
            orders = orderService.list(new QueryWrapper<Order>().eq("user_id", userId).orderByDesc("create_time"));
        }

        // 🌟 组装返回给前端的数据 (把死板的ID换成商品名字和发货卡密)
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Order o : orders) {
            Map<String, Object> map = new HashMap<>();
            map.put("orderNo", o.getOrderNo());
            map.put("payAmount", o.getPayAmount());
            map.put("createTime", o.getCreateTime());

            // 查商品名
            Product p = productService.getById(o.getProductId());
            map.put("productTitle", p != null ? p.getTitle() : "未知商品");

            // 查发货的卡密
            LicenseKey key = licenseKeyService.getOne(new QueryWrapper<LicenseKey>().eq("order_id", o.getOrderId()).last("LIMIT 1"));
            map.put("keyValue", key != null ? key.getKeyValue() : "商家未发货");

            resultList.add(map);
        }

        return Result.success(resultList);
    }
}