package com.tuon.tbank.repository;

import com.tuon.tbank.entity.account.*;
import com.tuon.tbank.entity.company.Company;
import com.tuon.tbank.entity.company.CompanyMembership;
import com.tuon.tbank.entity.person.Client;
import com.tuon.tbank.enums.account.AccountStatus;
import com.tuon.tbank.enums.company.CompanyMemberRole;
import com.tuon.tbank.enums.company.CompanyStatus;
import com.tuon.tbank.enums.company.MembershipStatus;
import com.tuon.tbank.enums.person.ClientStatus;
import com.tuon.tbank.exception.serviceException.BusinessException;
import com.tuon.tbank.repository.account.*;
import com.tuon.tbank.repository.company.CompanyMembershipRepository;
import com.tuon.tbank.repository.company.CompanyRepository;
import com.tuon.tbank.repository.person.ClientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class AccountRepositoryTests {

    private static final AtomicLong COUNTERCLIENT = new AtomicLong(5000);
    private static final AtomicLong COUNTERCOMPANY = new AtomicLong(8500);
    private static final LocalDate FOUNDATION_DATE = LocalDate.of(2020, 1, 1);
    private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 1, 1);
    private static final ZoneId BANK_ZONE = ZoneId.of("America/Sao_Paulo");

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private CompanyMembershipRepository companyMembershipRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private BusinessAccountRepository businessAccountRepository;

    @Autowired
    private CheckingAccountRepository checkingAccountRepository;

    @Autowired
    private InterestRateConfigurationRepository interestRateConfigurationRepository;

    @Autowired
    private JointAccountRepository jointAccountRepository;

    @Autowired
    private SavingsAccountRepository savingsAccountRepository;

    @Autowired
    private SavingsYieldRepository savingsYieldRepository;

    // GENERAL ACCOUNTS

    @Test
    void findAccountReturnTrueResults() {

        BusinessAccount businessAccount = saveBusinessAccount(saveCompany(saveClient()));
        CheckingAccount checkingAccount = saveCheckingAccount(saveClient());
        JointAccount jointAccount = saveJointAccount(saveClient(), saveClient());
        SavingsAccount savingsAccount = saveSavingsAccount(saveClient());

        BusinessAccount deletedBusinessAccount = saveDeletedBusinessAccount(saveCompany(saveClient()));
        CheckingAccount deletedCheckingAccount = saveDeletedCheckingAccount(saveClient());
        JointAccount deletedJointAccount = saveDeletedJointAccount(saveClient(), saveClient());
        SavingsAccount deletedSavingsAccount = saveDeletedSavingsAccount(saveClient());

        Set<Account> accounts = new HashSet<>(List.of(businessAccount, checkingAccount, jointAccount, savingsAccount, deletedBusinessAccount, deletedCheckingAccount, deletedJointAccount, deletedSavingsAccount));
        Set<Account> nonDeletedAccounts = new HashSet<>(List.of(businessAccount, checkingAccount, jointAccount, savingsAccount));
        Set<Account> deletedAccounts = new HashSet<>(List.of(deletedBusinessAccount, deletedCheckingAccount, deletedJointAccount, deletedSavingsAccount));

        List<Account> allAccounts = accountRepository.findAll();
        List<Account> allNonDeletedAccounts = accountRepository.findByDeletedFalse();
        Optional<Account> accountById = accountRepository.findByIdAndDeletedFalse(businessAccount.getId());
        List<Account> accountsByNumericAccountNumber = accountRepository.findByNumericAccountNumber(businessAccount.getAccountNumber().split("-")[1]);
        Optional<Account> accountByAccountNumber = accountRepository.findByAccountNumberAndDeletedFalse(businessAccount.getAccountNumber());
        List<Account> accountsByOpeningDate = accountRepository.findByOpeningDateBetweenAndDeletedFalse(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));
        List<Account> accountByStatus = accountRepository.findByStatusAndDeletedFalse(AccountStatus.ACTIVE);

        List<Account> allDeletedAccounts = accountRepository.findByDeletedTrue();
        Optional<Account> deletedAccountById = accountRepository.findByIdAndDeletedFalse(deletedBusinessAccount.getId());
        Optional<Account> deletedAccountByAccountNumber = accountRepository.findByAccountNumberAndDeletedFalse(deletedCheckingAccount.getAccountNumber());
        List<Account> deletedAccountsByOpeningDate = accountRepository.findByOpeningDateBetweenAndDeletedFalse(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));
        List<Account> deletedAccountByStatus = accountRepository.findByStatusAndDeletedFalse(AccountStatus.ACTIVE);

        assertEquals(8, accounts.size());
        assertEquals(4, nonDeletedAccounts.size());
        assertEquals(4, deletedAccounts.size());

        assertEquals(8, allAccounts.size());
        assertEquals(4, allNonDeletedAccounts.size());
        assertTrue(accountById.isPresent());
        assertEquals(1, accountsByNumericAccountNumber.size());
        assertEquals(1, accountByAccountNumber.stream().count());
        assertNotEquals(0, accountsByOpeningDate.size());
        assertEquals(4, accountsByOpeningDate.size());
        assertEquals(4, accountByStatus.size());

        assertNotEquals(0, allDeletedAccounts.size());
        assertEquals(4, allDeletedAccounts.size());
        assertFalse(deletedAccountById.isPresent());
        assertFalse(deletedAccountByAccountNumber.isPresent());
        assertNotEquals(0, deletedAccountsByOpeningDate.size());
        assertEquals(4, deletedAccountsByOpeningDate.size());
    }

    @Test
    void findAccountReturnFalseResults() {

        Optional<Account> accountById = accountRepository.findByIdAndDeletedFalse(9999L);
        List<Account> accountsByNumericAccountNumber = accountRepository.findByNumericAccountNumber("99999999");
        Optional<Account> accountByAccountNumber = accountRepository.findByAccountNumberAndDeletedFalse("XX-99999999");
        List<Account> accountsByOpeningDate = accountRepository.findByOpeningDateBetweenAndDeletedFalse(LocalDate.now().minusDays(10), LocalDate.now().minusDays(5));
        List<Account> accountByStatus = accountRepository.findByStatusAndDeletedFalse(AccountStatus.SUSPENDED);

        assertFalse(accountById.isPresent());
        assertEquals(0, accountsByNumericAccountNumber.size());
        assertFalse(accountByAccountNumber.isPresent());
        assertEquals(0, accountsByOpeningDate.size());
        assertEquals(0, accountByStatus.size());
        assertThrows(BusinessException.class, () -> accountRepository.findByNumericAccountNumber("99999999").stream().findFirst().orElseThrow(() -> new BusinessException("Account not found")));
        assertDoesNotThrow(() -> accountRepository.findByNumericAccountNumber("99999999"));
    }

    @Test
    void deletedAccountsDoesNotReturnResults() {

        BusinessAccount deletedBusinessAccount = saveDeletedBusinessAccount(saveCompany(saveClient()));
        CheckingAccount deletedCheckingAccount = saveDeletedCheckingAccount(saveClient());
        JointAccount deletedJointAccount = saveDeletedJointAccount(saveClient(), saveClient());
        SavingsAccount deletedSavingsAccount = saveDeletedSavingsAccount(saveClient());

        List<Account> allDeletedAccounts = accountRepository.findByDeletedTrue();
        Optional<Account> deletedAccountById = accountRepository.findByIdAndDeletedFalse(deletedBusinessAccount.getId());
        Optional<Account> deletedAccountByAccountNumber = accountRepository.findByAccountNumberAndDeletedFalse(deletedCheckingAccount.getAccountNumber());
        List<Account> deletedAccountsByOpeningDate = accountRepository.findByOpeningDateBetweenAndDeletedFalse(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));
        List<Account> deletedAccountByStatus = accountRepository.findByStatusAndDeletedFalse(AccountStatus.ACTIVE);

        assertEquals(4, allDeletedAccounts.size());
        assertFalse(deletedAccountById.isPresent());
        assertFalse(deletedAccountByAccountNumber.isPresent());
        assertTrue(deletedAccountsByOpeningDate.isEmpty());
        assertTrue(deletedAccountByStatus.isEmpty());
    }

    @Test
    void existsByAccountNumber() {
        JointAccount jointAccount1 = saveJointAccount(saveClient(), saveClient());
        JointAccount jointAccount2 = saveJointAccount(saveClient(), saveClient());

        CheckingAccount checkingAccount1 = saveCheckingAccount(saveClient());
        CheckingAccount checkingAccount2 = saveCheckingAccount(saveClient());

        assertTrue(accountRepository.existsByAccountNumber(jointAccount1.getAccountNumber()));
        assertTrue(accountRepository.existsByAccountNumber(jointAccount2.getAccountNumber()));
        assertFalse(accountRepository.existsByAccountNumber("XX-99999999"));
        assertNotEquals(jointAccount1.getAccountNumber(), jointAccount2.getAccountNumber());

        assertTrue(accountRepository.existsByAccountNumberAndIdNot(checkingAccount1.getAccountNumber(), checkingAccount2.getId()));
        assertTrue(accountRepository.existsByAccountNumberAndIdNot(checkingAccount2.getAccountNumber(), checkingAccount1.getId()));
        assertFalse(accountRepository.existsByAccountNumberAndIdNot(jointAccount1.getAccountNumber(), jointAccount1.getId()));
        assertFalse(accountRepository.existsByAccountNumberAndIdNot(jointAccount2.getAccountNumber(), jointAccount2.getId()));
    }

    @Test
    void testGetNextAccountNumber() {
        Long nextAccountNumber = accountRepository.getNextAccountNumber();
        assertNotNull(nextAccountNumber);
        assertTrue(nextAccountNumber > 0);
    }

    @Test
    void findByATypeDoesNotReturnsOtherTypes() {
        Client client = saveClient();
        Company company = saveCompany(client);

        BusinessAccount businessAccount = saveBusinessAccount(company);
        CheckingAccount checkingAccount = saveCheckingAccount(client);
        JointAccount jointAccount = saveJointAccount(client, saveClient());
        SavingsAccount savingsAccount = saveSavingsAccount(client);

        BusinessAccount findByRightTypeBusinessAccount = businessAccountRepository.findByIdAndDeletedFalse(businessAccount.getId()).orElse(null);
        CheckingAccount findByRightTypeCheckingAccount = checkingAccountRepository.findByIdAndDeletedFalse(checkingAccount.getId()).orElse(null);
        JointAccount findByRightTypeJointAccount = jointAccountRepository.findByIdAndDeletedFalse(jointAccount.getId()).orElse(null);
        SavingsAccount findByRightTypeSavingsAccount = savingsAccountRepository.findByIdAndDeletedFalse(savingsAccount.getId()).orElse(null);

        BusinessAccount findByWrongTypeBusinessAccount = businessAccountRepository.findByIdAndDeletedFalse(checkingAccount.getId()).orElse(null);
        CheckingAccount findByWrongTypeCheckingAccount = checkingAccountRepository.findByIdAndDeletedFalse(businessAccount.getId()).orElse(null);
        JointAccount findByWrongTypeJointAccount = jointAccountRepository.findByIdAndDeletedFalse(savingsAccount.getId()).orElse(null);
        SavingsAccount findByWrongTypeSavingsAccount = savingsAccountRepository.findByIdAndDeletedFalse(checkingAccount.getId()).orElse(null);

        assertNotNull(findByRightTypeBusinessAccount);
        assertNotNull(findByRightTypeCheckingAccount);
        assertNotNull(findByRightTypeJointAccount);
        assertNotNull(findByRightTypeSavingsAccount);
        assertNull(findByWrongTypeBusinessAccount);
        assertNull(findByWrongTypeCheckingAccount);
        assertNull(findByWrongTypeJointAccount);
        assertNull(findByWrongTypeSavingsAccount);
    }

    @Test
    void findByOwnerTests() {

        Client client1 = saveClient();
        Client client2 = saveClient();

        CheckingAccount checkingAccount1 = saveCheckingAccount(client1);
        CheckingAccount checkingAccount2 = saveCheckingAccount(client1);
        CheckingAccount checkingAccount3 = saveCheckingAccount(client2);

        List<CheckingAccount> accountsByOwner1 = checkingAccountRepository.findByOwnerIdAndDeletedFalse(client1.getId());
        List<CheckingAccount> accountsByOwner2 = checkingAccountRepository.findByOwnerIdAndDeletedFalse(client2.getId());

        assertEquals(2, accountsByOwner1.size());
        assertEquals(1, accountsByOwner2.size());
        assertTrue(accountsByOwner1.contains(checkingAccount1));
        assertTrue(accountsByOwner1.contains(checkingAccount2));
        assertTrue(accountsByOwner2.contains(checkingAccount3));
    }

    @Test
    void ownerCanHaveMoreThanOneAccount() {

        Client client1 = saveClient();
        Client client2 = saveClient();
        Company company1 = saveCompany(client1);
        CompanyMembership membership = saveCompanyMembershipViewer(company1, client2);

        BusinessAccount businessAccount1 = saveBusinessAccount(company1);
        BusinessAccount businessAccount2 = saveBusinessAccount(company1);

        CheckingAccount checkingAccount1 = saveCheckingAccount(client1);
        CheckingAccount checkingAccount2 = saveCheckingAccount(client1);

        JointAccount jointAccount1 = saveJointAccount(client1, client2);

        SavingsAccount savingsAccount1 = saveSavingsAccount(client1);
        SavingsAccount savingsAccount2 = saveSavingsAccount(client2);

        List<BusinessAccount> businessAccounts = businessAccountRepository.findByOwnerIdAndOwnerDeletedFalseAndDeletedFalse(company1.getId());
        List<BusinessAccount> businessAccounts1 = businessAccountRepository.findAccessibleByClient(
                client1.getId(),
                MembershipStatus.ACTIVE,
                List.of(CompanyMemberRole.VIEWER, CompanyMemberRole.VIEWER)
        );
        List<CheckingAccount> checkingAccounts = checkingAccountRepository.findByOwnerIdAndDeletedFalse(client1.getId());
        List<JointAccount> jointAccounts = jointAccountRepository.findByOwnerId(client1.getId());
        List<JointAccount> jointAccounts2 = jointAccountRepository.findByOwnerId(client2.getId());
        List<SavingsAccount> savingsAccounts = savingsAccountRepository.findByOwnerIdAndDeletedFalse(client1.getId());

        assertEquals(2, businessAccounts.size());
        assertEquals(2, businessAccounts1.size());
        assertEquals(2, checkingAccounts.size());
        assertEquals(1, jointAccounts.size());
        assertEquals(1, jointAccounts2.size());
        assertEquals(1, savingsAccounts.size());
        assertTrue(businessAccounts.contains(businessAccount1));
        assertTrue(businessAccounts.contains(businessAccount2));
        assertTrue(checkingAccounts.contains(checkingAccount1));
        assertTrue(checkingAccounts.contains(checkingAccount2));
        assertTrue(jointAccounts.contains(jointAccount1));
        assertTrue(jointAccounts2.contains(jointAccount1));
        assertTrue(savingsAccounts.contains(savingsAccount1));
        assertFalse(savingsAccounts.contains(savingsAccount2));
        assertFalse(businessAccounts.contains(checkingAccount1));
        assertTrue(companyMembershipRepository.existsByIdAndClientIdAndStatus(membership.getId(), client2.getId(), MembershipStatus.ACTIVE));
    }

    // BUSINESS ACCOUNT

    @Test
    void testAccessibleClient() {
        Client client = saveClient();
        Company company = saveCompany(client);
        BusinessAccount businessAccount = saveBusinessAccount(company);

        saveCompanyMembershipViewer(company, client);

        boolean isAccessible = businessAccountRepository.existsAccessibleByClient(
                businessAccount.getId(),
                client.getId(),
                MembershipStatus.ACTIVE,
                List.of(CompanyMemberRole.VIEWER, CompanyMemberRole.OPERATOR)
        );

        List<BusinessAccount> accounts = businessAccountRepository.findAccessibleByClient(
                client.getId(),
                MembershipStatus.ACTIVE,
                List.of(CompanyMemberRole.VIEWER, CompanyMemberRole.OPERATOR)
        );
        assertTrue(isAccessible);
        assertNotNull(accounts);
        assertTrue(accounts.contains(businessAccount));
    }

    // AUXILIARY

    private Client buildClient() {
        long n = COUNTERCLIENT.incrementAndGet();
        return new Client("Repo Client " + n, BIRTH_DATE,
                "3000" + n, "repo" + n + "@tbank.test", "fake-hash",
                LocalDate.now(), ClientStatus.ACTIVE);
    }

    private Client saveClient() {
        return clientRepository.saveAndFlush(buildClient());
    }

    private Client saveDeletedClient() {
        Client client = buildClient();
        client.setDeleted(true);
        return clientRepository.saveAndFlush(client);
    }

    private Company buildCompany(Client client) {
        long n = COUNTERCOMPANY.incrementAndGet();
        return new Company(null, "Legal Name Test " + n, "Trade Name Test " + n, client
                , "01" + n, FOUNDATION_DATE, LocalDate.now(), CompanyStatus.ACTIVE);
    }

    private CompanyMembership buildCompanyMembershipViewer(Company company, Client client) {
        return new CompanyMembership(company, client, CompanyMemberRole.VIEWER, MembershipStatus.ACTIVE);
    }

    private CompanyMembership buildCompanyMembershipOperator(Company company, Client client) {
        return new CompanyMembership(company, client, CompanyMemberRole.OPERATOR, MembershipStatus.ACTIVE);
    }

    private Company saveCompany(Client client) {
        Company company = buildCompany(client);
        return companyRepository.save(company);
    }

    private CompanyMembership saveCompanyMembershipViewer(Company company, Client client) {
        CompanyMembership membership = buildCompanyMembershipViewer(company, client);
        return companyMembershipRepository.save(membership);
    }

    private CompanyMembership saveCompanyMembershipOperator(Company company, Client client) {
        CompanyMembership membership = buildCompanyMembershipOperator(company, client);
        return companyMembershipRepository.save(membership);
    }

    private Company saveDeletedCompany(Client client) {
        Company company = buildCompany(client);
        company.setDeleted(true);
        return companyRepository.save(company);
    }

    private CompanyMembership saveRevokedCompanyMembership(Company company, Client client) {
        CompanyMembership membership = buildCompanyMembershipViewer(company, client);
        membership.setStatus(MembershipStatus.REVOKED);
        return companyMembershipRepository.save(membership);
    }

    private String generateUniqueAccountNumber(String prefix) {
        Long number = accountRepository.getNextAccountNumber();
        return prefix + "-" + String.format("%08d", number);
    }

    private BusinessAccount buildBusinessAccount(Company company) {
        return new BusinessAccount(null, generateUniqueAccountNumber("BA"), BigDecimal.valueOf(100.00),
                LocalDate.now(), AccountStatus.ACTIVE, company);
    }

    private CheckingAccount buildCheckingAccount(Client client) {
        return new CheckingAccount(null, generateUniqueAccountNumber("CA"), BigDecimal.valueOf(100.00),
                LocalDate.now(), AccountStatus.ACTIVE, client);
    }

    private JointAccount buildJointAccount(Client owner1, Client owner2) {
        Set<Client> clients = new HashSet<>(List.of(owner1, owner2));
        return new JointAccount(null, generateUniqueAccountNumber("JA"), BigDecimal.valueOf(100.00),
                LocalDate.now(), AccountStatus.ACTIVE, clients);
    }

    private SavingsAccount buildSavingsAccount(Client client) {
        return new SavingsAccount(null, generateUniqueAccountNumber("SA"), BigDecimal.valueOf(100.00),
                LocalDate.now(), AccountStatus.ACTIVE, client);
    }

    private BusinessAccount saveBusinessAccount(Company company) {
        return businessAccountRepository.save(buildBusinessAccount(company));
    }

    private BusinessAccount saveDeletedBusinessAccount(Company company) {
        BusinessAccount account = buildBusinessAccount(company);
        account.setDeleted(true);
        return businessAccountRepository.save(account);
    }

    private CheckingAccount saveCheckingAccount(Client client) {
        return checkingAccountRepository.save(buildCheckingAccount(client));
    }

    private CheckingAccount saveDeletedCheckingAccount(Client client) {
        CheckingAccount account = buildCheckingAccount(client);
        account.setDeleted(true);
        return checkingAccountRepository.save(account);
    }

    private JointAccount saveJointAccount(Client owner1, Client owner2) {
        return jointAccountRepository.save(buildJointAccount(owner1, owner2));
    }

    private JointAccount saveDeletedJointAccount(Client owner1, Client owner2) {
        JointAccount account = buildJointAccount(owner1, owner2);
        account.setDeleted(true);
        return jointAccountRepository.save(account);
    }

    private SavingsAccount saveSavingsAccount(Client client) {
        return savingsAccountRepository.save(buildSavingsAccount(client));
    }

    private SavingsAccount saveDeletedSavingsAccount(Client client) {
        SavingsAccount account = buildSavingsAccount(client);
        account.setDeleted(true);
        return savingsAccountRepository.save(account);
    }

    private InterestRateConfiguration buildInterestRateConfiguration(LocalDate effectiveDate) {
        return new InterestRateConfiguration(
                null,
                new BigDecimal("0.0025"),
                effectiveDate,
                LocalDateTime.now(BANK_ZONE));
    }

    private InterestRateConfiguration saveInterestRateConfiguration(LocalDate effectiveDate) {
        return interestRateConfigurationRepository.save(buildInterestRateConfiguration(effectiveDate));
    }

    private SavingsYield buildSavingsYield(SavingsAccount savingsAccount) {
        return new SavingsYield(
                savingsAccount,
                YearMonth.now(BANK_ZONE),
                new BigDecimal("0.0025"),
                new BigDecimal("100.00"),
                new BigDecimal("0.25"),
                LocalDateTime.now(BANK_ZONE));
    }

    private SavingsYield saveSavingsYield(SavingsAccount savingsAccount) {
        return savingsYieldRepository.save(buildSavingsYield(savingsAccount));
    }
}
