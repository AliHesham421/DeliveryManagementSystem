package com.ali.deliverymanagementsystem.config;

import com.ali.deliverymanagementsystem.service.RoleAccessService;
import com.ali.deliverymanagementsystem.service.RoleAccessService.AdminIdentity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;

@Configuration
public class AdminReportsAccessConfig implements WebMvcConfigurer {
    private final RoleAccessService service;

    public AdminReportsAccessConfig(RoleAccessService service) {
        this.service = service;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ReportsInterceptor(service))
                .addPathPatterns("/api/admin/reports", "/api/admin/reports/**");
    }

    static class ReportsInterceptor implements HandlerInterceptor {
        private final RoleAccessService service;

        ReportsInterceptor(RoleAccessService service) {
            this.service = service;
        }

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                                 Object handler) throws IOException {
            HttpSession session = request.getSession(false);
            if (session == null || !(session.getAttribute("adminId") instanceof Integer id)
                    || session.getAttribute("customerId") != null) {
                return reject(response, 401, "Admin login required");
            }
            AdminIdentity admin = service.findActiveAdmin(id);
            if (admin == null || !admin.canAccessReports()) return reject(response, 401, "Admin login required");
            String method = request.getMethod();
            if (!"GET".equals(method) && !"HEAD".equals(method) && !admin.canManageZones()) {
                return reject(response, 403, "Only a Super Admin can change delivery zones.");
            }
            return true;
        }

        private boolean reject(HttpServletResponse response, int status, String message) throws IOException {
            response.setStatus(status);
            response.setContentType("application/json");
            response.setHeader("Cache-Control", "no-store");
            response.getWriter().write("{\"message\":\"" + message + "\"}");
            return false;
        }
    }
}
