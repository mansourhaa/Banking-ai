package org.example.banking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.banking.dto.request.TransactionRequest;
import org.example.banking.dto.request.TransferRequest;
import org.example.banking.dto.response.ApiResponse;
import org.example.banking.dto.response.TransactionResponse;
import org.example.banking.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getMyTransactions() {
        return ResponseEntity.ok(ApiResponse.success(transactionService.getMyTransactions()));
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getByAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(ApiResponse.success(transactionService.getByAccount(accountId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TransactionResponse>> addTransaction(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(transactionService.addTransaction(request), "Transaction added successfully"));
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(ApiResponse.success(transactionService.transfer(request), "Virement effectué avec succès"));
    }
}
