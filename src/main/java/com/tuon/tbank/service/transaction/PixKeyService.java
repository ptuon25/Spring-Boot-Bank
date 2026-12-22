package com.tuon.tbank.service.transaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.account.BusinessAccount;
import com.tuon.tbank.entity.account.CheckingAccount;
import com.tuon.tbank.entity.account.JointAccount;
import com.tuon.tbank.entity.account.SavingsAccount;
import com.tuon.tbank.entity.company.Company;
import com.tuon.tbank.entity.person.Client;
import com.tuon.tbank.entity.transaction.PixKey;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.enums.company.CompanyStatus;
import com.tuon.tbank.enums.person.ClientStatus;
import com.tuon.tbank.enums.transaction.PixKeyType;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.company.CompanyRepository;
import com.tuon.tbank.repository.person.ClientRepository;
import com.tuon.tbank.repository.transaction.PixKeyRepository;
import com.tuon.tbank.service.account.AccountService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Service class for managing Pix keys for clients and companies.
 *
 * <p>This service provides methods to register, resolve, and validate Pix keys,
 * ensuring that they are unique and associated with the correct account owners.</p>
 */
@Service
@Transactional(readOnly = true)
public class PixKeyService {

    private final PixKeyRepository pixKeyRepository;
    private final ClientRepository clientRepository;
    private final CompanyRepository companyRepository;
    private final AccountService accountService;
    private final Clock clock;

    /**
     * Constructs a new PixKeyService with the specified repositories and services.
     *
     * @param pixKeyRepository the repository for Pix keys
     * @param clientRepository the repository for clients
     * @param companyRepository the repository for companies
     * @param accountService the service for managing accounts
     * @param clock the clock used for obtaining the current time
     */
    public PixKeyService(PixKeyRepository pixKeyRepository, ClientRepository clientRepository,
                         CompanyRepository companyRepository, AccountService accountService, Clock clock) {
        this.pixKeyRepository = pixKeyRepository;
        this.clientRepository = clientRepository;
        this.companyRepository = companyRepository;
        this.accountService = accountService;
        this.clock = clock;
    }

    /**
     * Registers one of the supported personal keys. The phone number is only
     * required when {@code type} is {@link PixKeyType#PHONE}; CPF and email are
     * taken from the client's existing profile, and random keys are generated.
     */
    @Transactional
    @PreAuthorize("@accountAuthorization.canManageClientPixKey(#clientId, #accountId, authentication)")
    public PixKey registerClientKey(Long clientId, Long accountId, PixKeyType type, String phoneNumber) {
        validatePositiveId(clientId, "Client");
        validatePositiveId(accountId, "Account");
        Client client = clientRepository.findByIdAndDeletedFalse(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with ID: " + clientId));
        if (client.getStatus() != ClientStatus.ACTIVE) {
            throw new BusinessException("Only active clients can register Pix keys.");
        }
        PixKeyType keyType = requireType(type);

        Account account = accountService.getAccountById(accountId);
        validateActiveAccount(account);
        validateClientAccount(clientId, account);
        validateKeySlot(pixKeyRepository.existsByClientOwnerIdAndType(clientId, keyType), keyType);

        String keyValue = switch (keyType) {
            case CPF -> normalizeDocument(client.getDocument(), 11, "Client CPF");
            case EMAIL -> normalizeEmail(client.getEmail());
            case PHONE -> normalizePhone(phoneNumber);
            case RANDOM -> generateUniqueRandomKey();
            default -> throw new BusinessException("This Pix key type is not available for clients: " + type);
        };

        ensureKeyValueAvailable(keyValue);
        return saveKey(new PixKey(keyType, keyValue, client, null, account, LocalDateTime.now(clock)));
    }

    /**
     * Registers a company's CNPJ, legal-name, or generated random key.
     */
    @Transactional
    @PreAuthorize("@companyAuthorization.canManageMembers(#companyId, authentication)")
    public PixKey registerCompanyKey(Long companyId, Long accountId, PixKeyType type) {
        validatePositiveId(companyId, "Company");
        validatePositiveId(accountId, "Account");
        Company company = companyRepository.findByIdAndDeletedFalse(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + companyId));
        if (company.getStatus() != CompanyStatus.ACTIVE) {
            throw new BusinessException("Only active companies can register Pix keys.");
        }
        PixKeyType keyType = requireType(type);

        Account account = accountService.getAccountById(accountId);
        validateActiveAccount(account);
        validateCompanyAccount(companyId, account);
        validateKeySlot(pixKeyRepository.existsByCompanyOwnerIdAndType(companyId, keyType), keyType);

        String keyValue = switch (keyType) {
            case CNPJ -> normalizeDocument(company.getRegistrationNumber(), 14, "Company CNPJ");
            case LEGAL_NAME -> normalizeLegalName(company.getLegalName());
            case RANDOM -> generateUniqueRandomKey();
            default -> throw new BusinessException("This Pix key type is not available for companies: " + type);
        };

        ensureKeyValueAvailable(keyValue);
        return saveKey(new PixKey(keyType, keyValue, null, company, account, LocalDateTime.now(clock)));
    }

