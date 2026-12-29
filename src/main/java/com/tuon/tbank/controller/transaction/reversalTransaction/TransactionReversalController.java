package com.tuon.tbank.controller.transaction.reversalTransaction;

import com.tuon.tbank.dto.transaction.reversalTransaction.TransactionReversalProcessRequest;
import com.tuon.tbank.dto.transaction.reversalTransaction.TransactionReversalProcessResponse;
import com.tuon.tbank.dto.transaction.reversalTransaction.TransactionReversalProfileResponse;
import com.tuon.tbank.entity.person.Client;
import com.tuon.tbank.entity.person.Employee;
import com.tuon.tbank.entity.person.Person;
import com.tuon.tbank.entity.transaction.reversalTransaction.TransactionReversal;
import com.tuon.tbank.enums.auth.UserIdentityType;
import com.tuon.tbank.enums.person.EmployeeStatus;
import com.tuon.tbank.enums.transaction.ReversalReason;
import com.tuon.tbank.enums.transaction.ReversalStatus;
import com.tuon.tbank.repository.person.PersonRepository;
import com.tuon.tbank.service.transaction.reversalTransaction.TransactionReversalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST controller for managing transaction reversals, providing endpoints for transaction reversal-related operations.
 *
 * <p>This controller handles HTTP requests related to transaction reversal management and delegates business logic to the {@link TransactionReversalService}.</p>
 */
@RestController
@RequestMapping("/transactions/transaction-reversals")
public class TransactionReversalController {

    private final TransactionReversalService transactionReversalService;
    private final PersonRepository personRepository;

    /**
     * Constructs an instance of {@link TransactionReversalController} with the specified {@link TransactionReversalService} and {@link PersonRepository}.
     *
     * @param transactionReversalService the service for managing transaction reversals
     * @param personRepository           the repository for accessing person entities
     */
    public TransactionReversalController(TransactionReversalService transactionReversalService, PersonRepository personRepository) {
        this.transactionReversalService = transactionReversalService;
        this.personRepository = personRepository;
    }

    /**
     * Retrieves all transaction reversals.
     *
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getAllTransactionReversals() {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getAllTransactionReversals());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all completed deposit transaction reversals.
     *
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/completed/deposits")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getAllCompletedDepositReversals() {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getAllCompletedDepositReversals());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all completed withdrawal transaction reversals.
     *
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/completed/withdrawals")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getAllCompletedWithdrawalReversals() {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getAllCompletedWithdrawalsReversals());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all completed transfer transaction reversals.
     *
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/completed/transfers")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getAllCompletedTransferReversals() {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getAllCompletedTransfersReversals());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all completed PIX transfer transaction reversals.
     *
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/completed/transfers/pix-transfers")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getAllCompletedPixTransferReversals() {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getAllCompletedPixTransfersReversals());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all completed TED transfer transaction reversals.
     *
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("{reversalId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionReversalProfileResponse> getTransactionReversalById(@PathVariable Long reversalId) {
        TransactionReversal transactionReversal = transactionReversalService.getTransactionReversalById(reversalId);
        return ResponseEntity.ok(mapToTransactionReversalProfileResponse(transactionReversal));
    }

    /**
     * Retrieves all completed TED transfer transaction reversals.
     *
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/originalTransaction/{originalTransactionId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<TransactionReversalProfileResponse> getTransactionReversalByOriginalTransactionId(@PathVariable Long originalTransactionId) {
        TransactionReversal transactionReversal = transactionReversalService.getTransactionReversalByOriginalTransactionId(originalTransactionId);
        return ResponseEntity.ok(mapToTransactionReversalProfileResponse(transactionReversal));
    }

    /**
     * Retrieves all transaction reversals requested by a specific user.
     *
     * @param requesterId the ID of the user who requested the reversals
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/requested-by/{requesterId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getTransactionReversalsByRequesterId(@PathVariable Long requesterId) {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getTransactionReversalsByRequestedById(requesterId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all transaction reversals reviewed by a specific user.
     *
     * @param reviewedById the ID of the user who reviewed the reversals
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/reviewed-by/{reviewedById}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getTransactionReversalsByReviewedById(@PathVariable Long reviewedById) {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getTransactionReversalsByReviewedById(reviewedById));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all transaction reversals by their status.
     *
     * @param status the status of the transaction reversals to retrieve
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/status")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getTransactionReversalsByStatus(@RequestParam ReversalStatus status) {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getTransactionReversalsByStatus(status));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves all pending transaction reversals.
     *
     * @return a ResponseEntity containing a list of TransactionReversalProfileResponse objects or no content if none found
     */
    @GetMapping("/search/reason")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<TransactionReversalProfileResponse>> getTransactionReversalsByReason(@RequestParam ReversalReason reason) {
        List<TransactionReversalProfileResponse> response = toProfiles(transactionReversalService.getTransactionReversalsByReason(reason));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }


    /**
     * Handles the request for a transaction reversal.
     *
     * <p>This endpoint allows users to request a reversal of an existing transaction.</p>
     *
     * <p>The request must include the ID of the original transaction, the account ID, and the reason for the reversal.</p>
     *
     * @param request        the request body containing the details of the transaction reversal request
     * @param authentication the authentication object representing the currently authenticated user
     * @return a ResponseEntity containing the details of the created transaction reversal process response
     */
    @PostMapping
    @PreAuthorize("@transactionAuthorization.canRequestReversalTransactions(#request.originalTransactionId, #request.accountId, authentication)")
    public ResponseEntity<TransactionReversalProcessResponse> requestReversal(@Valid @RequestBody TransactionReversalProcessRequest request,
                                                                              Authentication authentication) {

        TransactionReversal reversal = transactionReversalService.requestTransactionReversal(
                request.originalTransactionId(),
                request.accountId(),
                request.reason(),
                authentication
        );

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(reversal.getId())
                .toUri();

        return ResponseEntity.created(uri).body(new TransactionReversalProcessResponse(
                reversal.getId(),
                reversal.getOriginalTransaction().getId(),
                reversal.getReversalTransaction() != null ? reversal.getReversalTransaction().getId() : null,
                reversal.getRequestedBy().getId(),
                reversal.getReviewedBy() != null ? reversal.getReviewedBy().getId() : null,
                reversal.getStatus(),
                reversal.getReason(),
                reversal.getFailureDetails()
        ));
    }

    /**
     * Approves a transaction reversal request.
     *
     * <p>This endpoint allows authorized employees to approve a pending transaction reversal request.</p>
     *
     * @param reversalRequestId the ID of the transaction reversal request to approve
     * @param request           the request body containing the account ID for the approval process
     * @param authentication    the authentication object representing the currently authenticated user
     * @return a ResponseEntity containing the details of the approved transaction reversal profile response
     */
    @PostMapping("/{reversalRequestId}/approve")
    @PreAuthorize("@transactionAuthorization.canApproveReversalTransactions(#reversalRequestId, authentication)")
    public ResponseEntity<TransactionReversalProfileResponse> approveReversal(@PathVariable Long reversalRequestId,
                                                                              @Valid @RequestBody TransactionReversalProcessRequest request,
                                                                              Authentication authentication) {

        Employee reviewedBy = findAuthenticatedEmployee(authentication);
        TransactionReversal reversal = transactionReversalService.approveTransactionReversal(reversalRequestId, request.accountId(), reviewedBy, authentication);
        return ResponseEntity.ok(mapToTransactionReversalProfileResponse(reversal));
    }

    /**
     * Rejects a transaction reversal request.
     *
     * <p>This endpoint allows authorized employees to reject a pending transaction reversal request.</p>
     *
     * @param reversalRequestId the ID of the transaction reversal request to reject
     * @param request           the request body containing the account ID for the rejection process
     * @param authentication    the authentication object representing the currently authenticated user
     * @return a ResponseEntity containing the details of the rejected transaction reversal profile response
     */
    @PostMapping("/{reversalRequestId}/reject")
    @PreAuthorize("@transactionAuthorization.canApproveReversalTransactions(#reversalRequestId, authentication)")
    public ResponseEntity<TransactionReversalProfileResponse> rejectReversal(@PathVariable Long reversalRequestId,
                                                                             @Valid @RequestBody TransactionReversalProcessRequest request,
                                                                             Authentication authentication) {

        Employee reviewedBy = findAuthenticatedEmployee(authentication);
        TransactionReversal reversal = transactionReversalService.rejectTransactionReversal(reversalRequestId, request.accountId(), reviewedBy, authentication);
        return ResponseEntity.ok(mapToTransactionReversalProfileResponse(reversal));
    }

    // AUXILIARY

    private TransactionReversalProfileResponse mapToTransactionReversalProfileResponse(TransactionReversal transactionReversal) {
        return new TransactionReversalProfileResponse(
                transactionReversal.getId(),
                transactionReversal.getOriginalTransaction().getId(),
                transactionReversal.getReversalTransaction() != null ? transactionReversal.getReversalTransaction().getId() : null,
                transactionReversal.getRequestedBy().getId(),
                transactionReversal.getReviewedBy() != null ? transactionReversal.getReviewedBy().getId() : null,
                transactionReversal.getStatus(),
                transactionReversal.getReason(),
                transactionReversal.getFailureDetails()
        );
    }

    private List<TransactionReversalProfileResponse> toProfiles(List<TransactionReversal> transactionReversals) {
        return transactionReversals.stream()
                .map(this::mapToTransactionReversalProfileResponse)
                .toList();
    }

    private Employee findAuthenticatedEmployee(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken jwt)) {
            throw new AccessDeniedException("Authenticated JWT is required.");
        }

        Object rawUserId = jwt.getToken().getClaim("user_id");
        String identityType = jwt.getToken().getClaimAsString("identity_type");

        if (rawUserId == null || !UserIdentityType.EMPLOYEE.name().equals(identityType)) {
            throw new AccessDeniedException("An authenticated employee is required.");
        }

        Long userId;
        try {
            userId = Long.valueOf(rawUserId.toString());
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("The authenticated user ID is invalid.");
        }

        Person person = personRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new AccessDeniedException("The authenticated employee was not found."));

        if (!(person instanceof Employee employee)) {
            throw new AccessDeniedException("The authenticated user is not an employee.");
        }
        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new AccessDeniedException("Only an active employee can review a reversal request.");
        }

        return employee;
    }
}
