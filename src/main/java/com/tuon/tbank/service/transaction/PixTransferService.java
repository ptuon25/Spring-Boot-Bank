package com.tuon.tbank.service.transaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.transaction.PixKey;
import com.tuon.tbank.entity.transaction.PixTransfer;
import com.tuon.tbank.dto.transaction.PixTransferProcessRequest;
import com.tuon.tbank.dto.transaction.PixTransferProcessResponse;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.DatabaseException;
import com.tuon.tbank.exception.serviceException.InsufficientBalanceException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.transaction.PixTransferRepository;
import com.tuon.tbank.repository.transaction.TransferRepository;
import com.tuon.tbank.service.account.AccountService;
import org.springframework.dao.DataIntegrityViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for handling Pix transfer transactions.
 *
 * <p>This service provides methods to create, retrieve, and manage Pix transfers,
 * including generating unique end-to-end identifiers and determining failure reasons.</p>
 */
@Slf4j
@Service
public class PixTransferService {

    private final PixTransferRepository pixTransferRepository;
    private final TransferRepository transferRepository;
    private final AccountService accountService;
    private final PixKeyService pixKeyService;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;

    /**
     * Constructs a new PixTransferService with the specified dependencies.
     *
     * @param pixTransferRepository the repository for Pix transfers
     * @param transferRepository    the repository for transfers
     * @param accountService        the service for account operations
     * @param pixKeyService         the service for resolving registered destination Pix keys
     * @param clock                 the clock for time operations
     * @param transactionTemplate   the transaction template for managing transactions
     */
    public PixTransferService(PixTransferRepository pixTransferRepository, TransferRepository transferRepository,
                              AccountService accountService, PixKeyService pixKeyService, Clock clock,
                              TransactionTemplate transactionTemplate) {
        this.pixTransferRepository = pixTransferRepository;
        this.transferRepository = transferRepository;
        this.accountService = accountService;
        this.pixKeyService = pixKeyService;
        this.clock = clock;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Retrieves all Pix transfers from the repository.
     *
     * @return a list of all Pix transfers
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<PixTransfer> getAllPixTransfers() {
        return pixTransferRepository.findAll();
    }

    /**
     * Retrieves a Pix transfer by its ID.
     *
     * @param id the ID of the Pix transfer
     * @return the Pix transfer with the specified ID
     * @throws BusinessException if the ID is null or invalid
     * @throws ResourceNotFoundException if no Pix transfer is found with the specified ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public PixTransfer getPixTransferById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Invalid Pix transfer ID: " + id);
        }
        Optional<PixTransfer> optionalPixTransfer = pixTransferRepository.findById(id);
        return optionalPixTransfer.orElseThrow(() -> new ResourceNotFoundException("Pix transfer not found with ID: " + id));
    }

    /**
     * Retrieves all Pix transfers by the destination Pix key.
     *
     * @param destinationPixKey the destination Pix key
     * @return a list of Pix transfers with the specified destination Pix key
     * @throws BusinessException if the destination Pix key is null or blank
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<PixTransfer> getPixTransfersByDestinationPixKey(String destinationPixKey) {
        if (destinationPixKey == null || destinationPixKey.isBlank()) {
            throw new BusinessException("Destination Pix key cannot be null or blank.");
        }
        return pixTransferRepository.findPixTransfersByDestinationPixKey(destinationPixKey);
    }

    /**
     * Retrieves a Pix transfer by its end-to-end ID.
     *
     * @param endToEndId the end-to-end ID of the Pix transfer
     * @return the Pix transfer with the specified end-to-end ID
     * @throws BusinessException if the end-to-end ID is null or blank
     * @throws ResourceNotFoundException if no Pix transfer is found with the specified end-to-end ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public PixTransfer getPixTransfersByEndToEndId(String endToEndId) {
        if (endToEndId == null || endToEndId.isBlank()) {
            throw new BusinessException("End-to-end ID cannot be null or blank.");
        }
        Optional<PixTransfer> optionalPixTransfer = pixTransferRepository.findPixTransferByEndToEndId(endToEndId);
        return optionalPixTransfer.orElseThrow(() -> new ResourceNotFoundException("Pix transfer not found with end-to-end ID: " + endToEndId));
    }

    /**
     * Retrieves all Pix transfers that occurred between the specified timestamps and have the specified destination Pix key.
     *
     * @param timestampAfter    the start timestamp
     * @param timestampBefore   the end timestamp
     * @param destinationPixKey the destination Pix key
     * @return a list of Pix transfers that match the criteria
     * @throws BusinessException if any of the parameters are null, blank, or invalid
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<PixTransfer> getPixTransfersByTimestampBetweenAndDestinationPixKey(LocalDateTime timestampAfter, LocalDateTime timestampBefore, String destinationPixKey) {
        if (timestampAfter == null) {
            throw new BusinessException("Timestamp after cannot be null.");
        }
        if (timestampBefore == null) {
            throw new BusinessException("Timestamp before cannot be null.");
        }
        if (timestampAfter.isAfter(timestampBefore)) {
            throw new BusinessException("Timestamp after cannot be after timestamp before.");
        }
        if (destinationPixKey == null || destinationPixKey.isBlank()) {
            throw new BusinessException("Destination Pix key cannot be null or blank.");
        }
        return pixTransferRepository.findPixTransfersByTimestampBetweenAndDestinationPixKey(timestampAfter, timestampBefore, destinationPixKey);
    }

    /**
     * Registers a new Pix transfer based on the provided request.
     *
     * <p>This method validates the request, resolves the destination Pix key,
     * generates a unique end-to-end identifier, and executes the transfer within a transaction.</p>
     *
     * @param request the Pix transfer request containing source and destination account details
     * @return a response containing details of the completed Pix transfer
     * @throws BusinessException if any validation fails or if accounts are not in a valid state
     * @throws InsufficientBalanceException if the source account has insufficient balance for the transfer
     * @throws DatabaseException if there is a database constraint violation during save operation
     */
    @PreAuthorize("@transactionAuthorization.canOperateAccount(#request.sourceAccountId(), authentication)")
    public PixTransferProcessResponse registerPixTransfer(PixTransferProcessRequest request) {
        if (request == null) {
            throw new BusinessException("Pix transfer request must not be null.");
        }

        PixKey destinationKey = pixKeyService.resolveKey(request.destinationPixKeyType(), request.destinationPixKey());
        String endToEndId = generateEndToEndId();
        PixTransfer transfer;
        try {
            transfer = transactionTemplate.execute(status ->
                    executePixTransfer(request, destinationKey, endToEndId));
        } catch (RuntimeException e) {
            recordFailedPixTransfer(request.sourceAccountId(), destinationKey.getDestinationAccount().getId(),
                    destinationKey.getKeyValue(), endToEndId, request.amount(), failureReason(e));
            throw e;
        }
        if (transfer == null) {
            throw new DatabaseException("Could not process Pix transfer.");
        }
        if (transfer.getAmount().compareTo(new BigDecimal("10000.00")) > 0) {
            log.warn("Completed Pix transfer exceeding the value of R$10000,00: {}, from account ID:{} -> to account ID: {}, E2E: {}",
                    transfer.getAmount(), transfer.getSourceAccount().getId(), transfer.getDestinationAccount().getId(),
                    transfer.getEndToEndId());
        }
        return new PixTransferProcessResponse(
                transfer.getId(),
                transfer.getSourceAccount().getId(),
                transfer.getSourceAccount().getAccountNumber(),
                transfer.getDestinationAccount().getId(),
                transfer.getDestinationAccount().getAccountNumber(),
                transfer.getAmount(),
                transfer.getDestinationPixKey(),
                transfer.getEndToEndId(),
                transfer.getStatus(),
                transfer.getTimestamp());
    }

    // AUXILIARY

    /**
     * Executes the Pix transfer by validating the request, checking account balances,
     * and performing the debit and credit operations.
     *
     * @param request        the Pix transfer request containing source and destination account details
     * @param destinationKey the resolved destination Pix key
     * @param endToEndId     the unique end-to-end identifier for this Pix transfer
     * @return the completed PixTransfer entity
     * @throws BusinessException if any validation fails or if accounts are not in a valid state
     * @throws InsufficientBalanceException if the source account has insufficient balance for the transfer
     * @throws DatabaseException if there is a database constraint violation during save operation
     */
    private PixTransfer executePixTransfer(PixTransferProcessRequest request, PixKey destinationKey, String endToEndId) {
        if (request.sourceAccountId() == null || request.sourceAccountId() <= 0) {
            throw new BusinessException("Source Account ID must be a positive number.");
        }
        if (request.sourceAccountNumber() == null || request.sourceAccountNumber().isBlank()) {
            throw new BusinessException("Source Account Number must not be null or blank.");
        }
        if (request.destinationAccountId() == null || request.destinationAccountId() <= 0) {
            throw new BusinessException("Destination Account ID must be a positive number.");
        }
        if (request.destinationAccountNumber() == null || request.destinationAccountNumber().isBlank()) {
            throw new BusinessException("Destination Account Number must not be null or blank.");
        }
        if (request.destinationPixKey() == null || request.destinationPixKey().isBlank()) {
            throw new BusinessException("Destination Pix key must not be null or blank.");
        }
        if (request.amount() == null) {
            throw new BusinessException("Pix transfer amount must not be null.");
        }

        BigDecimal roundedAmount = request.amount().setScale(2, RoundingMode.HALF_EVEN);
        if (roundedAmount.signum() <= 0) {
            throw new BusinessException("Pix transfer amount must be greater than zero.");
        }
        if (roundedAmount.compareTo(new BigDecimal("10000.00")) > 0) {
            log.warn("Attempted Pix transfer exceeding the value of R$10000,00: {}, from account ID:{} -> to account ID: {}",
                    roundedAmount, request.sourceAccountId(), destinationKey.getDestinationAccount().getId());
        }

        Account sourceAccount = accountService.getAccountById(request.sourceAccountId());
        Account destinationAccount = accountService.getAccountById(destinationKey.getDestinationAccount().getId());
        if (!sourceAccount.getAccountNumber().equals(request.sourceAccountNumber().trim())) {
            throw new BusinessException("The provided account ID and source account number do not match.");
        }
        if (!destinationAccount.getId().equals(request.destinationAccountId())
                || !destinationAccount.getAccountNumber().equals(request.destinationAccountNumber().trim())) {
            throw new BusinessException("The provided destination account does not match the account registered for this Pix key.");
        }
        if (sourceAccount.isDeleted() || sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Source account must be ACTIVE and not deleted.");
        }
        if (destinationAccount.isDeleted() || destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Destination account must be ACTIVE and not deleted.");
        }
        if (sourceAccount.getBalance().compareTo(roundedAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for Pix transfer. Available balance: "
                    + sourceAccount.getBalance() + ", requested amount: " + roundedAmount);
        }

        PixTransfer transfer = new PixTransfer(null, roundedAmount, LocalDateTime.now(clock), TransactionStatus.PENDING,
                sourceAccount, destinationAccount, destinationKey.getKeyValue(), endToEndId);
        sourceAccount.debit(roundedAmount);
        destinationAccount.credit(roundedAmount);
        transfer.markAsCompleted();
        try {
            return pixTransferRepository.saveAndFlush(transfer);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not process Pix transfer due to a database constraint.");
        }
    }

    /**
     * Generates a unique end-to-end identifier for a Pix transfer.
     *
     * <p>The generated identifier consists of a prefix and a random character sequence.
     * The prefix is composed of the first character 'E', the institution code, and the current timestamp in UTC.</p>
     *
     * <p>The random character sequence is generated using UUID and ensures uniqueness by checking against existing identifiers in the repository.</p>
     *
     * <u>Example of usage:</u>
     * <pre>E01234567202406151230abcdef12345</pre>
     *
     * <li>The first character is always 'E'.</li>
     * <li>The next 8 characters are the institution code.</li>
     * <li>The next 12 characters are the timestamp in UTC (yyyyMMddHHmm).</li>
     * <li>The last 11 characters are a random sequence generated by UUID.</li>
     *
     * @return a unique end-to-end identifier for the Pix transfer
     */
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

    private void recordFailedPixTransfer (Long sourceAccountId, Long destinationAccountId, String destinationPixKey,
                                          String endToEndId, BigDecimal amount, String reason) {
        try{
            transactionTemplate.executeWithoutResult(status -> {
                Account sourceAccount = accountService.getAccountById(sourceAccountId);
                Account destinationAccount = accountService.getAccountById(destinationAccountId);
                BigDecimal recordedAmount = amount == null ? null : amount.setScale(2, RoundingMode.HALF_EVEN);
                PixTransfer failed = new PixTransfer(null, recordedAmount, LocalDateTime.now(clock), TransactionStatus.PENDING,
                        sourceAccount, destinationAccount, destinationPixKey, endToEndId);
                failed.markAsFailed(reason);
                pixTransferRepository.saveAndFlush(failed);
            });
        } catch (ResourceNotFoundException e) {
            log.error("Could not find the account for the failed pix transfer: sourceAccountId={}, destinationAccountId={}", sourceAccountId, destinationAccountId, e);
        } catch (RuntimeException e) {
            log.error("Could not record the failed pix transfer for sourceAccountId={} and destinationAccountId={}", sourceAccountId, destinationAccountId, e);
        }
    }

    /**
     * Determines the failure reason for a transfer transaction based on the exception thrown.
     *
     * @param e the exception that caused the failure
     * @return a string describing the reason for the failure
     */
    private String failureReason(RuntimeException e) {
        if ((e instanceof BusinessException || e instanceof ResourceNotFoundException)
                && e.getMessage() != null) {
            return e.getMessage();
        }
        return "Unexpected error while processing the transfer.";
    }
}
