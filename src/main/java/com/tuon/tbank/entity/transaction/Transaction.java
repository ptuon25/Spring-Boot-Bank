package com.tuon.tbank.entity.transaction;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tuon.tbank.entity.audit.AuditRecord;
import com.tuon.tbank.entity.transaction.reversalTransaction.TransactionReversal;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a transaction in the banking system.
 *
 * <p>A transaction can be of various types, such as deposit, withdrawal, or transfer. This class serves as a base class for specific transaction types.</p>
 */
@Entity
@Getter
@Setter
@Table(name = "transactions")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Transaction {

    /**
     * The unique identifier of the transaction.
     */
    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The amount of money involved in the transaction.
     *
     * <p>This field represents the monetary value of the transaction.</p>
     */
    @Setter(AccessLevel.NONE)
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    /**
     * The date and time when the transaction occurred.
     *
     * <p>This field is formatted as a string in the ISO 8601 format.</p>
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT")
    private LocalDateTime timestamp;

    /**
     * The current status of the transaction.
     *
     * <p>This field indicates whether the transaction is pending, completed, or failed.</p>
     */
    @Setter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    /**
     * The set of reversals associated with this transaction.
     *
     * <p>This field represents the relationship between a transaction and its reversals.</p>
     */
    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "originalTransaction")
    private Set<TransactionReversal> originalTransactionReversals = new HashSet<>();

    /**
     * The set of reversals that this transaction is associated with.
     *
     * <p>This field represents the relationship between a transaction and the reversals that reference it.</p>
     */
    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "reversalTransaction")
    private Set<TransactionReversal> reversalTransactionReversals = new HashSet<>();

    /**
     * The set of audit records associated with this transaction.
     *
     * <p>This field represents the relationship between a transaction and its audit records.</p>
     */
    @Setter(AccessLevel.NONE)
    @JsonIgnore
    @OneToMany(mappedBy = "transaction")
    private Set<AuditRecord> auditRecords = new HashSet<>();

    /**
     * The maximum length of the failure reason.
     */
    public static final int MAX_FAILURE_REASON_LENGTH = 255;

    /**
     * The reason for the transaction failure, if applicable.
     *
     * <p>This field is only populated when the transaction has failed.</p>
     */
    @Setter(AccessLevel.NONE)
    @Column(length = MAX_FAILURE_REASON_LENGTH)
    private String failureReason;

    /**
     * Default constructor for JPA.
     */
    public Transaction(){}

    /**
     * Creates a new transaction with the specified parameters.
     *
     * @param id        the unique identifier of the transaction
     * @param amount    the amount of money involved in the transaction
     * @param timestamp the date and time when the transaction occurred
     * @param status    the current status of the transaction
     */
    public Transaction(Long id, BigDecimal amount, LocalDateTime timestamp, TransactionStatus status) {
        this.id = id;
        this.amount = amount;
        this.timestamp = timestamp;
        this.status = status;
    }

    /**
     * Marks the transaction as completed.
     *
     * @throws IllegalStateException if the transaction is not in a PENDING state
     */
    public void markAsCompleted() {
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING transaction can be completed");
        }
        this.status = TransactionStatus.COMPLETED;
    }

    /**
     * Marks the transaction as failed with the specified reason.
     *
     * @param reason the reason for the transaction failure
     * @throws IllegalArgumentException if the reason is null or blank
     * @throws IllegalStateException    if the transaction is not in a PENDING state
     */
    public void markAsFailed(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Failure reason cannot be null or blank");
        }
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING transaction can fail");
        }
        this.status = TransactionStatus.FAILED;
        this.failureReason = reason.length() > MAX_FAILURE_REASON_LENGTH
                ? reason.substring(0, MAX_FAILURE_REASON_LENGTH)
                : reason;
    }

    /**
     * Marks the transaction as canceled with the specified reason.
     *
     * @param reason the reason for the transaction cancellation
     * @throws IllegalArgumentException if the reason is null or blank
     * @throws IllegalStateException    if the transaction is not in a PENDING state
     */
    public void markAsCanceled(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Cancellation reason cannot be null or blank");
        }
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING transaction can be canceled");
        }
        this.status = TransactionStatus.CANCELED;
        this.failureReason = reason.length() > MAX_FAILURE_REASON_LENGTH
                ? reason.substring(0, MAX_FAILURE_REASON_LENGTH)
                : reason;
    }

    /**
     * Marks the transaction as reversed with the specified reason.
     *
     * @param reason the reason for the transaction reversal
     * @throws IllegalArgumentException if the reason is null or blank
     * @throws IllegalStateException    if the transaction is not in a COMPLETED state
     */
    public void markAsReversed(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Reversal reason cannot be null or blank");
        }
        if (status != TransactionStatus.COMPLETED) {
            throw new IllegalStateException("Only a COMPLETED transaction can be reversed");
        }
        this.status = TransactionStatus.REVERSED;
        this.failureReason = reason.length() > MAX_FAILURE_REASON_LENGTH
                ? reason.substring(0, MAX_FAILURE_REASON_LENGTH)
                : reason;
    }

    /**
     * Marks the transaction as pending.
     *
     * @throws IllegalStateException if the transaction is not in a COMPLETED or FAILED state
     */
    public void markAsPending() {
        if (status != TransactionStatus.COMPLETED && status != TransactionStatus.FAILED) {
            throw new IllegalStateException("Only a COMPLETED or FAILED transaction can be marked as PENDING");
        }
        this.status = TransactionStatus.PENDING;
    }

    /**
     * Checks if this transaction is equal to another object.
     *
     * <p>Two transactions are considered equal if they have the same unique identifier.</p>
     *
     * @param o the object to compare with
     * @return true if the transactions are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    /**
     * Returns the hash code of the transaction based on its unique identifier.
     *
     * @return the hash code of the transaction
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
