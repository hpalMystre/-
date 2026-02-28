package com.yc.virtualgoodsapi.service;

import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.mapper.ProductMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class AiService {
    @Autowired
    private ProductMapper productMapper;

    // 这里填你的 DeepSeek 或 OpenAI API Key
    private String apiKey = "你的API_KEY";
    private String apiUrl = "https://api.deepseek.com/chat/completions";

    public String chat(String userMsg) throws IOException {
        // 1. 获取所有商品信息，让 AI 知道我们在卖什么 [cite: 49]
        List<Product> products = productMapper.selectList(null);
        String context = "你是一个虚拟商品商城的导购。当前商品列表有：" + products.toString() + 
                         "。请根据用户的意图推荐商品，直接给出商品名和理由。";

        // 2. 组装请求体 (标准 OpenAI 格式)
        OkHttpClient client = new OkHttpClient();
        String json = "{" +
                "\"model\": \"deepseek-chat\"," +
                "\"messages\": [" +
                "  {\"role\": \"system\", \"content\": \"" + context + "\"}," +
                "  {\"role\": \"user\", \"content\": \"" + userMsg + "\"}" +
                "]" +
                "}";

        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(apiUrl)
                .post(body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .build();

        try (Response response = client.newCall(request).execute()) {
            return response.body().string(); // 解析返回的 JSON 即可
        }
    }
}