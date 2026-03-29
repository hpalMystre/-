package com.yc.virtualgoodsapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yc.virtualgoodsapi.entity.Product;

import java.util.List;

public interface ProductService extends IService<Product> {
    List<Product> getProductListWithCache();
}
