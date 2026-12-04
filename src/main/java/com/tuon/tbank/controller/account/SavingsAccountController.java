package com.tuon.tbank.controller.account;

import com.tuon.tbank.dto.account.*;
import com.tuon.tbank.entity.account.SavingsAccount;
import com.tuon.tbank.service.account.SavingsAccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/accounts/savings-accounts")
public class SavingsAccountController {

    private final SavingsAccountService savingsAccountService;

    public SavingsAccountController(SavingsAccountService savingsAccountService) {
        this.savingsAccountService = savingsAccountService;
    }

    /**
     * Retrieves all savings accounts.
     *
     * <p>This endpoint returns a list of all savings accounts in the system. It requires the user to have the appropriate authorization to search for accounts.</p>
     *
     * @return a ResponseEntity containing a list of AccountProfileResponse DTOs representing the savings accounts, or a no content response if no accounts are found
     */
    @GetMapping
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<AccountProfileResponse>> getAllSavingsAccounts() {
        List<AccountProfileResponse> response = toProfiles(savingsAccountService.getAllSavingsAccounts());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a savings account by its ID.
     *
     * <p>This endpoint returns the details of a specific savings account identified by its ID. It requires the user to have the appropriate authorization to search for accounts.</p>
     *
     * @param id the ID of the savings account to retrieve
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the savings account, or a not found response if the account does not exist
     */
    @GetMapping(value = "/{id}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> getSavingsAccountById(@PathVariable Long id) {
        SavingsAccount account = savingsAccountService.getSavingsAccountById(id);
        return ResponseEntity.ok(mapToAccountProfileResponse(account));
    }

    /**
     * Retrieves savings accounts by the owner's ID.
     *
     * <p>This endpoint returns a list of savings accounts associated with a specific owner identified by their ID. It requires the user to have the appropriate authorization to search for accounts.</p>
     *
     * @param ownerId the ID of the owner whose savings accounts are to be retrieved
     * @return a ResponseEntity containing a list of AccountProfileResponse DTOs representing the savings accounts, or a no content response if no accounts are found for the given owner
     */
    @GetMapping("search/owner/{ownerId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<AccountProfileResponse>> getSavingsAccountsByOwnerId(@PathVariable Long ownerId) {
        List<AccountProfileResponse> response = toProfiles(savingsAccountService.getSavingsAccountsByOwnerId(ownerId));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a savings account by its account number.
     *
     * <p>This endpoint returns a single savings account based on its account number. It requires the user to have the appropriate authorization to search for accounts.</p>
     *
     * @param accountNumber the account number of the savings account to retrieve
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the savings account, or a not found response if the account does not exist
     */
    @GetMapping("/search/number")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> getSavingsAccountByAccountNumber(@RequestParam String accountNumber) {
        SavingsAccount account = savingsAccountService.getSavingsAccountByAccountNumber(accountNumber);
        return ResponseEntity.ok(mapToAccountProfileResponse(account));
    }

    /**
     * Retrieves the balance of a savings account by its ID.
     *
     * <p>This endpoint returns the current balance of a specific savings account identified by its ID. It requires the user to have the appropriate authorization to access the account's balance.</p>
     *
     * @param accountId the ID of the savings account whose balance is to be retrieved
     * @return a ResponseEntity containing an AccountBalanceResponse DTO representing the savings account's balance, or a not found response if the account does not exist
     */
    @GetMapping("/{accountId}/balance")
    @PreAuthorize("@accountAuthorization.canAccessAccountBalance(#accountId, authentication)")
    public ResponseEntity<AccountBalanceResponse> getSavingsAccountBalance(@PathVariable Long accountId) {
        AccountBalanceResponse balance = savingsAccountService.getSavingsAccountBalance(accountId);
        return ResponseEntity.ok(balance);
    }

    /**
     * Retrieves all deleted savings accounts.
     *
     * <p>This endpoint returns a list of all savings accounts that have been marked as deleted. It requires the user to have the appropriate authorization to search for accounts.</p>
     *
     * @return a ResponseEntity containing a list of AccountProfileResponse DTOs representing the deleted savings accounts, or a no content response if no deleted accounts are found
     */
    @GetMapping("/search/deleted")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<AccountProfileResponse>> getDeletedSavingsAccounts() {
        List<AccountProfileResponse> response = toProfiles(savingsAccountService.getAllDeletedSavingsAccounts());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a deleted savings account by its ID.
     *
     * <p>This endpoint returns the details of a specific deleted savings account identified by its ID. It requires the user to have the appropriate authorization to search for accounts.</p>
     *
     * @param accountId the ID of the deleted savings account to retrieve
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the deleted savings account, or a not found response if the account does not exist
     */
    @GetMapping("/search/deleted/{accountId}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> getDeletedSavingsAccountById(@PathVariable Long accountId) {
        SavingsAccount deletedAccount = savingsAccountService.getDeletedSavingsAccountById(accountId);
        return ResponseEntity.ok(mapToAccountProfileResponse(deletedAccount));
    }

    /**
     * Retrieves a deleted savings account by its account number.
     *
     * <p>This endpoint returns the details of a specific deleted savings account identified by its account number. It requires the user to have the appropriate authorization to search for accounts.</p>
     *
     * @param accountNumber the account number of the deleted savings account to retrieve
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the deleted savings account, or a not found response if the account does not exist
     */
    @GetMapping("/search/deleted/number")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> getDeletedSavingsAccountByAccountNumber(@RequestParam String accountNumber) {
        SavingsAccount deletedAccount = savingsAccountService.getDeletedSavingsAccountByAccountNumber(accountNumber);
        return ResponseEntity.ok(mapToAccountProfileResponse(deletedAccount));
    }

    /**
     * Creates a new savings account.
     *
     * <p>This endpoint allows the creation of a new savings account for a specified owner. It requires the user to have the appropriate authorization to open accounts for the given owner.</p>
     *
     * @param request a SavingsAccountCreateRequest DTO containing the owner ID for whom the savings account is to be created
     * @return a ResponseEntity containing a SavingsAccountCreateResponse DTO with details of the newly created savings account, along with a location header pointing to the new resource
     */
    @PostMapping
    @PreAuthorize("@accountAuthorization.canOpenAccountFor(#request.ownerId(), authentication)")
    public ResponseEntity<SavingsAccountCreateResponse> insertSavingsAccount (@Valid @RequestBody SavingsAccountCreateRequest request) {
        SavingsAccount savingsAccount = savingsAccountService.registerSavingsAccount(request.ownerId());
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(savingsAccount.getId()).toUri();
        return ResponseEntity.created(uri).body(new SavingsAccountCreateResponse(
                savingsAccount.getId(),
                savingsAccount.getAccountNumber(),
                savingsAccount.getOpeningDate(),
                savingsAccount.getOwner().getId()
        ));
    }

    /**
     * Blocks a savings account by its ID.
     *
     * <p>This endpoint allows blocking a specific savings account identified by its ID. It requires the user to have the appropriate authorization to manage the account.</p>
     *
     * @param id      the ID of the savings account to block
     * @param request an AccountStatusUpdateRequest DTO containing the account number for verification
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the blocked savings account, or a not found response if the account does not exist
     */
    @PatchMapping("/{id}/block")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> blockCheckingAccount(@PathVariable Long id,
                                                                       @Valid @RequestBody AccountStatusUpdateRequest request) {
        return ResponseEntity.ok(mapToAccountProfileResponse(savingsAccountService.blockSavingsAccount(id, request.accountNumber())));
    }

    /**
     * Suspends a savings account by its ID.
     *
     * <p>This endpoint allows suspending a specific savings account identified by its ID. It requires the user to have the appropriate authorization to manage the account.</p>
     *
     * @param id      the ID of the savings account to suspend
     * @param request an AccountStatusUpdateRequest DTO containing the account number for verification
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the suspended savings account, or a not found response if the account does not exist
     */
    @PatchMapping("/{id}/suspend")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> suspendSavingsAccount(@PathVariable Long id,
                                                                       @Valid @RequestBody AccountStatusUpdateRequest request) {
        return ResponseEntity.ok(mapToAccountProfileResponse(savingsAccountService.suspendSavingsAccount(id, request.accountNumber())));
    }

    /**
     * Reactivates a savings account by its ID.
     *
     * <p>This endpoint allows reactivating a specific savings account identified by its ID. It requires the user to have the appropriate authorization to manage the account.</p>
     *
     * @param id      the ID of the savings account to reactivate
     * @param request an AccountStatusUpdateRequest DTO containing the account number for verification
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the reactivated savings account, or a not found response if the account does not exist
     */
    @PatchMapping("/{id}/reactivate")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> reactivateSavingsAccount(@PathVariable Long id,
                                                                       @Valid @RequestBody AccountStatusUpdateRequest request) {
        return ResponseEntity.ok(mapToAccountProfileResponse(savingsAccountService.reactivateSavingsAccount(id, request.accountNumber())));
    }

    /**
     * Updates the owner of a savings account.
     *
     * <p>This endpoint allows updating the owner of a specific savings account identified by its ID. It requires the user to have the appropriate authorization to administer the account.</p>
     *
     * @param accountId  the ID of the savings account whose owner is to be updated
     * @param newOwnerId the ID of the new owner to be assigned to the savings account
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the updated savings account, or a not found response if the account does not exist
     */
    @PutMapping("{accountId}/owner/{newOwnerId}")
    @PreAuthorize("@accountAuthorization.canAdministerAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> updateSavingsAccountOwner(@PathVariable Long accountId, @PathVariable Long newOwnerId) {
        return ResponseEntity.ok(mapToAccountProfileResponse(savingsAccountService.updateSavingsAccountOwner(accountId, newOwnerId)));
    }

    /**
     * Deletes a savings account by its ID.
     *
     * <p>This endpoint allows deleting a specific savings account identified by its ID. It requires the user to have the appropriate authorization to manage the account.</p>
     *
     * @param id the ID of the savings account to delete
     * @return a ResponseEntity with no content, indicating successful deletion, or a not found response if the account does not exist
     */
    @DeleteMapping(value = "/{id}")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public ResponseEntity<Void> deleteSavingsAccount(@PathVariable Long id) {
        savingsAccountService.deleteSavingsAccount(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Restores a previously deleted savings account by its ID.
     *
     * <p>This endpoint allows restoring a specific deleted savings account identified by its ID. It requires the user to have the appropriate authorization to manage the account.</p>
     *
     * @param accountId the ID of the savings account to restore
     * @return a ResponseEntity containing an AccountProfileResponse DTO representing the restored savings account, or a not found response if the account does not exist
     */
    @PatchMapping(value = "/{accountId}/restore")
    @PreAuthorize("@accountAuthorization.canManageAccount(authentication)")
    public ResponseEntity<AccountProfileResponse> restoreSavingsAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(mapToAccountProfileResponse(savingsAccountService.restoreSavingsAccount(accountId)));
    }

    // AUXILIARY

    /**
     * Maps a SavingsAccount entity to an AccountProfileResponse DTO.
     *
     * @param account the SavingsAccount entity to be mapped
     * @return an AccountProfileResponse DTO containing the relevant account information
     */
    private AccountProfileResponse mapToAccountProfileResponse(SavingsAccount account) {
        return new AccountProfileResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getOpeningDate(),
                account.getStatus()
        );
    }

    /**
     * Converts a list of SavingsAccount entities to a list of AccountProfileResponse DTOs.
     *
     * @param accounts the list of SavingsAccount entities to be converted
     * @return a list of AccountProfileResponse DTOs representing the savings accounts
     */
    private List<AccountProfileResponse> toProfiles(List<SavingsAccount> accounts) {
        return accounts.stream()
                .map(this::mapToAccountProfileResponse)
                .toList();
    }
}
