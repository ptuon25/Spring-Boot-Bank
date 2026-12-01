package com.tuon.tbank.entity.account;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tuon.tbank.entity.person.Client;
import com.tuon.tbank.enums.account.AccountStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a savings account in the banking system.
 * Inherits from the Account class and adds specific attributes for savings accounts.
 */
@Entity
@Table(name = "savings_accounts")
@Getter
@Setter
public class SavingsAccount extends Account {

    /**
     * The client who owns this savings account.
     * This is a many-to-one relationship, as a client can have multiple savings accounts.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Client owner;

    /**
     * Default constructor for JPA.
     * Initializes a new instance of the SavingsAccount class.
     */
    public SavingsAccount() {
        super();
    }

    /**
     * Constructs a new SavingsAccount with the specified details.
     *
     * @param id            the unique identifier of the account
     * @param accountNumber the account number
     * @param balance       the current balance of the account
     * @param openingDate   the date when the account was opened
     * @param status        the current status of the account (e.g., ACTIVE, CLOSED)
     * @param owner         the client who owns this savings account
     */
    public SavingsAccount(Long id, String accountNumber, BigDecimal balance, LocalDate openingDate, AccountStatus status, Client owner) {
        super(id, accountNumber, balance, openingDate, status);
        this.owner = owner;
    }

    /**
     * Applies the monthly yield to the savings account based on the provided monthly rate.
     *
     * @param monthlyRate the monthly interest rate to apply
     * @return the amount of yield applied to the account
     * @throws IllegalArgumentException if the monthly rate is null or less than or equal to zero
     */
    public BigDecimal applyYield(BigDecimal monthlyRate) {
        if (monthlyRate == null || monthlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monthly rate must be greater than zero.");
        }
        BigDecimal amount = getBalance().multiply(monthlyRate).setScale(2, RoundingMode.HALF_EVEN);
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            credit(amount);
        }
        return amount;
    }
}
