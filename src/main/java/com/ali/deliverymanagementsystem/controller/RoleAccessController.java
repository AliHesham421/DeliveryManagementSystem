package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.service.RoleAccessService;
import com.ali.deliverymanagementsystem.service.RoleAccessService.AdminIdentity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/role-access")
public class RoleAccessController {
    private final RoleAccessService service;

    public RoleAccessController(RoleAccessService service) {
        this.service = service;
    }

    public record Credentials(String username, String password) {}

    @PostMapping("/customer/login")
    public ResponseEntity<Map<String, Object>> customerLogin(
            @RequestBody Credentials credentials, HttpServletRequest request) {
        if (!valid(credentials)) return failure(400, "Enter a username and password of up to 30 characters.");
        Integer id = service.authenticateCustomer(credentials.username(), credentials.password());
        if (id == null || !service.isActiveCustomer(id)) return failure(401, "Invalid customer credentials.");
        newSession(request).setAttribute("customerId", id);
        return ok(customerInfo(id));
    }

    @PostMapping("/admin/login")
    public ResponseEntity<Map<String, Object>> adminLogin(
            @RequestBody Credentials credentials, HttpServletRequest request) {
        if (!valid(credentials)) return failure(400, "Enter a username and password of up to 30 characters.");
        AdminIdentity admin = service.authenticateAdmin(credentials.username(), credentials.password());
        if (admin == null) return failure(401, "Wrong username or password.");
        newSession(request).setAttribute("adminId", admin.adminId());
        return ok(adminInfo(admin));
    }

    @GetMapping("/session")
    public ResponseEntity<Map<String, Object>> session(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object adminId = session.getAttribute("adminId");
            Object customerId = session.getAttribute("customerId");
            if (adminId instanceof Integer id && customerId == null) {
                AdminIdentity admin = service.findActiveAdmin(id);
                if (admin != null) return ok(adminInfo(admin));
            } else if (customerId instanceof Integer id && adminId == null && service.isActiveCustomer(id)) {
                return ok(customerInfo(id));
            }
        }
        return ok(Map.of("authenticated", false));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return ok(Map.of("success", true, "authenticated", false));
    }

    private boolean valid(Credentials credentials) {
        return credentials != null && validField(credentials.username()) && validField(credentials.password());
    }

    private boolean validField(String value) {
        return value != null && !value.isBlank() && value.length() <= 30;
    }

    private HttpSession newSession(HttpServletRequest request) {
        HttpSession previous = request.getSession(false);
        if (previous != null) previous.invalidate();
        return request.getSession(true);
    }

    private Map<String, Object> customerInfo(int id) {
        return Map.of("success", true, "authenticated", true,
                "accountType", "CUSTOMER", "customerId", id);
    }

    private Map<String, Object> adminInfo(AdminIdentity admin) {
        var info = new HashMap<String, Object>(Map.of("success", true, "authenticated", true,
                "accountType", "ADMIN", "adminId", admin.adminId(),
                "adminName", admin.adminName(), "adminRole", admin.role(),
                "canAccessReports", admin.canAccessReports()));
        info.put("zoneId", admin.zoneId());
        info.put("zoneName", admin.zoneName());
        return info;
    }

    private ResponseEntity<Map<String, Object>> ok(Map<String, Object> body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }

    private ResponseEntity<Map<String, Object>> failure(int status, String message) {
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore())
                .body(Map.of("success", false, "message", message));
    }
}
