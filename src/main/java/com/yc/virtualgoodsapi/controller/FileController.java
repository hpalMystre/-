package com.yc.virtualgoodsapi.controller;

import com.yc.virtualgoodsapi.common.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.UUID;
@CrossOrigin
@RestController
@RequestMapping("/api/file")
public class FileController {

    // 💡 提示：这里改写成你电脑上真实存在的文件夹路径！
    private String uploadPath = "D:/v-shop-images/";

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return Result.error("文件不能为空");

        try {
            // 1. 确保文件夹存在
            File folder = new File(uploadPath);
            if (!folder.exists()) folder.mkdirs();

            // 2. 生成一个随机文件名，防止重名覆盖
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + suffix;

            // 3. 保存文件到硬盘
            file.transferTo(new File(folder, fileName));

            // 4. 返回图片的访问路径（这里我们简单返回文件名）
            // 稍后我们会配置静态资源映射，让这个路径能直接在浏览器打开
            return Result.success("/images/" + fileName);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}