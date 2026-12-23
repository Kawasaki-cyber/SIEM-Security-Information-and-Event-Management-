package com.minisiem.service;

import com.minisiem.model.Role;
import com.minisiem.model.User;

/** The user currently logged in. Screens check it to decide what to show. */
public final class Session {
    private static User currentUser;

    private Session() { }

    public static void login(User user) { currentUser = user; }
    public static void logout() { currentUser = null; }
    public static User getCurrentUser() { return currentUser; }
    public static boolean isAdmin() {
        return currentUser != null && currentUser.role() == Role.ADMINISTRATEUR;
    }
}
