package com.tuon.tbank.entity.transaction.reversalTransaction;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tuon.tbank.entity.person.Employee;
import com.tuon.tbank.entity.person.Person;
import com.tuon.tbank.entity.transaction.Transaction;
import com.tuon.tbank.enums.transaction.ReversalReason;
import com.tuon.tbank.enums.transaction.ReversalStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * Represents a transaction reversal request in the banking system.
 *
 * <p>This entity contains information about the original transaction, the reversal transaction,
 * the person who requested the reversal, the employee who reviewed it, the status of the request,
 * and the reason for the reversal.</p>
 */
@Entity
@Getter
@Table(name = "transaction_reversals")
public class TransactionReversal {

    /**
     * The unique identifier for the transaction reversal request.
     */
    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The original transaction that is being reversed.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "original_transaction_id", nullable = false)
    private Transaction originalTransaction;

    /**
     * The transaction that represents the reversal of the original transaction.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversal_transaction_id")
    private Transaction reversalTransaction;

    /**
     * The person who requested the transaction reversal.
     */
    @NotNull
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by_id", nullable = false)
    private Person requestedBy;

    /**
     * The employee who reviewed the transaction reversal request.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private Employee reviewedBy;

    /**
     * The status of the transaction reversal request.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReversalStatus status;

    /**
     * The reason for requesting the transaction reversal.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false)
    private ReversalReason reason;

    /**
     * The details of the failure reason for the transaction reversal request, if applicable.
     */
    @Size(max = 255)
    @Column(length = 255)
    private String failureDetails;

    /**
     * Default constructor for JPA.
     */
    public TransactionReversal() {
    }

    /**
     * Constructs a new TransactionReversal with the specified details.
     *
     * @param id                  the unique identifier for the transaction reversal request
     * @param originalTransaction the original transaction that is being reversed
     * @param reversalTransaction the transaction that represents the reversal of the original transaction
     * @param requestedBy         the person who requested the transaction reversal
     * @param reviewedBy          the employee who reviewed the transaction reversal request
     * @param status              the status of the transaction reversal request
     * @param reason              the reason for requesting the transaction reversal
     */
    public TransactionReversal(Long id, Transaction originalTransaction, Transaction reversalTransaction, Person requestedBy, Employee reviewedBy, ReversalStatus status, ReversalReason reason) {
        this.id = id;
        this.originalTransaction = originalTransaction;
        this.reversalTransaction = reversalTransaction;
        this.requestedBy = requestedBy;
        this.reviewedBy = reviewedBy;
        this.status = status;
        this.reason = reason;
    }

    /**
     * Approves the transaction reversal request and sets the reviewer.
     *
     * @param reviewer the employee who approves the request
     */
    public void approve(Employee reviewer, Transaction reversalTransaction) {
        requirePending();
        this.reviewedBy = Objects.requireNonNull(reviewer, "Reviewer must not be null.");
        this.reversalTransaction = Objects.requireNonNull(reversalTransaction, "Reversal transaction must not be null.");
        this.status = ReversalStatus.APPROVED;
    }

    /**
     * Rejects the transaction reversal request and sets the reviewer.
     *
     * @param reviewer the employee who rejects the request
     */
    public void reject(Employee reviewer) {
        requirePending();
        this.reviewedBy = Objects.requireNonNull(reviewer, "Reviewer must not be null.");
        this.status = ReversalStatus.REJECTED;
    }

    /**
     * Marks an attempted reversal as failed and records the reviewing employee.
     *
     * @param reviewer the employee who approved the reversal attempt
     * @param details  a description of the execution failure
     */
    public void markFailed(Employee reviewer, String details) {
        requirePending();
        if (details == null || details.isBlank()) {
            throw new IllegalArgumentException("Failure details must not be null or blank.");
        }
        this.reviewedBy = Objects.requireNonNull(reviewer, "Reviewer must not be null.");
        this.failureDetails = details.length() > 255 ? details.substring(0, 255) : details;
        this.status = ReversalStatus.FAILED;
    }

    private void requirePending() {
        if (status != ReversalStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING reversal request can be reviewed.");
        }
    }

    /**
     * Checks if this TransactionReversal is equal to another object.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TransactionReversal that = (TransactionReversal) o;
        return Objects.equals(id, that.id);
    }

    /**
     * Returns the hash code for this TransactionReversal.
     *
     * @return the hash code based on the unique identifier
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
