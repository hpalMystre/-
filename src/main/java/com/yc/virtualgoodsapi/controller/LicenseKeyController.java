package com.yc.virtualgoodsapi.controller;

import com.yc.virtualgoodsapi.common.Result;
import com.yc.virtualgoodsapi.dto.BatchKeyDTO;
import com.yc.virtualgoodsapi.service.LicenseKeyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "卡密管理模块", description = "卖家批量上架卡密专用")
@RestController
@RequestMapping("/api/key")
public class LicenseKeyController {

    @Autowired
    private LicenseKeyService licenseKeyService;

    @Operation(summary = "批量导入卡密", description = "传入商品ID和卡密数组，自动增加库存")
    @PostMapping("/batchAdd")
    public Result<String> batchAdd(@RequestBody BatchKeyDTO dto) {
        
        licenseKeyService.batchAddKeys(dto);
        
        return Result.success("太棒了！成功导入 " + dto.getKeys().size() + " 张卡密并同步了库存！");
    }
}