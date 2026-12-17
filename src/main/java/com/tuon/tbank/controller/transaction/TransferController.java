package com.tuon.tbank.controller.transaction;

import com.tuon.tbank.dto.transaction.TransactionProfileResponse;
import com.tuon.tbank.dto.transaction.TransferProcessRequest;
import com.tuon.tbank.dto.transaction.TransferProcessResponse;
import com.tuon.tbank.entity.transaction.Transfer;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.service.transaction.TransferService;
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
 * Controller for handling transfer-related operations.
 *
 * <p>This controller provides endpoints for managing transfer transactions between accounts.</p>
 */
@RestController
@RequestMapping("/transactions/transfers")
public class TransferController {

    private final TransferService transferService;

    /**
     * Constructs a new TransferController with the specified TransferService.
     *
     * @param transferService the service responsible for handling transfer operations
     */
    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    /**
     * Retrieves all transfer transactions.
     *
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getAllTransfers() {
        List<TransactionProfileResponse> response = toProfiles(transferService.getAllTransfers());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a transfer transaction by its ID.
     *
     * @param transferId the ID of the transfer transaction to retrieve
     * @return a ResponseEntity containing a TransactionProfileResponse object representing the transfer
     */
    @GetMapping("/{transferId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getTransferById(@PathVariable Long transferId) {
        Transfer transfer = transferService.getTransferById(transferId);
        return ResponseEntity.ok(mapToTransactionProfileResponse(transfer));
    }

    /**
     * Retrieves a transfer transaction by its ID and source account ID.
     *
     * @param transferId      the ID of the transfer transaction to retrieve
     * @param sourceAccountId the ID of the source account associated with the transfer
     * @return a ResponseEntity containing a TransactionProfileResponse object representing the transfer
     */
    @GetMapping("/search/source-account/{sourceAccountId}/transfer/{transferId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getTransferByIdAndSourceAccountId(@PathVariable Long transferId, @PathVariable Long sourceAccountId) {
        Transfer transfer = transferService.getTransferByIdAndSourceAccountId(transferId, sourceAccountId);
        return ResponseEntity.ok(mapToTransactionProfileResponse(transfer));
    }

    /**
     * Retrieves a transfer transaction by its ID and destination account ID.
     *
     * @param transferId           the ID of the transfer transaction to retrieve
     * @param destinationAccountId the ID of the destination account associated with the transfer
     * @return a ResponseEntity containing a TransactionProfileResponse object representing the transfer
     */
    @GetMapping("/search/destination-account/{destinationAccountId}/transfer/{transferId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getTransferByIdAndDestinationAccountId(@PathVariable Long transferId, @PathVariable Long destinationAccountId) {
        Transfer transfer = transferService.getTransferByIdAndDestinationAccountId(transferId, destinationAccountId);
        return ResponseEntity.ok(mapToTransactionProfileResponse(transfer));
    }

    /**
     * Retrieves a transfer transaction by its ID, source account ID, and destination account ID.
     *
     * @param transferId           the ID of the transfer transaction to retrieve
     * @param sourceAccountId      the ID of the source account associated with the transfer
     * @param destinationAccountId the ID of the destination account associated with the transfer
     * @return a ResponseEntity containing a TransactionProfileResponse object representing the transfer
     */
    @GetMapping("/search/source-account/{sourceAccountId}/destination-account/{destinationAccountId}/transfer/{transferId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionProfileResponse> getTransferByIdAndSourceAccountIdAndDestinationAccountId(@PathVariable Long transferId,
                                                                                                               @PathVariable Long sourceAccountId,
                                                                                                               @PathVariable Long destinationAccountId) {
        Transfer transfer = transferService.getTransferByIdAndSourceAccountIdAndDestinationAccountId(transferId, sourceAccountId, destinationAccountId);
        return ResponseEntity.ok(mapToTransactionProfileResponse(transfer));
    }

