package com.tuon.tbank.controller.transaction;

import com.tuon.tbank.dto.transaction.PixTransferProcessRequest;
import com.tuon.tbank.dto.transaction.PixTransferProcessResponse;
import com.tuon.tbank.dto.transaction.PixTransferProfileResponse;
import com.tuon.tbank.entity.transaction.PixTransfer;
import com.tuon.tbank.service.transaction.PixTransferService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller for handling Pix transfer-related operations.
 *
 * <p>This controller provides endpoints for retrieving Pix transfer profiles and details.</p>
 */
@RestController
@RequestMapping("/transactions/transfers/pix-transfers")
public class PixTransferController {

    private final PixTransferService pixTransferService;

    /**
     * Constructs a new PixTransferController with the specified PixTransferService.
     *
     * @param pixTransferService the service responsible for handling Pix transfer operations
     */
    public PixTransferController(PixTransferService pixTransferService) {
        this.pixTransferService = pixTransferService;
    }

    /**
     * Retrieves all Pix transfer profiles.
     *
     * @return a ResponseEntity containing a list of PixTransferProfileResponse objects or no content if none found
     */
    @GetMapping
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<PixTransferProfileResponse>> getAllPixTransfers() {
        List<PixTransferProfileResponse> response = toProfiles(pixTransferService.getAllPixTransfers());
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a Pix transfer profile by its ID.
     *
     * @param id the ID of the Pix transfer
     * @return a ResponseEntity containing the PixTransferProfileResponse object
     */
    @GetMapping("/{id}")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<PixTransferProfileResponse> getPixTransferById(@PathVariable Long id) {
        PixTransfer pixTransfer = pixTransferService.getPixTransferById(id);
        return ResponseEntity.ok(mapToPixTransferProfileResponse(pixTransfer));
    }

    /**
     * Retrieves Pix transfer profiles by the destination Pix key.
     *
     * @param destinationPixKey the destination Pix key
     * @return a ResponseEntity containing a list of PixTransferProfileResponse objects or no content if none found
     */
    @GetMapping("/search/account/destinationPixKey")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<PixTransferProfileResponse>> getPixTransfersByDestinationPixKey(@RequestParam String destinationPixKey) {
        List<PixTransferProfileResponse> response = toProfiles(pixTransferService.getPixTransfersByDestinationPixKey(destinationPixKey));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Retrieves a Pix transfer profile by its end-to-end ID.
     *
     * @param endToEndId the end-to-end ID of the Pix transfer
     * @return a ResponseEntity containing the PixTransferProfileResponse object
     */
    @GetMapping("/search/endToEndId")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<PixTransferProfileResponse> getPixTransfersByEndToEndId (@RequestParam String endToEndId) {
        PixTransfer pixTransfer = pixTransferService.getPixTransfersByEndToEndId(endToEndId);
        return ResponseEntity.ok(mapToPixTransferProfileResponse(pixTransfer));
    }

    /**
     * Retrieves Pix transfer profiles within a specified timestamp range and by destination Pix key.
     *
     * @param startDate the start date of the timestamp range
     * @param endDate the end date of the timestamp range
     * @param destinationPixKey the destination Pix key
     * @return a ResponseEntity containing a list of PixTransferProfileResponse objects or no content if none found
     */
    @GetMapping("/search/account/destinationPixKey/timestamp-range")
    @PreAuthorize("@accountAuthorization.canSearchAccount(authentication)")
    public ResponseEntity<List<PixTransferProfileResponse>> getPixTransfersByTimestampBetweenAndDestinationPixKey(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                                                                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                                                                                                  @RequestParam String destinationPixKey) {
        List<PixTransferProfileResponse> response = toProfiles(pixTransferService.getPixTransfersByTimestampBetweenAndDestinationPixKey(startDate, endDate, destinationPixKey));
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Registers a new Pix transfer.
     *
     * @param request the PixTransferProcessRequest containing the transfer details
     * @return a ResponseEntity containing the created PixTransferProcessResponse object
     */
    @PostMapping
    @PreAuthorize("@transactionAuthorization.canOperateAccount(#request.sourceAccountId(), authentication)")
    public ResponseEntity<PixTransferProcessResponse> registerPixTransfer (@Valid @RequestBody PixTransferProcessRequest request) {
        PixTransferProcessResponse pixTransfer = pixTransferService.registerPixTransfer(request);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(pixTransfer.id()).toUri();
        return ResponseEntity.created(uri).body(pixTransfer);
    }

    // AUXILIARY

    private PixTransferProfileResponse mapToPixTransferProfileResponse(PixTransfer pixTransfer) {
        return new PixTransferProfileResponse(
                pixTransfer.getId(),
                pixTransfer.getEndToEndId(),
                pixTransfer.getAmount(),
                pixTransfer.getTimestamp(),
                pixTransfer.getStatus()
        );
    }

    private List<PixTransferProfileResponse> toProfiles (List<PixTransfer> pixTransfers) {
        return pixTransfers.stream()
                .map(this::mapToPixTransferProfileResponse)
                .toList();
    }

}
