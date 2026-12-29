package com.tuon.tbank.security.auth;

import com.tuon.tbank.enums.auth.UserIdentityType;
import com.tuon.tbank.enums.company.CompanyMemberRole;
import com.tuon.tbank.enums.company.MembershipStatus;
import com.tuon.tbank.repository.account.BusinessAccountRepository;
import com.tuon.tbank.repository.account.CheckingAccountRepository;
import com.tuon.tbank.repository.account.JointAccountRepository;
import com.tuon.tbank.repository.account.SavingsAccountRepository;
import com.tuon.tbank.repository.transaction.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Provides authorization checks for various transaction-related operations.
 *
 * <p>This class contains methods to determine whether the authenticated principal has the
 * necessary permissions to operate different types of accounts and approve reversal transactions.</p>
 */
@Component("transactionAuthorization")
public class TransactionAuthorization {

    private final AccountAuthorization accountAuthorization;
    private final DepositRepository depositRepository;
    private final WithdrawalRepository withdrawalRepository;
    private final TransferRepository transferRepository;
    private final PaymentRepository paymentRepository;
    private final PixTransferRepository pixTransferRepository;
    private final InternationalTransferRepository internationalTransferRepository;

    private final CheckingAccountRepository checkingAccountRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final JointAccountRepository jointAccountRepository;
    private final BusinessAccountRepository businessAccountRepository;
    private final CompanyAuthorization companyAuthorization;

    /**
     * Constructs a new {@code TransactionAuthorization} instance with the specified dependencies.
     *
     * @param accountAuthorization          the account authorization component
     * @param depositRepository             the deposit repository
     * @param withdrawalRepository          the withdrawal repository
     * @param transferRepository            the transfer repository
     * @param paymentRepository             the payment repository
     * @param pixTransferRepository         the PIX transfer repository
     * @param internationalTransferRepository the international transfer repository
     * @param checkingAccountRepository     the checking account repository
     * @param savingsAccountRepository      the savings account repository
     * @param jointAccountRepository        the joint account repository
     * @param businessAccountRepository     the business account repository
     * @param companyAuthorization          the company authorization component
     */
    public TransactionAuthorization(AccountAuthorization accountAuthorization,
                                    DepositRepository depositRepository,
                                    WithdrawalRepository withdrawalRepository,
                                    TransferRepository transferRepository,
                                    PaymentRepository paymentRepository,
                                    PixTransferRepository pixTransferRepository,
                                    InternationalTransferRepository internationalTransferRepository,
                                    CheckingAccountRepository checkingAccountRepository,
                                    SavingsAccountRepository savingsAccountRepository,
                                    JointAccountRepository jointAccountRepository,
                                    BusinessAccountRepository businessAccountRepository,
                                    CompanyAuthorization companyAuthorization) {
        this.accountAuthorization = accountAuthorization;
        this.depositRepository = depositRepository;
        this.withdrawalRepository = withdrawalRepository;
        this.transferRepository = transferRepository;
        this.paymentRepository = paymentRepository;
        this.pixTransferRepository = pixTransferRepository;
        this.internationalTransferRepository = internationalTransferRepository;
        this.checkingAccountRepository = checkingAccountRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.jointAccountRepository = jointAccountRepository;
        this.businessAccountRepository = businessAccountRepository;
        this.companyAuthorization = companyAuthorization;
    }

    /**
     * Determines whether the authenticated principal can operate a business account.
     *
     * <p>Only two kinds of principal may operate an account: an ASSOCIATE employee (any account),
     * or a client who is the company's principal partner or an active member with the ADMIN or
     * OPERATOR role. MANAGER and ADMIN employees, and VIEWER members, are denied.</p>
     *
     * @param accountId      the ID of the business account
     * @param authentication the current authentication
     * @return {@code true} if the principal can operate the account; {@code false} otherwise
     */
    public boolean canOperateBusinessAccount(Long accountId, Authentication authentication) {
        if (accountId == null || !isAuthenticated(authentication)) {
            return false;
        }
        if (isEmployee(authentication)) {
            return hasAuthority(authentication, "ROLE_ASSOCIATE");
        }
        Long clientId = getClientId(authentication);
        return clientId != null
                && hasAuthority(authentication, "ROLE_CLIENT")
                && businessAccountRepository.existsAccessibleByClient(
                accountId,
                clientId,
                MembershipStatus.ACTIVE,
                List.of(CompanyMemberRole.ADMIN, CompanyMemberRole.OPERATOR));
    }

