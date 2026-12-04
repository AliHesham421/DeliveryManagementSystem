package com.ali.deliverymanagementsystem.repository;

import com.ali.deliverymanagementsystem.dto.Governance.*;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

import static java.sql.Types.*;

@Repository
public class AdminGovernanceRepository {
    private final JdbcTemplate jdbc;

    public AdminGovernanceRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Pending> pending(int actor) {
        return rows(Pending.class, """
                SELECT business_id, business_name, business_type, zone_name, partner_name
                FROM dbo.PendingBusinessApprovals WHERE dbo.h_AdminCanManageBusiness(?, business_id) = 1
                ORDER BY business_name, business_id
                """, actor);
    }

    public List<Business> businesses(int actor, String status, String type) {
        return rows(Business.class, """
                SELECT p.business_id, p.business_name, p.business_type, p.zone_name, p.partner_name, p.status,
                       CONVERT(char(5), p.opening_hour, 108) AS opening_hour,
                       CONVERT(char(5), p.closing_hour, 108) AS closing_hour, s.suspension_reason
                FROM dbo.allBusinessProfiles p LEFT JOIN dbo.h_SuspendedBusinesses s ON s.business_id = p.business_id
                WHERE dbo.h_AdminCanManageBusiness(?, p.business_id) = 1
                  AND (? = '' OR p.status = ?) AND (? = '' OR p.business_type = ?)
                ORDER BY p.business_name, p.business_id
                """, actor, status, status, type, type);
    }

    public List<Zone> zones() {
        return rows(Zone.class, "SELECT zone_id, zone_name FROM dbo.h_ZoneList ORDER BY zone_name, zone_id");
    }

    public List<ZoneAdmin> admins() {
        return rows(ZoneAdmin.class, """
                SELECT admin_id, admin_name, username, zone_name FROM dbo.h_AdminList
                WHERE role = 'Zone Admin' ORDER BY admin_name, username
                """);
    }

    public List<Customer> customers(int actor, boolean blacklist) {
        return rows(Customer.class, """
                SELECT DISTINCT customer_id, customer_name, username FROM dbo.h_CustomerList
                WHERE account_status <> 'Blacklisted' AND (? = 0 OR dbo.h_AdminCanManageCustomer(?, customer_id) = 1)
                ORDER BY customer_name, username
                """, blacklist, actor);
    }

    public List<Voucher> vouchers() {
        return rows(Voucher.class, """
                SELECT DISTINCT v.voucher_id, v.promo_code, c.customer_name, v.is_percentage AS percentage,
                       v.amount, v.expiry_date FROM dbo.ActiveVouchers v
                JOIN dbo.h_CustomerList c ON c.customer_id = v.customer_id ORDER BY v.expiry_date, v.voucher_id
                """);
    }

    public List<Entry> blacklist(int actor) {
        return rows(Entry.class, """
                SELECT customer_id, customer_name, reason, blacklisted_by,
                       CAST(CASE WHEN admin_id = ? THEN 1 ELSE 0 END AS bit) AS can_lift
                FROM dbo.h_BlacklistedCustomers WHERE admin_id = ? OR dbo.h_AdminCanManageCustomer(?, customer_id) = 1
                ORDER BY customer_name, customer_id
                """, actor, actor, actor);
    }

    private <T> List<T> rows(Class<T> type, String sql, Object... args) {
        return jdbc.query(sql, DataClassRowMapper.newInstance(type), args);
    }

    public enum Procedure {
        APPROVE("Approve_Business", INTEGER, INTEGER),
        REJECT("Reject_Business", INTEGER, INTEGER),
        SUSPEND("Suspend_Business", INTEGER, INTEGER, VARCHAR),
        REINSTATE("Reinstate_Business", INTEGER, INTEGER),
        CREATE_ADMIN("Create_Admin", VARCHAR, VARCHAR, VARCHAR, VARCHAR, VARCHAR, VARCHAR, CHAR, DATE, VARCHAR, INTEGER, INTEGER),
        ASSIGN("Assign_Admin_Zone", INTEGER, INTEGER, INTEGER),
        ISSUE("Issue_Voucher", INTEGER, VARCHAR, BIT, DECIMAL, DATE, INTEGER),
        BLACKLIST("Blacklist_Customer", INTEGER, INTEGER, VARCHAR),
        LIFT("Lift_Customer_Blacklist", INTEGER, INTEGER);

        private final String sql;
        private final int[] types;

        Procedure(String name, int... types) {
            this.types = types;
            sql = "{? = call dbo." + name + "(" + String.join(",", Collections.nCopies(types.length, "?")) + ")}";
        }
    }

    public int call(Procedure procedure, Object... args) {
        return jdbc.execute((ConnectionCallback<Integer>) connection -> {
            try (var statement = connection.prepareCall(procedure.sql)) {
                statement.registerOutParameter(1, INTEGER);
                for (int i = 0; i < args.length; i++) {
                    statement.setObject(i + 2, args[i], procedure.types[i]);
                }
                statement.execute();
                return statement.getInt(1);
            }
        });
    }
}
