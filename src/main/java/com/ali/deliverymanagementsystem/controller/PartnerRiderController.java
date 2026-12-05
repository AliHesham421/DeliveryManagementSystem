package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.config.AccountSession;
import com.ali.deliverymanagementsystem.service.PartnerRiderService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DataAccessException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/member3")
public class PartnerRiderController {
    private final PartnerRiderService service;

    public PartnerRiderController(PartnerRiderService service) {
        this.service = service;
    }

    private void role(String role) {
        if (!List.of("partner", "rider").contains(role))
            throw PartnerRiderService.fail(HttpStatus.NOT_FOUND, "Unknown account type.");
    }

    private int user(String role, HttpSession session) {
        role(role);
        Object id = session.getAttribute("member3Id");
        if (!(id instanceof Integer) || !role.equals(session.getAttribute("member3Role")))
            throw PartnerRiderService.fail(
                    HttpStatus.UNAUTHORIZED, "Sign in to your " + role + " account first.");
        return (Integer) id;
    }

    @GetMapping("/zones")
    public Object zones() {
        return service.zones();
    }

    @GetMapping("/session")
    public Object session(HttpSession s) {
        return Map.of("role", Objects.toString(s.getAttribute("member3Role"), ""));
    }

    @PostMapping("/{role}/login")
    public Object login(
            @PathVariable String role,
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        role(role);
        int id = service.login(role, body);
        HttpSession session = AccountSession.renew(request);
        session.setAttribute("member3Id", id);
        session.setAttribute("member3Role", role);
        return Map.of("success", true);
    }

    @PostMapping("/{role}/register")
    public Object register(@PathVariable String role, @RequestBody Map<String, Object> body) {
        role(role);
        service.register(role, body);
        return Map.of("success", true);
    }

    @PostMapping("/logout")
    public Object logout(HttpSession s) {
        s.invalidate();
        return Map.of("success", true);
    }

    @GetMapping("/{role}/{page}")
    public Object read(
            @PathVariable String role,
            @PathVariable String page,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            HttpSession s) {
        return service.read(role, user(role, s), page, from, to);
    }

    @PostMapping("/{role}/actions/{action}")
    public Object action(
            @PathVariable String role,
            @PathVariable String action,
            @RequestBody Map<String, Object> body,
            HttpSession s) {
        service.action(role, user(role, s), action, body);
        return Map.of("success", true);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> error(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode())
                .body(
                        Map.of(
                                "success",
                                false,
                                "message",
                                Objects.toString(e.getReason(), "Request failed.")));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> databaseError(DataAccessException e) {
        return ResponseEntity.status(503)
                .body(
                        Map.of(
                                "success",
                                false,
                                "message",
                                "Database request failed. Check the database connection and try"
                                    + " again."));
    }
}
