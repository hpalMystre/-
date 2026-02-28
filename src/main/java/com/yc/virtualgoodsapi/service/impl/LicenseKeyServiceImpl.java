package com.yc.virtualgoodsapi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yc.virtualgoodsapi.dto.BatchKeyDTO;
import com.yc.virtualgoodsapi.entity.LicenseKey;
import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.mapper.LicenseKeyMapper;
import com.yc.virtualgoodsapi.mapper.ProductMapper;
import com.yc.virtualgoodsapi.service.LicenseKeyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LicenseKeyServiceImpl extends ServiceImpl<LicenseKeyMapper, LicenseKey> implements LicenseKeyService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 🔥 又是这个神级注解！保证存卡密和加库存同时成功
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddKeys(BatchKeyDTO dto) {
        if (dto.getKeys() == null || dto.getKeys().isEmpty()) {
            throw new RuntimeException("导入的卡密不能为空！");
        }

        // 1. 检查商品存不存在
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new RuntimeException("找不到对应的商品！");
        }

        // 2. 把传过来的 String 列表，转换成实体类 LicenseKey 的列表
        List<LicenseKey> insertList = dto.getKeys().stream().map(code -> {
            LicenseKey key = new LicenseKey();
            key.setProductId(dto.getProductId());
            key.setKeyValue(code); // 咱们之前修复过的，底层对应数据库的 code 字段
            key.setStatus(0); // 0 代表全新未使用
            return key;
        }).collect(Collectors.toList());

        // 3. 🐮 MyBatis-Plus 的神仙方法：批量插入！比一条一条 save 快无数倍！
        this.saveBatch(insertList);

        // 4. 同步增加商品表里的库存量
        product.setStock(product.getStock() + insertList.size());
        productMapper.updateById(product);

        redisTemplate.delete("product:list:all");
    }
}