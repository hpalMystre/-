package com.yc.virtualgoodsapi.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

/**
 * JWT 工具类 (面试核心考察点：Token的生成与验签)
 */
public class JwtUtils {

    // 1. 密钥：必须大于等于32个字符，这是防伪造的核心！(企业里一般放在 yml 配置文件里动态读取)
    // 这里我为你定制了一个专属密钥
    private static final String SECRET_KEY = "VirtualGoodsApiSecretKeyForYangChang2026";
    
    // 2. 根据字符串生成底层的安全 Key 对象
    private static final Key KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    // 3. 过期时间：我们先设为 7 天 (单位：毫秒)
    private static final long EXPIRE_TIME = 1000 * 60 * 60 * 24 * 7;

    /**
     * 生成 Token（登录成功时，后端调用此方法"发牌"给前端）
     * @param userId 用户的数据库 ID
     * @param username 用户的账号名
     */
    public static String generateToken(Long userId, String username) {
        return Jwts.builder()
                // Payload 负载部分：存放你想传递的用户信息（注意千万别把密码存进来，前端能解密看到！）
                .claim("userId", userId)
                .claim("username", username)
                // 签发时间
                .setIssuedAt(new Date())
                // 设定过期时间：当前时间 + 7天的毫秒数
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE_TIME))
                // 使用 HS256 算法和咱们的专属密钥进行签名加密
                .signWith(KEY, SignatureAlgorithm.HS256)
                .compact(); // 压缩成一串字符串
    }

    /**
     * 解析 Token（前端发请求时带上 Token，后端调用此方法"验牌"）
     * @param token 前端传来的 Token 字符串
     * @return 解析后的核心数据载荷 (Claims)
     */
    public static Claims getClaimsByToken(String token) {
        try {
            return Jwts.parserBuilder()
                    // 必须用跟生成时一模一样的密钥去解密
                    .setSigningKey(KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody(); // 拿到里面的 Payload 数据
        } catch (Exception e) {
            // 面试重点：如果 Token 被人篡改过哪怕一个字母，或者已经过了 7 天的有效期，
            // 上面的 parseClaimsJws 就会直接抛出异常！我们捕获它并返回 null，代表验证失败。
            return null;
        }
    }
}