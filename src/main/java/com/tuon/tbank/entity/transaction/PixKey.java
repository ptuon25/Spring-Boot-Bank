package com.tuon.tbank.entity.transaction;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.company.Company;
import com.tuon.tbank.entity.person.Client;
import com.tuon.tbank.enums.transaction.PixKeyType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Represents a registered Pix key associated with either a client or a company.
 *
 * <p>This entity stores the type and value of the Pix key, its owner (client or company),
 * the destination account for transfers, and the creation timestamp.</p>
 */
@Entity
@Getter
@Table(name = "pix_keys", uniqueConstraints = {
        @UniqueConstraint(name = "uk_pix_key_value", columnNames = "key_value"),
        @UniqueConstraint(name = "uk_pix_key_client_type", columnNames = {"client_owner_id", "key_type"}),
        @UniqueConstraint(name = "uk_pix_key_company_type", columnNames = {"company_owner_id", "key_type"})
})
public class PixKey {

    /**
     * The unique identifier for this Pix key.
     *
     * <p>This ID is generated automatically and should not be modified after creation.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    /**
     * The type of this Pix key (e.g., CPF, CNPJ, EMAIL, PHONE, LEGAL_NAME, RANDOM).
     *
     * <p>This field is mandatory and cannot be null.</p>
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "key_type", nullable = false, length = 20)
    private PixKeyType type;

    /**
     * The value of this Pix key (e.g., the actual CPF number, email address, phone number, etc.).
     *
     * <p>This field is mandatory, must be unique across all Pix keys, and cannot be null.</p>
     */
    @NotBlank
    @Size(max = 255)
    @Column(name = "key_value", nullable = false, length = 255)
    private String keyValue;

    /**
     * The timestamp when this Pix key was created.
     *
     * <p>This field is mandatory and cannot be null. It should be set at the time of creation
     * and should not be modified afterward.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_owner_id")
    @JsonIgnore
    private Client clientOwner;

    /**
     * The company that owns this Pix key, if applicable.
     *
     * <p>This field is optional and should be null if the Pix key is owned by a client.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_owner_id")
    @JsonIgnore
    private Company companyOwner;

    /**
     * The destination account associated with this Pix key.
     *
     * <p>This field is mandatory and cannot be null. It represents the account to which
     * transfers using this Pix key will be directed.</p>
     */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_account_id", nullable = false)
    @JsonIgnore
    private Account destinationAccount;

    /**
     * The timestamp when this Pix key was created.
     *
     * <p>This field is mandatory and cannot be null. It should be set at the time of creation
     * and should not be modified afterward.</p>
     */
    @NotNull
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Protected no-argument constructor for JPA.
     *
     * <p>This constructor is required by JPA and should not be used directly. Use the
     * parameterized constructor to create instances of PixKey.</p>
     */
    protected PixKey() {
    }

    /**
     * Constructs a new PixKey with the specified parameters.
     *
     * @param type               the type of the Pix key
     * @param keyValue           the value of the Pix key
     * @param clientOwner        the client that owns this Pix key (null if owned by a company)
     * @param companyOwner       the company that owns this Pix key (null if owned by a client)
     * @param destinationAccount the destination account associated with this Pix key
     * @param createdAt          the timestamp when this Pix key was created
     * @throws IllegalArgumentException if both clientOwner and companyOwner are null or both are non-null
     */
    public PixKey(PixKeyType type, String keyValue, Client clientOwner, Company companyOwner,
                  Account destinationAccount, LocalDateTime createdAt) {
        if ((clientOwner == null) == (companyOwner == null)) {
            throw new IllegalArgumentException("A Pix key must have exactly one client or company owner.");
        }
        this.type = type;
        this.keyValue = keyValue;
        this.clientOwner = clientOwner;
        this.companyOwner = companyOwner;
        this.destinationAccount = destinationAccount;
        this.createdAt = createdAt;
    }
}
