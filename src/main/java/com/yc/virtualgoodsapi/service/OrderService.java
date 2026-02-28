package com.yc.virtualgoodsapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yc.virtualgoodsapi.entity.Order;
import com.yc.virtualgoodsapi.vo.OrderVO;
import java.util.List;
import com.yc.virtualgoodsapi.vo.OrderVO;
import org.springframework.stereotype.Service;

@Service
public interface OrderService extends IService<Order> {
    /**
     * 购买虚拟商品核心业务
     * @param userId 购买者的ID (从拦截器里拿)
     * @param productId 要买的商品ID
     * @return 购买成功后，返回真实的卡密字符串给前端
     */
    String purchaseProduct(Long userId, Long productId);
    List<OrderVO> getMyOrders(Long userId);
}
