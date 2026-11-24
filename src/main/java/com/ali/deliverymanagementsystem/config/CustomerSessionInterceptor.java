package com.ali.deliverymanagementsystem.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class CustomerSessionInterceptor implements HandlerInterceptor {
    private final JdbcTemplate jdbcTemplate;

    public CustomerSessionInterceptor(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        if (path.equals("/api/customers/login") || path.equals("/api/customers/register")
                || path.equals("/api/customers/catalog/products") || path.equals("/api/customers/catalog/zones")) {
            return true;
        }

        HttpSession session = request.getSession(false);
        Integer sessionCustomerId = session == null ? null : (Integer) session.getAttribute("customerId");
        if (sessionCustomerId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Please log in first.");
            return false;
        }

        String[] parts = path.split("/");
        if (parts.length > 3 && parts[3].matches("\\d+")) {
            int pathCustomerId = Integer.parseInt(parts[3]);
            if (pathCustomerId != sessionCustomerId) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You cannot access another customer's account.");
                return false;
            }
        } else if (parts.length > 4 && parts[3].equals("cart") && parts[4].matches("\\d+")) {
            int cartId = Integer.parseInt(parts[4]);
            Integer ownsCart = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM Cart WHERE cart_id = ? AND customer_id = ?",
                    Integer.class, cartId, sessionCustomerId);
            if (ownsCart == null || ownsCart == 0) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "This cart does not belong to your account.");
                return false;
            }
        }
        return true;
    }
}
