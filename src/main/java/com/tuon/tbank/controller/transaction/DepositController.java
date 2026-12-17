package com.tuon.tbank.controller.transaction;

import com.tuon.tbank.dto.transaction.DepositProcessRequest;
import com.tuon.tbank.dto.transaction.DepositProcessResponse;
import com.tuon.tbank.dto.transaction.TransactionProfileResponse;
import com.tuon.tbank.entity.transaction.Deposit;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.service.transaction.DepositService;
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
 * Controller for handling deposit transactions.
 *
 * <p>This controller provides endpoints for retrieving deposit transactions and their details.</p>
 */
@RestController
@RequestMapping("/transactions/deposits")
public class DepositController {

    /**
     * The service responsible for handling deposit transactions.
     */
    private final DepositService depositService;

    /**
     * Constructs a new DepositController with the specified DepositService.
     *
     * @param depositService the service responsible for handling deposit transactions
     */
    public DepositController(DepositService depositService) {
        this.depositService = depositService;
    }

    /**
     * Retrieves all deposit transactions.
     *
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getAllDeposits() {
        List<TransactionProfileResponse> response = toProfiles(depositService.getAllDeposits());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a deposit transaction by its unique identifier.
     *
     * @param depositId the unique identifier of the deposit transaction
     * @return a ResponseEntity containing the TransactionProfileResponse object or not found if it doesn't exist
     */
    @GetMapping("/{depositId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getDepositById(@PathVariable Long depositId) {
        Deposit deposit = depositService.getDepositById(depositId);
        return ResponseEntity.ok(mapToTransactionProfileResponse(deposit));
    }

    /**
     * Retrieves a deposit transaction by its unique identifier and the associated account ID.
     *
     * @param accountId the unique identifier of the destination account
     * @param depositId the unique identifier of the deposit transaction
     * @return a ResponseEntity containing the TransactionProfileResponse object or not found if it doesn't exist
     */
    @GetMapping("/search/account/{accountId}/{depositId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getDepositByIdAndAccountId(@PathVariable Long accountId, @PathVariable Long depositId) {
        Deposit deposit = depositService.getDepositByIdAndDestinationAccountId(depositId, accountId);
        return ResponseEntity.ok(mapToTransactionProfileResponse(deposit));
    }

    /**
     * Retrieves all deposit transactions for a specific destination account.
     *
     * @param accountId the unique identifier of the destination account
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/account/{accountId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getDepositsByDestinationAccountId(@PathVariable Long accountId) {
        List<TransactionProfileResponse> response = toProfiles(depositService.getDepositByDestinationAccount(accountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all deposit transactions for a specific destination account and amount.
     *
     * @param amount    the amount of the deposit
     * @param accountId the unique identifier of the destination account
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/account/{accountId}/amount")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getDepositsByAmountAndDestinationAccountId(@RequestParam BigDecimal amount,
                                                                                                       @PathVariable Long accountId) {
        List<TransactionProfileResponse> response = toProfiles(depositService.getDepositByAmountAndDestinationAccountId(amount, accountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all deposit transactions for a specific destination account and status.
     *
     * @param status    the status of the deposit
     * @param accountId the unique identifier of the destination account
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/account/{accountId}/status")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getDepositsByStatusAndDestinationAccountId(@RequestParam TransactionStatus status,
                                                                                                       @PathVariable Long accountId) {
        List<TransactionProfileResponse> response = toProfiles(depositService.getDepositByStatusAndDestinationAccountId(status, accountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all deposit transactions for a specific destination account and timestamp range.
     *
     * @param startDate the start date of the timestamp range (inclusive)
     * @param endDate   the end date of the timestamp range (inclusive)
     * @param accountId the unique identifier of the destination account
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects or no content if none found
     */
    @GetMapping("/search/account/{accountId}/timestamp-range")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getDepositsByTimestampRangeAndDestinationAccountId (@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                                                                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                                                                                                @PathVariable Long accountId) {
        List<TransactionProfileResponse> response = toProfiles(depositService.getDepositByTimestampBetweenAndDestinationAccountId(startDate, endDate, accountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Registers a deposit transaction.
     *
     * @param request the request containing the details of the deposit transaction
     * @return a ResponseEntity containing the DepositProcessResponse object with the details of the processed deposit
     */
    @PostMapping
    @PreAuthorize("@transactionAuthorization.canOperateAccount(#request.destinationAccountId(), authentication)")
    public ResponseEntity<DepositProcessResponse> registerDeposit (@Valid @RequestBody DepositProcessRequest request) {
        Deposit deposit = depositService.registerDeposit(request.destinationAccountId(), request.destinationAccountNumber(), request.amount());
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(deposit.getId()).toUri();
        return ResponseEntity.created(uri).body(new DepositProcessResponse(
                deposit.getId(),
                deposit.getDestinationAccount().getId(),
                deposit.getDestinationAccount().getAccountNumber(),
                deposit.getAmount(),
                deposit.getStatus(),
                deposit.getTimestamp()));
    }

    // AUXILIARY

    private TransactionProfileResponse mapToTransactionProfileResponse(Deposit deposit) {
        return new TransactionProfileResponse(
                deposit.getId(),
                deposit.getAmount(),
                deposit.getTimestamp(),
                deposit.getStatus());
    }

    private List<TransactionProfileResponse> toProfiles(List<Deposit> deposits) {
        return deposits.stream()
                .map(this::mapToTransactionProfileResponse)
                .toList();
    }


}
