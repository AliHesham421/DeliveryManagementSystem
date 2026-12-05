package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.controller.RoleAccessController.Credentials;
import com.ali.deliverymanagementsystem.service.RoleAccessService;
import com.ali.deliverymanagementsystem.service.RoleAccessService.AdminIdentity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoleAccessControllerTest {
    private RoleAccessService service;
    private RoleAccessController controller;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        service = mock(RoleAccessService.class);
        controller = new RoleAccessController(service);
        request = new MockHttpServletRequest();
    }

    @Test
    void customerLoginSetsOnlyCustomerSession() {
        when(service.authenticateCustomer("customer", "password")).thenReturn(3);
        when(service.isActiveCustomer(3)).thenReturn(true);
        request.getSession().setAttribute("adminId", 1);
        var response = controller.customerLogin(new Credentials("customer", "password"), request);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(3, request.getSession().getAttribute("customerId"));
        assertNull(request.getSession().getAttribute("adminId"));
        assertEquals("CUSTOMER", response.getBody().get("accountType"));
    }

    @Test
    void adminLoginSetsOnlyAdminSession() {
        when(service.authenticateAdmin("admin", "password"))
                .thenReturn(new AdminIdentity(1, "Demo Admin", "Super Admin", null, null));
        request.getSession().setAttribute("customerId", 3);
        var response = controller.adminLogin(new Credentials("admin", "password"), request);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, request.getSession().getAttribute("adminId"));
        assertNull(request.getSession().getAttribute("customerId"));
        assertEquals(true, response.getBody().get("canAccessReports"));
    }

    @Test
    void invalidAdminCredentialsDoNotCreateSession() {
        var response = controller.adminLogin(new Credentials("customer", "wrong"), request);
        assertEquals(401, response.getStatusCode().value());
        assertNull(request.getSession(false));
    }

    @Test
    void invalidInputDoesNotQueryDatabase() {
        assertEquals(400, controller.adminLogin(new Credentials("", "password"), request).getStatusCode().value());
        verifyNoInteractions(service);
    }

    @Test
    void zoneAdminCannotAccessPlatformReports() {
        request.getSession().setAttribute("adminId", 2);
        when(service.findActiveAdmin(2)).thenReturn(new AdminIdentity(2, "Zone Admin", "Zone Admin", 3, "Downtown"));
        var body = controller.session(request).getBody();
        assertEquals("ADMIN", body.get("accountType"));
        assertEquals(false, body.get("canAccessReports"));
    }

    @Test
    void guestHasNoAuthenticatedSession() {
        assertEquals(false, controller.session(request).getBody().get("authenticated"));
    }

    @Test
    void mixedRoleSessionIsNotAccepted() {
        request.getSession().setAttribute("adminId", 1);
        request.getSession().setAttribute("customerId", 3);
        assertEquals(false, controller.session(request).getBody().get("authenticated"));
    }

    @Test
    void logoutInvalidatesSession() {
        request.getSession().setAttribute("adminId", 1);
        assertEquals(200, controller.logout(request).getStatusCode().value());
        assertNull(request.getSession(false));
    }
}
