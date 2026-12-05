package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.dto.ZoneDTO;
import com.ali.deliverymanagementsystem.dto.CreateZoneDTO;
import com.ali.deliverymanagementsystem.dto.UpdateZoneFeeDTO;
import com.ali.deliverymanagementsystem.service.AdminReportsService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportsController {

    private final AdminReportsService service;

    public AdminReportsController(AdminReportsService service) {
        this.service = service;
    }

    // Retrieve all zones
    @GetMapping("/zones")
    public ResponseEntity<?> getZones(HttpSession session) {

        if (session.getAttribute("adminId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(service.getZones());
    }

    // Create a new zone
    @PostMapping("/zones")
    public ResponseEntity<?> createZone(
            @RequestBody CreateZoneDTO dto,
            HttpSession session) {

        Integer adminId =
                (Integer) session.getAttribute("adminId");

        if (adminId == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        int result = service.createZone(dto, adminId);

        if (result == 0) {
            return ResponseEntity.status(201)
                    .body(Map.of("message", "Zone created successfully"));
        }

        if (result == -1) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter a zone name and a delivery fee of zero or more."));
        }

        if (result == -2) {
            return ResponseEntity.status(409)
                    .body(Map.of("message", "A zone with this name already exists. Choose a different name."));
        }

        if (result == -3) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Super Admin access required"));
        }

        return ResponseEntity.status(500)
                .body(Map.of("message", "Unexpected error"));
    }

    // Update delivery fee
    @PutMapping("/zones/{zoneId}/fee")
    public ResponseEntity<?> updateZoneFee(
            @PathVariable int zoneId,
            @RequestBody UpdateZoneFeeDTO dto,
            HttpSession session) {

        Integer adminId =
                (Integer) session.getAttribute("adminId");

        if (adminId == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        int result = service.updateZoneFee(zoneId, dto, adminId);

        if (result == 0) {
            return ResponseEntity.ok(
                    Map.of("message", "Delivery fee updated successfully"));
        }

        if (result == -1) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Choose an existing zone and enter a delivery fee of zero or more."));
        }

        if (result == -3) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Super Admin access required"));
        }

        return ResponseEntity.status(500)
                .body(Map.of("message", "Unexpected error"));
    }
    @GetMapping("/health")
    public ResponseEntity<?> getPlatformHealth(HttpSession session) {

        if (session.getAttribute("adminId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(service.getPlatformHealth());
    }
    @GetMapping("/reconciliation")
    public ResponseEntity<?> getFinancialReconciliation(HttpSession session) {

        if (session.getAttribute("adminId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(
                service.getFinancialReconciliation());
    }
    @GetMapping("/zones/comparison")
    public ResponseEntity<?> getZoneComparison(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            HttpSession session) {
        if (session.getAttribute("adminId") == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Login required"));
        }
        if (fromDate.isAfter(toDate)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Start date must be on or before the end date."));
        }
        return ResponseEntity.ok(service.getZoneComparison(fromDate, toDate));
    }

    @GetMapping("/zones/performance")
    public ResponseEntity<?> getZonePerformance(HttpSession session) {

        if (session.getAttribute("adminId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(service.getZonePerformance());
    }
    @GetMapping("/zones/businesses")
    public ResponseEntity<?> getBusinessesPerZone(HttpSession session) {

        if (session.getAttribute("adminId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(service.getBusinessesPerZone());
    }
    @GetMapping("/zones/orders")
    public ResponseEntity<?> getZoneOrderReport(

            @RequestParam int zoneId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            HttpSession session) {

        if (session.getAttribute("adminId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        if (zoneId <= 0 || fromDate.isAfter(toDate)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid zone or date range"));
        }

        return ResponseEntity.ok(
                service.getZoneOrderReport(zoneId, fromDate, toDate));
    }
    @GetMapping("/revenue")
    public ResponseEntity<?> getDailyRevenue(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,

            HttpSession session) {

        if (session.getAttribute("adminId") == null) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(
                service.getDailyRevenue(date));
    }
    @GetMapping("/riders/performance")
    public ResponseEntity<?> getRiderPerformance(HttpSession session) {

        if (session.getAttribute("adminId") == null) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(
                service.getRiderPerformance());
    }
    @GetMapping("/riders/top")
    public ResponseEntity<?> getTopRiders(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            HttpSession session) {

        if (session.getAttribute("adminId") == null) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        if (fromDate.isAfter(toDate)) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid date range"));
        }

        return ResponseEntity.ok(
                service.getTopRiders(fromDate, toDate));
    }
    @GetMapping("/products/top-selling")
    public ResponseEntity<?> getTopSellingProducts(HttpSession session) {

        if (session.getAttribute("adminId") == null) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(
                service.getTopSellingProducts());
    }
    @GetMapping("/businesses/ratings")
    public ResponseEntity<?> getBusinessRatings(HttpSession session) {

        if (session.getAttribute("adminId") == null) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        return ResponseEntity.ok(service.getBusinessRatings());
    }
    @GetMapping("/businesses/sales")
    public ResponseEntity<?> getBusinessSales(

            @RequestParam int businessId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            HttpSession session) {

        if (session.getAttribute("adminId") == null) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        if (businessId <= 0 || fromDate.isAfter(toDate)) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid business or date range"));
        }

        if (!service.businessExists(businessId)) {

            return ResponseEntity.status(404)
                    .body(Map.of("message", "Business not found"));
        }

        return ResponseEntity.ok(
                service.getBusinessSales(businessId, fromDate, toDate));
    }
    @GetMapping("/businesses/feedback")
    public ResponseEntity<?> getBusinessFeedback(
            @RequestParam int businessId,
            HttpSession session) {

        if (session.getAttribute("adminId") == null) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Login required"));
        }

        if (businessId <= 0) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid business ID"));
        }

        if (!service.businessExists(businessId)) {

            return ResponseEntity.status(404)
                    .body(Map.of("message", "Business not found"));
        }

        return ResponseEntity.ok(
                service.getBusinessFeedback(businessId));
    }


}
