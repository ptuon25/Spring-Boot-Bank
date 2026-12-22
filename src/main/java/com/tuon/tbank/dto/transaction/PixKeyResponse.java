package com.tuon.tbank.dto.transaction;

import com.tuon.tbank.enums.transaction.PixKeyType;

import java.time.LocalDateTime;

/**
 * Represents the response for a Pix key.
 *
 * <p>This record contains information about a Pix key, including its ID, type, key value,
 * destination account ID, and creation timestamp.</p>
 *
 * @param id the unique identifier of the Pix key
 * @param type the type of the Pix key (e.g., CPF, CNPJ, email, phone number)
 * @param keyValue the value of the Pix key
 * @param destinationAccountId the ID of the destination account associated with the Pix key
 * @param createdAt the timestamp when the Pix key was created
 */
public record PixKeyResponse(Long id,
                             PixKeyType type,
                             String keyValue,
                             Long destinationAccountId,
                             LocalDateTime createdAt) {
}
