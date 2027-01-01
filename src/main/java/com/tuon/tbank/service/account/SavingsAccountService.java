package com.tuon.tbank.service.account;

import com.tuon.tbank.dto.account.AccountBalanceResponse;
import com.tuon.tbank.entity.account.SavingsAccount;
import com.tuon.tbank.entity.person.Client;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.enums.person.ClientStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.DatabaseException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.account.SavingsAccountRepository;
import com.tuon.tbank.repository.person.ClientRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing savings accounts.
 *
 * <p>This service provides methods to perform CRUD operations on savings accounts, including retrieval of active and deleted accounts.</p>
 */
@Service
public class SavingsAccountService {

    private final SavingsAccountRepository savingsAccountRepository;
    private final AccountNumberGenerator numberGenerator;
    private final ClientRepository clientRepository;

    /**
     * Constructs a new SavingsAccountService with the specified dependencies.
     *
     * @param savingsAccountRepository the repository for savings accounts
     * @param numberGenerator          the utility for generating unique account numbers
     * @param clientRepository         the repository for clients
     */
    public SavingsAccountService(SavingsAccountRepository savingsAccountRepository, AccountNumberGenerator numberGenerator, ClientRepository clientRepository) {
        this.savingsAccountRepository = savingsAccountRepository;
        this.numberGenerator = numberGenerator;
        this.clientRepository = clientRepository;
    }

