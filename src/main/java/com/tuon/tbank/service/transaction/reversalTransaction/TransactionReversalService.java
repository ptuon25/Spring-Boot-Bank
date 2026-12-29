package com.tuon.tbank.service.transaction.reversalTransaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.person.Client;
import com.tuon.tbank.entity.person.Employee;
import com.tuon.tbank.entity.person.Person;
import com.tuon.tbank.entity.transaction.*;
import com.tuon.tbank.entity.transaction.reversalTransaction.TransactionReversal;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.enums.auth.UserIdentityType;
import com.tuon.tbank.enums.person.EmployeeStatus;
import com.tuon.tbank.enums.transaction.ReversalReason;
import com.tuon.tbank.enums.transaction.ReversalStatus;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.DatabaseException;
import com.tuon.tbank.exception.serviceException.InsufficientBalanceException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.person.PersonRepository;
import com.tuon.tbank.repository.transaction.*;
import com.tuon.tbank.repository.transaction.reversalTransaction.TransactionReversalRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Service class for managing transaction reversals.
 *
 * <p>This service provides methods to handle transaction reversal requests, including
 * creating, retrieving, and validating reversal transactions.</p>
 */
@Slf4j
@Service
public class TransactionReversalService {

    private final TransactionReversalRepository transactionReversalRepository;
    private final TransactionRepository transactionRepository;
    private final DepositRepository depositRepository;
    private final WithdrawalRepository withdrawalRepository;
    private final TransferRepository transferRepository;
    private final PixTransferRepository pixTransferRepository;
    private final PixKeyRepository pixKeyRepository;
    private final PersonRepository personRepository;

