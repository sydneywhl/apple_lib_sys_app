package com.apple.apple_lib_sys;

public class UserSession {
    private static String role;
    private static String userId;

    public static void set(String roleValue, String idValue) {
        role = roleValue;
        userId = idValue;
    }

    public static String getRole() {
        return role;
    }

    public static String getUserId() {
        return userId;
    }
}
