package org.example.farmrecommendsystem.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import java.util.Date;

public class JwtUtil {

    private static final String SECRET = "farm-recommend-system-jwt-secret-2024";
    private static final long EXPIRE_TIME = 24 * 60 * 60 * 1000; // 24小时

    /**
     * 生成JWT Token（包含VIP状态）
     */
    public static String generateToken(Long userId, String username, String role, Boolean vipStatus) {
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withClaim("role", role)
                .withClaim("vipStatus", vipStatus != null && vipStatus ? 1 : 0)
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRE_TIME))
                .sign(Algorithm.HMAC256(SECRET));
    }

    /**
     * 兼容旧版Token生成（无VIP状态）
     */
    public static String generateToken(Long userId, String username, String role) {
        return generateToken(userId, username, role, false);
    }

    /**
     * 解析Token
     */
    public static DecodedJWT parseToken(String token) {
        return JWT.require(Algorithm.HMAC256(SECRET)).build().verify(token);
    }

    /**
     * 从Token中获取用户ID
     */
    public static Long getUserId(String token) {
        return parseToken(token).getClaim("userId").asLong();
    }

    /**
     * 从Token中获取用户名
     */
    public static String getUsername(String token) {
        return parseToken(token).getClaim("username").asString();
    }

    /**
     * 从Token中获取角色
     */
    public static String getRole(String token) {
        return parseToken(token).getClaim("role").asString();
    }

    /**
     * 从Token中获取VIP状态
     */
    public static Boolean getVipStatus(String token) {
        try {
            return parseToken(token).getClaim("vipStatus").asInt() == 1;
        } catch (Exception e) {
            return false;
        }
    }
}
