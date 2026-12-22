package com.tuon.tbank.entity.transaction;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.entity.transaction.external.ExternalAccount;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a transfer transaction between two accounts.
 */
@Entity
@Getter
@Setter
@Table(name = "transfers")
@Inheritance(strategy = InheritanceType.JOINED)
public class Transfer extends Transaction {

    /**
     * The source account from which the transfer is initiated.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_account_id")
    private Account sourceAccount;

    /**
     * The destination account to which the transfer is directed.
     *
     * <p>This is the account that will receive the transferred funds.</p>
     *
     * <p>It has many-to-one relationship with the Transfer entity.</p>
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_account_id")
    private Account destinationAccount;

    /**
     * The source external account from which the transfer is initiated.
     *
     * <p>This is the external account from which the funds will be debited.</p>
     *
     * <p>It has many-to-one relationship with the Transfer entity.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_external_account_id")
    private ExternalAccount sourceExternalAccount;

    /**
     * The destination external account to which the transfer is directed.
     *
     * <p>This is the external account to which the funds will be credited.</p>
     *
     * <p>It has many-to-one relationship with the Transfer entity.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_external_account_id")
    private ExternalAccount destinationExternalAccount;

    /**
     * Default constructor for Transfer.
     */
    public Transfer(){
        super();
    }

    /**
     * Constructs a Transfer with the specified details.
     *
     * @param id                 the unique identifier of the transfer
     * @param amount             the amount to be transferred
     * @param timestamp          the timestamp of the transfer
     * @param status             the status of the transfer
     * @param sourceAccount      the source account from which the transfer is initiated
     * @param destinationAccount the destination account to which the transfer is directed
     */
    public Transfer(Long id, BigDecimal amount, LocalDateTime timestamp, TransactionStatus status, Account sourceAccount, Account destinationAccount) {
        super(id, amount, timestamp, status);
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
    }
}
