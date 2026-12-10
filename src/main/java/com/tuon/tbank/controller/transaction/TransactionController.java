package com.tuon.tbank.controller.transaction;

import com.tuon.tbank.dto.transaction.TransactionProfileResponse;
import com.tuon.tbank.entity.transaction.Transaction;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.service.transaction.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * REST controller for managing transactions, providing endpoints for transaction-related operations.
 *
 * <p>This controller handles HTTP requests related to transaction management and delegates business logic to the {@link TransactionService}.</p>
 */
@RestController
@RequestMapping("/transactions")
public class TransactionController {

    /**
     * The service responsible for transaction-related business logic.
     */
    private final TransactionService transactionService;

    /**
     * Constructs an instance of {@link TransactionController} with the specified {@link TransactionService}.
     *
     * @param transactionService the service for managing transactions
     */
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Retrieves all transactions.
     *
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getAllTransactions() {
        List<TransactionProfileResponse> response = toProfiles(transactionService.getAllTransactions());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a transaction by its unique identifier.
     *
     * @param id the unique identifier of the transaction
     * @return a ResponseEntity containing the TransactionProfileResponse object or not found if no transaction exists with the specified ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getTransactionById(@PathVariable Long id) {
        Transaction transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(mapToTransactionProfileResponse(transaction));
    }

    /**
     * Retrieves transactions that occurred within a specified timestamp range.
     *
     * @param startDate the start date of the timestamp range (inclusive)
     * @param endDate   the end date of the timestamp range (inclusive)
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/transaction-date-range")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransactionsByTimeStampRange(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDateTime startDate,
                                                                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDateTime endDate) {
        List<TransactionProfileResponse> response = toProfiles(transactionService.getTransactionsByTimestampRange(startDate, endDate));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transactions by their status.
     *
     * @param status the status of the transactions to retrieve
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/status")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransactionsByStatus(@RequestParam TransactionStatus status) {
        List<TransactionProfileResponse> response = toProfiles(transactionService.getTransactionsByStatus(status));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all pending transactions.
     *
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/status/pending")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getPendingTransactions() {
        List<TransactionProfileResponse> response = toProfiles(transactionService.getAllPendingTransactions());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all completed transactions.
     *
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/status/completed")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getCompletedTransactions() {
        List<TransactionProfileResponse> response = toProfiles(transactionService.getAllCompletedTransactions());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all failed transactions.
     *
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/status/failed")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getFailedTransactions() {
        List<TransactionProfileResponse> response = toProfiles(transactionService.getAllFailedTransactions());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all reversed transactions.
     *
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/status/reversed")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getReversedTransactions() {
        List<TransactionProfileResponse> response = toProfiles(transactionService.getAllReversedTransactions());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all canceled transactions.
     *
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/status/canceled")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getCanceledTransactions() {
        List<TransactionProfileResponse> response = toProfiles(transactionService.getAllCanceledTransactions());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Checks if a transaction exists with the specified amount.
     *
     * @param amount the amount to check for existing transactions
     * @return a ResponseEntity indicating whether a transaction exists with the specified amount
     */
    @GetMapping("/search/amount")
    @PreAuthorize("@accountAuthorization.canAdministerAccount(authentication)")
    public ResponseEntity<Void> checkIfTransactionExistsByAmount(@RequestParam BigDecimal amount) {
        transactionService.checkIfTransactionExistsByAmount(amount);
        return ResponseEntity.ok().build();
    }

    /**
     * Checks if a transaction exists with the specified amount, excluding a specific transaction ID.
     *
     * @param id     the ID of the transaction to exclude from the check
     * @param amount the amount to check for existing transactions
     * @return a ResponseEntity indicating whether a transaction exists with the specified amount, excluding the specified ID
     */
    @GetMapping("/search/{id}/amount")
    @PreAuthorize("@accountAuthorization.canAdministerAccount(authentication)")
    public ResponseEntity<Void> checkIfTransactionExistsByAmountAndIdNot(@PathVariable Long id, @RequestParam BigDecimal amount) {
        transactionService.checkIfTransactionExistsByAmountAndIdNot(amount, id);
        return ResponseEntity.ok().build();
    }

    // AUXILIARY

    private TransactionProfileResponse mapToTransactionProfileResponse(Transaction transaction) {
        return new TransactionProfileResponse(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getTimestamp(),
                transaction.getStatus());
    }

    private List<TransactionProfileResponse> toProfiles(List<Transaction> transactions) {
        return transactions.stream()
                .map(this::mapToTransactionProfileResponse)
                .toList();
    }
}
