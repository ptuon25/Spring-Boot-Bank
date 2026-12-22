package com.tuon.tbank.entity.transaction;

import com.tuon.tbank.entity.account.Account;
import com.tuon.tbank.enums.transaction.TransactionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a Pix transfer transaction between two accounts.
 *
 * <p>This class extends the Transfer class and adds specific attributes for Pix transfers,
 * including the Pix key and the end-to-end identifier.</p>
 */
@Entity
@Getter
@Setter
@Table(name = "pix_transfers")
public class PixTransfer extends Transfer{

    /**
     * The destination Pix key used for this transfer.
     *
     * <p>A transfer uses one destination key. The client's registered keys and
     * the rules limiting how many keys of each type they may have belong in the
     * Pix key registration model and service, not in this transaction entity.</p>
     */
    @NotBlank
    @Size(max = 255)
    @Column(name = "destination_pix_key", nullable = false, length = 255, updatable = false)
    private String destinationPixKey;

    /**
     * Unique end-to-end identifier for this Pix transfer.
     *
     * <p>This simulated identifier consists of exactly 32 characters: the
     * uppercase {@code E} prefix, an eight-digit institution code, a twelve-digit
     * UTC timestamp, and eleven lowercase hexadecimal characters. It is generated
     * for each transfer, must be unique, and must not be changed after creation.</p>
     *
     * <p>The end-to-end identifier identifies the transaction itself; it is not
     * the recipient's Pix key or CPF.</p>
     */
    @NotBlank
    @Size(min = 32, max = 32)
    @Pattern(regexp = "^E[0-9]{20}[0-9a-f]{11}$")
    @Column(name = "end_to_end_id", nullable = false, length = 32
            , unique = true, updatable = false)
    @Setter(AccessLevel.NONE)
    private String endToEndId;

    /**
     * Default constructor for PixTransfer.
     *
     * <p>Initializes a new instance of the PixTransfer class with default values.</p>
     */
    public PixTransfer(){
        super();
    }

    /**
     * Constructs a new PixTransfer with the specified parameters.
     *
     * @param id                  the unique identifier of the transfer
     * @param amount              the amount to be transferred
     * @param timestamp           the timestamp of the transfer
     * @param status              the status of the transfer
     * @param sourceAccount       the source account from which the transfer is initiated
     * @param destinationAccount  the destination account to which the transfer is directed
     * @param destinationPixKey   the destination Pix key used for this transfer
     * @param endToEndId          the unique end-to-end identifier for this Pix transfer
     */
    public PixTransfer(Long id, BigDecimal amount, LocalDateTime timestamp, TransactionStatus status, Account sourceAccount,
                       Account destinationAccount, String destinationPixKey, String endToEndId) {
        super(id, amount, timestamp, status, sourceAccount, destinationAccount);
        this.destinationPixKey = destinationPixKey;
        this.endToEndId = endToEndId;
    }
}
