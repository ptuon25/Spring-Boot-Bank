package com.tuon.tbank.controller;

import com.jayway.jsonpath.JsonPath;
import com.tuon.tbank.enums.company.CompanyMemberRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AccountControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerAccountReturnsCreated() throws Exception {
        TestClient client1 = createPartner();
        TestClient client2 = createPartner();
        TestCompany company = createCompany(client1);


        MvcResult result1 = mockMvc.perform(post("/accounts/business-accounts")
                        .header("Authorization", bearer(clientToken(client1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBusinessAccountJSON(company.id())))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult result2 = mockMvc.perform(post("/accounts/checking-accounts")
                        .header("Authorization", bearer(clientToken(client1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationCheckingAccountJSON(client1.id())))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult result3 = mockMvc.perform(post("/accounts/joint-accounts")
                        .header("Authorization", bearer(clientToken(client1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJointAccountJSON(client1.id(), client2.id())))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult result4 = mockMvc.perform(post("/accounts/savings-accounts")
                        .header("Authorization", bearer(clientToken(client1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationSavingsAccountJSON(client1.id())))
                .andExpect(status().isCreated())
                .andReturn();

        Long id1 = extractId(result1.getResponse().getContentAsString());
        Long id2 = extractId(result2.getResponse().getContentAsString());
        Long id3 = extractId(result3.getResponse().getContentAsString());
        Long id4 = extractId(result4.getResponse().getContentAsString());

        assertTrue(result1.getResponse().getHeader("Location").endsWith("/accounts/business-accounts/" + id1));
        assertTrue(result2.getResponse().getHeader("Location").endsWith("/accounts/checking-accounts/" + id2));
        assertTrue(result3.getResponse().getHeader("Location").endsWith("/accounts/joint-accounts/" + id3));
        assertTrue(result4.getResponse().getHeader("Location").endsWith("/accounts/savings-accounts/" + id4));
    }

    @Test
    void registerAccountRejectsInvalidRequest() throws Exception {
        TestClient client1 = createPartner();

        MvcResult result1 = mockMvc.perform(post("/accounts/business-accounts")
                        .header("Authorization", bearer(clientToken(client1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBusinessAccountJSON(9999L)))
                .andExpect(status().isForbidden())
                .andReturn();

        MvcResult result2 = mockMvc.perform(post("/accounts/checking-accounts")
                        .header("Authorization", bearer(clientToken(client1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationCheckingAccountJSON(9999L)))
                .andExpect(status().isForbidden())
                .andReturn();

        MvcResult result3 = mockMvc.perform(post("/accounts/joint-accounts")
                        .header("Authorization", bearer(clientToken(client1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJointAccountJSON(9999L, 9998L)))
                .andExpect(status().isForbidden())
                .andReturn();

        MvcResult result4 = mockMvc.perform(post("/accounts/savings-accounts")
                        .header("Authorization", bearer(clientToken(client1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationSavingsAccountJSON(9999L)))
                .andExpect(status().isForbidden())
                .andReturn();

        assertNull(result1.getResponse().getHeader("Location"));
        assertNull(result2.getResponse().getHeader("Location"));
        assertNull(result3.getResponse().getHeader("Location"));
        assertNull(result4.getResponse().getHeader("Location"));
    }

    @Test
    void registerAccountRejectsUnauthorizedForAssociates() throws Exception {
        TestClient client1 = createPartner();
        TestClient client2 = createPartner();
        TestCompany company = createCompany(client1);


        mockMvc.perform(post("/accounts/business-accounts")
                        .header("Authorization", bearer(associateToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBusinessAccountJSON(company.id())))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/accounts/checking-accounts")
                        .header("Authorization", bearer(associateToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationCheckingAccountJSON(client1.id())))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/accounts/joint-accounts")
                        .header("Authorization", bearer(associateToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJointAccountJSON(client1.id(), client2.id())))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/accounts/savings-accounts")
                        .header("Authorization", bearer(associateToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationSavingsAccountJSON(client1.id())))
                .andExpect(status().isForbidden());
    }

    @Test
    void registerAccountRejectsUnauthenticated() throws Exception {
        TestClient client1 = createPartner();
        TestClient client2 = createPartner();
        TestCompany company = createCompany(client1);

        mockMvc.perform(post("/accounts/business-accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBusinessAccountJSON(company.id())))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/accounts/checking-accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationCheckingAccountJSON(client1.id())))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/accounts/joint-accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJointAccountJSON(client1.id(), client2.id())))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/accounts/savings-accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationSavingsAccountJSON(client1.id())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void searchAccountEndpointsReturnsOk() throws Exception {
        TestClient client1 = createPartner();
        TestCompany company = createCompany(client1);
        TestAccount businessAccount = createBusinessAccount(company, client1);
        TestAccount checkingAccount = createCheckingAccount(client1);
        TestAccount savingsAccount = createSavingsAccount(client1);

        String token = managerToken();

        mockMvc.perform(get("/accounts/business-accounts/search/client/" + client1.id())
                        .param("status", "ACTIVE")
                        .param("roles", "ADMIN")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/business-accounts/" + businessAccount.id()).header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/checking-accounts/" + checkingAccount.id()).header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/savings-accounts/" + savingsAccount.id()).header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/business-accounts/search/company/" + company.id()).header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/checking-accounts/search/number")
                        .param("accountNumber", checkingAccount.accountNumber())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/savings-accounts/search/owner/" + client1.id()).header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/accounts/checking-accounts/" + checkingAccount.id())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/accounts/search/deleted/account-number")
                        .param("accountNumber", checkingAccount.accountNumber())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
    }

    @Test
    void getAccountBalanceCanBeSeenOnlyByClient() throws Exception {
        TestClient client1 = createPartner();
        TestClient client2 = createPartner();
        TestCompany company = createCompany(client1);

        TestAccount businessAccount = createBusinessAccount(company, client1);
        TestAccount checkingAccount = createCheckingAccount(client1);
        TestAccount savingsAccount = createSavingsAccount(client1);
        TestAccount jointAccount = createJointAccount(client1, client2);

        String token = clientToken(client1);

        mockMvc.perform(get("/accounts/business-accounts/" + businessAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/checking-accounts/" + checkingAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/savings-accounts/" + savingsAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/accounts/joint-accounts/" + jointAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());

        token = managerToken();

        mockMvc.perform(get("/accounts/business-accounts/" + businessAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/checking-accounts/" + checkingAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/savings-accounts/" + savingsAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/joint-accounts/" + jointAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());

        token = associateToken();

        mockMvc.perform(get("/accounts/business-accounts/" + businessAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/checking-accounts/" + checkingAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/savings-accounts/" + savingsAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/joint-accounts/" + jointAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());

        token = adminToken();

        mockMvc.perform(get("/accounts/business-accounts/" + businessAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/checking-accounts/" + checkingAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/savings-accounts/" + savingsAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/accounts/joint-accounts/" + jointAccount.id() + "/balance")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateAccountOwnerReturnsUpdatedProfile() throws Exception {
        TestClient originalClient = createPartner();
        TestClient newClient = createPartner();
        TestAccount checkingAccount = createCheckingAccount(originalClient);

        mockMvc.perform(put("/accounts/checking-accounts/" + checkingAccount.id() + "/owner/" + newClient.id())
                        .header("Authorization", bearer(adminToken())))
                .andExpect(status().isOk());
    }

    @Test
    void deletedAccountReturnsNoContent() throws Exception {
        TestClient client = createPartner();
        TestAccount checkingAccount = createCheckingAccount(client);

        mockMvc.perform(delete("/accounts/checking-accounts/" + checkingAccount.id())
                        .header("Authorization", bearer(adminToken())))
                .andExpect(status().isNoContent());
    }

    @Test
    void revokedMemberCannotSeeBusinessAccount() throws Exception {
        TestClient partner = createPartner();
        TestCompany company = createCompany(partner);
        TestClient member = createMember();
        TestMembership membership = createMembership(company, member, CompanyMemberRole.OPERATOR);
        TestAccount businessAccount = createBusinessAccount(company, partner);

        mockMvc.perform(patch("/companies/" + company.id() + "/members/" + membership.id() + "/revoke")
                        .header("Authorization", bearer(managerToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.membershipId").value(membership.id()))
                .andExpect(jsonPath("$.clientId").value(member.id()))
                .andExpect(jsonPath("$.status").value("REVOKED"));

        mockMvc.perform(get("/accounts/business-accounts/search/client/" + member.id())
                        .header("Authorization", bearer(clientToken(member))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/accounts/business-accounts/" + businessAccount.id())
                        .header("Authorization", bearer(clientToken(member))))
                .andExpect(status().isForbidden());
    }

    // AUXILIARY

    /**
     * Returns a JSON string for registering a business account with the given company ID.
     *
     * @param companyId The ID of the company for which the business account is being registered.
     * @return A JSON string representing the registration request for a business account.
     */
    private String registrationBusinessAccountJSON(Long companyId) {
        return """
                {"companyId": %d}
                """.formatted(companyId);
    }

    /**
     * Returns a JSON string for registering a savings account with the given owner ID.
     *
     * @param ownerId The ID of the client who will own the savings account.
     * @return A JSON string representing the registration request for a savings account.
     */
    private String registrationSavingsAccountJSON(Long ownerId) {
        return """
                {"ownerId": %d}
                """.formatted(ownerId);
    }

    /**
     * Returns a JSON string for registering a checking account with the given owner ID.
     *
     * @param ownerId The ID of the client who will own the checking account.
     * @return A JSON string representing the registration request for a checking account.
     */
    private String registrationCheckingAccountJSON(Long ownerId) {
        return """
                {"ownerId": %d}
                """.formatted(ownerId);
    }

    /**
     * Returns a JSON string for registering a joint account with the given owner IDs.
     *
     * @param ownerId1 The ID of the first client who will own the joint account.
     * @param ownerId2 The ID of the second client who will own the joint account.
     * @return A JSON string representing the registration request for a joint account.
     */
    private String registrationJointAccountJSON(Long ownerId1, Long ownerId2) {
        return """
                {"owner1Id": %d, "owner2Id": %d}
                """.formatted(ownerId1, ownerId2);
    }

    /**
     * A simple record to represent a test client with an ID, email, and password.
     */
    private record TestClient(Long id, String email, String password) {
    }

    /**
     * A simple record to represent a test account with an ID and account number.
     */
    private record TestAccount(Long id, String accountNumber) {
    }

    /**
     * A simple record to represent a test membership with an ID, company ID, client ID, and role.
     */
    private record TestMembership(Long id, Long companyId, Long clientId, CompanyMemberRole role) {
    }

    /**
     * A simple record to represent a test company with an ID, legal name, trade name, registration number, and partner ID.
     */
    private record TestCompany(Long id, String legalName, String tradeName,
                               String registrationNumber, Long partnerId) {
    }

    /**
     * A counter to generate unique values for test data.
     */
    private static final AtomicLong COUNTER = new AtomicLong(1000);

    /**
     * Generates a unique legal name for a test company.
     *
     * @return A unique legal name string.
     */
    private static String uniqueLegalName() {
        return "Ctrl Legal Name " + COUNTER.incrementAndGet();
    }

    /**
     * Generates a unique trade name for a test company.
     *
     * @return A unique trade name string.
     */
    private static String uniqueTradeName() {
        return "Ctrl Trade Name " + COUNTER.incrementAndGet();
    }

    /**
     * Generates a unique registration number for a test company.
     *
     * @return A unique registration number string.
     */
    private static String uniqueRegistrationNumber() {
        return "COMP" + String.format("%08d", COUNTER.incrementAndGet()) + "00";
    }

    /**
     * Creates a test partner client by sending a POST request to the /clients endpoint.
     *
     * @return A TestClient object representing the created partner client.
     * @throws Exception If an error occurs during the request.
     */
    private TestClient createPartner() throws Exception {
        String email = "partner" + COUNTER.incrementAndGet() + "@tbank.test";
        String password = "a-strong-password-1";
        MvcResult result = mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Company Partner","birthDate":"1990-01-01","document":"%s","email":"%s","password":"%s"}
                                """.formatted("4000" + COUNTER.incrementAndGet(), email, password)))
                .andExpect(status().isCreated())
                .andReturn();
        return new TestClient(extractId(result.getResponse().getContentAsString()), email, password);
    }

    /**
     * Sends a POST request to register a company with the given JSON payload and partner client.
     *
     * @param json    The JSON payload for the company registration.
     * @param partner The TestClient representing the partner client.
     * @return A ResultActions object representing the result of the request.
     * @throws Exception If an error occurs during the request.
     */
    private ResultActions postRegistration(String json, TestClient partner) throws Exception {
        return mockMvc.perform(post("/companies")
                .header("Authorization", bearer(login(partner.email(), partner.password())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    /**
     * Creates a test company by sending a POST request to the /companies endpoint with the given partner client.
     *
     * @param partner The TestClient representing the partner client.
     * @return A TestCompany object representing the created company.
     * @throws Exception If an error occurs during the request.
     */
    private TestCompany createCompany(TestClient partner) throws Exception {
        String legalName = uniqueLegalName();
        String tradeName = uniqueTradeName();
        String registrationNumber = uniqueRegistrationNumber();
        MvcResult result = postRegistration(registrationCompanyJson(
                legalName, tradeName, registrationNumber, partner.id(), "2023-01-01"), partner)
                .andExpect(status().isCreated())
                .andReturn();
        return new TestCompany(extractId(result.getResponse().getContentAsString()),
                legalName, tradeName, registrationNumber, partner.id());
    }

    /**
     * Creates a test business account for the given company and partner client by sending a POST request to the /accounts/business-accounts endpoint.
     *
     * @param company The TestCompany representing the company for which the business account is being created.
     * @param partner The TestClient representing the partner client.
     * @return A TestAccount object representing the created business account.
     * @throws Exception If an error occurs during the request.
     */
    private TestAccount createBusinessAccount(TestCompany company, TestClient partner) throws Exception {
        MvcResult result = mockMvc.perform(post("/accounts/business-accounts")
                        .header("Authorization", bearer(clientToken(partner)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBusinessAccountJSON(company.id())))
                .andExpect(status().isCreated())
                .andReturn();
        return extractAccount(result.getResponse().getContentAsString());
    }

    /**
     * Creates a test checking account for the given owner client by sending a POST request to the /accounts/checking-accounts endpoint.
     *
     * @param owner The TestClient representing the owner of the checking account.
     * @return A TestAccount object representing the created checking account.
     * @throws Exception If an error occurs during the request.
     */
    private TestAccount createCheckingAccount(TestClient owner) throws Exception {
        MvcResult result = mockMvc.perform(post("/accounts/checking-accounts")
                        .header("Authorization", bearer(clientToken(owner)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationCheckingAccountJSON(owner.id())))
                .andExpect(status().isCreated())
                .andReturn();
        return extractAccount(result.getResponse().getContentAsString());
    }

    /**
     * Creates a test savings account for the given owner client by sending a POST request to the /accounts/savings-accounts endpoint.
     *
     * @param owner The TestClient representing the owner of the savings account.
     * @return A TestAccount object representing the created savings account.
     * @throws Exception If an error occurs during the request.
     */
    private TestAccount createSavingsAccount(TestClient owner) throws Exception {
        MvcResult result = mockMvc.perform(post("/accounts/savings-accounts")
                        .header("Authorization", bearer(clientToken(owner)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationSavingsAccountJSON(owner.id())))
                .andExpect(status().isCreated())
                .andReturn();
        return extractAccount(result.getResponse().getContentAsString());
    }

    /**
     * Creates a test joint account for the given owner clients by sending a POST request to the /accounts/joint-accounts endpoint.
     *
     * @param owner1 The TestClient representing the first owner of the joint account.
     * @param owner2 The TestClient representing the second owner of the joint account.
     * @return A TestAccount object representing the created joint account.
     * @throws Exception If an error occurs during the request.
     */
    private TestAccount createJointAccount(TestClient owner1, TestClient owner2) throws Exception {
        MvcResult result = mockMvc.perform(post("/accounts/joint-accounts")
                        .header("Authorization", bearer(clientToken(owner1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJointAccountJSON(owner1.id(), owner2.id())))
                .andExpect(status().isCreated())
                .andReturn();
        return extractAccount(result.getResponse().getContentAsString());
    }

    /**
     * Generates a JSON string for registering a company with the provided details.
     *
     * @param legalName          The legal name of the company.
     * @param tradeName          The trade name of the company.
     * @param registrationNumber The registration number of the company.
     * @param partnerId          The ID of the partner client associated with the company.
     * @param foundationDate     The foundation date of the company in "YYYY-MM-DD" format.
     * @return A JSON string representing the registration request for a company.
     */
    private String registrationCompanyJson(String legalName, String tradeName, String registrationNumber,
                                           Long partnerId, String foundationDate) {
        return """
                {"legalName":"%s","tradeName":"%s","registrationNumber":"%s","partnerId":%d,"foundationDate":"%s"}
                """.formatted(legalName, tradeName, registrationNumber, partnerId, foundationDate);
    }

    /**
     * Creates a test member client by sending a POST request to the /clients endpoint.
     *
     * @return A TestClient object representing the created member client.
     * @throws Exception If an error occurs during the request.
     */
    private TestClient createMember() throws Exception {
        String email = "member" + COUNTER.incrementAndGet() + "@tbank.test";
        String password = "a-strong-password-2";
        MvcResult result = mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Company Member","birthDate":"1995-01-01","document":"%s","email":"%s","password":"%s"}
                                """.formatted("5000" + COUNTER.incrementAndGet(), email, password)))
                .andExpect(status().isCreated())
                .andReturn();
        return new TestClient(extractId(result.getResponse().getContentAsString()), email, password);
    }

    /**
     * Creates a test membership for the given company and member client with the specified role by sending a POST request to the /companies/{companyId}/members endpoint.
     *
     * @param company The TestCompany representing the company for which the membership is being created.
     * @param member  The TestClient representing the member client to be added to the company.
     * @param role    The CompanyMemberRole representing the role of the member in the company.
     * @return A TestMembership object representing the created membership.
     * @throws Exception If an error occurs during the request.
     */
    private TestMembership createMembership(TestCompany company, TestClient member, CompanyMemberRole role) throws Exception {
        MvcResult result = mockMvc.perform(post("/companies/" + company.id() + "/members")
                        .header("Authorization", bearer(managerToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(membershipJson(member.id(), role)))
                .andExpect(status().isCreated())
                .andReturn();
        Long membershipId = extractMembershipId(result.getResponse().getContentAsString());
        return new TestMembership(membershipId, company.id(), member.id(), role);
    }

    /**
     * Generates a JSON string for creating a membership with the provided client ID and role.
     *
     * @param clientId The ID of the client to be added as a member.
     * @param role     The CompanyMemberRole representing the role of the member in the company.
     * @return A JSON string representing the membership creation request.
     */
    private String membershipJson(Long clientId, CompanyMemberRole role) {
        return """
                {"clientId":%d,"role":"%s"}
                """.formatted(clientId, role);
    }

    /**
     * Generates a JSON string for checking the status of an account with the provided account number.
     *
     * @param accountNumber The account number for which to check the status.
     * @return A JSON string representing the account status request.
     */
    private String accountStatusJSON(String accountNumber) {
        return """
                {"accountNumber":"%s"}
                """.formatted(accountNumber);
    }

    /**
     * Logs in a user with the provided email and password by sending a POST request to the /auth/login endpoint.
     *
     * @param email    The email of the user to log in.
     * @param password The password of the user to log in.
     * @return The access token received upon successful login.
     * @throws Exception If an error occurs during the request.
     */
    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        return extractAccessToken(result.getResponse().getContentAsString());
    }

    /**
     * Logs in as a manager and returns the access token.
     *
     * @return The access token for the manager.
     * @throws Exception If an error occurs during the login process.
     */
    private String managerToken() throws Exception {
        return login("alice_johnson@tbank.com", "manager-test-password");
    }

    /**
     * Logs in as an admin and returns the access token.
     *
     * @return The access token for the admin.
     * @throws Exception If an error occurs during the login process.
     */
    private String adminToken() throws Exception {
        return login("admin@tbank.test", "admin-test-password");
    }

    /**
     * Logs in as an associate and returns the access token.
     *
     * @return The access token for the associate.
     * @throws Exception If an error occurs during the login process.
     */
    private String associateToken() throws Exception {
        return login("bob_williams@tbank.com", "associate-test-password");
    }

    /**
     * Logs in as a client and returns the access token.
     *
     * @param client The TestClient representing the client to log in.
     * @return The access token for the client.
     * @throws Exception If an error occurs during the login process.
     */
    private String clientToken(TestClient client) throws Exception {
        return login(client.email(), client.password());
    }

    /**
     * Generates a Bearer token string for the given access token.
     *
     * @param token The access token to be used in the Bearer authentication header.
     * @return A string in the format "Bearer {token}".
     */
    private String bearer(String token) {
        return "Bearer " + token;
    }

    /**
     * Extracts the access token from the given response body.
     *
     * @param body The response body containing the access token in JSON format.
     * @return The extracted access token as a string.
     * @throws AssertionError If the access token is not found in the response body.
     */
    private String extractAccessToken(String body) {
        Matcher matcher = Pattern.compile("\"accessToken\":\"([^\"]+)\"").matcher(body);
        if (!matcher.find()) {
            throw new AssertionError("Login response did not include an access token");
        }
        return matcher.group(1);
    }

    /**
     * Extracts the ID from the given response body.
     *
     * @param body The response body containing the ID in JSON format.
     * @return The extracted ID as a Long.
     * @throws AssertionError If the ID is not found in the response body.
     */
    private Long extractId(String body) {
        Matcher matcher = Pattern.compile("\"id\":(\\d+)").matcher(body);
        if (!matcher.find()) {
            throw new AssertionError("Response did not include an id");
        }
        return Long.valueOf(matcher.group(1));
    }

    /**
     * Extracts the membership ID from the given response body.
     *
     * @param body The response body containing the membership ID in JSON format.
     * @return The extracted membership ID as a Long.
     * @throws AssertionError If the membership ID is not found in the response body.
     */
    private Long extractMembershipId(String body) {
        Matcher matcher = Pattern.compile("\"membershipId\":(\\d+)").matcher(body);
        if (!matcher.find()) {
            throw new AssertionError("Response did not include a membershipId");
        }
        return Long.valueOf(matcher.group(1));
    }

    /**
     * Extracts the account number from the given response body and returns a TestAccount object.
     *
     * @param body The response body containing the account number in JSON format.
     * @return A TestAccount object with the extracted ID and account number.
     * @throws AssertionError If the account number is not found in the response body.
     */
    private TestAccount extractAccount(String body) {
        Matcher matcher = Pattern.compile("\"accountNumber\":\"([^\"]+)\"").matcher(body);
        if (!matcher.find()) {
            throw new AssertionError("Account response did not include an account number");
        }
        return new TestAccount(extractId(body), matcher.group(1));
    }
}
