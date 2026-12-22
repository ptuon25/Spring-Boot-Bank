package com.tuon.tbank.dto.transaction;

import com.tuon.tbank.enums.transaction.PixKeyType;
import jakarta.validation.constraints.NotNull;

/**
 * Represents a request for registering a Pix key for a company.
 *
 * <p>This record contains information about the type of Pix key to be registered.</p>
 *
 * @param type the type of the Pix key (e.g., CPF, CNPJ, email, phone number)
 */
public record PixKeyCompanyRequest(
        @NotNull PixKeyType type
) {
}