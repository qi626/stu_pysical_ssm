package com.ssm.util;

import com.ssm.po.User;

public class AuthUtil {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_EDITOR = "EDITOR";
    public static final String ROLE_STUDENT = "STUDENT";

    /**
     * Check if the user has one of the allowed roles.
     * @return the User if authorized, null otherwise
     */
    public static User checkRole(User user, String... allowedRoles) {
        if (user == null) return null;
        if (allowedRoles.length == 0) return user;
        for (String role : allowedRoles) {
            if (role.equals(user.getRole())) return user;
        }
        return null;
    }
}
