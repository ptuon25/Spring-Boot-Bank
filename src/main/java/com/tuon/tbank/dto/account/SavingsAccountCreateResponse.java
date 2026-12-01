package com.tuon.tbank.dto.account;

import com.tuon.tbank.entity.person.Client;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * Represents the response returned after creating a savings account.
 * This record contains essential information about the newly created savings account.
 *
 * @param id            the unique identifier of the savings account
 * @param accountNumber the account number of the savings account
 * @param openingDate   the date when the savings account was opened
 * @param owner         the client who owns this savings account
 */
public record SavingsAccountCreateResponse(@Positive Long id,
                                           @NotBlank String accountNumber,
                                           @NotNull @PastOrPresent LocalDate openingDate,
                                           @NotBlank @NotNull Client owner) {
}
