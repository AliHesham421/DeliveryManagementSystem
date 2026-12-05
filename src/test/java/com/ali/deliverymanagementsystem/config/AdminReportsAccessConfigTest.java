package com.ali.deliverymanagementsystem.config;

import com.ali.deliverymanagementsystem.service.RoleAccessService;
import com.ali.deliverymanagementsystem.service.RoleAccessService.AdminIdentity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminReportsAccessConfigTest {
    private RoleAccessService service;
    private AdminReportsAccessConfig.ReportsInterceptor interceptor;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        service = mock(RoleAccessService.class);
        interceptor = new AdminReportsAccessConfig.ReportsInterceptor(service);
        request = new MockHttpServletRequest();
        request.setMethod("GET");
        response = new MockHttpServletResponse();
    }

    @Test
    void guestDenied() throws Exception {
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(401, response.getStatus());
    }

    @Test
    void customerDenied() throws Exception {
        request.getSession().setAttribute("customerId", 3);
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(401, response.getStatus());
    }

    @Test
    void zoneAdminCanReadReports() throws Exception {
        request.getSession().setAttribute("adminId", 2);
        when(service.findActiveAdmin(2)).thenReturn(new AdminIdentity(2, "Zone Admin", "Zone Admin", 3, "Downtown"));
        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void zoneAdminCannotChangeDeliveryZones() throws Exception {
        request.setMethod("PUT");
        request.getSession().setAttribute("adminId", 2);
        when(service.findActiveAdmin(2)).thenReturn(new AdminIdentity(2, "Zone Admin", "Zone Admin", 3, "Downtown"));
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(403, response.getStatus());
    }

    @Test
    void inactiveAdminDenied() throws Exception {
        request.getSession().setAttribute("adminId", 2);
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(401, response.getStatus());
    }

    @Test
    void activeSuperAdminAllowed() throws Exception {
        request.setMethod("POST");
        request.getSession().setAttribute("adminId", 1);
        when(service.findActiveAdmin(1)).thenReturn(new AdminIdentity(1, "Admin", "Super Admin", null, null));
        assertTrue(interceptor.preHandle(request, response, new Object()));
    }
}
