package com.tuon.tbank.dto.account;

import java.time.LocalDate;

/**
 * Represents the response returned after creating a savings account.
 * This record contains essential information about the newly created savings account.
 *
 * @param id            the unique identifier of the savings account
 * @param accountNumber the account number of the savings account
 * @param openingDate   the date when the savings account was opened
 * @param ownerId       the ID of the client who owns this savings account
 */
public record SavingsAccountCreateResponse(Long id,
                                           String accountNumber,
                                           LocalDate openingDate,
                                           Long ownerId) {
}
