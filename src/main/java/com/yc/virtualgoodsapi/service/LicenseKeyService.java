package com.yc.virtualgoodsapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yc.virtualgoodsapi.dto.BatchKeyDTO;
import com.yc.virtualgoodsapi.entity.LicenseKey;
import org.springframework.stereotype.Service;

@Service
public interface LicenseKeyService extends IService<LicenseKey> {
    // 批量导入卡密核心方法
    void batchAddKeys(BatchKeyDTO dto);
}
