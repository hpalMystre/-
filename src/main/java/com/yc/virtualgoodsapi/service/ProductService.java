package com.yc.virtualgoodsapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yc.virtualgoodsapi.entity.Product;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductService extends IService<Product> {
    List<Product> getProductListWithCache();
}