    /**
     * Determines whether the authenticated principal can operate a checking account.
     *
     * <p>Only two kinds of principal may operate an account: an ASSOCIATE employee (any account),
     * or a client who is the account's owner and has not been deleted. MANAGER and ADMIN employees
     * are denied.</p>
     *
     * @param accountId      the ID of the checking account
     * @param authentication the current authentication
     * @return {@code true} if the principal can operate the account; {@code false} otherwise
     */
    public boolean canOperateCheckingAccount(Long accountId, Authentication authentication) {
        if (accountId == null || !isAuthenticated(authentication)) {
            return false;
        }
        if (isEmployee(authentication)) {
            return hasAuthority(authentication, "ROLE_ASSOCIATE");
        }
        Long clientId = getClientId(authentication);
        return clientId != null
                && hasAuthority(authentication, "ROLE_CLIENT")
                && checkingAccountRepository.existsByIdAndOwnerIdAndOwnerDeletedFalse(accountId, clientId);
    }

    /**
     * Determines whether the authenticated principal can operate a joint account.
     *
     * <p>Only two kinds of principal may operate an account: an ASSOCIATE employee (any account),
     * or a client who is the account's owner and has not been deleted. MANAGER and ADMIN employees
     * are denied.</p>
     *
     * @param accountId      the ID of the joint account
     * @param authentication the current authentication
     * @return {@code true} if the principal can operate the account; {@code false} otherwise
     */
    public boolean canOperateJointAccount(Long accountId, Authentication authentication) {
        if (accountId == null || !isAuthenticated(authentication)) {
            return false;
        }
        if (isEmployee(authentication)) {
            return hasAuthority(authentication, "ROLE_ASSOCIATE");
        }
        Long clientId = getClientId(authentication);
        return clientId != null
                && hasAuthority(authentication, "ROLE_CLIENT")
                && jointAccountRepository.existsByAccountIdAndOwnerId(accountId, clientId);
    }

    /**
     * Determines whether the authenticated principal can operate a savings account.
     *
     * <p>Only two kinds of principal may operate an account: an ASSOCIATE employee (any account),
     * or a client who is the account's owner and has not been deleted. MANAGER and ADMIN employees
     * are denied.</p>
     *
     * @param accountId      the ID of the savings account
     * @param authentication the current authentication
     * @return {@code true} if the principal can operate the account; {@code false} otherwise
     */
    public boolean canOperateSavingsAccount(Long accountId, Authentication authentication) {
        if (accountId == null || !isAuthenticated(authentication)) {
            return false;
        }
        if (isEmployee(authentication)) {
            return hasAuthority(authentication, "ROLE_ASSOCIATE");
        }
        Long clientId = getClientId(authentication);
        return clientId != null
                && hasAuthority(authentication, "ROLE_CLIENT")
                && savingsAccountRepository.existsByIdAndOwnerIdAndOwnerDeletedFalse(accountId, clientId);
    }

    /**
     * Determines whether the authenticated principal can operate any type of account.
     *
     * @param accountId      the ID of the account
     * @param authentication the current authentication
     * @return {@code true} if the principal can operate the account; {@code false} otherwise
     */
    public boolean canOperateAccount(Long accountId, Authentication authentication) {
        return canOperateCheckingAccount(accountId, authentication)
                || canOperateSavingsAccount(accountId, authentication)
                || canOperateJointAccount(accountId, authentication)
                || canOperateBusinessAccount(accountId, authentication);
    }

