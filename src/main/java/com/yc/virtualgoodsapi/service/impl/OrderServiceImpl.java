package com.yc.virtualgoodsapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yc.virtualgoodsapi.entity.LicenseKey;
import com.yc.virtualgoodsapi.entity.Order;
import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.entity.User;
import com.yc.virtualgoodsapi.mapper.LicenseKeyMapper;
import com.yc.virtualgoodsapi.mapper.OrderMapper;
import com.yc.virtualgoodsapi.mapper.ProductMapper;
import com.yc.virtualgoodsapi.mapper.UserMapper;
import com.yc.virtualgoodsapi.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yc.virtualgoodsapi.vo.OrderVO; // 必须导入刚才建的 VO
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import java.util.List; // 必须导入 List 接口
import java.util.stream.Collectors; // 如果报错 .toList()，可能需要这个

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    // 把我们需要联动的几张表的 Mapper 全都请进来
    @Autowired private UserMapper userMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private LicenseKeyMapper licenseKeyMapper;

    // 🔥 核心注解：开启数据库事务！只要这个方法里抛出了任何 Exception，之前做的所有数据库修改全都会撤销（回滚），保证数据绝对安全！
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String purchaseProduct(Long userId, Long productId) {

        // 1. 查商品：还在不在？还有没有库存？
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStock() <= 0) {
            throw new RuntimeException("商品已下架或库存不足，下手慢啦！");
        }

        // 2. 查用户：余额够不够？
        User user = userMapper.selectById(userId);
        if (user.getBalance().compareTo(product.getPrice()) < 0) {
            throw new RuntimeException("余额不足，请先充值哦！");
        }

        // 3. 抽卡密：从卡密库里找一张该商品对应的、未使用的卡 (status = 0)
        LambdaQueryWrapper<LicenseKey> keyWrapper = new LambdaQueryWrapper<>();
        keyWrapper.eq(LicenseKey::getProductId, productId)
                .eq(LicenseKey::getStatus, 0)
                .last("LIMIT 1"); // 只要一张！
        LicenseKey licenseKey = licenseKeyMapper.selectOne(keyWrapper);

        if (licenseKey == null) {
            throw new RuntimeException("系统异常：库存显示有，但没找到真实卡密，请联系管理员！");
        }

        // ====== 校验全部通过，下面开始真正的“四大神兽”联动修改 ======

        // 4. 扣钱
        user.setBalance(user.getBalance().subtract(product.getPrice()));
        userMapper.updateById(user);

        // 5. 减库存
        product.setStock(product.getStock() - 1);
        productMapper.updateById(product);

        // 6. 生成订单
        Order order = new Order();
        // 用 UUID 随便生成一串独一无二的订单号
        order.setOrderNo(UUID.randomUUID().toString().replace("-", ""));
        order.setUserId(userId);
        order.setProductId(productId);
        order.setPayAmount(product.getPrice());
        order.setStatus(1); // 1 代表订单已完成
        order.setCreateTime(LocalDateTime.now());
        this.save(order); // 保存订单到数据库，MyBatis-Plus 会自动把生成的 orderId 塞回 order 对象里

        // 7. 销毁卡密 (标记为已使用)，并把刚才生成的订单号绑上去留作证据
        licenseKey.setStatus(1);
        licenseKey.setOrderId(order.getOrderId());
        licenseKeyMapper.updateById(licenseKey);

        // ====== 交易圆满完成 ======

        // 8. 把真实卡密字符串返回给用户！
        return licenseKey.getKeyValue();
    }

    @Override
    public List<OrderVO> getMyOrders(Long userId) {
        // 1. 先查出该用户所有的订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId).orderByDesc(Order::getCreateTime);
        List<Order> orderList = this.list(wrapper);

        // 2. 转换为 VO 并补全商品名和卡密 (为了简单，我们用循环查，面试时可以提“以后可以用 SQL Join 优化”)
        return orderList.stream().map(order -> {
            OrderVO vo = new OrderVO();
            vo.setOrderNo(order.getOrderNo());
            vo.setPrice(order.getPayAmount());
            vo.setTime(order.getCreateTime());

            // 查商品名
            Product p = productMapper.selectById(order.getProductId());
            // 如果字段叫 title，就把 getName 改成 getTitle
            if(p != null) vo.setProductName(p.getTitle());

            // 核心：根据 orderId 去卡密表查出当时发的那串 code
            LambdaQueryWrapper<LicenseKey> lkWrapper = new LambdaQueryWrapper<>();
            lkWrapper.eq(LicenseKey::getOrderId, order.getOrderId());
            LicenseKey lk = licenseKeyMapper.selectOne(lkWrapper);
            if(lk != null) vo.setCardCode(lk.getKeyValue());

            return vo;
        }).toList();
    }
}