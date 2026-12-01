package com.tuon.tbank.dto.account;

import java.time.LocalDate;

/**
 * Represents the response for creating a checking account.
 *
 * @param id            the unique identifier of the checking account
 * @param accountNumber the account number of the checking account
 * @param openingDate   the date when the checking account was opened
 * @param ownerId       the ID of the owner of the checking account
 */
public record CheckingAccountCreateResponse(Long id,
                                            String accountNumber,
                                            LocalDate openingDate,
                                            Long ownerId) {
}