    /**
     * Determines whether the authenticated principal can request reversal transactions.
     *
     * @param transactionId  the ID of the transaction
     * @param accountId      the ID of the account
     * @param authentication the current authentication
     * @return {@code true} if the principal can request a reversal transaction; {@code false} otherwise
     */
    public boolean canRequestReversalTransactions (Long transactionId, Long accountId, Authentication authentication) {
        if (transactionId == null || accountId == null || !isAuthenticated(authentication)) {
            return false;
        }
        if (isEmployee(authentication)) {
            return hasAnyAuthority(authentication,  "ROLE_MANAGER", "ROLE_ADMIN");
        }
        Long clientId = getClientId(authentication);
        return clientId != null
                && hasAuthority(authentication, "ROLE_CLIENT")
                && canOperateAccount(accountId, authentication);
    }

    /**
     * Determines whether the authenticated principal can approve reversal transactions.
     *
     * <p>Only MANAGER and ADMIN employees may approve reversal transactions.</p>
     *
     * @param transactionId  the ID of the transaction
     * @param authentication the current authentication
     * @return {@code true} if the principal can approve the transaction; {@code false} otherwise
     */
    public boolean canApproveReversalTransactions(Long transactionId, Authentication authentication) {
        if (transactionId == null || !isAuthenticated(authentication)) {
            return false;
        }
        if (hasAuthority(authentication, "ROLE_ASSOCIATE") || hasAuthority(authentication, "ROLE_CLIENT")) {
            return false;
        }
        Long employeeId = getUserId((JwtAuthenticationToken) authentication);
        return employeeId != null
                && isEmployee(authentication)
                && hasAnyAuthority(authentication, "ROLE_MANAGER", "ROLE_ADMIN");
    }

    // AUXILIARY

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && authentication instanceof JwtAuthenticationToken;
    }

    private boolean isEmployee(Authentication authentication) {
        return isAuthenticated(authentication)
                && UserIdentityType.EMPLOYEE.name().equals(
                ((JwtAuthenticationToken) authentication).getToken().getClaimAsString("identity_type"))
                && getUserId((JwtAuthenticationToken) authentication) != null;
    }

    /**
     * Gets the client ID from the token, only when the principal has CLIENT identity.
     *
     * @param authentication the current authentication
     * @return the client ID, or {@code null} if the principal is not a client
     * or the ID is missing or invalid
     */
    private Long getClientId(Authentication authentication) {
        JwtAuthenticationToken jwt = (JwtAuthenticationToken) authentication;
        if (!UserIdentityType.CLIENT.name().equals(jwt.getToken().getClaimAsString("identity_type"))) {
            return null;
        }
        return getUserId(jwt);
    }

    /**
     * Gets the user ID from the {@code user_id} claim.
     *
     * @param authentication the JWT authentication token
     * @return the user ID, or {@code null} if it is missing or invalid
     */
    private Long getUserId(JwtAuthenticationToken authentication) {
        Object userId = authentication.getToken().getClaim("user_id");
        if (userId == null) {
            return null;
        }
        try {
            return Long.valueOf(userId.toString());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Determines whether the principal has the specified authority.
     *
     * @param authentication the current authentication
     * @param authority      the authority to look for
     * @return {@code true} if the principal has the authority; {@code false} otherwise
     */
    private boolean hasAuthority(Authentication authentication, String authority) {
        return authentication.getAuthorities().stream()
                .anyMatch(granted -> authority.equals(granted.getAuthority()));
    }

    /**
     * Determines whether the principal has at least one of the specified authorities.
     *
     * @param authentication the current authentication
     * @param authorities    the authorities to look for
     * @return {@code true} if the principal has any of them; {@code false} otherwise
     */
    private boolean hasAnyAuthority(Authentication authentication, String... authorities) {
        return Arrays.stream(authorities)
                .anyMatch(authority -> hasAuthority(authentication, authority));
    }
}
