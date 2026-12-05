package com.ali.deliverymanagementsystem.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class RoleAccessService {
    private final JdbcTemplate jdbc;

    public RoleAccessService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record AdminIdentity(int adminId, String adminName, String role, Integer zoneId, String zoneName) {
        public boolean canAccessReports() {
            return canManageZones() || "Zone Admin".equals(role);
        }

        public boolean canManageZones() {
            return "Super Admin".equals(role);
        }
    }

    public Integer authenticateCustomer(String username, String password) {
        return jdbc.queryForObject("""
            SELECT CASE WHEN dbo.CustomerLoginValidation(?, ?) = 1
                        THEN dbo.h_GetUserId(?) ELSE NULL END
            """, Integer.class, username, password, username);
    }

    public AdminIdentity authenticateAdmin(String username, String password) {
        Integer id = jdbc.queryForObject("""
            SELECT CASE WHEN dbo.AdminLoginValidation(?, ?) = 1
                        THEN dbo.h_GetUserId(?) ELSE NULL END
            """, Integer.class, username, password, username);
        return id == null ? null : findActiveAdmin(id);
    }

    public AdminIdentity findActiveAdmin(int id) {
        return jdbc.query("""
            SELECT p.admin_id, p.admin_name, p.role, p.zone_id, p.zone_name
            FROM dbo.h_AdminProfile(?) p
            JOIN dbo.Users u ON u.user_id = p.admin_id
            WHERE u.account_status = 'Active'
            """, (rs, n) -> new AdminIdentity(rs.getInt("admin_id"),
                   rs.getString("admin_name"), rs.getString("role"), rs.getObject("zone_id", Integer.class), rs.getString("zone_name")), id)
                .stream().findFirst().orElse(null);
    }

    public boolean isActiveCustomer(int id) {
        Integer count = jdbc.queryForObject("""
            SELECT COUNT(*) FROM dbo.Customer c
            JOIN dbo.Users u ON u.user_id = c.customer_id
            WHERE c.customer_id = ? AND u.account_status = 'Active'
            """, Integer.class, id);
        return count != null && count > 0;
    }
}
