package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.dto.Governance.*;
import com.ali.deliverymanagementsystem.service.AdminGovernanceService;
import com.ali.deliverymanagementsystem.service.RoleAccessService.AdminIdentity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/governance")
public class AdminGovernanceController {
    private final AdminGovernanceService service;

    public AdminGovernanceController(AdminGovernanceService service) {
        this.service = service;
    }

    @GetMapping("/businesses/pending")
    public List<Pending> pending(@RequestAttribute AdminIdentity admin) {
        return service.pending(admin);
    }

    @GetMapping("/businesses")
    public List<Business> businesses(@RequestAttribute AdminIdentity admin, @RequestParam(defaultValue = "") String status,
                                     @RequestParam(defaultValue = "") String type) {
        return service.businesses(admin, status, type);
    }

    @PostMapping("/businesses/{id}/approve")
    public Map<String, String> approve(@RequestAttribute AdminIdentity admin, @PathVariable int id) {
        service.review(admin, id, true);
        return message("Business approved.");
    }

    @PostMapping("/businesses/{id}/reject")
    public Map<String, String> reject(@RequestAttribute AdminIdentity admin, @PathVariable int id) {
        service.review(admin, id, false);
        return message("Registration rejected.");
    }

    @PostMapping("/businesses/{id}/suspend")
    public Map<String, String> suspend(@RequestAttribute AdminIdentity admin, @PathVariable int id, @RequestBody Reason form) {
        service.suspend(admin, id, form);
        return message("Business suspended.");
    }

    @PostMapping("/businesses/{id}/reinstate")
    public Map<String, String> reinstate(@RequestAttribute AdminIdentity admin, @PathVariable int id) {
        service.reinstate(admin, id);
        return message("Business reinstated.");
    }

    @GetMapping("/zones")
    public List<Zone> zones(@RequestAttribute AdminIdentity admin) {
        return service.zones(admin);
    }

    @GetMapping("/admins/zone-admins")
    public List<ZoneAdmin> admins(@RequestAttribute AdminIdentity admin) {
        return service.admins(admin);
    }

    @PostMapping("/admins")
    public Map<String, String> create(@RequestAttribute AdminIdentity admin, @RequestBody AdminForm form) {
        service.create(admin, form);
        return message("Admin account created.");
    }

    @PutMapping("/admins/{id}/zone")
    public Map<String, String> assign(@RequestAttribute AdminIdentity admin, @PathVariable int id, @RequestBody Assignment form) {
        service.assign(admin, id, form);
        return message("Zone assignment saved.");
    }

    @GetMapping("/customers")
    public List<Customer> customers(@RequestAttribute AdminIdentity admin, @RequestParam String purpose) {
        return service.customers(admin, purpose);
    }

    @GetMapping("/vouchers/active")
    public List<Voucher> vouchers() {
        return service.vouchers();
    }

    @PostMapping("/vouchers")
    public Map<String, String> issue(@RequestAttribute AdminIdentity admin, @RequestBody VoucherForm form) {
        service.issue(admin, form);
        return message("Voucher issued.");
    }

    @GetMapping("/blacklist")
    public List<Entry> blacklist(@RequestAttribute AdminIdentity admin) {
        return service.blacklist(admin);
    }

    @PostMapping("/blacklist")
    public Map<String, String> block(@RequestAttribute AdminIdentity admin, @RequestBody BlacklistForm form) {
        service.block(admin, form);
        return message("Customer blacklisted.");
    }

    @PostMapping("/blacklist/{id}/lift")
    public Map<String, String> lift(@RequestAttribute AdminIdentity admin, @PathVariable int id) {
        service.lift(admin, id);
        return message("Blacklist lifted.");
    }

    private Map<String, String> message(String value) {
        return Map.of("message", value);
    }
}
