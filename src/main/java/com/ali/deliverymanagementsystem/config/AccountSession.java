package com.ali.deliverymanagementsystem.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class AccountSession {
    private AccountSession() {}

    public static HttpSession renew(HttpServletRequest request) {
        HttpSession previous = request.getSession(false);
        if (previous != null) previous.invalidate();
        return request.getSession(true);
    }
}
