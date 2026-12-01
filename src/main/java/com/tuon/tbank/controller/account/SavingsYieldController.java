package com.tuon.tbank.controller.account;

import com.tuon.tbank.dto.account.SavingsYieldProcessRequest;
import com.tuon.tbank.dto.account.SavingsYieldProcessingResponse;
import com.tuon.tbank.dto.account.SavingsYieldResponse;
import com.tuon.tbank.entity.account.SavingsYield;
import com.tuon.tbank.service.account.SavingsYieldService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/savings-yields")
public class SavingsYieldController {

    private final SavingsYieldService savingsYieldService;

    public SavingsYieldController(SavingsYieldService savingsYieldService) {
        this.savingsYieldService = savingsYieldService;
    }

    /**
     * Retrieves all savings yields for a specific account.
     *
     * <p>This endpoint is secured and only accessible to users who have access to the specified savings account.</p>
     *
     * @param accountId the ID of the savings account
     * @return a ResponseEntity containing a list of SavingsYieldResponse objects
     */
    @GetMapping("/accounts/{accountId}")
    @PreAuthorize("@accountAuthorization.canAccessSavingsAccount(#accountId, authentication)")
    public ResponseEntity<List<SavingsYieldResponse>> getYieldsByAccountId(@PathVariable Long accountId) {
        List<SavingsYieldResponse> response = savingsYieldService.getYieldsByAccountId(accountId);
        return response.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    /**
     * Counts the number of savings yields for a specific reference month.
     *
     * <p>This endpoint is secured and only accessible to users who have access to the specified savings account.</p>
     *
     * @param yearMonth the reference month for which to count the savings yields
     * @return a ResponseEntity containing the count of savings yields for the specified reference month
     */
    @GetMapping("/count/yearMonth")
    @PreAuthorize("@accountAuthorization.canAccessSavingsAccount(#accountId, authentication)")
    public ResponseEntity<Long> countYieldsByReferenceMonth (@RequestParam YearMonth yearMonth) {
        long count = savingsYieldService.countYieldsByReferenceMonth(yearMonth);
        return ResponseEntity.ok(count);
    }

    /**
     * Processes the savings yield for a specific reference month.
     *
     * <p>This endpoint is secured and only accessible to users who have administrative privileges.</p>
     *
     * @param request the request containing the reference month to process
     * @return a ResponseEntity containing the result of the savings yield processing
     */
    @PostMapping("/process")
    public ResponseEntity<SavingsYieldProcessingResponse> processMonth(
            @Valid @RequestBody SavingsYieldProcessRequest request) {
        return ResponseEntity.ok(
                savingsYieldService.processMonth(request.referenceMonth())
        );
    }

    /**
     * Processes the savings yield for the previous month.
     *
     * <p>This endpoint is secured and only accessible to users who have administrative privileges.</p>
     *
     * @return a ResponseEntity containing the result of the savings yield processing
     */
    @PostMapping("/process/previous-month")
    public ResponseEntity<SavingsYieldProcessingResponse> processPreviousMonth() {
        return ResponseEntity.ok(savingsYieldService.processPreviousMonth());
    }

    // AUXILIARY

    /**
     * Converts a {@link SavingsYield} entity to a {@link SavingsYieldResponse} DTO.
     *
     * @param savingsYield the {@link SavingsYield} entity to convert
     * @return a {@link SavingsYieldResponse} representing the savings yield data
     */
    private SavingsYieldResponse mapToResponse(SavingsYield savingsYield) {
        return new SavingsYieldResponse(
                savingsYield.getId(),
                savingsYield.getSavingsAccount().getId(),
                savingsYield.getReferenceMonth(),
                savingsYield.getAppliedRate(),
                savingsYield.getBaseBalance(),
                savingsYield.getAmount(),
                savingsYield.getProcessedAt());
    }

    /**
     * Converts a list of {@link SavingsYield} entities to a list of {@link SavingsYieldResponse} DTOs.
     *
     * @param savingsYields the list of {@link SavingsYield} entities to convert
     * @return a list of {@link SavingsYieldResponse} representing the savings yield data
     */
    private List<SavingsYieldResponse> toProfiles(List<SavingsYield> savingsYields) {
        return savingsYields.stream()
                .map(this::mapToResponse)
                .toList();
    }

}