    private final Clock clock;
    private final TransactionTemplate transactionTemplate;
    private final TransactionTemplate failureTransactionTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Constructs a new TransactionReversalService with the specified repositories and dependencies.
     *
     * @param transactionReversalRepository the repository for managing TransactionReversal entities
     * @param transactionRepository         the repository for managing Transaction entities
     * @param depositRepository             the repository for managing Deposit entities
     * @param withdrawalRepository          the repository for managing Withdrawal entities
     * @param transferRepository            the repository for managing Transfer entities
     * @param pixTransferRepository         the repository for managing PixTransfer entities
     * @param pixKeyRepository              the repository for managing PixKey entities
     * @param personRepository              the repository for managing Person entities
     * @param clock                         the clock used for time-related operations
     * @param transactionTemplate           the transaction template for executing transactional operations
     */
    public TransactionReversalService(TransactionReversalRepository transactionReversalRepository, TransactionRepository transactionRepository, DepositRepository depositRepository,
                                      WithdrawalRepository withdrawalRepository, TransferRepository transferRepository,
                                      PixTransferRepository pixTransferRepository, PixKeyRepository pixKeyRepository,
                                      PersonRepository personRepository, Clock clock, TransactionTemplate transactionTemplate,
                                      PlatformTransactionManager transactionManager) {
        this.transactionReversalRepository = transactionReversalRepository;
        this.transactionRepository = transactionRepository;
        this.depositRepository = depositRepository;
        this.withdrawalRepository = withdrawalRepository;
        this.transferRepository = transferRepository;
        this.pixTransferRepository = pixTransferRepository;
        this.pixKeyRepository = pixKeyRepository;
        this.personRepository = personRepository;
        this.clock = clock;
        this.transactionTemplate = transactionTemplate;
        this.failureTransactionTemplate = new TransactionTemplate(transactionManager);
        this.failureTransactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Retrieves all transaction reversals.
     *
     * @return a list of all TransactionReversal entities
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<TransactionReversal> getAllTransactionReversals() {
        return transactionReversalRepository.findAll();
    }

    /**
     * Retrieves all completed deposit reversals.
     *
     * @return a list of all completed deposit TransactionReversal entities
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<TransactionReversal> getAllCompletedDepositReversals() {
        return transactionReversalRepository.findAllByOriginalDepositAndStatus(
                ReversalStatus.APPROVED
        );
    }

    /**
     * Retrieves all completed withdrawals reversals.
     *
     * @return a list of all completed deposit TransactionReversal entities
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<TransactionReversal> getAllCompletedWithdrawalsReversals() {
        return transactionReversalRepository.findAllByOriginalWithdrawalAndStatus(
                ReversalStatus.APPROVED
        );
    }

    /**
     * Retrieves all completed transfers reversals.
     *
     * @return a list of all completed transfer TransactionReversal entities
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<TransactionReversal> getAllCompletedTransfersReversals() {
        return transactionReversalRepository.findAllByOriginalTransferAndStatus(
                ReversalStatus.APPROVED
        );
    }

    /**
     * Retrieves all completed pix transfers reversals.
     *
     * @return a list of all completed pix transfer TransactionReversal entities
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<TransactionReversal> getAllCompletedPixTransfersReversals() {
        return transactionReversalRepository.findAllByOriginalPixTransferAndStatus(
                ReversalStatus.APPROVED
        );
    }

    /**
     * Retrieves a transaction reversal by its ID.
     *
     * @param reversalId the ID of the transaction reversal
     * @return the TransactionReversal entity with the specified ID
     * @throws ResourceNotFoundException if the transaction reversal is not found
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public TransactionReversal getTransactionReversalById(Long reversalId) {
        if (!transactionReversalRepository.existsById(reversalId)) {
            throw new ResourceNotFoundException("Transaction Reversal not found with ID: " + reversalId);
        }
        Optional<TransactionReversal> transactionReversalOptional = transactionReversalRepository.findById(reversalId);
        return transactionReversalOptional.orElseThrow(() -> new ResourceNotFoundException("Transaction Reversal not found with ID: " + reversalId));
    }

    /**
     * Retrieves a transaction reversal by the ID of the original transaction.
     *
     * @param originalTransactionId the ID of the original transaction
     * @return the TransactionReversal entity associated with the specified original transaction ID
     * @throws ResourceNotFoundException if the transaction reversal is not found
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public TransactionReversal getTransactionReversalByOriginalTransactionId(Long originalTransactionId) {
        if (originalTransactionId == null || originalTransactionId <= 0) {
            throw new BusinessException("Original Transaction ID cannot be null or zero");
        }
        Optional<TransactionReversal> transactionReversalOptional = transactionReversalRepository.findByOriginalTransactionId(originalTransactionId);
        return transactionReversalOptional.orElseThrow(() -> new ResourceNotFoundException("Transaction Reversal not found with Original Transaction ID: " + originalTransactionId));
    }

    /**
     * Retrieves all transaction reversals requested by a specific person.
     *
     * @param requestedById the ID of the person who requested the transaction reversal
     * @return a list of TransactionReversal entities requested by the specified person
     * @throws BusinessException if the requestedById is null or less than or equal to zero
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<TransactionReversal> getTransactionReversalsByRequestedById(Long requestedById) {
        if (requestedById == null || requestedById <= 0) {
            throw new BusinessException("Requested By ID cannot be null or zero");
        }
        return transactionReversalRepository.findByRequestedById(requestedById);
    }

    /**
     * Retrieves all transaction reversals reviewed by a specific employee.
     *
     * @param reviewedById the ID of the employee who reviewed the transaction reversal
     * @return a list of TransactionReversal entities reviewed by the specified employee
     * @throws BusinessException if the reviewedById is null or less than or equal to zero
     */
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public List<TransactionReversal> getTransactionReversalsByReviewedById(Long reviewedById) {
        if (reviewedById == null || reviewedById <= 0) {
            throw new BusinessException("Reviewed By ID cannot be null or zero");
        }
        return transactionReversalRepository.findByReviewedById(reviewedById);
    }

    /**
     * Retrieves all transaction reversals with a specific status.
     *
     * @param status the status of the transaction reversal
     * @return a list of TransactionReversal entities with the specified status
     * @throws BusinessException if the status is null or invalid
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<TransactionReversal> getTransactionReversalsByStatus(ReversalStatus status) {
        if (status == null) {
            throw new BusinessException("Status cannot be null");
        }
        if (!List.of(ReversalStatus.values()).contains(status)) {
            throw new BusinessException("Invalid status: " + status);
        }
        return transactionReversalRepository.findByStatus(status);
    }

    /**
     * Retrieves all transaction reversals with a specific reason.
     *
     * @param reason the reason for the transaction reversal
     * @return a list of TransactionReversal entities with the specified reason
     * @throws BusinessException if the reason is null or invalid
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<TransactionReversal> getTransactionReversalsByReason(ReversalReason reason) {
        if (reason == null) {
            throw new BusinessException("Reason cannot be null");
        }
        if (!List.of(ReversalReason.values()).contains(reason)) {
            throw new BusinessException("Invalid reason: " + reason);
        }
        return transactionReversalRepository.findByReason(reason);
    }

    /**
     * Requests a transaction reversal for a specific original transaction.
     *
     * <p>This method creates a new transaction reversal request for the specified original transaction.</p>
     *
     * <ul>
     *   <li>The original transaction must exist and be valid for reversal.</li>
     *   <li>The account associated with the original transaction must be accessible.</li>
     *   <li>The requester must have the necessary permissions to initiate a reversal.</li>
     * </ul>
     *
     * @param originalTransactionId the ID of the original transaction to be reversed
     * @param accountId             the ID of the account associated with the original transaction
     * @param reason                the reason for requesting the reversal
     * @param authentication        the authentication token of the requester
     * @return the created TransactionReversal entity
     * @throws BusinessException if any validation fails or if a reversal already exists for the original transaction
     */
    @PreAuthorize("@transactionAuthorization.canRequestReversalTransactions(#originalTransactionId, #accountId, authentication)")
    public TransactionReversal requestTransactionReversal(Long originalTransactionId,
                                                          Long accountId,
                                                          ReversalReason reason,
                                                          Authentication authentication) {

        Person requestedBy = findAuthenticatedRequester(authentication);

        try {
            return transactionTemplate.execute(status -> {
                Transaction originalTransaction = getOriginalTransactionByIdAndLock(originalTransactionId);

                validateOriginalTransactionForReversal(originalTransaction);
                checksIfTheOriginalTransactionBelongsToAccount(originalTransaction, accountId);

                TransactionReversal reversal = new TransactionReversal(null, originalTransaction, null,
                        requestedBy, null,
                        ReversalStatus.PENDING, reason);

                try {
                    return transactionReversalRepository.saveAndFlush(reversal);
                } catch (DataIntegrityViolationException e) {
                    log.error("Database constraint violation while requesting transaction reversal for original transaction ID {}: {}", originalTransactionId, e.getMessage());
                    throw new DatabaseException("Could not request transaction reversal due to a database constraint.");
                }
            });
        } catch (RuntimeException e) {
            log.error("Error while requesting reversal for transaction ID {}", originalTransactionId, e);
            throw e;
        } finally {
            log.info("Transaction reversal request process for original transaction ID {}.", originalTransactionId);
            if (log.isDebugEnabled()) {
                log.debug("Request details - Original Transaction ID: {}, Account ID: {}, Reason: {}, Requested By: {}",
                        originalTransactionId, accountId, reason, requestedBy.getId());
            }
        }
    }

    /**
     * Approves a transaction reversal request and executes the reversal.
     *
     * <p>This method approves a pending transaction reversal request and executes the reversal, updating the status of the reversal and the original transaction.</p>
     *
     * <ul>
     *   <li>The reversal request must be in a PENDING state.</li>
     *   <li>The original transaction must be valid and associated with the specified account.</li>
     *   <li>The reviewer must be an active employee with the necessary permissions.</li>
     * </ul>
     *
     * @param reversalRequestId the ID of the transaction reversal request to approve
     * @param accountId         the ID of the account associated with the original transaction
     * @param reviewedBy        the employee who approves the request
     * @param authentication    the authentication token of the requester
     * @return the updated TransactionReversal entity after approval and execution
     * @throws BusinessException if any validation fails or if the reversal cannot be executed
     */
    @PreAuthorize("@transactionAuthorization.canApproveReversalTransactions(#reversalRequestId, authentication)")
    public TransactionReversal approveTransactionReversal(Long reversalRequestId,
                                                          Long accountId,
                                                          Employee reviewedBy,
                                                          Authentication authentication) {

        Person reviewer = findAuthenticatedRequester(authentication);
        if (!(reviewer instanceof Employee authenticatedReviewer)) {
            throw new AccessDeniedException("Only an authenticated employee can review a reversal request.");
        }
        if (reviewedBy == null || !reviewer.getId().equals(reviewedBy.getId())) {
            throw new AccessDeniedException("Authenticated employee does not match the provided reviewer.");
        }
        if (authenticatedReviewer.getStatus() != EmployeeStatus.ACTIVE) {
            throw new AccessDeniedException("Only an active employee can review a reversal request.");
        }

        AtomicBoolean reversalExecutionAttempted = new AtomicBoolean(false);
        try {
            return transactionTemplate.execute(status -> {
                TransactionReversal transactionReversal = getTransactionReversalByIdAndLock(reversalRequestId);
                if (transactionReversal.getStatus() != ReversalStatus.PENDING) {
                    throw new BusinessException("Only PENDING reversal requests can be approved.");
                }

                checksIfTheOriginalTransactionBelongsToAccount(transactionReversal.getOriginalTransaction(), accountId);
                logSimilarReversalRequest(transactionReversal, authenticatedReviewer, ReversalStatus.APPROVED);

                Transaction originalTransaction = transactionReversal.getOriginalTransaction();

                reversalExecutionAttempted.set(true);
                return switch (originalTransaction) {
                    case Deposit deposit -> executeDepositReversal(reversalRequestId, authentication);
                    case Withdrawal withdrawal -> executeWithdrawalReversal(reversalRequestId, authentication);
                    case PixTransfer pixTransfer -> executePixTransferReversal(reversalRequestId, authentication);
                    case Transfer transfer -> executeTransferReversal(reversalRequestId, authentication);
                    case null, default -> throw new BusinessException("Unsupported transaction type for reversal.");
                };
            });
        } catch (RuntimeException e) {
            if (reversalExecutionAttempted.get()) {
                try {
                    recordFailedTransactionReversal(reversalRequestId, authenticatedReviewer, failureReason(e));
                } catch (RuntimeException recordingFailure) {
                    e.addSuppressed(recordingFailure);
                    log.error("Could not record failed reversal request ID {}", reversalRequestId, recordingFailure);
                }
            }
            log.error("Error occurred while approving transaction reversal request ID {}", reversalRequestId, e);
            throw e;
        } finally {
            log.info("Transaction reversal approval process for request ID {}.", reversalRequestId);
            if (log.isDebugEnabled()) {
                log.debug("Approval details - Reversal Request ID: {}, Account ID: {}, Reviewed By: {}",
                        reversalRequestId, accountId, authenticatedReviewer.getId());
            }
        }
    }

    /**
     * Rejects a transaction reversal request.
     *
     * <p>This method rejects a pending transaction reversal request, updating the status of the reversal and the original transaction.</p>
     *
     * <ul>
     *   <li>The reversal request must be in a PENDING state.</li>
     *   <li>The original transaction must be valid and associated with the specified account.</li>
     *   <li>The reviewer must be an active employee with the necessary permissions.</li>
     * </ul>
     *
     * @param reversalRequestId the ID of the transaction reversal request to reject
     * @param accountId         the ID of the account associated with the original transaction
     * @param reviewedBy        the employee who rejects the request
     * @param authentication    the authentication token of the requester
     * @return the updated TransactionReversal entity after rejection
     * @throws BusinessException if any validation fails or if the reversal cannot be rejected
     */
    @PreAuthorize("@transactionAuthorization.canApproveReversalTransactions(#reversalRequestId, authentication)")
    public TransactionReversal rejectTransactionReversal(Long reversalRequestId,
                                                         Long accountId,
                                                         Employee reviewedBy,
                                                         Authentication authentication) {

        Person reviewer = findAuthenticatedRequester(authentication);
        if (!(reviewer instanceof Employee authenticatedReviewer)) {
            throw new AccessDeniedException("Only an authenticated employee can review a reversal request.");
        }
        if (reviewedBy == null || !reviewer.getId().equals(reviewedBy.getId())) {
            throw new AccessDeniedException("Authenticated employee does not match the provided reviewer.");
        }
        if (authenticatedReviewer.getStatus() != EmployeeStatus.ACTIVE) {
            throw new AccessDeniedException("Only an active employee can review a reversal request.");
        }

        try {
            return transactionTemplate.execute(status -> {
                TransactionReversal transactionReversal = getTransactionReversalByIdAndLock(reversalRequestId);
                if (transactionReversal.getStatus() != ReversalStatus.PENDING) {
                    throw new BusinessException("Only PENDING reversal requests can be rejected.");
                }

                checksIfTheOriginalTransactionBelongsToAccount(transactionReversal.getOriginalTransaction(), accountId);
                logSimilarReversalRequest(transactionReversal, authenticatedReviewer, ReversalStatus.REJECTED);

                transactionReversal.reject(authenticatedReviewer);
                return transactionReversalRepository.saveAndFlush(transactionReversal);
            });
        } catch (RuntimeException e) {
            log.error("Error occurred while rejecting transaction reversal for request ID {}: {}", reversalRequestId, e.getMessage(), e);
            throw e;
        } finally {
            log.info("Transaction reversal reject process for request ID {}.", reversalRequestId);
            if (log.isDebugEnabled()) {
                log.debug("Reject details - Reversal Request ID: {}, Account ID: {}, Reviewed By: {}",
                        reversalRequestId, accountId, authenticatedReviewer.getId());
            }
        }
    }

    // AUXILIARY

    /**
     * Executes a deposit reversal for a specific transaction reversal request.
     *
     * @param reversalRequestId the ID of the transaction reversal request
     * @param authentication    the authentication token of the requester
     * @return the updated TransactionReversal entity after executing the reversal
     * @throws BusinessException if any validation fails or if the reversal cannot be executed
     */
    private TransactionReversal executeDepositReversal(Long reversalRequestId, Authentication authentication) {
        if (reversalRequestId == null || reversalRequestId <= 0) {
            throw new BusinessException("Reversal request ID must be a positive number.");
        }

        TransactionReversal transactionReversal = getTransactionReversalByIdAndLock(reversalRequestId);
        if (transactionReversal.getStatus() != ReversalStatus.PENDING) {
            throw new BusinessException("Only PENDING reversal requests can be approved.");
        }

        Long originalTransactionId = transactionReversal.getOriginalTransaction().getId();
        Transaction originalTransaction = getOriginalTransactionByIdAndLock(originalTransactionId);
        if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new BusinessException("Only COMPLETED original transactions can be reversed.");
        }
        if (!(originalTransaction instanceof Deposit deposit)) {
            throw new BusinessException("Original transaction is not a Deposit type.");
        }

        Person reviewer = findAuthenticatedRequester(authentication);
        if (!(reviewer instanceof Employee authenticatedEmployee)) {
            throw new AccessDeniedException("Only an authenticated employee can approve a reversal request.");
        }

        BigDecimal originalAmount = deposit.getAmount().setScale(2, RoundingMode.HALF_EVEN);
        if (originalAmount.signum() <= 0) {
            throw new BusinessException("Original deposit amount must be greater than zero.");
        }
        Account destinationAccount = deposit.getDestinationAccount();
        if (destinationAccount == null) {
            throw new BusinessException("Original deposit has no destination account.");
        }
        if (!destinationAccount.getStatus().equals(AccountStatus.ACTIVE)) {
            throw new BusinessException("Destination account is not active.");
        }
        if (destinationAccount.isDeleted()) {
            throw new BusinessException("Destination account is deleted.");
        }
        BigDecimal currentBalance = destinationAccount.getBalance().setScale(2, RoundingMode.HALF_EVEN);
        if (currentBalance.compareTo(originalAmount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient funds in the destination account to reverse the deposit.");
        }

        Withdrawal reversalTransaction = new Withdrawal(null, originalAmount, LocalDateTime.now(clock), TransactionStatus.PENDING, destinationAccount);

        destinationAccount.debit(originalAmount);
        reversalTransaction.markAsCompleted();
        originalTransaction.markAsReversed();
        transactionReversal.approve(authenticatedEmployee, reversalTransaction);

        try {
            withdrawalRepository.saveAndFlush(reversalTransaction);
            transactionRepository.saveAndFlush(originalTransaction);
            return transactionReversalRepository.saveAndFlush(transactionReversal);
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation while executing deposit reversal for original transaction ID {}",
                    originalTransactionId, e);
            throw new DatabaseException("Could not execute deposit reversal due to a database constraint.");
        }
    }

