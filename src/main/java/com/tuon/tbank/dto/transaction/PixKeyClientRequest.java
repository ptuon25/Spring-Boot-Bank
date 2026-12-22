package com.tuon.tbank.dto.transaction;

import com.tuon.tbank.enums.transaction.PixKeyType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Represents a request for registering a Pix key for a client.
 *
 * <p>This record contains information about the type of Pix key and the associated phone number.</p>
 *
 * @param type the type of the Pix key (e.g., CPF, CNPJ, email, phone number)
 * @param phoneNumber the phone number associated with the Pix key (maximum length of 25 characters)
 */
public record PixKeyClientRequest(
        @NotNull PixKeyType type,
        @Size(max = 25) String phoneNumber
) {
}