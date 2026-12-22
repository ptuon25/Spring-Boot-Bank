package com.tuon.tbank.enums.transaction;


/**
 * Enumeration of the different types of Pix keys that can be registered for a client or company.
 *
 * <p>Each Pix key type corresponds to a specific identifier used in the Pix payment system.</p>
 *
 * <p>The Pix key types include:</p><ul>
 * <li>CPF: Brazilian individual taxpayer registry</li>
 * <li>CNPJ: Brazilian company registry</li>
 * <li>EMAIL: Email address</li>
 * <li>PHONE: Phone number</li>
 * <li>LEGAL_NAME: Legal name of the entity</li>
 * <li>RANDOM: Randomly generated key</li>
 */
public enum PixKeyType {
    CPF,
    CNPJ,
    EMAIL,
    PHONE,
    LEGAL_NAME,
    RANDOM
}
