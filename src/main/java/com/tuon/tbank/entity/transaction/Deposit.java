package com.tuon.tbank.entity.transaction;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a deposit transaction in the banking system.
 *
 * <p>A deposit transaction is used to add funds to a bank account.</p>
 *
 * <p>It's implemented as a subclass of the abstract Transaction class.</p>
 */
@Entity
@Getter
@Setter
@Table(name = "deposits")
public class Deposit extends Transaction {

    /**
     * The account to which the deposit is made.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_account_id", nullable = false)
    private Account destinationAccount;

    /**
     * Default constructor for JPA.
     */
    public Deposit(){
        super();
    }

    /**
     * Creates a new deposit transaction with the specified parameters.
     *
     * @param id                 the unique identifier of the transaction
     * @param amount             the amount of money being deposited
     * @param timestamp          the date and time when the transaction occurred
     * @param status             the current status of the transaction
     * @param destinationAccount the account to which the deposit is made
     */
    public Deposit(Long id, BigDecimal amount, LocalDateTime timestamp, TransactionStatus status, Account destinationAccount) {
        super(id, amount, timestamp, status);
        this.destinationAccount = destinationAccount;
    }
}
