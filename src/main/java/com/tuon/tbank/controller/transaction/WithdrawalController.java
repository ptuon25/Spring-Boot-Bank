package com.tuon.tbank.controller.transaction;

import com.tuon.tbank.dto.transaction.*;
import com.tuon.tbank.entity.transaction.Deposit;
import com.tuon.tbank.entity.transaction.Withdrawal;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.service.transaction.WithdrawalService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller for handling withdrawal transactions.
 *
 * <p>This controller provides endpoints for creating and retrieving withdrawal transactions.
 * It uses the {@link WithdrawalService} to perform business logic related to withdrawals.</p>
 */
@RestController
@RequestMapping("/transactions/withdrawals")
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    /**
     * Constructs a new {@code WithdrawalController} with the specified {@code WithdrawalService}.
     *
     * @param withdrawalService the service to handle withdrawal transactions
     */
    public WithdrawalController(WithdrawalService withdrawalService) {
        this.withdrawalService = withdrawalService;
    }

    /**
     * Retrieves all withdrawal transactions.
     *
     * @return a {@code ResponseEntity} containing a list of {@code TransactionProfileResponse} objects,
     *         or a no-content response if there are no withdrawals
     */
    @GetMapping
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getAllWithdrawals() {
        List<TransactionProfileResponse> response = toProfiles(withdrawalService.getAllWithdrawals());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a withdrawal transaction by its ID.
     *
     * @param withdrawalId the ID of the withdrawal transaction to retrieve
     * @return a {@code ResponseEntity} containing a {@code TransactionProfileResponse} object
     */
    @GetMapping("/{withdrawalId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getWithdrawalById(@PathVariable Long withdrawalId) {
        Withdrawal withdrawal = withdrawalService.getWithdrawalById(withdrawalId);
        return ResponseEntity.ok(mapToTransactionProfileResponse(withdrawal));
    }

    /**
     * Retrieves a withdrawal transaction by its source account ID and withdrawal ID.
     *
     * @param accountId the ID of the source account
     * @param withdrawalId the ID of the withdrawal transaction to retrieve
     * @return a {@code ResponseEntity} containing a {@code TransactionProfileResponse} object
     */
    @GetMapping("/search/account/{accountId}/{withdrawalId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getWithdrawalByAccountIdAndWithdrawalId(@PathVariable Long accountId, @PathVariable Long withdrawalId) {
        Withdrawal withdrawal = withdrawalService.getWithdrawalsByIdAndSourceAccountId(withdrawalId, accountId);
        return ResponseEntity.ok(mapToTransactionProfileResponse(withdrawal));
    }

    /**
     * Retrieves all withdrawal transactions for a specific source account ID.
     *
     * @param accountId the ID of the source account
     * @return a {@code ResponseEntity} containing a list of {@code TransactionProfileResponse} objects,
     *         or a no-content response if there are no withdrawals for the specified account
     */
    @GetMapping("/search/account/{accountId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getWithdrawalsBySourceAccountId(@PathVariable Long accountId) {
        List<TransactionProfileResponse> response = toProfiles(withdrawalService.getWithdrawalsBySourceAccountId(accountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all withdrawal transactions for a specific source account ID and amount.
     *
     * @param amount the amount of the withdrawal transactions to retrieve
     * @param accountId the ID of the source account
     * @return a {@code ResponseEntity} containing a list of {@code TransactionProfileResponse} objects,
     *         or a no-content response if there are no withdrawals matching the criteria
     */
    @GetMapping("/search/account/{accountId}/amount")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getWithdrawalsBySourceAccountIdAndAmount(@RequestParam BigDecimal amount,
                                                                                                     @PathVariable Long accountId) {
        List<TransactionProfileResponse> response = toProfiles(withdrawalService.getWithdrawalsByAmountAndSourceAccountId(amount, accountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all withdrawal transactions for a specific source account ID and status.
     *
     * @param status the status of the withdrawal transactions to retrieve
     * @param accountId the ID of the source account
     * @return a {@code ResponseEntity} containing a list of {@code TransactionProfileResponse} objects,
     *         or a no-content response if there are no withdrawals matching the criteria
     */
    @GetMapping("/search/account/{accountId}/status")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getWithdrawalsBySourceAccountIdAndStatus(@RequestParam TransactionStatus status,
                                                                                                     @PathVariable Long accountId) {
        List<TransactionProfileResponse> response = toProfiles(withdrawalService.getWithdrawalsByStatusAndSourceAccountId(status, accountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all withdrawal transactions for a specific source account ID within a specified timestamp range.
     *
     * @param startDate the start date of the timestamp range
     * @param endDate the end date of the timestamp range
     * @param accountId the ID of the source account
     * @return a {@code ResponseEntity} containing a list of {@code TransactionProfileResponse} objects,
     *         or a no-content response if there are no withdrawals matching the criteria
     */
    @GetMapping("/search/account/{accountId}/timestamp-range")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getWithdrawalsByTimestampRangeAndSourceAccountId (@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                                                                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                                                                                                @PathVariable Long accountId) {
        List<TransactionProfileResponse> response = toProfiles(withdrawalService.getWithdrawalsByTimestampBetweenAndSourceAccountId(startDate, endDate, accountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Registers a new withdrawal transaction.
     *
     * @param request the {@code WithdrawalProcessRequest} containing the details of the withdrawal
     * @return a {@code ResponseEntity} containing a {@code WithdrawalProcessResponse} object with the details of the registered withdrawal
     */
    @PostMapping
    @PreAuthorize("@transactionAuthorization.canOperateAccount(#request.sourceAccountId(), authentication)")
    public ResponseEntity<WithdrawalProcessResponse> registerWithdrawal (@Valid @RequestBody WithdrawalProcessRequest request) {
        Withdrawal withdrawal = withdrawalService.registerWithdrawal(request.sourceAccountId(), request.sourceAccountNumber(), request.amount());
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(withdrawal.getId()).toUri();
        return ResponseEntity.created(uri).body(new WithdrawalProcessResponse(
                withdrawal.getId(),
                withdrawal.getSourceAccount().getId(),
                withdrawal.getSourceAccount().getAccountNumber(),
                withdrawal.getAmount(),
                withdrawal.getStatus(),
                withdrawal.getTimestamp()));
    }

    // AUXILIARY

    private TransactionProfileResponse mapToTransactionProfileResponse(Withdrawal withdrawal) {
        return new TransactionProfileResponse(
                withdrawal.getId(),
                withdrawal.getAmount(),
                withdrawal.getTimestamp(),
                withdrawal.getStatus());
    }

    private List<TransactionProfileResponse> toProfiles(List<Withdrawal> withdrawals) {
        return withdrawals.stream()
                .map(this::mapToTransactionProfileResponse)
                .toList();
    }

}