    /**
     * Retrieves transfer transactions by source account ID.
     *
     * @param sourceAccountId the ID of the source account associated with the transfers
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/source-account/{sourceAccountId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersBySourceAccountId(@PathVariable Long sourceAccountId) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersBySourceAccountId(sourceAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by destination account ID.
     *
     * @param destinationAccountId the ID of the destination account associated with the transfers
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/destination-account/{destinationAccountId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByDestinationAccountId(@PathVariable Long destinationAccountId) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByDestinationAccountId(destinationAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by source account ID and destination account ID.
     *
     * @param sourceAccountId      the ID of the source account associated with the transfers
     * @param destinationAccountId the ID of the destination account associated with the transfers
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/source-account/{sourceAccountId}/destination-account/{destinationAccountId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersBySourceAccountIdAndDestinationAccountId(@PathVariable Long sourceAccountId,
                                                                                                                 @PathVariable Long destinationAccountId) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersBySourceAccountIdAndDestinationAccountId(sourceAccountId, destinationAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by amount and source account ID.
     *
     * @param sourceAccountId the ID of the source account associated with the transfers
     * @param amount          the amount of the transfers to retrieve
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/source-account/{sourceAccountId}/amount")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByAmountAndSourceAccountId(@PathVariable Long sourceAccountId,
                                                                                                   @RequestParam BigDecimal amount) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByAmountAndSourceAccountId(amount, sourceAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by amount and destination account ID.
     *
     * @param destinationAccountId the ID of the destination account associated with the transfers
     * @param amount               the amount of the transfers to retrieve
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/destination-account/{destinationAccountId}/amount")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByAmountAndDestinationAccountId(@PathVariable Long destinationAccountId,
                                                                                                        @RequestParam BigDecimal amount) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByAmountAndDestinationAccountId(amount, destinationAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by amount, source account ID, and destination account ID.
     *
     * @param sourceAccountId      the ID of the source account associated with the transfers
     * @param destinationAccountId the ID of the destination account associated with the transfers
     * @param amount               the amount of the transfers to retrieve
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/source-account/{sourceAccountId}/destination-account/{destinationAccountId}/amount")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByAmountAndSourceAccountIdAndDestinationAccountId(@PathVariable Long sourceAccountId,
                                                                                                                          @PathVariable Long destinationAccountId,
                                                                                                                          @RequestParam BigDecimal amount) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByAmountAndSourceAccountIdAndDestinationAccountId(amount, sourceAccountId, destinationAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by status and source account ID.
     *
     * @param sourceAccountId the ID of the source account associated with the transfers
     * @param status          the status of the transfers to retrieve
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/source-account/{sourceAccountId}/status")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByStatusAndSourceAccountId(@PathVariable Long sourceAccountId,
                                                                                                   @RequestParam TransactionStatus status) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByStatusAndSourceAccountId(status, sourceAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by status and destination account ID.
     *
     * @param destinationAccountId the ID of the destination account associated with the transfers
     * @param status               the status of the transfers to retrieve
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/destination-account/{destinationAccountId}/status")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByStatusAndDestinationAccountId(@PathVariable Long destinationAccountId,
                                                                                                        @RequestParam TransactionStatus status) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByStatusAndDestinationAccountId(status, destinationAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by status, source account ID, and destination account ID.
     *
     * @param sourceAccountId      the ID of the source account associated with the transfers
     * @param destinationAccountId the ID of the destination account associated with the transfers
     * @param status               the status of the transfers to retrieve
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/source-account/{sourceAccountId}/destination-account/{destinationAccountId}/status")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByStatusAndSourceAccountIdAndDestinationAccountId(@PathVariable Long sourceAccountId,
                                                                                                                          @PathVariable Long destinationAccountId, @RequestParam TransactionStatus status) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByStatusAndSourceAccountIdAndDestinationAccountId(status, sourceAccountId, destinationAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by timestamp range and source account ID.
     *
     * @param startDate       the start date of the timestamp range
     * @param endDate         the end date of the timestamp range
     * @param sourceAccountId the ID of the source account associated with the transfers
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/source-account/{sourceAccountId}/timestamp-range")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByTimestampAndSourceAccountId(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                                                                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                                                                                      @PathVariable Long sourceAccountId) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByTimestampAndSourceAccountId(startDate, endDate, sourceAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by timestamp range and destination account ID.
     *
     * @param startDate           the start date of the timestamp range
     * @param endDate             the end date of the timestamp range
     * @param destinationAccountId the ID of the destination account associated with the transfers
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/destination-account/{destinationAccountId}/timestamp-range")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByTimestampAndDestinationAccountId(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                                                                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                                                                                           @PathVariable Long destinationAccountId) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByTimestampAndDestinationAccountId(startDate, endDate, destinationAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves transfer transactions by timestamp range, source account ID, and destination account ID.
     *
     * @param startDate           the start date of the timestamp range
     * @param endDate             the end date of the timestamp range
     * @param sourceAccountId      the ID of the source account associated with the transfers
     * @param destinationAccountId the ID of the destination account associated with the transfers
     * @return a ResponseEntity containing a list of TransactionProfileResponse objects representing the transfers
     */
    @GetMapping("/search/source-account/{sourceAccountId}/destination-account/{destinationAccountId}/timestamp-range")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionProfileResponse>> getTransfersByTimestampAndSourceAccountIdAndDestinationAccountId(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                                                                                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                                                                                                             @PathVariable Long sourceAccountId,
                                                                                                                             @PathVariable Long destinationAccountId) {
        List<TransactionProfileResponse> response = toProfiles(transferService.getTransfersByTimestampAndSourceAccountIdAndDestinationAccountId(startDate, endDate, sourceAccountId, destinationAccountId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Registers a new transfer transaction.
     *
     * @param request the TransferProcessRequest object containing the details of the transfer to be registered
     * @return a ResponseEntity containing a TransferProcessResponse object representing the registered transfer
     */
    @PostMapping
    @PreAuthorize("@transactionAuthorization.canOperateAccount(#request.sourceAccountId(), authentication)")
    public ResponseEntity<TransferProcessResponse> registerTransfer(@Valid @RequestBody TransferProcessRequest request) {
        Transfer transfer = transferService.registerTransfer(request.sourceAccountId(), request.sourceAccountNumber(),
                request.destinationAccountId(), request.destinationAccountNumber(), request.amount());
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(transfer.getId()).toUri();
        return ResponseEntity.created(uri).body(new TransferProcessResponse(
                transfer.getId(),
                transfer.getSourceAccount().getId(),
                transfer.getSourceAccount().getAccountNumber(),
                transfer.getDestinationAccount().getId(),
                transfer.getDestinationAccount().getAccountNumber(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getTimestamp()));
    }

    // AUXILIARY

    private TransactionProfileResponse mapToTransactionProfileResponse(Transfer transfer) {
        return new TransactionProfileResponse(
                transfer.getId(),
                transfer.getAmount(),
                transfer.getTimestamp(),
                transfer.getStatus()
        );
    }

    private List<TransactionProfileResponse> toProfiles(List<Transfer> transfers) {
        return transfers.stream()
                .map(this::mapToTransactionProfileResponse)
                .toList();
    }
}
