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
 * Represents a transaction that withdraws funds from a bank account.
 */
@Entity
@Getter
@Setter
@Table(name = "withdrawals")
public class Withdrawal extends Transaction {

    /**
     * The account from which the funds are withdrawn.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_account_id", nullable = false)
    private Account sourceAccount;

    /**
     * Default constructor for Withdrawal.
     */
    public Withdrawal() {
        super();
    }

    /**
     * Constructs a Withdrawal with the specified details.
     *
     * @param id            the unique identifier of the withdrawal
     * @param amount        the amount to be withdrawn
     * @param timestamp     the timestamp of the withdrawal
     * @param status        the status of the withdrawal transaction
     * @param sourceAccount the account from which the funds are withdrawn
     */
    public Withdrawal(Long id, BigDecimal amount, LocalDateTime timestamp, TransactionStatus status, Account sourceAccount) {
        super(id, amount, timestamp, status);
        this.sourceAccount = sourceAccount;
    }
}
