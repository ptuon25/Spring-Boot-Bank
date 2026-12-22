package com.tuon.tbank.controller.transaction;

import com.tuon.tbank.dto.transaction.PixKeyClientRequest;
import com.tuon.tbank.dto.transaction.PixKeyCompanyRequest;
import com.tuon.tbank.dto.transaction.PixKeyResponse;
import com.tuon.tbank.entity.transaction.PixKey;
import com.tuon.tbank.service.transaction.PixKeyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller responsible for handling Pix key registration requests.
 */
@RestController
@RequestMapping("/transactions/transfers/pix-keys")
public class PixKeyController {

    private final PixKeyService pixKeyService;

    /**
     * Constructs a new PixKeyController with the specified PixKeyService.
     *
     * @param pixKeyService the service responsible for Pix key operations
     */
    public PixKeyController(PixKeyService pixKeyService) {
        this.pixKeyService = pixKeyService;
    }

    /**
     * Registers a Pix key for a client.
     *
     * @param clientId the ID of the client
     * @param accountId the ID of the account
     * @param request the request containing Pix key details
     * @return a ResponseEntity containing the registered Pix key response
     */
    @PostMapping("/clients/{clientId}/accounts/{accountId}")
    @PreAuthorize("@accountAuthorization.canManageClientPixKey(#clientId, #accountId, authentication)")
    public ResponseEntity<PixKeyResponse> registerClientKey(
            @PathVariable Long clientId,
            @PathVariable Long accountId,
            @Valid @RequestBody PixKeyClientRequest request) {
        PixKey pixKey = pixKeyService.registerClientKey(
                clientId, accountId, request.type(), request.phoneNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToPixKeyResponse(pixKey));
    }

    /**
     * Registers a Pix key for a company.
     *
     * @param companyId the ID of the company
     * @param accountId the ID of the account
     * @param request the request containing Pix key details
     * @return a ResponseEntity containing the registered Pix key response
     */
    @PostMapping("/companies/{companyId}/accounts/{accountId}")
    @PreAuthorize("@companyAuthorization.canManageMembers(#companyId, authentication)")
    public ResponseEntity<PixKeyResponse> registerCompanyKey(
            @PathVariable Long companyId,
            @PathVariable Long accountId,
            @Valid @RequestBody PixKeyCompanyRequest request
            ) {
        PixKey pixKey = pixKeyService.registerCompanyKey(companyId, accountId, request.type());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToPixKeyResponse(pixKey));
    }

    // AUXILIARY

    private PixKeyResponse mapToPixKeyResponse(PixKey pixKey) {
        return new PixKeyResponse(pixKey.getId(),
                pixKey.getType(),
                pixKey.getKeyValue(),
                pixKey.getDestinationAccount().getId(),
                pixKey.getCreatedAt()
        );
    }

    private List<PixKeyResponse> mapToPixKeyResponseList(List<PixKey> pixKeys) {
        return pixKeys.stream()
                .map(this::mapToPixKeyResponse)
                .toList();
    }

}
