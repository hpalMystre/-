package com.yc.virtualgoodsapi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yc.virtualgoodsapi.common.Result;
import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商品大厅模块", description = "商品展示（已开启高并发 Redis 缓存）")
@RestController // 核心注解！标明这是一个处理 REST 请求的控制器
@RequestMapping("/api/product") // 统一定义这个类下所有接口的路由前缀
public class ProductController {

    @Autowired // 依赖注入，把我们之前写的 Service 实现类自动塞进来
    private ProductService productService;
    @Autowired
    private org.springframework.data.redis.core.RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private com.yc.virtualgoodsapi.service.UserService userService; // 如果没有引入 UserService，记得在这里加上

    @io.swagger.v3.oas.annotations.Operation(summary = "商家获取自己的商品列表", description = "数据隔离：商家只能看自己的，超管可以看全站")
    @GetMapping("/my")
    public Result<List<Product>> getMyProducts(jakarta.servlet.http.HttpServletRequest request) {
        // 1. 从拦截器拿到当前登录的用户ID
        Long currentUserId = ((Number) request.getAttribute("currentUserId")).longValue();

        // 2. 查询当前用户的角色
        com.yc.virtualgoodsapi.entity.User currentUser = userService.getById(currentUserId);

        // 3. 构造查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Product> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();

        if (currentUser.getRole() == 1) {
            // 🔥 核心逻辑：如果是普通商家(role=1)，强行加上条件：只能查 merchant_id 是自己的商品
            queryWrapper.eq("merchant_id", currentUserId);
        }
        // 如果是超管(role=0)，则不加任何条件，直接查全表

        // 4. 返回查询结果 (后台管理接口要求实时性，不走 Redis 缓存)
        List<Product> list = productService.list(queryWrapper);
        return Result.success(list);
    }
    @PostMapping("/update")
    public Result<String> updateProduct(@RequestBody Product product) {
        boolean success = productService.updateById(product);
        if (success) {
            redisTemplate.delete("product:list:all");
            return Result.success("商品更新成功");
        }
        return Result.error("商品更新失败");
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "商品浏览量+1", description = "用户查看商品详情时调用")
    @PostMapping("/view")
    public Result<String> incrementView(@RequestParam Long productId) {
        Product product = productService.getById(productId);
        if (product != null) {
            product.setViews(product.getViews() + 1);
            productService.updateById(product);
            redisTemplate.delete("product:list:all");
        }
        return Result.success("ok");
    }
    @Operation(summary = "获取商品列表", description = "优先从 Redis 缓存读取数据，飞一样的速度！")
    /**
     * 分页查询商品列表
     * 前端请求示例: GET http://localhost:8080/api/product/list?current=1&size=10
     */
    @GetMapping("/list") // 规定使用 HTTP GET 方法访问
    public Result<List<Product>> getList() {
        // 注意，这里不需要验证 Token，因为看商品大厅是所有人都能看的！
        List<Product> list = productService.getProductListWithCache();
        return Result.success(list);
    }
    public Result<Page<Product>> getProductList(
            // @RequestParam 用于接收 URL 问号后面的参数，并设置了默认值，防止前端没传报错
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {

        // 1. 构造 MyBatis-Plus 的分页参数对象 (当前页, 每页条数)
        Page<Product> pageParam = new Page<>(current, size);

        // 2. 调用 Service 的 page() 方法进行查询
        // MyBatis-Plus 会自动执行两条 SQL：
        // 第一条：SELECT COUNT(*) 查总记录数
        // 第二条：SELECT * FROM product LIMIT ?, ? 查当前页数据
        Page<Product> productPage = productService.page(pageParam);

        // 3. 将查询结果装进我们刚刚封装的 Result "信封" 中返回给前端
        return Result.success(productPage);





    }
    @io.swagger.v3.oas.annotations.Operation(summary = "商家新增商品", description = "商家上架新商品，初始库存为0")
    @PostMapping("/add")
    public Result<String> addProduct(@RequestBody Product product, jakarta.servlet.http.HttpServletRequest request) {
        // 1. 获取当前商家的 ID
        Long currentUserId = ((Number) request.getAttribute("currentUserId")).longValue();

        // 2. 🔥 核心逻辑：给新商品打上“商家烙印” (数据隔离的基础)
        product.setMerchantId(currentUserId);

        // 3. 初始化默认值（刚建好肯定没库存，也没人看）
        product.setStock(0);
        product.setViews(0);

        // 4. 保存到数据库
        boolean success = productService.save(product);
        if (success) {
            // 新商品上架了，清理一下大厅的缓存
            redisTemplate.delete("product:list:all");
            return Result.success("商品创建成功！快去上传封面和导入卡密吧！");
        }
        return Result.error("商品创建失败，请稍后再试");
    }
}