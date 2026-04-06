package org.example.banking.controller;

import lombok.RequiredArgsConstructor;
import org.example.banking.dto.response.AccountResponse;
import org.example.banking.dto.response.AdminUserResponse;
import org.example.banking.dto.response.ApiResponse;
import org.example.banking.dto.response.TransactionResponse;
import org.example.banking.model.AuditLog;
import org.example.banking.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllUsers()));
    }

    @PostMapping("/users/{id}/kick")
    public ResponseEntity<ApiResponse<String>> kickUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.kickUser(id)));
    }

    @PostMapping("/users/{id}/ban")
    public ResponseEntity<ApiResponse<String>> banUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.banUser(id)));
    }

    @PostMapping("/users/{id}/unban")
    public ResponseEntity<ApiResponse<String>> unbanUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.unbanUser(id)));
    }

    @PostMapping("/users/{id}/promote")
    public ResponseEntity<ApiResponse<String>> promoteUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.promoteUser(id)));
    }

    @PostMapping("/users/{id}/demote")
    public ResponseEntity<ApiResponse<String>> demoteUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.demoteUser(id)));
    }

    @GetMapping("/users/{id}/transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getUserTransactions(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUserTransactions(id)));
    }

    @GetMapping("/users/{id}/accounts")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getUserAccounts(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUserAccounts(id)));
    }

    @GetMapping("/export/user/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.exportUser(id)));
    }

    @GetMapping("/export/all")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> exportAll() {
        return ResponseEntity.ok(ApiResponse.success(adminService.exportAll()));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogs(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAuditLogs(page, size)));
    }

    @GetMapping("/users/{id}/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getUserAuditLogs(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUserAuditLogs(id)));
    }
}