package com.ali.deliverymanagementsystem.config;

import com.ali.deliverymanagementsystem.service.RoleAccessService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Configuration
public class AdminGovernanceAccessConfig implements WebMvcConfigurer, HandlerInterceptor {
    private final RoleAccessService roles;

    public AdminGovernanceAccessConfig(RoleAccessService roles) {
        this.roles = roles;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/admin/governance/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        response.setHeader("Cache-Control", "no-store");
        var session = request.getSession(false);
        if (session != null && session.getAttribute("customerId") == null && session.getAttribute("adminId") instanceof Integer id) {
            var admin = roles.findActiveAdmin(id);
            if (admin != null && ("Super Admin".equals(admin.role()) || "Zone Admin".equals(admin.role()))) {
                request.setAttribute("admin", admin);
                return true;
            }
        }
        throw new ResponseStatusException(UNAUTHORIZED, "Your admin session has ended. Sign in again.");
    }
}
