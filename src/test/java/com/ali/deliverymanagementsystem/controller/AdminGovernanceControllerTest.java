package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.config.AdminGovernanceAccessConfig;
import com.ali.deliverymanagementsystem.dto.Governance.Pending;
import com.ali.deliverymanagementsystem.repository.AdminGovernanceRepository;
import com.ali.deliverymanagementsystem.repository.AdminGovernanceRepository.Procedure;
import com.ali.deliverymanagementsystem.service.AdminGovernanceService;
import com.ali.deliverymanagementsystem.service.RoleAccessService;
import com.ali.deliverymanagementsystem.service.RoleAccessService.AdminIdentity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminGovernanceControllerTest {
    private static final String ROOT = "/api/admin/governance";
    private final AdminGovernanceRepository repository = mock(AdminGovernanceRepository.class);
    private final RoleAccessService roles = mock(RoleAccessService.class);
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        when(roles.findActiveAdmin(1)).thenReturn(new AdminIdentity(1, "Main Admin", "Super Admin", null, null));
        when(roles.findActiveAdmin(2)).thenReturn(new AdminIdentity(2, "Zone Admin", "Zone Admin", 9, "Maadi"));
        mvc = MockMvcBuilders.standaloneSetup(new AdminGovernanceController(new AdminGovernanceService(repository)))
                .addInterceptors(new AdminGovernanceAccessConfig(roles))
                .setControllerAdvice(new AdminAccessErrors())
                .build();
    }

    @Test
    void guestsCustomersMixedAndInactiveSessionsAreRejected() throws Exception {
        var customer = new MockHttpSession();
        customer.setAttribute("customerId", 12);
        var mixed = admin(1);
        mixed.setAttribute("customerId", 12);
        mvc.perform(get(ROOT + "/businesses")).andExpect(status().isUnauthorized());
        for (var session : List.of(customer, mixed, admin(99))) {
            mvc.perform(get(ROOT + "/vouchers/active").session(session))
                    .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").isString());
        }
        verifyNoInteractions(repository);
    }

    @Test
    void listsUseCurrentActorAndBothBusinessFilters() throws Exception {
        when(repository.pending(2)).thenReturn(List.of(new Pending(8, "Shop", "Pharmacy", "Maadi", "Owner")));
        mvc.perform(get(ROOT + "/businesses/pending").session(admin(2)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].businessName").value("Shop"))
                .andExpect(header().string("Cache-Control", "no-store"));
        mvc.perform(get(ROOT + "/businesses?status=Suspended&type=Pharmacy").session(admin(2))).andExpect(status().isOk());
        verify(repository).businesses(2, "Suspended", "Pharmacy");
        mvc.perform(get(ROOT + "/businesses?status=Unknown").session(admin(2))).andExpect(status().isBadRequest());
        mvc.perform(get(ROOT + "/customers?purpose=blacklist").session(admin(2))).andExpect(status().isOk());
        mvc.perform(get(ROOT + "/customers?purpose=voucher").session(admin(2))).andExpect(status().isOk());
        verify(repository).customers(2, true);
        verify(repository).customers(2, false);
    }

    @Test
    void approvesRejectsAndReportsOutOfZoneOrStaleDecisions() throws Exception {
        when(repository.call(Procedure.APPROVE, 9, 2)).thenReturn(-3);
        when(repository.call(Procedure.REJECT, 3, 2)).thenReturn(-4);
        postJson(2, "/businesses/3/approve", null).andExpect(status().isOk());
        postJson(2, "/businesses/4/reject", null).andExpect(status().isOk());
        postJson(2, "/businesses/9/approve", null).andExpect(status().isForbidden());
        postJson(2, "/businesses/3/reject", null).andExpect(status().isConflict());
        verify(repository).call(Procedure.APPROVE, 3, 2);
        verify(repository).call(Procedure.REJECT, 4, 2);
    }

    @Test
    void zoneAdminCannotSuspendReinstateCreateOrAssign() throws Exception {
        postJson(2, "/businesses/3/suspend", "{\"reason\":\"Inspection\"}").andExpect(status().isForbidden());
        postJson(2, "/businesses/3/reinstate", null).andExpect(status().isForbidden());
        postJson(2, "/admins", "{}").andExpect(status().isForbidden());
        mvc.perform(put(ROOT + "/admins/5/zone").session(admin(2)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"zoneId\":8}")).andExpect(status().isForbidden());
        mvc.perform(get(ROOT + "/zones").session(admin(2))).andExpect(status().isForbidden());
        mvc.perform(get(ROOT + "/admins/zone-admins").session(admin(2))).andExpect(status().isForbidden());
        verifyNoInteractions(repository);
    }

    @Test
    void superAdminCanSuspendReinstateAndMove() throws Exception {
        postJson(1, "/businesses/3/suspend", "{\"reason\":\"  Inspection  \"}").andExpect(status().isOk());
        postJson(1, "/businesses/3/reinstate", null).andExpect(status().isOk());
        mvc.perform(put(ROOT + "/admins/5/zone").session(admin(1)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"zoneId\":8}")).andExpect(status().isOk());
        verify(repository).call(Procedure.SUSPEND, 3, 1, "Inspection");
        verify(repository).call(Procedure.REINSTATE, 3, 1);
        verify(repository).call(Procedure.ASSIGN, 5, 8, 1);
    }

    @Test
    void invalidZoneAssignmentNamesTheChoicesToCheck() throws Exception {
        when(repository.call(Procedure.ASSIGN, 5, 8, 1)).thenReturn(-1);
        mvc.perform(put(ROOT + "/admins/5/zone").session(admin(1)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"zoneId\":8}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Choose an existing Zone Admin and delivery zone, then save the assignment again."));
    }

    @Test
    void createsBothRolesWithTypedFieldsAndChecksRoleZoneCombination() throws Exception {
        String account = """
                {"firstName":"Ada","lastName":"Kamel","username":"ada","password":"Example123","email":"ada@example.test",
                 "dob":"2001-01-01","phone":"01234567890","role":"%s","zoneId":%s}
                """;
        postJson(1, "/admins", account.formatted("Super Admin", "null")).andExpect(status().isOk());
        postJson(1, "/admins", account.formatted("Zone Admin", "8")).andExpect(status().isOk());
        postJson(1, "/admins", account.formatted("Zone Admin", "null")).andExpect(status().isBadRequest());
        postJson(1, "/admins", account.formatted("Super Admin", "8")).andExpect(status().isBadRequest());
        verify(repository).call(Procedure.CREATE_ADMIN, "Ada", null, "Kamel", "ada", "Example123",
                "ada@example.test", "01234567890", LocalDate.of(2001, 1, 1), "Super Admin", null, 1);
        verify(repository).call(Procedure.CREATE_ADMIN, "Ada", null, "Kamel", "ada", "Example123",
                "ada@example.test", "01234567890", LocalDate.of(2001, 1, 1), "Zone Admin", 8, 1);
    }

    @Test
    void voucherValidatesFieldsAndMapsDuplicateAndIneligibleReturns() throws Exception {
        LocalDate expiry = LocalDate.now().plusDays(5);
        String voucher = """
                {"customerId":6,"promoCode":"SAVE","percentage":%s,"amount":%s,"expiryDate":"%s"}
                """;
        when(repository.call(Procedure.ISSUE, 6, "SAVE", true, new BigDecimal("10"), expiry, 2)).thenReturn(0, -2, -3);
        postJson(2, "/vouchers", voucher.formatted(true, 10, expiry)).andExpect(status().isOk());
        postJson(2, "/vouchers", voucher.formatted(true, 10, expiry)).andExpect(status().isConflict());
        postJson(2, "/vouchers", voucher.formatted(true, 10, expiry)).andExpect(status().isForbidden());
        postJson(2, "/vouchers", voucher.formatted(false, "12.50", expiry)).andExpect(status().isOk());
        postJson(2, "/vouchers", voucher.formatted(true, 101, expiry)).andExpect(status().isBadRequest());
        postJson(2, "/vouchers", voucher.formatted(false, "0.001", expiry)).andExpect(status().isBadRequest());
        postJson(2, "/vouchers", voucher.formatted(false, 30, "2000-01-01")).andExpect(status().isBadRequest());
        verify(repository).call(Procedure.ISSUE, 6, "SAVE", false, new BigDecimal("12.50"), expiry, 2);
    }

    @Test
    void blacklistsWithAReasonAndEnforcesOwnershipAndCurrentState() throws Exception {
        when(repository.call(Procedure.LIFT, 5, 1)).thenReturn(-3);
        when(repository.call(Procedure.LIFT, 5, 2)).thenReturn(0, -4);
        postJson(2, "/blacklist", "{\"customerId\":5,\"reason\":\"  Fraud check  \"}").andExpect(status().isOk());
        postJson(2, "/blacklist", "{\"customerId\":5,\"reason\":\"   \"}").andExpect(status().isBadRequest());
        postJson(1, "/blacklist/5/lift", null).andExpect(status().isForbidden());
        postJson(2, "/blacklist/5/lift", null).andExpect(status().isOk());
        postJson(2, "/blacklist/5/lift", null).andExpect(status().isConflict());
        verify(repository).call(Procedure.BLACKLIST, 5, 2, "Fraud check");
    }

    @Test
    void malformedDataAndDatabaseFailuresReturnUsefulMessages() throws Exception {
        postJson(1, "/vouchers", "{\"expiryDate\":\"incorrect\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isString());
        when(repository.vouchers()).thenThrow(new DataAccessResourceFailureException("Internal connection details"));
        mvc.perform(get(ROOT + "/vouchers/active").session(admin(1))).andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("The database request failed. Refresh and try again. If it persists, contact your administrator."));
    }

    private ResultActions postJson(int actor, String path, String body) throws Exception {
        var request = post(ROOT + path).session(admin(actor));
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).content(body);
        return mvc.perform(request);
    }

    private MockHttpSession admin(int id) {
        var session = new MockHttpSession();
        session.setAttribute("adminId", id);
        return session;
    }
}
