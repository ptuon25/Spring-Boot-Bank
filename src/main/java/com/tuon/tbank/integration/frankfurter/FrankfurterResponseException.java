package com.tuon.tbank.integration.frankfurter;

import org.springframework.web.client.RestClientException;

/**
 * Signals that Frankfurter returned a response that cannot be safely used.
 */
public class FrankfurterResponseException extends RestClientException {

    public FrankfurterResponseException(String message) {
        super(message);
    }
}
