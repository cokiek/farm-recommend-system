package org.example.farmrecommendsystem.common;

/**
 * 当前登录用户上下文（基于ThreadLocal）
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> VIP_STATUS = new ThreadLocal<>();

    public static void setCurrentUser(Long userId, String username, String role) {
        USER_ID.set(userId);
        USERNAME.set(username);
        ROLE.set(role);
    }

    public static void setCurrentUser(Long userId, String username, String role, Boolean vipStatus) {
        USER_ID.set(userId);
        USERNAME.set(username);
        ROLE.set(role);
        VIP_STATUS.set(vipStatus);
    }

    public static Long getCurrentUserId() {
        return USER_ID.get();
    }

    public static String getCurrentUsername() {
        return USERNAME.get();
    }

    public static String getCurrentRole() {
        return ROLE.get();
    }

    public static Boolean getVipStatus() {
        return VIP_STATUS.get();
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(ROLE.get());
    }

    public static boolean isFactory() {
        return "FACTORY".equals(ROLE.get());
    }

    public static boolean isFarmer() {
        return "FARMER".equals(ROLE.get());
    }

    /**
     * 判断是否有VIP权限
     * 管理员默认有VIP权限，VIP用户也有权限
     */
    public static boolean hasVipAccess() {
        return isAdmin() || Boolean.TRUE.equals(VIP_STATUS.get());
    }

    /**
     * 判断是否有高级功能权限
     * 管理员和工厂农场有权限
     */
    public static boolean hasAdvancedAccess() {
        return isAdmin() || isFactory();
    }

    public static void clear() {
        USER_ID.remove();
        USERNAME.remove();
        ROLE.remove();
        VIP_STATUS.remove();
    }
}
