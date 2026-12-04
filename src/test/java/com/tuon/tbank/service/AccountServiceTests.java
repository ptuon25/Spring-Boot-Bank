package com.tuon.tbank.service;

import com.tuon.tbank.dto.account.AccountBalanceResponse;
import com.tuon.tbank.dto.account.SavingsYieldProcessingResponse;
import com.tuon.tbank.entity.account.*;
import com.tuon.tbank.entity.company.Company;
import com.tuon.tbank.entity.company.CompanyMembership;
import com.tuon.tbank.entity.person.Client;
import com.tuon.tbank.enums.company.CompanyMemberRole;
import com.tuon.tbank.enums.person.EmployeeRole;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.exception.serviceException.ResourceNotFoundException;
import com.tuon.tbank.repository.account.AccountRepository;
import com.tuon.tbank.repository.account.CheckingAccountRepository;
import com.tuon.tbank.repository.account.InterestRateConfigurationRepository;
import com.tuon.tbank.repository.company.CompanyMembershipRepository;
import com.tuon.tbank.repository.company.CompanyRepository;
import com.tuon.tbank.service.account.*;
import com.tuon.tbank.service.company.CompanyMembershipService;
import com.tuon.tbank.service.company.CompanyService;
import com.tuon.tbank.service.person.ClientService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.authorization.AuthorizationDeniedException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class AccountServiceTests {

    private static final AtomicLong COUNTERCLIENT = new AtomicLong(5000);
    private static final AtomicLong COUNTERCOMPANY = new AtomicLong(8500);
    private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 1, 1);
    private static final ZoneId BANK_ZONE = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate FIXED_TEST_DATE = LocalDate.of(2026, 12, 2);
    private static final String TEST_COMPANY_NAME = "Test Company";
    private static final String TEST_COMPANY_TRADE_NAME = "Test Trade Name";
    private static final LocalDate TEST_COMPANY_FOUNDATION_DATE = LocalDate.of(2020, 1, 1);

    @Autowired
    private ClientService clientService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private CompanyMembershipRepository companyMembershipRepository;

    @Autowired
    private CompanyMembershipService companyMembershipService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CheckingAccountRepository checkingAccountRepository;

    @Autowired
    private BusinessAccountService businessAccountService;

    @Autowired
    private CheckingAccountService checkingAccountService;

    @Autowired
    private JointAccountService jointAccountService;

    @Autowired
    private SavingsAccountService savingsAccountService;

    @Autowired
    private InterestRateService interestRateService;

    @Autowired
    private InterestRateConfigurationRepository interestRateConfigurationRepository;

    @Autowired
    private SavingsYieldService savingsYieldService;

    @Autowired
    private Clock clock;

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfiguration {

        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(FIXED_TEST_DATE.atStartOfDay(BANK_ZONE).toInstant(), BANK_ZONE);
        }
    }

    @Test
    void OwnerCanCreateAccount() {

        Client client1 = registerClient();
        Client client2 = registerClient();

        authenticateAsClient(client1.getId());

        Company company = registerCompany(client1);

        BusinessAccount businessAccount = registerBusinessAccount(company);
        CheckingAccount checkingAccount = registerCheckingAccount(client1);
        JointAccount jointAccount = registerJointAccount(client1, client2);
        SavingsAccount savingsAccount = registerSavingsAccount(client1);

        BusinessAccount savedB = businessAccountService.getBusinessAccountById(businessAccount.getId());
        CheckingAccount savedC = checkingAccountService.getCheckingAccountById(checkingAccount.getId());
        JointAccount savedJ = jointAccountService.getJointAccountById(jointAccount.getId());
        SavingsAccount savedS = savingsAccountService.getSavingsAccountById(savingsAccount.getId());

        assertEquals(businessAccount.getId(), savedB.getId());
        assertEquals(checkingAccount.getId(), savedC.getId());
        assertEquals(jointAccount.getId(), savedJ.getId());
        assertEquals(savingsAccount.getId(), savedS.getId());
    }

    @Test
    void ManagerCanCreateAccount() {
        authenticateAsManager();

        Client client1 = registerClient();
        Client client2 = registerClient();
        Company company = registerCompany(client1);

        BusinessAccount businessAccount = registerBusinessAccount(company);
        CheckingAccount checkingAccount = registerCheckingAccount(client1);
        JointAccount jointAccount = registerJointAccount(client1, client2);
        SavingsAccount savingsAccount = registerSavingsAccount(client1);

        BusinessAccount savedB = businessAccountService.getBusinessAccountById(businessAccount.getId());
        CheckingAccount savedC = checkingAccountService.getCheckingAccountById(checkingAccount.getId());
        JointAccount savedJ = jointAccountService.getJointAccountById(jointAccount.getId());
        SavingsAccount savedS = savingsAccountService.getSavingsAccountById(savingsAccount.getId());

        assertEquals(businessAccount.getId(), savedB.getId());
        assertEquals(checkingAccount.getId(), savedC.getId());
        assertEquals(jointAccount.getId(), savedJ.getId());
        assertEquals(savingsAccount.getId(), savedS.getId());
    }

    @Test
    void AssociateCannotCreateAccounts() {
        Client client1 = registerClient();
        Client client2 = registerClient();

        authenticateAsClient(client1.getId());
        Company company = registerCompany(client1);

        authenticateAsAssociate();

        long accountsBefore = accountRepository.count();

        assertAll(
                () -> assertThrows(AuthorizationDeniedException.class,
                        () -> registerBusinessAccount(company)),
                () -> assertThrows(AuthorizationDeniedException.class,
                        () -> registerCheckingAccount(client1)),
                () -> assertThrows(AuthorizationDeniedException.class,
                        () -> registerJointAccount(client1, client2)),
                () -> assertThrows(AuthorizationDeniedException.class,
                        () -> registerSavingsAccount(client1))
        );

        assertEquals(accountsBefore, accountRepository.count());
    }

    @Test
    void deletedAccountsDoesNotReturnsResults() {
        Client client1 = registerClient();
        authenticateAsClient(client1.getId());
        Company company = registerCompany(client1);
        BusinessAccount businessAccount = registerBusinessAccount(company);

        assertNotNull(businessAccountService.getBusinessAccountById(businessAccount.getId()));

        businessAccountService.deleteBusinessAccount(businessAccount.getId());

        assertThrows(AuthorizationDeniedException.class,
                () -> businessAccountService.getBusinessAccountById(businessAccount.getId()));
    }

    @Test
    void clientCannotGetOtherClientAccounts() {
        Client client1 = registerClient();
        Client client2 = registerClient();

        authenticateAsClient(client1.getId());
        CheckingAccount checkingAccount = registerCheckingAccount(client1);

        authenticateAsClient(client2.getId());

        assertThrows(AuthorizationDeniedException.class,
                () -> checkingAccountService.getCheckingAccountById(checkingAccount.getId()));
    }

    @Test
    void clientCanSeeBalance() {
        Client client1 = registerClient();
        authenticateAsClient(client1.getId());
        CheckingAccount checkingAccount = registerCheckingAccount(client1);

        checkingAccount.credit(BigDecimal.valueOf(1000.00));
        checkingAccountRepository.saveAndFlush(checkingAccount);

        AccountBalanceResponse balance = checkingAccountService.getCheckingAccountBalance(checkingAccount.getId());

        assertEquals(0, new BigDecimal("1000.0").compareTo(balance.balance()));
        assertEquals(checkingAccount.getId(), balance.accountId());
    }

    @Test
    void employeeCannotSeeBalance() {
        Client client1 = registerClient();
        authenticateAsClient(client1.getId());
        CheckingAccount checkingAccount = registerCheckingAccount(client1);

        checkingAccount.credit(BigDecimal.valueOf(1000.00));

        authenticateAsManager();

        assertThrows(AuthorizationDeniedException.class, () -> checkingAccountService.getCheckingAccountBalance(checkingAccount.getId()));
    }

    @Test
    void deletedCompanyCannotCreateAccount() {
        Client client1 = registerClient();
        authenticateAsClient(client1.getId());
        Company company = registerCompany(client1);

        authenticateAsManager();
        companyService.deleteCompany(company.getId());

        assertThrows(ResourceNotFoundException.class, () -> registerBusinessAccount(company));
    }

    @Test
    void deletedClientCannotCreateAccount() {
        Client client1 = registerClient();

        authenticateAsManager();
        clientService.deleteClient(client1.getId());

        assertThrows(ResourceNotFoundException.class, () -> registerCheckingAccount(client1));
    }

    @Test
    void jointAccountMustHaveTwoDistinctOwners() {
        Client client1 = registerClient();
        Client client2 = registerClient();
        authenticateAsClient(client1.getId());

        JointAccount jointAccount = registerJointAccount(client1, client2);

        assertThrows(BusinessException.class, () -> jointAccountService.registerJointAccount(client1.getId(), client1.getId()));
        assertDoesNotThrow(() -> jointAccountService.registerJointAccount(client1.getId(), client2.getId()));
    }

    @Test
    void revokedCompanyMemberCannotAccessCompanyAccount() {
        Client client1 = registerClient();
        Client client2 = registerClient();
        authenticateAsClient(client1.getId());
        Company company = registerCompany(client1);
        CompanyMembership viewer = registerCompanyMembershipViewer(company.getId(), client2.getId());

        BusinessAccount businessAccount = registerBusinessAccount(company);

        authenticateAsClient(client2.getId());
        assertDoesNotThrow(() -> businessAccountService.getBusinessAccountById(businessAccount.getId()));

        authenticateAsManager();
        revokeCompanyMembership(company.getId(), viewer.getId());

        authenticateAsClient(client2.getId());
        assertThrows(AuthorizationDeniedException.class, () -> businessAccountService.getBusinessAccountById(businessAccount.getId()));
    }

    @Test
    void accountCanBeSearched() {
        authenticateAsManager();
        Client client = registerClient();

        CheckingAccount checkingAccount = registerCheckingAccount(client);
        SavingsAccount savingsAccount = registerSavingsAccount(client);

        assertDoesNotThrow(() -> accountService.getAccountById(checkingAccount.getId()));
        assertDoesNotThrow(() -> accountService.getAccountById(savingsAccount.getId()));
    }

    @Test
    void processSavingsYieldForPreviousMonth() {
        authenticateAsManager();
        Client client = registerClient();
        SavingsAccount savingsAccount = registerSavingsAccount(client);

        BigDecimal monthlyRate = new BigDecimal("0.01");
        saveInterestRateForPreviousMonth(monthlyRate);

        authenticateAsClient(client.getId());

        AccountBalanceResponse balanceBefore = savingsAccountService.getSavingsAccountBalance(savingsAccount.getId());

        authenticateAsManager();
        SavingsYieldProcessingResponse response = processPreviousMonthSavingsYield();

        authenticateAsClient(client.getId());

        AccountBalanceResponse balanceAfter = savingsAccountService.getSavingsAccountBalance(savingsAccount.getId());

        BigDecimal expectedYield = balanceBefore.balance().multiply(monthlyRate);
        BigDecimal actualYield = balanceAfter.balance().subtract(balanceBefore.balance());

        assertEquals(0, expectedYield.compareTo(actualYield));
        assertEquals(1, response.processed());
    }

    @Test
    void processSavingsYieldForMonth() {
        authenticateAsManager();
        Client client = registerClient();
        SavingsAccount savingsAccount = registerSavingsAccount(client);

        BigDecimal monthlyRate = new BigDecimal("0.02");
        YearMonth referenceMonth = YearMonth.of(FIXED_TEST_DATE.getYear(), FIXED_TEST_DATE.getMonth().plus(1));
        saveInterestRateForMonth(referenceMonth, monthlyRate);

        authenticateAsClient(client.getId());

        AccountBalanceResponse balanceBefore = savingsAccountService.getSavingsAccountBalance(savingsAccount.getId());

        authenticateAsManager();

        SavingsYieldProcessingResponse response = processSavingsYield(referenceMonth);

        authenticateAsClient(client.getId());

        AccountBalanceResponse balanceAfter = savingsAccountService.getSavingsAccountBalance(savingsAccount.getId());

        BigDecimal expectedYield = balanceBefore.balance().multiply(monthlyRate);
        BigDecimal actualYield = balanceAfter.balance().subtract(balanceBefore.balance());

        assertEquals(0, expectedYield.compareTo(actualYield));
        assertEquals(1, response.processed());
    }


    // AUXILIARY

    private Client registerClient() {
        long clientNumber = COUNTERCLIENT.incrementAndGet();
        return clientService.registerClient("Test Client " + clientNumber,
                BIRTH_DATE, "8500" + clientNumber,
                "test-client" + clientNumber + "@email.test", "a-strong-password");
    }

    private Company registerCompany(Client client) {
        long companyNumber = COUNTERCOMPANY.incrementAndGet();
        return companyService.registerCompany(TEST_COMPANY_NAME + " " + companyNumber,
                TEST_COMPANY_TRADE_NAME + " " + companyNumber,
                "TEST" + String.format("%08d%02d", companyNumber, companyNumber % 100),
                client.getId(),
                TEST_COMPANY_FOUNDATION_DATE);
    }

    private CompanyMembership registerCompanyMembershipOperator(Long companyId, Long clientId) {
        return companyMembershipService.addMember(companyId, clientId, CompanyMemberRole.OPERATOR);
    }

    private CompanyMembership registerCompanyMembershipViewer(Long companyId, Long clientId) {
        return companyMembershipService.addMember(companyId, clientId, CompanyMemberRole.VIEWER);
    }

    private CompanyMembership revokeCompanyMembership(Long companyId, Long clientId) {
        return companyMembershipService.revoke(companyId, clientId);
    }

    private InterestRateConfiguration registerInterestRate(BigDecimal monthlyRate) {
        return interestRateService.registerInterestRateConfiguration(monthlyRate);
    }


    private BusinessAccount registerBusinessAccount (Company company) {
        return businessAccountService.registerBusinessAccount(company.getId());
    }

    private CheckingAccount registerCheckingAccount (Client client) {
        return checkingAccountService.registerCheckingAccount(client.getId());
    }

    private JointAccount registerJointAccount (Client client1, Client client2) {
        return jointAccountService.registerJointAccount(client1.getId(), client2.getId());
    }

    private SavingsAccount registerSavingsAccount (Client client) {
        return savingsAccountService.registerSavingsAccount(client.getId());
    }

    private InterestRateConfiguration saveInterestRateForMonth(YearMonth referenceMonth, BigDecimal monthlyRate) {
        return interestRateConfigurationRepository.saveAndFlush(new InterestRateConfiguration(
                null,
                monthlyRate,
                referenceMonth.atDay(1),
                LocalDateTime.now(clock.withZone(BANK_ZONE))));
    }

    private InterestRateConfiguration saveInterestRateForPreviousMonth(BigDecimal monthlyRate) {
        YearMonth previousMonth = YearMonth.now(clock.withZone(BANK_ZONE)).minusMonths(1);
        return saveInterestRateForMonth(previousMonth, monthlyRate);
    }

    private SavingsYieldProcessingResponse processSavingsYield(YearMonth referenceMonth) {
        return savingsYieldService.processMonth(referenceMonth);
    }

    private SavingsYieldProcessingResponse processPreviousMonthSavingsYield() {
        return savingsYieldService.processPreviousMonth();
    }

    private void authenticateAsClient(Long clientId) {
        Jwt token = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .claim("identity_type", "CLIENT")
                .claim("user_id", clientId)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(
                        token,
                        List.of(new SimpleGrantedAuthority("ROLE_CLIENT"))
                ));
    }

    private void authenticateAsEmployee(long userId, EmployeeRole role) {
        Jwt token = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .claim("identity_type", "EMPLOYEE")
                .claim("user_id", userId)
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(token,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));
    }

    private void authenticateAsManager() {
        authenticateAsEmployee(1L, EmployeeRole.MANAGER);
    }

    private void authenticateAsAssociate() {
        authenticateAsEmployee(2L, EmployeeRole.ASSOCIATE);
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }
}