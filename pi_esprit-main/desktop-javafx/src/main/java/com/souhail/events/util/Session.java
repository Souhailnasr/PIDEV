package com.souhail.events.util;

import com.souhail.events.model.User;

public final class Session {

    private static User currentUser;

    private Session() {}

    public static User getCurrentUser() { return currentUser; }

    public static void setCurrentUser(User user) { currentUser = user; }

    public static void logout() { currentUser = null; }

    public static boolean isAdmin() {
        return currentUser != null && "ADMIN".equals(currentUser.getRole());
    }

    public static boolean isClient() {
        return currentUser != null && "CLIENT".equals(currentUser.getRole());
    }
}