    /**
     * Retrieves all non-deleted savings accounts.
     *
     * @return a list of all non-deleted savings accounts
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<SavingsAccount> getAllSavingsAccounts() {
        return savingsAccountRepository.findAllByDeletedFalse();
    }

    /**
     * Retrieves a savings account by its ID, ensuring it is not marked as deleted.
     *
     * @param accountId the ID of the savings account
     * @return the found savings account
     * @throws BusinessException         if the ID is null or invalid
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given ID
     */
    @PreAuthorize("@accountAuthorization.canAccessSavingsAccount(#accountId, authentication)")
    public SavingsAccount getSavingsAccountById(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Savings Account ID cannot be null or zero");
        }
        Optional<SavingsAccount> savingsAccount = savingsAccountRepository.findByIdAndDeletedFalse(accountId);
        return savingsAccount.orElseThrow(() -> new ResourceNotFoundException("Savings Account not found with id: " + accountId));
    }

    /**
     * Retrieves all savings accounts for a given owner ID.
     *
     * @param ownerId the ID of the owner
     * @return a list of all savings accounts for the given owner
     * @throws BusinessException if the owner ID is null or invalid
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<SavingsAccount> getSavingsAccountsByOwnerId(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new BusinessException("Owner ID cannot be null or zero");
        }
        return savingsAccountRepository.findByOwnerIdAndDeletedFalse(ownerId);
    }

    /**
     * Retrieves a savings account by its account number, ensuring it is not marked as deleted.
     *
     * @param accountNumber the account number of the savings account
     * @return the found savings account
     * @throws BusinessException         if the account number is null or empty
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given account number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public SavingsAccount getSavingsAccountByAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            throw new BusinessException("Account number cannot be null or empty");
        }
        Optional<SavingsAccount> savingsAccount = savingsAccountRepository.findByAccountNumberAndDeletedFalse(accountNumber);
        return savingsAccount.orElseThrow(() -> new ResourceNotFoundException("Savings Account not found with account number: " + accountNumber));
    }

    /**
     * Retrieves the balance of a savings account by its ID.
     *
     * @param accountId the ID of the savings account
     * @return an {@link AccountBalanceResponse} containing the account's balance information
     * @throws BusinessException         if the account ID is null or invalid
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given ID
     */
    @PreAuthorize("@accountAuthorization.canAccessAccountBalance(#accountId, authentication)")
    public AccountBalanceResponse getSavingsAccountBalance (Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID cannot be null or zero");
        }
        SavingsAccount savingsAccount = savingsAccountRepository.findByIdAndDeletedFalse(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings Account not found with id: " + accountId));
        return new AccountBalanceResponse(
                savingsAccount.getId(),
                savingsAccount.getAccountNumber(),
                savingsAccount.getBalance());
    }

    /**
     * Retrieves all deleted savings accounts.
     *
     * @return a list of all deleted savings accounts
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public List<SavingsAccount> getAllDeletedSavingsAccounts() {
        return savingsAccountRepository.findAllByDeletedTrue();
    }

    /**
     * Retrieves a deleted savings account by its ID.
     *
     * @param id the ID of the deleted savings account
     * @return the found deleted savings account
     * @throws BusinessException         if the ID is null or invalid
     * @throws ResourceNotFoundException if no deleted savings account is found with the given ID
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public SavingsAccount getDeletedSavingsAccountById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Savings Account ID cannot be null or zero");
        }
        Optional<SavingsAccount> savingsAccount = savingsAccountRepository.findByIdAndDeletedTrue(id);
        return savingsAccount.orElseThrow(() -> new ResourceNotFoundException("Deleted Savings Account not found with id: " + id));
    }

    /**
     * Retrieves a deleted savings account by its account number.
     *
     * @param accountNumber the account number of the deleted savings account
     * @return the found deleted savings account
     * @throws BusinessException         if the account number is null or empty
     * @throws ResourceNotFoundException if no deleted savings account is found with the given account number
     */
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public SavingsAccount getDeletedSavingsAccountByAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            throw new BusinessException("Account number cannot be null or empty");
        }
        Optional<SavingsAccount> savingsAccount = savingsAccountRepository.findByAccountNumberAndDeletedTrue(accountNumber);
        return savingsAccount.orElseThrow(() -> new ResourceNotFoundException("Deleted Savings Account not found with account number: " + accountNumber));
    }

    /**
     * Registers a new savings account for the specified owner ID.
     *
     * @param ownerId the ID of the owner for whom the savings account is to be registered
     * @return the newly created savings account
     * @throws BusinessException if the owner ID is null or invalid, or if the owner is not active
     */
    @PreAuthorize("@accountAuthorization.canOpenAccountFor(#ownerId, authentication)")
    public SavingsAccount registerSavingsAccount(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new BusinessException("Owner ID cannot be null or zero");
        }
        Client owner = getActiveOwnerById(ownerId);
        BigDecimal balance = BigDecimal.ZERO; // default balance for new savings account
        SavingsAccount savingsAccount = new SavingsAccount(null, null, balance, LocalDate.now(), AccountStatus.ACTIVE, owner);
        return createSavingsAccount(savingsAccount);
    }

    /**
     * Creates a new savings account.
     *
     * @param savingsAccount the savings account to create
     * @return the created savings account
     * @throws BusinessException if the savings account is null or invalid
     */
    @PreAuthorize("@accountAuthorization.canOpenAccountFor(#savingsAccount.owner.id, authentication)")
    public SavingsAccount createSavingsAccount(SavingsAccount savingsAccount) {
        validateForCreate(savingsAccount);
        savingsAccount.setAccountNumber(generateUniqueSavingsAccountNumber());
        if (savingsAccount.getAccountNumber() == null || savingsAccount.getAccountNumber().isEmpty()) {
            throw new BusinessException("Savings Account number cannot be null or empty");
        }
        try {
            return savingsAccountRepository.saveAndFlush(savingsAccount);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not create checking account due to a database constraint.");
        }
    }

    /**
     * Blocks a savings account by its ID and account number.
     *
     * @param accountId     the ID of the savings account to block
     * @param accountNumber the account number of the savings account to block
     * @return the blocked savings account
     * @throws BusinessException         if the account is already blocked or suspended, or if the ID/account number is invalid
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given ID and account number
     */
    @CacheEvict(value = "accounts", key = "#accountId")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public SavingsAccount blockSavingsAccount(Long accountId, String accountNumber) {
        SavingsAccount savingsAccount = checkSavingsAccountByIdAndAccountNumber(accountId, accountNumber);
        if (savingsAccount.getStatus() == AccountStatus.BLOCKED) {
            throw new BusinessException("Savings Account is already BLOCKED");
        }
        if (savingsAccount.getStatus() == AccountStatus.SUSPENDED) {
            throw new BusinessException("Savings Account is SUSPENDED and cannot be BLOCKED");
        }
        savingsAccount.setStatus(AccountStatus.BLOCKED);
        try {
            return savingsAccountRepository.saveAndFlush(savingsAccount);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not block savings account due to a database constraint.");
        }
    }

    /**
     * Suspends a savings account by its ID and account number.
     *
     * @param accountId     the ID of the savings account to suspend
     * @param accountNumber the account number of the savings account to suspend
     * @return the suspended savings account
     * @throws BusinessException         if the account is already suspended or blocked, or if the ID/account number is invalid
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given ID and account number
     */
    @CacheEvict(value = "accounts", key = "#accountId")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public SavingsAccount suspendSavingsAccount(Long accountId, String accountNumber) {
        SavingsAccount savingsAccount = checkSavingsAccountByIdAndAccountNumber(accountId, accountNumber);
        if (savingsAccount.getStatus() == AccountStatus.SUSPENDED) {
            throw new BusinessException("Savings Account is already SUSPENDED");
        }
        if (savingsAccount.getStatus() == AccountStatus.BLOCKED) {
            throw new BusinessException("Savings Account is BLOCKED and cannot be SUSPENDED");
        }
        savingsAccount.setStatus(AccountStatus.SUSPENDED);
        try {
            return savingsAccountRepository.saveAndFlush(savingsAccount);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not suspend savings account due to a database constraint.");
        }
    }

    /**
     * Reactivates a savings account by its ID and account number.
     *
     * @param accountId     the ID of the savings account to reactivate
     * @param accountNumber the account number of the savings account to reactivate
     * @return the reactivated savings account
     * @throws BusinessException         if the account is already active, or if the ID/account number is invalid
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given ID and account number
     */
    @CacheEvict(value = "accounts", key = "#accountId")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public SavingsAccount reactivateSavingsAccount(Long accountId, String accountNumber) {
        SavingsAccount savingsAccount = checkSavingsAccountByIdAndAccountNumber(accountId, accountNumber);
        if (savingsAccount.getStatus() == AccountStatus.ACTIVE) {
            throw new BusinessException("Savings Account is already ACTIVE");
        }
        savingsAccount.setStatus(AccountStatus.ACTIVE);
        try {
            return savingsAccountRepository.saveAndFlush(savingsAccount);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not reactivate savings account due to a database constraint.");
        }
    }

    /**
     * Updates the owner of a savings account.
     *
     * @param accountId  the ID of the savings account to update
     * @param newOwnerId the ID of the new owner
     * @return the updated savings account with the new owner
     * @throws BusinessException         if the account ID or new owner ID is null or invalid, or if the new owner is already the current owner
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given ID, or if no active client is found with the new owner ID
     */
    @CacheEvict(value = "accounts", key = "#accountId")
    @PreAuthorize("@accountAuthorization.canAdministerAccount(authentication)")
    public SavingsAccount updateSavingsAccountOwner(Long accountId, Long newOwnerId) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID cannot be null or zero");
        }
        if (newOwnerId == null || newOwnerId <= 0) {
            throw new BusinessException("New owner ID cannot be null or zero");
        }
        SavingsAccount savingsAccount = savingsAccountRepository.findByIdAndDeletedFalse(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings Account not found with id: " + accountId));
        Client newOwner = getActiveOwnerById(newOwnerId);
        if (savingsAccount.getOwner() != null
                && savingsAccount.getOwner().getId() != null
                && savingsAccount.getOwner().getId().equals(newOwner.getId())) {
            throw new BusinessException("New owner is already the owner of the savings account");
        }
        savingsAccount.setOwner(newOwner);
        try {
            return savingsAccountRepository.saveAndFlush(savingsAccount);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not update savings account owner due to a database constraint.");
        }
    }

    /**
     * Deletes a savings account by its ID.
     *
     * <p>This method marks the savings account as deleted, ensuring that it has a zero balance before deletion.</p>
     *
     * @param accountId the ID of the savings account to delete
     * @throws BusinessException         if the account ID is null or invalid, or if the account balance is not zero
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given ID
     */
    @CacheEvict(value = "accounts", key = "#accountId")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public void deleteSavingsAccount(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID cannot be null or zero");
        }
        SavingsAccount savingsAccount = savingsAccountRepository.findByIdAndDeletedFalse(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings Account not found with id: " + accountId));
        if (savingsAccount.getBalance() == null || savingsAccount.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Savings account balance must be zero before deletion");
        }
        savingsAccount.setDeleted(true);
        try {
            savingsAccountRepository.saveAndFlush(savingsAccount);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not delete savings account due to a database constraint.");
        }
    }

    /**
     * Restores a previously deleted savings account by its ID.
     *
     * <p>This method marks the savings account as not deleted, allowing it to be active again.</p>
     *
     * @param accountId the ID of the savings account to restore
     * @return the restored savings account
     * @throws BusinessException         if the account ID is null or invalid
     * @throws ResourceNotFoundException if no deleted savings account is found with the given ID
     */
    @CacheEvict(value = "accounts", key = "#accountId")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public SavingsAccount restoreSavingsAccount(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID cannot be null or zero");
        }
        SavingsAccount savingsAccount = savingsAccountRepository.findByIdAndDeletedTrue(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Deleted Savings Account not found with id: " + accountId));
        getActiveOwnerById(savingsAccount.getOwner().getId());
        savingsAccount.setDeleted(false);
        try {
            return savingsAccountRepository.saveAndFlush(savingsAccount);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Could not restore savings account due to a database constraint.");
        }
    }

    //AUXILIARY

    /**
     * Builds a valid savings account number by ensuring it has the correct prefix and format.
     *
     * @param number the raw account number input
     * @return a formatted savings account number with the "SA-" prefix
     * @throws BusinessException if the input number is null or does not contain exactly 8 digits
     */
    private String buildSavingsAccountNumber(String number) {
        if (number == null) {
            throw new BusinessException("Account number must contain exactly 8 digits");
        }

        String numericNumber = number.startsWith("SA-")
                ? number.substring(3)
                : number;

        if (!numericNumber.matches("\\d{8}")) {
            throw new BusinessException("Account number must contain exactly 8 digits");
        }

        return "SA-" + numericNumber;
    }

    /**
     * Retrieves an active client by its ID, ensuring it is not marked as deleted.
     *
     * @param id the ID of the client to retrieve
     * @return the found client
     * @throws BusinessException         if the ID is null or invalid
     * @throws ResourceNotFoundException if no active client is found with the given ID
     */
    private Client getActiveOwnerById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Client ID cannot be null or zero");
        }
        Optional<Client> client = clientRepository.findByIdAndDeletedFalse(id);
        Client owner = client.orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        if (owner.getStatus() != ClientStatus.ACTIVE) {
            throw new BusinessException("Client owner must be ACTIVE");
        }
        return owner;
    }

    /**
     * Generates a unique account number for a savings account.
     *
     * <p>This method generates a unique account number by prefixing the generated number with "SA".</p>
     *
     * @return a unique savings account number
     */
    private String generateUniqueSavingsAccountNumber() {
        return numberGenerator.generateUniqueAccountNumber("SA");
    }

    /**
     * Checks if a savings account exists by its ID and account number, ensuring it is not marked as deleted.
     *
     * <p>It's a double check to prevent accidental operations on non-existent or deleted accounts.</p>
     *
     * @param accountId     the ID of the savings account
     * @param accountNumber the account number of the savings account
     * @return the found savings account
     * @throws BusinessException         if the ID or account number is null or invalid, or if they do not match
     * @throws ResourceNotFoundException if no non-deleted savings account is found with the given ID and account number
     */
    private SavingsAccount checkSavingsAccountByIdAndAccountNumber(Long accountId, String accountNumber) {
        if (accountId == null || accountId <= 0) {
            throw new BusinessException("Account ID cannot be null or zero");
        }
        if (accountNumber == null || accountNumber.isEmpty()) {
            throw new BusinessException("Account number cannot be null or empty");
        }
        String normalizedAccountNumber = buildSavingsAccountNumber(accountNumber);
        SavingsAccount savingsAccount = savingsAccountRepository.findByIdAndDeletedFalse(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings Account not found with id: " + accountId));
        SavingsAccount savingsAccountByNumber = savingsAccountRepository.findByAccountNumberAndDeletedFalse(normalizedAccountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Savings Account not found with account number: " + normalizedAccountNumber));
        if (!savingsAccount.getId().equals(savingsAccountByNumber.getId())) {
            throw new BusinessException("Account ID and account number do not match");
        }
        return savingsAccount;
    }

    /**
     * Validates the provided savings account for creation.
     *
     * <p>This method checks for null values, ensures the balance is non-negative, verifies the opening date is today's date,
     * and confirms that the status is ACTIVE. It also validates that the owner is not null and retrieves the active owner.</p>
     *
     * @param savingsAccount the savings account to validate
     * @throws BusinessException if any validation fails
     */
    private void validateForCreate(SavingsAccount savingsAccount) {
        if (savingsAccount == null) {
            throw new BusinessException("Savings Account cannot be null");
        }
        if (savingsAccount.getBalance() == null || savingsAccount.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Savings Account balance cannot be null or negative");
        }
        if (savingsAccount.getOpeningDate() == null) {
            throw new BusinessException("Savings Account opening date cannot be null");
        }
        if (!savingsAccount.getOpeningDate().isEqual(LocalDate.now())) {
            throw new BusinessException("Savings Account opening date must be today's date");
        }
        if (savingsAccount.getStatus() == null) {
            throw new BusinessException("Savings Account status cannot be null");
        }
        if (savingsAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Savings Account status must be ACTIVE");
        }
        if (savingsAccount.getOwner() == null) {
            throw new BusinessException("Savings Account owner cannot be null");
        }
        savingsAccount.setOwner(getActiveOwnerById(savingsAccount.getOwner().getId()));
    }

}