    /**
     * Executes a withdrawal reversal for a specific transaction reversal request.
     *
     * @param reversalRequestId the ID of the transaction reversal request
     * @param authentication    the authentication token of the requester
     * @return the updated TransactionReversal entity after executing the reversal
     * @throws BusinessException if any validation fails or if the reversal cannot be executed
     */
    private TransactionReversal executeWithdrawalReversal(Long reversalRequestId, Authentication authentication) {
        if (reversalRequestId == null || reversalRequestId <= 0) {
            throw new BusinessException("Reversal request ID must be a positive number.");
        }

        TransactionReversal transactionReversal = getTransactionReversalByIdAndLock(reversalRequestId);
        if (transactionReversal.getStatus() != ReversalStatus.PENDING) {
            throw new BusinessException("Only PENDING reversal requests can be approved.");
        }

        Long originalTransactionId = transactionReversal.getOriginalTransaction().getId();
        Transaction originalTransaction = getOriginalTransactionByIdAndLock(originalTransactionId);
        if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new BusinessException("Only COMPLETED original transactions can be reversed.");
        }
        if (!(originalTransaction instanceof Withdrawal withdrawal)) {
            throw new BusinessException("Original transaction is not a Withdrawal type.");
        }

        Person reviewer = findAuthenticatedRequester(authentication);
        if (!(reviewer instanceof Employee authenticatedEmployee)) {
            throw new AccessDeniedException("Only an authenticated employee can approve a reversal request.");
        }

