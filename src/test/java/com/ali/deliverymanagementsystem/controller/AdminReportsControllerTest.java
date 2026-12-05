package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.dto.*;
import com.ali.deliverymanagementsystem.service.AdminReportsService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminReportsControllerTest {

    private MockMvc mockMvc;
    private AdminReportsService service;

    @BeforeEach
    void setUp() {

        service = mock(AdminReportsService.class);

        AdminReportsController controller =
                new AdminReportsController(service);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    // ==========================================
    // AUTHENTICATION TESTS
    // ==========================================

    @Test
    void healthWithoutLogin() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/health")
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Login required"));

        verifyNoInteractions(service);
    }

    @Test
    void zonesWithoutLogin() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/zones")
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    void reconciliationWithoutLogin() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/reconciliation")
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void riderReportsWithoutLogin() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/riders/performance")
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void productReportsWithoutLogin() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/products/top-selling")
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void businessReportsWithoutLogin() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/businesses/ratings")
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCannotAccessAdminReports() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/health")
                                .sessionAttr("customerId", 1)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    // ==========================================
    // PLATFORM DASHBOARD
    // ==========================================

    @Test
    void healthWithLogin() throws Exception {

        PlatformHealthDTO health = new PlatformHealthDTO();

        health.setActiveBusinesses(5);
        health.setAvailableRiders(3);
        health.setOrdersToday(10);
        health.setLowRatingsToday(2);

        when(service.getPlatformHealth())
                .thenReturn(health);

        mockMvc.perform(
                        get("/api/admin/reports/health")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeBusinesses").value(5))
                .andExpect(jsonPath("$.availableRiders").value(3))
                .andExpect(jsonPath("$.ordersToday").value(10))
                .andExpect(jsonPath("$.lowRatingsToday").value(2));

        verify(service).getPlatformHealth();
    }

    // ==========================================
    // FINANCIAL RECONCILIATION
    // ==========================================

    @Test
    void reconciliationWithLogin() throws Exception {

        when(service.getFinancialReconciliation())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/reconciliation")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getFinancialReconciliation();
    }

    // ==========================================
    // ZONE MANAGEMENT
    // ==========================================

    @Test
    void zonesWithLogin() throws Exception {

        when(service.getZones())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/zones")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getZones();
    }

    @Test
    void createZoneSuccessfully() throws Exception {

        when(service.createZone(
                any(CreateZoneDTO.class), eq(1)
        )).thenReturn(0);

        mockMvc.perform(
                        post("/api/admin/reports/zones")
                                .sessionAttr("adminId", 1)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "zoneName": "New Cairo",
                                    "deliveryFee": 45
                                }
                                """)
                )
                .andExpect(status().isCreated());

        verify(service).createZone(
                any(CreateZoneDTO.class), eq(1)
        );
    }

    @Test
    void createDuplicateZone() throws Exception {

        when(service.createZone(
                any(CreateZoneDTO.class), eq(1)
        )).thenReturn(-2);

        mockMvc.perform(
                        post("/api/admin/reports/zones")
                                .sessionAttr("adminId", 1)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "zoneName": "Maadi",
                                    "deliveryFee": 25
                                }
                                """)
                )
                .andExpect(status().isConflict());
    }

    @Test
    void createZoneWithNegativeFee() throws Exception {

        when(service.createZone(
                any(CreateZoneDTO.class), eq(1)
        )).thenReturn(-1);

        mockMvc.perform(
                        post("/api/admin/reports/zones")
                                .sessionAttr("adminId", 1)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "zoneName": "New Cairo",
                                    "deliveryFee": -20
                                }
                                """)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void createZoneWithoutPermission() throws Exception {

        when(service.createZone(
                any(CreateZoneDTO.class), eq(2)
        )).thenReturn(-3);

        mockMvc.perform(
                        post("/api/admin/reports/zones")
                                .sessionAttr("adminId", 2)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "zoneName": "New Cairo",
                                    "deliveryFee": 45
                                }
                                """)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void createZoneWithoutLogin() throws Exception {

        mockMvc.perform(
                        post("/api/admin/reports/zones")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "zoneName": "New Cairo",
                                    "deliveryFee": 45
                                }
                                """)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    void updateDeliveryFeeSuccessfully() throws Exception {

        when(service.updateZoneFee(
                eq(1),
                any(UpdateZoneFeeDTO.class),
                eq(1)
        )).thenReturn(0);

        mockMvc.perform(
                        put("/api/admin/reports/zones/1/fee")
                                .sessionAttr("adminId", 1)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "newFee": 50
                                }
                                """)
                )
                .andExpect(status().isOk());
    }

    @Test
    void updateFeeWithoutPermission() throws Exception {

        when(service.updateZoneFee(
                eq(1),
                any(UpdateZoneFeeDTO.class),
                eq(2)
        )).thenReturn(-3);

        mockMvc.perform(
                        put("/api/admin/reports/zones/1/fee")
                                .sessionAttr("adminId", 2)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "newFee": 50
                                }
                                """)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void updateFeeWithoutLogin() throws Exception {

        mockMvc.perform(
                        put("/api/admin/reports/zones/1/fee")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "newFee": 50
                                }
                                """)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    void updateFeeWithNegativeValue() throws Exception {

        when(service.updateZoneFee(
                eq(1),
                any(UpdateZoneFeeDTO.class),
                eq(1)
        )).thenReturn(-1);

        mockMvc.perform(
                        put("/api/admin/reports/zones/1/fee")
                                .sessionAttr("adminId", 1)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "newFee": -50
                                }
                                """)
                )
                .andExpect(status().isBadRequest());
    }

    // ==========================================
    // ZONE COMPARISON
    // ==========================================

    @Test
    void zonePerformanceWithLogin() throws Exception {

        when(service.getZonePerformance())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/zones/performance")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getZonePerformance();
    }

    @Test
    void businessesPerZoneWithLogin() throws Exception {

        when(service.getBusinessesPerZone())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/zones/businesses")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getBusinessesPerZone();
    }

    @Test
    void zoneComparisonUsesTheSelectedDateRange() throws Exception {
        var from = LocalDate.of(2026, 1, 1);
        var to = LocalDate.of(2026, 1, 31);
        when(service.getZoneComparison(from, to)).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/admin/reports/zones/comparison").sessionAttr("adminId", 2)
                        .param("fromDate", from.toString()).param("toDate", to.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/admin/reports/zones/comparison").sessionAttr("adminId", 2)
                        .param("fromDate", to.toString()).param("toDate", from.toString()))
                .andExpect(status().isBadRequest());
        verify(service).getZoneComparison(from, to);
        verifyNoMoreInteractions(service);
    }

    @Test
    void zoneOrderReportWithLogin() throws Exception {

        when(service.getZoneOrderReport(
                eq(1),
                any(LocalDate.class),
                any(LocalDate.class)
        )).thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/zones/orders")
                                .sessionAttr("adminId", 1)
                                .param("zoneId", "1")
                                .param("fromDate", "2026-01-01")
                                .param("toDate", "2026-12-31")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getZoneOrderReport(
                1,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31)
        );
    }

    @Test
    void invalidZoneOrderDateRange() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/zones/orders")
                                .sessionAttr("adminId", 1)
                                .param("zoneId", "1")
                                .param("fromDate", "2026-12-31")
                                .param("toDate", "2026-01-01")
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void invalidZoneId() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/zones/orders")
                                .sessionAttr("adminId", 1)
                                .param("zoneId", "-1")
                                .param("fromDate", "2026-01-01")
                                .param("toDate", "2026-12-31")
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // ==========================================
    // REVENUE REPORTS
    // ==========================================

    @Test
    void dailyRevenueWithLogin() throws Exception {

        when(service.getDailyRevenue(
                any(LocalDate.class)
        )).thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/revenue")
                                .sessionAttr("adminId", 1)
                                .param("date", "2026-12-01")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getDailyRevenue(
                LocalDate.of(2026, 12, 1)
        );
    }

    @Test
    void revenueWithoutDate() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/revenue")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // ==========================================
    // RIDER REPORTS
    // ==========================================

    @Test
    void riderPerformanceWithLogin() throws Exception {

        when(service.getRiderPerformance())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/riders/performance")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getRiderPerformance();
    }

    @Test
    void topRidersWithLogin() throws Exception {

        when(service.getTopRiders(
                any(LocalDate.class),
                any(LocalDate.class)
        )).thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/riders/top")
                                .sessionAttr("adminId", 1)
                                .param("fromDate", "2026-01-01")
                                .param("toDate", "2026-12-31")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void invalidTopRidersDateRange() throws Exception {

        mockMvc.perform(
                        get("/api/admin/reports/riders/top")
                                .sessionAttr("adminId", 1)
                                .param("fromDate", "2026-12-31")
                                .param("toDate", "2026-01-01")
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // ==========================================
    // PRODUCT REPORTS
    // ==========================================

    @Test
    void topSellingProductsWithLogin() throws Exception {

        when(service.getTopSellingProducts())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/products/top-selling")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getTopSellingProducts();
    }

    // ==========================================
    // BUSINESS REPORTS
    // ==========================================

    @Test
    void businessRatingsWithLogin() throws Exception {

        when(service.getBusinessRatings())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/businesses/ratings")
                                .sessionAttr("adminId", 1)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(service).getBusinessRatings();
    }

    @Test
    void businessSalesWithLogin() throws Exception {

        when(service.businessExists(1))
                .thenReturn(true);

        when(service.getBusinessSales(
                eq(1),
                any(LocalDate.class),
                any(LocalDate.class)
        )).thenReturn(Collections.emptyList());

        mockMvc.perform(
                        get("/api/admin/reports/businesses/sales")
                                .sessionAttr("adminId", 1)
                                .param("businessId", "1")
                                .param("fromDate", "2026-01-01")
                                .param("toDate", "2026-12-31")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void businessFeedbackWithLogin() throws Exception {

        BusinessFeedbackDTO feedback =
                new BusinessFeedbackDTO();

        feedback.setNumberOfFeedbacks(5);
        feedback.setFiveStar(3);
        feedback.setFourStar(2);

        when(service.businessExists(1))
                .thenReturn(true);

        when(service.getBusinessFeedback(1))
                .thenReturn(feedback);

        mockMvc.perform(
                        get("/api/admin/reports/businesses/feedback")
                                .sessionAttr("adminId", 1)
                                .param("businessId", "1")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numberOfFeedbacks").value(5))
                .andExpect(jsonPath("$.fiveStar").value(3))
                .andExpect(jsonPath("$.fourStar").value(2));
    }

    @Test
    void nonexistentBusiness() throws Exception {

        when(service.businessExists(999))
                .thenReturn(false);

        mockMvc.perform(
                        get("/api/admin/reports/businesses/feedback")
                                .sessionAttr("adminId", 1)
                                .param("businessId", "999")
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void nonexistentBusinessSales() throws Exception {

        when(service.businessExists(999))
                .thenReturn(false);

        mockMvc.perform(
                        get("/api/admin/reports/businesses/sales")
                                .sessionAttr("adminId", 1)
                                .param("businessId", "999")
                                .param("fromDate", "2026-01-01")
                                .param("toDate", "2026-12-31")
                )
                .andExpect(status().isNotFound());
    }
}
