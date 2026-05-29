package com.school.ask.common.utils;

public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();

    public static void setUser(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUser() {
        return USER_ID.get();
    }

    public static void setUsername(String username) {
        USERNAME.set(username);
    }

    public static String getUsername() {
        return USERNAME.get();
    }

    public static void removeUser() {
        USER_ID.remove();
        USERNAME.remove();
    }
}