        BigDecimal originalAmount = withdrawal.getAmount().setScale(2, RoundingMode.HALF_EVEN);
        if (originalAmount.signum() <= 0) {
            throw new BusinessException("Original deposit amount must be greater than zero.");
        }

        Account sourceAccount = withdrawal.getSourceAccount();
        if (sourceAccount == null) {
            throw new BusinessException("Original withdrawal has no source account.");
        }
        if (!sourceAccount.getStatus().equals(AccountStatus.ACTIVE)) {
            throw new BusinessException("Source account is not active.");
        }
        if (sourceAccount.isDeleted()) {
            throw new BusinessException("Source account is deleted.");
        }

        Deposit reversalTransaction = new Deposit(null, originalAmount, LocalDateTime.now(clock), TransactionStatus.PENDING, sourceAccount);

        sourceAccount.credit(originalAmount);
        reversalTransaction.markAsCompleted();
        originalTransaction.markAsReversed();
        transactionReversal.approve(authenticatedEmployee, reversalTransaction);

        try {
            depositRepository.saveAndFlush(reversalTransaction);
            transactionRepository.saveAndFlush(originalTransaction);
            return transactionReversalRepository.saveAndFlush(transactionReversal);
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation while executing withdrawal reversal for original transaction ID {}",
                    originalTransactionId, e);
            throw new DatabaseException("Could not execute withdrawal reversal due to a database constraint.");
        }
    }

    /**
     * Executes a transfer reversal for a specific transaction reversal request.
     *
     * @param reversalRequestId the ID of the transaction reversal request
     * @param authentication    the authentication token of the requester
     * @return the updated TransactionReversal entity after executing the reversal
     * @throws BusinessException if any validation fails or if the reversal cannot be executed
     */
    private TransactionReversal executeTransferReversal(Long reversalRequestId, Authentication authentication) {
        if (reversalRequestId == null || reversalRequestId <= 0) {
            throw new BusinessException("Reversal request ID must be a positive number.");
        }

        TransactionReversal transactionReversal = getTransactionReversalByIdAndLock(reversalRequestId);
        if (transactionReversal.getStatus() != ReversalStatus.PENDING) {
            throw new BusinessException("Only PENDING reversal requests can be approved.");
        }

        Long originalTransactionId = transactionReversal.getOriginalTransaction().getId();
        Transaction originalTransaction = getOriginalTransactionByIdAndLock(originalTransactionId);
        if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new BusinessException("Only COMPLETED original transactions can be reversed.");
        }
        if (originalTransaction instanceof PixTransfer) {
            throw new BusinessException("Use executePixTransferReversal for Pix transfers.");
        }
        if (originalTransaction.getClass() != Transfer.class) {
            throw new BusinessException("Original transaction is not a supported Transfer type.");
        }

        Transfer transfer = (Transfer) originalTransaction;

        Person reviewer = findAuthenticatedRequester(authentication);
        if (!(reviewer instanceof Employee authenticatedEmployee)) {
            throw new AccessDeniedException("Only an authenticated employee can approve a reversal request.");
        }

        BigDecimal originalAmount = transfer.getAmount().setScale(2, RoundingMode.HALF_EVEN);
        if (originalAmount.signum() <= 0) {
            throw new BusinessException("Original transfer amount must be greater than zero.");
        }

        Account sourceAccount = transfer.getSourceAccount();
        if (sourceAccount == null) {
            throw new BusinessException("Original transfer has no source account.");
        }
        if (!sourceAccount.getStatus().equals(AccountStatus.ACTIVE)) {
            throw new BusinessException("Source account is not active.");
        }
        if (sourceAccount.isDeleted()) {
            throw new BusinessException("Source account is deleted.");
        }
        Account destinationAccount = transfer.getDestinationAccount();
        if (destinationAccount == null) {
            throw new BusinessException("Original transfer has no destination account.");
        }
        if (!destinationAccount.getStatus().equals(AccountStatus.ACTIVE)) {
            throw new BusinessException("Destination account is not active.");
        }
        if (destinationAccount.isDeleted()) {
            throw new BusinessException("Destination account is deleted.");
        }

        BigDecimal currentBalance = destinationAccount.getBalance().setScale(2, RoundingMode.HALF_EVEN);
        if (currentBalance.compareTo(originalAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient funds in the destination account to reverse the deposit.");
        }

        Transfer reversalTransaction = new Transfer(null, originalAmount, LocalDateTime.now(clock), TransactionStatus.PENDING, destinationAccount, sourceAccount);

        destinationAccount.debit(originalAmount);
        sourceAccount.credit(originalAmount);
        reversalTransaction.markAsCompleted();
        originalTransaction.markAsReversed();
        transactionReversal.approve(authenticatedEmployee, reversalTransaction);

        try {
            transferRepository.saveAndFlush(reversalTransaction);
            transactionRepository.saveAndFlush(originalTransaction);
            return transactionReversalRepository.saveAndFlush(transactionReversal);
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation while executing transfer reversal for original transaction ID {}",
                    originalTransactionId, e);
            throw new DatabaseException("Could not execute transfer reversal due to a database constraint.");
        }
    }

    /**
     * Executes a Pix transfer reversal for a specific transaction reversal request.
     *
     * @param reversalRequestId the ID of the transaction reversal request
     * @param authentication    the authentication token of the requester
     * @return the updated TransactionReversal entity after executing the reversal
     * @throws BusinessException if any validation fails or if the reversal cannot be executed
     */
    private TransactionReversal executePixTransferReversal(Long reversalRequestId, Authentication authentication) {
        if (reversalRequestId == null || reversalRequestId <= 0) {
            throw new BusinessException("Reversal request ID must be a positive number.");
        }

        TransactionReversal transactionReversal = getTransactionReversalByIdAndLock(reversalRequestId);
        if (transactionReversal.getStatus() != ReversalStatus.PENDING) {
            throw new BusinessException("Only PENDING reversal requests can be approved.");
        }

        Long originalTransactionId = transactionReversal.getOriginalTransaction().getId();
        Transaction originalTransaction = getOriginalTransactionByIdAndLock(originalTransactionId);
        if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new BusinessException("Only COMPLETED original transactions can be reversed.");
        }
        if (!(originalTransaction instanceof PixTransfer pixTransfer)) {
            throw new BusinessException("Original transaction is not a Pix Transfer type.");
        }

        Person reviewer = findAuthenticatedRequester(authentication);
        if (!(reviewer instanceof Employee authenticatedEmployee)) {
            throw new AccessDeniedException("Only an authenticated employee can approve a reversal request.");
        }

        BigDecimal originalAmount = pixTransfer.getAmount().setScale(2, RoundingMode.HALF_EVEN);
        if (originalAmount.signum() <= 0) {
            throw new BusinessException("Original pix transfer amount must be greater than zero.");
        }

        Account sourceAccount = pixTransfer.getSourceAccount();
        if (sourceAccount == null) {
            throw new BusinessException("Original Pix transfer has no source account.");
        }
        if (!sourceAccount.getStatus().equals(AccountStatus.ACTIVE)) {
            throw new BusinessException("Source account is not active.");
        }
        if (sourceAccount.isDeleted()) {
            throw new BusinessException("Source account is deleted.");
        }
        Account destinationAccount = pixTransfer.getDestinationAccount();
        if (destinationAccount == null) {
            throw new BusinessException("Original Pix transfer has no destination account.");
        }
        if (!destinationAccount.getStatus().equals(AccountStatus.ACTIVE)) {
            throw new BusinessException("Destination account is not active.");
        }
        if (destinationAccount.isDeleted()) {
            throw new BusinessException("Destination account is deleted.");
        }

        BigDecimal currentBalance = destinationAccount.getBalance().setScale(2, RoundingMode.HALF_EVEN);
        if (currentBalance.compareTo(originalAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient funds in the destination account to reverse the deposit.");
        }

        List<PixKey> returnKeys = pixKeyRepository.findAllByDestinationAccountId(sourceAccount.getId());
        if (returnKeys.isEmpty()) {
            throw new ResourceNotFoundException("No Pix key is registered for the original source account.");
        }
        String returnKey = returnKeys.getFirst().getKeyValue();
        if (returnKey == null || returnKey.isBlank()) {
            throw new BusinessException("The Pix key for the original source account is invalid.");
        }

        String endToEndId = generateEndToEndId();

        PixTransfer reversalTransaction = new PixTransfer(null, originalAmount, LocalDateTime.now(clock), TransactionStatus.PENDING, destinationAccount, sourceAccount, returnKey, endToEndId);

        destinationAccount.debit(originalAmount);
        sourceAccount.credit(originalAmount);
        reversalTransaction.markAsCompleted();
        originalTransaction.markAsReversed();
        transactionReversal.approve(authenticatedEmployee, reversalTransaction);

        try {
            pixTransferRepository.saveAndFlush(reversalTransaction);
            transactionRepository.saveAndFlush(originalTransaction);
            return transactionReversalRepository.saveAndFlush(transactionReversal);
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation while executing pix transfer reversal for original transaction ID {}",
                    originalTransactionId, e);
            throw new DatabaseException("Could not execute pix transfer reversal due to a database constraint.");
        }
    }

    /**
     * Records a failed transaction reversal attempt and updates the status accordingly.
     *
     * @param reversalRequestId the ID of the transaction reversal request
     * @param reviewer          the employee who reviewed the failed reversal attempt
     * @param failureDetails    a description of the execution failure
     */
    private void recordFailedTransactionReversal(Long reversalRequestId, Employee reviewer, String failureDetails) {
        try {
            failureTransactionTemplate.executeWithoutResult(status -> {
                entityManager.clear();
                TransactionReversal transactionReversal = getTransactionReversalByIdAndLock(reversalRequestId);
                transactionReversal.markFailed(reviewer, failureDetails);
                transactionReversalRepository.saveAndFlush(transactionReversal);
            });
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation while recording failed transaction reversal for request ID {}",
                    reversalRequestId, e);
            throw new DatabaseException("Could not record failed transaction reversal due to a database constraint.");
        }
    }

    /**
     * Determines the failure reason for a reversal transaction based on the exception thrown.
     *
     * @param e the exception that caused the failure
     * @return a string describing the reason for the failure
     */
    private String failureReason(RuntimeException e) {
        if ((e instanceof BusinessException || e instanceof ResourceNotFoundException)
                && e.getMessage() != null) {
            return e.getMessage();
        }
        return "Unexpected error while processing the reversal.";
    }

    /**
     * Logs a warning if a similar transaction reversal request already exists.
     *
     * @param currentRequest the current transaction reversal request being processed
     * @param reviewer       the employee reviewing the request
     * @param status         the status of the transaction reversal request
     */
    private void logSimilarReversalRequest(TransactionReversal currentRequest, Employee reviewer, ReversalStatus status) {
        Person requestedBy = currentRequest.getRequestedBy();
        ReversalReason reason = currentRequest.getReason();
        Long requestId = currentRequest.getId();

        if (transactionReversalRepository.existsByRequestedByAndReviewedByAndStatusAndReasonAndIdNot(
                requestedBy, reviewer, status, reason, requestId)) {
            log.warn("A similar reversal request exists. Current request ID: {}, requester ID: {}, reviewer ID: {}, status: {}, reason: {}",
                    requestId, requestedBy.getId(), reviewer.getId(), status, reason);
        }
    }

    /**
     * Ensures that no existing transaction reversal exists for the given original transaction ID with any of the specified statuses.
     *
     * @param originalTransactionId the ID of the original transaction
     * @param statuses              the collection of statuses to check against
     * @throws BusinessException if a reversal already exists for the original transaction with any of the specified statuses
     */
    private void ensureNoBlockingReversalExists(Long originalTransactionId, Collection<ReversalStatus> statuses) {
        if (transactionReversalRepository.existsByOriginalTransactionIdAndStatusIn(originalTransactionId, statuses)) {
            log.warn("A reversal request already exists for original transaction ID: {}", originalTransactionId);
            throw new BusinessException("A reversal transaction with the same original transaction ID and status already exists.");
        }
    }

    /**
     * Retrieves and locks the original transaction for a reversal workflow.
     *
     * @param transactionId the ID of the transaction to retrieve
     * @return the locked original transaction
     */
    private Transaction getOriginalTransactionByIdAndLock(Long transactionId) {
        if (transactionId == null || transactionId <= 0) {
            throw new BusinessException("Original transaction ID must be a positive number.");
        }
        return transactionRepository.findByIdForUpdate(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Original transaction not found with ID: " + transactionId));
    }

    /**
     * Retrieves and locks the transaction reversal for a reversal workflow.
     *
     * @param reversalId the ID of the transaction reversal to retrieve
     * @return the locked transaction reversal
     */
    private TransactionReversal getTransactionReversalByIdAndLock(Long reversalId) {
        if (reversalId == null || reversalId <= 0) {
            throw new BusinessException("Transaction reversal ID must be a positive number.");
        }
        return transactionReversalRepository.findByIdForUpdate(reversalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction reversal not found with ID: " + reversalId));
    }

    /**
     * Verifies that the original transaction is completed, supported, and not already
     * associated with a pending or successful reversal request.
     *
     * <p>Call this while holding the original transaction's pessimistic lock.</p>
     *
     * @param originalTransaction the locked original transaction
     */
    private void validateOriginalTransactionForReversal(Transaction originalTransaction) {
        if (originalTransaction == null) {
            throw new BusinessException("Original transaction must not be null.");
        }

        if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new BusinessException("Only completed transactions can be reversed.");
        }

        Class<?> transactionType = originalTransaction.getClass();
        boolean supportedType = transactionType == Deposit.class
                || transactionType == Withdrawal.class
                || transactionType == Transfer.class
                || transactionType == PixTransfer.class;
        if (!supportedType) {
            throw new BusinessException("This transaction type is not currently supported for reversal.");
        }

        ensureNoBlockingReversalExists(originalTransaction.getId(),
                List.of(ReversalStatus.PENDING, ReversalStatus.APPROVED));
    }

    /**
     * Checks if the original transaction belongs to the specified account.
     *
     * @param originalTransaction the original transaction to check
     * @param accountId           the ID of the account to verify against
     * @throws BusinessException if the original transaction is null, the account ID is invalid, or the transaction does not belong to the account
     */
    private void checksIfTheOriginalTransactionBelongsToAccount(Transaction originalTransaction, Long accountId) {
        if (originalTransaction == null) {
            throw new BusinessException("Original transaction must not be null.");
        }
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID must be a positive number.");
        }

        Long relatedAccountId;
        if (originalTransaction instanceof Deposit deposit) {
            relatedAccountId = deposit.getDestinationAccount().getId();
        } else if (originalTransaction instanceof Withdrawal withdrawal) {
            relatedAccountId = withdrawal.getSourceAccount().getId();
        } else if (originalTransaction instanceof PixTransfer pixTransfer) {
            relatedAccountId = pixTransfer.getSourceAccount().getId();
        } else if (originalTransaction.getClass() == Transfer.class) {
            relatedAccountId = ((Transfer) originalTransaction).getSourceAccount().getId();
        } else {
            log.error("Unsupported transaction type for reversal: {}", originalTransaction.getClass().getSimpleName());
            throw new BusinessException("Unsupported transaction type for reversal: "
                    + originalTransaction.getClass().getSimpleName());
        }

        if (!accountId.equals(relatedAccountId)) {
            log.error("The account ID {} does not match the account associated with the original transaction ID {}.", accountId, originalTransaction.getId());
            throw new BusinessException("The account is not the account associated with this transaction for reversal.");
        }
    }

    /**
     * Finds the authenticated requester based on the provided authentication token.
     *
     * @param authentication the authentication token
     * @return the authenticated Person (Client or Employee)
     * @throws AccessDeniedException if the authentication is invalid or the user is not found
     */
    private Person findAuthenticatedRequester(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken jwt)) {
            throw new AccessDeniedException("Authenticated JWT is required.");
        }

        Object rawUserId = jwt.getToken().getClaim("user_id");
        String identityType = jwt.getToken().getClaimAsString("identity_type");

        if (rawUserId == null || identityType == null) {
            throw new AccessDeniedException("Required user identity claims are missing.");
        }

        Long userId;
        try {
            userId = Long.valueOf(rawUserId.toString());
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("The authenticated user ID is invalid.");
        }

        Person person = personRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new AccessDeniedException("The authenticated user was not found or is inactive."));

        boolean clientIdentity = UserIdentityType.CLIENT.name().equals(identityType);
        boolean employeeIdentity = UserIdentityType.EMPLOYEE.name().equals(identityType);

        if ((clientIdentity && !(person instanceof Client))
                || (employeeIdentity && !(person instanceof Employee))
                || (!clientIdentity && !employeeIdentity)) {
            throw new AccessDeniedException("The token identity does not match the stored user.");
        }

        return person;
    }

    private String generateEndToEndId() {
        String firstCharacter = "E";
        String institutionCode = "01234567";
        String timestamp = OffsetDateTime.now(clock).withOffsetSameInstant(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        if (timestamp.length() != 12) {
            throw new IllegalArgumentException("Timestamp must be exactly 12 characters long.");
        }
        if (timestamp.matches(".*[^0-9].*")) {
            throw new IllegalArgumentException("Timestamp must contain only digits.");
        }
        String prefix = firstCharacter + institutionCode + timestamp;
        String randomCharacterSequence;
        String endToEndId;
        do {
            randomCharacterSequence = UUID.randomUUID().toString().replace("-", "").substring(0, 11);
            endToEndId = prefix + randomCharacterSequence;
            if (pixTransferRepository.existsPixTransferByEndToEndId(endToEndId)) {
                log.warn("Generated end-to-end ID already exists: {}. Generating a new one.", endToEndId);
            }
        } while (pixTransferRepository.existsPixTransferByEndToEndId(endToEndId));
        return endToEndId;
    }
}