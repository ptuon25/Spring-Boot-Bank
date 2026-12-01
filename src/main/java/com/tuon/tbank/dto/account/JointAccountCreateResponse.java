package com.tuon.tbank.dto.account;

import java.time.LocalDate;

/**
 * Represents the response for creating a joint account.
 *
 * <p>This record is used to convey the result of a joint account creation request,
 * including the unique identifier, account number, opening date, and the two owners
 * of the joint account.</p>
 *
 * @param id The unique identifier of the joint account.
 * @param accountNumber The account number of the joint account.
 * @param openingDate The date when the joint account was opened.
 * @param owner1Id The ID of the first owner of the joint account.
 * @param owner2Id The ID of the second owner of the joint account.
 */
public record JointAccountCreateResponse(Long id,
                                         String accountNumber,
                                         LocalDate openingDate,
                                         Long owner1Id,
                                         Long owner2Id) {
}