    /** Resolves a registered key to its owner and destination account. */
    public PixKey resolveKey(PixKeyType type, String value) {
        PixKeyType validType = requireType(type);
        String keyValue = normalizeLookupValue(validType, value);
        return pixKeyRepository.findByTypeAndKeyValue(validType, keyValue)
                .orElseThrow(() -> new ResourceNotFoundException("No Pix key found for the supplied type and value."));
    }

    //AUXILIARY

    private PixKey saveKey(PixKey pixKey) {
        try {
            return pixKeyRepository.saveAndFlush(pixKey);
        } catch (DataIntegrityViolationException exception) {
            throw new BusinessException("A Pix key of this type is already registered for the owner, or the key value is already in use.");
        }
    }

    private void validateKeySlot(boolean alreadyRegistered, PixKeyType type) {
        if (type == null) {
            throw new BusinessException("Pix key type must not be null.");
        }
        if (alreadyRegistered) {
            throw new BusinessException("The owner already has a Pix key of type " + type + ".");
        }
    }

    private PixKeyType requireType(PixKeyType type) {
        if (type == null) {
            throw new BusinessException("Pix key type must not be null.");
        }
        return type;
    }

    private void validateClientAccount(Long clientId, Account account) {
        boolean belongsToClient = (account instanceof CheckingAccount checking
                && checking.getOwner() != null && Objects.equals(checking.getOwner().getId(), clientId))
                || (account instanceof SavingsAccount savings
                && savings.getOwner() != null && Objects.equals(savings.getOwner().getId(), clientId))
                || (account instanceof JointAccount joint
                && joint.getOwners().stream().anyMatch(owner -> Objects.equals(owner.getId(), clientId)));
        if (!belongsToClient) {
            throw new BusinessException("The selected account does not belong to this client.");
        }
    }

    private void validateCompanyAccount(Long companyId, Account account) {
        if (!(account instanceof BusinessAccount businessAccount)
                || businessAccount.getOwner() == null
                || !Objects.equals(businessAccount.getOwner().getId(), companyId)) {
            throw new BusinessException("The selected business account does not belong to this company.");
        }
    }

    private void validateActiveAccount(Account account) {
        if (account.isDeleted() || account.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException("Pix keys can only be registered to active, non-deleted accounts.");
        }
    }

    private void ensureKeyValueAvailable(String keyValue) {
        if (pixKeyRepository.existsByKeyValue(keyValue)) {
            throw new BusinessException("This Pix key value is already registered.");
        }
    }

    private String normalizeDocument(String value, int expectedDigits, String label) {
        if (value == null) {
            throw new BusinessException(label + " is not available in the owner's profile.");
        }
        String digits = value.replaceAll("\\D", "");
        if (digits.length() != expectedDigits) {
            throw new BusinessException(label + " must contain exactly " + expectedDigits + " digits.");
        }
        return digits;
    }

    private String normalizeEmail(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("Client email is not available in the owner's profile.");
        }
        String email = value.trim().toLowerCase(Locale.ROOT);
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new BusinessException("Client email is not valid.");
        }
        return email;
    }

    private String normalizePhone(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("Phone number must not be null or blank.");
        }
        String digits = value.replaceAll("\\D", "");
        if (digits.length() < 10 || digits.length() > 15) {
            throw new BusinessException("Phone number must contain between 10 and 15 digits.");
        }
        return digits;
    }

    private String normalizeLegalName(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("Company legal name must not be null or blank.");
        }
        String legalName = value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        if (legalName.length() > 255) {
            throw new BusinessException("Company legal name cannot exceed 255 characters.");
        }
        return legalName;
    }

    private String generateUniqueRandomKey() {
        String value;
        do {
            value = UUID.randomUUID().toString().replace("-", "");
        } while (pixKeyRepository.existsByKeyValue(value));
        return value;
    }

    private String normalizeLookupValue(PixKeyType type, String value) {
        return switch (type) {
            case CPF -> normalizeDocument(value, 11, "CPF");
            case CNPJ -> normalizeDocument(value, 14, "CNPJ");
            case EMAIL -> normalizeEmail(value);
            case PHONE -> normalizePhone(value);
            case LEGAL_NAME -> normalizeLegalName(value);
            case RANDOM -> {
                if (value == null || value.isBlank()) {
                    throw new BusinessException("Random Pix key must not be null or blank.");
                }
                yield value.trim().toLowerCase(Locale.ROOT);
            }
        };
    }

    private void validatePositiveId(Long id, String label) {
        if (id == null || id <= 0) {
            throw new BusinessException(label + " ID must be a positive number.");
        }
    }
}
