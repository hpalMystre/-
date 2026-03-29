package com.yc.virtualgoodsapi.controller;

import com.yc.virtualgoodsapi.common.Result;
import com.yc.virtualgoodsapi.entity.Product;
import com.yc.virtualgoodsapi.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "AI 智能模块", description = "接入 DeepSeek 实现智能导购与客服系统")
@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private ProductService productService;

    // 💡 提示：API Key 已经根据你的配置填入
    private static final String API_KEY = "sk-2c1bb8d51f774e5d80b10f3bea05e042";
    private static final String API_URL = "https://api.deepseek.com/chat/completions";

    @Operation(summary = "AI 全能客服对话", description = "支持智能导购、常见问题自动回复（RAG）")
    @PostMapping("/chat")
    public Result<String> chat(@org.springframework.web.bind.annotation.RequestBody Map<String, String> body) throws IOException {
        String userMessage = body.get("message");

        // 1. 获取动态商品列表（导购上下文）
        List<Product> products = productService.list();
        String productContext = products.stream()
                .map(p -> String.format("【名称：%s, 价格：%.2f, 库存：%d, 描述：%s】",
                        p.getTitle(), p.getPrice(), p.getStock(), p.getDescription()))
                .collect(Collectors.joining("\n"));

        // 🌟 2. 注入静态知识库 (RAG核心：检索增强生成)
        // 这里模拟从数据库或配置文件中读取的常见问题
        String faqContext = "【商城官方须知】：\n" +
                "1. 发货时间：本商城采用全自动发货系统，支付成功后秒发，请在“我的订单”页查看卡密 [cite: 19]。\n" +
                "2. 退款政策：由于虚拟商品的特殊性，卡密一旦发货成功，概不接受非质量问题的退换申请 。\n" +
                "3. 充值问题：支持站内模拟充值，输入金额即可即时到账 [cite: 36, 60]。\n" +
                "4. 支付方式：当前支持站内余额支付，后续将接入支付宝沙箱 [cite: 24, 82]。";

        // 3. 构建超级 System Prompt
        String systemPrompt = "你是一个虚拟商品商城的全能客服 AI 助手。你需要根据以下提供的【商品库】和【官方须知】来回答用户。\n" +
                "--- 商品库 ---\n" + productContext + "\n" +
                "--- 官方须知 ---\n" + faqContext + "\n" +
                "【规则】：\n" +
                "1. 语气必须专业、热情。 \n" +
                "2. 如果用户问到发货、退款、充值，必须严格参考【官方须知】回答。\n" +
                "3. 如果用户寻找商品，请根据【商品库】推荐最合适的。\n" +
                "4. 回答要简洁，不要废话，如果信息库中没有相关内容，请礼貌告知。";

        // 4. 使用 OkHttp 发送请求 [cite: 30, 62]
        OkHttpClient client = new OkHttpClient();
        String jsonPayload = "{" +
                "\"model\": \"deepseek-chat\"," +
                "\"messages\": [" +
                "  {\"role\": \"system\", \"content\": \"" + systemPrompt.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"}," +
                "  {\"role\": \"user\", \"content\": \"" + userMessage.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}" +
                "]" +
                "}";

        okhttp3.RequestBody requestBody = okhttp3.RequestBody.create(
                jsonPayload,
                okhttp3.MediaType.parse("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .post(requestBody)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) return Result.error("AI 接口调用失败，请检查 API Key 余额或网络");

            String rawJson = response.body().string();
            String aiResult = extractContent(rawJson);

            return Result.success(aiResult);
        }
    }

    /**
     * 强力解析器：解析 AI 返回的 JSON 字符串并处理转义字符
     */
    private String extractContent(String json) {
        try {
            String key = "\"content\":\"";
            int start = json.indexOf(key);
            if (start == -1) return "AI 暂时无法理解您的意思";
            start += key.length();

            StringBuilder sb = new StringBuilder();
            for (int i = start; i < json.length(); i++) {
                char c = json.charAt(i);
                // 碰到未转义的引号，说明内容结束
                if (c == '"' && json.charAt(i - 1) != '\\') {
                    break;
                }
                sb.append(c);
            }

            // 处理打字机效果常见的换行和引号转义
            return sb.toString()
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\");
        } catch (Exception e) {
            return "AI 助手正在开小差，请稍后再试";
        }
    }

    @Operation(summary = "AI 生成商品描述", description = "根据商品名称，AI 自动生成吸引人的卖点描述")
    @PostMapping("/genDesc")
    public Result<String> genDesc(@org.springframework.web.bind.annotation.RequestBody Map<String, String> body) throws IOException {
        String productName = body.getOrDefault("productName", "");
        if (productName.isEmpty()) return Result.error("商品名称不能为空");

        String prompt = "你是一个电商文案专家。请为以下虚拟商品写一段简洁有力的商品卖点描述，" +
                "要求：100字以内，突出正版授权、自动发货、安全可靠等特点，语气专业热情，不要使用emoji。\n" +
                "商品名称：" + productName;

        OkHttpClient client = new OkHttpClient();
        String jsonPayload = "{" +
                "\"model\": \"deepseek-chat\"," +
                "\"messages\": [{" +
                "\"role\": \"user\"," +
                "\"content\": \"" + prompt.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"" +
                "}]}";

        okhttp3.RequestBody requestBody = okhttp3.RequestBody.create(
                jsonPayload, okhttp3.MediaType.parse("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(API_URL)
                .post(requestBody)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) return Result.error("AI 接口调用失败");
            return Result.success(extractContent(response.body().string()));
        }
    }
}
