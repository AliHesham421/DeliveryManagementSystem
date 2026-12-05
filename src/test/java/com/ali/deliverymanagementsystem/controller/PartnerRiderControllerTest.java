package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.repository.PartnerRiderRepository;
import com.ali.deliverymanagementsystem.service.PartnerRiderService;
import com.ali.deliverymanagementsystem.service.RoleAccessService;
import com.ali.deliverymanagementsystem.service.RoleAccessService.AdminIdentity;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PartnerRiderControllerTest {
    private final PartnerRiderService service = mock(PartnerRiderService.class);
    private final PartnerRiderController controller = new PartnerRiderController(service);

    @Test
    void pickupAndDeliveryErrorsExplainTheirDifferentRequiredStates() {
        var repository = mock(PartnerRiderRepository.class);
        var riderService = new PartnerRiderService(repository);
        var delivery = Map.<String, Object>of("delivery_id", 7);
        when(repository.number("SELECT COUNT(*) FROM Delivery WHERE rider_id=? AND delivery_id=?", 2, 7))
                .thenReturn(1);
        when(repository.call("Mark_Picked_Up", 7)).thenReturn(-4, 0);
        when(repository.call("Mark_Delivered", 7)).thenReturn(-4, 0);

        var pickupError = assertThrows(ResponseStatusException.class,
                () -> riderService.action("rider", 2, "pickup", delivery));
        var deliverError = assertThrows(ResponseStatusException.class,
                () -> riderService.action("rider", 2, "deliver", delivery));
        assertTrue(pickupError.getReason().contains("Assigned state"));
        assertTrue(pickupError.getReason().contains("Refresh your active deliveries"));
        assertTrue(deliverError.getReason().contains("has not been picked up"));
        assertTrue(deliverError.getReason().contains("Refresh your deliveries"));
        assertDoesNotThrow(() -> riderService.action("rider", 2, "pickup", delivery));
        assertDoesNotThrow(() -> riderService.action("rider", 2, "deliver", delivery));
    }

    @Test
    void switchingRolesReplacesTheSessionAndOldIdentity() {
        var request = new MockHttpServletRequest();
        var old = request.getSession();
        old.setAttribute("adminId", 1);
        var credentials = Map.<String, Object>of("username", "partner", "password", "demo");
        when(service.login("partner", credentials)).thenReturn(17);
        controller.login("partner", credentials, request);

        var partner = request.getSession(false);
        assertNotEquals(old.getId(), partner.getId());
        assertNull(partner.getAttribute("adminId"));
        assertNull(partner.getAttribute("customerId"));
        assertEquals(17, partner.getAttribute("member3Id"));
        assertEquals(401, assertThrows(ResponseStatusException.class,
                () -> controller.read("rider", "home", null, null, partner)).getStatusCode().value());

        var roles = mock(RoleAccessService.class);
        when(roles.authenticateAdmin("admin", "demo")).thenReturn(new AdminIdentity(1, "Admin", "Super Admin", null, null));
        new RoleAccessController(roles).adminLogin(new RoleAccessController.Credentials("admin", "demo"), request);
        var admin = request.getSession(false);
        assertNull(admin.getAttribute("member3Id"));
        assertEquals(1, admin.getAttribute("adminId"));
    }
}
